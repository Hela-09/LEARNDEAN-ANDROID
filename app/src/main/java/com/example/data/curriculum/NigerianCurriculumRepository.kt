package com.example.data.curriculum

import org.json.JSONArray
import org.json.JSONObject

object NigerianCurriculumRepository {

    val schoolLevels: List<String> = listOf(
        "Primary 1", "Primary 2", "Primary 3", "Primary 4", "Primary 5", "Primary 6",
        "JSS 1", "JSS 2", "JSS 3",
        "SSS 1", "SSS 2", "SSS 3",
        "JAMB Candidate", "WAEC Candidate", "NECO Candidate"
    )

    val allSubjects: List<SyllabusSubject> by lazy {
        buildSubjects().distinctBy { "${it.category.name}:${it.levelLabel}:${it.name.lowercase()}" }
    }

    val jambBrochure: List<JambBrochureEntry> by lazy {
        JambCurriculumData.brochureEntries
    }

    fun validateJambCombination(selectedSubjects: List<String>): JambCombinationCheckResult =
        JambCurriculumData.validateCombination(selectedSubjects)

    fun subjectsForCategory(category: CurriculumCategory, levelFilter: String? = null): List<SyllabusSubject> {
        return allSubjects.filter { subject ->
            subject.category == category && (levelFilter.isNullOrBlank() || subject.levelLabel.equals(levelFilter, ignoreCase = true))
        }
    }

    fun levelsForCategory(category: CurriculumCategory): List<String> = when (category) {
        CurriculumCategory.PRIMARY -> listOf("Primary 1", "Primary 2", "Primary 3", "Primary 4", "Primary 5", "Primary 6")
        CurriculumCategory.JSS -> listOf("JSS 1", "JSS 2", "JSS 3")
        CurriculumCategory.SSS -> listOf("SSS 1", "SSS 2", "SSS 3")
        CurriculumCategory.JAMB -> listOf("JAMB UTME")
        CurriculumCategory.WAEC -> listOf("WAEC SSCE")
        CurriculumCategory.NECO -> listOf("NECO SSCE")
    }

    fun findTopicById(topicId: String): Pair<SyllabusSubject, SyllabusTopic>? {
        for (subject in allSubjects) {
            val match = subject.topics.firstOrNull { it.id == topicId }
            if (match != null) return subject to match
        }
        return null
    }

    fun searchCurriculum(query: String, limit: Int = 24): List<Pair<SyllabusSubject, SyllabusTopic>> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return emptyList()
        val results = mutableListOf<Pair<SyllabusSubject, SyllabusTopic>>()
        for (subject in allSubjects) {
            val subjectMatches = subject.name.lowercase().contains(trimmed) ||
                subject.code.lowercase().contains(trimmed) ||
                subject.levelLabel.lowercase().contains(trimmed) ||
                subject.category.title.lowercase().contains(trimmed)
            for (topic in subject.topics) {
                val topicMatches = topic.title.lowercase().contains(trimmed) ||
                    topic.subtopics.any { it.lowercase().contains(trimmed) } ||
                    topic.objectives.any { it.lowercase().contains(trimmed) }
                if (subjectMatches || topicMatches) {
                    results.add(subject to topic)
                    if (results.size >= limit) return results
                }
            }
        }
        return results
    }

    fun recommendedTopicsFor(
        schoolLevel: String,
        targetExam: String,
        weakSubjects: List<String> = emptyList(),
        limit: Int = 6
    ): List<Pair<SyllabusSubject, SyllabusTopic>> {
        val prioritized = mutableListOf<Pair<SyllabusSubject, SyllabusTopic>>()
        val weakLower = weakSubjects.map { it.lowercase() }.toSet()

        // 1. Prioritize topics in subjects where the learner recorded mistakes
        if (weakLower.isNotEmpty()) {
            allSubjects
                .filter { subj -> weakLower.any { weak -> subj.name.lowercase().contains(weak) || weak.contains(subj.name.lowercase()) } }
                .forEach { subj ->
                    subj.topics.firstOrNull()?.let { prioritized.add(subj to it) }
                }
        }

        // 2. Match user's target exam (JAMB, WAEC, NECO)
        val examCategory = when {
            targetExam.contains("JAMB", ignoreCase = true) -> CurriculumCategory.JAMB
            targetExam.contains("WAEC", ignoreCase = true) -> CurriculumCategory.WAEC
            targetExam.contains("NECO", ignoreCase = true) -> CurriculumCategory.NECO
            else -> null
        }
        if (examCategory != null) {
            subjectsForCategory(examCategory).forEach { subj ->
                subj.topics.firstOrNull()?.let { prioritized.add(subj to it) }
            }
        }

        // 3. Match user's school level (e.g. SSS 3, JSS 2, Primary 6)
        allSubjects
            .filter { it.levelLabel.equals(schoolLevel, ignoreCase = true) }
            .forEach { subj ->
                subj.topics.firstOrNull()?.let { prioritized.add(subj to it) }
            }

        // 4. Fallback balanced core curriculum picks
        if (prioritized.size < limit) {
            allSubjects.forEach { subj ->
                subj.topics.firstOrNull()?.let { prioritized.add(subj to it) }
            }
        }

        return prioritized
            .distinctBy { it.second.id }
            .take(limit)
    }

    fun jambSyllabusAsJsonString(subject: SyllabusSubject): String {
        val root = JSONObject()
        root.put("exam", subject.category.title)
        root.put("subject", subject.name)
        root.put("code", subject.code)
        root.put("recommendedStudyGoalMinutes", 40)
        root.put("examTimerMinutes", 120)
        val topicsArr = JSONArray()
        subject.topics.forEach { t ->
            topicsArr.put(JSONObject().apply {
                put("id", t.id)
                put("topic", t.title)
                put("term", t.term)
                put("subtopics", JSONArray(t.subtopics))
                put("objectives", JSONArray(t.objectives))
            })
        }
        root.put("topics", topicsArr)
        return root.toString(2)
    }

    private fun buildSubjects(): List<SyllabusSubject> =
        JambCurriculumData.buildJambSubjects() +
            WaecCurriculumData.buildWaecSubjects() +
            NecoCurriculumData.buildNecoSubjects() +
            SchoolCurriculumData.buildSchoolSubjects()
}
