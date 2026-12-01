package com.example.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.core.ConnectivityObserver
import com.example.data.ai.LearnDeanAiRepository
import com.example.data.auth.LearnDeanAuthService
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.linkedProviderIds
import com.example.data.auth.requiresEmailVerification
import com.example.data.auth.signOutLearner
import com.example.data.local.LearnDeanDatabase
import com.example.data.model.ExamType
import com.example.data.preferences.LocalAppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.LearnDeanFirestoreRepository
import com.example.ui.classroom.ClassroomVoiceController
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AccountManagementScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClassroomScreen
import com.example.ui.screens.EmailVerificationScreen
import com.example.ui.screens.HelpSupportDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotesUploadScreen
import com.example.ui.screens.NotificationCenterScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportProblemDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentOnboardingScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.StudyTab
import com.example.ui.theme.LearnDeanEmerald
import com.example.ui.theme.LearnDeanGold
import com.example.ui.theme.LearnDeanTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ClassroomViewModel
import com.example.ui.viewmodel.MainSessionViewModel
import com.example.ui.viewmodel.NotesViewModel
import com.example.ui.viewmodel.StudyPracticeViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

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
    const val ACCOUNT_MANAGEMENT = "account_management"
    const val NOTIFICATIONS = "notifications"
    const val STUDY_PLANNER = "study_planner"
}

