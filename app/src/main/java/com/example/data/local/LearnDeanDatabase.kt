package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface LearnDeanDao {
    @Query("SELECT * FROM cached_lessons WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeLessons(userId: String): Flow<List<CachedLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(entity: CachedLessonEntity)

    @Query("SELECT * FROM cached_notes WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeNotes(userId: String): Flow<List<CachedNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(entity: CachedNoteEntity)

    @Query("DELETE FROM cached_notes WHERE id = :noteId AND userId = :userId")
    suspend fun deleteNote(userId: String, noteId: String)

    @Query("UPDATE cached_notes SET fileName = :newName, updatedAtMillis = :updatedAt WHERE id = :noteId AND userId = :userId")
    suspend fun renameNote(userId: String, noteId: String, newName: String, updatedAt: Long)

    @Query("SELECT * FROM cached_practice_sessions WHERE userId = :userId AND status = 'IN_PROGRESS' ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeInterruptedPractice(userId: String): Flow<CachedPracticeSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPracticeSession(entity: CachedPracticeSessionEntity)

    @Query("DELETE FROM cached_practice_sessions WHERE id = :sessionId AND userId = :userId")
    suspend fun deletePracticeSession(userId: String, sessionId: String)

    @Query("SELECT * FROM cached_notes WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    suspend fun getNotesOnce(userId: String): List<CachedNoteEntity>

    @Query("SELECT * FROM cached_flashcards WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeFlashcards(userId: String): Flow<List<CachedFlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcards(entities: List<CachedFlashcardEntity>)

    @Query("DELETE FROM cached_lessons WHERE userId = :userId")
    suspend fun clearUserLessons(userId: String)

    @Query("DELETE FROM cached_notes WHERE userId = :userId")
    suspend fun clearUserNotes(userId: String)

    @Query("DELETE FROM cached_practice_sessions WHERE userId = :userId")
    suspend fun clearUserPracticeSessions(userId: String)

    @Query("DELETE FROM cached_flashcards WHERE userId = :userId")
    suspend fun clearUserFlashcards(userId: String)
}

@Database(
    entities = [
        CachedLessonEntity::class,
        CachedNoteEntity::class,
        CachedPracticeSessionEntity::class,
        CachedFlashcardEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LearnDeanDatabase : RoomDatabase() {
    abstract fun learnDeanDao(): LearnDeanDao

    companion object {
        @Volatile
        private var INSTANCE: LearnDeanDatabase? = null

        fun getInstance(context: Context): LearnDeanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LearnDeanDatabase::class.java,
                    "learndean_offline_cache.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
