package com.example.namaz

import android.content.Context
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Cloud sharing for a Digital Namaz Board.
 * A masjid document can be created/edited only by its verified owner.
 * Anyone with its ID can read the published timetable to connect another board.
 */
class MasjidConnectRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    constructor(context: Context) : this(
        firestore = resolveFirestore(context),
        auth = FirebaseAuth.getInstance(),
    )

    companion object {
        private fun resolveFirestore(context: Context): FirebaseFirestore {
            val appContext = context.applicationContext
            if (FirebaseApp.getApps(appContext).isEmpty()) FirebaseApp.initializeApp(appContext)
            val databaseId = appContext.getString(R.string.firestore_database_id)
            return if (databaseId.isBlank()) FirebaseFirestore.getInstance() else FirebaseFirestore.getInstance(databaseId)
        }
    }
    fun currentUserEmail(): String? = auth.currentUser?.email

    suspend fun create(config: MasjidBoardConfig): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Pehle Admin Login karein.")
        if (!user.isEmailVerified) {
            throw IllegalStateException("Google account email verified hona zaroori hai.")
        }
        val doc = firestore.collection(COLLECTION).document()
        doc.set(config.toCloudMap(user.uid, user.email.orEmpty())).await()
        return doc.id
    }

    suspend fun connect(masjidId: String): MasjidBoardConfig {
        val id = masjidId.trim()
        require(id.matches(Regex("^[A-Za-z0-9]{20}$"))) { "Masjid ID sahi format mein nahi hai." }
        val snapshot = firestore.collection(COLLECTION).document(id).get().await()
        if (!snapshot.exists()) throw IllegalArgumentException("Is Masjid ID se koi board nahi mila.")
        return snapshot.toBoardConfig()
    }

    fun listen(
        masjidId: String,
        onUpdate: (MasjidBoardConfig) -> Unit,
        onError: (String) -> Unit,
    ): ListenerRegistration {
        return firestore.collection(COLLECTION).document(masjidId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Cloud connection mein problem.")
                } else if (snapshot != null && snapshot.exists()) {
                    onUpdate(snapshot.toBoardConfig())
                } else {
                    onError("Connected Masjid Board ab available nahi hai.")
                }
            }
    }

    suspend fun publish(masjidId: String, config: MasjidBoardConfig) {
        val user = auth.currentUser
            ?: throw IllegalStateException("Admin Login session nahi mila.")
        val ref = firestore.collection(COLLECTION).document(masjidId)
        val snapshot = ref.get().await()
        if (snapshot.getString("ownerUid") != user.uid) {
            throw SecurityException("Sirf Masjid owner timetable update kar sakta hai.")
        }
        ref.set(config.toCloudMap(user.uid, user.email.orEmpty()), SetOptions.merge()).await()
    }

    companion object {
        const val COLLECTION = "masjids"

        fun configFrom(snapshot: com.google.firebase.firestore.DocumentSnapshot): MasjidBoardConfig =
            snapshot.toBoardConfig()
    }
}

private fun MasjidBoardConfig.toCloudMap(ownerUid: String, ownerEmail: String): Map<String, Any> =
    mapOf(
        "ownerUid" to ownerUid,
        "ownerEmail" to ownerEmail,
        "mosqueName" to mosqueName.trim(),
        "jamaatOffsetsMin" to jamaatOffsetsMin.take(5),
        "customAzanTimes" to customAzanTimes.take(5),
        "customJamaatTimes" to customJamaatTimes.take(5),
        "jumuahAzan" to jumuahAzan,
        "jumuahJamaat" to jumuahJamaat,
        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
    )

private fun com.google.firebase.firestore.DocumentSnapshot.toBoardConfig(): MasjidBoardConfig =
    MasjidBoardConfig(
        mosqueName = getString("mosqueName").orEmpty(),
        jamaatOffsetsMin = (get("jamaatOffsetsMin") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }?.takeIf { it.size == 5 } ?: listOf(20, 15, 15, 5, 15),
        customAzanTimes = (get("customAzanTimes") as? List<*>)?.map { it?.toString().orEmpty() }?.takeIf { it.size == 5 } ?: listOf("", "", "", "", ""),
        customJamaatTimes = (get("customJamaatTimes") as? List<*>)?.map { it?.toString().orEmpty() }?.takeIf { it.size == 5 } ?: listOf("", "", "", "", ""),
        jumuahAzan = getString("jumuahAzan") ?: "12:45",
        jumuahJamaat = getString("jumuahJamaat") ?: "13:30",
    )
