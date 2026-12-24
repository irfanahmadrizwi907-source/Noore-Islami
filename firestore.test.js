const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin-irfan-uid";
const ADMIN_EMAIL = "irfanahmadrizwi907@gmail.com";
const OTHER_UID = "random-user-uid";
const OTHER_EMAIL = "otheruser@example.com";
const DATE_ID = "2026-12-23";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

let testEnv;

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validPost(authorId = ADMIN_UID, date = DATE_ID) {
  const past = new Date(Date.now() - 2000);
  return {
    date,
    arabic: "فَاذْكُرُونِي أَذْكُرْكُمْ",
    translation: "Remember Me; I will remember you.",
    reference: "Quran 2:152",
    authorId,
    createdAt: past,
    updatedAt: past,
  };
}

test("unauthenticated users can read and query daily_reminders", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("daily_reminders").doc(DATE_ID).set(validPost());
  });

  const anonDb = testEnv.unauthenticatedContext().firestore();
  const single = await assertSucceeds(
    anonDb.collection("daily_reminders").doc(DATE_ID).get(),
  );
  assert.equal(single.exists, true);
  assert.equal(single.data().reference, "Quran 2:152");

  const listSnap = await assertSucceeds(
    anonDb.collection("daily_reminders").orderBy("date", "desc").limit(1).get(),
  );
  assert.equal(listSnap.size, 1);
});

test("unauthenticated and non-admin users cannot write or delete daily_reminders", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("daily_reminders").doc(DATE_ID).set(validPost());
  });

  const anonDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    anonDb.collection("daily_reminders").doc("2026-12-24").set(validPost("anon", "2026-12-24")),
  );
  await assertFails(
    anonDb.collection("daily_reminders").doc(DATE_ID).update({
      arabic: "hacked",
      updatedAt: new Date(Date.now() - 500),
    }),
  );
  await assertFails(anonDb.collection("daily_reminders").doc(DATE_ID).delete());

  const otherDb = testEnv.authenticatedContext(OTHER_UID, {
    email: OTHER_EMAIL,
    email_verified: true,
  }).firestore();
  await assertFails(
    otherDb.collection("daily_reminders").doc("2026-12-24").set(validPost(OTHER_UID, "2026-12-24")),
  );
  await assertFails(
    otherDb.collection("daily_reminders").doc(DATE_ID).update({
      reference: "fake",
      updatedAt: new Date(Date.now() - 500),
    }),
  );
  await assertFails(otherDb.collection("daily_reminders").doc(DATE_ID).delete());
});

test("unverified admin email spoof attack is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext(OTHER_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("daily_reminders").doc(DATE_ID).set(validPost(OTHER_UID, DATE_ID)),
  );
});

test("verified admin can create, update today's reminder preserving createdAt, and delete", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const ref = adminDb.collection("daily_reminders").doc(DATE_ID);
  await assertSucceeds(ref.set(validPost(ADMIN_UID, DATE_ID)));

  await assertSucceeds(
    ref.update({
      arabic: "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
      translation: "In the name of Allah, the Most Compassionate, the Most Merciful.",
      reference: "Quran 1:1",
      updatedAt: new Date(Date.now() - 500),
    }),
  );

  // Immutable createdAt cannot be modified
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    }),
  );

  // Unknown shadow field cannot be injected
  await assertFails(
    ref.update({
      extraField: "hack",
      updatedAt: new Date(Date.now() - 100),
    }),
  );

  await assertSucceeds(ref.delete());
});

test("schema validation rejects invalid date ID, mismatched date, oversized text, or future timestamps", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertFails(
    adminDb.collection("daily_reminders").doc("invalid-date").set(validPost(ADMIN_UID, "invalid-date")),
  );

  await assertFails(
    adminDb.collection("daily_reminders").doc(DATE_ID).set(validPost(ADMIN_UID, "2026-12-24")),
  );

  await assertFails(
    adminDb.collection("daily_reminders").doc(DATE_ID).set({
      ...validPost(ADMIN_UID, DATE_ID),
      reference: "",
    }),
  );

  await assertFails(
    adminDb.collection("daily_reminders").doc(DATE_ID).set({
      ...validPost(ADMIN_UID, DATE_ID),
      arabic: "ا".repeat(601),
    }),
  );

  await assertFails(
    adminDb.collection("daily_reminders").doc(DATE_ID).set({
      ...validPost(ADMIN_UID, DATE_ID),
      updatedAt: new Date(Date.now() + 600_000),
    }),
  );
});
