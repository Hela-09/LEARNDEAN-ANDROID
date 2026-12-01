package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.model.UserProfile
import com.example.data.preferences.LocalAppPreferences
import com.example.ui.notifications.StudyNotificationHelper
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.resolveFontFamily
import com.example.ui.viewmodel.UiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile?>,
    onBack: () -> Unit,
    onSaveProfileGoals: (schoolLevel: String, targetExam: String, dailyGoalMinutes: Int) -> Unit,
    onOpenAccountManagement: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    BackHandler(onBack = onBack)
    val profile = (profileState as? UiState.Success)?.data
    var selectedLevel by remember(profile?.schoolLevel) {
        mutableStateOf(profile?.schoolLevel ?: "SSS 3")
    }
    var selectedExam by remember(profile?.targetExam) {
        mutableStateOf(profile?.targetExam ?: "JAMB")
    }
    var goalMinutes by remember(profile?.dailyGoalMinutes) {
        mutableIntStateOf((profile?.dailyGoalMinutes ?: 40L).toInt().coerceIn(15, 120))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learner Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (!profile?.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile?.photoUrl,
                                    contentDescription = "Learner Avatar",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName ?: "LearnDean Learner",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                profile?.email?.let { email ->
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Text(
                                    text = "${profile?.totalStudyMinutes ?: 0} mins studied • ${profile?.completedLessonsCount ?: 0} lessons • ${profile?.completedPracticesCount ?: 0} practices",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Learning Level & Study Goal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text("School Level", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NigerianCurriculumRepository.schoolLevels.forEach { lvl ->
                                    FilterChip(
                                        selected = selectedLevel == lvl,
                                        onClick = { selectedLevel = lvl },
                                        label = { Text(lvl) }
                                    )
                                }
                            }

                            Text("Target Examination", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("JAMB", "WAEC", "NECO", "BECE", "School Mastery").forEach { exam ->
                                    FilterChip(
                                        selected = selectedExam == exam,
                                        onClick = { selectedExam = exam },
                                        label = { Text(exam) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Daily Study Goal", style = MaterialTheme.typography.labelLarge)
                                Text("$goalMinutes minutes / day", color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = goalMinutes.toFloat(),
                                onValueChange = { goalMinutes = it.roundToInt().coerceIn(15, 120) },
                                valueRange = 15f..120f
                            )

                            Button(
                                onClick = {
                                    onSaveProfileGoals(selectedLevel, selectedExam, goalMinutes)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_save_goals_button")
                            ) {
                                Text("Save Profile & Study Goal")
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Account & Security",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Manage email verification, change email or password, link Google/Phone providers, or delete your account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onOpenAccountManagement,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_account_management_button")
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Manage Account & Security")
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Settings")
                        }
                        OutlinedButton(
                            onClick = onOpenAbout,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("About")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: LocalAppPreferences,
    onBack: () -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onFontChange: (AppFontChoice) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onReminderTimeChange: (Int, Int) -> Unit,
    onNotificationChannelsChange: (results: Boolean?, lessons: Boolean?, security: Boolean?) -> Unit,
    onSetAppPin: (String) -> Unit,
    onClearAppPin: () -> Unit,
    onBiometricLockChange: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAccountManagement: () -> Unit,
    onOpenStudyPlanner: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenNotesUpload: () -> Unit,
    onOpenAbout: () -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onNotificationsChange(granted)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Preferences") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ACCOUNT
                item {
                    SettingsSectionHeader("ACCOUNT")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            SettingsNavRow(
                                icon = Icons.Filled.Person,
                                title = "Learner Profile",
                                subtitle = "Class level, target exam & daily minutes goal",
                                onClick = onOpenProfile
                            )
                            SettingsNavRow(
                                icon = Icons.Filled.Security,
                                title = "Account Information & Sign-in Methods",
                                subtitle = "Email verification, password, Google/Phone linking & deletion",
                                onClick = onOpenAccountManagement,
                                testTag = "settings_account_management_button"
                            )
                        }
                    }
                }

                // SECURITY (App PIN + Biometrics)
                item {
                    SettingsSectionHeader("SECURITY")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "LearnDean App PIN Lock",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (prefs.hasAppPin) "Active (4–6 digit PIN protects app launch)"
                                        else "Off — protect your study workspace with a local PIN",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (prefs.hasAppPin) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { showPinDialog = true }) { Text("Change") }
                                        TextButton(onClick = onClearAppPin) { Text("Remove") }
                                    }
                                } else {
                                    Button(
                                        onClick = { showPinDialog = true },
                                        modifier = Modifier.testTag("settings_set_pin_button")
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Set PIN")
                                    }
                                }
                            }

                            if (prefs.hasAppPin) {
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text("Device Biometric / Screen Lock Unlock", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                            Text("Allow fingerprint, face, or device credential alongside PIN.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Switch(
                                        checked = prefs.biometricLockEnabled,
                                        onCheckedChange = onBiometricLockChange
                                    )
                                }
                            }
                        }
                    }
                }

                // LEARNING
                item {
                    SettingsSectionHeader("LEARNING")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            SettingsNavRow(
                                icon = Icons.Filled.CalendarMonth,
                                title = "Study Planner",
                                subtitle = "Daily tasks and scheduled curriculum topics",
                                onClick = onOpenStudyPlanner
                            )
                            SettingsNavRow(
                                icon = Icons.Filled.Bookmark,
                                title = "Saved Resources & Bookmarks",
                                subtitle = "Topics and AI Classroom lessons saved for quick review",
                                onClick = onOpenBookmarks
                            )
                            SettingsNavRow(
                                icon = Icons.Filled.CloudUpload,
                                title = "Notes Upload",
                                subtitle = "PDF, DOC/DOCX, PPT/PPTX, TXT & image study notes",
                                onClick = onOpenNotesUpload
                            )
                        }
                    }
                }

                // APPEARANCE
                item {
                    SettingsSectionHeader("APPEARANCE")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = prefs.themeMode == mode,
                                        onClick = { onThemeChange(mode) },
                                        label = { Text(mode.label) },
                                        modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}")
                                    )
                                }
                            }
                            HorizontalDivider()
                            Text("Typography & Reading Font", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            AppFontChoice.entries.forEach { font ->
                                val selected = prefs.fontChoice == font
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onFontChange(font) }
                                        .testTag("settings_font_${font.name.lowercase()}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = font.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = resolveFontFamily(font)
                                        )
                                        Text(
                                            text = font.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = resolveFontFamily(font)
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Live Reading Preview (${prefs.fontChoice.displayName})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Solve x² + y² = r², verify Δy/Δx = 2x, and compare ₦5,000.00 compound interest at 10³ ÷ 2.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = resolveFontFamily(prefs.fontChoice)
                                    )
                                }
                            }
                        }
                    }
                }

                // NOTIFICATIONS
                item {
                    SettingsSectionHeader("NOTIFICATIONS")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Study Notifications", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Receive study reminders, score alerts, and security updates.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = prefs.notificationsEnabled,
                                    onCheckedChange = { enabled ->
                                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !StudyNotificationHelper.hasNotificationPermission(context)
                                        ) {
                                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onNotificationsChange(enabled)
                                        }
                                    }
                                )
                            }

                            if (prefs.notificationsEnabled) {
                                Text("Preferred Daily Study Reminder Time", style = MaterialTheme.typography.labelLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "07:00" to (7 to 0),
                                        "16:00" to (16 to 0),
                                        "18:00" to (18 to 0),
                                        "20:30" to (20 to 30)
                                    ).forEach { (label, hm) ->
                                        val isCurrent = prefs.reminderHour == hm.first && prefs.reminderMinute == hm.second
                                        FilterChip(
                                            selected = isCurrent,
                                            onClick = { onReminderTimeChange(hm.first, hm.second) },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                                HorizontalDivider()
                                NotificationToggleRow(
                                    label = "Practice Results & Score Alerts",
                                    checked = prefs.notifyResults,
                                    onCheckedChange = { onNotificationChannelsChange(it, null, null) }
                                )
                                NotificationToggleRow(
                                    label = "Classroom Recommendations",
                                    checked = prefs.notifyLessons,
                                    onCheckedChange = { onNotificationChannelsChange(null, it, null) }
                                )
                                NotificationToggleRow(
                                    label = "Account Security Alerts",
                                    checked = prefs.notifySecurity,
                                    onCheckedChange = { onNotificationChannelsChange(null, null, it) }
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Open Notification Centre")
                            }
                        }
                    }
                }

                // HELP & ABOUT
                item {
                    SettingsSectionHeader("HELP & ABOUT")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            SettingsNavRow(
                                icon = Icons.AutoMirrored.Filled.HelpOutline,
                                title = "Help & Support",
                                subtitle = "FAQs for Classroom, JAMB/WAEC/NECO Library & Notes",
                                onClick = { showHelpDialog = true }
                            )
                            SettingsNavRow(
                                icon = Icons.Filled.BugReport,
                                title = "Report a Problem",
                                subtitle = "Send bug details or feedback with app version 8.2 V",
                                onClick = { showReportDialog = true }
                            )
                            SettingsNavRow(
                                icon = Icons.Filled.Info,
                                title = "About LearnDean, Privacy & Terms",
                                subtitle = "Version 8.2 V (Build 82) & official links",
                                onClick = onOpenAbout
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showSignOutDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        SetAppPinDialog(
            onDismiss = { showPinDialog = false },
            onSave = { pin ->
                onSetAppPin(pin)
                showPinDialog = false
            }
        )
    }

    if (showHelpDialog) {
        HelpSupportDialog(onDismiss = { showHelpDialog = false })
    }

    if (showReportDialog) {
        ReportProblemDialog(onDismiss = { showReportDialog = false })
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out of LearnDean?") },
            text = { Text("Your synced progress, bookmarks, notes, and lessons remain safe in your LearnDean account.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    }
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
    )
}

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val mod = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(12.dp)
    Row(
        modifier = if (testTag != null) mod.testTag(testTag) else mod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NotificationToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SetAppPinDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set LearnDean App PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Enter a 4 to 6 digit numeric PIN used to lock LearnDean on this device.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                    label = { Text("New PIN (4–6 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("Confirm PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        pin.length !in 4..6 -> err = "PIN must be 4 to 6 digits."
                        pin != confirmPin -> err = "PINs do not match."
                        else -> onSave(pin)
                    }
                }
            ) { Text("Save PIN") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun HelpSupportDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("LearnDean Help & Support") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("• Curriculum Library: Browse Primary 1–6, JSS 1–3, SSS 1–3, JAMB, WAEC & NECO topics, objectives, and the JAMB 4-subject combination checker.", style = MaterialTheme.typography.bodySmall)
                Text("• AI Classroom: Uses Teacher Dean across 4 stages (Intro, Explanation, Guided Learning, Summary & Assignment). Ask typed or spoken questions anytime.", style = MaterialTheme.typography.bodySmall)
                Text("• Offline Mode: Saved Classroom history, uploaded notes, flashcards, and the entire curriculum work offline.", style = MaterialTheme.typography.bodySmall)
                Text("• Sync & Account: Sign in with the same account across Android and learndean.vercel.app.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Got it") }
        }
    )
}

