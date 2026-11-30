package com.example

import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.model.ExamType
import com.example.data.model.NoteUploadStatus
import com.example.data.model.PracticeDifficulty
import com.example.ui.navigation.BottomNavDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnDeanUnitTest {

    @Test
    fun `app build config matches LearnDean 8_2 V dev identity`() {
        assertEquals("8.2 V", BuildConfig.VERSION_NAME)
        assertEquals(82, BuildConfig.VERSION_CODE)
        assertEquals("com.learndean.android.dev", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `bottom navigation order has Classroom in exact center 3rd slot`() {
        val routes = BottomNavDestination.entries.map { it.route }
        val labels = BottomNavDestination.entries.map { it.label }

        assertEquals(5, BottomNavDestination.entries.size)
        assertEquals(
            listOf("home", "library", "classroom", "study", "notes_upload"),
            routes
        )
        assertEquals(
            listOf("Home", "Library", "Classroom", "Study", "Notes Upload"),
            labels
        )
        assertEquals(BottomNavDestination.CLASSROOM, BottomNavDestination.entries[2])
        assertTrue(BottomNavDestination.entries[2].isCenterProminent)
    }

    @Test
    fun `curriculum repository deduplicates subjects per category and level`() {
        val all = NigerianCurriculumRepository.allSubjects
        val keys = all.map { "${it.category.name}:${it.levelLabel}:${it.name.lowercase()}" }
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(all.any { it.category == CurriculumCategory.JAMB })
        assertTrue(all.any { it.category == CurriculumCategory.WAEC })
        assertTrue(all.any { it.category == CurriculumCategory.NECO })
        assertTrue(all.any { it.category == CurriculumCategory.PRIMARY })
        assertTrue(all.any { it.category == CurriculumCategory.JSS })
        assertTrue(all.any { it.category == CurriculumCategory.SSS })
    }

    @Test
    fun `exam types and note upload statuses parse safely`() {
        assertEquals(ExamType.JAMB, ExamType.fromRaw("JAMB"))
        assertEquals(ExamType.WAEC, ExamType.fromRaw("WAEC"))
        assertEquals(ExamType.NECO, ExamType.fromRaw("NECO"))
        assertEquals(PracticeDifficulty.HARD, PracticeDifficulty.fromRaw("HARD"))
        assertEquals(NoteUploadStatus.LOCAL_ONLY, NoteUploadStatus.fromRaw("UNKNOWN"))
    }
}
