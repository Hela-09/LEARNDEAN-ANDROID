package com.example.data.curriculum

enum class CurriculumCategory(
    val title: String,
    val badge: String,
    val description: String
) {
    JAMB("JAMB UTME", "120-min CBT • 40-min Subject Goal", "Unified Tertiary Matriculation Examination syllabus & brochure"),
    WAEC("WAEC SSCE", "Paper 1/2/3 & Practicals", "West African Senior School Certificate Examination syllabus"),
    NECO("NECO SSCE", "Paper I/II/III Syllabus", "National Examinations Council Senior School Certificate syllabus"),
    PRIMARY("Primary 1 – 6", "1st–3rd Term • Basic Education", "Nigerian NERDC Primary 1 to Primary 6 core subjects"),
    JSS("JSS 1 – JSS 3", "1st–3rd Term • BECE Prep", "Junior Secondary School curriculum for BECE readiness"),
    SSS("SSS 1 – SSS 3", "1st–3rd Term • Senior Sec", "Senior Secondary School compulsory & track subjects")
}

data class SyllabusTopic(
    val id: String,
    val title: String,
    val subtopics: List<String>,
    val objectives: List<String>,
    val recommendedMinutes: Int = 40,
    val term: String = "Core",
    val learningMaterial: String = ""
)

data class SyllabusSubject(
    val id: String,
    val category: CurriculumCategory,
    val levelLabel: String,
    val name: String,
    val code: String,
    val overview: String,
    val authoritativeSource: String,
    val topics: List<SyllabusTopic>,
    val examFormatDetails: String = "",
    val paperRequirements: List<String> = emptyList()
)

data class JambBrochureEntry(
    val faculty: String,
    val programme: String,
    val utmeSubjects: List<String>,
    val oLevelRequirements: String,
    val categoryGroup: String = "General",
    val notableInstitutions: List<String> = emptyList(),
    val directEntryNotes: String = ""
)

data class JambCombinationCheckResult(
    val isValidSelection: Boolean,
    val summaryMessage: String,
    val matchingProgrammes: List<JambBrochureEntry>
)
