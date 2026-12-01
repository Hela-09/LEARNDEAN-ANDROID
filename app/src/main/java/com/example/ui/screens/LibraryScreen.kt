package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCategory
import com.example.data.curriculum.JambBrochureEntry
import com.example.data.curriculum.NigerianCurriculumRepository
import com.example.data.curriculum.SyllabusSubject
import com.example.data.curriculum.SyllabusTopic
import com.example.data.model.Bookmark
import com.example.data.model.ExamType

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    innerPadding: PaddingValues,
    selectedCategory: CurriculumCategory,
    selectedLevel: String,
    bookmarks: List<Bookmark>,
    onSelectCategory: (CurriculumCategory) -> Unit,
    onSelectLevel: (String) -> Unit,
    onToggleBookmark: (SyllabusSubject, SyllabusTopic) -> Unit,
    onStartFreshClassroom: (SyllabusSubject, SyllabusTopic) -> Unit,
    onStartPracticeFromTopic: (ExamType, SyllabusSubject, SyllabusTopic) -> Unit,
    onStartFlashcardsFromTopic: (SyllabusSubject, SyllabusTopic) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTerm by remember { mutableStateOf("All") }
    var savedOnly by remember { mutableStateOf(false) }
    var expandedSubjectId by remember { mutableStateOf<String?>(null) }
    var jambTabIndex by remember { mutableIntStateOf(0) }
    var brochureGroupFilter by remember { mutableStateOf("All") }
    var selectedCheckerSubjects by remember { mutableStateOf(listOf("Use of English", "Mathematics", "Physics", "Chemistry")) }
    var jsonDialogSubject by remember { mutableStateOf<SyllabusSubject?>(null) }
    var studySheetTarget by remember { mutableStateOf<Pair<SyllabusSubject, SyllabusTopic>?>(null) }

    val bookmarkedTopicIds = remember(bookmarks) {
        bookmarks.map { it.topicId }.toSet()
    }

    val levels = remember(selectedCategory) {
        NigerianCurriculumRepository.levelsForCategory(selectedCategory)
    }

    val supportsTermFilter = selectedCategory in setOf(
        CurriculumCategory.PRIMARY,
        CurriculumCategory.JSS,
        CurriculumCategory.SSS
    )

    val subjects = remember(selectedCategory, selectedLevel, searchQuery, selectedTerm, savedOnly, bookmarkedTopicIds) {
        NigerianCurriculumRepository.subjectsForCategory(
            category = selectedCategory,
            levelFilter = if (levels.size > 1) selectedLevel else null
        ).mapNotNull { subject ->
            val filteredTopics = subject.topics.filter { t ->
                val matchesTerm = !supportsTermFilter || selectedTerm == "All" || t.term.equals(selectedTerm, ignoreCase = true)
                val matchesSaved = !savedOnly || bookmarkedTopicIds.contains(t.id)
                val matchesSearch = searchQuery.isBlank() ||
                    subject.name.contains(searchQuery, ignoreCase = true) ||
                    t.title.contains(searchQuery, ignoreCase = true) ||
                    t.subtopics.any { s -> s.contains(searchQuery, ignoreCase = true) }
                matchesTerm && matchesSaved && matchesSearch
            }
            if (filteredTopics.isNotEmpty()) subject.copy(topics = filteredTopics) else null
        }
    }

    val brochureGroups = remember {
        listOf("All") + NigerianCurriculumRepository.jambBrochure.map { it.categoryGroup }.distinct()
    }
    val filteredBrochure = remember(brochureGroupFilter, searchQuery) {
        NigerianCurriculumRepository.jambBrochure.filter { entry ->
            val matchesGroup = brochureGroupFilter == "All" || entry.categoryGroup == brochureGroupFilter
            val matchesQuery = searchQuery.isBlank() ||
                entry.programme.contains(searchQuery, ignoreCase = true) ||
                entry.faculty.contains(searchQuery, ignoreCase = true) ||
                entry.utmeSubjects.any { it.contains(searchQuery, ignoreCase = true) }
            matchesGroup && matchesQuery
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Curriculum & Exam Library",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = selectedCategory.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search subjects, topics, subtopics, or courses") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input")
                )
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurriculumCategory.entries.forEach { category ->
                        FilterChip(
                            selected = category == selectedCategory,
                            onClick = {
                                onSelectCategory(category)
                                selectedTerm = "All"
                            },
                            label = { Text(category.title) },
                            modifier = Modifier.testTag("library_cat_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // Sub-level chips for Primary 1-6, JSS 1-3, SSS 1-3
            if (levels.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        levels.forEach { level ->
                            FilterChip(
                                selected = level == selectedLevel,
                                onClick = { onSelectLevel(level) },
                                label = { Text(level) }
                            )
                        }
                    }
                }
            }

            // Term & Saved filter strip
            if (!(selectedCategory == CurriculumCategory.JAMB && jambTabIndex == 1)) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (supportsTermFilter) {
                            listOf("All", "1st Term", "2nd Term", "3rd Term").forEach { term ->
                                FilterChip(
                                    selected = selectedTerm == term,
                                    onClick = { selectedTerm = term },
                                    label = { Text(term) }
                                )
                            }
                        }
                        FilterChip(
                            selected = savedOnly,
                            onClick = { savedOnly = !savedOnly },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (savedOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Saved Only") }
                        )
                    }
                }
            }

            // JAMB Syllabus vs JAMB Brochure Tab
            if (selectedCategory == CurriculumCategory.JAMB) {
                item {
                    TabRow(selectedTabIndex = jambTabIndex) {
                        Tab(
                            selected = jambTabIndex == 0,
                            onClick = { jambTabIndex = 0 },
                            text = { Text("JAMB Syllabus") }
                        )
                        Tab(
                            selected = jambTabIndex == 1,
                            onClick = { jambTabIndex = 1 },
                            text = { Text("JAMB Brochure & Checker") }
                        )
                    }
                }
            }

            if (selectedCategory == CurriculumCategory.JAMB && jambTabIndex == 1) {
                item {
                    JambCombinationCheckerCard(
                        selectedSubjects = selectedCheckerSubjects,
                        onToggleSubject = { subj ->
                            selectedCheckerSubjects = if (subj == "Use of English") {
                                selectedCheckerSubjects
                            } else if (selectedCheckerSubjects.contains(subj)) {
                                selectedCheckerSubjects - subj
                            } else if (selectedCheckerSubjects.size < 4) {
                                selectedCheckerSubjects + subj
                            } else {
                                listOf("Use of English") + selectedCheckerSubjects.drop(2) + subj
                            }
                        }
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        brochureGroups.forEach { group ->
                            FilterChip(
                                selected = brochureGroupFilter == group,
                                onClick = { brochureGroupFilter = group },
                                label = { Text(group) }
                            )
                        }
                    }
                }
                items(filteredBrochure) { entry ->
                    JambBrochureCard(entry)
                }
            } else if (subjects.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No matching subjects found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Clear your search, term, or Saved filter, or switch school level.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(subjects, key = { it.id }) { subject ->
                    val isExpanded = expandedSubjectId == subject.id || subjects.size == 1
                    SubjectLibraryCard(
                        subject = subject,
                        isExpanded = isExpanded,
                        bookmarkedTopicIds = bookmarkedTopicIds,
                        onToggleExpand = {
                            expandedSubjectId = if (isExpanded) null else subject.id
                        },
                        onShowStructuredJson = { jsonDialogSubject = subject },
                        onOpenTopicSheet = { topic -> studySheetTarget = subject to topic },
                        onToggleBookmark = { topic -> onToggleBookmark(subject, topic) },
                        onStartFreshClassroom = { topic -> onStartFreshClassroom(subject, topic) },
                        onStartPractice = { topic ->
                            val examType = when (subject.category) {
                                CurriculumCategory.JAMB -> ExamType.JAMB
                                CurriculumCategory.WAEC -> ExamType.WAEC
                                CurriculumCategory.NECO -> ExamType.NECO
                                else -> ExamType.SCHOOL
                            }
                            onStartPracticeFromTopic(examType, subject, topic)
                        },
                        onStartFlashcards = { topic -> onStartFlashcardsFromTopic(subject, topic) }
                    )
                }
            }
        }
    }

    studySheetTarget?.let { (subject, topic) ->
        ModalBottomSheet(onDismissRequest = { studySheetTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${subject.name} • ${subject.levelLabel} (${topic.term})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (topic.learningMaterial.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Concise Study Notes",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = topic.learningMaterial,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                Text("Subtopics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    topic.subtopics.forEach { sub ->
                        AssistChip(onClick = {}, label = { Text(sub) })
                    }
                }
                Text("Curriculum Objectives", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                topic.objectives.forEach { obj ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(obj, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            studySheetTarget = null
                            onStartFreshClassroom(subject, topic)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Classroom")
                    }
                    OutlinedButton(
                        onClick = {
                            studySheetTarget = null
                            val examType = when (subject.category) {
                                CurriculumCategory.JAMB -> ExamType.JAMB
                                CurriculumCategory.WAEC -> ExamType.WAEC
                                CurriculumCategory.NECO -> ExamType.NECO
                                else -> ExamType.SCHOOL
                            }
                            onStartPracticeFromTopic(examType, subject, topic)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Practice")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    jsonDialogSubject?.let { subj ->
        AlertDialog(
            onDismissRequest = { jsonDialogSubject = null },
            title = { Text("${subj.name} — Structured JAMB JSON") },
            text = {
                Text(
                    text = NigerianCurriculumRepository.jambSyllabusAsJsonString(subj),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
            },
            confirmButton = {
                TextButton(onClick = { jsonDialogSubject = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectLibraryCard(
    subject: SyllabusSubject,
    isExpanded: Boolean,
    bookmarkedTopicIds: Set<String>,
    onToggleExpand: () -> Unit,
    onShowStructuredJson: () -> Unit,
    onOpenTopicSheet: (SyllabusTopic) -> Unit,
    onToggleBookmark: (SyllabusTopic) -> Unit,
    onStartFreshClassroom: (SyllabusTopic) -> Unit,
    onStartPractice: (SyllabusTopic) -> Unit,
    onStartFlashcards: (SyllabusTopic) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${subject.code} • ${subject.authoritativeSource}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = subject.overview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse subject" else "Expand subject"
                    )
                }
            }

            if (isExpanded && (subject.examFormatDetails.isNotBlank() || subject.paperRequirements.isNotEmpty())) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (subject.examFormatDetails.isNotBlank()) {
                            Text(
                                text = subject.examFormatDetails,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (subject.paperRequirements.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                subject.paperRequirements.forEach { req ->
                                    AssistChip(onClick = {}, label = { Text(req) })
                                }
                            }
                        }
                    }
                }
            }

            if (subject.category == CurriculumCategory.JAMB && isExpanded) {
                Spacer(Modifier.height(6.dp))
                AssistChip(
                    onClick = onShowStructuredJson,
                    leadingIcon = { Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("View Structured JAMB JSON") }
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    subject.topics.forEach { topic ->
                        val isSaved = bookmarkedTopicIds.contains(topic.id)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${topic.title} (${topic.term})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    IconButton(onClick = { onOpenTopicSheet(topic) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = "Read study notes & objectives"
                                        )
                                    }
                                    IconButton(onClick = { onToggleBookmark(topic) }) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = if (isSaved) "Remove bookmark" else "Bookmark topic",
                                            tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Clickable subtopic chips opening the Study Material & Objectives modal sheet
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    topic.subtopics.forEach { sub ->
                                        AssistChip(
                                            onClick = { onOpenTopicSheet(topic) },
                                            label = { Text(sub) }
                                        )
                                    }
                                }

                                topic.objectives.firstOrNull()?.let { obj ->
                                    Text(
                                        text = "Objective: $obj",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onStartFreshClassroom(topic) },
                                        modifier = Modifier.testTag("start_classroom_${topic.id}")
                                    ) {
                                        Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Learn in Classroom")
                                    }
                                    OutlinedButton(onClick = { onStartPractice(topic) }) {
                                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("AI Practice")
                                    }
                                    OutlinedButton(onClick = { onStartFlashcards(topic) }) {
                                        Icon(Icons.Filled.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Flashcards")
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JambCombinationCheckerCard(
    selectedSubjects: List<String>,
    onToggleSubject: (String) -> Unit
) {
    val jambSubjectNames = remember {
        NigerianCurriculumRepository.subjectsForCategory(CurriculumCategory.JAMB).map { it.name }
    }
    val checkResult = remember(selectedSubjects) {
        NigerianCurriculumRepository.validateJambCombination(selectedSubjects)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "JAMB 4-Subject Combination Checker",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select 4 UTME subjects (Use of English is compulsory) to preview eligible degree programmes:",
                style = MaterialTheme.typography.bodySmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                jambSubjectNames.forEach { name ->
                    FilterChip(
                        selected = selectedSubjects.contains(name),
                        onClick = { onToggleSubject(name) },
                        label = { Text(name) }
                    )
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = checkResult.summaryMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (checkResult.isValidSelection) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    if (checkResult.matchingProgrammes.isNotEmpty()) {
                        Text(
                            text = "Eligible: ${checkResult.matchingProgrammes.joinToString(" • ") { it.programme }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JambBrochureCard(entry: JambBrochureEntry) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${entry.faculty} • ${entry.categoryGroup}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = entry.programme,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "UTME Subjects: ${entry.utmeSubjects.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "O'Level Requirements: ${entry.oLevelRequirements}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (entry.directEntryNotes.isNotBlank()) {
                Text(
                    text = "Direct Entry: ${entry.directEntryNotes}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (entry.notableInstitutions.isNotEmpty()) {
                Text(
                    text = "Institutions: ${entry.notableInstitutions.joinToString(" • ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
