package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ConnectivityObserver
import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.curriculum.SyllabusSubject
import com.example.data.curriculum.SyllabusTopic
import com.example.data.local.CachedLessonEntity
import com.example.data.local.LearnDeanDao
import com.example.data.model.ActivityType
import com.example.data.model.Bookmark
import com.example.data.model.ClassroomSession
import com.example.data.model.Flashcard
import com.example.data.model.PracticeResult
import com.example.data.model.ResourceType
import com.example.data.model.StudyActivity
import com.example.data.model.UploadedNote
import com.example.data.model.UserProfile
import com.example.data.preferences.LocalAppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LearnDeanFirestoreRepository
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.AppThemeMode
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

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainSessionViewModel(
    private val currentUserId: String,
    private val displayName: String,
    private val email: String?,
    private val photoUrl: String?,
    private val firestoreRepo: LearnDeanFirestoreRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val dao: LearnDeanDao,
    connectivityObserver: ConnectivityObserver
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

    private val _selectedLibraryCategory = MutableStateFlow(CurriculumCategory.JAMB)
    val selectedLibraryCategory: StateFlow<CurriculumCategory> = _selectedLibraryCategory.asStateFlow()

    private val _selectedLibraryLevel = MutableStateFlow("JAMB UTME")
    val selectedLibraryLevel: StateFlow<String> = _selectedLibraryLevel.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            val result = firestoreRepo.ensureUserProfile(displayName, email, photoUrl)
            result.getOrNull()?.let { profile ->
                prefsRepo.setThemeMode(AppThemeMode.fromRaw(profile.themeMode))
                prefsRepo.setFontChoice(AppFontChoice.fromRaw(profile.fontFamily))
                prefsRepo.setDailyGoalMinutes(profile.dailyGoalMinutes.toInt())
            }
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

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNotificationsEnabled(enabled)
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
