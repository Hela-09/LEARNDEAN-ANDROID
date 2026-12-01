package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val email: String? = null,
    val photoUrl: String? = null,
    val phoneNumber: String? = null,
    val onboardingCompleted: Boolean = true,
    @ServerTimestamp val acceptedTermsAt: Timestamp? = null,
    val authProviders: List<String> = emptyList(),
    val examTargetLabel: String? = null,
    val examTargetDateMillis: Long? = null,
    val schoolLevel: String = "SSS 3",
    val targetExam: String = "JAMB",
    val dailyGoalMinutes: Long = 40L,
    val totalStudyMinutes: Long = 0L,
    val completedLessonsCount: Long = 0L,
    val completedPracticesCount: Long = 0L,
    val themeMode: String = "SYSTEM",
    val fontFamily: String = "ROBOTO",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(recordAcceptedTerms: Boolean = false): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to userId,
            "displayName" to displayName.take(80).ifBlank { "Learner" },
            "email" to email?.take(160)?.takeIf { it.isNotBlank() },
            "photoUrl" to photoUrl?.take(500)?.takeIf { it.isNotBlank() },
            "phoneNumber" to phoneNumber?.take(30)?.takeIf { it.isNotBlank() },
            "onboardingCompleted" to onboardingCompleted,
            "acceptedTermsAt" to if (recordAcceptedTerms) FieldValue.serverTimestamp() else null,
            "authProviders" to authProviders.take(6),
            "examTargetLabel" to examTargetLabel?.take(60)?.takeIf { it.isNotBlank() },
            "examTargetDateMillis" to examTargetDateMillis?.takeIf { it >= 0L },
            "schoolLevel" to schoolLevel.take(60).ifBlank { "SSS 3" },
            "targetExam" to targetExam.take(60).ifBlank { "JAMB" },
            "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(10L, 240L),
            "totalStudyMinutes" to totalStudyMinutes.coerceAtLeast(0L),
            "completedLessonsCount" to completedLessonsCount.coerceAtLeast(0L),
            "completedPracticesCount" to completedPracticesCount.coerceAtLeast(0L),
            "themeMode" to themeMode,
            "fontFamily" to fontFamily,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

enum class ResourceType {
    SYLLABUS,
    TOPIC,
    MATERIAL,
    FLASHCARD;

    companion object {
        fun fromRaw(raw: String?): ResourceType =
            entries.firstOrNull { it.name == raw } ?: TOPIC
    }
}

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val examOrLevel: String = "",
    val topicId: String = "",
    val subtopic: String? = null,
    val resourceType: String = ResourceType.TOPIC.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to userId,
            "title" to title.take(200),
            "subject" to subject.take(100),
            "examOrLevel" to examOrLevel.take(60),
            "topicId" to topicId.take(128),
            "subtopic" to subtopic?.take(200)?.takeIf { it.isNotBlank() },
            "resourceType" to ResourceType.fromRaw(resourceType).name,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

enum class ClassroomStatus {
    IN_PROGRESS,
    STOPPED,
    COMPLETED;

    companion object {
        fun fromRaw(raw: String?): ClassroomStatus =
            entries.firstOrNull { it.name == raw } ?: IN_PROGRESS
    }
}

