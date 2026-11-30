package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_lessons")
data class CachedLessonEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subject: String,
    val topic: String,
    val subtopic: String,
    val examOrLevel: String,
    val status: String,
    val currentStage: Int,
    val boardContent: String,
    val summary: String,
    val assignment: String,
    val durationMinutes: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "cached_notes")
data class CachedNoteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val fileName: String,
    val mimeType: String,
    val fileExtension: String,
    val fileSizeBytes: Long,
    val localFilePath: String,
    val subject: String,
    val examOrLevel: String,
    val uploadStatus: String,
    val extractedSummary: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "cached_practice_sessions")
data class CachedPracticeSessionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val examType: String,
    val schoolLevel: String,
    val subject: String,
    val topic: String,
    val difficulty: String,
    val questionsJson: String,
    val selectedAnswersJson: String,
    val remainingSeconds: Int,
    val currentIndex: Int,
    val status: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "cached_flashcards")
data class CachedFlashcardEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subject: String,
    val topic: String,
    val examOrLevel: String,
    val question: String,
    val answer: String,
    val masteryLevel: Int,
    val reviewCount: Int,
    val updatedAtMillis: Long
)
