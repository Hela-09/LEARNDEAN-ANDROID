package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ClassroomLessonStage
import com.example.data.ai.LearnDeanAiRepository
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.local.CachedLessonEntity
import com.example.data.local.LearnDeanDao
import com.example.data.model.ActivityType
import com.example.data.model.AppNotification
import com.example.data.model.Bookmark
import com.example.data.model.ClassroomSession
import com.example.data.model.ClassroomStatus
import com.example.data.model.NotificationCategory
import com.example.data.model.ResourceType
import com.example.data.model.StudyActivity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LearnDeanFirestoreRepository
import kotlinx.coroutines.flow.firstOrNull
import com.example.ui.classroom.ClassroomVoiceController
import com.example.ui.classroom.TtsVoiceOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class ClassroomUiState(
    val sessionId: String = "",
    val subject: String = "Mathematics",
    val topic: String = "Quadratic Equations & Inequalities",
    val subtopic: String = "Factorization & completing the square",
    val examOrLevel: String = "JAMB UTME",
    val currentStage: ClassroomLessonStage = ClassroomLessonStage.INTRODUCTION,
    val status: ClassroomStatus = ClassroomStatus.IN_PROGRESS,
    val boardSections: List<String> = emptyList(),
    val streamingDraft: String = "",
    val isGenerating: Boolean = false,
    val isPaused: Boolean = false,
    val isFullScreen: Boolean = false,
    val isClassEnded: Boolean = false,
    val elapsedSeconds: Int = 0,
    val assignmentText: String = "",
    val summaryText: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class ClassroomViewModel(
    private val currentUserId: String,
    private val aiRepository: LearnDeanAiRepository,
    private val firestoreRepo: LearnDeanFirestoreRepository,
    private val dao: LearnDeanDao,
    private val prefsRepo: UserPreferencesRepository,
    val voiceController: ClassroomVoiceController
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassroomUiState())
    val uiState: StateFlow<ClassroomUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var timerJob: Job? = null
    private var generationToken: Long = 0L

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                if (prefs.selectedVoiceName.isNotBlank()) {
                    voiceController.selectVoice(prefs.selectedVoiceName)
                }
            }
        }
    }

    fun startFreshLesson(
        subject: String,
        topic: String,
        subtopic: String,
        examOrLevel: String
    ) {
        // Cancel any previous running generation immediately and discard late tokens
        stopActiveWorkInternal(preserveAsCompleted = false)
        val newSessionId = "cls_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        _uiState.value = ClassroomUiState(
            sessionId = newSessionId,
            subject = subject,
            topic = topic,
            subtopic = subtopic,
            examOrLevel = examOrLevel,
            currentStage = ClassroomLessonStage.INTRODUCTION,
            status = ClassroomStatus.IN_PROGRESS,
            boardSections = emptyList(),
            streamingDraft = "",
            isGenerating = false,
            isPaused = false,
            isClassEnded = false,
            elapsedSeconds = 0,
            errorMessage = null,
            infoMessage = "Fresh lesson prepared for $subject: $topic."
        )
        runStage(ClassroomLessonStage.INTRODUCTION)
    }

    fun startOrContinueLesson() {
        val current = _uiState.value
        if (current.isGenerating) return
        if (current.isPaused) {
            _uiState.value = current.copy(isPaused = false, infoMessage = null)
            startTimer()
            if (current.boardSections.isEmpty()) {
                runStage(current.currentStage)
            }
            return
        }
        if (current.boardSections.isEmpty()) {
            val freshId = current.sessionId.ifBlank {
                "cls_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            }
            _uiState.value = current.copy(sessionId = freshId, isClassEnded = false)
            runStage(ClassroomLessonStage.INTRODUCTION)
        } else {
            val nextStage = when (current.currentStage) {
                ClassroomLessonStage.INTRODUCTION -> ClassroomLessonStage.EXPLANATION
                ClassroomLessonStage.EXPLANATION -> ClassroomLessonStage.GUIDED_LEARNING
                ClassroomLessonStage.GUIDED_LEARNING -> ClassroomLessonStage.ASSIGNMENT_SUMMARY
                ClassroomLessonStage.ASSIGNMENT_SUMMARY -> null
            }
            if (nextStage != null) {
                runStage(nextStage)
            } else {
                completeClass()
            }
        }
    }

    fun continueTodaysLesson() {
        val current = _uiState.value
        val subjectObj = NigerianCurriculumRepository.allSubjects.firstOrNull {
            it.name.equals(current.subject, ignoreCase = true)
        }
        val nextTopic = subjectObj?.topics?.firstOrNull {
            !it.title.equals(current.topic, ignoreCase = true)
        }
        if (subjectObj != null && nextTopic != null) {
            startFreshLesson(
                subject = subjectObj.name,
                topic = nextTopic.title,
                subtopic = nextTopic.subtopics.firstOrNull().orEmpty(),
                examOrLevel = subjectObj.levelLabel
            )
        } else {
            startFreshLesson(
                subject = current.subject,
                topic = "${current.topic} — Deeper Practice",
                subtopic = "Applied problem solving",
                examOrLevel = current.examOrLevel
            )
        }
    }

    fun pauseLesson() {
        val current = _uiState.value
        if (!current.isPaused) {
            timerJob?.cancel()
            voiceController.stopSpeaking()
            _uiState.value = current.copy(
                isPaused = true,
                infoMessage = "Lesson paused. Tap Continue Lesson to resume."
            )
        }
    }

    fun stopLesson() {
        stopActiveWorkInternal(preserveAsCompleted = true)
        _uiState.value = _uiState.value.copy(
            status = ClassroomStatus.STOPPED,
            isPaused = false,
            infoMessage = "Generation and audio stopped. Completed chalkboard notes were preserved."
        )
    }

    private fun stopActiveWorkInternal(preserveAsCompleted: Boolean) {
        // Increment token BEFORE cancelling so any late stream chunks are strictly ignored
        generationToken++
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        timerJob?.cancel()
        timerJob = null
        voiceController.stopSpeaking()
        voiceController.stopListening()

        val current = _uiState.value
        _uiState.value = current.copy(
            isGenerating = false,
            streamingDraft = ""
        )

        if (preserveAsCompleted && current.boardSections.isNotEmpty() && current.sessionId.isNotBlank()) {
            persistSession(ClassroomStatus.STOPPED)
        }
    }

    fun askTeacherQuestion(questionText: String) {
        val trimmed = questionText.trim()
        if (trimmed.isBlank()) return
        if (_uiState.value.isGenerating) {
            stopActiveWorkInternal(preserveAsCompleted = false)
        }
        val token = ++generationToken
        startTimer()
        val priorBoard = _uiState.value.boardSections.joinToString("\n\n")
        _uiState.value = _uiState.value.copy(
            isGenerating = true,
            isPaused = false,
            streamingDraft = "",
            errorMessage = null,
            infoMessage = "Teacher Dean is answering your question…"
        )

        activeGenerationJob = viewModelScope.launch {
            try {
                var finalResponse = ""
                aiRepository.streamClassroomStage(
                    subject = _uiState.value.subject,
                    topic = _uiState.value.topic,
                    subtopic = _uiState.value.subtopic,
                    examOrLevel = _uiState.value.examOrLevel,
                    stage = _uiState.value.currentStage,
                    priorBoardContent = priorBoard,
                    learnerQuestion = trimmed
                ).collect { accumulated ->
                    if (token != generationToken) return@collect
                    finalResponse = accumulated
                    _uiState.value = _uiState.value.copy(streamingDraft = accumulated)
                }
                if (token != generationToken) return@launch
                val block = "Q: $trimmed\n\n$finalResponse"
                val updatedSections = _uiState.value.boardSections + block
                _uiState.value = _uiState.value.copy(
                    boardSections = updatedSections,
                    streamingDraft = "",
                    isGenerating = false,
                    infoMessage = null
                )
                persistSession(_uiState.value.status)
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                if (token == generationToken) {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        streamingDraft = "",
                        errorMessage = "Response timed out. Please retry."
                    )
                }
            } catch (e: Exception) {
                if (token == generationToken) {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        streamingDraft = "",
                        errorMessage = e.localizedMessage ?: "Unable to answer right now."
                    )
                }
            }
        }
    }

    private fun runStage(stage: ClassroomLessonStage) {
        val token = ++generationToken
        startTimer()
        val priorBoard = _uiState.value.boardSections.joinToString("\n\n")
        _uiState.value = _uiState.value.copy(
            currentStage = stage,
            status = ClassroomStatus.IN_PROGRESS,
            isGenerating = true,
            isPaused = false,
            isClassEnded = false,
            streamingDraft = "",
            errorMessage = null,
            infoMessage = "Teaching Stage ${stage.stepNumber}/4: ${stage.title}…"
        )

        activeGenerationJob = viewModelScope.launch {
            try {
                var finalText = ""
                aiRepository.streamClassroomStage(
                    subject = _uiState.value.subject,
                    topic = _uiState.value.topic,
                    subtopic = _uiState.value.subtopic,
                    examOrLevel = _uiState.value.examOrLevel,
                    stage = stage,
                    priorBoardContent = priorBoard
                ).collect { accumulated ->
                    if (token != generationToken) return@collect
                    finalText = accumulated
                    _uiState.value = _uiState.value.copy(streamingDraft = accumulated)
                }
                if (token != generationToken) return@launch

                val updatedSections = _uiState.value.boardSections + "=== ${stage.title.uppercase()} ===\n$finalText"
                val isFinalStage = stage == ClassroomLessonStage.ASSIGNMENT_SUMMARY
                _uiState.value = _uiState.value.copy(
                    boardSections = updatedSections,
                    streamingDraft = "",
                    isGenerating = false,
                    isClassEnded = isFinalStage,
                    status = if (isFinalStage) ClassroomStatus.COMPLETED else ClassroomStatus.IN_PROGRESS,
                    summaryText = if (isFinalStage) finalText else _uiState.value.summaryText,
                    assignmentText = if (isFinalStage) finalText else _uiState.value.assignmentText,
                    infoMessage = if (isFinalStage) "Class Ended — Lesson summary & assignment saved." else null
                )

                if (isFinalStage) {
                    timerJob?.cancel()
                    completeClassPersistence()
                } else {
                    persistSession(ClassroomStatus.IN_PROGRESS)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                if (token == generationToken) {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        streamingDraft = "",
                        errorMessage = "Classroom generation timed out after 60 seconds. Tap Continue to retry."
                    )
                }
            } catch (e: Exception) {
                if (token == generationToken) {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        streamingDraft = "",
                        errorMessage = e.localizedMessage ?: "Unable to stream classroom lesson."
                    )
                }
            }
        }
    }

    private fun completeClass() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(
            isClassEnded = true,
            status = ClassroomStatus.COMPLETED,
            infoMessage = "Class Ended — Well done today!"
        )
        completeClassPersistence()
    }

    private fun completeClassPersistence() {
        val current = _uiState.value
        val mins = (current.elapsedSeconds / 60).coerceAtLeast(1)
        persistSession(ClassroomStatus.COMPLETED)
        viewModelScope.launch {
            firestoreRepo.incrementStudyMetrics(addMinutes = mins.toLong(), addLessons = 1L)
            firestoreRepo.logStudyActivity(
                StudyActivity(
                    userId = currentUserId,
                    activityType = ActivityType.CLASSROOM.name,
                    title = current.topic,
                    subject = current.subject,
                    examOrLevel = current.examOrLevel,
                    minutesSpent = mins.toLong()
                )
            )
            val prefs = prefsRepo.preferencesFlow.firstOrNull()
            if (prefs == null || (prefs.notificationsEnabled && prefs.notifyLessons)) {
                firestoreRepo.addNotification(
                    AppNotification(
                        userId = currentUserId,
                        title = "Lesson Completed: ${current.topic}",
                        body = "Great work finishing ${current.subject} (${current.examOrLevel}) in $mins min. Test yourself with AI Practice next!",
                        category = NotificationCategory.RECOMMENDATION.name,
                        notificationRead = false,
                        actionRoute = "study"
                    )
                )
            }
        }
    }

    fun bookmarkCurrentLesson() {
        val current = _uiState.value
        val topicId = "cls_${current.subject.lowercase().replace(" ", "_")}_${current.topic.hashCode().toUInt().toString(16)}"
        viewModelScope.launch {
            val res = firestoreRepo.toggleBookmark(
                Bookmark(
                    userId = currentUserId,
                    title = "${current.topic} (Classroom)",
                    subject = current.subject,
                    examOrLevel = current.examOrLevel,
                    topicId = topicId,
                    subtopic = current.subtopic.takeIf { it.isNotBlank() },
                    resourceType = ResourceType.MATERIAL.name
                )
            )
            _uiState.value = _uiState.value.copy(
                infoMessage = res.fold(
                    onSuccess = { added -> if (added) "Lesson bookmarked to Saved Resources." else "Lesson removed from Bookmarks." },
                    onFailure = { err -> err.localizedMessage ?: "Unable to bookmark lesson." }
                )
            )
        }
    }

    private fun persistSession(status: ClassroomStatus) {
        val current = _uiState.value
        if (current.sessionId.isBlank() || current.boardSections.isEmpty()) return
        val fullBoard = current.boardSections.joinToString("\n\n")
        val mins = (current.elapsedSeconds / 60).coerceAtLeast(0)

        viewModelScope.launch {
            dao.upsertLesson(
                CachedLessonEntity(
                    id = current.sessionId,
                    userId = currentUserId,
                    subject = current.subject,
                    topic = current.topic,
                    subtopic = current.subtopic,
                    examOrLevel = current.examOrLevel,
                    status = status.name,
                    currentStage = current.currentStage.stepNumber,
                    boardContent = fullBoard,
                    summary = current.summaryText,
                    assignment = current.assignmentText,
                    durationMinutes = mins,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            firestoreRepo.saveClassroomSession(
                ClassroomSession(
                    id = current.sessionId,
                    userId = currentUserId,
                    subject = current.subject,
                    topic = current.topic,
                    subtopic = current.subtopic,
                    examOrLevel = current.examOrLevel,
                    status = status.name,
                    currentStage = current.currentStage.stepNumber.toLong(),
                    boardContent = fullBoard,
                    summary = current.summaryText.takeIf { it.isNotBlank() },
                    assignment = current.assignmentText.takeIf { it.isNotBlank() },
                    durationMinutes = mins.toLong()
                )
            )
        }
    }

    fun restoreSavedSession(session: ClassroomSession) {
        stopActiveWorkInternal(preserveAsCompleted = false)
        val stage = ClassroomLessonStage.entries.firstOrNull {
            it.stepNumber.toLong() == session.currentStage
        } ?: ClassroomLessonStage.INTRODUCTION
        val statusEnum = ClassroomStatus.fromRaw(session.status)
        _uiState.value = ClassroomUiState(
            sessionId = session.id,
            subject = session.subject,
            topic = session.topic,
            subtopic = session.subtopic,
            examOrLevel = session.examOrLevel,
            currentStage = stage,
            status = statusEnum,
            boardSections = session.boardContent.split("\n\n===").mapIndexed { idx, part ->
                if (idx == 0) part else "===$part"
            }.filter { it.isNotBlank() },
            isClassEnded = statusEnum == ClassroomStatus.COMPLETED,
            elapsedSeconds = (session.durationMinutes * 60).toInt(),
            summaryText = session.summary.orEmpty(),
            assignmentText = session.assignment.orEmpty(),
            infoMessage = "Opened saved lesson from history."
        )
    }

    fun toggleFullScreen() {
        _uiState.value = _uiState.value.copy(isFullScreen = !_uiState.value.isFullScreen)
    }

    fun speakLatestSection() {
        val current = _uiState.value
        val textToRead = current.streamingDraft.ifBlank {
            current.boardSections.lastOrNull().orEmpty()
        }
        if (textToRead.isNotBlank()) {
            voiceController.speak(textToRead)
        }
    }

    fun selectAndPreviewVoice(option: TtsVoiceOption) {
        viewModelScope.launch {
            prefsRepo.setSelectedVoiceName(option.name)
            voiceController.previewVoice(option)
        }
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.value = _uiState.value.copy(
                    elapsedSeconds = _uiState.value.elapsedSeconds + 1
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopActiveWorkInternal(preserveAsCompleted = false)
        voiceController.release()
    }
}
