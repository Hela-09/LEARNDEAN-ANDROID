package com.example

import com.example.data.auth.AuthValidators
import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.model.AppNotification
import com.example.data.model.ExamType
import com.example.data.model.MistakeEntry
import com.example.data.model.NoteUploadStatus
import com.example.data.model.NotificationCategory
import com.example.data.model.PracticeDifficulty
import com.example.data.model.SavedQuestion
import com.example.data.model.StudyPlanItem
import com.example.data.model.UserProfile
import com.example.data.preferences.AppPinCrypto
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.navigation.SecondaryRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
        assertEquals("account_management", SecondaryRoute.ACCOUNT_MANAGEMENT)
        assertEquals("notifications", SecondaryRoute.NOTIFICATIONS)
        assertEquals("study_planner", SecondaryRoute.STUDY_PLANNER)
    }

    @Test
    fun `curriculum repository covers JAMB WAEC NECO Primary JSS SSS without duplicates and preserves legacy IDs`() {
        val all = NigerianCurriculumRepository.allSubjects
        val keys = all.map { "${it.category.name}:${it.levelLabel}:${it.name.lowercase()}" }
        assertEquals(keys.size, keys.toSet().size)

        val jamb = NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.JAMB)
        val waec = NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.WAEC)
        val neco = NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.NECO)
        assertTrue(jamb.size >= 16)
        assertTrue(waec.size >= 15)
        assertTrue(neco.size >= 14)

        // NECO and WAEC carry distinct authoritative descriptions & paper metadata
        val waecBio = waec.first { it.name.contains("Biology") }
        val necoBio = neco.first { it.name.contains("Biology") }
        assertNotEquals(waecBio.overview, necoBio.overview)
        assertNotEquals(waecBio.examFormatDetails, necoBio.examFormatDetails)

        // Every Primary 1-6, JSS 1-3, SSS 1-3 level is populated with 1st-3rd Term learning material
        NigerianCurriculumRepository.levelsForCategory(CurriculumCategory.PRIMARY).forEach { lvl ->
            val list = NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.PRIMARY, lvl)
            assertTrue("Missing subjects for $lvl", list.isNotEmpty())
        }
        NigerianCurriculumRepository.levelsForCategory(CurriculumCategory.JSS).forEach { lvl ->
            val list = NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.JSS, lvl)
            assertTrue("Missing subjects for $lvl", list.isNotEmpty())
        }
        NigerianCurriculumRepository.levelsForCategory(CurriculumCategory.SSS).forEach { lvl ->
            val list = NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.SSS, lvl)
            assertTrue("Missing subjects for $lvl", list.isNotEmpty())
        }

        // Legacy topic IDs remain resolvable for existing student bookmarks
        val legacyIds = listOf(
            "jamb_math_quad",
            "jamb_eng_lexis",
            "waec_math_trig",
            "neco_bio_eco",
            "pri1_math_num",
            "jss1_math_frac",
            "sss1_math_sets"
        )
        legacyIds.forEach { id ->
            assertNotNull("Legacy topic ID $id must remain preserved", NigerianCurriculumRepository.findTopicById(id))
        }
    }

    @Test
    fun `jamb brochure combination checker validates 4-subject combinations`() {
        val validCheck = NigerianCurriculumRepository.validateJambCombination(
            listOf("Use of English", "Mathematics", "Physics", "Chemistry")
        )
        assertTrue(validCheck.isValidSelection)
        assertTrue(validCheck.matchingProgrammes.isNotEmpty())

        val invalidCheck = NigerianCurriculumRepository.validateJambCombination(
            listOf("Mathematics", "Physics", "Chemistry", "Biology")
        )
        assertFalse(invalidCheck.isValidSelection)
    }

    @Test
    fun `app pin hashing uses per-user salt and constant-time verification`() {
        val salt1 = AppPinCrypto.generateSalt()
        val salt2 = AppPinCrypto.generateSalt()
        assertNotEquals(salt1, salt2)

        val hash1 = AppPinCrypto.hashPin("2580", salt1)
        val hash2 = AppPinCrypto.hashPin("2580", salt2)
        assertNotEquals(hash1, hash2)
        assertTrue(AppPinCrypto.verifyPin("2580", salt1, hash1))
        assertFalse(AppPinCrypto.verifyPin("0000", salt1, hash1))
    }

    @Test
    fun `exam types, notification models, mistakes, and planner serialization obey schema rules`() {
        assertEquals(ExamType.JAMB, ExamType.fromRaw("JAMB"))
        assertEquals(ExamType.WAEC, ExamType.fromRaw("WAEC"))
        assertEquals(ExamType.NECO, ExamType.fromRaw("NECO"))
        assertEquals(PracticeDifficulty.HARD, PracticeDifficulty.fromRaw("HARD"))
        assertEquals(NoteUploadStatus.LOCAL_ONLY, NoteUploadStatus.fromRaw("UNKNOWN"))

        val notifMap = AppNotification(
            userId = "u1",
            title = "Reminder",
            body = "Study Physics",
            category = NotificationCategory.REMINDER.name,
            notificationRead = false
        ).toCreateMap()
        assertEquals(false, notifMap["notificationRead"])
        assertFalse(notifMap.containsKey("isRead"))

        val mistakeMap = MistakeEntry(
            userId = "u1",
            subject = "Chemistry",
            topic = "Stoichiometry",
            examType = "JAMB UTME",
            question = "What is 1 mole?",
            options = listOf("6.02e23", "3.14", "9.81", "1.60e-19"),
            selectedIndex = 1L,
            correctIndex = 0L,
            reviewed = false
        ).toCreateMap()
        assertEquals(false, mistakeMap["reviewed"])

        val savedQMap = SavedQuestion(
            userId = "u1",
            subject = "Biology",
            topic = "Genetics",
            examType = "WAEC SSCE",
            question = "Which organelle contains DNA?",
            options = listOf("Nucleus", "Ribosome"),
            correctIndex = 0L
        ).toCreateMap()
        assertEquals("Biology", savedQMap["subject"])

        val planMap = StudyPlanItem(
            userId = "u1",
            title = "Revise Organic Chemistry",
            subject = "Chemistry",
            examOrLevel = "JAMB UTME",
            targetMinutes = 40L,
            completed = false,
            scheduledLabel = "Today"
        ).toCreateMap()
        assertEquals(false, planMap["completed"])
    }

    @Test
    fun `registration and auth validators enforce strong inputs and Nigerian phone normalization`() {
        assertNotNull(AuthValidators.validateFullName(""))
        assertNotNull(AuthValidators.validateFullName("A"))
        assertNull(AuthValidators.validateFullName("Adaeze Okonkwo"))

        assertNotNull(AuthValidators.validateEmail("not-an-email"))
        assertNull(AuthValidators.validateEmail("student@learndean.com"))

        assertNotNull(AuthValidators.validatePassword("short1"))
        assertNotNull(AuthValidators.validatePassword("lettersonly"))
        assertNotNull(AuthValidators.validatePassword("12345678"))
        assertNull(AuthValidators.validatePassword("LearnDean2026"))

        assertNotNull(AuthValidators.validateConfirmPassword("LearnDean2026", "Mismatch2026"))
        assertNull(AuthValidators.validateConfirmPassword("LearnDean2026", "LearnDean2026"))

        assertEquals("+2348012345678", AuthValidators.normalizePhoneNumber("0801 234 5678"))
        assertEquals("+2348012345678", AuthValidators.normalizePhoneNumber("+234-801-234-5678"))
        assertNull(AuthValidators.validatePhoneNumber("08012345678"))
        assertNull(AuthValidators.validatePhoneNumber("+2348012345678"))
        assertNotNull(AuthValidators.validatePhoneNumber("12345"))
    }

    @Test
    fun `user profile defaults preserve legacy accounts and create map omits passwords or client roles`() {
        val legacyDefault = UserProfile(userId = "uid123", displayName = "Existing Student")
        assertTrue(legacyDefault.onboardingCompleted)

        val newAccount = UserProfile(
            userId = "uid456",
            displayName = "New Student",
            email = "new@learndean.com",
            onboardingCompleted = false,
            authProviders = listOf("password")
        )
        val createMap = newAccount.toCreateMap(recordAcceptedTerms = true)
        assertEquals("uid456", createMap["userId"])
        assertEquals(false, createMap["onboardingCompleted"])
        assertTrue(createMap.containsKey("createdAt"))
        assertTrue(createMap.containsKey("updatedAt"))
        assertTrue(createMap.containsKey("acceptedTermsAt"))
        assertFalse(createMap.containsKey("password"))
        assertFalse(createMap.containsKey("role"))
    }
}
