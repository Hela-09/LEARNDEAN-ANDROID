package com.example.data.curriculum

internal object JambCurriculumData {

    fun buildJambSubjects(): List<SyllabusSubject> = listOf(
        SyllabusSubject(
            id = "jamb_english",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Use of English",
            code = "UTME-ENG",
            overview = "Compulsory UTME paper testing comprehension, lexis & structure, oral forms, and essay reasoning.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "60 UTME CBT objective questions covering Comprehension/Summary, Lexis & Structure, and Oral Forms.",
            paperRequirements = listOf("Compulsory for all UTME candidates", "4-option CBT objective format"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_eng_comprehension",
                    title = "Comprehension & Summary",
                    subtopics = listOf("Main ideas & supporting details", "Inference & tone", "Contextual vocabulary", "Author's attitude & purpose"),
                    objectives = listOf("Identify main points and implied meanings in passages", "Deduce word meanings from context"),
                    learningMaterial = "Read the topic sentence of each paragraph first to track the central argument. Distinguish between explicit facts stated in the passage and inferred conclusions (what is logically implied by tone or contrast markers like 'however', 'nevertheless', and 'despite')."
                ),
                SyllabusTopic(
                    id = "jamb_eng_lexis",
                    title = "Lexis & Structure",
                    subtopics = listOf("Concord & agreement", "Idioms & collocations", "Antonyms, synonyms & registers", "Sentence completion & modifiers"),
                    objectives = listOf("Apply standard English grammar rules accurately", "Distinguish registers across science, law, and commerce"),
                    learningMaterial = "Watch out for agreement traps: collective nouns, 'neither...nor / either...or' (verb agrees with the nearer subject), and expressions like 'as well as' or 'along with' (verb agrees with the first subject). Match word register to domain—e.g. 'litigant' (Law), 'dividend' (Commerce)."
                ),
                SyllabusTopic(
                    id = "jamb_eng_oral",
                    title = "Oral Forms",
                    subtopics = listOf("Vowel & consonant contrasts", "Word stress & emphatic stress", "Intonation patterns", "Rhymes & minimal pairs"),
                    objectives = listOf("Recognize phonetic contrasts and stress placement in spoken English"),
                    learningMaterial = "For emphatic stress questions, identify which word is capitalized in the prompt and pick the option that directly contradicts or questions ONLY that emphasized word while keeping the rest of the statement true. Memorize common silent letters ('debt', 'subtle', 'plumber')."
                ),
                SyllabusTopic(
                    id = "jamb_eng_novel",
                    title = "Recommended Literary Text & Registers",
                    subtopics = listOf("Plot & character motivation", "Themes & stylistic devices", "Academic & workplace registers"),
                    objectives = listOf("Analyze character decisions, narrative themes, and figurative expressions in UTME set prose"),
                    learningMaterial = "Focus on character relationships, cause-and-effect events across chapters, and ironic contrasts in dialogue. JAMB tests specific plot moments and thematic symbols rather than vague summaries."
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
            examFormatDetails = "40 UTME CBT questions across Number & Numeration, Algebra, Geometry/Trigonometry, Calculus, and Statistics.",
            paperRequirements = listOf("Standard UTME on-screen calculator only", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_mth_number_bases",
                    title = "Number Bases, Indices & Logarithms",
                    subtopics = listOf("Base 2 to Base 10 conversions", "Laws of indices", "Laws of logarithms & surds", "Modular arithmetic"),
                    objectives = listOf("Convert numbers across bases", "Simplify expressions using laws of indices and surds"),
                    learningMaterial = "To convert base b to base 10, expand powers of b from right to left (b⁰, b¹, b²). Indices rules: aᵐ × aⁿ = aᵐ⁺ⁿ, a⁻ⁿ = 1/aⁿ, a⁰ = 1. Rationalize surd denominators by multiplying by the conjugate (√a − √b)."
                ),
                SyllabusTopic(
                    id = "jamb_math_quad",
                    title = "Quadratic Equations & Inequalities",
                    subtopics = listOf("Factorization & completing the square", "Discriminant & roots", "Linear & quadratic inequalities", "Sum & product of roots"),
                    objectives = listOf("Solve quadratic equations by factorization and formula", "Graph and interpret inequality regions"),
                    learningMaterial = "For ax² + bx + c = 0, sum of roots α + β = −b/a and product αβ = c/a. Discriminant D = b² − 4ac determines root nature: D > 0 (two real distinct roots), D = 0 (equal roots), D < 0 (no real roots)."
                ),
                SyllabusTopic(
                    id = "jamb_mth_calculus",
                    title = "Differentiation & Integration",
                    subtopics = listOf("Limits & first principles", "Maxima, minima & rates of change", "Definite integrals & area under curves"),
                    objectives = listOf("Differentiate algebraic and trigonometric functions", "Compute areas bounded by curves"),
                    learningMaterial = "Power rule: d/dx(xⁿ) = n·xⁿ⁻¹; ∫xⁿ dx = xⁿ⁺¹/(n+1) + C (n ≠ −1). Stationary points occur where dy/dx = 0; check d²y/dx² < 0 for maximum and d²y/dx² > 0 for minimum."
                ),
                SyllabusTopic(
                    id = "jamb_mth_prob_stats",
                    title = "Statistics & Probability",
                    subtopics = listOf("Mean, median, mode & standard deviation", "Permutations & combinations", "Mutually exclusive & independent events"),
                    objectives = listOf("Calculate measures of dispersion", "Evaluate probabilities of compound events"),
                    learningMaterial = "Permutation ⁿPᵣ = n!/(n−r)! applies when order matters; Combination ⁿCᵣ = n!/[r!(n−r)!] applies when order does not matter. For independent events, P(A and B) = P(A)·P(B)."
                ),
                SyllabusTopic(
                    id = "jamb_mth_geometry_trig",
                    title = "Geometry, Coordinate Lines & Trigonometry",
                    subtopics = listOf("Circle theorems & polygons", "Gradient, midpoint & perpendicular lines", "Trig ratios, bearings & sine/cosine rules"),
                    objectives = listOf("Apply angle theorems and trigonometric identities to solve geometry problems"),
                    learningMaterial = "Sum of interior angles of an n-sided polygon = (n−2)×180°. Two lines are perpendicular when m₁ × m₂ = −1. Use sin²θ + cos²θ = 1 and SOHCAHTOA for right triangles."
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
            examFormatDetails = "40 UTME CBT questions testing SI units, conceptual laws, and multi-step numerical derivations.",
            paperRequirements = listOf("SI unit consistency required", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_phy_motion",
                    title = "Motion, Vectors & Newton's Laws",
                    subtopics = listOf("Equations of uniformly accelerated motion", "Projectile motion", "Momentum & conservation laws", "Equilibrium of forces & moments"),
                    objectives = listOf("Resolve vectors and solve projectile problems", "Apply Newton's three laws of motion"),
                    learningMaterial = "Core kinematics: v = u + at, s = ut + ½at², v² = u² + 2as. For a projectile launched at speed u and angle θ, Time of flight T = 2u·sinθ/g, Max height H = u²sin²θ/(2g), Range R = u²sin(2θ)/g."
                ),
                SyllabusTopic(
                    id = "jamb_phy_electricity",
                    title = "Current Electricity & Circuits",
                    subtopics = listOf("Ohm's law & internal resistance", "Series and parallel networks", "Electrical energy & power (₦ tariff calculations)", "Electrolysis & Wheatstone bridge"),
                    objectives = listOf("Compute equivalent resistance, current, and EMF", "Calculate electrical energy cost in kWh and ₦"),
                    learningMaterial = "Terminal p.d. V = E − Ir where E is EMF and r is internal resistance. Energy in kWh = (Power in Watts × hours)/1000; multiply kWh by Naira tariff (₦/kWh) for electricity bill problems."
                ),
                SyllabusTopic(
                    id = "jamb_phy_waves",
                    title = "Waves, Light & Sound",
                    subtopics = listOf("Wave equation v = fλ", "Reflection, refraction & lenses", "Resonance in air columns & strings", "Dispersion & optical instruments"),
                    objectives = listOf("Apply lens and mirror formulas", "Determine harmonics in open and closed pipes"),
                    learningMaterial = "Lens/mirror formula: 1/f = 1/u + 1/v (Real-is-Positive convention: converging f > 0, diverging f < 0). Fundamental frequency of closed pipe f₀ = v/(4L) (odd harmonics only); open pipe f₀ = v/(2L)."
                ),
                SyllabusTopic(
                    id = "jamb_phy_thermal_modern",
                    title = "Thermal Physics, Radioactivity & Atomic Structure",
                    subtopics = listOf("Specific & latent heat", "Gas laws & kinetic theory", "Alpha, beta & gamma decay", "Half-life & photoelectric effect"),
                    objectives = listOf("Compute heat capacity, half-life remaining mass, and photon energy"),
                    learningMaterial = "Remaining nuclei N = N₀(½)ⁿ where n = t / t½. Alpha decay reduces mass number by 4 and atomic number by 2; beta-minus increases atomic number by 1 with unchanged mass number."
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
            examFormatDetails = "40 UTME CBT questions covering quantitative chemistry, periodicity, energetics, and Nigerian industrial processes.",
            paperRequirements = listOf("IUPAC nomenclature standard", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_chm_stoich",
                    title = "Stoichiometry & Mole Concept",
                    subtopics = listOf("Relative atomic & molar mass", "Gas laws (Boyle, Charles, Ideal gas)", "Volumetric titration calculations", "Empirical & molecular formula"),
                    objectives = listOf("Balance chemical equations and compute reacting masses", "Solve acid-base titration stoichiometry"),
                    learningMaterial = "Moles n = mass/molar mass = C·V(dm³) = Gas volume(dm³)/22.4 at STP. For titration: (CₐVₐ)/(C_bV_b) = nₐ/n_b from the balanced equation."
                ),
                SyllabusTopic(
                    id = "jamb_chm_electrolysis",
                    title = "Redox Reactions & Electrolysis",
                    subtopics = listOf("Oxidation numbers", "Faraday's first and second laws", "Industrial extraction of Aluminium & Iron", "Electrochemical cells"),
                    objectives = listOf("Identify oxidizing and reducing agents", "Calculate mass deposited during electrolysis"),
                    learningMaterial = "Faraday's 1st Law: Q = It; 1 mole of monovalent ion requires 1F = 96,500 C. Mass deposited m = (M·I·t)/(z·F), where z is ion charge magnitude."
                ),
                SyllabusTopic(
                    id = "jamb_chm_organic",
                    title = "Hydrocarbons & Functional Groups",
                    subtopics = listOf("Alkanes, alkenes, alkynes", "Alkanols, alkanoic acids & esters", "Polymers & petroleum refining in Nigeria", "Saponification & carbohydrates"),
                    objectives = listOf("Name and draw structural isomers using IUPAC rules", "Explain fractional distillation of crude oil"),
                    learningMaterial = "Alkanes (CₙH₂ₙ₊₂, substitution), Alkenes (CₙH₂ₙ, decolorize bromine water via addition), Alkynes (CₙH₂ₙ₋₂). Esterification: Alkanol + Alkanoic acid ⇌ Ester + Water (conc. H₂SO₄ catalyst)."
                ),
                SyllabusTopic(
                    id = "jamb_chm_periodicity",
                    title = "Atomic Structure, Periodicity & Equilibrium",
                    subtopics = listOf("Quantum orbitals & s,p,d configuration", "Ionization energy & electronegativity", "Le Chatelier's principle & pH"),
                    objectives = listOf("Predict periodic trends and shift in equilibrium systems"),
                    learningMaterial = "Across a period (left → right), nuclear charge rises so atomic radius decreases while ionization energy and electronegativity increase. pH = −log₁₀[H⁺]; pH + pOH = 14 at 25°C."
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
            examFormatDetails = "40 UTME CBT questions spanning cellular biology, anatomy/physiology, ecology, and Mendelian genetics.",
            paperRequirements = listOf("Diagrams & physiological adaptations tested", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_bio_cell",
                    title = "Cell Structure & Transport",
                    subtopics = listOf("Plant vs animal cells", "Diffusion, osmosis & active transport", "Mitosis & meiosis", "Enzymes & cellular respiration"),
                    objectives = listOf("Describe organelle functions", "Explain turgidity and plasmolysis in plant tissues"),
                    learningMaterial = "Plant cells possess cellulose cell walls, chloroplasts, and large central vacuoles; animal cells have centrioles. In hypertonic solutions, plant cells lose water and become plasmolysed; in hypotonic solutions, cell walls prevent bursting and cells become turgid."
                ),
                SyllabusTopic(
                    id = "jamb_bio_genetics",
                    title = "Heredity & Genetics",
                    subtopics = listOf("Mendelian monohybrid & dihybrid crosses", "Sex-linked traits & blood groups", "Variation & natural selection"),
                    objectives = listOf("Predict phenotypic ratios using Punnett squares", "Explain ABO blood group inheritance"),
                    learningMaterial = "Monohybrid F₂ phenotypic ratio is 3:1 (genotypic 1:2:1); dihybrid is 9:3:3:1. Blood group alleles Iᴬ and Iᴮ are codominant over recessive Iᴼ. Sickle-cell trait (HbᴬHbˢ) confers malaria resistance heterozygote advantage."
                ),
                SyllabusTopic(
                    id = "jamb_bio_ecology",
                    title = "Nigerian Biomes & Ecology",
                    subtopics = listOf("Mangrove, rainforest & savanna biomes", "Food chains, energy pyramids & nutrient cycles", "Conservation of natural resources"),
                    objectives = listOf("Classify Nigerian vegetation zones", "Analyze trophic energy transfer"),
                    learningMaterial = "Nigerian vegetation shifts northwards with decreasing rainfall: Mangrove Swamp → Tropical Rainforest → Guinea Savanna → Sudan Savanna → Sahel Savanna. Only ~10% of energy transfers between trophic levels."
                ),
                SyllabusTopic(
                    id = "jamb_bio_physiology",
                    title = "Nutrition, Transport & Homeostasis",
                    subtopics = listOf("Mammalian digestive enzymes", "Heart & double circulation", "Kidney nephron & osmoregulation", "Nervous reflex arc & hormones"),
                    objectives = listOf("Explain enzyme action, blood circulation, and homeostatic control"),
                    learningMaterial = "Ptyalin (salivary amylase) digests starch in the mouth; pepsin breaks proteins in acidic stomach pH (~2); lipase/trypsin act in alkaline duodenum. Antidiuretic hormone (ADH) increases water reabsorption in kidney collecting ducts."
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
            examFormatDetails = "40 UTME CBT questions combining theory, elasticity/cost calculations (₦), and Nigerian economic institutions.",
            paperRequirements = listOf("Basic calculations & graphs tested", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_eco_demand_supply",
                    title = "Theory of Demand, Supply & Elasticity",
                    subtopics = listOf("Laws of demand and supply", "Price & income elasticity", "Equilibrium price & ₦ market shifts"),
                    objectives = listOf("Compute price elasticity coefficients", "Analyze effects of taxes and subsidies on equilibrium"),
                    learningMaterial = "Price Elasticity of Demand PED = (% change in Qd)/(% change in P). If |PED| > 1, demand is elastic (price cut raises total revenue); if |PED| < 1, inelastic (price rise increases total revenue)."
                ),
                SyllabusTopic(
                    id = "jamb_eco_money_banking",
                    title = "Money, Inflation & CBN Monetary Policy",
                    subtopics = listOf("Functions of money", "Central Bank of Nigeria instruments", "Causes & control of inflation"),
                    objectives = listOf("Explain how CBN controls money supply", "Distinguish demand-pull and cost-push inflation"),
                    learningMaterial = "CBN controls liquidity using Monetary Policy Rate (MPR), Cash Reserve Ratio (CRR), Open Market Operations (OMO), and moral suasion. Raising MPR & CRR contracts money supply to curb inflation."
                ),
                SyllabusTopic(
                    id = "jamb_eco_market_national",
                    title = "Production, Market Structures & National Income",
                    subtopics = listOf("Total, average & marginal product/cost", "Perfect competition vs monopoly", "GDP, GNP & circular flow of income"),
                    objectives = listOf("Identify profit maximization rule MC = MR and compare market structures"),
                    learningMaterial = "Firms maximize profit where Marginal Cost equals Marginal Revenue (MC = MR). GDP measures output produced within Nigeria's borders regardless of nationality; GNP adjusts by adding net factor income from abroad."
                ),
                SyllabusTopic(
                    id = "jamb_eco_trade_finance",
                    title = "Public Finance, International Trade & ECOWAS",
                    subtopics = listOf("Direct & indirect taxation", "Balance of payments & exchange rates", "ECOWAS & AfCFTA trade integration"),
                    objectives = listOf("Distinguish progressive, proportional, and regressive taxes and evaluate trade deficits"),
                    learningMaterial = "Comparative advantage states Nigeria should specialize in goods with lower opportunity cost. Balance of payments disequilibrium can be corrected via export diversification, import substitution, and fiscal discipline."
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
            examFormatDetails = "40 UTME CBT questions spanning Political Theory, Nigerian Pre-Colonial/Colonial Systems, Constitutions, and Foreign Policy.",
            paperRequirements = listOf("Historical dates & constitutional milestones required", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_gov_constitutions",
                    title = "Nigerian Constitutional Development",
                    subtopics = listOf("Clifford (1922) to Macpherson (1951)", "Independence (1960) & Republican (1963) Constitutions", "1979 & 1999 Constitutions & Separation of Powers"),
                    objectives = listOf("Trace key features of Nigerian pre- and post-independence constitutions"),
                    learningMaterial = "Clifford Constitution (1922) introduced the Elective Principle in Lagos & Calabar. Richards (1946) created Regional Houses; Macpherson (1951) broadened representation; Lyttleton (1954) established true Federalism. The 1963 Constitution replaced the British Monarch with a Nigerian President."
                ),
                SyllabusTopic(
                    id = "jamb_gov_ecowas_au",
                    title = "Nigeria's Foreign Policy & ECOWAS",
                    subtopics = listOf("Africa as centerpiece of foreign policy", "ECOWAS objectives & challenges", "African Union & United Nations"),
                    objectives = listOf("Evaluate Nigeria's peacekeeping and regional integration roles"),
                    learningMaterial = "ECOWAS was founded in Lagos on 28 May 1975 under the leadership of Nigeria (Yakubu Gowon) and Togo (Gnassingbé Eyadéma) to promote regional economic integration, free movement, and collective security (ECOMOG)."
                ),
                SyllabusTopic(
                    id = "jamb_gov_precolonial",
                    title = "Pre-Colonial Systems & Colonial Administration",
                    subtopics = listOf("Hausa/Fulani Emirate centralized system", "Yoruba Oyo Mesi checks & balances", "Igbo acephalous village democracy", "Indirect Rule & Policy of Assimilation"),
                    objectives = listOf("Compare pre-colonial Nigerian political institutions and British Indirect Rule"),
                    learningMaterial = "Hausa/Fulani emirates operated centralized Sharia administration; Oyo Empire balanced the Alaafin's power with the Oyomesi and Ogboni cult; Igbo communities practiced decentralized direct democracy via the Oha-na-Eze and age grades—making Indirect Rule least successful in Eastern Nigeria (Aba Women's War, 1929)."
                ),
                SyllabusTopic(
                    id = "jamb_gov_concepts",
                    title = "Political Concepts, Federalism & Public Administration",
                    subtopics = listOf("Sovereignty, power & legitimacy", "Exclusive, Concurrent & Residual lists", "Civil service neutrality & electoral systems"),
                    objectives = listOf("Distinguish tiers of legislative powers and principles of democratic governance"),
                    learningMaterial = "In Nigeria's 1999 Constitution, the Exclusive List (defence, currency, foreign affairs) belongs solely to the Federal Government; the Concurrent List (education, health, agriculture) is shared, with federal law prevailing in conflict."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_literature",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Literature-in-English",
            code = "UTME-LIT",
            overview = "Literary appreciation, genres (Drama, Prose, Poetry), unseen passages, and African/Non-African texts.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions testing drama, prose, poetry, literary terms, and unseen appreciation.",
            paperRequirements = listOf("Compulsory for Law, Mass Comm, and Arts", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_lit_principles",
                    title = "Literary Principles & Figures of Speech",
                    subtopics = listOf("Prose, drama & poetry forms", "Metaphor, irony, oxymoron & synecdoche", "Plot structure, conflict & point of view"),
                    objectives = listOf("Identify literary devices and dramatic techniques in unseen texts"),
                    learningMaterial = "Differentiate dramatic irony (audience knows what a character does not) from situational irony (outcome opposes expectation). Distinguish metre (iambic, trochaic) and sonnet forms (Shakespearean 14 lines ABAB CDCD EFEF GG)."
                ),
                SyllabusTopic(
                    id = "jamb_lit_drama",
                    title = "African & Non-African Drama Analysis",
                    subtopics = listOf("Tragedy, comedy & tragicomedy", "Stagecraft, soliloquy & aside", "Conflict, hubris & catharsis"),
                    objectives = listOf("Evaluate character flaws, dramatic conflicts, and dialogue purpose"),
                    learningMaterial = "In classical tragedy, a protagonist's 'hamartia' (tragic flaw) drives 'peripeteia' (reversal of fortune) leading to 'catharsis'. A soliloquy reveals inner thoughts when alone on stage; an aside addresses the audience briefly."
                ),
                SyllabusTopic(
                    id = "jamb_lit_prose_poetry",
                    title = "Prose Narrative & Poetic Appreciation",
                    subtopics = listOf("First-person vs omniscient narrator", "Tone, mood & imagery", "African oral tradition & panegyric poetry"),
                    objectives = listOf("Analyze tone, symbolism, and narrative perspective in prose and poetry"),
                    learningMaterial = "Tone reflects the poet's attitude (satirical, elegiac, celebratory), whereas mood describes the emotional atmosphere felt by the reader. Track recurring motifs (e.g. light/darkness, journeys) to articulate central themes."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_commerce",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Commerce",
            code = "UTME-COM",
            overview = "Trade, business units, finance, banking, insurance, marketing, and consumer protection in Nigeria.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions covering commerce principles, Naira business finance, and regulatory bodies.",
            paperRequirements = listOf("40 objective questions", "Nigerian commercial laws tested"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_com_trade",
                    title = "Home Trade & Foreign Trade",
                    subtopics = listOf("Wholesale & retail channels", "Documents of foreign trade (Bill of Lading, Consular Invoice)", "Balance of trade vs payments"),
                    objectives = listOf("Identify trade documents and explain customs procedures"),
                    learningMaterial = "A Bill of Lading is both a receipt for goods shipped, evidence of contract of carriage, and a document of title. Entre-pôt trade means re-exporting imported goods after storage or minor processing."
                ),
                SyllabusTopic(
                    id = "jamb_com_business_units",
                    title = "Business Organizations & Capital",
                    subtopics = listOf("Sole proprietorship & partnership", "Private vs Public Limited Companies (PLC)", "Public corporations & privatization in Nigeria"),
                    objectives = listOf("Compare liability, ownership, and capital-raising across business types"),
                    learningMaterial = "In Nigeria, a Private Limited Company (Ltd) restricts share transfer and limits members to 50, whereas a Public Limited Company (PLC) can invite the general public to subscribe for shares on the Nigerian Exchange (NGX)."
                ),
                SyllabusTopic(
                    id = "jamb_com_aids_consumer",
                    title = "Banking, Insurance & Consumer Protection",
                    subtopics = listOf("Indemnity, utmost good faith & subrogation", "Commercial & merchant banks", "FCCPC, NAFDAC & SON roles"),
                    objectives = listOf("Apply principles of insurance and explain Nigerian consumer protection agencies"),
                    learningMaterial = "Indemnity restores the insured to the financial position before loss (no profit from insurance). Key Nigerian regulators: NAFDAC (food/drugs), SON (product standards), FCCPC (competition and consumer rights)."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_accounts",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Principles of Accounts",
            code = "UTME-ACC",
            overview = "Double entry, trial balance, final accounts in ₦, partnerships, companies, and public sector accounting.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions featuring Naira (₦) accounting computations and GAAP/IFRS principles.",
            paperRequirements = listOf("Double-entry accuracy", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_acc_ledger",
                    title = "Books of Original Entry & Trial Balance",
                    subtopics = listOf("Cash book & petty cash imprest", "Sales/Purchases day books", "Suspense account & error correction"),
                    objectives = listOf("Record transactions and rectify trial balance errors"),
                    learningMaterial = "Debit what comes in / assets / expenses; Credit what goes out / liabilities / income / capital. Errors not affecting trial balance agreement include Error of Omission, Commission, Principle, and Complete Reversal."
                ),
                SyllabusTopic(
                    id = "jamb_acc_final",
                    title = "Final Accounts, Depreciation & Accruals (₦)",
                    subtopics = listOf("Trading, Profit & Loss Account", "Statement of Financial Position", "Straight-line & reducing balance depreciation", "Bad debts & provisions"),
                    objectives = listOf("Compute net profit and balance sheet totals with year-end adjustments"),
                    learningMaterial = "Cost of Goods Sold = Opening Stock + Purchases + Carriage Inwards − Returns Outwards − Closing Stock. Prepayments are current assets (subtracted from expense); accruals are current liabilities (added to expense)."
                ),
                SyllabusTopic(
                    id = "jamb_acc_partnership_public",
                    title = "Partnership, Company & Non-Profit Accounts",
                    subtopics = listOf("Appropriation account & goodwill", "Receipts & payments vs Income & expenditure", "Share capital & debentures"),
                    objectives = listOf("Prepare partnership profit appropriation and club accumulated fund accounts"),
                    learningMaterial = "In non-profit clubs, 'Receipts & Payments' is a cash summary (includes capital items), whereas 'Income & Expenditure' applies accruals matching to derive Surplus or Deficit."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_crs",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Christian Religious Studies (CRS)",
            code = "UTME-CRS",
            overview = "Old Testament themes, Synoptic Gospels, Acts of the Apostles, and Christian ethics.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions based on biblical narratives, moral teachings, and leadership lessons.",
            paperRequirements = listOf("Old & New Testament coverage", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_crs_ot_leadership",
                    title = "Sovereignty of God & Old Testament Leadership",
                    subtopics = listOf("Creation & covenant with Abraham", "Leadership of Joseph, Moses, Joshua & Deborah", "David, Solomon & division of the kingdom"),
                    objectives = listOf("Identify moral lessons in leadership fidelity and consequences of disobedience"),
                    learningMaterial = "Compare Saul's disobedience (sparing Amalekite spoils) leading to rejection with David's repentance after Nathan's rebuke. Highlight Deborah's courageous judicial and military leadership in Judges 4."
                ),
                SyllabusTopic(
                    id = "jamb_crs_prophets",
                    title = "Prophets of Social Justice & Reform",
                    subtopics = listOf("Amos on social justice & greed", "Hosea on divine steadfast love", "Elijah on Mount Carmel & Naboth's vineyard", "Nehemiah & Ezra's restoration"),
                    objectives = listOf("Connect prophetic messages against corruption to civic ethics"),
                    learningMaterial = "Amos condemned bribery in the courts, false weights, and exploitation of the poor in Israel, warning that ritual worship without justice is unacceptable."
                ),
                SyllabusTopic(
                    id = "jamb_crs_nt_gospels_acts",
                    title = "Gospel Teachings & Early Church (Acts & Epistles)",
                    subtopics = listOf("Temptation, Sermon on the Mount & parables", "Crucifixion, resurrection & Great Commission", "Pentecost, Council of Jerusalem & Paul's missionary journeys"),
                    objectives = listOf("Explain the theological significance of Jesus' parables and Paul's epistles on faith and grace"),
                    learningMaterial = "The Council of Jerusalem (Acts 15), chaired by James, resolved that Gentile converts need not be circumcised, opening Christianity globally while upholding moral purity."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_irs",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Islamic Studies (IRS)",
            code = "UTME-IRS",
            overview = "Qur'an, Hadith, Fiqh (Islamic jurisprudence), Tawhid, and Islamic history & West African spread.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions on Qur'anic exegesis, Hadith sciences, Ibadat, and Islamic civilization.",
            paperRequirements = listOf("40 objective questions", "Arabic & English technical terms tested"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_irs_quran",
                    title = "Qur'an Preservation & Selected Surahs",
                    subtopics = listOf("Makkan vs Madinan revelations", "Compilation under Abubakar & Uthman", "Themes of Al-Fatiha, Al-Baqarah, Al-Hujurat & Luqman"),
                    objectives = listOf("Trace compilation of the Qur'an and apply moral lessons from selected chapters"),
                    learningMaterial = "Makkan Surahs emphasize Tawhid, the Day of Judgment, and patience under persecution; Madinan Surahs establish community law, contracts, family rules, and Ibadat."
                ),
                SyllabusTopic(
                    id = "jamb_irs_hadith_fiqh",
                    title = "Hadith Classification & Pillars of Islam (Fiqh)",
                    subtopics = listOf("Isnad & Matn evaluation", "Sahih, Hasan & Da'if Hadith", "Salat, Zakat, Sawm & Hajj conditions"),
                    objectives = listOf("Distinguish sound Hadith and calculate Zakat obligations"),
                    learningMaterial = "Zakat on savings held for one lunar year (Hawl) above the Nisab threshold is 2.5% (1/40), distributed to the 8 categories specified in Surah At-Tawbah (9:60)."
                ),
                SyllabusTopic(
                    id = "jamb_irs_history",
                    title = "Seerah, Khulafa'ur-Rashidun & Islam in West Africa",
                    subtopics = listOf("Hijrah to Madinah & Charter of Madinah", "Contributions of the four Rightly Guided Caliphs", "Sokoto Caliphate & Kanem-Bornu scholarship"),
                    objectives = listOf("Analyze Islamic governance models and West African intellectual heritage"),
                    learningMaterial = "Shehu Usman dan Fodio emphasized education, judicial fairness, and elimination of unlawful taxation in the Sokoto Caliphate, alongside scholarly works by Nana Asma'u."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_agric",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Agricultural Science",
            code = "UTME-AGR",
            overview = "Soil science, crop production, animal husbandry, farm mechanization, and agricultural economics.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions on soil fertility, crop/livestock management, and Nigerian agribusiness.",
            paperRequirements = listOf("40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_agr_soil",
                    title = "Soil Science, Fertility & Conservation",
                    subtopics = listOf("Rock weathering & soil profile", "NPK macro-nutrients & nitrogen cycle", "Erosion control, liming & crop rotation"),
                    objectives = listOf("Diagnose nutrient deficiencies and design conservation practices"),
                    learningMaterial = "Nitrogen deficiency causes yellowing (chlorosis) of older leaves; Phosphorus aids root development; Potassium regulates stomatal opening and disease resistance. Crop rotation breaks pest cycles and restores nitrogen via legumes."
                ),
                SyllabusTopic(
                    id = "jamb_agr_crops",
                    title = "Crop Production, Pests & Plant Diseases",
                    subtopics = listOf("Cassava, yam, maize, cocoa & oil palm", "Weed control methods", "Fungal, viral & insect pest management"),
                    objectives = listOf("Describe cultivation practices and integrated pest management for Nigerian crops"),
                    learningMaterial = "Cassava Mosaic Virus is transmitted by the whitefly (Bemisia tabaci); Cocoa Black Pod is caused by the fungus Phytophthora palmivora—controlled by timely harvesting, shade pruning, and copper fungicides."
                ),
                SyllabusTopic(
                    id = "jamb_agr_livestock_econ",
                    title = "Animal Husbandry & Agricultural Economics",
                    subtopics = listOf("Ruminant vs monogastric digestion", "Poultry housing, brooding & Newcastle disease", "Farm records, depreciation & demand-supply"),
                    objectives = listOf("Compare livestock feeding regimes and calculate farm profit in ₦"),
                    learningMaterial = "Ruminants (cattle, sheep, goats) possess a 4-chamber stomach (rumen, reticulum, omasum, abomasum) enabling cellulose digestion via microbes. Broiler chicks require 32–35°C brooding temperature in week 1."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_geography",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Geography",
            code = "UTME-GEO",
            overview = "Map reading, physical geomorphology, climatology, Nigerian geography, and human/economic patterns.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions including map scale, relief interpretation, climate graphs, and Nigerian geography.",
            paperRequirements = listOf("Map scale & bearing calculations", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_geo_maps",
                    title = "Map Reading, Scale & Landforms",
                    subtopics = listOf("Representative Fraction (RF) scales", "Contour landforms (spur, valley, ridge, pass)", "Cross-sections, gradient & intervisibility"),
                    objectives = listOf("Compute ground distances, gradients, and identify contour features"),
                    learningMaterial = "Gradient = Vertical Interval (VI) / Horizontal Equivalent (HE) in identical units. Closely spaced contours denote steep slopes; V-shaped contours pointing uphill indicate a river valley, whereas pointing downhill indicate a spur."
                ),
                SyllabusTopic(
                    id = "jamb_geo_physical",
                    title = "Weathering, Rivers, Climate & Biomes",
                    subtopics = listOf("Physical vs chemical weathering", "Fluvial landforms (ox-bow lake, delta)", "ITCZ movement & West African climate"),
                    objectives = listOf("Explain seasonal rainfall distribution across Nigeria using air masses"),
                    learningMaterial = "Nigeria's climate is governed by two air masses: moist Tropical Maritime (mT) wind from the Atlantic Ocean bringing rain, and dry dusty Tropical Continental (cT) Harmattan wind from the Sahara."
                ),
                SyllabusTopic(
                    id = "jamb_geo_nigeria",
                    title = "Regional & Economic Geography of Nigeria",
                    subtopics = listOf("Nigerian drainage basins (Niger-Benue, Chad)", "Population distribution & urbanization", "Minerals, agriculture & transport infrastructure"),
                    objectives = listOf("Locate major Nigerian relief regions, resources, and industrial zones"),
                    learningMaterial = "Major mineral belts: Crude oil & gas in the Niger Delta; Tin & Columbite on the Jos Plateau; Limestone in Ogun (Ewekoro/Sagamu), Kogi (Obajana), and Cross River; Coal in Enugu."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_history",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "History",
            code = "UTME-HIS",
            overview = "Pre-colonial Nigerian states, amalgamation, nationalist movements, First Republic to Fourth Republic, and African history.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions on Nigerian history, West Africa, and pan-African nationalism.",
            paperRequirements = listOf("Chronological accuracy tested", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_his_nigerian_states",
                    title = "Early Nigerian Civilizations & States (to 1800)",
                    subtopics = listOf("Nok, Igbo-Ukwu, Ife & Benin bronze art", "Kanem-Bornu & Hausa city-states", "Oyo Empire & Niger Delta city-states"),
                    objectives = listOf("Analyze archaeological and socio-political achievements of early Nigerian polities"),
                    learningMaterial = "Nok terracotta sculptures (c. 500 BCE – 200 CE) represent Sub-Saharan Africa's earliest known iron-smelting and figurative art culture. Benin bronze plaques document palace administration under the Oba."
                ),
                SyllabusTopic(
                    id = "jamb_his_colonial_nationalism",
                    title = "Colonial Conquest, Amalgamation & Nationalism",
                    subtopics = listOf("1914 Amalgamation by Lord Lugard", "Nationalist leaders (Macaulay, Azikiwe, Awolowo, Bello)", "Constitutional conferences & 1960 Independence"),
                    objectives = listOf("Evaluate catalysts of Nigerian nationalism and decolonization"),
                    learningMaterial = "Herbert Macaulay founded the NNDP (1923); Nnamdi Azikiwe's West African Pilot mobilized anti-colonial press; Zikists, WASU, and post-WWII ex-servicemen accelerated self-government culminating on 1 October 1960."
                ),
                SyllabusTopic(
                    id = "jamb_his_post_independence",
                    title = "Post-Independence Nigeria & Pan-Africanism",
                    subtopics = listOf("First Republic & 1967–1970 Civil War", "Military regimes & return to democracy (1999)", "Nigeria's role in anti-apartheid & OAU/AU"),
                    objectives = listOf("Examine causes of political instability and Nigeria's liberation diplomacy"),
                    learningMaterial = "Nigeria declared itself a 'frontline state' against Southern African apartheid despite lacking a shared border, funding liberation movements in Angola, Zimbabwe, Namibia, and South Africa."
                )
            )
        ),
        SyllabusSubject(
            id = "jamb_computer",
            category = CurriculumCategory.JAMB,
            levelLabel = "JAMB UTME",
            name = "Computer Studies",
            code = "UTME-CSC",
            overview = "Computer architecture, number systems, logic gates, algorithms, databases, networking, and cybersecurity.",
            authoritativeSource = "JAMB Structured UTME Syllabus",
            examFormatDetails = "40 UTME CBT questions spanning Hardware, Software, Boolean Logic, Networking, and Programming basics.",
            paperRequirements = listOf("Binary & logic gate truth tables", "40 objective questions"),
            topics = listOf(
                SyllabusTopic(
                    id = "jamb_csc_architecture",
                    title = "Computer Hardware, Memory & Data Representation",
                    subtopics = listOf("CPU (ALU, Control Unit, Registers)", "RAM vs ROM vs Cache memory", "Binary, Octal, Hexadecimal & ASCII"),
                    objectives = listOf("Trace instruction fetch-decode-execute cycle and convert binary/hex values"),
                    learningMaterial = "Binary-to-Hexadecimal conversion groups 4 bits from right to left (e.g., 1101₂ = D₁₆ = 13₁₀). Cache memory sits between CPU and main RAM using fast SRAM to lower memory latency."
                ),
                SyllabusTopic(
                    id = "jamb_csc_logic_algo",
                    title = "Logic Gates, Flowcharts & Algorithms",
                    subtopics = listOf("AND, OR, NOT, NAND, NOR, XOR gates", "Truth tables & Boolean laws", "Pseudocode & flowchart symbols"),
                    objectives = listOf("Construct truth tables and trace conditional/loop flowcharts"),
                    learningMaterial = "NAND and NOR are universal gates because any Boolean expression can be built solely from them. In flowcharts, rectangles denote processing steps, diamonds denote decisions, and parallelograms denote I/O."
                ),
                SyllabusTopic(
                    id = "jamb_csc_networks_db",
                    title = "Databases, Networking & Cyber Safety",
                    subtopics = listOf("Relational primary & foreign keys", "LAN/WAN, topologies & TCP/IP", "Malware, phishing & strong authentication"),
                    objectives = listOf("Design normalized database tables and explain network security controls"),
                    learningMaterial = "A Primary Key uniquely identifies every row in a table and cannot be NULL; a Foreign Key links to a Primary Key in another table to enforce referential integrity."
                )
            )
        )
    )

    val brochureEntries: List<JambBrochureEntry> = listOf(
        JambBrochureEntry(
            faculty = "Engineering & Technology",
            programme = "Computer Engineering / Electrical & Electronics Engineering",
            utmeSubjects = listOf("Use of English", "Mathematics", "Physics", "Chemistry"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Physics, Chemistry, and one other science subject.",
            categoryGroup = "Engineering",
            notableInstitutions = listOf("UNILAG", "OAU", "UI", "ABU Zaria", "UNN", "FUTA", "Covenant University"),
            directEntryNotes = "A'Level/JUPEB passes in Mathematics and Physics, or Upper Credit ND in relevant Engineering."
        ),
        JambBrochureEntry(
            faculty = "Engineering & Technology",
            programme = "Civil / Mechanical / Chemical Engineering",
            utmeSubjects = listOf("Use of English", "Mathematics", "Physics", "Chemistry"),
            oLevelRequirements = "5 SSCE credits at one or two sittings including English Language, Mathematics, Physics, and Chemistry.",
            categoryGroup = "Engineering",
            notableInstitutions = listOf("ABU Zaria", "UNILAG", "UNIBEN", "RSU", "FUT Minna", "UNIPORT"),
            directEntryNotes = "Two A'Level passes in Physics and Mathematics (plus Chemistry for Chemical Engineering)."
        ),
        JambBrochureEntry(
            faculty = "Medical & Health Sciences",
            programme = "Medicine and Surgery (MBBS) / Dentistry",
            utmeSubjects = listOf("Use of English", "Biology", "Chemistry", "Physics"),
            oLevelRequirements = "5 SSCE credits in English Language, Mathematics, Biology, Chemistry, and Physics (many institutions require one sitting—verify institutional prospectus).",
            categoryGroup = "Medical",
            notableInstitutions = listOf("UI", "UNILAG", "UNN", "OAU", "UNIBEN", "ABU Zaria", "UNILORIN"),
            directEntryNotes = "Three A'Level passes in Biology/Zoology, Chemistry, and Physics, or First Class/Upper Second B.Sc. in relevant biomedical sciences."
        ),
        JambBrochureEntry(
            faculty = "Medical & Health Sciences",
            programme = "Nursing Science / Medical Laboratory Science",
            utmeSubjects = listOf("Use of English", "Biology", "Chemistry", "Physics"),
            oLevelRequirements = "5 SSCE credits in English Language, Mathematics, Biology, Chemistry, and Physics in not more than two sittings.",
            categoryGroup = "Medical",
            notableInstitutions = listOf("UNN", "OAU", "UNILAG", "UNICAL", "BUK", "UNIBEN", "LASU"),
            directEntryNotes = "RN/RM Nursing Certificate plus 5 O'Level credits, or A'Level passes in Biology, Chemistry, and Physics."
        ),
        JambBrochureEntry(
            faculty = "Pharmaceutical Sciences",
            programme = "Pharmacy (Pharm.D / B.Pharm)",
            utmeSubjects = listOf("Use of English", "Biology", "Chemistry", "Physics"),
            oLevelRequirements = "5 SSCE credits in English Language, Mathematics, Biology, Chemistry, and Physics.",
            categoryGroup = "Medical",
            notableInstitutions = listOf("UNN", "OAU", "UNILAG", "ABU Zaria", "UNIBEN", "UNIPORT"),
            directEntryNotes = "Three A'Level/JUPEB passes in Chemistry, Biology, and Physics."
        ),
        JambBrochureEntry(
            faculty = "Sciences",
            programme = "Computer Science / Software Engineering / Data Science",
            utmeSubjects = listOf("Use of English", "Mathematics", "Physics", "Chemistry or Biology or Economics"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Physics, and two other science subjects.",
            categoryGroup = "Sciences",
            notableInstitutions = listOf("UNILAG", "OAU", "UI", "FUTA", "UNN", "LASU", "Babcock University"),
            directEntryNotes = "A'Level passes in Mathematics and Physics, or Upper Credit ND in Computer Science."
        ),
        JambBrochureEntry(
            faculty = "Sciences",
            programme = "Biochemistry / Microbiology / Industrial Chemistry",
            utmeSubjects = listOf("Use of English", "Biology", "Chemistry", "Physics or Mathematics"),
            oLevelRequirements = "5 SSCE credits in English Language, Mathematics, Biology, Chemistry, and Physics.",
            categoryGroup = "Sciences",
            notableInstitutions = listOf("UI", "UNILORIN", "UNN", "UNIBEN", "FUNAAB", "LAUTECH"),
            directEntryNotes = "Two A'Level passes in Chemistry and Biology (or Physics)."
        ),
        JambBrochureEntry(
            faculty = "Environmental Sciences",
            programme = "Architecture / Estate Management / Urban Planning",
            utmeSubjects = listOf("Use of English", "Mathematics", "Physics", "Chemistry or Geography or Economics"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Physics, and two of Technical Drawing, Geography, Chemistry, or Fine Art.",
            categoryGroup = "Engineering",
            notableInstitutions = listOf("UNN", "ABU Zaria", "FUTA", "UNILAG", "OAU", "Covenant University"),
            directEntryNotes = "Upper Credit ND in Architecture/Building or A'Level passes in Mathematics and Physics."
        ),
        JambBrochureEntry(
            faculty = "Social & Management Sciences",
            programme = "Accounting / Banking & Finance",
            utmeSubjects = listOf("Use of English", "Mathematics", "Economics", "Principles of Accounts or Commerce or Government"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Economics, and two commercial/social science subjects.",
            categoryGroup = "Commercial",
            notableInstitutions = listOf("UNILAG", "OAU", "UNN", "UNILORIN", "ABU Zaria", "LASU"),
            directEntryNotes = "ICAN ATSWA or Upper Credit ND in Accountancy, or two A'Level passes including Accounting and Economics."
        ),
        JambBrochureEntry(
            faculty = "Social & Management Sciences",
            programme = "Economics / Business Administration",
            utmeSubjects = listOf("Use of English", "Mathematics", "Economics", "Government or Commerce or Geography"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Economics, and two other social science/commercial subjects.",
            categoryGroup = "Commercial",
            notableInstitutions = listOf("UI", "UNILAG", "OAU", "UNN", "ABU Zaria", "UNIBEN"),
            directEntryNotes = "Two A'Level passes in Economics and Mathematics/Government/Accounting."
        ),
        JambBrochureEntry(
            faculty = "Law & Humanities",
            programme = "Law (LL.B)",
            utmeSubjects = listOf("Use of English", "Literature-in-English", "Government", "CRS/IRS or History"),
            oLevelRequirements = "5 SSCE credits including English Language, Literature-in-English, and at least a credit/pass in Mathematics (check specific faculty rules).",
            categoryGroup = "Arts",
            notableInstitutions = listOf("UI", "UNILAG", "OAU", "UNN", "ABU Zaria", "UNIBEN", "BUK"),
            directEntryNotes = "Two A'Level passes in Arts/Social Science subjects including Literature-in-English, or First Degree (Second Class Upper)."
        ),
        JambBrochureEntry(
            faculty = "Arts & Communication",
            programme = "Mass Communication / Journalism & Media Studies",
            utmeSubjects = listOf("Use of English", "Literature-in-English", "Government", "CRS/IRS or Economics"),
            oLevelRequirements = "5 SSCE credits including English Language, Literature-in-English, Mathematics, and two arts/social science subjects.",
            categoryGroup = "Arts",
            notableInstitutions = listOf("UNILAG", "UNN", "UNILORIN", "BUK", "LASU", "UNIBEN"),
            directEntryNotes = "Upper Credit ND in Mass Communication or A'Level passes in Literature and Government."
        ),
        JambBrochureEntry(
            faculty = "Agriculture & Forestry",
            programme = "Agricultural Economics / Agronomy / Animal Science",
            utmeSubjects = listOf("Use of English", "Chemistry", "Biology or Agricultural Science", "Physics or Mathematics"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, Chemistry, Biology/Agricultural Science, and Physics (pass accepted by some institutions).",
            categoryGroup = "Sciences",
            notableInstitutions = listOf("FUNAAB", "MOUAU", "FUAM", "UI", "UNN", "OAU"),
            directEntryNotes = "Upper Credit ND in Agriculture or A'Level passes in Chemistry and Biology/Agric."
        ),
        JambBrochureEntry(
            faculty = "Education",
            programme = "Education & Teaching Sciences / Arts (B.Sc.Ed / B.A.Ed)",
            utmeSubjects = listOf("Use of English", "Core Teaching Subject 1", "Core Teaching Subject 2", "Related Elective"),
            oLevelRequirements = "5 SSCE credits including English Language, Mathematics, and the proposed teaching subject(s).",
            categoryGroup = "Education",
            notableInstitutions = listOf("UNN", "UI", "UNILAG", "ABU Zaria", "TASUED", "UNILORIN"),
            directEntryNotes = "NCE Merit/Credit in relevant teaching subjects plus 5 O'Level credits."
        )
    )

    fun validateCombination(selectedSubjects: List<String>): JambCombinationCheckResult {
        val clean = selectedSubjects.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (!clean.any { it.equals("Use of English", ignoreCase = true) }) {
            return JambCombinationCheckResult(
                isValidSelection = false,
                summaryMessage = "Use of English is compulsory for every JAMB UTME candidate. Select Use of English plus 3 other subjects.",
                matchingProgrammes = emptyList()
            )
        }
        if (clean.size != 4) {
            return JambCombinationCheckResult(
                isValidSelection = false,
                summaryMessage = "JAMB UTME requires exactly 4 subjects (currently ${clean.size} selected). Add or remove subjects to make 4.",
                matchingProgrammes = emptyList()
            )
        }

        val normalizedSelected = clean.map { normalizeSubjectToken(it) }.toSet()
        val matches = brochureEntries.filter { entry ->
            entry.utmeSubjects.all { req ->
                val alternatives = req.split(" or ", "/", ignoreCase = true)
                    .map { normalizeSubjectToken(it) }
                alternatives.any { alt ->
                    alt in normalizedSelected ||
                        (alt == "crs" && "christian religious studies (crs)" in normalizedSelected) ||
                        (alt == "irs" && "islamic studies (irs)" in normalizedSelected)
                }
            }
        }

        val summary = if (matches.isNotEmpty()) {
            "Valid 4-subject UTME combination! Matches ${matches.size} brochure programme(s) below. Verify institution-specific O'Level rules in the official IBASS brochure."
        } else {
            "Valid 4-subject count (with Use of English), though no direct standard faculty match appeared in the listed programmes. Check specialized Education or institutional requirements."
        }
        return JambCombinationCheckResult(
            isValidSelection = true,
            summaryMessage = summary,
            matchingProgrammes = matches
        )
    }

    private fun normalizeSubjectToken(raw: String): String {
        return raw.trim().lowercase()
            .replace("christian religious studies (crs)", "crs")
            .replace("islamic studies (irs)", "irs")
    }
}
