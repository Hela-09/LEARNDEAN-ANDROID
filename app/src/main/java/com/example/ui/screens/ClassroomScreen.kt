package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.ClassroomLessonStage
import com.example.data.model.ClassroomSession
import com.example.ui.theme.ChalkCyan
import com.example.ui.theme.ChalkMuted
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChalkYellow
import com.example.ui.theme.ChalkboardBackground
import com.example.ui.theme.ChalkboardFrame
import com.example.ui.theme.ChalkboardSurface
import com.example.ui.viewmodel.ClassroomUiState
import com.example.ui.viewmodel.ClassroomViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClassroomScreen(
    innerPadding: PaddingValues,
    viewModel: ClassroomViewModel,
    historyState: UiState<List<ClassroomSession>>,
    isOnline: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var questionInput by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var speechError by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.voiceController.startListening(
                onResult = { spoken -> questionInput = spoken },
                onError = { err -> speechError = err }
            )
        } else {
            speechError = "Microphone permission was denied. You can type your question directly below."
        }
    }

    val containerModifier = if (state.isFullScreen) {
        Modifier
            .fillMaxSize()
            .background(ChalkboardBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    } else {
        Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(ChalkboardBackground)
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Classroom Header Bar
            ClassroomHeaderBar(
                state = state,
                isSpeaking = voiceState.isSpeaking,
                onToggleVoiceSheet = { showVoiceSheet = true },
                onToggleHistorySheet = { showHistorySheet = true },
                onToggleFullScreen = { viewModel.toggleFullScreen() },
                onToggleSpeak = {
                    if (voiceState.isSpeaking) viewModel.voiceController.stopSpeaking()
                    else viewModel.speakLatestSection()
                }
            )

            // 4-Stage Lesson Progress Indicator
            LessonStageStrip(currentStage = state.currentStage, isEnded = state.isClassEnded)

            if (!isOnline) {
                Surface(
                    color = ChalkboardSurface,
                    border = BorderStroke(1.dp, ChalkYellow.copy(alpha = 0.6f)),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Offline: New AI Classroom teaching requires internet. Previously saved lessons can still be opened from History.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChalkYellow,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Persistent Chalkboard Writing Surface
            val listState = rememberLazyListState()
            LaunchedEffect(state.boardSections.size, state.streamingDraft.length) {
                val totalItems = state.boardSections.size + (if (state.streamingDraft.isNotBlank()) 1 else 0)
                if (totalItems > 0) {
                    listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
                }
            }

            Surface(
                color = ChalkboardSurface,
                border = BorderStroke(2.dp, ChalkboardFrame),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("classroom_chalkboard_surface")
            ) {
                if (state.boardSections.isEmpty() && state.streamingDraft.isBlank() && !state.isGenerating) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${state.subject} • ${state.examOrLevel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChalkYellow
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.topic,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ChalkWhite
                        )
                        if (state.subtopic.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Subtopic: ${state.subtopic}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChalkMuted
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Tap Start Lesson to begin structured chalkboard instruction with Teacher Dean.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChalkCyan
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.boardSections) { section ->
                            Text(
                                text = section,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ChalkWhite
                            )
                        }
                        if (state.streamingDraft.isNotBlank()) {
                            item {
                                Text(
                                    text = state.streamingDraft,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ChalkWhite.copy(alpha = 0.92f)
                                )
                            }
                        }
                        if (state.isGenerating) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = ChalkYellow,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Writing on chalkboard…",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChalkYellow
                                    )
                                }
                            }
                        }
                        if (state.isClassEnded) {
                            item {
                                Surface(
                                    color = ChalkboardBackground,
                                    border = BorderStroke(1.dp, ChalkCyan),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = ChalkCyan
                                            )
                                            Text(
                                                text = "Class Ended — Saved to History",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ChalkCyan
                                            )
                                        }
                                        Text(
                                            text = "Your chalkboard lesson, assignment, and summary have been preserved.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChalkMuted
                                        )
                                        Button(
                                            onClick = { viewModel.continueTodaysLesson() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ChalkYellow,
                                                contentColor = ChalkboardBackground
                                            ),
                                            modifier = Modifier.testTag("classroom_continue_today_button")
                                        ) {
                                            Text("Continue Today's Lesson")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Status / Error Feedback
            state.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFB4AB)
                )
            }
            speechError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChalkYellow
                )
            }
            state.infoMessage?.let { info ->
                Text(
                    text = info,
                    style = MaterialTheme.typography.labelSmall,
                    color = ChalkCyan
                )
            }

            // Classroom Controls Row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.startOrContinueLesson() },
                    enabled = !state.isGenerating && !state.isClassEnded,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChalkYellow,
                        contentColor = ChalkboardBackground
                    ),
                    modifier = Modifier.testTag("classroom_start_continue_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        when {
                            state.boardSections.isEmpty() -> "Start Lesson"
                            state.isPaused -> "Resume Lesson"
                            else -> "Continue Lesson"
                        }
                    )
                }

                if (!state.isPaused && state.boardSections.isNotEmpty() && !state.isClassEnded) {
                    FilledTonalButton(
                        onClick = { viewModel.pauseLesson() },
                        modifier = Modifier.testTag("classroom_pause_button")
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pause")
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.stopLesson() },
                    enabled = state.isGenerating || voiceState.isSpeaking || state.boardSections.isNotEmpty(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFB4AB)),
                    border = BorderStroke(1.dp, Color(0xFFFFB4AB)),
                    modifier = Modifier.testTag("classroom_stop_button")
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stop")
                }
            }

            // Ask Teacher Input + Speech Mic
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = questionInput,
                    onValueChange = { questionInput = it },
                    placeholder = { Text("Ask Teacher Dean a question…", color = ChalkMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ChalkWhite,
                        unfocusedTextColor = ChalkWhite,
                        focusedBorderColor = ChalkYellow,
                        unfocusedBorderColor = ChalkMuted.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("classroom_question_input")
                )
                IconButton(
                    onClick = {
                        speechError = null
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            viewModel.voiceController.startListening(
                                onResult = { spoken -> questionInput = spoken },
                                onError = { err -> speechError = err }
                            )
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.testTag("classroom_mic_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Ask by voice",
                        tint = if (voiceState.isListening) ChalkYellow else ChalkWhite
                    )
                }
                IconButton(
                    onClick = {
                        val q = questionInput.trim()
                        if (q.isNotBlank()) {
                            questionInput = ""
                            viewModel.askTeacherQuestion(q)
                        }
                    },
                    enabled = questionInput.isNotBlank(),
                    modifier = Modifier.testTag("classroom_send_question_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send question",
                        tint = ChalkYellow
                    )
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Classroom Session History",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                val sessions = (historyState as? UiState.Success)?.data.orEmpty()
                if (sessions.isEmpty()) {
                    Text(
                        text = "No completed or saved classroom lessons yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            Card(
                                onClick = {
                                    viewModel.restoreSavedSession(session)
                                    showHistorySheet = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${session.subject}: ${session.topic}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${session.examOrLevel} • ${session.status} • Stage ${session.currentStage}/4 • ${session.durationMinutes}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showVoiceSheet) {
        AlertDialog(
            onDismissRequest = { showVoiceSheet = false },
            title = { Text("Classroom Voice & Audio") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    voiceState.voiceStatusMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall)
                    }
                    if (voiceState.availableVoices.isEmpty()) {
                        Text(
                            text = "No offline English Text-to-Speech voices detected on this device.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        voiceState.availableVoices.forEach { option ->
                            val isSelected = option.name == voiceState.selectedVoiceName
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                onClick = { viewModel.selectAndPreviewVoice(option) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = option.localeTag,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Text("Preview", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceSheet = false }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun ClassroomHeaderBar(
    state: ClassroomUiState,
    isSpeaking: Boolean,
    onToggleVoiceSheet: () -> Unit,
    onToggleHistorySheet: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onToggleSpeak: () -> Unit
) {
    val mins = state.elapsedSeconds / 60
    val secs = state.elapsedSeconds % 60
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${state.subject} • ${state.examOrLevel}",
                style = MaterialTheme.typography.labelMedium,
                color = ChalkYellow
            )
            Text(
                text = state.topic,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ChalkWhite
            )
            Text(
                text = "Time: %02d:%02d".format(mins, secs),
                style = MaterialTheme.typography.labelSmall,
                color = ChalkMuted
            )
        }
        Row {
            IconButton(onClick = onToggleSpeak) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isSpeaking) "Stop reading aloud" else "Read chalkboard aloud",
                    tint = if (isSpeaking) ChalkYellow else ChalkWhite
                )
            }
            IconButton(onClick = onToggleVoiceSheet) {
                Icon(
                    imageVector = Icons.Filled.RecordVoiceOver,
                    contentDescription = "Select and preview teacher voice",
                    tint = ChalkWhite
                )
            }
            IconButton(onClick = onToggleHistorySheet) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = "Classroom history",
                    tint = ChalkWhite
                )
            }
            IconButton(
                onClick = onToggleFullScreen,
                modifier = Modifier.testTag("classroom_fullscreen_button")
            ) {
                Icon(
                    imageVector = if (state.isFullScreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                    contentDescription = if (state.isFullScreen) "Exit full screen" else "Full screen",
                    tint = ChalkWhite
                )
            }
        }
    }
}

@Composable
private fun LessonStageStrip(currentStage: ClassroomLessonStage, isEnded: Boolean) {
    val progress = if (isEnded) 1f else currentStage.stepNumber / 4f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Stage ${currentStage.stepNumber}/4: ${currentStage.title}",
                style = MaterialTheme.typography.labelSmall,
                color = ChalkCyan
            )
            Text(
                text = if (isEnded) "Completed" else "Active Class",
                style = MaterialTheme.typography.labelSmall,
                color = ChalkYellow
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = ChalkYellow,
            trackColor = ChalkboardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}