@Keep
@IgnoreExtraProperties
data class ClassroomSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val topic: String = "",
    val subtopic: String = "",
    val examOrLevel: String = "",
    val status: String = ClassroomStatus.IN_PROGRESS.name,
    val currentStage: Long = 1L,
    val boardContent: String = "",
    val summary: String? = null,
    val assignment: String? = null,
    val durationMinutes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to userId,
            "subject" to subject.take(100),
            "topic" to topic.take(200),
            "subtopic" to subtopic.take(200),
            "examOrLevel" to examOrLevel.take(60),
            "status" to ClassroomStatus.fromRaw(status).name,
            "currentStage" to currentStage.coerceIn(0L, 11L),
            "boardContent" to boardContent.take(40000),
            "summary" to summary?.take(8000)?.takeIf { it.isNotBlank() },
            "assignment" to assignment?.take(8000)?.takeIf { it.isNotBlank() },
            "durationMinutes" to durationMinutes.coerceIn(0L, 600L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

enum class ExamType(val displayName: String) {
    JAMB("JAMB UTME"),
    WAEC("WAEC SSCE"),
    NECO("NECO SSCE"),
    SCHOOL("School Curriculum");

    companion object {
        fun fromRaw(raw: String?): ExamType =
            entries.firstOrNull { it.name == raw } ?: SCHOOL
    }
}

enum class PracticeDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        fun fromRaw(raw: String?): PracticeDifficulty =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

@Keep
@IgnoreExtraProperties
data class PracticeResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examType: String = ExamType.JAMB.name,
    val schoolLevel: String = "JAMB",
    val subject: String = "",
    val topic: String = "",
    val difficulty: String = PracticeDifficulty.MEDIUM.name,
    val totalQuestions: Long = 10L,
    val answeredCount: Long = 0L,
    val correctCount: Long = 0L,
    val durationSeconds: Long = 0L,
    val status: String = "SUBMITTED",
    val summaryText: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to userId,
            "examType" to ExamType.fromRaw(examType).name,
            "schoolLevel" to schoolLevel.take(60),
            "subject" to subject.take(100),
            "topic" to topic.take(200),
            "difficulty" to PracticeDifficulty.fromRaw(difficulty).name,
            "totalQuestions" to totalQuestions.coerceIn(1L, 60L),
            "answeredCount" to answeredCount.coerceIn(0L, 60L),
            "correctCount" to correctCount.coerceIn(0L, 60L),
            "durationSeconds" to durationSeconds.coerceIn(0L, 7200L),
            "status" to if (status == "IN_PROGRESS") "IN_PROGRESS" else "SUBMITTED",
            "summaryText" to summaryText?.take(4000)?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val topic: String = "",
    val examOrLevel: String = "",
    val question: String = "",
    val answer: String = "",
    val masteryLevel: Long = 0L,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "subject" to subject.take(100),
            "topic" to topic.take(200),
            "examOrLevel" to examOrLevel.take(60),
            "question" to question.take(2000),
            "answer" to answer.take(4000),
            "masteryLevel" to masteryLevel.coerceIn(0L, 5L),
            "reviewCount" to reviewCount.coerceIn(0L, 10000L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

enum class NoteUploadStatus(val label: String) {
    LOCAL_ONLY("Saved Locally"),
    SYNCED("Synced to Account"),
    FAILED("Sync Failed");

    companion object {
        fun fromRaw(raw: String?): NoteUploadStatus =
            entries.firstOrNull { it.name == raw } ?: LOCAL_ONLY
    }
}

@Keep
@IgnoreExtraProperties
data class UploadedNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fileName: String = "",
    val mimeType: String = "application/octet-stream",
    val fileExtension: String = "txt",
    val fileSizeBytes: Long = 0L,
    val subject: String = "",
    val examOrLevel: String = "",
    val uploadStatus: String = NoteUploadStatus.LOCAL_ONLY.name,
    val extractedSummary: String? = null,
    val storagePath: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to userId,
            "fileName" to fileName.take(255),
            "mimeType" to mimeType.take(120),
            "fileExtension" to fileExtension.take(20),
            "fileSizeBytes" to fileSizeBytes.coerceAtLeast(0L),
            "subject" to subject.take(100),
            "examOrLevel" to examOrLevel.take(60),
            "uploadStatus" to NoteUploadStatus.fromRaw(uploadStatus).name,
            "extractedSummary" to extractedSummary?.take(12000)?.takeIf { it.isNotBlank() },
            "storagePath" to storagePath?.take(500)?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

enum class ActivityType {
    CLASSROOM,
    PRACTICE,
    FLASHCARDS,
    SYLLABUS,
    NOTES;

    companion object {
        fun fromRaw(raw: String?): ActivityType =
            entries.firstOrNull { it.name == raw } ?: SYLLABUS
    }
}

@Keep
@IgnoreExtraProperties
data class StudyActivity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activityType: String = ActivityType.SYLLABUS.name,
    val title: String = "",
    val subject: String = "",
    val examOrLevel: String = "",
    val minutesSpent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "activityType" to ActivityType.fromRaw(activityType).name,
            "title" to title.take(200),
            "subject" to subject.take(100),
            "examOrLevel" to examOrLevel.take(60),
            "minutesSpent" to minutesSpent.coerceIn(0L, 600L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

enum class NotificationCategory(val label: String) {
    REMINDER("Reminder"),
    RESULT("Practice Result"),
    RECOMMENDATION("Recommendation"),
    SECURITY("Security"),
    ANNOUNCEMENT("Announcement");

    companion object {
        fun fromRaw(raw: String?): NotificationCategory =
            entries.firstOrNull { it.name == raw } ?: REMINDER
    }
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NotificationCategory.REMINDER.name,
    val notificationRead: Boolean = false,
    val actionRoute: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to userId,
            "title" to title.take(160).ifBlank { "Notification" },
            "body" to body.take(1000).ifBlank { "LearnDean update" },
            "category" to NotificationCategory.fromRaw(category).name,
            "notificationRead" to notificationRead,
            "actionRoute" to actionRoute?.take(80)?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class MistakeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val topic: String = "",
    val examType: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val selectedIndex: Long = 0L,
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val reviewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val cleanOpts = options.take(6).ifEmpty { listOf("Option A", "Option B") }
        return mapOf(
            "userId" to userId,
            "subject" to subject.take(100).ifBlank { "General" },
            "topic" to topic.take(200).ifBlank { "Practice" },
            "examType" to examType.take(60).ifBlank { "SCHOOL" },
            "question" to question.take(2000),
            "options" to cleanOpts,
            "selectedIndex" to selectedIndex.coerceIn(0L, cleanOpts.lastIndex.toLong()),
            "correctIndex" to correctIndex.coerceIn(0L, cleanOpts.lastIndex.toLong()),
            "explanation" to explanation.take(4000),
            "reviewed" to reviewed,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class SavedQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val topic: String = "",
    val examType: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val cleanOpts = options.take(6).ifEmpty { listOf("Option A", "Option B") }
        return mapOf(
            "userId" to userId,
            "subject" to subject.take(100).ifBlank { "General" },
            "topic" to topic.take(200).ifBlank { "Practice" },
            "examType" to examType.take(60).ifBlank { "SCHOOL" },
            "question" to question.take(2000),
            "options" to cleanOpts,
            "correctIndex" to correctIndex.coerceIn(0L, cleanOpts.lastIndex.toLong()),
            "explanation" to explanation.take(4000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class StudyPlanItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val examOrLevel: String = "",
    val targetMinutes: Long = 40L,
    val completed: Boolean = false,
    val scheduledLabel: String = "Today",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "title" to title.take(200).ifBlank { "Study Session" },
            "subject" to subject.take(100).ifBlank { "Mathematics" },
            "examOrLevel" to examOrLevel.take(60).ifBlank { "JAMB UTME" },
            "targetMinutes" to targetMinutes.coerceIn(5L, 240L),
            "completed" to completed,
            "scheduledLabel" to scheduledLabel.take(80).ifBlank { "Today" },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
