package com.example.reminder

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?,
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

/** One daily post. Defaults + @Keep give Firestore the empty constructor it needs. */
@Keep
@IgnoreExtraProperties
data class DailyReminderPost(
    val date: String = "",
    val arabic: String = "",
    val translation: String = "",
    val reference: String = "",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

class DailyReminderRepo(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth?,
) {
    constructor(context: Context) : this(
        db = resolveDb(context),
        auth = resolveAuth(context),
    )

    companion object {
        const val ADMIN_EMAIL = "irfanahmadrizwi907@gmail.com"
        const val COLLECTION = "daily_reminders"

        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun isAuthorizedAdmin(user: FirebaseUser?): Boolean {
            if (user == null) return false
            return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
        }

        private fun ensureFirebaseApp(context: Context): Boolean = try {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                FirebaseApp.initializeApp(appCtx) != null
            } else {
                true
            }
        } catch (_: Exception) {
            false
        }

        private fun resolveDb(context: Context): FirebaseFirestore? = try {
            val appCtx = context.applicationContext
            if (!ensureFirebaseApp(appCtx)) return null
            val databaseId = appCtx.getString(R.string.firestore_database_id)
            if (databaseId.isBlank()) null else FirebaseFirestore.getInstance(databaseId)
        } catch (_: Exception) {
            null
        }

        private fun resolveAuth(context: Context): FirebaseAuth? = try {
            if (!ensureFirebaseApp(context.applicationContext)) null else FirebaseAuth.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    fun currentUser(): FirebaseUser? = auth?.currentUser

    fun isAdmin(): Boolean = isAuthorizedAdmin(auth?.currentUser)

    fun addAuthListener(listener: FirebaseAuth.AuthStateListener) {
        auth?.addAuthStateListener(listener)
    }

    fun removeAuthListener(listener: FirebaseAuth.AuthStateListener) {
        auth?.removeAuthStateListener(listener)
    }

    suspend fun signInWithGoogleIdToken(idToken: String): FirebaseUser? {
        val firebaseAuth = auth ?: throw IllegalStateException("Firebase Auth is not initialized.")
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        return firebaseAuth.signInWithCredential(credential).await().user
    }

    fun signOutFirebase() {
        auth?.signOut()
    }

    /** Live: every phone gets the newest post as soon as published. Last post is cached offline. */
    fun latest(): Flow<DailyReminderPost?> {
        val firestore = db ?: return flowOf(null)
        return firestore.collection(COLLECTION)
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(1)
            .snapshots()
            .map { snap ->
                snap.documents.firstOrNull()
                    ?.toObject(DailyReminderPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, COLLECTION)
                emit(null)
            }
    }

    /** Document ID is yyyy-MM-dd: creates once per day and updates preserving immutable createdAt & authorId. */
    suspend fun publish(arabic: String, translation: String, reference: String): Result<Unit> {
        val firestore = db
            ?: return Result.failure(IllegalStateException("Firestore database is not configured."))
        val user = auth?.currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google as admin before publishing."))
        if (!isAuthorizedAdmin(user)) {
            return Result.failure(IllegalStateException("Only $ADMIN_EMAIL is authorized to publish reminders."))
        }

        val today = today()
        val docRef = firestore.collection(COLLECTION).document(today)
        var opType = OperationType.WRITE

        return try {
            val existing = docRef.get().await()
            if (existing.exists()) {
                opType = OperationType.UPDATE
                docRef.update(
                    mapOf(
                        "arabic" to arabic,
                        "translation" to translation,
                        "reference" to reference,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                opType = OperationType.CREATE
                docRef.set(
                    mapOf(
                        "date" to today,
                        "arabic" to arabic,
                        "translation" to translation,
                        "reference" to reference,
                        "authorId" to user.uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, opType, docRef.path)
            Result.failure(e)
        }
    }
}

class DailyReminderViewModel @JvmOverloads constructor(
    application: Application,
    private val repo: DailyReminderRepo = DailyReminderRepo(application),
) : AndroidViewModel(application) {

    val post: StateFlow<DailyReminderPost?> = repo.latest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var isAdmin by mutableStateOf(repo.isAdmin())
        private set
    var adminEmail by mutableStateOf(repo.currentUser()?.email.orEmpty())
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        isAdmin = DailyReminderRepo.isAuthorizedAdmin(user)
        adminEmail = if (isAdmin) user?.email.orEmpty() else ""
    }

    init {
        repo.addAuthListener(authListener)
    }

    fun clearMessage() {
        message = null
    }

    fun reportError(msg: String) {
        message = msg
    }

    fun completeGoogleSignIn(
        idToken: String,
        credentialManager: CredentialManager,
        onAdminSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            busy = true
            try {
                val user = repo.signInWithGoogleIdToken(idToken)
                if (DailyReminderRepo.isAuthorizedAdmin(user)) {
                    isAdmin = true
                    adminEmail = user?.email.orEmpty()
                    message = "Signed in as admin."
                    onAdminSuccess()
                } else {
                    withContext(NonCancellable) {
                        try {
                            credentialManager.clearCredentialState(ClearCredentialStateRequest())
                        } catch (_: Exception) {
                        } finally {
                            repo.signOutFirebase()
                        }
                    }
                    isAdmin = false
                    adminEmail = ""
                    message = "Only ${DailyReminderRepo.ADMIN_EMAIL} can manage daily reminders."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DailyReminderAuth", "Google sign-in failed", e)
                message = e.localizedMessage ?: "Google Sign-In failed."
            } finally {
                busy = false
            }
        }
    }

    fun logout(credentialManager: CredentialManager) {
        viewModelScope.launch {
            busy = true
            try {
                withContext(NonCancellable) {
                    try {
                        credentialManager.clearCredentialState(ClearCredentialStateRequest())
                    } catch (e: Exception) {
                        Log.w("DailyReminderAuth", "Failed to clear credential state: ${e.message}")
                    } finally {
                        repo.signOutFirebase()
                        isAdmin = false
                        adminEmail = ""
                    }
                }
                message = "Signed out."
            } finally {
                busy = false
            }
        }
    }

    fun publish(arabic: String, translation: String, reference: String, onDone: () -> Unit) {
        val a = arabic.trim()
        val t = translation.trim()
        val r = reference.trim()
        if (a.isEmpty() || r.isEmpty()) {
            message = "Arabic text and reference are required."
            return
        }
        if (a.length > 600 || t.length > 600 || r.length > 100) {
            message = "Text exceeds allowed length (Arabic/Translation max 600, Reference max 100)."
            return
        }
        viewModelScope.launch {
            busy = true
            try {
                val result = repo.publish(a, t, r)
                if (result.isSuccess) {
                    message = "Posted. Everyone will see it live now."
                    onDone()
                } else {
                    val err = result.exceptionOrNull()
                    message = err?.localizedMessage ?: "Could not post. Please sign in as admin."
                }
            } finally {
                busy = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repo.removeAuthListener(authListener)
    }
}
