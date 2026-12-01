# LearnDean — Complete Product, UI, Content, Security & Brand Audit Report

**Audit Date:** 2026-11-30  
**Target Build:** `LearnDean 8.2 V` (`versionCode = 82`, `applicationId = com.learndean.android` / `.dev`)  
**Firebase Project:** `educore-66491` • **Named Firestore DB:** `ai-studio-android-learndea-57f5419a-f657-47ad-be80-87db2142c2ab`

---

## 1. Workspace & Scope Inspection Inventory
A full pre-modification inspection of the repository confirmed the presence of:
- **Android Application (`app/`):** Complete Kotlin + Jetpack Compose + Material 3 codebase, Gradle Kotlin DSL (`app/build.gradle.kts`, `gradle/libs.versions.toml`), Room offline cache (`LearnDeanDatabase`), DataStore preferences (`UserPreferencesRepository`), Firebase Auth + Credential Manager + Firestore + AI Logic (`LearnDeanAiRepository`), launcher icons, and unit/Robolectric test suites.
- **Firebase Configuration:** `firebase.json`, `firebase-blueprint.json`, `firestore.rules`, `firestore.test.js`, `app/google-services.json`, `app/src/main/res/values/firebase_applet_config.xml`.
- **Web Assets in Workspace:** `web-download-page/android-download.html` (Android APK download & installation page).
- **Important Transparency Note on `learndean.vercel.app` Website:** The Next.js / React source code repository for `learndean.vercel.app` is **not present** inside this workspace container. Therefore, all website-related updates in this session apply directly to `web-download-page/android-download.html` and shared `educore-66491` Firebase rules/collections, without fabricating edits to absent website files.

---

## 2. Branding & Original Logo Audit
- **Official Asset Verified:** `/app/src/main/res/drawable/ic_learndean_logo_1796048959710.jpg` (deep emerald background, emerald graduation cap & open book, gold star) is intact, along with adaptive launcher icons (`ic_launcher_foreground.xml`, `mipmap-*`) and hero desk banner (`img_learndean_banner_1796048960140.jpg`).
- **Gaps Identified:**
  1. `LearnDeanNavigation.kt` lacks a Navigation Drawer (`ModalNavigationDrawer`) header featuring the original LearnDean logo.
  2. `HomeScreen.kt` welcome header and `StudentOnboardingScreen` use generic `Icons.Filled.School` / text rather than showcasing `ic_learndean_logo_1796048959710`.
  3. `NotificationCenter` does not exist yet (no logo-branded header).
  4. `web-download-page/android-download.html` currently renders plain text without the official LearnDean visual identity emblem/logo header.

---

## 3. Header, Hamburger Menu Drawer & Notification Centre Audit
- **TopAppBar (`LearnDeanNavigation.kt`):**
  - Currently displays logo + title + Profile icon + Settings icon.
  - **Missing:** 3-line Hamburger menu icon (`Icons.Filled.Menu`) opening a `ModalNavigationDrawer`, Search control (`Icons.Filled.Search`) opening global curriculum/notes search, and Notification Bell (`Icons.Filled.Notifications`) with a live unread badge opening the Notification Centre.
- **Hamburger Menu Drawer:**
  - **Missing entirely.** Must be organized cleanly without duplicating the 5 bottom nav destinations unnecessarily:
    - **ACCOUNT:** Profile, Account Information (`AccountManagementScreen`)
    - **MY LEARNING:** Saved Resources, Learning Progress, Study Planner
    - **PREFERENCES:** Settings, Notifications, Security & Password
    - **HELP:** Help & Support, Report a Problem, About LearnDean, Privacy Policy, Terms of Service
    - **ACCOUNT ACTIONS:** Sign Out
- **Notification Centre:**
  - `StudyNotificationHelper.kt` only posts Android OS notifications for Note uploads.
  - **Missing:** Persisted Firestore + UI Notification Centre storing real events (practice results, lesson completions/recommendations, security updates, study planner reminders), unread counter, mark single/all read, filter/clear, and category toggles.

---

## 4. Bottom Navigation Audit
- **Verified Compliant:** `BottomNavDestination` preserves exact 5-tab order: `1. Home | 2. Library | 3. Classroom (center, prominent) | 4. Study | 5. Notes Upload`, switching cleanly to `LearnDeanNavigationRail` on screens `>= 600.dp`. **No changes to tab count or ordering.**

---

## 5. Educational Content & Curriculum Audit (`NigerianCurriculumRepository.kt`) — CRITICAL GAPS

### 5.1 JAMB UTME
- **Current State:** Only **7 subjects** (`Use of English`, `Mathematics`, `Physics`, `Chemistry`, `Biology`, `Economics`, `Government`) with 2–4 topics each, plus **5 sample `jambBrochure` entries**.
- **Missing Subjects:** `Literature-in-English`, `Commerce`, `Principles of Accounts`, `Christian Religious Studies (CRS)`, `Islamic Studies (IRS)`, `Agricultural Science`, `Geography`, `History`, `Computer Studies`.
- **Brochure & Checker Gaps:** Missing comprehensive faculties/programmes (Nursing, Pharmacy, Architecture, Biochemistry, Mass Communication, Agriculture, Education, Estate Management, Civil/Mechanical Engineering), Direct Entry notes, notable Nigerian institutions context (without fabricating cut-off scores), and an interactive **4-Subject UTME Combination Checker** validating compulsory `Use of English` + 3 subjects.

