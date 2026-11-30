package com.example.data.curriculum

import org.json.JSONArray
import org.json.JSONObject

enum class CurriculumCategory(
    val title: String,
    val badge: String,
    val description: String
) {
    JAMB("JAMB UTME", "120-min CBT • 40-min Subject Goal", "Unified Tertiary Matriculation Examination structured syllabus & brochure"),
    WAEC("WAEC SSCE", "Authoritative Syllabus", "West African Senior School Certificate Examination official syllabus"),
    NECO("NECO SSCE", "SSCE Syllabus", "National Examinations Council Senior School Certificate syllabus"),
    PRIMARY("Primary 1 – 6", "Basic Education", "Nigerian Universal Basic Education Primary 1 to Primary 6 curriculum"),
    JSS("JSS 1 – JSS 3", "Junior Secondary", "Junior Secondary School curriculum for BECE readiness"),
    SSS("SSS 1 – SSS 3", "Senior Secondary", "Senior Secondary School core & elective curriculum")
}

data class SyllabusTopic(
    val id: String,
    val title: String,
    val subtopics: List<String>,
    val objectives: List<String>,
    val recommendedMinutes: Int = 40
)

data class SyllabusSubject(
    val id: String,
    val category: CurriculumCategory,
    val levelLabel: String,
    val name: String,
    val code: String,
    val overview: String,
    val authoritativeSource: String,
    val topics: List<SyllabusTopic>
)

