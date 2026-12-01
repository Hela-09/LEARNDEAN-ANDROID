package com.example.ui.viewmodel

import android.app.Activity
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ConnectivityObserver
import com.example.data.auth.AuthValidators
import com.example.data.auth.LearnDeanAuthService
import com.example.data.auth.linkedProviderIds
import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.curriculum.SyllabusSubject
import com.example.data.curriculum.SyllabusTopic
import com.example.data.local.CachedLessonEntity
import com.example.data.local.LearnDeanDao
import com.example.data.model.ActivityType
import com.example.data.model.AppNotification
import com.example.data.model.Bookmark
import com.example.data.model.ClassroomSession
import com.example.data.model.Flashcard
import com.example.data.model.MistakeEntry
import com.example.data.model.NotificationCategory
import com.example.data.model.PracticeResult
import com.example.data.model.ResourceType
import com.example.data.model.SavedQuestion
import com.example.data.model.StudyActivity
import com.example.data.model.StudyPlanItem
import com.example.data.model.UploadedNote
import com.example.data.model.UserProfile
import com.example.data.preferences.LocalAppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LearnDeanFirestoreRepository
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.AppThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class AccountSecurityState(
    val email: String? = null,
    val emailVerified: Boolean = false,
    val phoneNumber: String? = null,
    val linkedProviders: List<String> = emptyList(),
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class MainSessionViewModel(
    private val currentUserId: String,
    private val displayName: String,
    private val email: String?,
    private val photoUrl: String?,
    private val phoneNumber: String? = null,
    private val initialProviders: List<String> = emptyList(),
    private val firestoreRepo: LearnDeanFirestoreRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val dao: LearnDeanDao,
    connectivityObserver: ConnectivityObserver,
    private val authService: LearnDeanAuthService = LearnDeanAuthService()
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = connectivityObserver.observeIsOnline()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = connectivityObserver.isCurrentlyOnline()
        )

    val localPrefs: StateFlow<LocalAppPreferences> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = LocalAppPreferences()
        )

    val profileState: StateFlow<UiState<UserProfile?>> = firestoreRepo.observeUserProfile(currentUserId)
        .toUiState("Failed to load learner profile")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookmarksState: StateFlow<UiState<List<Bookmark>>> = firestoreRepo.observeBookmarks(currentUserId)
        .toUiState("Failed to load bookmarks")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val classroomHistoryState: StateFlow<UiState<List<ClassroomSession>>> =
        firestoreRepo.observeClassroomSessions(currentUserId)
            .toUiState("Failed to load classroom history")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cachedOfflineLessons: StateFlow<List<CachedLessonEntity>> = dao.observeLessons(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val practiceResultsState: StateFlow<UiState<List<PracticeResult>>> =
        firestoreRepo.observePracticeResults(currentUserId)
            .toUiState("Failed to load practice results")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> =
        firestoreRepo.observeFlashcards(currentUserId)
            .toUiState("Failed to load flashcards")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notesState: StateFlow<UiState<List<UploadedNote>>> =
        firestoreRepo.observeNotes(currentUserId)
            .toUiState("Failed to load notes")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val activitiesState: StateFlow<UiState<List<StudyActivity>>> =
        firestoreRepo.observeStudyActivities(currentUserId)
            .toUiState("Failed to load study activity")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        firestoreRepo.observeNotifications(currentUserId)
            .toUiState("Failed to load notifications")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val mistakesState: StateFlow<UiState<List<MistakeEntry>>> =
        firestoreRepo.observeMistakes(currentUserId)
            .toUiState("Failed to load mistake notebook")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val savedQuestionsState: StateFlow<UiState<List<SavedQuestion>>> =
        firestoreRepo.observeSavedQuestions(currentUserId)
            .toUiState("Failed to load saved questions")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val studyPlansState: StateFlow<UiState<List<StudyPlanItem>>> =
        firestoreRepo.observeStudyPlans(currentUserId)
            .toUiState("Failed to load study planner")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedLibraryCategory = MutableStateFlow(CurriculumCategory.JAMB)
    val selectedLibraryCategory: StateFlow<CurriculumCategory> = _selectedLibraryCategory.asStateFlow()

    private val _selectedLibraryLevel = MutableStateFlow("JAMB UTME")
    val selectedLibraryLevel: StateFlow<String> = _selectedLibraryLevel.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _accountSecurityState = MutableStateFlow(
        AccountSecurityState(
            email = email,
            emailVerified = Firebase.auth.currentUser?.isEmailVerified == true,
            phoneNumber = phoneNumber,
            linkedProviders = initialProviders
        )
    )
    val accountSecurityState: StateFlow<AccountSecurityState> = _accountSecurityState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = firestoreRepo.ensureUserProfile(
                displayName = displayName,
                email = email,
                photoUrl = photoUrl,
                phoneNumber = phoneNumber,
                authProviders = initialProviders
            )
            result.getOrNull()?.let { profile ->
                prefsRepo.setThemeMode(AppThemeMode.fromRaw(profile.themeMode))
                prefsRepo.setFontChoice(AppFontChoice.fromRaw(profile.fontFamily))
                prefsRepo.setDailyGoalMinutes(profile.dailyGoalMinutes.toInt())
            }
            refreshAccountMetadata()
        }
    }

    fun selectLibraryCategory(category: CurriculumCategory) {
        _selectedLibraryCategory.value = category
        val levels = NigerianCurriculumRepository.levelsForCategory(category)
        _selectedLibraryLevel.value = levels.firstOrNull().orEmpty()
    }

    fun selectLibraryLevel(level: String) {
        _selectedLibraryLevel.value = level
    }

    fun toggleTopicBookmark(subject: SyllabusSubject, topic: SyllabusTopic) {
        viewModelScope.launch {
            val bookmark = Bookmark(
                userId = currentUserId,
                title = topic.title,
                subject = subject.name,
                examOrLevel = subject.levelLabel,
                topicId = topic.id,
                subtopic = topic.subtopics.firstOrNull(),
                resourceType = ResourceType.TOPIC.name
            )
            val res = firestoreRepo.toggleBookmark(bookmark)
            res.onSuccess { added ->
                _statusBanner.value = if (added) {
                    "Saved \"${topic.title}\" to Bookmarks."
                } else {
                    "Removed \"${topic.title}\" from Bookmarks."
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Unable to update bookmark."
            }
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
            firestoreRepo.updateUserPreferences(themeMode = mode.name)
        }
    }

    fun updateFontChoice(choice: AppFontChoice) {
        viewModelScope.launch {
            prefsRepo.setFontChoice(choice)
            firestoreRepo.updateUserPreferences(fontFamily = choice.name)
        }
    }

    fun updateProfileGoals(schoolLevel: String, targetExam: String, dailyGoalMinutes: Int) {
        viewModelScope.launch {
            prefsRepo.setDailyGoalMinutes(dailyGoalMinutes)
            val res = firestoreRepo.updateUserPreferences(
                schoolLevel = schoolLevel,
                targetExam = targetExam,
                dailyGoalMinutes = dailyGoalMinutes.toLong()
            )
            _statusBanner.value = if (res.isSuccess) {
                "Learning profile and study goal updated."
            } else {
                "Saved locally; cloud sync will retry when online."
            }
        }
    }

    fun completeStudentOnboarding(schoolLevel: String, targetExam: String, dailyGoalMinutes: Int) {
        viewModelScope.launch {
            prefsRepo.setDailyGoalMinutes(dailyGoalMinutes)
            val res = firestoreRepo.completeStudentOnboarding(
                schoolLevel = schoolLevel,
                targetExam = targetExam,
                dailyGoalMinutes = dailyGoalMinutes.toLong()
            )
            _statusBanner.value = if (res.isSuccess) {
                "Welcome to LearnDean! Your study plan is ready."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not save onboarding preferences."
            }
        }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNotificationsEnabled(enabled)
        }
    }

    fun updateReminderSchedule(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setReminderTime(hour, minute)
            _statusBanner.value = "Daily study reminder preference saved for %02d:%02d.".format(hour, minute)
            recordAppNotification(
                title = "Study Reminder Schedule Updated",
                body = "Daily study reminder target set to %02d:%02d.".format(hour, minute),
                category = NotificationCategory.REMINDER,
                actionRoute = "study_planner"
            )
        }
    }

    fun updateNotificationChannels(results: Boolean? = null, lessons: Boolean? = null, security: Boolean? = null) {
        viewModelScope.launch {
            prefsRepo.setNotificationChannelPrefs(results, lessons, security)
        }
    }

    fun setAppPin(pin: String) {
        if (pin.length !in 4..6 || pin.any { !it.isDigit() }) {
            _statusBanner.value = "PIN must be 4 to 6 digits."
            return
        }
        viewModelScope.launch {
            prefsRepo.setAppPin(pin)
            _statusBanner.value = "LearnDean App PIN enabled."
            recordSecurityNotification("App PIN Lock Enabled", "Your local 4-6 digit LearnDean App PIN is now active.")
        }
    }

    fun clearAppPin() {
        viewModelScope.launch {
            prefsRepo.clearAppPin()
            _statusBanner.value = "LearnDean App PIN removed."
            recordSecurityNotification("App PIN Lock Disabled", "Your local LearnDean App PIN lock was turned off.")
        }
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBiometricLockEnabled(enabled)
        }
    }

    fun updateExamTargetCountdown(label: String, dateMillis: Long) {
        viewModelScope.launch {
            val res = firestoreRepo.updateExamTarget(label, dateMillis)
            _statusBanner.value = if (res.isSuccess) {
                if (dateMillis > 0L) "Exam countdown updated: $label" else "Exam countdown cleared."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Unable to update exam countdown."
            }
        }
    }

    // ==================== NOTIFICATIONS, PLANNER, MISTAKES & SAVED QUESTIONS ====================

    fun recordAppNotification(
        title: String,
        body: String,
        category: NotificationCategory,
        actionRoute: String? = null
    ) {
        viewModelScope.launch {
            val prefs = localPrefs.value
            if (!prefs.notificationsEnabled) return@launch
            if (category == NotificationCategory.RESULT && !prefs.notifyResults) return@launch
            if (category == NotificationCategory.RECOMMENDATION && !prefs.notifyLessons) return@launch
            if (category == NotificationCategory.SECURITY && !prefs.notifySecurity) return@launch
            firestoreRepo.addNotification(
                AppNotification(
                    userId = currentUserId,
                    title = title,
                    body = body,
                    category = category.name,
                    notificationRead = false,
                    actionRoute = actionRoute
                )
            )
        }
    }

    private fun recordSecurityNotification(title: String, body: String) {
        recordAppNotification(
            title = title,
            body = body,
            category = NotificationCategory.SECURITY,
            actionRoute = "account_management"
        )
    }

    fun markNotificationRead(id: String, read: Boolean) {
        viewModelScope.launch {
            firestoreRepo.markNotificationRead(id, read)
        }
    }

    fun markAllNotificationsRead() {
        val ids = (notificationsState.value as? UiState.Success)?.data
            ?.filter { !it.notificationRead }
            ?.map { it.id }
            .orEmpty()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            firestoreRepo.markAllNotificationsRead(ids)
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            firestoreRepo.deleteNotification(id)
        }
    }

    fun addStudyPlanItem(
        title: String,
        subject: String,
        examOrLevel: String,
        targetMinutes: Int,
        scheduledLabel: String
    ) {
        if (title.isBlank()) {
            _statusBanner.value = "Enter a study plan task title."
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.upsertStudyPlanItem(
                StudyPlanItem(
                    userId = currentUserId,
                    title = title.trim(),
                    subject = subject.ifBlank { "Mathematics" },
                    examOrLevel = examOrLevel.ifBlank { "JAMB UTME" },
                    targetMinutes = targetMinutes.toLong(),
                    completed = false,
                    scheduledLabel = scheduledLabel.ifBlank { "Today" }
                )
            )
            _statusBanner.value = if (res.isSuccess) {
                "Added \"$title\" to Study Planner."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Unable to add study plan item."
            }
        }
    }

    fun toggleStudyPlanCompleted(item: StudyPlanItem) {
        viewModelScope.launch {
            firestoreRepo.toggleStudyPlanCompleted(item.id, !item.completed)
        }
    }

    fun deleteStudyPlanItem(planId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteStudyPlanItem(planId)
        }
    }

    fun markMistakeReviewed(mistakeId: String, reviewed: Boolean) {
        viewModelScope.launch {
            firestoreRepo.markMistakeReviewed(mistakeId, reviewed)
        }
    }

    fun deleteMistake(mistakeId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteMistake(mistakeId)
        }
    }

    fun deleteSavedQuestion(questionId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteSavedQuestion(questionId)
            _statusBanner.value = "Removed from Saved Questions."
        }
    }

    fun logSyllabusOpened(subject: SyllabusSubject, topic: SyllabusTopic) {
        viewModelScope.launch {
            firestoreRepo.logStudyActivity(
                StudyActivity(
                    userId = currentUserId,
                    activityType = ActivityType.SYLLABUS.name,
                    title = topic.title,
                    subject = subject.name,
                    examOrLevel = subject.levelLabel,
                    minutesSpent = 5L
                )
            )
        }
    }

    // ==================== ACCOUNT SECURITY & MANAGEMENT ====================

    fun refreshAccountMetadata() {
        viewModelScope.launch {
            val reloaded = authService.reloadCurrentUser().getOrNull() ?: Firebase.auth.currentUser
            if (reloaded != null) {
                val providers = reloaded.linkedProviderIds()
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    email = reloaded.email,
                    emailVerified = reloaded.isEmailVerified,
                    phoneNumber = reloaded.phoneNumber,
                    linkedProviders = providers
                )
                firestoreRepo.syncAuthMetadata(
                    email = reloaded.email,
                    phoneNumber = reloaded.phoneNumber,
                    authProviders = providers
                )
            }
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.resendVerificationEmail()
            val reloaded = authService.reloadCurrentUser().getOrNull()
            _accountSecurityState.value = _accountSecurityState.value.copy(
                isBusy = false,
                emailVerified = reloaded?.isEmailVerified ?: _accountSecurityState.value.emailVerified,
                successMessage = if (res.isSuccess) {
                    if (reloaded?.isEmailVerified == true) "Your email is already verified!"
                    else "Verification email sent. Check your inbox."
                } else null,
                errorMessage = res.exceptionOrNull()?.localizedMessage
            )
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmNewPassword: String) {
        val passErr = AuthValidators.validatePassword(newPassword)
        val confirmErr = AuthValidators.validateConfirmPassword(newPassword, confirmNewPassword)
        if (currentPassword.isBlank()) {
            _accountSecurityState.value = _accountSecurityState.value.copy(errorMessage = "Enter your current password.")
            return
        }
        if (passErr != null || confirmErr != null) {
            _accountSecurityState.value = _accountSecurityState.value.copy(errorMessage = passErr ?: confirmErr)
            return
        }
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.changePassword(currentPassword, newPassword)
            if (res.isSuccess) {
                recordSecurityNotification(
                    "Password Updated",
                    "Your LearnDean account password was changed successfully."
                )
            }
            _accountSecurityState.value = _accountSecurityState.value.copy(
                isBusy = false,
                successMessage = if (res.isSuccess) "Password updated successfully." else null,
                errorMessage = res.exceptionOrNull()?.localizedMessage
            )
        }
    }

    fun requestEmailChange(
        newEmail: String,
        currentPassword: String?,
        activity: Activity?,
        credentialManager: CredentialManager?
    ) {
        val emailErr = AuthValidators.validateEmail(newEmail)
        if (emailErr != null) {
            _accountSecurityState.value = _accountSecurityState.value.copy(errorMessage = emailErr)
            return
        }
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.changeEmailWithVerification(
                currentPassword = currentPassword,
                activity = activity,
                credentialManager = credentialManager,
                newEmail = newEmail
            )
            _accountSecurityState.value = _accountSecurityState.value.copy(
                isBusy = false,
                successMessage = if (res.isSuccess) {
                    "Verification link sent to ${newEmail.trim()}. Confirm it from your inbox to complete the email update."
                } else null,
                errorMessage = res.exceptionOrNull()?.localizedMessage
            )
        }
    }

    fun linkGoogleAccount(activity: Activity, credentialManager: CredentialManager) {
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.linkGoogleProvider(activity, credentialManager)
            res.onSuccess { user ->
                val providers = user.linkedProviderIds()
                firestoreRepo.syncAuthMetadata(user.email, user.phoneNumber, providers)
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    email = user.email,
                    emailVerified = user.isEmailVerified,
                    linkedProviders = providers,
                    successMessage = "Google account linked to your LearnDean UID."
                )
            }.onFailure { err ->
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = if (err is CancellationException) null else err.localizedMessage
                )
            }
        }
    }

    fun linkEmailPasswordAccount(emailInput: String, passwordInput: String) {
        val emailErr = AuthValidators.validateEmail(emailInput)
        val passErr = AuthValidators.validatePassword(passwordInput)
        if (emailErr != null || passErr != null) {
            _accountSecurityState.value = _accountSecurityState.value.copy(errorMessage = emailErr ?: passErr)
            return
        }
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.linkEmailPasswordProvider(emailInput, passwordInput)
            res.onSuccess { user ->
                val providers = user.linkedProviderIds()
                firestoreRepo.syncAuthMetadata(user.email, user.phoneNumber, providers)
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    email = user.email,
                    emailVerified = user.isEmailVerified,
                    linkedProviders = providers,
                    successMessage = "Email & password linked to your LearnDean account. Check inbox if verification is needed."
                )
            }.onFailure { err ->
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = err.localizedMessage
                )
            }
        }
    }

    fun linkPhoneAccount(verificationId: String, smsCode: String) {
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.linkPhoneProvider(verificationId, smsCode)
            res.onSuccess { user ->
                val providers = user.linkedProviderIds()
                firestoreRepo.syncAuthMetadata(user.email, user.phoneNumber, providers)
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    phoneNumber = user.phoneNumber,
                    linkedProviders = providers,
                    successMessage = "Phone number linked to your LearnDean account."
                )
            }.onFailure { err ->
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = err.localizedMessage
                )
            }
        }
    }

    fun linkPhoneCredential(credential: PhoneAuthCredential) {
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.linkPhoneCredential(credential)
            res.onSuccess { user ->
                val providers = user.linkedProviderIds()
                firestoreRepo.syncAuthMetadata(user.email, user.phoneNumber, providers)
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    phoneNumber = user.phoneNumber,
                    linkedProviders = providers,
                    successMessage = "Phone number linked to your LearnDean account."
                )
            }.onFailure { err ->
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = err.localizedMessage
                )
            }
        }
    }

    fun unlinkAuthProvider(providerId: String) {
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)
            val res = authService.unlinkProvider(providerId)
            res.onSuccess { user ->
                val providers = user.linkedProviderIds()
                firestoreRepo.syncAuthMetadata(user.email, user.phoneNumber, providers)
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    linkedProviders = providers,
                    successMessage = "Sign-in method unlinked."
                )
            }.onFailure { err ->
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = err.localizedMessage
                )
            }
        }
    }

    fun deleteAccountWithReauth(
        currentPassword: String?,
        phoneVerificationId: String? = null,
        phoneSmsCode: String? = null,
        activity: Activity?,
        credentialManager: CredentialManager
    ) {
        viewModelScope.launch {
            _accountSecurityState.value = _accountSecurityState.value.copy(isBusy = true, errorMessage = null, successMessage = null)

            // Step 1: Mandatory reauthentication
            val providers = Firebase.auth.currentUser?.linkedProviderIds().orEmpty()
            val reauthRes = when {
                !currentPassword.isNullOrBlank() ->
                    authService.reauthenticateWithPassword(currentPassword)
                !phoneVerificationId.isNullOrBlank() && !phoneSmsCode.isNullOrBlank() ->
                    authService.reauthenticateWithPhoneOtp(phoneVerificationId, phoneSmsCode)
                activity != null && providers.contains("google.com") ->
                    authService.reauthenticateWithGoogle(activity, credentialManager)
                else ->
                    Result.failure(IllegalStateException("Please reauthenticate with your password, Google account, or Phone OTP before deleting your account."))
            }

            if (reauthRes.isFailure) {
                val err = reauthRes.exceptionOrNull()
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = if (err is CancellationException) null else (err?.localizedMessage ?: "Reauthentication failed.")
                )
                return@launch
            }

            // Step 2: Purge user-owned Firestore data + local Room/file storage WHILE still authenticated
            val fsDeleteRes = firestoreRepo.deleteAllUserData(currentUserId)
            if (fsDeleteRes.isFailure) {
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = fsDeleteRes.exceptionOrNull()?.localizedMessage ?: "Failed to erase cloud account data."
                )
                return@launch
            }

            runCatching {
                dao.getNotesOnce(currentUserId).forEach { note ->
                    runCatching { File(note.localFilePath).delete() }
                }
                dao.clearUserLessons(currentUserId)
                dao.clearUserNotes(currentUserId)
                dao.clearUserPracticeSessions(currentUserId)
                dao.clearUserFlashcards(currentUserId)
            }

            // Step 3: Delete Firebase Authentication account & clear credential state
            val authDelRes = authService.deleteFirebaseAuthUser(credentialManager)
            if (authDelRes.isFailure) {
                _accountSecurityState.value = _accountSecurityState.value.copy(
                    isBusy = false,
                    errorMessage = authDelRes.exceptionOrNull()?.localizedMessage ?: "Could not delete Firebase Auth account."
                )
            }
        }
    }

    fun clearAccountMessages() {
        _accountSecurityState.value = _accountSecurityState.value.copy(errorMessage = null, successMessage = null)
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun <T> Flow<T>.toUiState(defaultError: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("MainSessionVM", defaultError, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: defaultError))
            }
}