### 5.2 WAEC WASSCE
- **Current State:** Only **6 subjects** (`English Language`, `General Mathematics`, `Physics`, `Chemistry`, `Biology`, `Commerce`) with 1–3 topics each.
- **Missing Subjects:** Compulsory `Civic Education`, `Economics`, `Government`, `Literature-in-English`, `Financial Accounting`, `Agricultural Science`, `Geography`, `Christian Religious Studies (CRS)`, `Islamic Studies (IRS)`, `Further Mathematics`, `Computer Studies / Data Processing`.
- **Structural Gap:** Missing Paper 1/2/3 & Practical / Alternative-to-Practical details and detailed subtopic study materials.

### 5.3 NECO SSCE
- **Current State:** Only **4 subjects** (`Mathematics`, `English Language`, `Civic Education`, `Chemistry`) with 1–2 topics each.
- **Missing Subjects:** `Physics`, `Biology`, `Economics`, `Government`, `Commerce`, `Financial Accounting`, `Literature-in-English`, `Agricultural Science`, `Geography`, `CRS`, `IRS`, `Computer Studies`.
- **Distinctiveness Rule:** Must reflect authentic NECO SSCE Paper I (Objective), Paper II (Essay), and Paper III (Practical/Alternative) syllabuses and never clone WAEC verbatim.

### 5.4 Primary 1–6, JSS 1–3, SSS 1–3 (NERDC)
- **Primary 1–6:** Currently only **1 subject per class**! Missing core subjects (`English Studies`, `Mathematics`, `Basic Science & Technology`, `Civic Education`, `Social Studies / National Values`, `Agricultural Science`) across all 6 levels, and missing **1st / 2nd / 3rd Term** breakdown.
- **JSS 1–3:** Currently only **2 subjects per class**! Missing `English Language`, `Mathematics`, `Basic Science`, `Basic Technology`, `Civic Education`, `Social Studies`, `Business Studies`, `Computer Studies (ICT)`, `Agricultural Science` across all 3 levels, plus missing Term breakdown.
- **SSS 1–3:** Currently only **2 subjects per class**! Missing compulsory (`English Language`, `Mathematics`, `Civic Education`) and Science/Arts/Commercial tracks (`Physics`, `Chemistry`, `Biology`, `Government`, `Literature-in-English`, `Economics`, `Commerce`, `Financial Accounting`) across SSS 1–3, plus Term breakdown.
- **Backward Compatibility Mandate:** All existing `SyllabusSubject.id` and `SyllabusTopic.id` keys must remain intact so existing bookmarks and history continue to resolve.

---

## 6. Screen-by-Screen & Feature Audit
1. **Home (`HomeScreen.kt`):** Needs Today's Study Plan card (synced `study_plans`), user-configurable Exam Countdown card (no fake date), Recommended Topics tailored to `profile.schoolLevel`/`profile.targetExam`/mistakes, Study Reminders status, and official logo branding.
2. **Library (`LibraryScreen.kt`):** Needs full `Exam/Class -> Subject -> Topic -> Subtopic -> Learning Material` drill-down with interactive Subtopic Material Reader sheet, Term filter chips (`All`, `1st Term`, `2nd Term`, `3rd Term`), Practical/Theory paper tags, Saved Materials filter, and interactive JAMB 4-Subject Checker + expanded Brochure.
3. **AI Classroom (`ClassroomScreen.kt` / `ClassroomViewModel.kt`):** Needs **Before Class Setup Selector** (`Category/Exam -> Subject -> Topic` + `Learning Objectives` preview), structured chalkboard `[DIAGRAM]` card formatting, dedicated Summary/Assignment tabs/panel, Bookmark Lesson CTA, while preserving token-guarded stop/pause/resume and TTS/SpeechRecognizer controls.
4. **Study (`StudyScreen.kt` / `StudyPracticeViewModel.kt`):** Needs `Analytics & Revision` (real accuracy metrics from `practiceResultsState`), `Mistake Notebook` (auto-captured wrong answers with Retry & Mark Reviewed), and `Saved Questions` (bookmark any question).
5. **Notes Upload (`NotesUploadScreen.kt` / `NotesViewModel.kt`):** Needs supported format badges, Search/Filter history, **Rename Note** (local Room + Firestore `fileName`), **AI Questions from Note**, and **AI Flashcards from Note**.
6. **Settings, Security & Help (`SecondaryScreens.kt`):** Needs clean grouping (`ACCOUNT`, `SECURITY`, `LEARNING`, `APPEARANCE`, `NOTIFICATIONS`, `HELP AND ABOUT`), optional local **App PIN / Biometric Lock**, Study Planner screen, and working **Help & Support / Report a Problem** flow.

---

## 7. Firebase Schema & Rules Parity Audit
- **Notes Rename Gap:** `firestore.rules` `notes` update rule currently omits `'fileName'` in `affectedKeys().hasOnly(...)`, which would reject Rename Note cloud updates.
- **New User-Scoped Subcollections Needed (under `/users/{userId}/`):**
  1. `notifications/{notificationId}` — real study, result, security, recommendation, and reminder alerts.
  2. `mistakes/{mistakeId}` — wrong practice answers captured for revision & retry.
  3. `saved_questions/{questionId}` — user-bookmarked practice questions.
  4. `study_plans/{planId}` — student daily study plan tasks.
- **UserProfile Optional Fields:** `examTargetDateMillis` (int >= 0), `examTargetLabel` (string <= 60).
- **Account Deletion Parity:** `LearnDeanFirestoreRepository.deleteAllUserData` must erase all 10 user subcollections before deleting the user document and Firebase Auth record.