data class JambBrochureEntry(
    val faculty: String,
    val programme: String,
    val utmeSubjects: List<String>,
    val oLevelRequirements: String
)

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

    val jambBrochure: List<JambBrochureEntry> = listOf(
        JambBrochureEntry(
            faculty = "Engineering & Technology",
            programme = "Computer Engineering / Electrical & Electronics Engineering",
            utmeSubjects = listOf("Use of English", "Mathematics", "Physics", "Chemistry"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Physics, Chemistry, and one other science subject."
        ),
        JambBrochureEntry(
            faculty = "Medical & Health Sciences",
            programme = "Medicine and Surgery (MBBS) / Nursing Science",
            utmeSubjects = listOf("Use of English", "Biology", "Chemistry", "Physics"),
            oLevelRequirements = "5 SSCE credits in English Language, Mathematics, Biology, Chemistry, and Physics at not more than two sittings."
        ),
        JambBrochureEntry(
            faculty = "Social & Management Sciences",
            programme = "Economics / Accounting / Business Administration",
            utmeSubjects = listOf("Use of English", "Mathematics", "Economics", "Government or Commerce"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Economics, and two other social science/commercial subjects."
        ),
        JambBrochureEntry(
            faculty = "Law & Humanities",
            programme = "Law (LL.B)",
            utmeSubjects = listOf("Use of English", "Literature-in-English", "Government", "CRS/IRS or History"),
            oLevelRequirements = "5 SSCE credits including English Language, Literature-in-English, and Mathematics (at least pass/credit per institution)."
        ),
        JambBrochureEntry(
            faculty = "Sciences",
            programme = "Computer Science / Data Science",
            utmeSubjects = listOf("Use of English", "Mathematics", "Physics", "Chemistry or Biology or Economics"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Physics, and two other science subjects."
        )
    )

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

    fun jambSyllabusAsJsonString(subject: SyllabusSubject): String {
        val root = JSONObject()
        root.put("exam", "JAMB UTME")
        root.put("subject", subject.name)
        root.put("code", subject.code)
        root.put("recommendedStudyGoalMinutes", 40)
        root.put("examTimerMinutes", 120)
        val topicsArr = JSONArray()
        subject.topics.forEach { t ->
            topicsArr.put(JSONObject().apply {
                put("id", t.id)
                put("topic", t.title)
                put("subtopics", JSONArray(t.subtopics))
                put("objectives", JSONArray(t.objectives))
            })
        }
        root.put("topics", topicsArr)
        return root.toString(2)
    }

    private fun buildSubjects(): List<SyllabusSubject> = listOf(
        // ==================== JAMB UTME (Structured JSON/Tabular Format) ====================
        SyllabusSubject(
            id = "jamb_english",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Use of English",
            code = "UTME-ENG",
            overview = "Compulsory UTME paper testing comprehension, lexis & structure, oral forms, and essay reasoning.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_eng_comprehension",
                    title = "Comprehension & Summary",
                    subtopics = listOf("Main ideas & supporting details", "Inference & tone", "Contextual vocabulary"),
                    objectives = listOf("Identify main points and implied meanings in passages", "Deduce word meanings from context")
                ),
                SyllabusTopic(
                    id = "jamb_eng_lexis",
                    title = "Lexis & Structure",
                    subtopics = listOf("Concord & agreement", "Idioms & collocations", "Antonyms, synonyms & registers"),
                    objectives = listOf("Apply standard English grammar rules accurately", "Distinguish registers across science, law, and commerce")
                ),
                SyllabusTopic(
                    id = "jamb_eng_oral",
                    title = "Oral Forms",
                    subtopics = listOf("Vowel & consonant contrasts", "Word stress & emphatic stress", "Intonation patterns"),
                    objectives = listOf("Recognize phonetic contrasts and stress placement in spoken English")
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_math",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Mathematics",
            code = "UTME-MTH",
            overview = "Number bases, algebra, geometry, trigonometry, calculus, and statistics for UTME.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_mth_number_bases",
                    title = "Number Bases, Indices & Logarithms",
                    subtopics = listOf("Base 2 to Base 10 conversions", "Laws of indices", "Laws of logarithms & surds"),
                    objectives = listOf("Convert numbers across bases", "Simplify expressions using laws of indices and surds")
                ),
                SyllabusTopic(
                    id = "jamb_mth_quadratics",
                    title = "Quadratic Equations & Inequalities",
                    subtopics = listOf("Factorization & completing the square", "Discriminant & roots", "Linear & quadratic inequalities"),
                    objectives = listOf("Solve quadratic equations by factorization and formula", "Graph and interpret inequality regions")
                ),
                SyllabusTopic(
                    id = "jamb_mth_calculus",
                    title = "Differentiation & Integration",
                    subtopics = listOf("Limits & first principles", "Maxima, minima & rates of change", "Definite integrals & area under curves"),
                    objectives = listOf("Differentiate algebraic and trigonometric functions", "Compute areas bounded by curves")
                ),
                SyllabusTopic(
                    id = "jamb_mth_prob_stats",
                    title = "Statistics & Probability",
                    subtopics = listOf("Mean, median, mode & standard deviation", "Permutations & combinations", "Mutually exclusive & independent events"),
                    objectives = listOf("Calculate measures of dispersion", "Evaluate probabilities of compound events")
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_physics",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Physics",
            code = "UTME-PHY",
            overview = "Mechanics, thermal physics, waves, electricity, magnetism, and modern physics.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_phy_motion",
                    title = "Motion, Vectors & Newton's Laws",
                    subtopics = listOf("Equations of uniformly accelerated motion", "Projectile motion", "Momentum & conservation laws"),
                    objectives = listOf("Resolve vectors and solve projectile problems", "Apply Newton's three laws of motion")
                ),
                SyllabusTopic(
                    id = "jamb_phy_electricity",
                    title = "Current Electricity & Circuits",
                    subtopics = listOf("Ohm's law & internal resistance", "Series and parallel networks", "Electrical energy & power (₦ tariff calculations)"),
                    objectives = listOf("Compute equivalent resistance, current, and EMF", "Calculate electrical energy cost in kWh and ₦")
                ),
                SyllabusTopic(
                    id = "jamb_phy_waves",
                    title = "Waves, Light & Sound",
                    subtopics = listOf("Wave equation v = fλ", "Reflection, refraction & lenses", "Resonance in air columns & strings"),
                    objectives = listOf("Apply lens and mirror formulas", "Determine harmonics in open and closed pipes")
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_chemistry",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Chemistry",
            code = "UTME-CHM",
            overview = "Stoichiometry, periodicity, chemical bonding, equilibrium, electrolysis, and organic chemistry.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_chm_stoich",
                    title = "Stoichiometry & Mole Concept",
                    subtopics = listOf("Relative atomic & molar mass", "Gas laws (Boyle, Charles, Ideal gas)", "Volumetric titration calculations"),
                    objectives = listOf("Balance chemical equations and compute reacting masses", "Solve acid-base titration stoichiometry")
                ),
                SyllabusTopic(
                    id = "jamb_chm_electrolysis",
                    title = "Redox Reactions & Electrolysis",
                    subtopics = listOf("Oxidation numbers", "Faraday's first and second laws", "Industrial extraction of Aluminium & Iron"),
                    objectives = listOf("Identify oxidizing and reducing agents", "Calculate mass deposited during electrolysis")
                ),
                SyllabusTopic(
                    id = "jamb_chm_organic",
                    title = "Hydrocarbons & Functional Groups",
                    subtopics = listOf("Alkanes, alkenes, alkynes", "Alkanols, alkanoic acids & esters", "Polymers & petroleum refining in Nigeria"),
                    objectives = listOf("Name and draw structural isomers using IUPAC rules", "Explain fractional distillation of crude oil")
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_biology",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Biology",
            code = "UTME-BIO",
            overview = "Cell organization, physiology, Nigerian ecosystems, genetics, and evolution.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_bio_cell",
                    title = "Cell Structure & Transport",
                    subtopics = listOf("Plant vs animal cells", "Diffusion, osmosis & active transport", "Mitosis & meiosis"),
                    objectives = listOf("Describe organelle functions", "Explain turgidity and plasmolysis in plant tissues")
                ),
                SyllabusTopic(
                    id = "jamb_bio_genetics",
                    title = "Heredity & Genetics",
                    subtopics = listOf("Mendelian monohybrid & dihybrid crosses", "Sex-linked traits & blood groups", "Variation & natural selection"),
                    objectives = listOf("Predict phenotypic ratios using Punnett squares", "Explain ABO blood group inheritance")
                ),
                SyllabusTopic(
                    id = "jamb_bio_ecology",
                    title = "Nigerian Biomes & Ecology",
                    subtopics = listOf("Mangrove, rainforest & savanna biomes", "Food chains, energy pyramids & nutrient cycles", "Conservation of natural resources"),
                    objectives = listOf("Classify Nigerian vegetation zones", "Analyze trophic energy transfer")
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_economics",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Economics",
            code = "UTME-ECO",
            overview = "Microeconomics, demand and supply, market structures, national income, and Nigerian public finance.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_eco_demand_supply",
                    title = "Theory of Demand, Supply & Elasticity",
                    subtopics = listOf("Laws of demand and supply", "Price & income elasticity", "Equilibrium price & ₦ market shifts"),
                    objectives = listOf("Compute price elasticity coefficients", "Analyze effects of taxes and subsidies on equilibrium")
                ),
                SyllabusTopic(
                    id = "jamb_eco_money_banking",
                    title = "Money, Inflation & CBN Monetary Policy",
                    subtopics = listOf("Functions of money", "Central Bank of Nigeria instruments", "Causes & control of inflation"),
                    objectives = listOf("Explain how CBN controls money supply", "Distinguish demand-pull and cost-push inflation")
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_government",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Government",
            code = "UTME-GOV",
            overview = "Political concepts, Nigerian constitutional development, federalism, and international organizations.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_gov_constitutions",
                    title = "Nigerian Constitutional Development",
                    subtopics = listOf("Clifford (1922) to Macpherson (1951)", "Independence (1960) & Republican (1963) Constitutions", "1999 Constitution & Separation of Powers"),
                    objectives = listOf("Trace key features of Nigerian pre- and post-independence constitutions")
                ),
                SyllabusTopic(
                    id = "jamb_gov_ecowas_au",
                    title = "Nigeria's Foreign Policy & ECOWAS",
                    subtopics = listOf("Africa as centerpiece of foreign policy", "ECOWAS objectives & challenges", "African Union & United Nations"),
                    objectives = listOf("Evaluate Nigeria's peacekeeping and regional integration roles")
                )
            )
        ),

        // ==================== WAEC SSCE (Authoritative WAEC Syllabus Documents) ====================
        SyllabusSubject(
            id = "waec_english",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "English Language",
            code = "WASSCE-302",
            overview = "Paper 1 (Objective), Paper 2 (Essay, Comprehension & Summary), and Paper 3 (Test of Orals).",
            authoritativeSource = "Supplied WAEC WASSCE Syllabus Document",
            topics = listOf(
                SyllabusTopic(
                    id = "waec_eng_essay",
                    title = "Continuous Writing & Essay Genres",
                    subtopics = listOf("Formal & informal letters", "Argumentative & speech writing", "Narrative & expository essays"),
                    objectives = listOf("Organize paragraphs with coherence, register, and mechanical accuracy")
                ),
                SyllabusTopic(
                    id = "waec_eng_summary",
                    title = "WASSCE Comprehension & Summary",
                    subtopics = listOf("Answering in own words", "Grammatical name & function", "Figurative expressions"),
                    objectives = listOf("Identify clauses/phrases and their grammatical functions", "Write concise summary sentences")
                )
            )
        ),
        SyllabusSubject(
            id = "waec_math",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "General Mathematics",
            code = "WASSCE-402",
            overview = "Core WASSCE Paper 1 (Objective) & Paper 2 (Theory) covering algebra, geometry, mensuration, and statistics.",
            authoritativeSource = "Supplied WAEC WASSCE Syllabus Document",
            topics = listOf(
                SyllabusTopic(
                    id = "waec_mth_circle_theorems",
                    title = "Circle Geometry & Plane Theorems",
                    subtopics = listOf("Angle at centre vs circumference", "Cyclic quadrilaterals", "Alternate segment theorem"),
                    objectives = listOf("Prove and apply WASSCE circle theorems to calculate unknown angles")
                ),
                SyllabusTopic(
                    id = "waec_mth_mensuration",
                    title = "Mensuration of Solids & Frustums",
                    subtopics = listOf("Cones, pyramids & spheres", "Surface area & volume of frustums", "Latitude & longitude distances"),
                    objectives = listOf("Compute total surface area and volume of composite solids")
                ),
                SyllabusTopic(
                    id = "waec_mth_commercial",
                    title = "Commercial Arithmetic (₦)",
                    subtopics = listOf("Compound interest & depreciation", "Hire purchase & VAT", "Foreign exchange & rates"),
                    objectives = listOf("Solve real-world Nigerian financial math problems in Naira (₦)")
                )
            )
        ),
        SyllabusSubject(
            id = "waec_physics",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Physics",
            code = "WASSCE-512",
            overview = "Theory and practical alternative physics covering mechanics, heat, optics, fields, and electronics.",
            authoritativeSource = "Supplied WAEC WASSCE Syllabus Document",
            topics = listOf(
                SyllabusTopic(
                    id = "waec_phy_heat",
                    title = "Thermal Physics & Latent Heat",
                    subtopics = listOf("Specific heat capacity", "Latent heat of fusion & vaporization", "Method of mixtures"),
                    objectives = listOf("Calculate heat energy transfers and equilibrium temperatures")
                ),
                SyllabusTopic(
                    id = "waec_phy_fields",
                    title = "Gravitational, Electric & Magnetic Fields",
                    subtopics = listOf("Coulomb's law & capacitance", "Electromagnetic induction", "Transformers & power transmission"),
                    objectives = listOf("Apply transformer turns ratio and Faraday's law of induction")
                )
            )
        ),
        SyllabusSubject(
            id = "waec_chemistry",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Chemistry",
            code = "WASSCE-505",
            overview = "Quantitative & qualitative practical analysis alongside inorganic, physical, and organic chemistry.",
            authoritativeSource = "Supplied WAEC WASSCE Syllabus Document",
            topics = listOf(
                SyllabusTopic(
                    id = "waec_chm_acids_salts",
                    title = "Acids, Bases, Salts & pH",
                    subtopics = listOf("Indicators & pH scale", "Preparation of soluble & insoluble salts", "Qualitative cation/anion tests"),
                    objectives = listOf("Predict salt test observations for Fe²⁺, Fe³⁺, Cu²⁺, SO₄²⁻, and Cl⁻")
                ),
                SyllabusTopic(
                    id = "waec_chm_rates",
                    title = "Rates of Reaction & Equilibrium",
                    subtopics = listOf("Collision theory", "Le Chatelier's principle", "Haber & Contact processes"),
                    objectives = listOf("Explain effects of temperature, pressure, and catalysts on equilibrium yield")
                )
            )
        ),
        SyllabusSubject(
            id = "waec_biology",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Biology",
            code = "WASSCE-504",
            overview = "Plant and animal physiology, nervous coordination, reproduction, ecology, and genetics.",
            authoritativeSource = "Supplied WAEC WASSCE Syllabus Document",
            topics = listOf(
                SyllabusTopic(
                    id = "waec_bio_homeostasis",
                    title = "Homeostasis & Excretion",
                    subtopics = listOf("Structure of the mammalian kidney", "Osmoregulation & urine formation", "Role of the liver & skin"),
                    objectives = listOf("Trace ultrafiltration and selective reabsorption in the nephron")
                ),
                SyllabusTopic(
                    id = "waec_bio_photosynthesis",
                    title = "Plant Nutrition & Transport",
                    subtopics = listOf("Light and dark stages of photosynthesis", "Transpiration & potometer experiments", "Xylem and phloem translocation"),
                    objectives = listOf("Identify limiting factors of photosynthesis and mineral deficiency symptoms")
                )
            )
        ),
        SyllabusSubject(
            id = "waec_commerce",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Commerce",
            code = "WASSCE-103",
            overview = "Trade, aids to trade, banking, insurance, and business organizations in Nigeria.",
            authoritativeSource = "Supplied WAEC WASSCE Syllabus Document",
            topics = listOf(
                SyllabusTopic(
                    id = "waec_com_trade",
                    title = "Home Trade, Retail & Wholesale",
                    subtopics = listOf("Channels of distribution", "Documents used in trade", "E-commerce & modern payment systems in ₦"),
                    objectives = listOf("Distinguish functions of wholesalers and retailers in Nigerian commerce")
                )
            )
        ),

        // ==================== NECO SSCE ====================
        SyllabusSubject(
            id = "neco_math",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Mathematics",
            code = "NECO-MTH",
            overview = "NECO SSCE objective and essay mathematics covering trigonometry, matrices, vectors, and calculus.",
            authoritativeSource = "NECO SSCE Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "neco_mth_trig",
                    title = "Trigonometry, Bearings & Elevation",
                    subtopics = listOf("Sine and cosine rules", "Three-figure bearings", "Angles of elevation and depression"),
                    objectives = listOf("Solve non-right triangle navigation and survey problems")
                ),
                SyllabusTopic(
                    id = "neco_mth_matrices",
                    title = "Matrices & Determinants",
                    subtopics = listOf("Matrix addition & multiplication", "2×2 determinant & inverse", "Solving simultaneous linear equations"),
                    objectives = listOf("Use inverse matrices to solve 2-variable linear systems")
                )
            )
        ),
        SyllabusSubject(
            id = "neco_english",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "English Language",
            code = "NECO-ENG",
            overview = "NECO SSCE essay, comprehension, summary, lexis, structure, and oral English.",
            authoritativeSource = "NECO SSCE Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "neco_eng_grammar",
                    title = "Clauses, Phrases & Concord",
                    subtopics = listOf("Noun, adjectival & adverbial clauses", "Subject-verb agreement", "Reported speech"),
                    objectives = listOf("Identify grammatical units and correct concord errors")
                )
            )
        ),
        SyllabusSubject(
            id = "neco_civic",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Civic Education",
            code = "NECO-CIV",
            overview = "Values, citizenship, human rights, democracy, rule of law, and Nigerian national unity.",
            authoritativeSource = "NECO SSCE Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "neco_civ_democracy",
                    title = "Democracy, Rule of Law & Human Rights",
                    subtopics = listOf("Pillars of democracy", "Fundamental rights in the 1999 Constitution", "Civic duties & anti-corruption agencies"),
                    objectives = listOf("Explain constitutional safeguards and responsibilities of citizens")
                )
            )
        ),
        SyllabusSubject(
            id = "neco_chemistry",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Chemistry",
            code = "NECO-CHM",
            overview = "Atomic structure, periodicity, chemical kinetics, and industrial chemistry.",
            authoritativeSource = "NECO SSCE Syllabus",
            topics = listOf(
                SyllabusTopic(
                    id = "neco_chm_periodic",
                    title = "Periodic Table & Chemical Bonding",
                    subtopics = listOf("Electron configuration & orbitals", "Ionization energy & electronegativity trends", "Ionic, covalent & metallic bonds"),
                    objectives = listOf("Predict element properties from group and period positions")
                )
            )
        ),

        // ==================== PRIMARY 1 – PRIMARY 6 ====================
        SyllabusSubject(
            id = "pri1_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 1",
            name = "Mathematics",
            code = "PRI1-MTH",
            overview = "Foundational counting, place value to 100, simple addition/subtraction, and Nigerian coins/notes.",
            authoritativeSource = "NERDC Primary 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri1_mth_counting",
                    title = "Whole Numbers 1 – 100 & Place Value",
                    subtopics = listOf("Counting in 1s, 2s, 5s, 10s", "Tens and Units", "Ordering numbers"),
                    objectives = listOf("Count, read, and write whole numbers up to 100")
                ),
                SyllabusTopic(
                    id = "pri1_mth_money",
                    title = "Introduction to Nigerian Money (₦ & k)",
                    subtopics = listOf("Recognizing ₦5, ₦10, ₦20, ₦50 notes", "Simple shopping addition"),
                    objectives = listOf("Identify common Nigerian Naira denominations")
                )
            )
        ),
        SyllabusSubject(
            id = "pri2_english",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 2",
            name = "English Studies",
            code = "PRI2-ENG",
            overview = "Phonics, reading short stories, nouns, verbs, and sentence formation.",
            authoritativeSource = "NERDC Primary 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri2_eng_phonics",
                    title = "Phonics & Simple Sentences",
                    subtopics = listOf("Consonant blends", "Naming words (Nouns)", "Action words (Verbs)"),
                    objectives = listOf("Read short sentences fluently and identify nouns and verbs")
                )
            )
        ),
        SyllabusSubject(
            id = "pri3_science",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 3",
            name = "Basic Science & Technology",
            code = "PRI3-BST",
            overview = "Measurement of length and time, soil types, plants, animals, and water purification.",
            authoritativeSource = "NERDC Primary 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri3_bst_soil",
                    title = "Soil Types & Plants Around Us",
                    subtopics = listOf("Sandy, clayey & loamy soil", "Parts of a flowering plant", "Clean vs dirty water"),
                    objectives = listOf("Compare water retention across soil types")
                )
            )
        ),
        SyllabusSubject(
            id = "pri4_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 4",
            name = "Mathematics",
            code = "PRI4-MTH",
            overview = "Fractions, decimals, Roman numerals, perimeter, and money word problems in ₦.",
            authoritativeSource = "NERDC Primary 4 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri4_mth_fractions",
                    title = "Equivalent Fractions & Decimals",
                    subtopics = listOf("Proper & improper fractions", "Mixed numbers", "Adding & subtracting like fractions"),
                    objectives = listOf("Convert between improper fractions and mixed numbers")
                )
            )
        ),
        SyllabusSubject(
            id = "pri5_civic",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 5",
            name = "Civic Education",
            code = "PRI5-CIV",
            overview = "Nigerian national symbols, loyalty, leadership, and community cooperation.",
            authoritativeSource = "NERDC Primary 5 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri5_civ_loyalty",
                    title = "National Symbols & Civic Responsibility",
                    subtopics = listOf("Nigerian Coat of Arms & Flag", "Respect for public property", "Qualities of good leadership"),
                    objectives = listOf("Explain the meaning of Nigeria's national symbols")
                )
            )
        ),
        SyllabusSubject(
            id = "pri6_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 6",
            name = "Mathematics (Common Entrance Prep)",
            code = "PRI6-MTH",
            overview = "Ratios, percentages, profit and loss in ₦, area, volume, and quantitative reasoning.",
            authoritativeSource = "NERDC Primary 6 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri6_mth_ratio_percent",
                    title = "Ratio, Percentage & Profit/Loss (₦)",
                    subtopics = listOf("Direct proportion", "Percentage discount", "Cost price, selling price & profit %"),
                    objectives = listOf("Solve Naira profit, loss, and discount problems for Common Entrance")
                )
            )
        ),

        // ==================== JSS 1 – JSS 3 ====================
        SyllabusSubject(
            id = "jss1_math",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "Mathematics",
            code = "JSS1-MTH",
            overview = "Large numbers, LCM & HCF, basic algebraic simplification, and angles.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_mth_lcm_hcf",
                    title = "Factors, Multiples, LCM & HCF",
                    subtopics = listOf("Prime factorization", "Finding HCF and LCM", "Word problems"),
                    objectives = listOf("Express numbers as products of prime factors")
                )
            )
        ),
        SyllabusSubject(
            id = "jss1_basic_science",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "Basic Science",
            code = "JSS1-BSC",
            overview = "Living and non-living things, matter, human development, and environmental sanitation.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_bsc_matter",
                    title = "States of Matter & Living Things",
                    subtopics = listOf("Solid, liquid & gas properties", "Characteristics of living organisms (MR NIGER D)"),
                    objectives = listOf("Classify substances and explain changes of state")
                )
            )
        ),
        SyllabusSubject(
            id = "jss2_math",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 2",
            name = "Mathematics",
            code = "JSS2-MTH",
            overview = "Standard form, linear inequalities, Pythagoras theorem, and cylinder mensuration.",
            authoritativeSource = "NERDC JSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss2_mth_pythagoras",
                    title = "Pythagoras' Theorem & Right Triangles",
                    subtopics = listOf("Pythagorean triples", "Finding hypotenuse and legs", "Real-life ladder problems"),
                    objectives = listOf("Apply a² + b² = c² to solve right-angled triangle problems")
                )
            )
        ),
        SyllabusSubject(
            id = "jss2_business",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 2",
            name = "Business Studies",
            code = "JSS2-BUS",
            overview = "Office practice, bookkeeping, cash book in ₦, and consumer rights.",
            authoritativeSource = "NERDC JSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss2_bus_cashbook",
                    title = "Double-Entry Bookkeeping & Cash Book (₦)",
                    subtopics = listOf("Debit and credit principles", "Single & two-column cash book", "Contra entries"),
                    objectives = listOf("Record Naira cash and bank transactions accurately")
                )
            )
        ),
        SyllabusSubject(
            id = "jss3_math",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "Mathematics (BECE Prep)",
            code = "JSS3-MTH",
            overview = "Simultaneous linear equations, factorization, similarity, and BECE problem solving.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_mth_simultaneous",
                    title = "Simultaneous Linear Equations",
                    subtopics = listOf("Elimination method", "Substitution method", "Graphical solution"),
                    objectives = listOf("Solve simultaneous equations and model word problems")
                )
            )
        ),
        SyllabusSubject(
            id = "jss3_english",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "English Language (BECE Prep)",
            code = "JSS3-ENG",
            overview = "Active & passive voice, figures of speech, letter writing, and literature basics.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_eng_literature",
                    title = "Figures of Speech & Prose Appreciation",
                    subtopics = listOf("Simile, metaphor, personification & irony", "Plot, theme & characterization"),
                    objectives = listOf("Analyze literary devices in BECE set texts")
                )
            )
        ),

        // ==================== SSS 1 – SSS 3 ====================
        SyllabusSubject(
            id = "sss1_math",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "Mathematics",
            code = "SSS1-MTH",
            overview = "Sets, logic, indices, logarithms, modular arithmetic, and trigonometry basics.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_mth_sets",
                    title = "Set Theory & Venn Diagrams",
                    subtopics = listOf("Union, intersection & complement", "Two- and three-set Venn diagrams"),
                    objectives = listOf("Solve real-world cardinality problems with Venn diagrams")
                )
            )
        ),
        SyllabusSubject(
            id = "sss1_physics",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "Physics",
            code = "SSS1-PHY",
            overview = "Units & dimensions, linear motion, work/energy/power, and heat transfer.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_phy_units",
                    title = "Fundamental Quantities, Units & Work/Energy",
                    subtopics = listOf("SI units & dimensional analysis", "Kinetic & potential energy", "Conservation of mechanical energy"),
                    objectives = listOf("Derive dimensions of physical quantities and compute mechanical power")
                )
            )
        ),
        SyllabusSubject(
            id = "sss2_chemistry",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 2",
            name = "Chemistry",
            code = "SSS2-CHM",
            overview = "Thermochemistry, chemical equilibrium, halogens, nitrogen, and sulfur compounds.",
            authoritativeSource = "NERDC SSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss2_chm_energetics",
                    title = "Enthalpy Changes & Exothermic/Endothermic Reactions",
                    subtopics = listOf("Energy profile diagrams", "Activation energy", "Heat of combustion & neutralization"),
                    objectives = listOf("Interpret reaction energy diagrams and calculate ΔH")
                )
            )
        ),
        SyllabusSubject(
            id = "sss2_biology",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 2",
            name = "Biology",
            code = "SSS2-BIO",
            overview = "Digestive, circulatory, respiratory, and excretory systems across organisms.",
            authoritativeSource = "NERDC SSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss2_bio_circulation",
                    title = "Mammalian Heart & Double Circulation",
                    subtopics = listOf("Arteries, veins & capillaries", "Pulmonary vs systemic circulation", "Blood clotting & immunity"),
                    objectives = listOf("Trace oxygenated and deoxygenated blood through heart chambers")
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_math",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Mathematics",
            code = "SSS3-MTH",
            overview = "Calculus, coordinate geometry, probability distributions, and WASSCE/JAMB synthesis.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_mth_coord_geom",
                    title = "Coordinate Geometry of Straight Lines & Circles",
                    subtopics = listOf("Gradient, midpoint & distance", "Parallel & perpendicular lines", "Equation of a circle"),
                    objectives = listOf("Find equations of tangents and lines from geometric conditions")
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_accounting",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Financial Accounting",
            code = "SSS3-ACC",
            overview = "Partnership accounts, company accounts, public sector accounting, and Nigerian financial reporting in ₦.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_acc_partnership",
                    title = "Partnership Appropriation & Goodwill (₦)",
                    subtopics = listOf("Interest on capital & drawings", "Profit sharing ratios", "Admission & revaluation"),
                    objectives = listOf("Prepare partnership appropriation and capital accounts in Naira (₦)")
                )
            )
        )
    )
}
