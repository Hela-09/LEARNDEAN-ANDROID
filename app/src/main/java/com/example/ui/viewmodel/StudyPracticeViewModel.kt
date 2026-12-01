package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.LearnDeanAiRepository
import com.example.data.ai.PracticeQuestion
import com.example.data.local.CachedFlashcardEntity
import com.example.data.local.CachedPracticeSessionEntity
import com.example.data.local.LearnDeanDao
import com.example.data.model.ActivityType
import com.example.data.model.AppNotification
import com.example.data.model.ExamType
import com.example.data.model.Flashcard
import com.example.data.model.MistakeEntry
import com.example.data.model.NotificationCategory
import com.example.data.model.PracticeDifficulty
import com.example.data.model.PracticeResult
import com.example.data.model.SavedQuestion
import com.example.data.model.StudyActivity
import com.example.data.repository.LearnDeanFirestoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class PracticePhase {
    CONFIG,
    GENERATING,
    IN_PROGRESS,
    REVIEW
}

data class PracticeUiState(
    val sessionId: String = "",
    val phase: PracticePhase = PracticePhase.CONFIG,
    val examType: ExamType = ExamType.JAMB,
    val schoolLevel: String = "JAMB UTME",
    val subject: String = "Mathematics",
    val topic: String = "Quadratic Equations & Inequalities",
    val difficulty: PracticeDifficulty = PracticeDifficulty.MEDIUM,
    val requestedCount: Int = 10,
    val questions: List<PracticeQuestion> = emptyList(),
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val currentQuestionIndex: Int = 0,
    val remainingSeconds: Int = 7200, // 120 minutes for JAMB UTME exam timer
    val totalAllowedSeconds: Int = 7200,
    val errorMessage: String? = null
)

