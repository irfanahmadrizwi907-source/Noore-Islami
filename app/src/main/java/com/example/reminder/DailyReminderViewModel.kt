package com.example.reminder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One daily post. Defaults give Firestore the empty constructor it needs. */
data class DailyReminderPost(
    val date: String = "",
    val arabic: String = "",
    val translation: String = "",
    val reference: String = "",
)

object DailyReminderRepo {
    /**
     * Firebase Console > Authentication > Users > copy the "User UID" of YOUR admin account.
     * This only decides whether the editor is shown. Real protection is the Firestore rules file.
     */
    const val ADMIN_UID = "IRFAN_ADMIN_UID_PLACEHOLDER"

    private const val COLLECTION = "daily_reminders"
    private val db get() = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    private val auth get() = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** Live: every phone gets the newest post as soon as you publish it. Last post is cached offline. */
    fun latest(): Flow<DailyReminderPost?> = callbackFlow {
        val firestore = db
        if (firestore == null) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }
        val reg = firestore.collection(COLLECTION)
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snap, err ->
                if (err == null && snap != null) {
                    trySend(snap.documents.firstOrNull()?.toObject(DailyReminderPost::class.java))
                }
            }
        awaitClose { reg.remove() }
    }

    fun isAdmin(): Boolean = auth?.currentUser?.uid == ADMIN_UID
    suspend fun signIn(email: String, password: String) {
        auth?.signInWithEmailAndPassword(email.trim(), password)?.await()
    }
    fun signOut() { auth?.signOut() }

    /** Document id is the date, so posting again on the same day replaces that day's post. */
    suspend fun publish(post: DailyReminderPost) {
        db?.collection(COLLECTION)?.document(post.date)?.set(post)?.await()
    }
}

class DailyReminderViewModel : ViewModel() {
    val post: StateFlow<DailyReminderPost?> = DailyReminderRepo.latest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var isAdmin by mutableStateOf(DailyReminderRepo.isAdmin())
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun clearMessage() { message = null }

    fun login(email: String, password: String, onDone: () -> Unit) {
        viewModelScope.launch {
            busy = true
            try {
                DailyReminderRepo.signIn(email, password)
                isAdmin = DailyReminderRepo.isAdmin()
                if (isAdmin) {
                    onDone()
                } else {
                    DailyReminderRepo.signOut()
                    message = "This account is not the admin account."
                }
            } catch (e: Exception) {
                message = "Login failed. Check email, password and internet."
            }
            busy = false
        }
    }

    fun logout() {
        DailyReminderRepo.signOut()
        isAdmin = false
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
            message = "Text is too long."
            return
        }
        viewModelScope.launch {
            busy = true
            try {
                DailyReminderRepo.publish(DailyReminderPost(DailyReminderRepo.today(), a, t, r))
                message = "Posted. Everyone will see it now."
                onDone()
            } catch (e: Exception) {
                message = "Could not post. You may not be logged in as admin."
            }
            busy = false
        }
    }
}