@Composable
fun LearnDeanAppRoot() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(appContext) { UserPreferencesRepository(appContext) }
    val localPrefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = LocalAppPreferences())

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }
    var verificationRefreshTick by remember { mutableIntStateOf(0) }
    var isVerificationBusy by remember { mutableStateOf(false) }
    var verificationStatusMessage by remember { mutableStateOf<String?>(null) }
    var verificationErrorMessage by remember { mutableStateOf<String?>(null) }

    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authService = remember { LearnDeanAuthService() }
    val firestoreRepo = remember(appContext) { LearnDeanFirestoreRepository(appContext) }

    LaunchedEffect(currentUser) {
        verificationStatusMessage = null
        verificationErrorMessage = null
        if (currentUser != null) {
            autoSignInChecked = true
            verificationRefreshTick++
        } else if (!autoSignInChecked) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    autoSignInChecked = true
                    verificationRefreshTick++
                },
                onUnauthenticated = { autoSignInChecked = true },
                scope = this
            )
        }
    }

    val signedInUser = currentUser
    val needsEmailVerification = remember(signedInUser, verificationRefreshTick) {
        signedInUser?.requiresEmailVerification() == true
    }

    LearnDeanTheme(
        themeMode = localPrefs.themeMode,
        fontChoice = localPrefs.fontChoice
    ) {
        when {
            !autoSignInChecked -> SplashScreen()
            signedInUser == null -> {
                val authVm: AuthViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return AuthViewModel(
                                authService = authService,
                                firestoreRepo = firestoreRepo
                            ) as T
                        }
                    }
                )
                AuthScreen(
                    viewModel = authVm,
                    onAuthSuccess = {
                        autoSignInChecked = true
                        verificationRefreshTick++
                    }
                )
            }
            needsEmailVerification -> {
                EmailVerificationScreen(
                    email = signedInUser.email,
                    isBusy = isVerificationBusy,
                    statusMessage = verificationStatusMessage,
                    errorMessage = verificationErrorMessage,
                    onCheckVerified = {
                        scope.launch {
                            isVerificationBusy = true
                            verificationErrorMessage = null
                            verificationStatusMessage = null
                            val res = authService.reloadCurrentUser()
                            res.onSuccess { reloaded ->
                                verificationRefreshTick++
                                if (reloaded?.isEmailVerified != true) {
                                    verificationErrorMessage = "Email is still unverified. Open the verification link in your inbox, then tap Continue again."
                                }
                            }.onFailure { err ->
                                verificationErrorMessage = err.localizedMessage ?: "Unable to check verification status."
                            }
                            isVerificationBusy = false
                        }
                    },
                    onResendEmail = {
                        scope.launch {
                            isVerificationBusy = true
                            verificationErrorMessage = null
                            verificationStatusMessage = null
                            val res = authService.resendVerificationEmail()
                            res.onSuccess {
                                verificationRefreshTick++
                                verificationStatusMessage = if (Firebase.auth.currentUser?.isEmailVerified == true) {
                                    "Your email is verified! Entering LearnDean…"
                                } else {
                                    "Verification link re-sent to ${signedInUser.email ?: "your email"}."
                                }
                            }.onFailure { err ->
                                verificationErrorMessage = err.localizedMessage ?: "Unable to resend verification email."
                            }
                            isVerificationBusy = false
                        }
                    },
                    onSignOut = {
                        signOutLearner(
                            credentialManager = credentialManager,
                            scope = scope
                        )
                    }
                )
            }
            else -> {
                key(signedInUser.uid) {
                    AuthenticatedLearnDeanShell(
                        user = signedInUser,
                        prefsRepo = prefsRepo,
                        credentialManager = credentialManager,
                        authService = authService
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
    credentialManager: CredentialManager,
    authService: LearnDeanAuthService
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
                    phoneNumber = user.phoneNumber,
                    initialProviders = user.linkedProviderIds(),
                    firestoreRepo = firestoreRepo,
                    prefsRepo = prefsRepo,
                    dao = dao,
                    connectivityObserver = connectivityObserver,
                    authService = authService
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
    val notificationsState by mainSessionVm.notificationsState.collectAsStateWithLifecycle()
    val mistakesState by mainSessionVm.mistakesState.collectAsStateWithLifecycle()
    val savedQuestionsState by mainSessionVm.savedQuestionsState.collectAsStateWithLifecycle()
    val studyPlansState by mainSessionVm.studyPlansState.collectAsStateWithLifecycle()
    val localNotes by notesVm.localNotes.collectAsStateWithLifecycle()
    val selectedCategory by mainSessionVm.selectedLibraryCategory.collectAsStateWithLifecycle()
    val selectedLevel by mainSessionVm.selectedLibraryLevel.collectAsStateWithLifecycle()
    val statusBanner by mainSessionVm.statusBanner.collectAsStateWithLifecycle()
    val accountSecurityState by mainSessionVm.accountSecurityState.collectAsStateWithLifecycle()
    val classroomUiState by classroomVm.uiState.collectAsStateWithLifecycle()

    // App PIN Lock Gate
    var sessionUnlocked by rememberSaveable(user.uid) { mutableStateOf(false) }
    val loadedProfile = (profileState as? UiState.Success)?.data
    if (localPrefs.hasAppPin && !sessionUnlocked) {
        AppLockScreen(
            learnerName = loadedProfile?.displayName ?: user.displayName ?: "Learner",
            pinSalt = localPrefs.appPinSalt,
            pinHash = localPrefs.appPinHash,
            biometricEnabled = localPrefs.biometricLockEnabled,
            onUnlocked = { sessionUnlocked = true },
            onSignOutRequested = {
                signOutLearner(credentialManager = credentialManager, scope = scope)
            }
        )
        return
    }

    if (loadedProfile != null && !loadedProfile.onboardingCompleted) {
        StudentOnboardingScreen(
            displayName = loadedProfile.displayName.ifBlank { user.displayName ?: "Learner" },
            initialSchoolLevel = loadedProfile.schoolLevel,
            initialTargetExam = loadedProfile.targetExam,
            initialDailyGoal = loadedProfile.dailyGoalMinutes.toInt(),
            onCompleteOnboarding = { lvl, exam, goal ->
                mainSessionVm.completeStudentOnboarding(lvl, exam, goal)
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: BottomNavDestination.HOME.route
    var initialStudyTab by remember { mutableStateOf(StudyTab.PRACTICE) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val unreadNotificationsCount = remember(notificationsState) {
        (notificationsState as? UiState.Success)?.data?.count { !it.notificationRead } ?: 0
    }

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

    fun closeDrawerAndRun(action: () -> Unit) {
        scope.launch {
            drawerState.close()
            action()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isPrimaryBottomRoute && !hideBarsForFullScreenClassroom,
        drawerContent = {
            LearnDeanDrawerSheetContent(
                learnerName = loadedProfile?.displayName ?: user.displayName ?: "LearnDean Learner",
                learnerEmail = loadedProfile?.email ?: user.email,
                schoolLevel = loadedProfile?.schoolLevel ?: "SSS 3",
                targetExam = loadedProfile?.targetExam ?: "JAMB",
                unreadNotificationsCount = unreadNotificationsCount,
                onNavigateProfile = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.PROFILE) }
                },
                onNavigateAccountInfo = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.ACCOUNT_MANAGEMENT) }
                },
                onNavigateSavedResources = {
                    closeDrawerAndRun {
                        initialStudyTab = StudyTab.BOOKMARKS
                        navigateToPrimary(BottomNavDestination.STUDY.route)
                    }
                },
                onNavigateLearningProgress = {
                    closeDrawerAndRun {
                        initialStudyTab = StudyTab.ANALYTICS
                        navigateToPrimary(BottomNavDestination.STUDY.route)
                    }
                },
                onNavigateStudyPlanner = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.STUDY_PLANNER) }
                },
                onNavigateSettings = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.SETTINGS) }
                },
                onNavigateNotifications = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.NOTIFICATIONS) }
                },
                onNavigateSecurityPassword = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.ACCOUNT_MANAGEMENT) }
                },
                onOpenHelpSupport = {
                    closeDrawerAndRun { showHelpDialog = true }
                },
                onOpenReportProblem = {
                    closeDrawerAndRun { showReportDialog = true }
                },
                onNavigateAbout = {
                    closeDrawerAndRun { navController.navigate(SecondaryRoute.ABOUT) }
                },
                onOpenPrivacyPolicy = {
                    closeDrawerAndRun {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://learndean.vercel.app/privacy")))
                        }
                    }
                },
                onOpenTermsOfService = {
                    closeDrawerAndRun {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://learndean.vercel.app/terms")))
                        }
                    }
                },
                onSignOut = {
                    closeDrawerAndRun {
                        signOutLearner(credentialManager = credentialManager, scope = scope)
                    }
                }
            )
        }
    ) {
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
                            val destTitle = BottomNavDestination.entries
                                .firstOrNull { it.route == currentRoute }?.label ?: "LearnDean"
                            LearnDeanTopBar(
                                titleText = if (currentRoute == BottomNavDestination.HOME.route) "LearnDean" else destTitle,
                                unreadNotificationsCount = unreadNotificationsCount,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenSearch = { showSearchDialog = true },
                                onOpenNotifications = { navController.navigate(SecondaryRoute.NOTIFICATIONS) }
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
                                studyPlansState = studyPlansState,
                                mistakesState = mistakesState,
                                localPrefs = localPrefs,
                                isOnline = isOnline,
                                onOpenLibrary = { cat ->
                                    mainSessionVm.selectLibraryCategory(cat)
                                    navigateToPrimary(BottomNavDestination.LIBRARY.route)
                                },
                                onOpenClassroom = {
                                    navigateToPrimary(BottomNavDestination.CLASSROOM.route)
                                },
                                onOpenTopicInClassroom = { subj, topic ->
                                    classroomVm.startFreshLesson(
                                        subject = subj.name,
                                        topic = topic.title,
                                        subtopic = topic.subtopics.firstOrNull().orEmpty(),
                                        examOrLevel = subj.levelLabel
                                    )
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
                                },
                                onOpenPlanner = {
                                    navController.navigate(SecondaryRoute.STUDY_PLANNER)
                                },
                                onOpenSettings = {
                                    navController.navigate(SecondaryRoute.SETTINGS)
                                },
                                onTogglePlanCompleted = { plan ->
                                    mainSessionVm.toggleStudyPlanCompleted(plan)
                                },
                                onUpdateExamTarget = { label, millis ->
                                    mainSessionVm.updateExamTargetCountdown(label, millis)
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
                                mistakesState = mistakesState,
                                savedQuestionsState = savedQuestionsState,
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
                                },
                                onMarkMistakeReviewed = { id, reviewed ->
                                    mainSessionVm.markMistakeReviewed(id, reviewed)
                                },
                                onDeleteMistake = { id ->
                                    mainSessionVm.deleteMistake(id)
                                },
                                onDeleteSavedQuestion = { id ->
                                    mainSessionVm.deleteSavedQuestion(id)
                                }
                            )
                        }

                        composable(BottomNavDestination.NOTES_UPLOAD.route) {
                            NotesUploadScreen(
                                innerPadding = innerPadding,
                                viewModel = notesVm,
                                isOnline = isOnline,
                                onGeneratePracticeFromNote = { note ->
                                    val text = notesVm.extractReadableNoteText(note)
                                    studyVm.generatePracticeFromNote(
                                        fileName = note.fileName,
                                        subject = note.subject,
                                        examOrLevel = note.examOrLevel,
                                        noteSourceText = text
                                    )
                                    initialStudyTab = StudyTab.PRACTICE
                                    navigateToPrimary(BottomNavDestination.STUDY.route)
                                },
                                onGenerateFlashcardsFromNote = { note ->
                                    val text = notesVm.extractReadableNoteText(note)
                                    studyVm.generateFlashcardsFromNote(
                                        fileName = note.fileName,
                                        examOrLevel = note.examOrLevel,
                                        subject = note.subject,
                                        noteSourceText = text
                                    )
                                    initialStudyTab = StudyTab.FLASHCARDS
                                    navigateToPrimary(BottomNavDestination.STUDY.route)
                                }
                            )
                        }

                        composable(SecondaryRoute.PROFILE) {
                            ProfileScreen(
                                profileState = profileState,
                                onBack = { navController.popBackStack() },
                                onSaveProfileGoals = { lvl, exam, goal ->
                                    mainSessionVm.updateProfileGoals(lvl, exam, goal)
                                },
                                onOpenAccountManagement = {
                                    navController.navigate(SecondaryRoute.ACCOUNT_MANAGEMENT)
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
                                onReminderTimeChange = { h, m -> mainSessionVm.updateReminderSchedule(h, m) },
                                onNotificationChannelsChange = { r, l, s ->
                                    mainSessionVm.updateNotificationChannels(r, l, s)
                                },
                                onSetAppPin = { pin -> mainSessionVm.setAppPin(pin) },
                                onClearAppPin = { mainSessionVm.clearAppPin() },
                                onBiometricLockChange = { enabled -> mainSessionVm.setBiometricLockEnabled(enabled) },
                                onOpenNotifications = { navController.navigate(SecondaryRoute.NOTIFICATIONS) },
                                onOpenProfile = { navController.navigate(SecondaryRoute.PROFILE) },
                                onOpenAccountManagement = {
                                    navController.navigate(SecondaryRoute.ACCOUNT_MANAGEMENT)
                                },
                                onOpenStudyPlanner = { navController.navigate(SecondaryRoute.STUDY_PLANNER) },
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

                        composable(SecondaryRoute.NOTIFICATIONS) {
                            NotificationCenterScreen(
                                notificationsState = notificationsState,
                                onBack = { navController.popBackStack() },
                                onMarkRead = { id, read -> mainSessionVm.markNotificationRead(id, read) },
                                onMarkAllRead = { mainSessionVm.markAllNotificationsRead() },
                                onDeleteNotification = { id -> mainSessionVm.deleteNotification(id) },
                                onOpenRoute = { route ->
                                    navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                                    when (route) {
                                        "study" -> {
                                            initialStudyTab = StudyTab.PRACTICE
                                            navigateToPrimary(BottomNavDestination.STUDY.route)
                                        }
                                        "study_planner" -> navController.navigate(SecondaryRoute.STUDY_PLANNER)
                                        "account_management" -> navController.navigate(SecondaryRoute.ACCOUNT_MANAGEMENT)
                                        else -> navigateToPrimary(BottomNavDestination.HOME.route)
                                    }
                                }
                            )
                        }

                        composable(SecondaryRoute.STUDY_PLANNER) {
                            StudyPlannerScreen(
                                studyPlansState = studyPlansState,
                                defaultLevel = loadedProfile?.schoolLevel ?: "SSS 3",
                                defaultExam = loadedProfile?.targetExam ?: "JAMB UTME",
                                onBack = { navController.popBackStack() },
                                onAddPlanItem = { title, subj, lvl, mins, sched ->
                                    mainSessionVm.addStudyPlanItem(title, subj, lvl, mins, sched)
                                },
                                onToggleCompleted = { item ->
                                    mainSessionVm.toggleStudyPlanCompleted(item)
                                },
                                onDeletePlanItem = { id ->
                                    mainSessionVm.deleteStudyPlanItem(id)
                                },
                                onOpenInClassroom = { subj, topic, lvl ->
                                    classroomVm.startFreshLesson(
                                        subject = subj,
                                        topic = topic,
                                        subtopic = "",
                                        examOrLevel = lvl
                                    )
                                    navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                                    navigateToPrimary(BottomNavDestination.CLASSROOM.route)
                                },
                                onOpenInPractice = { subj, topic, lvl ->
                                    val examType = when {
                                        lvl.contains("JAMB", ignoreCase = true) -> ExamType.JAMB
                                        lvl.contains("WAEC", ignoreCase = true) -> ExamType.WAEC
                                        lvl.contains("NECO", ignoreCase = true) -> ExamType.NECO
                                        else -> ExamType.SCHOOL
                                    }
                                    studyVm.configurePractice(
                                        examType = examType,
                                        schoolLevel = lvl,
                                        subject = subj,
                                        topic = topic
                                    )
                                    initialStudyTab = StudyTab.PRACTICE
                                    navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                                    navigateToPrimary(BottomNavDestination.STUDY.route)
                                }
                            )
                        }

                        composable(SecondaryRoute.ACCOUNT_MANAGEMENT) {
                            AccountManagementScreen(
                                uid = user.uid,
                                securityState = accountSecurityState,
                                onBack = { navController.popBackStack() },
                                onRefreshMetadata = { mainSessionVm.refreshAccountMetadata() },
                                onResendVerification = { mainSessionVm.resendVerificationEmail() },
                                onChangePassword = { currentPass, newPass, confirmPass ->
                                    mainSessionVm.changePassword(currentPass, newPass, confirmPass)
                                },
                                onRequestEmailChange = { newEmail, currentPass, activity, cm ->
                                    mainSessionVm.requestEmailChange(newEmail, currentPass, activity, cm)
                                },
                                onLinkGoogle = { activity, cm ->
                                    mainSessionVm.linkGoogleAccount(activity, cm)
                                },
                                onLinkEmailPassword = { email, password ->
                                    mainSessionVm.linkEmailPasswordAccount(email, password)
                                },
                                onLinkPhoneOtp = { verId, smsCode ->
                                    mainSessionVm.linkPhoneAccount(verId, smsCode)
                                },
                                onLinkPhoneCredential = { credential ->
                                    mainSessionVm.linkPhoneCredential(credential)
                                },
                                onUnlinkProvider = { providerId ->
                                    mainSessionVm.unlinkAuthProvider(providerId)
                                },
                                onDeleteAccountWithReauth = { currentPass, phoneVerId, phoneCode, activity, cm ->
                                    mainSessionVm.deleteAccountWithReauth(
                                        currentPassword = currentPass,
                                        phoneVerificationId = phoneVerId,
                                        phoneSmsCode = phoneCode,
                                        activity = activity,
                                        credentialManager = cm
                                    )
                                },
                                onClearMessages = { mainSessionVm.clearAccountMessages() }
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

    if (showSearchDialog) {
        GlobalSearchDialog(
            notes = localNotes,
            onDismiss = { showSearchDialog = false },
            onOpenTopicInLibrary = { subj, _ ->
                mainSessionVm.selectLibraryCategory(subj.category)
                mainSessionVm.selectLibraryLevel(subj.levelLabel)
                navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                navigateToPrimary(BottomNavDestination.LIBRARY.route)
            },
            onOpenTopicInClassroom = { subj, topic ->
                classroomVm.startFreshLesson(
                    subject = subj.name,
                    topic = topic.title,
                    subtopic = topic.subtopics.firstOrNull().orEmpty(),
                    examOrLevel = subj.levelLabel
                )
                navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                navigateToPrimary(BottomNavDestination.CLASSROOM.route)
            },
            onOpenNotesScreen = {
                navController.popBackStack(BottomNavDestination.HOME.route, inclusive = false)
                navigateToPrimary(BottomNavDestination.NOTES_UPLOAD.route)
            }
        )
    }

    if (showHelpDialog) {
        HelpSupportDialog(onDismiss = { showHelpDialog = false })
    }

    if (showReportDialog) {
        ReportProblemDialog(onDismiss = { showReportDialog = false })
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