data class FlashcardDeckState(
    val cards: List<Flashcard> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class StudyPracticeViewModel(
    private val currentUserId: String,
    private val aiRepository: LearnDeanAiRepository,
    private val firestoreRepo: LearnDeanFirestoreRepository,
    private val dao: LearnDeanDao
) : ViewModel() {

    private val _practiceState = MutableStateFlow(PracticeUiState())
    val practiceState: StateFlow<PracticeUiState> = _practiceState.asStateFlow()

    private val _flashcardState = MutableStateFlow(FlashcardDeckState())
    val flashcardState: StateFlow<FlashcardDeckState> = _flashcardState.asStateFlow()

    val interruptedPractice: StateFlow<CachedPracticeSessionEntity?> =
        dao.observeInterruptedPractice(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private var examTimerJob: Job? = null

    init {
        viewModelScope.launch {
            firestoreRepo.observeFlashcards(currentUserId).collect { cloudCards ->
                if (cloudCards.isNotEmpty()) {
                    _flashcardState.value = _flashcardState.value.copy(
                        cards = cloudCards,
                        currentIndex = _flashcardState.value.currentIndex.coerceIn(0, cloudCards.lastIndex)
                    )
                }
            }
        }
    }

    fun configurePractice(
        examType: ExamType = _practiceState.value.examType,
        schoolLevel: String = _practiceState.value.schoolLevel,
        subject: String = _practiceState.value.subject,
        topic: String = _practiceState.value.topic,
        difficulty: PracticeDifficulty = _practiceState.value.difficulty,
        count: Int = _practiceState.value.requestedCount
    ) {
        val clampedCount = count.coerceIn(5, 60)
        // JAMB exam timer is strictly 120 minutes (7200s); other practices scale cleanly
        val examSeconds = if (examType == ExamType.JAMB) 120 * 60 else (clampedCount * 90).coerceIn(600, 7200)
        _practiceState.value = _practiceState.value.copy(
            examType = examType,
            schoolLevel = schoolLevel,
            subject = subject,
            topic = topic,
            difficulty = difficulty,
            requestedCount = clampedCount,
            remainingSeconds = examSeconds,
            totalAllowedSeconds = examSeconds,
            errorMessage = null
        )
    }

    fun startNewAiPractice() {
        val cfg = _practiceState.value
        examTimerJob?.cancel()
        _practiceState.value = cfg.copy(
            phase = PracticePhase.GENERATING,
            errorMessage = null
        )

        viewModelScope.launch {
            val result = aiRepository.generatePracticeQuestions(
                examType = cfg.examType.displayName,
                schoolLevel = cfg.schoolLevel,
                subject = cfg.subject,
                topic = cfg.topic,
                difficulty = cfg.difficulty.label,
                questionCount = cfg.requestedCount
            )
            result.onSuccess { questions ->
                val sessionId = "prac_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                val examSeconds = if (cfg.examType == ExamType.JAMB) 120 * 60 else (questions.size * 90).coerceIn(600, 7200)
                _practiceState.value = _practiceState.value.copy(
                    sessionId = sessionId,
                    phase = PracticePhase.IN_PROGRESS,
                    questions = questions,
                    selectedAnswers = emptyMap(),
                    currentQuestionIndex = 0,
                    remainingSeconds = examSeconds,
                    totalAllowedSeconds = examSeconds,
                    errorMessage = null
                )
                cacheInterruptedSession()
                startExamTimer()
            }.onFailure { err ->
                _practiceState.value = _practiceState.value.copy(
                    phase = PracticePhase.CONFIG,
                    errorMessage = err.localizedMessage ?: "Failed to generate AI Practice questions."
                )
            }
        }
    }

    fun resumeInterruptedSession(cached: CachedPracticeSessionEntity) {
        val parsedQuestions = parseQuestionsJson(cached.questionsJson)
        if (parsedQuestions.isEmpty()) return
        val parsedAnswers = parseAnswersJson(cached.selectedAnswersJson)
        _practiceState.value = PracticeUiState(
            sessionId = cached.id,
            phase = PracticePhase.IN_PROGRESS,
            examType = ExamType.fromRaw(cached.examType),
            schoolLevel = cached.schoolLevel,
            subject = cached.subject,
            topic = cached.topic,
            difficulty = PracticeDifficulty.fromRaw(cached.difficulty),
            requestedCount = parsedQuestions.size,
            questions = parsedQuestions,
            selectedAnswers = parsedAnswers,
            currentQuestionIndex = cached.currentIndex.coerceIn(0, parsedQuestions.lastIndex),
            remainingSeconds = cached.remainingSeconds.coerceAtLeast(1),
            totalAllowedSeconds = if (cached.examType == ExamType.JAMB.name) 7200 else parsedQuestions.size * 90
        )
        startExamTimer()
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _practiceState.value
        if (current.phase != PracticePhase.IN_PROGRESS) return
        val updated = current.selectedAnswers.toMutableMap().apply {
            put(questionIndex, optionIndex)
        }
        _practiceState.value = current.copy(selectedAnswers = updated)
        cacheInterruptedSession()
    }

    fun goToQuestion(index: Int) {
        val current = _practiceState.value
        if (current.questions.isEmpty()) return
        _practiceState.value = current.copy(
            currentQuestionIndex = index.coerceIn(0, current.questions.lastIndex)
        )
        cacheInterruptedSession()
    }

    fun nextQuestion() = goToQuestion(_practiceState.value.currentQuestionIndex + 1)

    fun previousQuestion() = goToQuestion(_practiceState.value.currentQuestionIndex - 1)

    fun submitPracticeSession() {
        examTimerJob?.cancel()
        val current = _practiceState.value
        if (current.questions.isEmpty()) return

        val answeredCount = current.selectedAnswers.size
        val correctCount = current.questions.indices.count { idx ->
            current.selectedAnswers[idx] == current.questions[idx].correctIndex
        }
        val elapsedSeconds = (current.totalAllowedSeconds - current.remainingSeconds).coerceAtLeast(1)
        val pct = ((correctCount.toFloat() / current.questions.size) * 100).toInt()

        _practiceState.value = current.copy(phase = PracticePhase.REVIEW)

        viewModelScope.launch {
            dao.deletePracticeSession(currentUserId, current.sessionId)
            val summary = "$correctCount/${current.questions.size} ($pct%) • $answeredCount answered"
            firestoreRepo.savePracticeResult(
                PracticeResult(
                    id = current.sessionId,
                    userId = currentUserId,
                    examType = current.examType.name,
                    schoolLevel = current.schoolLevel,
                    subject = current.subject,
                    topic = current.topic,
                    difficulty = current.difficulty.name,
                    totalQuestions = current.questions.size.toLong(),
                    answeredCount = answeredCount.toLong(),
                    correctCount = correctCount.toLong(),
                    durationSeconds = elapsedSeconds.toLong(),
                    status = "SUBMITTED",
                    summaryText = summary
                )
            )
            val mistakes = current.questions.mapIndexedNotNull { idx, q ->
                val chosen = current.selectedAnswers[idx]
                if (chosen != null && chosen != q.correctIndex) {
                    MistakeEntry(
                        userId = currentUserId,
                        subject = current.subject,
                        topic = current.topic,
                        examType = current.examType.displayName,
                        question = q.question,
                        options = q.options,
                        selectedIndex = chosen.toLong(),
                        correctIndex = q.correctIndex.toLong(),
                        explanation = q.explanation,
                        reviewed = false
                    )
                } else null
            }
            if (mistakes.isNotEmpty()) {
                firestoreRepo.saveMistakes(mistakes)
            }
            val mins = (elapsedSeconds / 60).coerceAtLeast(1)
            firestoreRepo.incrementStudyMetrics(addMinutes = mins.toLong(), addPractices = 1L)
            firestoreRepo.logStudyActivity(
                StudyActivity(
                    userId = currentUserId,
                    activityType = ActivityType.PRACTICE.name,
                    title = "${current.subject}: ${current.topic} ($pct%)",
                    subject = current.subject,
                    examOrLevel = current.examType.displayName,
                    minutesSpent = mins.toLong()
                )
            )
            firestoreRepo.addNotification(
                AppNotification(
                    userId = currentUserId,
                    title = "Practice Score: $pct% in ${current.subject}",
                    body = "You answered $correctCount of ${current.questions.size} correctly on ${current.topic}." +
                        if (mistakes.isNotEmpty()) " ${mistakes.size} missed question(s) added to your Mistake Notebook." else "",
                    category = NotificationCategory.RESULT.name,
                    notificationRead = false,
                    actionRoute = "study"
                )
            )
        }
    }

    fun generatePracticeFromNote(
        fileName: String,
        subject: String,
        examOrLevel: String,
        noteSourceText: String,
        questionCount: Int = 8
    ) {
        examTimerJob?.cancel()
        val inferredExam = when {
            examOrLevel.contains("JAMB", ignoreCase = true) -> ExamType.JAMB
            examOrLevel.contains("WAEC", ignoreCase = true) -> ExamType.WAEC
            examOrLevel.contains("NECO", ignoreCase = true) -> ExamType.NECO
            else -> ExamType.SCHOOL
        }
        _practiceState.value = _practiceState.value.copy(
            phase = PracticePhase.GENERATING,
            examType = inferredExam,
            schoolLevel = examOrLevel,
            subject = subject,
            topic = "Note: $fileName",
            requestedCount = questionCount.coerceIn(3, 20),
            errorMessage = null
        )
        viewModelScope.launch {
            val result = aiRepository.generatePracticeQuestionsFromNote(
                fileName = fileName,
                subject = subject,
                examOrLevel = examOrLevel,
                noteSourceText = noteSourceText,
                questionCount = questionCount
            )
            result.onSuccess { questions ->
                val sessionId = "prac_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                val examSeconds = (questions.size * 90).coerceIn(600, 3600)
                _practiceState.value = _practiceState.value.copy(
                    sessionId = sessionId,
                    phase = PracticePhase.IN_PROGRESS,
                    questions = questions,
                    selectedAnswers = emptyMap(),
                    currentQuestionIndex = 0,
                    remainingSeconds = examSeconds,
                    totalAllowedSeconds = examSeconds,
                    errorMessage = null
                )
                cacheInterruptedSession()
                startExamTimer()
            }.onFailure { err ->
                _practiceState.value = _practiceState.value.copy(
                    phase = PracticePhase.CONFIG,
                    errorMessage = err.localizedMessage ?: "Failed to generate practice questions from note."
                )
            }
        }
    }

    fun saveQuestionBookmark(question: PracticeQuestion, subject: String, topic: String, examType: String) {
        viewModelScope.launch {
            firestoreRepo.saveQuestionBookmark(
                SavedQuestion(
                    userId = currentUserId,
                    subject = subject,
                    topic = topic,
                    examType = examType,
                    question = question.question,
                    options = question.options,
                    correctIndex = question.correctIndex.toLong(),
                    explanation = question.explanation
                )
            )
        }
    }

    fun returnToPracticeConfig() {
        examTimerJob?.cancel()
        _practiceState.value = _practiceState.value.copy(phase = PracticePhase.CONFIG)
    }

    private fun startExamTimer() {
        examTimerJob?.cancel()
        examTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val current = _practiceState.value
                if (current.phase != PracticePhase.IN_PROGRESS) break
                val nextRemaining = current.remainingSeconds - 1
                if (nextRemaining <= 0) {
                    _practiceState.value = current.copy(remainingSeconds = 0)
                    submitPracticeSession()
                    break
                } else {
                    _practiceState.value = current.copy(remainingSeconds = nextRemaining)
                }
            }
        }
    }

    private fun cacheInterruptedSession() {
        val current = _practiceState.value
        if (current.sessionId.isBlank() || current.questions.isEmpty()) return
        viewModelScope.launch {
            dao.upsertPracticeSession(
                CachedPracticeSessionEntity(
                    id = current.sessionId,
                    userId = currentUserId,
                    examType = current.examType.name,
                    schoolLevel = current.schoolLevel,
                    subject = current.subject,
                    topic = current.topic,
                    difficulty = current.difficulty.name,
                    questionsJson = serializeQuestionsJson(current.questions),
                    selectedAnswersJson = serializeAnswersJson(current.selectedAnswers),
                    remainingSeconds = current.remainingSeconds,
                    currentIndex = current.currentQuestionIndex,
                    status = "IN_PROGRESS",
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    // ==================== FLASHCARDS ====================
    fun generateAiFlashcards(examOrLevel: String, subject: String, topic: String) {
        _flashcardState.value = _flashcardState.value.copy(
            isGenerating = true,
            errorMessage = null,
            statusMessage = null
        )
        viewModelScope.launch {
            try {
                val generated = aiRepository.generateFlashcards(examOrLevel, subject, topic, count = 8)
                generated.onSuccess { items ->
                    val models = items.map {
                        Flashcard(
                            userId = currentUserId,
                            subject = subject,
                            topic = topic,
                            examOrLevel = examOrLevel,
                            question = it.question,
                            answer = it.answer
                        )
                    }
                    val savedRes = firestoreRepo.saveFlashcards(models)
                    val finalCards = savedRes.getOrElse { models }
                    dao.upsertFlashcards(
                        finalCards.mapIndexed { idx, fc ->
                            CachedFlashcardEntity(
                                id = fc.id.ifBlank { "local_${System.currentTimeMillis()}_$idx" },
                                userId = currentUserId,
                                subject = fc.subject,
                                topic = fc.topic,
                                examOrLevel = fc.examOrLevel,
                                question = fc.question,
                                answer = fc.answer,
                                masteryLevel = fc.masteryLevel.toInt(),
                                reviewCount = fc.reviewCount.toInt(),
                                updatedAtMillis = System.currentTimeMillis()
                            )
                        }
                    )
                    _flashcardState.value = _flashcardState.value.copy(
                        cards = finalCards + _flashcardState.value.cards,
                        currentIndex = 0,
                        isFlipped = false,
                        isGenerating = false,
                        statusMessage = "Generated ${finalCards.size} flashcards for $topic."
                    )
                }.onFailure { err ->
                    _flashcardState.value = _flashcardState.value.copy(
                        isGenerating = false,
                        errorMessage = err.localizedMessage ?: "Could not generate flashcards."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun generateFlashcardsFromNote(
        fileName: String,
        examOrLevel: String,
        subject: String,
        noteSourceText: String
    ) {
        _flashcardState.value = _flashcardState.value.copy(
            isGenerating = true,
            errorMessage = null,
            statusMessage = null
        )
        viewModelScope.launch {
            try {
                val generated = aiRepository.generateFlashcardsFromNote(
                    fileName = fileName,
                    subject = subject,
                    examOrLevel = examOrLevel,
                    noteSourceText = noteSourceText,
                    count = 6
                )
                generated.onSuccess { items ->
                    val models = items.map {
                        Flashcard(
                            userId = currentUserId,
                            subject = subject,
                            topic = "Note: $fileName",
                            examOrLevel = examOrLevel,
                            question = it.question,
                            answer = it.answer
                        )
                    }
                    val savedRes = firestoreRepo.saveFlashcards(models)
                    val finalCards = savedRes.getOrElse { models }
                    dao.upsertFlashcards(
                        finalCards.mapIndexed { idx, fc ->
                            CachedFlashcardEntity(
                                id = fc.id.ifBlank { "local_${System.currentTimeMillis()}_$idx" },
                                userId = currentUserId,
                                subject = fc.subject,
                                topic = fc.topic,
                                examOrLevel = fc.examOrLevel,
                                question = fc.question,
                                answer = fc.answer,
                                masteryLevel = fc.masteryLevel.toInt(),
                                reviewCount = fc.reviewCount.toInt(),
                                updatedAtMillis = System.currentTimeMillis()
                            )
                        }
                    )
                    _flashcardState.value = _flashcardState.value.copy(
                        cards = finalCards + _flashcardState.value.cards,
                        currentIndex = 0,
                        isFlipped = false,
                        isGenerating = false,
                        statusMessage = "Generated ${finalCards.size} flashcards from \"$fileName\"."
                    )
                }.onFailure { err ->
                    _flashcardState.value = _flashcardState.value.copy(
                        isGenerating = false,
                        errorMessage = err.localizedMessage ?: "Could not generate flashcards from note."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun flipFlashcard() {
        _flashcardState.value = _flashcardState.value.copy(
            isFlipped = !_flashcardState.value.isFlipped
        )
    }

    fun nextFlashcard() {
        val current = _flashcardState.value
        if (current.cards.isEmpty()) return
        val nextIdx = (current.currentIndex + 1).coerceAtMost(current.cards.lastIndex)
        // CRITICAL RULE: Immediately reset to question side (isFlipped = false) so answer never flashes!
        _flashcardState.value = current.copy(
            isFlipped = false,
            currentIndex = nextIdx
        )
    }

    fun previousFlashcard() {
        val current = _flashcardState.value
        if (current.cards.isEmpty()) return
        val prevIdx = (current.currentIndex - 1).coerceAtLeast(0)
        // CRITICAL RULE: Immediately reset to question side (isFlipped = false) so answer never flashes!
        _flashcardState.value = current.copy(
            isFlipped = false,
            currentIndex = prevIdx
        )
    }

    fun markFlashcardMastered(known: Boolean) {
        val current = _flashcardState.value
        val card = current.cards.getOrNull(current.currentIndex) ?: return
        val nextMastery = if (known) (card.masteryLevel + 1).coerceAtMost(5L) else (card.masteryLevel - 1).coerceAtLeast(0L)
        val nextReviewCount = card.reviewCount + 1
        val updatedCard = card.copy(masteryLevel = nextMastery, reviewCount = nextReviewCount)
        val updatedList = current.cards.toMutableList().apply { set(current.currentIndex, updatedCard) }
        val nextIndex = if (current.currentIndex < updatedList.lastIndex) current.currentIndex + 1 else current.currentIndex
        _flashcardState.value = current.copy(
            cards = updatedList,
            currentIndex = nextIndex,
            isFlipped = false
        )
        if (card.id.isNotBlank()) {
            viewModelScope.launch {
                firestoreRepo.updateFlashcardReview(card.id, nextMastery, nextReviewCount)
            }
        }
    }

    private fun serializeQuestionsJson(list: List<PracticeQuestion>): String {
        val arr = JSONArray()
        list.forEach { q ->
            arr.put(JSONObject().apply {
                put("number", q.number)
                put("question", q.question)
                put("options", JSONArray(q.options))
                put("correctIndex", q.correctIndex)
                put("explanation", q.explanation)
            })
        }
        return arr.toString()
    }

    private fun parseQuestionsJson(raw: String): List<PracticeQuestion> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            val optsArr = obj.getJSONArray("options")
            PracticeQuestion(
                number = obj.optInt("number", i + 1),
                question = obj.getString("question"),
                options = (0 until optsArr.length()).map { optsArr.getString(it) },
                correctIndex = obj.getInt("correctIndex"),
                explanation = obj.optString("explanation", "")
            )
        }
    }.getOrElse { emptyList() }

    private fun serializeAnswersJson(map: Map<Int, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.toString(), v) }
        return obj.toString()
    }

    private fun parseAnswersJson(raw: String): Map<Int, Int> = runCatching {
        val obj = JSONObject(raw)
        val out = mutableMapOf<Int, Int>()
        obj.keys().forEach { key ->
            key.toIntOrNull()?.let { qIdx -> out[qIdx] = obj.getInt(key) }
        }
        out
    }.getOrElse { emptyMap() }

    override fun onCleared() {
        super.onCleared()
        examTimerJob?.cancel()
    }
}
