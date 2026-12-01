package com.example.data.curriculum

internal object WaecCurriculumData {

    fun buildWaecSubjects(): List<SyllabusSubject> = listOf(
        SyllabusSubject(
            id = "waec_english",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "English Language",
            code = "WASSCE-302",
            overview = "Paper 1 (Objective), Paper 2 (Essay, Comprehension & Summary), and Paper 3 (Test of Orals).",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "3 Papers: Paper 1 (1h Objective - 80 questions), Paper 2 (2h Essay/Comprehension/Summary), Paper 3 (45m Test of Orals).",
            paperRequirements = listOf("Paper 1: Lexis & Structure Objective", "Paper 2: Essay Writing, Comprehension & Summary", "Paper 3: Test of Orals"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_eng_essay",
                    title = "Continuous Writing & Essay Genres",
                    subtopics = listOf("Formal & informal letters", "Argumentative & speech writing", "Narrative & expository essays", "Article writing for publication"),
                    objectives = listOf("Organize paragraphs with coherence, register, and mechanical accuracy"),
                    learningMaterial = "Aim for 450 words minimum in WASSCE Paper 2 Section A. Marks are awarded across Content (10), Organization (10), Expression (20), and Mechanical Accuracy (10—deducted per spelling, punctuation, or tense slip)."
                ),
                SyllabusTopic(
                    id = "waec_eng_summary",
                    title = "WASSCE Comprehension & Summary",
                    subtopics = listOf("Answering in own words", "Grammatical name & function", "Figurative expressions", "Removing preamble & illustrations in summary"),
                    objectives = listOf("Identify clauses/phrases and their grammatical functions", "Write concise summary sentences"),
                    learningMaterial = "In WASSCE Summary, each required point must be a complete sentence free of direct copying ('mindless lifting') and free of unnecessary examples or adjectives."
                ),
                SyllabusTopic(
                    id = "waec_eng_orals",
                    title = "Paper 3: Vowel, Consonant & Stress Patterns",
                    subtopics = listOf("Pure vowels & diphthongs", "Voiced vs voiceless consonants", "Primary & emphatic stress", "Rhyme identification"),
                    objectives = listOf("Distinguish phonetic sounds and primary stress in polysyllabic words"),
                    learningMaterial = "Two-syllable nouns/adjectives usually carry stress on the 1st syllable ('CON-duct', 'PRE-sent'), while two-syllable verbs take stress on the 2nd syllable ('con-DUCT', 'pre-SENT')."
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
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (1h30m, 50 Objective questions) + Paper 2 (2h30m Theory: 5 compulsory Part A + 5 of 8 Part B).",
            paperRequirements = listOf("Paper 1: 50 Objective Questions", "Paper 2: Theory (Show full working steps)"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_mth_circle_theorems",
                    title = "Circle Geometry & Plane Theorems",
                    subtopics = listOf("Angle at centre vs circumference", "Cyclic quadrilaterals", "Alternate segment theorem", "Tangents to a circle"),
                    objectives = listOf("Prove and apply WASSCE circle theorems to calculate unknown angles"),
                    learningMaterial = "Always state the geometric reason beside every step in Paper 2: e.g., 'angle at centre = 2 × angle at circumference', 'opposite angles of a cyclic quadrilateral sum to 180°', or 'angle in a semicircle = 90°'."
                ),
                SyllabusTopic(
                    id = "waec_mth_mensuration",
                    title = "Mensuration of Solids & Frustums",
                    subtopics = listOf("Cones, pyramids & spheres", "Surface area & volume of frustums", "Latitude & longitude distances"),
                    objectives = listOf("Compute total surface area and volume of composite solids"),
                    learningMaterial = "A frustum is formed by removing a smaller similar cone/pyramid from the top. Use similar triangles (r/R = h/H) before calculating V_frustum = V_large − V_small. Along a meridian, distance = (θ/360) × 2πR."
                ),
                SyllabusTopic(
                    id = "waec_mth_commercial",
                    title = "Commercial Arithmetic (₦)",
                    subtopics = listOf("Compound interest & depreciation", "Hire purchase & VAT", "Foreign exchange & rates"),
                    objectives = listOf("Solve real-world Nigerian financial math problems in Naira (₦)"),
                    learningMaterial = "Compound Amount A = P(1 + r/100)ⁿ; Depreciation Value V = P(1 − r/100)ⁿ. Hire purchase total = Initial deposit + (Monthly installment × Number of months)."
                ),
                SyllabusTopic(
                    id = "waec_mth_stats_cumulative",
                    title = "Grouped Statistics, Ogive & Probability",
                    subtopics = listOf("Grouped mean & standard deviation", "Cumulative frequency curve (Ogive)", "Quartiles & interquartile range"),
                    objectives = listOf("Plot cumulative frequency curves to estimate median and percentiles"),
                    learningMaterial = "Plot cumulative frequency against upper class boundaries. Read Median at N/2, Lower Quartile Q₁ at N/4, Upper Quartile Q₃ at 3N/4."
                ),
                SyllabusTopic(
                    id = "waec_math_trig",
                    title = "Trigonometry, Bearings & Elevation",
                    subtopics = listOf("Sine, cosine & tangent ratios", "Sine and cosine rules", "Three-figure bearings & elevation/depression"),
                    objectives = listOf("Apply SOHCAHTOA, sine rule, and cosine rule to solve triangle and bearing problems"),
                    learningMaterial = "Measure bearings clockwise from North (000°–360°). Use Sine Rule (a/sinA = b/sinB) when given opposite side-angle pairs, and Cosine Rule (a² = b² + c² − 2bc·cosA) for two sides and the included angle."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_civic",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Civic Education",
            code = "WASSCE-216",
            overview = "Compulsory cross-cutting WASSCE subject on values, citizenship, human rights, road safety, and democracy.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective questions) + Paper 2 (Essay questions on governance, youth empowerment, and national ethics).",
            paperRequirements = listOf("Compulsory for all Nigerian WASSCE candidates", "Paper 1 Objective + Paper 2 Essay"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_civ_values",
                    title = "Values, Youth Empowerment & Citizenship",
                    subtopics = listOf("Honesty, integrity & contentment", "Vocational & entrepreneurial skills", "Acquisition & forfeiture of Nigerian citizenship"),
                    objectives = listOf("Explain citizenship by birth, registration, and naturalization under the Constitution"),
                    learningMaterial = "Citizenship by birth applies if parents/grandparents are indigenous Nigerian citizens; registration applies to foreign spouses/children with ties; naturalization requires 15 years residence and good character."
                ),
                SyllabusTopic(
                    id = "waec_civ_rights_drug",
                    title = "Human Rights, Drug Abuse & Traffic Regulations",
                    subtopics = listOf("Emergency periods & limitation of rights", "NDLEA & drug abuse prevention", "FRSC road signs & traffic safety"),
                    objectives = listOf("Identify roles of NAPTIP, NDLEA, and FRSC in Nigerian civic protection"),
                    learningMaterial = "NAPTIP combats human trafficking; NDLEA curbs illicit narcotics; FRSC enforces highway speed limits and defensive driving standards."
                ),
                SyllabusTopic(
                    id = "waec_civ_democracy",
                    title = "Representative Democracy & Rule of Law",
                    subtopics = listOf("Majority rule & minority protection", "Political apathy remedies", "Independent judiciary & civil society"),
                    objectives = listOf("Analyze how independent courts and free press sustain democracy"),
                    learningMaterial = "A.V. Dicey's Rule of Law pillars: Supremacy of regular law over arbitrary power, Equality before the law, and Protection of fundamental human rights."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_physics",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Physics",
            code = "WASSCE-512",
            overview = "Theory and practical physics covering mechanics, heat, optics, fields, and electronics.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (Objective, 50Q), Paper 2 (Essay/Theory), and Paper 3 (Practical Lab or Alternative to Practical).",
            paperRequirements = listOf("Paper 3: Mechanics, Optics & Electricity Laboratory Practical", "Graph plotting, slope & error analysis required"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_phy_heat",
                    title = "Thermal Physics & Latent Heat",
                    subtopics = listOf("Specific heat capacity", "Latent heat of fusion & vaporization", "Method of mixtures", "Saturated vapour pressure"),
                    objectives = listOf("Calculate heat energy transfers and equilibrium temperatures"),
                    learningMaterial = "Method of mixtures ignores heat loss to surroundings: Heat lost by hot body (m₁c₁Δθ₁) = Heat gained by cold water + calorimeter (m₂c₂Δθ₂ + m_cal·c_cal·Δθ₂)."
                ),
                SyllabusTopic(
                    id = "waec_phy_fields",
                    title = "Gravitational, Electric & Magnetic Fields",
                    subtopics = listOf("Coulomb's law & capacitance", "Electromagnetic induction", "Transformers & power transmission"),
                    objectives = listOf("Apply transformer turns ratio and Faraday's law of induction"),
                    learningMaterial = "Ideal transformer relation: Vₛ/Vₚ = Nₛ/Nₚ = Iₚ/Iₛ. High-voltage power transmission minimizes I²R heating losses along Nigerian national grid cables."
                ),
                SyllabusTopic(
                    id = "waec_phy_practical",
                    title = "Paper 3: Practical Optics, Pendulum & Meter Bridge",
                    subtopics = listOf("Tabulating readings to correct decimal places", "Plotting best-fit lines & slope calculation", "Precautions to reduce parallax & zero errors"),
                    objectives = listOf("Plot linear graphs with large right-angled slope triangles and derive physical constants"),
                    learningMaterial = "In WASSCE Physics Practical: always label axes with quantity + unit, choose convenient scales occupying >50% of graph grid, and phrase precautions in past/first-person ('I avoided parallax error by...')."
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
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective), Paper 2 (Theory Essay), and Paper 3 (2h Volumetric Titration & Qualitative Salt Analysis).",
            paperRequirements = listOf("Paper 3 Practical: Acid-Base/Redox Titration + Cation/Anion Tests", "Alternative to Practical for private candidates"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_chm_acids_salts",
                    title = "Acids, Bases, Salts & Qualitative Practical Tests",
                    subtopics = listOf("Indicators & pH scale", "Preparation of soluble & insoluble salts", "Qualitative cation/anion tests (NaOH, NH₃, BaCl₂, AgNO₃)"),
                    objectives = listOf("Predict salt test observations for Fe²⁺, Fe³⁺, Cu²⁺, SO₄²⁻, and Cl⁻"),
                    learningMaterial = "NaOH(aq) drops vs excess: Zn²⁺/Al³⁺/Pb²⁺ give white ppt soluble in excess NaOH; Ca²⁺ gives white ppt insoluble in excess; Cu²⁺ gives blue ppt; Fe²⁺ dirty-green ppt; Fe³⁺ reddish-brown ppt."
                ),
                SyllabusTopic(
                    id = "waec_chm_rates",
                    title = "Rates of Reaction & Equilibrium",
                    subtopics = listOf("Collision theory", "Le Chatelier's principle", "Haber & Contact processes"),
                    objectives = listOf("Explain effects of temperature, pressure, and catalysts on equilibrium yield"),
                    learningMaterial = "Haber Process (N₂ + 3H₂ ⇌ 2NH₃, ΔH = −92 kJ/mol): Finely divided Iron catalyst, ~450°C optimum compromise temperature, ~200 atm pressure."
                ),
                SyllabusTopic(
                    id = "waec_chm_titration",
                    title = "Paper 3: Volumetric Analysis (Titration)",
                    subtopics = listOf("Burette reading to 2 decimal places (.00 or .05)", "Concordant titre averaging", "Percentage purity & water of crystallization"),
                    objectives = listOf("Compute molarity, mass concentration (g/dm³), and percentage purity from titration tables"),
                    learningMaterial = "Always record burette readings to 2 decimal places (e.g. 24.50 cm³) and average only concordant titres differing by ≤ 0.20 cm³. Use methyl orange for strong acid + weak base (HCl vs Na₂CO₃)."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_biology",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Biology",
            code = "WASSCE-504",
            overview = "Plant and animal physiology, nervous coordination, reproduction, ecology, and specimen practicals.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective), Paper 2 (Essay/Theory), and Paper 3 (Practical Identification, Drawings & Food Tests).",
            paperRequirements = listOf("Paper 3: Specimen Adaptation, Biological Drawing & Food Tests", "Magnification formula: Image size / Specimen size"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_bio_homeostasis",
                    title = "Homeostasis & Excretion",
                    subtopics = listOf("Structure of the mammalian kidney", "Osmoregulation & urine formation", "Role of the liver & skin"),
                    objectives = listOf("Trace ultrafiltration and selective reabsorption in the nephron"),
                    learningMaterial = "High hydrostatic pressure in the glomerulus forces water, urea, glucose, and salts into Bowman's capsule; all glucose and useful ions are reabsorbed in the proximal convoluted tubule."
                ),
                SyllabusTopic(
                    id = "waec_bio_photosynthesis",
                    title = "Plant Nutrition & Transport",
                    subtopics = listOf("Light and dark stages of photosynthesis", "Transpiration & potometer experiments", "Xylem and phloem translocation"),
                    objectives = listOf("Identify limiting factors of photosynthesis and mineral deficiency symptoms"),
                    learningMaterial = "Light stage splits water (photolysis) producing ATP, NADPH, and O₂; Dark stage (Calvin cycle) reduces CO₂ to carbohydrates in the stroma."
                ),
                SyllabusTopic(
                    id = "waec_bio_practical",
                    title = "Paper 3: Biological Drawings, Food Tests & Adaptations",
                    subtopics = listOf("Benedict's, Biuret, Millon's & Iodine food tests", "Drawing rules (continuous lines, no shading, horizontal labels)", "Dental formula & fruit/seed dispersal"),
                    objectives = listOf("Execute chemical food tests and produce neat labeled biological diagrams"),
                    learningMaterial = "Starch + Iodine → blue-black; Reducing sugar + Benedict's (heat) → brick-red precipitate; Protein + Biuret (NaOH + CuSO₄) → violet/purple. Never use broken lines or shading on WAEC diagrams."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_economics",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Economics",
            code = "WASSCE-203",
            overview = "Data-response graphs, Nigerian economic sectors, market equilibrium, banking, and public finance.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective) + Paper 2 (Section A Compulsory Data Response / Calculation, Section B Essay).",
            paperRequirements = listOf("Paper 2 Section A: Compulsory Tables, Charts & Calculations in ₦"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_eco_data_response",
                    title = "Basic Tools of Economic Analysis & Cost Tables",
                    subtopics = listOf("Demand/supply schedules & graphs", "Total, Average & Marginal Cost/Revenue tables", "Measures of dispersion"),
                    objectives = listOf("Complete missing table values for TC, AC, MC, and profit in ₦"),
                    learningMaterial = "Key identities: TC = TFC + TVC; AC = TC / Q; MC = ΔTC / ΔQ. At Q = 0, Total Cost equals Total Fixed Cost (TFC)."
                ),
                SyllabusTopic(
                    id = "waec_eco_development",
                    title = "Agriculture, Industrialization & Petroleum in Nigeria",
                    subtopics = listOf("Roles & problems of Nigerian agriculture", "NNPCL & oil revenue diversification", "Population census & dependency ratio"),
                    objectives = listOf("Evaluate policies for food security and industrial diversification"),
                    learningMaterial = "Import-substitution industrialization reduces foreign exchange drain, while agro-processing adds value to Nigerian cocoa, cassava, and palm produce."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_government",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Government",
            code = "WASSCE-205",
            overview = "Elements of government, political parties, pressure groups, and Nigerian/West African constitutions.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective) + Paper 2 (Section A Elements of Government, Section B Nigerian & West African Politics).",
            paperRequirements = listOf("Essay synthesis across West African examples"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_gov_organs",
                    title = "Arms of Government, Checks & Public Corporations",
                    subtopics = listOf("Legislature, Executive & Judiciary", "Delegated legislation & judicial review", "Local government reforms (1976)"),
                    objectives = listOf("Explain separation of powers and reasons for delegated legislation"),
                    learningMaterial = "The 1976 Nigerian Local Government Reform created uniform single-tier local government councils as the third tier of federation with statutory allocations."
                ),
                SyllabusTopic(
                    id = "waec_gov_parties_military",
                    title = "Political Parties, Military Rule & Nationalism",
                    subtopics = listOf("First & Second Republic political parties", "Causes & consequences of military intervention", "Commonwealth, ECOWAS & AU"),
                    objectives = listOf("Analyze transition programmes and international diplomacy"),
                    learningMaterial = "Contrast parliamentary cabinet fusion in Nigeria's First Republic (1963–1966) with the executive presidential system adopted in 1979."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_literature",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Literature-in-English",
            code = "WASSCE-210",
            overview = "General literary principles, African/Non-African prose & drama, and poetry appreciation.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (Objective & Unseen), Paper 2 (Drama & Poetry), Paper 3 (Prose).",
            paperRequirements = listOf("3 Papers testing unseen passages and harmonized West African set texts"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_lit_unseen",
                    title = "Unseen Prose & Poetry Appreciation",
                    subtopics = listOf("Diction, tone & mood", "Enjambment, caesura & alliteration", "Characterization & setting"),
                    objectives = listOf("Annotate unseen poems and explain poetic effects with textual evidence"),
                    learningMaterial = "Support every analytical claim with brief quoted phrases from the passage and explain *how* the imagery creates emotional impact."
                ),
                SyllabusTopic(
                    id = "waec_lit_drama_prose",
                    title = "Dramatic Devices & Narrative Techniques",
                    subtopics = listOf("Foreshadowing & flashback", "Foil characters & comic relief", "Satire, allegory & tragedy"),
                    objectives = listOf("Compare characterization and dramatic irony across genres"),
                    learningMaterial = "Comic relief eases emotional tension in tragedy while subtly highlighting serious flaws in the main plot."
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
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective) + Paper 2 (Essay questions with Nigerian business scenarios).",
            paperRequirements = listOf("Paper 1 Objective + Paper 2 Essay"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_com_trade",
                    title = "Home Trade, Retail & Wholesale",
                    subtopics = listOf("Channels of distribution", "Documents used in trade", "E-commerce & modern payment systems in ₦"),
                    objectives = listOf("Distinguish functions of wholesalers and retailers in Nigerian commerce"),
                    learningMaterial = "Wholesalers break bulk, warehouse inventory, and finance retailers; modern Nigerian retail integrates POS, NIP instant transfers, and omnichannel delivery."
                ),
                SyllabusTopic(
                    id = "waec_com_credit_stock",
                    title = "Credit Instruments, Stock Exchange & Insurance",
                    subtopics = listOf("Cheques, bills of exchange & hire purchase", "Nigerian Exchange Group (NGX) bulls & bears", "Fire, marine & life assurance"),
                    objectives = listOf("Explain share trading terms and contrast assurance with indemnity insurance"),
                    learningMaterial = "Bulls buy shares expecting prices to rise; Bears sell expecting prices to fall. Life assurance pays an agreed sum on maturity or death, unlike property indemnity."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_accounting",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Financial Accounting",
            code = "WASSCE-104",
            overview = "Double-entry ledger accounts, control accounts, incomplete records, partnership, company & public accounts.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective) + Paper 2 (Theory & Practice ledgers/statements in ₦).",
            paperRequirements = listOf("Full T-account & statement formatting required"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_acc_control_bank",
                    title = "Bank Reconciliation & Control Accounts (₦)",
                    subtopics = listOf("Unpresented cheques & uncredited lodgements", "Sales & Purchases ledger control accounts", "Contra set-offs"),
                    objectives = listOf("Reconcile cash book balances with bank statements in Naira"),
                    learningMaterial = "Update the cash book first for standing orders, bank charges, and dishonoured cheques; then add unpresented cheques and subtract uncredited lodgements to match bank statement balance."
                ),
                SyllabusTopic(
                    id = "waec_acc_manufacturing",
                    title = "Manufacturing, Partnership & Company Accounts",
                    subtopics = listOf("Prime cost vs factory overhead", "Partnership dissolution (Garner v. Murray)", "Statement of Profit or Loss & Appropriation"),
                    objectives = listOf("Prepare manufacturing accounts showing Prime Cost and Cost of Production"),
                    learningMaterial = "Prime Cost = Direct Materials Consumed + Direct Labour + Direct Expenses. Add Factory Overheads and adjust Work-in-Progress to obtain Cost of Goods Manufactured."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_agric",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Agricultural Science",
            code = "WASSCE-502",
            overview = "Agricultural ecology, engineering, crop/animal production, genetics, and practical specimen identification.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective), Paper 2 (Essay), Paper 3 (Practical Soil, Tools, Feedstuffs & Parasite Specimens).",
            paperRequirements = listOf("Paper 3: Soil pH, Survey Tools, Seeds & Parasite Identification"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_agr_mechanization",
                    title = "Farm Power, Machinery & Surveying",
                    subtopics = listOf("Tractor implements (disc plough, harrow, ridger)", "Prismatic compass & Gunter's chain", "Irrigation & drainage systems"),
                    objectives = listOf("Identify primary vs secondary tillage implements and maintain farm machinery"),
                    learningMaterial = "Primary tillage (ploughing) breaks hard soil pan; secondary tillage (harrowing) breaks clods to fine tilth before ridging or planting."
                ),
                SyllabusTopic(
                    id = "waec_agr_practical",
                    title = "Paper 3: Soil Specimens, Tools & Livestock Parasites",
                    subtopics = listOf("Tapeworm, tick & liver fluke life cycles", "Inorganic fertilizers (NPK, Urea)", "Silage, hay & bone meal rations"),
                    objectives = listOf("Identify specimens, state economic damage, and outline prevention methods"),
                    learningMaterial = "Liver fluke (Fasciola gigantica) uses fresh-water snail (Lymnaea) as intermediate host; control by draining waterlogged pastures and regular deworming."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_geography",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Geography",
            code = "WASSCE-204",
            overview = "Practical map work, physical geography, Nigeria regional geography, and GIS basics.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective), Paper 2 (Human & Regional Geography), Paper 3 (Practical Map Reading & Physical Geography).",
            paperRequirements = listOf("Paper 3 Practical: 1:50,000 Topographical Map Reading"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_geo_topomap",
                    title = "Paper 3: Topographical Map Interpretation & Cross-Sections",
                    subtopics = listOf("Grid references & compass bearings", "Relief reduction & enlargement", "Drainage patterns (dendritic, trellis, radial)"),
                    objectives = listOf("Draw annotated cross-sections and infer human land use from contours"),
                    learningMaterial = "Dendritic drainage resembles tree branches on uniform rock; Trellis forms at right angles on alternating hard/soft bands; Radial radiates outward from a volcanic dome or hill."
                ),
                SyllabusTopic(
                    id = "waec_geo_human_ecowas",
                    title = "Settlement, World Population & ECOWAS",
                    subtopics = listOf("Nucleated vs dispersed settlements", "ECOWAS trade & river basin authorities", "GIS layers & remote sensing"),
                    objectives = listOf("Compare rural/urban settlement functions and regional cooperation benefits"),
                    learningMaterial = "GIS stores geographic attributes as overlayable vector (points, lines, polygons) and raster (pixel) layers for flood mapping and urban planning."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_further_math",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Further Mathematics",
            code = "WASSCE-401",
            overview = "Pure mathematics, vectors, mechanics (statics & dynamics), and probability distributions.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (40 Objective) + Paper 2 (Pure Math, Mechanics, Statistics & Probability Theory).",
            paperRequirements = listOf("Scientific calculator (non-programmable)", "Pure, Mechanics & Stats Sections"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_fmth_polynomials_series",
                    title = "Polynomials, Partial Fractions & Mathematical Induction",
                    subtopics = listOf("Remainder & Factor theorems", "Decomposing rational functions", "Proof by induction & Binomial theorem"),
                    objectives = listOf("Decompose improper fractions and prove series formulas by induction"),
                    learningMaterial = "Check degree of numerator first: if deg(P) ≥ deg(Q), perform polynomial long division before splitting linear/irreducible quadratic denominators."
                ),
                SyllabusTopic(
                    id = "waec_fmth_mechanics_stats",
                    title = "Vectors, Dynamics & Binomial/Normal Distributions",
                    subtopics = listOf("Dot product & vector projection", "Connected particles & pulleys", "Binomial & Poisson expectations"),
                    objectives = listOf("Solve tension/acceleration systems and compute binomial probabilities"),
                    learningMaterial = "For Binomial X ~ B(n, p), Mean = np and Variance = npq where q = 1 − p. Dot product a·b = |a||b|cosθ = 0 when vectors are orthogonal."
                )
            )
        ),
        SyllabusSubject(
            id = "waec_computer",
            category = CurriculumCategory.WAEC,
            levelLabel = "WAEC SSCE",
            name = "Computer Studies / Data Processing",
            code = "WASSCE-621",
            overview = "Hardware/software systems, relational databases, desktop publishing, networking, and BASIC/HTML.",
            authoritativeSource = "WAEC WASSCE Syllabus",
            examFormatDetails = "Paper 1 (50 Objective), Paper 2 (Essay Theory), Paper 3 (Practical MS Word/Excel/Access/HTML).",
            paperRequirements = listOf("Paper 3: Practical Word Processing, Spreadsheet Formulas, Database & Web Design"),
            topics = listOf(
                SyllabusTopic(
                    id = "waec_csc_spreadsheets_db",
                    title = "Spreadsheets, Databases & SQL Queries",
                    subtopics = listOf("SUM, AVERAGE, IF, VLOOKUP formulas", "Tables, forms, queries & reports", "Entity-Relationship (ER) diagrams"),
                    objectives = listOf("Write Excel formulas and design normalized 1NF–3NF database schemas"),
                    learningMaterial = "1NF eliminates repeating groups (atomic cells); 2NF removes partial key dependencies; 3NF removes transitive dependencies between non-key fields."
                ),
                SyllabusTopic(
                    id = "waec_csc_web_maintenance",
                    title = "HTML Basics, Networking & System Maintenance",
                    subtopics = listOf("HTML semantic tags & tables", "IP addressing, routers & switches", "Preventive maintenance & UPS protection"),
                    objectives = listOf("Author valid HTML lists/tables and explain network hardware roles"),
                    learningMaterial = "A Switch forwards frames intelligently using MAC addresses inside a LAN, while a Router connects distinct networks using IP addresses."
                )
            )
        )
    )
}
