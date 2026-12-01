package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.curriculum.SyllabusSubject
import com.example.data.curriculum.SyllabusTopic
import com.example.data.model.ClassroomSession
import com.example.data.model.ExamType
import com.example.data.model.MistakeEntry
import com.example.data.model.PracticeResult
import com.example.data.model.StudyActivity
import com.example.data.model.StudyPlanItem
import com.example.data.model.UserProfile
import com.example.data.preferences.LocalAppPreferences
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    innerPadding: PaddingValues,
    profileState: UiState<UserProfile?>,
    classroomHistoryState: UiState<List<ClassroomSession>>,
    practiceResultsState: UiState<List<PracticeResult>>,
    activitiesState: UiState<List<StudyActivity>>,
    studyPlansState: UiState<List<StudyPlanItem>>,
    mistakesState: UiState<List<MistakeEntry>>,
    localPrefs: LocalAppPreferences,
    isOnline: Boolean,
    onOpenLibrary: (CurriculumCategory) -> Unit,
    onOpenClassroom: () -> Unit,
    onOpenTopicInClassroom: (SyllabusSubject, SyllabusTopic) -> Unit,
    onResumeClassroomSession: (ClassroomSession) -> Unit,
    onOpenPracticePreset: (ExamType) -> Unit,
    onOpenStudy: () -> Unit,
    onOpenNotesUpload: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenSettings: () -> Unit,
    onTogglePlanCompleted: (StudyPlanItem) -> Unit,
    onUpdateExamTarget: (label: String, dateMillis: Long) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val sessions = (classroomHistoryState as? UiState.Success)?.data.orEmpty()
    val practices = (practiceResultsState as? UiState.Success)?.data.orEmpty()
    val activities = (activitiesState as? UiState.Success)?.data.orEmpty()
    val plans = (studyPlansState as? UiState.Success)?.data.orEmpty()
    val mistakes = (mistakesState as? UiState.Success)?.data.orEmpty()

    var showCountdownDialog by remember { mutableStateOf(false) }

    val weakSubjects = remember(mistakes) {
        mistakes.filter { !it.reviewed }.map { it.subject }.distinct()
    }
    val recommendedTopics = remember(profile?.schoolLevel, profile?.targetExam, weakSubjects) {
        NigerianCurriculumRepository.recommendedTopicsFor(
            schoolLevel = profile?.schoolLevel ?: "SSS 3",
            targetExam = profile?.targetExam ?: "JAMB",
            weakSubjects = weakSubjects,
            limit = 6
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Welcome & Learner Header with Official LearnDean Logo
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_learndean_logo_1796048959710),
                                contentDescription = "LearnDean Official Logo",
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome back, ${profile?.displayName ?: "Learner"}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${profile?.schoolLevel ?: "SSS 3"} • Target: ${profile?.targetExam ?: "JAMB"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            FilledTonalButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("home_profile_button")
                            ) {
                                Text("Profile")
                            }
                        }

                        // Study Reminder Preference Chip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistChip(
                                onClick = onOpenSettings,
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (localPrefs.notificationsEnabled) {
                                            Icons.Filled.NotificationsActive
                                        } else {
                                            Icons.Filled.NotificationsOff
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    val label = if (localPrefs.notificationsEnabled) {
                                        "Reminder: %02d:%02d daily".format(localPrefs.reminderHour, localPrefs.reminderMinute)
                                    } else {
                                        "Reminders off"
                                    }
                                    Text(label)
                                }
                            )
                            if (weakSubjects.isNotEmpty()) {
                                AssistChip(
                                    onClick = onOpenStudy,
                                    label = { Text("${mistakes.count { !it.reviewed }} mistakes to review") }
                                )
                            }
                        }

                        if (!isOnline) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "Offline mode: Saved lessons, cached notes, and curriculum remain ready.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Real User-Set Exam Countdown Card (never fabricated dates)
            item {
                val targetDateMillis = profile?.examTargetDateMillis ?: 0L
                val targetLabel = profile?.examTargetLabel?.takeIf { it.isNotBlank() }
                    ?: profile?.targetExam
                    ?: "Target Exam"
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Event,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                            Column {
                                if (targetDateMillis > 0L) {
                                    val diffDays = TimeUnit.MILLISECONDS.toDays(targetDateMillis - System.currentTimeMillis())
                                    val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(targetDateMillis))
                                    Text(
                                        text = when {
                                            diffDays > 0L -> "$diffDays day(s) to $targetLabel"
                                            diffDays == 0L -> "$targetLabel is today!"
                                            else -> "$targetLabel date passed ($formattedDate)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Exam date: $formattedDate",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = "Exam Countdown Not Set",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Pick your actual $targetLabel date to track days remaining.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { showCountdownDialog = true },
                            modifier = Modifier.testTag("home_exam_countdown_button")
                        ) {
                            Text(if (targetDateMillis > 0L) "Edit" else "Set Date")
                        }
                    }
                }
            }

            // Real Study Progress & Goal Card
            item {
                val goalMinutes = (profile?.dailyGoalMinutes ?: 40L).coerceAtLeast(10L)
                val totalMinutes = profile?.totalStudyMinutes ?: 0L
                val goalProgress = (totalMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
                val lessonsCount = profile?.completedLessonsCount ?: 0L
                val practiceCount = profile?.completedPracticesCount ?: 0L

                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Study Progress & Goal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$totalMinutes / $goalMinutes min goal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { goalProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatPill(
                                label = "Lessons",
                                value = lessonsCount.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Practices",
                                value = practiceCount.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Study Mins",
                                value = totalMinutes.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Study Plan Summary Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Study Planner",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = onOpenPlanner,
                                modifier = Modifier.testTag("home_open_planner_button")
                            ) {
                                Text("Open Planner")
                            }
                        }
                        if (plans.isEmpty()) {
                            Text(
                                text = "No scheduled tasks yet. Open Planner to organize today's topics and revision minutes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            plans.take(3).forEach { plan ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onTogglePlanCompleted(plan) }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = plan.completed,
                                        onCheckedChange = { onTogglePlanCompleted(plan) }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = plan.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textDecoration = if (plan.completed) TextDecoration.LineThrough else TextDecoration.None,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${plan.subject} • ${plan.targetMinutes}m • ${plan.scheduledLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Continue Learning (only if genuine session exists)
            val latestSession = sessions.firstOrNull()
            if (latestSession != null) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Continue Learning",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${latestSession.subject}: ${latestSession.topic}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${latestSession.examOrLevel} • Stage ${latestSession.currentStage}/4",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Button(
                                onClick = { onResumeClassroomSession(latestSession) },
                                modifier = Modifier.testTag("home_continue_lesson_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Open")
                            }
                        }
                    }
                }
            }

            // Recommended Topics based on Profile & Mistake Notebook
            if (recommendedTopics.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (weakSubjects.isNotEmpty()) {
                                "Recommended for You (Focus & Track)"
                            } else {
                                "Recommended Topics (${profile?.targetExam ?: "JAMB"})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(recommendedTopics, key = { it.second.id }) { (subj, topic) ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier
                                        .width(230.dp)
                                        .clickable { onOpenTopicInClassroom(subj, topic) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${subj.name} • ${subj.levelLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = topic.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Tap to teach in AI Classroom",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Core Navigation Shortcuts (Classroom, Library, Study, Notes Upload)
            item {
                Text(
                    text = "Learning Workspace",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "AI Classroom",
                        subtitle = "Chalkboard teacher",
                        icon = Icons.Filled.School,
                        onClick = onOpenClassroom,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_classroom_shortcut")
                    )
                    QuickActionTile(
                        title = "Library",
                        subtitle = "Syllabi & curriculum",
                        icon = Icons.Filled.MenuBook,
                        onClick = { onOpenLibrary(CurriculumCategory.JAMB) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_library_shortcut")
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Study & Practice",
                        subtitle = "AI quizzes & cards",
                        icon = Icons.Filled.Quiz,
                        onClick = onOpenStudy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_study_shortcut")
                    )
                    QuickActionTile(
                        title = "Notes Upload",
                        subtitle = "PDF, DOC, PPT, IMG",
                        icon = Icons.Filled.CloudUpload,
                        onClick = onOpenNotesUpload,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_notes_shortcut")
                    )
                }
            }

            // Examination Preparation Shortcuts
            item {
                Text(
                    text = "Examination Preparation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExamShortcutCard(
                        title = "JAMB",
                        detail = "120m CBT",
                        onClick = { onOpenPracticePreset(ExamType.JAMB) },
                        modifier = Modifier.weight(1f)
                    )
                    ExamShortcutCard(
                        title = "WAEC",
                        detail = "WASSCE",
                        onClick = { onOpenPracticePreset(ExamType.WAEC) },
                        modifier = Modifier.weight(1f)
                    )
                    ExamShortcutCard(
                        title = "NECO",
                        detail = "SSCE",
                        onClick = { onOpenPracticePreset(ExamType.NECO) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Learning Activity (Real synced data only)
            item {
                Text(
                    text = "Recent Learning Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            when (activitiesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = activitiesState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (activities.isEmpty() && practices.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                    Text(
                                        text = "No activity recorded yet. Start an AI Classroom lesson, explore the Library, or take an AI Practice quiz to see real progress here.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else {
                        items(activities.take(6), key = { it.id }) { item ->
                            val dateStr = item.createdAt?.toDate()?.let {
                                SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(it)
                            } ?: "Just now"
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
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (item.activityType) {
                                                "CLASSROOM" -> Icons.Filled.School
                                                "PRACTICE" -> Icons.Filled.Timer
                                                "NOTES" -> Icons.Filled.CloudUpload
                                                else -> Icons.Filled.Book
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.subject} • ${item.examOrLevel} • $dateStr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AssistChip(
                                        onClick = {},
                                        label = { Text("${item.minutesSpent}m") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCountdownDialog) {
        ExamCountdownDialog(
            initialLabel = profile?.examTargetLabel ?: profile?.targetExam ?: "JAMB UTME",
            initialDateMillis = profile?.examTargetDateMillis ?: 0L,
            onDismiss = { showCountdownDialog = false },
            onSave = { label, millis ->
                onUpdateExamTarget(label, millis)
                showCountdownDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamCountdownDialog(
    initialLabel: String,
    initialDateMillis: Long,
    onDismiss: () -> Unit,
    onSave: (label: String, dateMillis: Long) -> Unit
) {
    var label by remember { mutableStateOf(initialLabel) }
    var selectedDateMillis by remember { mutableStateOf(initialDateMillis) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Exam Target Countdown") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Exam Label (e.g. JAMB UTME)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    val text = if (selectedDateMillis > 0L) {
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(selectedDateMillis))
                    } else {
                        "Pick Exam Date"
                    }
                    Text(text)
                }
                if (selectedDateMillis > 0L) {
                    TextButton(onClick = { onSave(label, 0L) }) {
                        Text("Clear Exam Date")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(label.trim().ifBlank { "Target Exam" }, selectedDateMillis) },
                enabled = selectedDateMillis > 0L
            ) {
                Text("Save Countdown")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis.takeIf { it > 0L }
                ?: (System.currentTimeMillis() + TimeUnit.DAYS.toMillis(30))
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExamShortcutCard(
    title: String,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}
