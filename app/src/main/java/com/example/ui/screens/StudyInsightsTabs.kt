package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MistakeEntry
import com.example.data.model.PracticeResult
import com.example.data.model.SavedQuestion
import com.example.data.model.UserProfile
import com.example.ui.viewmodel.UiState
import kotlin.math.roundToInt

@Composable
fun AnalyticsTabContent(
    practiceResultsState: UiState<List<PracticeResult>>,
    mistakesState: UiState<List<MistakeEntry>>,
    profileState: UiState<UserProfile?>
) {
    val results = (practiceResultsState as? UiState.Success)?.data.orEmpty()
    val mistakes = (mistakesState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    val totalQuestions = results.sumOf { it.totalQuestions }.toInt()
    val totalCorrect = results.sumOf { it.correctCount }.toInt()
    val overallAccuracy = if (totalQuestions > 0) ((totalCorrect.toFloat() / totalQuestions) * 100f).roundToInt() else 0

    val subjectStats = remember(results) {
        results.groupBy { it.subject.ifBlank { "General" } }
            .map { (subject, list) ->
                val qSum = list.sumOf { it.totalQuestions }.toInt().coerceAtLeast(1)
                val cSum = list.sumOf { it.correctCount }.toInt()
                val pct = ((cSum.toFloat() / qSum) * 100f).roundToInt()
                Triple(subject, list.size, pct)
            }
            .sortedByDescending { it.third }
    }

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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Analytics, contentDescription = null)
                        Text(
                            text = "Practice Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsMetricBox("Accuracy", "$overallAccuracy%", Modifier.weight(1f))
                        AnalyticsMetricBox("Quizzes", "${results.size}", Modifier.weight(1f))
                        AnalyticsMetricBox("Questions", "$totalQuestions", Modifier.weight(1f))
                        AnalyticsMetricBox("To Review", "${mistakes.count { !it.reviewed }}", Modifier.weight(1f))
                    }
                    Text(
                        text = "Total study time recorded: ${profile?.totalStudyMinutes ?: 0} mins • Completed lessons: ${profile?.completedLessonsCount ?: 0}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (results.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Complete at least one AI Practice CBT session to unlock subject-by-subject accuracy charts.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "Subject Performance Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(subjectStats, key = { it.first }) { (subject, runs, pct) ->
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
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "$pct% ($runs run${if (runs == 1) "" else "s"})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun MistakeNotebookTabContent(
    mistakesState: UiState<List<MistakeEntry>>,
    onMarkReviewed: (String, Boolean) -> Unit,
    onDeleteMistake: (String) -> Unit
) {
    when (mistakesState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        is UiState.Error -> {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text(mistakesState.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is UiState.Success -> {
            val mistakes = mistakesState.data
            if (mistakes.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No mistakes logged yet! Questions you miss during AI Practice are saved here automatically so you can retry and master them.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(mistakes, key = { it.id }) { entry ->
                        MistakeCard(
                            entry = entry,
                            onMarkReviewed = { onMarkReviewed(entry.id, !entry.reviewed) },
                            onDelete = { onDeleteMistake(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeCard(
    entry: MistakeEntry,
    onMarkReviewed: () -> Unit,
    onDelete: () -> Unit
) {
    var showExplanation by remember { mutableStateOf(false) }
    var retryChoice by remember { mutableStateOf<Int?>(null) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Filled.ErrorOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("${entry.subject} • ${entry.examType}") }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = entry.reviewed, onCheckedChange = { onMarkReviewed() })
                    Text("Reviewed", style = MaterialTheme.typography.labelSmall)
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete mistake")
                    }
                }
            }
            Text(entry.topic, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(entry.question, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)

            entry.options.forEachIndexed { idx, opt ->
                val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }
                val isCorrectChoice = retryChoice == idx && idx.toLong() == entry.correctIndex
                val isWrongChoice = retryChoice == idx && idx.toLong() != entry.correctIndex
                Surface(
                    color = when {
                        isCorrectChoice -> MaterialTheme.colorScheme.primaryContainer
                        isWrongChoice -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isCorrectChoice -> MaterialTheme.colorScheme.primary
                            isWrongChoice -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                    ),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { retryChoice = idx }
                ) {
                    Text(
                        text = "$letter. $opt",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { showExplanation = !showExplanation }) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showExplanation) "Hide Explanation" else "Show Answer & Explanation")
                }
            }

            if (showExplanation) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Correct: ${entry.options.getOrNull(entry.correctIndex.toInt()).orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (entry.explanation.isNotBlank()) {
                            Text(entry.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedQuestionsTabContent(
    savedQuestionsState: UiState<List<SavedQuestion>>,
    onDeleteSavedQuestion: (String) -> Unit
) {
    when (savedQuestionsState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        is UiState.Error -> {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text(savedQuestionsState.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is UiState.Success -> {
            val list = savedQuestionsState.data
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No saved questions yet. Tap the bookmark icon on any question during AI Practice to store it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.id }) { q ->
                        var revealed by remember(q.id) { mutableStateOf(false) }
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AssistChip(
                                        onClick = {},
                                        leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text("${q.subject} • ${q.examType}") }
                                    )
                                    IconButton(onClick = { onDeleteSavedQuestion(q.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove saved question")
                                    }
                                }
                                Text(q.question, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                q.options.forEachIndexed { idx, opt ->
                                    val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }
                                    Text("$letter. $opt", style = MaterialTheme.typography.bodySmall)
                                }
                                OutlinedButton(onClick = { revealed = !revealed }) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (revealed) "Hide Solution" else "Reveal Answer")
                                }
                                if (revealed) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Answer: ${q.options.getOrNull(q.correctIndex.toInt()).orEmpty()}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            if (q.explanation.isNotBlank()) {
                                                Text(q.explanation, style = MaterialTheme.typography.bodySmall)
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
    }
}