@Composable
fun ReportProblemDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var category by remember { mutableStateOf("Bug / Crash") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report a Problem") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select issue type and describe what happened:", style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Bug / Crash", "Curriculum", "AI Classroom", "Sync / Account").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Issue details") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subject = "LearnDean Android 8.2 V Report: $category"
                    val body = "Category: $category\nApp: LearnDean 8.2 V (Build 82)\nAndroid API: ${Build.VERSION.SDK_INT}\n\nDetails:\n$details"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "Send LearnDean Feedback"))
                    }
                    onDismiss()
                },
                enabled = details.isNotBlank()
            ) {
                Text("Send Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val packageInfo = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
    }
    val versionName = packageInfo?.versionName ?: "8.2 V"
    val versionCode = packageInfo?.let { PackageInfoCompat.getLongVersionCode(it) } ?: 82L

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About LearnDean") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_learndean_logo_1796048959710),
                                contentDescription = "LearnDean Logo",
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = "LearnDean for Android",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Version $versionName (Build $versionCode)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.testTag("about_version_text")
                                )
                                Text(
                                    text = "Android 8.0+ (minSdk 26) • Target API 36",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Official LearnDean Pages", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            val links = listOf(
                                "About LearnDean" to "https://learndean.vercel.app/about",
                                "Founder Page" to "https://learndean.vercel.app/founder",
                                "Privacy Policy" to "https://learndean.vercel.app/privacy",
                                "Terms of Service" to "https://learndean.vercel.app/terms"
                            )
                            links.forEach { (label, url) ->
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(label)
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Bundled Font Licenses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            AppFontChoice.entries.forEach { font ->
                                Text(
                                    text = "${font.displayName}: ${font.licenseInfo}",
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
}
