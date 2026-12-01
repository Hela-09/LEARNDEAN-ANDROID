package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AppNotification
import com.example.data.model.Bookmark
import com.example.data.model.ClassroomSession
import com.example.data.model.Flashcard
import com.example.data.model.MistakeEntry
import com.example.data.model.PracticeResult
import com.example.data.model.SavedQuestion
import com.example.data.model.StudyActivity
import com.example.data.model.StudyPlanItem
import com.example.data.model.UploadedNote
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class LearnDeanFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isValidDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { UUID.randomUUID().toString().replace("-", "") }
    }

    private inline fun <T> Flow<T>.logAndRethrowFirestoreErrors(
        uid: String,
        op: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // ==================== USER PROFILE ====================
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        photoUrl: String?,
        phoneNumber: String? = null,
        authProviders: List<String> = emptyList(),
        acceptedTerms: Boolean = false
    ): Result<UserProfile> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) {
                    val syncUpdates = mutableMapOf<String, Any>()
                    val cleanProviders = authProviders.distinct().take(6)
                    if (cleanProviders.isNotEmpty() && cleanProviders != existing.authProviders) {
                        syncUpdates["authProviders"] = cleanProviders
                    }
                    email?.takeIf { it.isNotBlank() && it != existing.email }?.let {
                        syncUpdates["email"] = it.take(160)
                    }
                    phoneNumber?.takeIf { it.isNotBlank() && it != existing.phoneNumber }?.let {
                        syncUpdates["phoneNumber"] = it.take(30)
                    }
                    photoUrl?.takeIf { it.isNotBlank() && it != existing.photoUrl }?.let {
                        syncUpdates["photoUrl"] = it.take(500)
                    }
                    if (syncUpdates.isNotEmpty()) {
                        syncUpdates["updatedAt"] = FieldValue.serverTimestamp()
                        runCatching { docRef.update(syncUpdates).await() }
                    }
                    return Result.success(existing)
                }
            }
            val newProfile = UserProfile(
                userId = uid,
                displayName = displayName.take(80).ifBlank { "LearnDean Learner" },
                email = email?.take(160),
                photoUrl = photoUrl?.take(500),
                phoneNumber = phoneNumber?.take(30),
                onboardingCompleted = false,
                authProviders = authProviders.distinct().take(6)
            )
            docRef.set(newProfile.toCreateMap(recordAcceptedTerms = acceptedTerms)).await()
            Result.success(newProfile.copy(id = uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun completeStudentOnboarding(
        schoolLevel: String,
        targetExam: String,
        dailyGoalMinutes: Long
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mapOf(
                "schoolLevel" to schoolLevel.take(60),
                "targetExam" to targetExam.take(60),
                "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(10L, 240L),
                "onboardingCompleted" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAuthMetadata(
        email: String?,
        phoneNumber: String?,
        authProviders: List<String>
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>(
                "authProviders" to authProviders.distinct().take(6),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            email?.takeIf { it.isNotBlank() }?.let { updates["email"] = it.take(160) }
            phoneNumber?.takeIf { it.isNotBlank() }?.let { updates["phoneNumber"] = it.take(30) }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch during account deletion." }
            val userDocRef = db.collection("users").document(uid)
            val subcollections = listOf(
                "bookmarks",
                "classroom_sessions",
                "practice_results",
                "flashcards",
                "notes",
                "study_activities",
                "notifications",
                "mistakes",
                "saved_questions",
                "study_plans"
            )
            for (sub in subcollections) {
                docPath = "users/$uid/$sub"
                val colRef = userDocRef.collection(sub)
                while (true) {
                    val snap = colRef.limit(350).get().await()
                    if (snap.isEmpty) break
                    val batch = db.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            docPath = userDocRef.path
            userDocRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        schoolLevel: String? = null,
        targetExam: String? = null,
        dailyGoalMinutes: Long? = null,
        themeMode: String? = null,
        fontFamily: String? = null,
        displayName: String? = null
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            schoolLevel?.let { updates["schoolLevel"] = it.take(60) }
            targetExam?.let { updates["targetExam"] = it.take(60) }
            dailyGoalMinutes?.let { updates["dailyGoalMinutes"] = it.coerceIn(10L, 240L) }
            themeMode?.let { updates["themeMode"] = it }
            fontFamily?.let { updates["fontFamily"] = it }
            displayName?.takeIf { it.isNotBlank() }?.let { updates["displayName"] = it.take(80) }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateExamTarget(label: String, targetDateMillis: Long): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "examTargetLabel" to label.trim().take(60),
                    "examTargetDateMillis" to targetDateMillis.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun incrementStudyMetrics(
        addMinutes: Long = 0L,
        addLessons: Long = 0L,
        addPractices: Long = 0L
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (addMinutes > 0L) updates["totalStudyMinutes"] = FieldValue.increment(addMinutes)
            if (addLessons > 0L) updates["completedLessonsCount"] = FieldValue.increment(addLessons)
            if (addPractices > 0L) updates["completedPracticesCount"] = FieldValue.increment(addPractices)
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== BOOKMARKS ====================
    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Bookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun toggleBookmark(bookmark: Bookmark): Result<Boolean> {
        var docPath = "users/unauthenticated/bookmarks"
        return try {
            val uid = requireUserId()
            val docId = isValidDocId("bm_${bookmark.topicId}")
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(bookmark.copy(userId = uid).toCreateMap()).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ==================== CLASSROOM SESSIONS ====================
    fun observeClassroomSessions(userId: String): Flow<List<ClassroomSession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/classroom_sessions"
        emitAll(
            db.collection("users").document(uid).collection("classroom_sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ClassroomSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveClassroomSession(session: ClassroomSession): Result<String> {
        var docPath = "users/unauthenticated/classroom_sessions"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("classroom_sessions")
            val docId = session.id.takeIf { it.isNotBlank() }?.let { isValidDocId(it) }
                ?: isValidDocId("cls_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}")
            val docRef = collection.document(docId)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(session.copy(userId = uid).toCreateMap()).await()
            } else if (existing.getString("status") != "COMPLETED") {
                val updates = mutableMapOf<String, Any>(
                    "subtopic" to session.subtopic.take(200),
                    "status" to session.status,
                    "currentStage" to session.currentStage.coerceIn(0L, 11L),
                    "boardContent" to session.boardContent.take(40000),
                    "durationMinutes" to session.durationMinutes.coerceIn(0L, 600L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                session.summary?.takeIf { it.isNotBlank() }?.let { updates["summary"] = it.take(8000) }
                session.assignment?.takeIf { it.isNotBlank() }?.let { updates["assignment"] = it.take(8000) }
                docRef.update(updates).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ==================== PRACTICE RESULTS ====================
    fun observePracticeResults(userId: String): Flow<List<PracticeResult>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/practice_results"
        emitAll(
            db.collection("users").document(uid).collection("practice_results")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PracticeResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun savePracticeResult(result: PracticeResult): Result<String> {
        var docPath = "users/unauthenticated/practice_results"
        return try {
            val uid = requireUserId()
            val docId = result.id.takeIf { it.isNotBlank() }?.let { isValidDocId(it) }
                ?: isValidDocId("prac_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}")
            val docRef = db.collection("users").document(uid).collection("practice_results").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(result.copy(userId = uid).toCreateMap()).await()
            } else if (existing.getString("status") != "SUBMITTED") {
                val updates = mutableMapOf<String, Any>(
                    "answeredCount" to result.answeredCount.coerceIn(0L, 60L),
                    "correctCount" to result.correctCount.coerceIn(0L, 60L),
                    "durationSeconds" to result.durationSeconds.coerceIn(0L, 7200L),
                    "status" to result.status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                result.summaryText?.takeIf { it.isNotBlank() }?.let { updates["summaryText"] = it.take(4000) }
                docRef.update(updates).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ==================== FLASHCARDS ====================
    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/flashcards"
        emitAll(
            db.collection("users").document(uid).collection("flashcards")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        Flashcard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveFlashcards(cards: List<Flashcard>): Result<List<Flashcard>> {
        var docPath = "users/unauthenticated/flashcards"
        return try {
            val uid = requireUserId()
            val saved = mutableListOf<Flashcard>()
            val batch = db.batch()
            cards.forEach { card ->
                val docId = isValidDocId("fc_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}")
                val ref = db.collection("users").document(uid).collection("flashcards").document(docId)
                docPath = ref.path
                val withUid = card.copy(id = docId, userId = uid)
                batch.set(ref, withUid.toCreateMap())
                saved.add(withUid)
            }
            batch.commit().await()
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateFlashcardReview(cardId: String, masteryLevel: Long, reviewCount: Long): Result<Unit> {
        var docPath = "users/unauthenticated/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("flashcards").document(isValidDocId(cardId))
            docPath = ref.path
            ref.update(
                mapOf(
                    "masteryLevel" to masteryLevel.coerceIn(0L, 5L),
                    "reviewCount" to reviewCount.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== UPLOADED NOTES ====================
    fun observeNotes(userId: String): Flow<List<UploadedNote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UploadedNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveNoteMetadata(noteId: String, note: UploadedNote): Result<Unit> {
        var docPath = "users/unauthenticated/notes/$noteId"
        return try {
            val uid = requireUserId()
            val safeId = isValidDocId(noteId)
            val ref = db.collection("users").document(uid).collection("notes").document(safeId)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(note.copy(userId = uid).toCreateMap()).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "subject" to note.subject.take(100),
                    "examOrLevel" to note.examOrLevel.take(60),
                    "uploadStatus" to note.uploadStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                note.extractedSummary?.takeIf { it.isNotBlank() }?.let { updates["extractedSummary"] = it.take(12000) }
                note.storagePath?.takeIf { it.isNotBlank() }?.let { updates["storagePath"] = it.take(500) }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renameNoteMetadata(noteId: String, newFileName: String): Result<Unit> {
        var docPath = "users/unauthenticated/notes/$noteId"
        return try {
            val uid = requireUserId()
            val safeId = isValidDocId(noteId)
            val ref = db.collection("users").document(uid).collection("notes").document(safeId)
            docPath = ref.path
            val cleaned = newFileName.trim().take(255)
            require(cleaned.isNotEmpty()) { "Note name cannot be empty." }
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "fileName" to cleaned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNoteMetadata(noteId: String): Result<Unit> {
        var docPath = "users/unauthenticated/notes/$noteId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notes").document(isValidDocId(noteId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ==================== STUDY ACTIVITIES ====================
    fun observeStudyActivities(userId: String): Flow<List<StudyActivity>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/study_activities"
        emitAll(
            db.collection("users").document(uid).collection("study_activities")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        StudyActivity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun logStudyActivity(activity: StudyActivity): Result<Unit> {
        var docPath = "users/unauthenticated/study_activities"
        return try {
            val uid = requireUserId()
            val docId = isValidDocId("act_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}")
            val ref = db.collection("users").document(uid).collection("study_activities").document(docId)
            docPath = ref.path
            ref.set(activity.copy(userId = uid).toCreateMap()).await()
            Log.d("FirestoreRepo", "Logged activity ${activity.title}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== NOTIFICATIONS ====================
    fun observeNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addNotification(notification: AppNotification): Result<Unit> {
        var docPath = "users/unauthenticated/notifications"
        return try {
            val uid = requireUserId()
            val docId = isValidDocId("notif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}")
            val ref = db.collection("users").document(uid).collection("notifications").document(docId)
            docPath = ref.path
            ref.set(notification.copy(userId = uid).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String, read: Boolean = true): Result<Unit> {
        var docPath = "users/unauthenticated/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(isValidDocId(notificationId))
            docPath = ref.path
            ref.update(
                mapOf(
                    "notificationRead" to read,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(ids: List<String>): Result<Unit> {
        var docPath = "users/unauthenticated/notifications"
        return try {
            val uid = requireUserId()
            if (ids.isEmpty()) return Result.success(Unit)
            val col = db.collection("users").document(uid).collection("notifications")
            val batch = db.batch()
            ids.distinct().take(400).forEach { id ->
                val ref = col.document(isValidDocId(id))
                docPath = ref.path
                batch.update(
                    ref,
                    mapOf(
                        "notificationRead" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        var docPath = "users/unauthenticated/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(isValidDocId(notificationId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ==================== MISTAKE NOTEBOOK ====================
    fun observeMistakes(userId: String): Flow<List<MistakeEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mistakes"
        emitAll(
            db.collection("users").document(uid).collection("mistakes")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MistakeEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveMistakes(entries: List<MistakeEntry>): Result<Unit> {
        var docPath = "users/unauthenticated/mistakes"
        return try {
            val uid = requireUserId()
            if (entries.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            entries.take(60).forEach { entry ->
                val docId = isValidDocId("mis_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}")
                val ref = db.collection("users").document(uid).collection("mistakes").document(docId)
                docPath = ref.path
                batch.set(ref, entry.copy(userId = uid).toCreateMap())
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markMistakeReviewed(mistakeId: String, reviewed: Boolean = true): Result<Unit> {
        var docPath = "users/unauthenticated/mistakes/$mistakeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("mistakes").document(isValidDocId(mistakeId))
            docPath = ref.path
            ref.update(
                mapOf(
                    "reviewed" to reviewed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMistake(mistakeId: String): Result<Unit> {
        var docPath = "users/unauthenticated/mistakes/$mistakeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("mistakes").document(isValidDocId(mistakeId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ==================== SAVED QUESTIONS ====================
    fun observeSavedQuestions(userId: String): Flow<List<SavedQuestion>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/saved_questions"
        emitAll(
            db.collection("users").document(uid).collection("saved_questions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveQuestionBookmark(item: SavedQuestion): Result<String> {
        var docPath = "users/unauthenticated/saved_questions"
        return try {
            val uid = requireUserId()
            val hashSuffix = item.question.hashCode().toUInt().toString(16)
            val docId = isValidDocId("sq_$hashSuffix")
            val ref = db.collection("users").document(uid).collection("saved_questions").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(item.copy(userId = uid).toCreateMap()).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedQuestion(questionId: String): Result<Unit> {
        var docPath = "users/unauthenticated/saved_questions/$questionId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("saved_questions").document(isValidDocId(questionId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ==================== STUDY PLANNER ====================
    fun observeStudyPlans(userId: String): Flow<List<StudyPlanItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/study_plans"
        emitAll(
            db.collection("users").document(uid).collection("study_plans")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyPlanItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun upsertStudyPlanItem(item: StudyPlanItem): Result<String> {
        var docPath = "users/unauthenticated/study_plans"
        return try {
            val uid = requireUserId()
            val docId = item.id.takeIf { it.isNotBlank() }?.let { isValidDocId(it) }
                ?: isValidDocId("plan_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}")
            val ref = db.collection("users").document(uid).collection("study_plans").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(item.copy(userId = uid).toCreateMap()).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to item.title.take(200),
                        "subject" to item.subject.take(100),
                        "examOrLevel" to item.examOrLevel.take(60),
                        "targetMinutes" to item.targetMinutes.coerceIn(5L, 240L),
                        "completed" to item.completed,
                        "scheduledLabel" to item.scheduledLabel.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyPlanCompleted(planId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated/study_plans/$planId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("study_plans").document(isValidDocId(planId))
            docPath = ref.path
            ref.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyPlanItem(planId: String): Result<Unit> {
        var docPath = "users/unauthenticated/study_plans/$planId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("study_plans").document(isValidDocId(planId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
