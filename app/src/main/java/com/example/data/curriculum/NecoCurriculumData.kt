package com.example.data.curriculum

internal object NecoCurriculumData {

    fun buildNecoSubjects(): List<SyllabusSubject> = listOf(
        SyllabusSubject(
            id = "neco_math",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Mathematics",
            code = "NECO-MTH",
            overview = "NECO SSCE Paper I (Objective) and Paper II (Essay) covering trigonometry, matrices, vectors, sequences, and calculus.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective questions, 1h15m) + Paper II (Essay Part I Compulsory + Part II Electives, 2h30m).",
            paperRequirements = listOf("NECO Paper I: 60 Objectives", "NECO Paper II: Structured Essay & Construction"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_mth_trig",
                    title = "Trigonometry, Bearings & Elevation",
                    subtopics = listOf("Sine and cosine rules", "Three-figure bearings", "Angles of elevation and depression"),
                    objectives = listOf("Solve non-right triangle navigation and survey problems"),
                    learningMaterial = "NECO trigonometry questions frequently pair three-figure bearings (measured clockwise from North 000°) with the Cosine Rule: a² = b² + c² − 2bc·cosA."
                ),
                SyllabusTopic(
                    id = "neco_mth_matrices",
                    title = "Matrices & Determinants",
                    subtopics = listOf("Matrix addition & multiplication", "2×2 determinant & inverse", "Solving simultaneous linear equations"),
                    objectives = listOf("Use inverse matrices to solve 2-variable linear systems"),
                    learningMaterial = "Unlike WAEC General Mathematics, NECO SSCE Mathematics directly tests 2×2 matrix determinants |A| = ad − bc, singular matrices (|A| = 0), and matrix inversion A⁻¹ = (1/|A|)[d −b; −c a]."
                ),
                SyllabusTopic(
                    id = "neco_mth_sequences_calculus",
                    title = "Sequences, Series & Introductory Calculus",
                    subtopics = listOf("Arithmetic & Geometric Progressions (AP/GP)", "Sum to infinity of GP", "Gradient of curves & definite integration"),
                    objectives = listOf("Calculate nth terms, sums to infinity, and areas under polynomial curves"),
                    learningMaterial = "For GP with |r| < 1, S∞ = a/(1 − r). Differentiation finds instantaneous rate of change; integration reverses differentiation to compute bounded area."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_english",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "English Language",
            code = "NECO-ENG",
            overview = "NECO SSCE Paper I (Objective), Paper II (Essay, Comprehension & Summary), and Paper III (Test of Orals).",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (100 Objective items including sentence interpretation & register cloze) + Paper II (Essay/Comprehension/Summary) + Paper III (Orals).",
            paperRequirements = listOf("NECO Paper I: 100 Objective Questions", "Paper II: Essay, Comprehension & Summary", "Paper III: Oral English"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_eng_grammar",
                    title = "Clauses, Phrases & Concord",
                    subtopics = listOf("Noun, adjectival & adverbial clauses", "Subject-verb agreement", "Reported speech", "Question tags & tense sequence"),
                    objectives = listOf("Identify grammatical units and correct concord errors"),
                    learningMaterial = "To identify grammatical name in NECO Paper II, look at the introducer and test replacement: if it replaces a noun (subject/object of a verb), it is a Noun Clause; if it qualifies a preceding noun, an Adjectival Clause."
                ),
                SyllabusTopic(
                    id = "neco_eng_composition",
                    title = "NECO Essay Writing, Register & Summary Skills",
                    subtopics = listOf("Expository & debate speeches", "Register cloze passage vocabulary", "Sentence-based summary distillation"),
                    objectives = listOf("Craft balanced arguments and complete domain-specific cloze passages"),
                    learningMaterial = "NECO Paper I includes a 10–15 blank thematic register passage (e.g., banking, aviation, judiciary). Read the entire paragraph first to align word colocation."
                ),
                SyllabusTopic(
                    id = "neco_eng_orals",
                    title = "NECO Paper III: Phonetics, Stress & Intonation",
                    subtopics = listOf("Vowel length & schwa /ə/", "Consonant clusters & silent letters", "Stress in compound words & emphatic stress"),
                    objectives = listOf("Match phonetic symbols to words and apply rising/falling intonation rules"),
                    learningMaterial = "Wh-questions and commands end on falling intonation; Yes/No questions and polite requests use rising intonation."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_civic",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Civic Education",
            code = "NECO-CIV",
            overview = "NECO SSCE Paper I (Objective) and Paper II (Essay) on values, citizenship, human rights, democracy, and national cohesion.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective) + Paper II (Structured Essay on Nigerian Constitutionalism & Civic Duties).",
            paperRequirements = listOf("Compulsory NECO SSCE Subject", "Paper I Objective + Paper II Essay"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_civ_democracy",
                    title = "Democracy, Rule of Law & Human Rights",
                    subtopics = listOf("Pillars of democracy", "Fundamental rights in the 1999 Constitution", "Civic duties & anti-corruption agencies (EFCC, ICPC)"),
                    objectives = listOf("Explain constitutional safeguards and responsibilities of citizens"),
                    learningMaterial = "NECO stresses practical roles of Nigerian accountability agencies: ICPC focuses on public-sector ethical corruption & bribery; EFCC investigates economic & financial crimes."
                ),
                SyllabusTopic(
                    id = "neco_civ_order_cultism",
                    title = "Orderliness, Cultism Eradication & Public Service",
                    subtopics = listOf("Constituted authority", "Causes & dangers of campus cultism", "Inter-communal conflict resolution"),
                    objectives = listOf("Propose preventive civic strategies against cultism and human trafficking"),
                    learningMaterial = "Preventive strategies include value re-orientation, mentoring, transparent justice, and strengthening family and school counselling units."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_chemistry",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Chemistry",
            code = "NECO-CHM",
            overview = "NECO SSCE Papers I, II & III covering atomic orbitals, periodicity, kinetics, volumetric & qualitative lab analysis.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective), Paper II (Essay Theory), Paper III (Practical Volumetric Titration & Qualitative Analysis).",
            paperRequirements = listOf("Paper III: Laboratory Practical (Titration + Salt Analysis)"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_chm_periodic",
                    title = "Periodic Table & Chemical Bonding",
                    subtopics = listOf("Electron configuration & s,p,d orbitals", "Ionization energy & electronegativity trends", "Ionic, covalent, coordinate & metallic bonds"),
                    objectives = listOf("Predict element properties from group and period positions"),
                    learningMaterial = "Coordinate (dative) covalent bonding occurs when one donor atom contributes both shared electrons, such as NH₃ donating its lone pair to H⁺ to form NH₄⁺."
                ),
                SyllabusTopic(
                    id = "neco_chm_metals_nonmetals",
                    title = "Metals, Non-Metals & Nigerian Mineral Processing",
                    subtopics = listOf("Blast furnace extraction of Iron (Itakpe/Ajaokuta)", "Allotropes of Carbon & Sulfur", "Halogen displacement & water hardness"),
                    objectives = listOf("Contrast extraction methods by metal reactivity series"),
                    learningMaterial = "Highly reactive metals (Na, Ca, Al) require electrolytic extraction; moderately reactive metals (Fe, Zn, Pb) are reduced using carbon or CO."
                ),
                SyllabusTopic(
                    id = "neco_chm_practical",
                    title = "NECO Paper III: Redox Titration & Gas Identification",
                    subtopics = listOf("KMnO₄ / Fe²⁺ self-indicating redox titration", "NH₃, SO₂, CO₂, H₂S, NO₂ confirmatory gas tests", "Heat action on nitrates & carbonates"),
                    objectives = listOf("Write balanced ionic equations and confirm evolved gases accurately"),
                    learningMaterial = "Acidified KMnO₄ turns from deep purple to colourless (permanent pale pink endpoint) when titrated against Fe²⁺ or oxalate ions—no external indicator is required."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_physics",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Physics",
            code = "NECO-PHY",
            overview = "NECO SSCE Papers I, II & III spanning mechanics, thermodynamics, wave optics, electromagnetism, and quantum physics.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective), Paper II (Structured Essay), Paper III (Laboratory Practical: Mechanics, Light & Electricity).",
            paperRequirements = listOf("Paper III: 3 Experimental Setups (Select 2) with Error Margin Reporting"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_phy_mechanics",
                    title = "Simple Harmonic Motion, Pressure & Fluid Mechanics",
                    subtopics = listOf("Pendulum & loaded spring oscillations", "Archimedes' principle & upthrust", "Viscosity & terminal velocity"),
                    objectives = listOf("Compute period of oscillation and buoyant upthrust in fluids"),
                    learningMaterial = "Period of a simple pendulum T = 2π√(L/g). Squaring gives T² = (4π²/g)L, so plotting T² against L gives a straight line through the origin with slope 4π²/g."
                ),
                SyllabusTopic(
                    id = "neco_phy_waves_ac",
                    title = "Alternating Current (A.C.) Circuits & Sound Waves",
                    subtopics = listOf("R.M.S. vs peak voltage/current", "Reactance, impedance & RLC resonance", "Beats, echoes & Doppler concepts"),
                    objectives = listOf("Calculate impedance Z = √(R² + (X_L − X_C)²) and resonant frequency"),
                    learningMaterial = "At series RLC resonance, inductive reactance X_L equals capacitive reactance X_C, making impedance minimum (Z = R) and current maximum."
                ),
                SyllabusTopic(
                    id = "neco_phy_nuclear",
                    title = "Paper III Practical & Nuclear/Electronics Applications",
                    subtopics = listOf("Potentiometer vs Wheatstone bridge", "P-N junction diodes & rectification", "Binding energy & fission/fusion"),
                    objectives = listOf("Interpret diode I-V curves and minimize meter bridge contact errors"),
                    learningMaterial = "Full-wave bridge rectification uses 4 diodes and a smoothing capacitor to convert AC into steady DC."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_biology",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Biology",
            code = "NECO-BIO",
            overview = "NECO SSCE classification, genetics, ecological succession, human health, and Paper III Specimen Practicals.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective), Paper II (Theory), Paper III (Practical Specimen Morphology & Classification).",
            paperRequirements = listOf("Paper III: Plant/Animal Specimen Identification & Economic Importance"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_bio_diversity",
                    title = "Taxonomy, Microorganisms & Public Health",
                    subtopics = listOf("Five-kingdom classification", "Vector-borne diseases (Malaria, Cholera, Bilharzia)", "Immunization & sewage treatment"),
                    objectives = listOf("Match vectors to pathogens and propose community hygiene interventions"),
                    learningMaterial = "Female Anopheles mosquito transmits Plasmodium (malaria); Aedes transmits yellow fever; Blackfly (Simulium) transmits Onchocerca (river blindness)."
                ),
                SyllabusTopic(
                    id = "neco_bio_coordination",
                    title = "Nervous System, Sense Organs & Plant Hormones",
                    subtopics = listOf("Eye accommodation & myopia/hypermetropia", "Ear balance & hearing", "Auxins, gibberellins & tropisms"),
                    objectives = listOf("Compare endocrine vs nervous coordination and correct vision defects with lenses"),
                    learningMaterial = "Short-sightedness (myopia) focuses light in front of the retina and is corrected with a diverging (concave) lens; long-sightedness (hypermetropia) uses a converging (convex) lens."
                ),
                SyllabusTopic(
                    id = "neco_bio_eco",
                    title = "Ecology, Biomes & Environmental Conservation",
                    subtopics = listOf("Ecological factors & habitats", "Food webs & pyramids of energy", "Pollution control & Nigerian conservation"),
                    objectives = listOf("Analyze biotic/abiotic interactions and evaluate conservation strategies in Nigeria"),
                    learningMaterial = "Abiotic factors (light, temperature, rainfall, edaphic soil pH) shape Nigerian biomes from coastal mangroves to Sahel savanna. Sustainable conservation protects biodiversity via forest reserves, afforestation, and controlled fishing."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_economics",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Economics",
            code = "NECO-ECO",
            overview = "NECO SSCE economic theory, quantitative schedules, Nigerian financial institutions, and development planning.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective) + Paper II (Section A Data Response / Quantitative, Section B Essay).",
            paperRequirements = listOf("NECO Section A Quantitative Calculation Compulsory"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_eco_utility_cost",
                    title = "Consumer Behaviour (Utility) & Cost Schedules",
                    subtopics = listOf("Total vs Marginal Utility & diminishing returns", "Consumer equilibrium MUₓ/Pₓ = MUᵧ/Pᵧ", "Short-run & long-run cost curves"),
                    objectives = listOf("Derive consumer equilibrium and interpret marginal utility schedules"),
                    learningMaterial = "Law of Diminishing Marginal Utility: each extra unit consumed yields smaller additional satisfaction; total utility reaches maximum when marginal utility equals zero."
                ),
                SyllabusTopic(
                    id = "neco_eco_planning_nigeria",
                    title = "Economic Planning, Fiscal Federalism & Petroleum",
                    subtopics = listOf("National budgets & deficit financing", "Capital market (NGX, SEC)", "AfDB, World Bank & IMF roles"),
                    objectives = listOf("Distinguish money market (short-term treasury bills) from capital market (long-term equities)"),
                    learningMaterial = "Money market instruments mature within 1 year (Treasury Bills, Commercial Paper); Capital market trades long-term bonds and stocks regulated by Nigeria's SEC."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_government",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Government",
            code = "NECO-GOV",
            overview = "NECO SSCE political systems, Nigerian federalism, civil service administration, and African regional institutions.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective) + Paper II (Theory covering Political Concepts & Nigerian Government).",
            paperRequirements = listOf("Paper I Objective + Paper II Essay"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_gov_federalism",
                    title = "Nigerian Federalism, Revenue Allocation & Minorities",
                    subtopics = listOf("Willink Commission (1957)", "State creation (1967, 1976, 1991, 1996)", "Derivation, population & equality principles"),
                    objectives = listOf("Evaluate fiscal federalism challenges and minority safeguards in Nigeria"),
                    learningMaterial = "The 1957 Willink Minorities Commission recommended entrenched Fundamental Human Rights and Niger Delta Development Board rather than immediate pre-independence state splitting."
                ),
                SyllabusTopic(
                    id = "neco_gov_electoral_civil",
                    title = "Electoral Systems, INEC & Ombudsman",
                    subtopics = listOf("Simple plurality vs proportional representation", "Functions of INEC & Public Complaints Commission", "Press freedom & public opinion"),
                    objectives = listOf("Compare electoral systems and safeguards for free and fair elections"),
                    learningMaterial = "Nigeria uses First-Past-The-Post (simple majority) for legislative seats, while Presidential elections require both overall plurality AND at least 25% of votes in two-thirds of states + FCT."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_commerce",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Commerce",
            code = "NECO-COM",
            overview = "NECO SSCE commercial activities, transportation, warehousing, banking, advertising, and contract law.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective) + Paper II (Structured Essay).",
            paperRequirements = listOf("Contract Law & Commercial Calculations in ₦"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_com_contract_law",
                    title = "Business Law: Contracts, Agency & Sale of Goods",
                    subtopics = listOf("Offer, acceptance, consideration & capacity", "Breach of contract remedies", "Rights of buyer & seller"),
                    objectives = listOf("Distinguish a valid contract from an invitation to treat"),
                    learningMaterial = "Displaying priced goods on a supermarket shelf is an 'invitation to treat', not an offer; the customer makes the offer at the checkout counter."
                ),
                SyllabusTopic(
                    id = "neco_com_logistics",
                    title = "Warehousing, Transport & Marketing Mix",
                    subtopics = listOf("Bonded vs public warehouses", "Pipeline, rail, air & maritime transport", "4 Ps: Product, Price, Place, Promotion"),
                    objectives = listOf("Select optimal transport modes and warehousing types for Nigerian exports"),
                    learningMaterial = "Bonded warehouses hold dutiable imports under customs supervision until excise/import duty is settled in Naira."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_accounting",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Financial Accounting",
            code = "NECO-ACC",
            overview = "NECO SSCE accounting concepts, departmental accounts, branch accounts, and public sector IPSAS/treasury basics.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective) + Paper II (Theory & Financial Statements in ₦).",
            paperRequirements = listOf("Ledger accuracy & ratio interpretation"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_acc_departmental",
                    title = "Departmental, Branch & Consignment Accounts (₦)",
                    subtopics = listOf("Apportioning shared overheads by floor space/turnover", "Cost-plus branch mark-up", "Goods-in-transit adjustments"),
                    objectives = listOf("Prepare columnar departmental trading and profit & loss accounts"),
                    learningMaterial = "Apportion rent/rates by floor area occupied, lighting by wattage/points, and selling commission by departmental sales turnover."
                ),
                SyllabusTopic(
                    id = "neco_acc_ratios_public",
                    title = "Accounting Ratios & Nigerian Public Sector Accounting",
                    subtopics = listOf("Current ratio, acid-test & ROCE", "Consolidated Revenue Fund (CRF)", "Virement, warrant & audit queries"),
                    objectives = listOf("Interpret liquidity ratios and government expenditure controls"),
                    learningMaterial = "Current Ratio = Current Assets / Current Liabilities (benchmark ~2:1); Acid-Test = (Current Assets − Closing Inventory) / Current Liabilities."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_literature",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Literature-in-English",
            code = "NECO-LIT",
            overview = "NECO SSCE Paper I (Objective/Literary Appreciation), Paper II (Drama & Poetry), Paper III (Prose).",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "3 Papers: Paper I (Objective + Unseen), Paper II (African & Non-African Drama/Poetry), Paper III (Prose).",
            paperRequirements = listOf("3 Papers with textual quotation evidence"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_lit_oral_african",
                    title = "African Oral Tradition, Poetry & Dramatic Forms",
                    subtopics = listOf("Praise poetry, dirges & proverbs", "Metre, rhyme scheme & tone shifts", "Dramatic conflict & resolution"),
                    objectives = listOf("Analyze oral aesthetics in modern African writing"),
                    learningMaterial = "Oral performance features call-and-response, repetition, ideophones, and proverbial wisdom woven into African drama and prose."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_agric",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Agricultural Science",
            code = "NECO-AGR",
            overview = "NECO SSCE Papers I, II & III covering soil management, agro-forestry, aquaculture, livestock, and practical specimens.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective), Paper II (Essay), Paper III (Practical Lab Specimens).",
            paperRequirements = listOf("Paper III: Practical Specimen Identification & Farm Records"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_agr_fisheries",
                    title = "Aquaculture, Agro-Forestry & Apiculture",
                    subtopics = listOf("Catfish (Clarias) pond stocking & liming", "Taungya farming system", "Bee-keeping & honey harvesting"),
                    objectives = listOf("Design fish pond maintenance and integrated agro-forestry schedules"),
                    learningMaterial = "Lime fish ponds with CaCO₃/CaO before impounding water to buffer pH (6.5–8.5) and eliminate parasites."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_geography",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Geography",
            code = "NECO-GEO",
            overview = "NECO SSCE Paper I (Objective), Paper II (Human/Regional), and Paper III (Map Reading & Physical Geography).",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (50 Objective), Paper II (Human & Regional Nigeria/Africa), Paper III (Map Work & Physical).",
            paperRequirements = listOf("Paper III: Map Scale, Contours & Statistical Diagrams"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_geo_africa_hydro",
                    title = "African River Projects, Climate & Map Diagrams",
                    subtopics = listOf("Kainji, Aswan & Akosombo dams", "Climograph & proportional circles", "Desertification in the Sahel"),
                    objectives = listOf("Evaluate multipurpose river basin projects and construct geographical charts"),
                    learningMaterial = "Multipurpose dams (e.g. Kainji on River Niger) generate hydroelectricity, regulate downstream flooding, and support irrigation and inland fisheries."
                )
            )
        ),
        SyllabusSubject(
            id = "neco_computer",
            category = CurriculumCategory.NECO,
            levelLabel = "NECO SSCE",
            name = "Computer Studies",
            code = "NECO-CSC",
            overview = "NECO SSCE Papers I, II & III covering system architecture, programming, databases, networking, and practical office applications.",
            authoritativeSource = "NECO SSCE Syllabus",
            examFormatDetails = "Paper I (60 Objective), Paper II (Essay), Paper III (Practical Document, Spreadsheet & Programming).",
            paperRequirements = listOf("Paper III: Hands-on Practical"),
            topics = listOf(
                SyllabusTopic(
                    id = "neco_csc_programming",
                    title = "Algorithms, BASIC/Python Control Flow & SDLC",
                    subtopics = listOf("Systems Development Life Cycle (SDLC)", "FOR/WHILE loops & conditionals", "Compilers vs interpreters"),
                    objectives = listOf("Trace loop outputs and compare translator types"),
                    learningMaterial = "A compiler translates an entire source program into machine code before execution (fast runtime), whereas an interpreter executes line by line."
                )
            )
        )
    )
}
