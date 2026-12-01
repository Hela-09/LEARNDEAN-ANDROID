package com.example.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.curriculum.SyllabusSubject
import com.example.data.curriculum.SyllabusTopic
import com.example.data.local.CachedNoteEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnDeanTopBar(
    titleText: String,
    unreadNotificationsCount: Int,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("topbar_menu_button")
            ) {
                Icon(Icons.Filled.Menu, contentDescription = "Open navigation menu")
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_learndean_logo_1796048959710),
                    contentDescription = "LearnDean Logo",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = {
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("topbar_search_button")
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Search curriculum and notes")
            }
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("topbar_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationsCount > 0) {
                            Badge {
                                Text(
                                    text = if (unreadNotificationsCount > 99) "99+" else unreadNotificationsCount.toString()
                                )
                            }
                        }
                    }
                ) {
                    Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                }
            }
        }
    )
}

@Composable
fun LearnDeanDrawerSheetContent(
    learnerName: String,
    learnerEmail: String?,
    schoolLevel: String,
    targetExam: String,
    unreadNotificationsCount: Int,
    onNavigateProfile: () -> Unit,
    onNavigateAccountInfo: () -> Unit,
    onNavigateSavedResources: () -> Unit,
    onNavigateLearningProgress: () -> Unit,
    onNavigateStudyPlanner: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateSecurityPassword: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    onOpenReportProblem: () -> Unit,
    onNavigateAbout: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onSignOut: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.testTag("navigation_drawer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            // Official LearnDean Drawer Header
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            text = learnerName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!learnerEmail.isNullOrBlank()) {
                            Text(
                                text = learnerEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "$schoolLevel • $targetExam",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            DrawerGroupHeader("ACCOUNT")
            DrawerEntry("Profile", Icons.Filled.Person, onNavigateProfile)
            DrawerEntry("Account information", Icons.Filled.AccountCircle, onNavigateAccountInfo)

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp))
            DrawerGroupHeader("MY LEARNING")
            DrawerEntry("Saved resources", Icons.Filled.Bookmark, onNavigateSavedResources)
            DrawerEntry("Learning progress", Icons.Filled.Analytics, onNavigateLearningProgress)
            DrawerEntry("Study planner", Icons.Filled.CalendarMonth, onNavigateStudyPlanner)

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp))
            DrawerGroupHeader("PREFERENCES")
            DrawerEntry("Settings", Icons.Filled.Settings, onNavigateSettings)
            DrawerEntry(
                label = if (unreadNotificationsCount > 0) "Notifications ($unreadNotificationsCount)" else "Notifications",
                icon = Icons.Filled.Notifications,
                onClick = onNavigateNotifications
            )
            DrawerEntry("Security and password", Icons.Filled.Lock, onNavigateSecurityPassword)

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp))
            DrawerGroupHeader("HELP")
            DrawerEntry("Help and support", Icons.AutoMirrored.Filled.HelpOutline, onOpenHelpSupport)
            DrawerEntry("Report a problem", Icons.Filled.BugReport, onOpenReportProblem)
            DrawerEntry("About LearnDean", Icons.Filled.Info, onNavigateAbout)
            DrawerEntry("Privacy policy", Icons.Filled.PrivacyTip, onOpenPrivacyPolicy)
            DrawerEntry("Terms of service", Icons.Filled.Gavel, onOpenTermsOfService)

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp))
            DrawerGroupHeader("ACCOUNT ACTIONS")
            NavigationDrawerItem(
                label = {
                    Text(
                        text = "Sign out",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onSignOut,
                icon = {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_sign_out_item")
            )
        }
    }
}

@Composable
private fun DrawerGroupHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerEntry(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label) },
        selected = false,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}

@Composable
fun GlobalSearchDialog(
    notes: List<CachedNoteEntity>,
    onDismiss: () -> Unit,
    onOpenTopicInLibrary: (SyllabusSubject, SyllabusTopic) -> Unit,
    onOpenTopicInClassroom: (SyllabusSubject, SyllabusTopic) -> Unit,
    onOpenNotesScreen: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val curriculumMatches = remember(query) {
        NigerianCurriculumRepository.searchCurriculum(query, limit = 16)
    }
    val noteMatches = remember(query, notes) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) emptyList()
        else notes.filter {
            it.fileName.contains(trimmed, ignoreCase = true) ||
                it.subject.contains(trimmed, ignoreCase = true)
        }.take(6)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Search LearnDean") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search topics, subjects, JAMB/WAEC/NECO, notes") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (query.isBlank()) {
                    Text(
                        text = "Type a topic (e.g. Calculus, Stoichiometry, Primary 4, BECE) or note name.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (curriculumMatches.isEmpty() && noteMatches.isEmpty()) {
                    Text(
                        text = "No matching curriculum topics or notes found for \"$query\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(noteMatches, key = { "note_${it.id}" }) { note ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        onOpenNotesScreen()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text(note.fileName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("Note • ${note.subject} • ${note.examOrLevel}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        items(curriculumMatches, key = { "${it.first.id}_${it.second.id}" }) { (subj, topic) ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        onOpenTopicInLibrary(subj, topic)
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${subj.name} • ${subj.levelLabel} (${subj.category.title})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            onClick = {
                                                onDismiss()
                                                onOpenTopicInLibrary(subj, topic)
                                            }
                                        ) { Text("Library") }
                                        TextButton(
                                            onClick = {
                                                onDismiss()
                                                onOpenTopicInClassroom(subj, topic)
                                            }
                                        ) {
                                            Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Teach")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
