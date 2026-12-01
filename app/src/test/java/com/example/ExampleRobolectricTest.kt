package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.navigation.SecondaryRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app identity and version match LearnDean 8_2 V`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LearnDean", appName)
        assertEquals("8.2 V", BuildConfig.VERSION_NAME)
        assertEquals(82, BuildConfig.VERSION_CODE)
        assertTrue(BuildConfig.APPLICATION_ID.startsWith("com.learndean.android"))
    }

    @Test
    fun `bottom navigation has exact 5-item order with Classroom centered at index 2`() {
        val labels = BottomNavDestination.entries.map { it.label }
        assertEquals(
            listOf("Home", "Library", "Classroom", "Study", "Notes Upload"),
            labels
        )
        assertEquals(BottomNavDestination.CLASSROOM, BottomNavDestination.entries[2])
        assertTrue(BottomNavDestination.entries[2].isCenterProminent)
        assertEquals("notifications", SecondaryRoute.NOTIFICATIONS)
        assertEquals("study_planner", SecondaryRoute.STUDY_PLANNER)
    }

    @Test
    fun `curriculum repository has no duplicate subject keys per level and category`() {
        val all = NigerianCurriculumRepository.allSubjects
        val keys = all.map { "${it.category.name}:${it.levelLabel}:${it.name.lowercase()}" }
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(all.any { it.category == CurriculumCategory.JAMB })
        assertTrue(all.any { it.category == CurriculumCategory.WAEC })
        assertTrue(all.any { it.category == CurriculumCategory.NECO })
        assertTrue(all.any { it.category == CurriculumCategory.PRIMARY })
        assertTrue(all.any { it.category == CurriculumCategory.JSS })
        assertTrue(all.any { it.category == CurriculumCategory.SSS })
        assertTrue(NigerianCurriculumRepository.searchCurriculum("Calculus").isNotEmpty())
        assertTrue(
            NigerianCurriculumRepository.recommendedTopicsFor(
                schoolLevel = "SSS 3",
                targetExam = "JAMB",
                weakSubjects = listOf("Physics")
            ).isNotEmpty()
        )
    }

    @Test
    fun `jamb syllabus json distinguishes 120m exam timer and 40m study goal`() {
        val jambMath = NigerianCurriculumRepository
            .subjectsForCategory(CurriculumCategory.JAMB)
            .first()
        val json = NigerianCurriculumRepository.jambSyllabusAsJsonString(jambMath)
        assertTrue(json.contains("\"examTimerMinutes\": 120"))
        assertTrue(json.contains("\"recommendedStudyGoalMinutes\": 40"))
        assertFalse(NigerianCurriculumRepository.jambBrochure.isEmpty())
    }

    @Test
    fun `firebase project config and auth error mapping preserve educore-66491 and clear messages`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("educore-66491", context.getString(R.string.project_id))
        assertTrue(context.getString(R.string.firestore_database_id).isNotBlank())
        assertTrue(context.getString(R.string.default_web_client_id).isNotBlank())

        val collisionMsg = com.example.data.auth.AuthValidators.mapAuthError(
            com.google.firebase.auth.FirebaseAuthUserCollisionException("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", "Exists")
        )
        assertTrue(collisionMsg.contains("Account Settings"))

        val disabledMsg = com.example.data.auth.AuthValidators.mapAuthError(
            com.google.firebase.auth.FirebaseAuthInvalidUserException("ERROR_USER_DISABLED", "Disabled")
        )
        assertTrue(disabledMsg.contains("disabled"))

        val badCredsMsg = com.example.data.auth.AuthValidators.mapAuthError(
            com.google.firebase.auth.FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "Wrong")
        )
        assertTrue(badCredsMsg.contains("Incorrect email or password"))
    }
}
