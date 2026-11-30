package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.ConnectivityObserver
import com.example.data.ai.LearnDeanAiRepository
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOutLearner
import com.example.data.local.LearnDeanDatabase
import com.example.data.preferences.LocalAppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LearnDeanFirestoreRepository
import com.example.ui.classroom.ClassroomVoiceController
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClassroomScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotesUploadScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.StudyTab
import com.example.ui.theme.LearnDeanEmerald
import com.example.ui.theme.LearnDeanGold
import com.example.ui.theme.LearnDeanTheme
import com.example.ui.viewmodel.ClassroomViewModel
import com.example.ui.viewmodel.MainSessionViewModel
import com.example.ui.viewmodel.NotesViewModel
import com.example.ui.viewmodel.StudyPracticeViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

/**
 * Exact 5-item Bottom Navigation ordering:
 * 1. Home
 * 2. Library
 * 3. Classroom (CENTER)
 * 4. Study
 * 5. Notes Upload
 */
enum class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isCenterProminent: Boolean = false
) {
    HOME(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    LIBRARY(
        route = "library",
        label = "Library",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    CLASSROOM(
        route = "classroom",
        label = "Classroom",
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        isCenterProminent = true
    ),
    STUDY(
        route = "study",
        label = "Study",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz
    ),
    NOTES_UPLOAD(
        route = "notes_upload",
        label = "Notes Upload",
        selectedIcon = Icons.Filled.CloudUpload,
        unselectedIcon = Icons.Outlined.CloudUpload
    )
}

object SecondaryRoute {
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

@Composable
fun LearnDeanAppRoot() {
    val context = LocalContext.current
    val prefsRepo = remember(context) { UserPreferencesRepository(context) }
    val localPrefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = LocalAppPreferences())

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            autoSignInChecked = true
        } else if (!autoSignInChecked) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { autoSignInChecked = true },
                onUnauthenticated = { autoSignInChecked = true },
                scope = this
            )
        }
    }

    LearnDeanTheme(
        themeMode = localPrefs.themeMode,
        fontChoice = localPrefs.fontChoice
    ) {
        when {
            !autoSignInChecked -> SplashScreen()
            currentUser == null -> AuthScreen(onAuthSuccess = { autoSignInChecked = true })
            else -> {
                val signedInUser = currentUser!!
                key(signedInUser.uid) {
                    AuthenticatedLearnDeanShell(
                        user = signedInUser,
                        prefsRepo = prefsRepo,
                        credentialManager = credentialManager
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedLearnDeanShell(
    user: FirebaseUser,
    prefsRepo: UserPreferencesRepository,
    credentialManager: CredentialManager
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    val database = remember(appContext) { LearnDeanDatabase.getInstance(appContext) }
    val dao = remember(database) { database.learnDeanDao() }
    val firestoreRepo = remember(appContext) { LearnDeanFirestoreRepository(appContext) }
    val connectivityObserver = remember(appContext) { ConnectivityObserver(appContext) }
    val aiRepo = remember(connectivityObserver) { LearnDeanAiRepository(connectivityObserver) }
    val voiceController = remember(appContext) { ClassroomVoiceController(appContext) }

    val mainSessionVm: MainSessionViewModel = viewModel(
        key = "main_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainSessionViewModel(
                    currentUserId = user.uid,
                    displayName = user.displayName ?: "Learner",
                    email = user.email,
                    photoUrl = user.photoUrl?.toString(),
                    firestoreRepo = firestoreRepo,
                    prefsRepo = prefsRepo,
                    dao = dao,
                    connectivityObserver = connectivityObserver
                ) as T
            }
        }
    )

    val classroomVm: ClassroomViewModel = viewModel(
        key = "classroom_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ClassroomViewModel(
                    currentUserId = user.uid,
                    aiRepository = aiRepo,
                    firestoreRepo = firestoreRepo,
                    dao = dao,
                    prefsRepo = prefsRepo,
                    voiceController = voiceController
                ) as T
            }
        }
    )

    val studyVm: StudyPracticeViewModel = viewModel(
        key = "study_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StudyPracticeViewModel(
                    currentUserId = user.uid,
                    aiRepository = aiRepo,
                    firestoreRepo = firestoreRepo,
                    dao = dao
                ) as T
            }
        }
    )

    val notesVm: NotesViewModel = viewModel(
        key = "notes_${user.uid}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotesViewModel(
                    currentUserId = user.uid,
                    aiRepository = aiRepo,
                    firestoreRepo = firestoreRepo,
                    dao = dao
                ) as T
            }
        }
    )

    val isOnline by mainSessionVm.isOnline.collectAsStateWithLifecycle()
    val localPrefs by mainSessionVm.localPrefs.collectAsStateWithLifecycle()
    val profileState by mainSessionVm.profileState.collectAsStateWithLifecycle()
    val bookmarksState by mainSessionVm.bookmarksState.collectAsStateWithLifecycle()
    val classroomHistoryState by mainSessionVm.classroomHistoryState.collectAsStateWithLifecycle()
    val practiceResultsState by mainSessionVm.practiceResultsState.collectAsStateWithLifecycle()
    val activitiesState by mainSessionVm.activitiesState.collectAsStateWithLifecycle()
    val selectedCategory by mainSessionVm.selectedLibraryCategory.collectAsStateWithLifecycle()
    val selectedLevel by mainSessionVm.selectedLibraryLevel.collectAsStateWithLifecycle()
    val statusBanner by mainSessionVm.statusBanner.collectAsStateWithLifecycle()
    val classroomUiState by classroomVm.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: BottomNavDestination.HOME.route
    var initialStudyTab by remember { mutableStateOf(StudyTab.PRACTICE) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let { message ->
            snackbarHostState.showSnackbar(message)
            mainSessionVm.clearBanner()
        }
    }

    val isPrimaryBottomRoute = BottomNavDestination.entries.any { it.route == currentRoute }
    val hideBarsForFullScreenClassroom =
        currentRoute == BottomNavDestination.CLASSROOM.route && classroomUiState.isFullScreen

    fun navigateToPrimary(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail && isPrimaryBottomRoute && !hideBarsForFullScreenClassroom) {
                LearnDeanNavigationRail(
                    currentRoute = currentRoute,
                    onSelectDestination = { dest -> navigateToPrimary(dest.route) }
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (isPrimaryBottomRoute && !hideBarsForFullScreenClassroom) {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_learndean_logo_1796048959710),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    val destTitle = BottomNavDestination.entries
                                        .firstOrNull { it.route == currentRoute }?.label ?: "LearnDean"
                                    Text(
                                        text = if (currentRoute == BottomNavDestination.HOME.route) "LearnDean" else destTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { navController.navigate(SecondaryRoute.PROFILE) },
                                    modifier = Modifier.testTag("topbar_profile_button")
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = "Learner Profile")
                                }
                                IconButton(
                                    onClick = { navController.navigate(SecondaryRoute.SETTINGS) },
                                    modifier = Modifier.testTag("topbar_settings_button")
                                ) {
                                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useNavigationRail && isPrimaryBottomRoute && !hideBarsForFullScreenClassroom) {
                        LearnDeanBottomNavBar(
                            currentRoute = currentRoute,
                            onSelectDestination = { dest -> navigateToPrimary(dest.route) }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = BottomNavDestination.HOME.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(BottomNavDestination.HOME.route) {
                        HomeScreen(
                            innerPadding = innerPadding,
                            profileState = profileState,
                            classroomHistoryState = classroomHistoryState,
                            practiceResultsState = practiceResultsState,
                            activitiesState = activitiesState,
                            isOnline = isOnline,
                            onOpenLibrary = { cat ->
                                mainSessionVm.selectLibraryCategory(cat)
                                navigateToPrimary(BottomNavDestination.LIBRARY.route)
                            },
                            onOpenClassroom = {
                                navigateToPrimary(BottomNavDestination.CLASSROOM.route)
                            },
                            onResumeClassroomSession = { session ->
                                classroomVm.restoreSavedSession(session)
                                navigateToPrimary(BottomNavDestination.CLASSROOM.route)
                            },
                            onOpenPracticePreset = { examType ->
                                studyVm.configurePractice(
                                    examType = examType,
                                    schoolLevel = examType.displayName
                                )
                                initialStudyTab = StudyTab.PRACTICE
                                navigateToPrimary(BottomNavDestination.STUDY.route)
                            },
                            onOpenStudy = {
                                initialStudyTab = StudyTab.PRACTICE
                                navigateToPrimary(BottomNavDestination.STUDY.route)
                            },
                            onOpenNotesUpload = {
                                navigateToPrimary(BottomNavDestination.NOTES_UPLOAD.route)
                            },
                            onOpenProfile = {
                                navController.navigate(SecondaryRoute.PROFILE)
                            }
                        )
                    }

                    composable(BottomNavDestination.LIBRARY.route) {
                        val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
                        LibraryScreen(
                            innerPadding = innerPadding,
                            selectedCategory = selectedCategory,
                            selectedLevel = selectedLevel,
                            bookmarks = bookmarks,
                            onSelectCategory = { mainSessionVm.selectLibraryCategory(it) },
                            onSelectLevel = { mainSessionVm.selectLibraryLevel(it) },
                            onToggleBookmark = { subj, topic ->
                                mainSessionVm.toggleTopicBookmark(subj, topic)
                            },
                            onStartFreshClassroom = { subj, topic ->
                                mainSessionVm.logSyllabusOpened(subj, topic)
                                classroomVm.startFreshLesson(
                                    subject = subj.name,
                                    topic = topic.title,
                                    subtopic = topic.subtopics.firstOrNull().orEmpty(),
                                    examOrLevel = subj.levelLabel
                                )
                                navigateToPrimary(BottomNavDestination.CLASSROOM.route)
                            },
                            onStartPracticeFromTopic = { examType, subj, topic ->
                                studyVm.configurePractice(
                                    examType = examType,
                                    schoolLevel = subj.levelLabel,
                                    subject = subj.name,
                                    topic = topic.title
                                )
                                initialStudyTab = StudyTab.PRACTICE
                                navigateToPrimary(BottomNavDestination.STUDY.route)
                            },
                            onStartFlashcardsFromTopic = { subj, topic ->
                                initialStudyTab = StudyTab.FLASHCARDS
                                studyVm.generateAiFlashcards(subj.levelLabel, subj.name, topic.title)
                                navigateToPrimary(BottomNavDestination.STUDY.route)
                            }
                        )
                    }

                    composable(BottomNavDestination.CLASSROOM.route) {
                        ClassroomScreen(
                            innerPadding = innerPadding,
                            viewModel = classroomVm,
                            historyState = classroomHistoryState,
                            isOnline = isOnline
                        )
                    }

                    composable(BottomNavDestination.STUDY.route) {
                        StudyScreen(
                            innerPadding = innerPadding,
                            initialTab = initialStudyTab,
                            viewModel = studyVm,
                            profileState = profileState,
                            bookmarksState = bookmarksState,
                            practiceResultsState = practiceResultsState,
                            activitiesState = activitiesState,
                            isOnline = isOnline,
                            onToggleBookmark = { subj, topic ->
                                mainSessionVm.toggleTopicBookmark(subj, topic)
                            },
                            onOpenTopicInClassroom = { subj, topic ->
                                classroomVm.startFreshLesson(
                                    subject = subj.name,
                                    topic = topic.title,
                                    subtopic = topic.subtopics.firstOrNull().orEmpty(),
                                    examOrLevel = subj.levelLabel
                                )
                                navigateToPrimary(BottomNavDestination.CLASSROOM.route)
                            }
                        )
                    }

                    composable(BottomNavDestination.NOTES_UPLOAD.route) {
                        NotesUploadScreen(
                            innerPadding = innerPadding,
                            viewModel = notesVm,
                            isOnline = isOnline
                        )
                    }

                    composable(SecondaryRoute.PROFILE) {
                        ProfileScreen(
                            profileState = profileState,
                            onBack = { navController.popBackStack() },
                            onSaveProfileGoals = { lvl, exam, goal ->
                                mainSessionVm.updateProfileGoals(lvl, exam, goal)
                            },
                            onOpenSettings = { navController.navigate(SecondaryRoute.SETTINGS) },
                            onOpenAbout = { navController.navigate(SecondaryRoute.ABOUT) }
                        )
                    }

                    composable(SecondaryRoute.SETTINGS) {
                        SettingsScreen(
                            prefs = localPrefs,
                            onBack = { navController.popBackStack() },
                            onThemeChange = { mainSessionVm.updateThemeMode(it) },
                            onFontChange = { mainSessionVm.updateFontChoice(it) },
                            onNotificationsChange = { mainSessionVm.updateNotificationsEnabled(it) },
                            onOpenBookmarks = {
                                initialStudyTab = StudyTab.BOOKMARKS
                                navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                                navigateToPrimary(BottomNavDestination.STUDY.route)
                            },
                            onOpenNotesUpload = {
                                navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                                navigateToPrimary(BottomNavDestination.NOTES_UPLOAD.route)
                            },
                            onOpenAbout = { navController.navigate(SecondaryRoute.ABOUT) },
                            onSignOut = {
                                signOutLearner(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }

                    composable(SecondaryRoute.ABOUT) {
                        AboutScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Balanced 5-item bottom navigation bar with exact order:
 * 1. Home | 2. Library | 3. Classroom (CENTER, prominent) | 4. Study | 5. Notes Upload
 */
@Composable
private fun LearnDeanBottomNavBar(
    currentRoute: String,
    onSelectDestination: (BottomNavDestination) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bottom_navigation_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavDestination.entries.forEach { dest ->
                val selected = currentRoute == dest.route
                val interactionSource = remember { MutableInteractionSource() }

                if (dest.isCenterProminent) {
                    // Exact 3rd (CENTER) position — Classroom with elevated learning hub prominence
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                role = Role.Tab,
                                onClick = { onSelectDestination(dest) }
                            )
                            .padding(vertical = 2.dp)
                            .testTag("nav_item_${dest.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.primary else LearnDeanEmerald,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else androidx.compose.ui.graphics.Color.White,
                            shape = CircleShape,
                            shadowElevation = if (selected) 6.dp else 3.dp,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) LearnDeanGold else LearnDeanGold.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                role = Role.Tab,
                                onClick = { onSelectDestination(dest) }
                            )
                            .padding(vertical = 4.dp)
                            .testTag("nav_item_${dest.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else androidx.compose.ui.graphics.Color.Transparent
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LearnDeanNavigationRail(
    currentRoute: String,
    onSelectDestination: (BottomNavDestination) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .testTag("navigation_rail")
    ) {
        Spacer(Modifier.height(12.dp))
        BottomNavDestination.entries.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectDestination(dest) },
                icon = {
                    if (dest.isCenterProminent) {
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, LearnDeanGold),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label
                        )
                    }
                },
                label = {
                    Text(
                        text = dest.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("rail_item_${dest.route}")
            )
        }
    }
}
