package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.curriculum.SyllabusSubject
import com.example.data.curriculum.SyllabusTopic
import com.example.data.model.Bookmark
import com.example.data.model.ExamType
import com.example.data.model.PracticeDifficulty
import androidx.compose.material.icons.filled.BookmarkAdd
import com.example.data.model.MistakeEntry
import com.example.data.model.SavedQuestion
import com.example.data.model.PracticeResult
import com.example.data.model.StudyActivity
import com.example.data.model.UserProfile
import com.example.ui.viewmodel.PracticePhase
import com.example.ui.viewmodel.StudyPracticeViewModel
import com.example.ui.viewmodel.UiState
import kotlin.math.roundToInt

enum class StudyTab(val label: String) {
    PRACTICE("AI Practice"),
    FLASHCARDS("Flashcards"),
    ANALYTICS("Analytics"),
    MISTAKES("Mistakes"),
    SAVED_QUESTIONS("Saved Qs"),
    BOOKMARKS("Bookmarks"),
    HISTORY("History & Goals")
}

@Composable
fun StudyScreen(
    innerPadding: PaddingValues,
    initialTab: StudyTab = StudyTab.PRACTICE,
    viewModel: StudyPracticeViewModel,
    profileState: UiState<UserProfile?>,
    bookmarksState: UiState<List<Bookmark>>,
    practiceResultsState: UiState<List<PracticeResult>>,
    activitiesState: UiState<List<StudyActivity>>,
    mistakesState: UiState<List<MistakeEntry>>,
    savedQuestionsState: UiState<List<SavedQuestion>>,
    isOnline: Boolean,
    onToggleBookmark: (SyllabusSubject, SyllabusTopic) -> Unit,
    onOpenTopicInClassroom: (SyllabusSubject, SyllabusTopic) -> Unit,
    onMarkMistakeReviewed: (String, Boolean) -> Unit,
    onDeleteMistake: (String) -> Unit,
    onDeleteSavedQuestion: (String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val flashcardState by viewModel.flashcardState.collectAsStateWithLifecycle()
    val interrupted by viewModel.interruptedPractice.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize()
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                edgePadding = 12.dp
            ) {
                StudyTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.label) },
                        modifier = Modifier.testTag("study_tab_${tab.name.lowercase()}")
                    )
                }
            }

            when (selectedTab) {
                StudyTab.PRACTICE -> {
                    PracticeTabContent(
                        practiceState = practiceState,
                        interrupted = interrupted,
                        isOnline = isOnline,
                        viewModel = viewModel
                    )
                }
                StudyTab.FLASHCARDS -> {
                    FlashcardsTabContent(
                        flashcardState = flashcardState,
                        defaultSubject = practiceState.subject,
                        defaultTopic = practiceState.topic,
                        defaultExamOrLevel = practiceState.schoolLevel,
                        isOnline = isOnline,
                        viewModel = viewModel
                    )
                }
                StudyTab.ANALYTICS -> {
                    AnalyticsTabContent(
                        practiceResultsState = practiceResultsState,
                        mistakesState = mistakesState,
                        profileState = profileState
                    )
                }
                StudyTab.MISTAKES -> {
                    MistakeNotebookTabContent(
                        mistakesState = mistakesState,
                        onMarkReviewed = onMarkMistakeReviewed,
                        onDeleteMistake = onDeleteMistake
                    )
                }
                StudyTab.SAVED_QUESTIONS -> {
                    SavedQuestionsTabContent(
                        savedQuestionsState = savedQuestionsState,
                        onDeleteSavedQuestion = onDeleteSavedQuestion
                    )
                }
                StudyTab.BOOKMARKS -> {
                    BookmarksTabContent(
                        bookmarksState = bookmarksState,
                        onToggleBookmark = onToggleBookmark,
                        onOpenTopicInClassroom = onOpenTopicInClassroom
                    )
                }
                StudyTab.HISTORY -> {
                    HistoryAndGoalsTabContent(
                        profileState = profileState,
                        practiceResultsState = practiceResultsState,
                        activitiesState = activitiesState
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeTabContent(
    practiceState: com.example.ui.viewmodel.PracticeUiState,
    interrupted: com.example.data.local.CachedPracticeSessionEntity?,
    isOnline: Boolean,
    viewModel: StudyPracticeViewModel
) {
    var showIncompleteConfirm by remember { mutableStateOf(false) }

    when (practiceState.phase) {
        PracticePhase.CONFIG -> {
            val subjectSuggestions = remember(practiceState.examType) {
                NigerianCurriculumRepository.allSubjects
                    .filter {
                        when (practiceState.examType) {
                            ExamType.JAMB -> it.category.name == "JAMB"
                            ExamType.WAEC -> it.category.name == "WAEC"
                            ExamType.NECO -> it.category.name == "NECO"
                            ExamType.SCHOOL -> it.category.name in setOf("PRIMARY", "JSS", "SSS")
                        }
                    }
                    .map { it.name }
                    .distinct()
                    .take(8)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (interrupted != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Resume Unfinished CBT Session",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${interrupted.subject} • ${interrupted.topic}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { viewModel.resumeInterruptedSession(interrupted) },
                                    modifier = Modifier.testTag("practice_resume_button")
                                ) {
                                    Text("Resume")
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Original AI Practice Builder",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Fresh syllabus-aligned questions generated uniquely for your exam level and topic — never repeated from stale question dumps.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!isOnline) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Offline: Internet connection is required to generate new AI Practice questions.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Text("Exam / Track", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExamType.entries.forEach { exam ->
                                    FilterChip(
                                        selected = practiceState.examType == exam,
                                        onClick = {
                                            val defaultLevel = when (exam) {
                                                ExamType.JAMB -> "JAMB UTME"
                                                ExamType.WAEC -> "WAEC SSCE"
                                                ExamType.NECO -> "NECO SSCE"
                                                ExamType.SCHOOL -> "SSS 3"
                                            }
                                            viewModel.configurePractice(examType = exam, schoolLevel = defaultLevel)
                                        },
                                        label = { Text(exam.displayName) }
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (practiceState.examType == ExamType.JAMB) {
                                            "JAMB CBT Exam Timer: 120 min • Recommended Subject Study Goal: 40 min"
                                        } else {
                                            "Practice Timer: ${(practiceState.requestedCount * 90 / 60).coerceAtLeast(10)} min • Study Goal: 40 min"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Text("Quick Subject Picks", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                subjectSuggestions.forEach { subj ->
                                    AssistChip(
                                        onClick = {
                                            val firstTopic = NigerianCurriculumRepository.allSubjects
                                                .firstOrNull { it.name.equals(subj, ignoreCase = true) }
                                                ?.topics?.firstOrNull()?.title ?: practiceState.topic
                                            viewModel.configurePractice(subject = subj, topic = firstTopic)
                                        },
                                        label = { Text(subj) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = practiceState.subject,
                                onValueChange = { viewModel.configurePractice(subject = it) },
                                label = { Text("Subject") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = practiceState.topic,
                                onValueChange = { viewModel.configurePractice(topic = it) },
                                label = { Text("Topic") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Difficulty", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PracticeDifficulty.entries.forEach { diff ->
                                    FilterChip(
                                        selected = practiceState.difficulty == diff,
                                        onClick = { viewModel.configurePractice(difficulty = diff) },
                                        label = { Text(diff.label) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Question Count", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "${practiceState.requestedCount} questions (max 60)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = practiceState.requestedCount.toFloat(),
                                onValueChange = {
                                    viewModel.configurePractice(count = it.roundToInt().coerceIn(5, 60))
                                },
                                valueRange = 5f..60f,
                                steps = 10,
                                modifier = Modifier.testTag("practice_count_slider")
                            )

                            practiceState.errorMessage?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Button(
                                onClick = { viewModel.startNewAiPractice() },
                                enabled = isOnline && practiceState.subject.isNotBlank() && practiceState.topic.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("practice_start_button")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Start AI Practice (${practiceState.requestedCount} Questions)")
                            }
                        }
                    }
                }
            }
        }

        PracticePhase.GENERATING -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Crafting ${practiceState.requestedCount} ${practiceState.examType.displayName} Questions…",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${practiceState.subject} • ${practiceState.topic} (${practiceState.difficulty.label})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        PracticePhase.IN_PROGRESS -> {
            val questions = practiceState.questions
            val qIndex = practiceState.currentQuestionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
            val currentQ = questions.getOrNull(qIndex)
            val mins = practiceState.remainingSeconds / 60
            val secs = practiceState.remainingSeconds % 60
            val answeredCount = practiceState.selectedAnswers.size

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${practiceState.subject} • Q${qIndex + 1}/${questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$answeredCount of ${questions.size} answered",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = "%02d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Quick question jump strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(questions) { idx, _ ->
                        val isCurrent = idx == qIndex
                        val isAnswered = practiceState.selectedAnswers.containsKey(idx)
                        Surface(
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                isAnswered -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .size(38.dp)
                                .clickable { viewModel.goToQuestion(idx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        isCurrent -> MaterialTheme.colorScheme.onPrimary
                                        isAnswered -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                if (currentQ != null) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            var savedInSession by remember(qIndex) { mutableStateOf(false) }
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Question ${qIndex + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        TextButton(
                                            onClick = {
                                                savedInSession = true
                                                viewModel.saveQuestionBookmark(
                                                    currentQ,
                                                    practiceState.subject,
                                                    practiceState.topic,
                                                    practiceState.examType.displayName
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save question", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (savedInSession) "Saved" else "Save Question")
                                        }
                                    }
                                    Text(
                                        text = currentQ.question,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        itemsIndexed(currentQ.options) { optIdx, optText ->
                            val isSelected = practiceState.selectedAnswers[qIndex] == optIdx
                            val letter = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectAnswer(qIndex, optIdx) }
                                    .testTag("practice_option_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = letter,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousQuestion() },
                        enabled = qIndex > 0
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Prev")
                    }

                    Button(
                        onClick = {
                            if (answeredCount < questions.size) {
                                showIncompleteConfirm = true
                            } else {
                                viewModel.submitPracticeSession()
                            }
                        },
                        modifier = Modifier.testTag("practice_submit_button")
                    ) {
                        Text("Submit CBT")
                    }

                    OutlinedButton(
                        onClick = { viewModel.nextQuestion() },
                        enabled = qIndex < questions.lastIndex
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        PracticePhase.REVIEW -> {
            val questions = practiceState.questions
            val correctCount = questions.indices.count { idx ->
                practiceState.selectedAnswers[idx] == questions[idx].correctIndex
            }
            val pct = if (questions.isNotEmpty()) ((correctCount.toFloat() / questions.size) * 100).roundToInt() else 0

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "CBT Review: $correctCount / ${questions.size} ($pct%)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${practiceState.subject} • ${practiceState.topic} • ${practiceState.examType.displayName}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = { viewModel.returnToPracticeConfig() },
                                modifier = Modifier.testTag("practice_new_session_button")
                            ) {
                                Text("Start Another Practice")
                            }
                        }
                    }
                }

                itemsIndexed(questions) { idx, q ->
                    val chosen = practiceState.selectedAnswers[idx]
                    val isCorrect = chosen == q.correctIndex
                    val statusLabel = when {
                        chosen == null -> "Unanswered"
                        isCorrect -> "Correct"
                        else -> "Incorrect"
                    }
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    var savedReview by remember(idx) { mutableStateOf(false) }
                                    IconButton(
                                        onClick = {
                                            savedReview = true
                                            viewModel.saveQuestionBookmark(
                                                q,
                                                practiceState.subject,
                                                practiceState.topic,
                                                practiceState.examType.displayName
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (savedReview) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                                            contentDescription = "Save question",
                                            tint = if (savedReview) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AssistChip(
                                        onClick = {},
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text(statusLabel) }
                                    )
                                }
                            }
                            Text(q.question, style = MaterialTheme.typography.bodyMedium)
                            if (chosen != null && chosen != q.correctIndex) {
                                Text(
                                    text = "Your answer: ${q.options.getOrNull(chosen).orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Text(
                                text = "Correct answer: ${q.options.getOrNull(q.correctIndex).orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (q.explanation.isNotBlank()) {
                                Text(
                                    text = "Explanation: ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showIncompleteConfirm) {
        val remaining = practiceState.questions.size - practiceState.selectedAnswers.size
        AlertDialog(
            onDismissRequest = { showIncompleteConfirm = false },
            title = { Text("Submit Incomplete CBT?") },
            text = {
                Text("You still have $remaining unanswered question(s). Unanswered items will be marked clearly during review.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showIncompleteConfirm = false
                        viewModel.submitPracticeSession()
                    }
                ) {
                    Text("Submit Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIncompleteConfirm = false }) {
                    Text("Continue Answering")
                }
            }
        )
    }
}

@Composable
private fun FlashcardsTabContent(
    flashcardState: com.example.ui.viewmodel.FlashcardDeckState,
    defaultSubject: String,
    defaultTopic: String,
    defaultExamOrLevel: String,
    isOnline: Boolean,
    viewModel: StudyPracticeViewModel
) {
    var subjectInput by remember(defaultSubject) { mutableStateOf(defaultSubject) }
    var topicInput by remember(defaultTopic) { mutableStateOf(defaultTopic) }
    val cards = flashcardState.cards
    val currentCard = cards.getOrNull(flashcardState.currentIndex)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "AI Active-Recall Flashcards",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = subjectInput,
                            onValueChange = { subjectInput = it },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = topicInput,
                            onValueChange = { topicInput = it },
                            label = { Text("Topic") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            viewModel.generateAiFlashcards(defaultExamOrLevel, subjectInput, topicInput)
                        },
                        enabled = isOnline && !flashcardState.isGenerating && subjectInput.isNotBlank() && topicInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flashcards_generate_button")
                    ) {
                        if (flashcardState.isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Generating 8 Cards…")
                        } else {
                            Icon(Icons.Filled.Style, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Flashcards")
                        }
                    }
                    flashcardState.statusMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    flashcardState.errorMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (currentCard == null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No flashcards in your deck yet. Generate a deck above or launch Flashcards directly from any Library topic.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = if (flashcardState.isFlipped) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.flipFlashcard() }
                        .testTag("flashcard_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${currentCard.subject} • ${flashcardState.currentIndex + 1}/${cards.size}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "Mastery ${currentCard.masteryLevel}/5",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (flashcardState.isFlipped) "ANSWER" else "QUESTION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (flashcardState.isFlipped) currentCard.answer else currentCard.question,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        FilledTonalButton(onClick = { viewModel.flipFlashcard() }) {
                            Icon(Icons.Filled.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (flashcardState.isFlipped) "Show Question" else "Show Answer")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousFlashcard() },
                        enabled = flashcardState.currentIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Previous")
                    }
                    OutlinedButton(
                        onClick = { viewModel.markFlashcardMastered(false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Review Again")
                    }
                    Button(
                        onClick = { viewModel.markFlashcardMastered(true) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Mastered")
                    }
                    OutlinedButton(
                        onClick = { viewModel.nextFlashcard() },
                        enabled = flashcardState.currentIndex < cards.lastIndex,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarksTabContent(
    bookmarksState: UiState<List<Bookmark>>,
    onToggleBookmark: (SyllabusSubject, SyllabusTopic) -> Unit,
    onOpenTopicInClassroom: (SyllabusSubject, SyllabusTopic) -> Unit
) {
    when (bookmarksState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text(bookmarksState.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is UiState.Success -> {
            val bookmarks = bookmarksState.data
            if (bookmarks.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No bookmarks yet. Tap the bookmark icon on any topic in Library to save it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookmarks, key = { it.id }) { bm ->
                        val matched = remember(bm.topicId) {
                            NigerianCurriculumRepository.findTopicById(bm.topicId)
                        }
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bm.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${bm.subject} • ${bm.examOrLevel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (matched != null) {
                                    IconButton(
                                        onClick = { onOpenTopicInClassroom(matched.first, matched.second) }
                                    ) {
                                        Icon(Icons.Filled.School, contentDescription = "Open in Classroom")
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(matched.first, matched.second) }
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove bookmark")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryAndGoalsTabContent(
    profileState: UiState<UserProfile?>,
    practiceResultsState: UiState<List<PracticeResult>>,
    activitiesState: UiState<List<StudyActivity>>
) {
    val profile = (profileState as? UiState.Success)?.data
    val results = (practiceResultsState as? UiState.Success)?.data.orEmpty()
    val activities = (activitiesState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val goal = (profile?.dailyGoalMinutes ?: 40L).coerceAtLeast(10L)
            val mins = profile?.totalStudyMinutes ?: 0L
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Daily Study Goal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$mins / $goal minutes completed • ${profile?.completedPracticesCount ?: 0} practice runs • ${profile?.completedLessonsCount ?: 0} lessons",
                        style = MaterialTheme.typography.bodySmall
                    )
                    LinearProgressIndicator(
                        progress = { (mins.toFloat() / goal.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "Recent CBT Practice Results",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (results.isEmpty()) {
            item {
                Text(
                    text = "No completed practice runs yet. Complete an AI Practice quiz to view your score history here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(results, key = { it.id }) { res ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${res.subject}: ${res.topic}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${res.examType} • ${res.summaryText ?: "${res.correctCount}/${res.totalQuestions}"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Study Activity Timeline",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (activities.isEmpty()) {
            item {
                Text(
                    text = "No study activity logged yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(activities.take(15), key = { it.id }) { act ->
                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(act.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("${act.subject} • ${act.examOrLevel}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${act.minutesSpent}m", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
