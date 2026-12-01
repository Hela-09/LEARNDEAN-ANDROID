package com.example.data.curriculum

/**
 * Authentic Nigerian NERDC Basic & Senior Secondary School Curriculum
 * Covers Primary 1-6, JSS 1-3 (BECE readiness), and SSS 1-3 (Compulsory, Science, Arts, Commercial)
 * structured across 1st Term, 2nd Term, and 3rd Term while preserving all legacy subject & topic IDs.
 */
object SchoolCurriculumData {

    fun buildSchoolSubjects(): List<SyllabusSubject> =
        buildPrimarySubjects() + buildJssSubjects() + buildSssSubjects()

    private fun buildPrimarySubjects(): List<SyllabusSubject> = listOf(
        // ==================== PRIMARY 1 ====================
        SyllabusSubject(
            id = "pri1_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 1",
            name = "Mathematics",
            code = "PRI1-MTH",
            overview = "Foundational counting, place value to 100, simple addition/subtraction, and Nigerian coins/notes.",
            authoritativeSource = "NERDC Primary 1 Curriculum",
            examFormatDetails = "Termly Continuous Assessment & Term Examination (1st–3rd Term)",
            paperRequirements = listOf("Mental Sums", "Written Numeracy Workbook"),
            topics = listOf(
                SyllabusTopic(
                    id = "pri1_math_num",
                    title = "Whole Numbers 1 – 100 & Place Value",
                    subtopics = listOf("Counting in 1s, 2s, 5s, 10s", "Tens and Units", "Ordering numbers"),
                    objectives = listOf("Count, read, and write whole numbers up to 100", "Break two-digit numbers into Tens and Units"),
                    recommendedMinutes = 25,
                    term = "1st Term",
                    learningMaterial = "Numbers from 10 to 99 have two digits: the left digit shows how many bundles of ten (Tens), and the right digit shows single units (Units). For example, 47 = 4 Tens + 7 Units."
                ),
                SyllabusTopic(
                    id = "pri1_mth_ops",
                    title = "Basic Addition & Subtraction (Within 100)",
                    subtopics = listOf("Adding two-digit numbers without carrying", "Subtracting single & two-digit numbers", "Word problems with counters"),
                    objectives = listOf("Add and subtract numbers up to 99 accurately"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Line up Tens under Tens and Units under Units. Add or subtract the Units column first before moving to the Tens column."
                ),
                SyllabusTopic(
                    id = "pri1_mth_money",
                    title = "Introduction to Nigerian Money (₦ & k)",
                    subtopics = listOf("Recognizing ₦5, ₦10, ₦20, ₦50 notes", "Simple shopping addition", "Finding small change"),
                    objectives = listOf("Identify common Nigerian Naira denominations and compute simple sums"),
                    recommendedMinutes = 25,
                    term = "3rd Term",
                    learningMaterial = "100 kobo (k) = 1 Naira (₦1). Everyday notes include ₦5, ₦10, ₦20, and ₦50. If biscuits cost ₦30 and you pay ₦50, your change is ₦50 − ₦30 = ₦20."
                )
            )
        ),
        SyllabusSubject(
            id = "pri1_english",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 1",
            name = "English Studies",
            code = "PRI1-ENG",
            overview = "Letter sounds, greetings, sight words, simple oral commands, and handwriting.",
            authoritativeSource = "NERDC Primary 1 Curriculum",
            examFormatDetails = "Oral Phonics, Reading Fluency & Picture Comprehension",
            topics = listOf(
                SyllabusTopic(
                    id = "pri1_eng_sounds",
                    title = "Alphabet Sounds & Short Vowels",
                    subtopics = listOf("Letter recognition A–Z", "Short vowel CVC words (cat, pen, pot)", "Polite classroom greetings"),
                    objectives = listOf("Sound out 3-letter words and greet politely"),
                    recommendedMinutes = 25,
                    term = "1st Term",
                    learningMaterial = "Consonant-Vowel-Consonant (CVC) words blend three clear sounds: c-a-t, b-e-d, p-i-n, d-o-g, c-u-p."
                ),
                SyllabusTopic(
                    id = "pri1_eng_nouns",
                    title = "Naming Words & Simple Sentences",
                    subtopics = listOf("People, animals & classroom objects", "Singular and plural (-s)", "Capital letters & full stops"),
                    objectives = listOf("Write short sentences starting with a capital letter and ending with a full stop"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Every sentence starts with a capital letter and ends with a full stop (.). Add -s for more than one item: one book, two books."
                ),
                SyllabusTopic(
                    id = "pri1_eng_comprehension",
                    title = "Short Story Reading & Dictation",
                    subtopics = listOf("Answering 'Who' and 'What' questions", "Picture-word matching"),
                    objectives = listOf("Read short passages aloud and answer literal questions"),
                    recommendedMinutes = 25,
                    term = "3rd Term",
                    learningMaterial = "Point to each word as you read aloud. Check the picture clues to understand new words."
                )
            )
        ),
        SyllabusSubject(
            id = "pri1_science",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 1",
            name = "Basic Science & Technology",
            code = "PRI1-BST",
            overview = "Observing living things, sense organs, safe roads, and simple machines around home.",
            authoritativeSource = "NERDC Primary 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri1_bst_senses",
                    title = "Sense Organs & Exploring Our Environment",
                    subtopics = listOf("Eyes, ears, nose, tongue & skin", "Living vs non-living objects at school"),
                    objectives = listOf("Match each sense organ to its function"),
                    recommendedMinutes = 25,
                    term = "1st Term",
                    learningMaterial = "We have five sense organs: eyes for seeing, ears for hearing, nose for smelling, tongue for tasting, and skin for feeling."
                ),
                SyllabusTopic(
                    id = "pri1_bst_air_water",
                    title = "Air, Clean Water & Road Safety",
                    subtopics = listOf("Sources of clean water", "Traffic light colours (Red, Amber, Green)"),
                    objectives = listOf("State safe ways to cross Nigerian roads and keep water clean"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Red means STOP, Amber means GET READY, and Green means GO. Always look left, right, and left again before crossing."
                )
            )
        ),
        SyllabusSubject(
            id = "pri1_civic",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 1",
            name = "Civic Education",
            code = "PRI1-CIV",
            overview = "Respect, honesty, obedience, hygiene, and rules at home and school.",
            authoritativeSource = "NERDC Primary 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri1_civ_values",
                    title = "Respect, Honesty & School Rules",
                    subtopics = listOf("Greeting elders politely", "Punctuality & neatness", "Keeping classrooms clean"),
                    objectives = listOf("Demonstrate respectful behaviour toward teachers, parents, and peers"),
                    recommendedMinutes = 20,
                    term = "1st Term",
                    learningMaterial = "Good citizens respect elders, tell the truth, obey school rules, and dispose of litter in waste bins."
                )
            )
        ),

        // ==================== PRIMARY 2 ====================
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
                    objectives = listOf("Read short sentences fluently and identify nouns and verbs"),
                    recommendedMinutes = 25,
                    term = "1st Term",
                    learningMaterial = "Consonant blends like bl-, cl-, st-, tr- keep both letter sounds together (e.g., black, clap, star, tree). Nouns name things; verbs show action (runs, reads)."
                ),
                SyllabusTopic(
                    id = "pri2_eng_tenses",
                    title = "Present & Past Action Words",
                    subtopics = listOf("Regular -ed verbs", "Describing words (Adjectives)", "Question marks (?)"),
                    objectives = listOf("Form past tense of regular verbs and ask simple questions correctly"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Many action words add -ed for yesterday's action: play -> played, walk -> walked. Adjectives describe nouns, such as 'a tall mango tree'."
                ),
                SyllabusTopic(
                    id = "pri2_eng_composition",
                    title = "Guided Composition: My Family & School",
                    subtopics = listOf("Writing 5 connected sentences", "Spelling days & months"),
                    objectives = listOf("Write a neat 5-sentence paragraph on familiar topics"),
                    recommendedMinutes = 25,
                    term = "3rd Term",
                    learningMaterial = "Begin every day of the week (Monday–Sunday) and month (January–December) with a capital letter."
                )
            )
        ),
        SyllabusSubject(
            id = "pri2_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 2",
            name = "Mathematics",
            code = "PRI2-MTH",
            overview = "Numbers up to 200, multiplication tables 2–5, simple fractions (1/2, 1/4), and clock reading.",
            authoritativeSource = "NERDC Primary 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri2_mth_hundreds",
                    title = "Hundreds, Tens & Units (Up to 200)",
                    subtopics = listOf("Counting up to 200", "Place value H-T-U", "Addition with renaming"),
                    objectives = listOf("Read, write, and add three-digit numbers up to 200"),
                    recommendedMinutes = 25,
                    term = "1st Term",
                    learningMaterial = "In 146: 1 is in the Hundreds place (100), 4 is in the Tens place (40), and 6 is in the Units place (6)."
                ),
                SyllabusTopic(
                    id = "pri2_mth_mult_frac",
                    title = "Multiplication Basics & Halves/Quarters",
                    subtopics = listOf("Repeated addition as multiplication (×2, ×3, ×4, ×5)", "Sharing equally into 1/2 and 1/4"),
                    objectives = listOf("Recite 2× to 5× tables and shade 1/2 and 1/4 of shapes"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Multiplication is fast repeated addition: 4 + 4 + 4 = 3 × 4 = 12. Half (1/2) means two equal parts; a quarter (1/4) means four equal parts."
                )
            )
        ),
        SyllabusSubject(
            id = "pri2_science",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 2",
            name = "Basic Science & Technology",
            code = "PRI2-BST",
            overview = "Forms of energy, plants in our neighbourhood, floating & sinking, and soil clay uses.",
            authoritativeSource = "NERDC Primary 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri2_bst_plants",
                    title = "Common Plants, Clay & Floating Objects",
                    subtopics = listOf("Uses of local plants (cassava, neem, palm)", "Moulding with clay", "Objects that float or sink"),
                    objectives = listOf("Classify objects that float vs sink and explain uses of clay"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Dry wood and plastic bottles float on water, while stones and iron nails sink because they are heavier for their size."
                )
            )
        ),
        SyllabusSubject(
            id = "pri2_social",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 2",
            name = "Social Studies",
            code = "PRI2-SOS",
            overview = "Nuclear and extended families, Nigerian foods, greetings across cultures, and safety.",
            authoritativeSource = "NERDC Primary 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri2_sos_culture",
                    title = "Family Roles & Nigerian Greetings",
                    subtopics = listOf("Respect in Yoruba, Igbo, Hausa & other communities", "Traditional staple foods"),
                    objectives = listOf("Explain family responsibilities and cultural greetings in Nigeria"),
                    recommendedMinutes = 20,
                    term = "1st Term",
                    learningMaterial = "Nigeria celebrates rich cultural greetings: 'E kaaro' (Yoruba), 'Ina kwana' (Hausa), 'Ututu oma' (Igbo), showing warmth and respect."
                )
            )
        ),

        // ==================== PRIMARY 3 ====================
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
                    objectives = listOf("Compare water retention across soil types and name plant parts"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Sandy soil has large particles and drains fastest. Clay soil holds water tightly and becomes sticky. Loamy soil mixes sand, clay, and humus—making it best for Nigerian crops."
                ),
                SyllabusTopic(
                    id = "pri3_bst_measure",
                    title = "Measurement of Length, Mass & Time",
                    subtopics = listOf("Centimetre & metre rulers", "Measuring mass in grams/kilograms", "Pendulum & wall clocks"),
                    objectives = listOf("Use appropriate instruments to measure length and time"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "100 centimetres (cm) = 1 metre (m). 1000 grams (g) = 1 kilogram (kg). 60 seconds = 1 minute."
                )
            )
        ),
        SyllabusSubject(
            id = "pri3_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 3",
            name = "Mathematics",
            code = "PRI3-MTH",
            overview = "Numbers up to 1,000, multiplication & division, Naira word problems, and symmetry.",
            authoritativeSource = "NERDC Primary 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri3_mth_division",
                    title = "Numbers to 1,000, Multiplication & Division",
                    subtopics = listOf("Place value to Thousands", "Times tables 6–10", "Short division without remainder"),
                    objectives = listOf("Multiply and divide whole numbers within 1,000"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Division shares equally: 36 ÷ 4 = 9 because 4 × 9 = 36."
                ),
                SyllabusTopic(
                    id = "pri3_mth_symmetry",
                    title = "Lines of Symmetry & Telling Time",
                    subtopics = listOf("Half past, quarter past & quarter to", "Symmetrical shapes around us"),
                    objectives = listOf("Read analogue clocks to 5-minute intervals and draw lines of symmetry"),
                    recommendedMinutes = 30,
                    term = "3rd Term",
                    learningMaterial = "A line of symmetry splits a shape into two identical mirror halves. A square has 4 lines of symmetry; a rectangle has 2."
                )
            )
        ),
        SyllabusSubject(
            id = "pri3_english",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 3",
            name = "English Studies",
            code = "PRI3-ENG",
            overview = "Pronouns, prepositions, reading comprehension, and punctuation marks.",
            authoritativeSource = "NERDC Primary 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri3_eng_grammar",
                    title = "Pronouns, Adjectives & Prepositions",
                    subtopics = listOf("Replacing nouns (he, she, it, they)", "Position words (in, on, under, beside)"),
                    objectives = listOf("Use pronouns and prepositions accurately in sentences"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Pronouns replace repeated nouns: 'Ada took Ada's bag' becomes 'Ada took her bag'. Prepositions tell position: 'The ruler is inside the desk'."
                )
            )
        ),
        SyllabusSubject(
            id = "pri3_agric",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 3",
            name = "Agricultural Science",
            code = "PRI3-AGR",
            overview = "Simple farm tools, energy-giving crops, body-building foods, and farm animals.",
            authoritativeSource = "NERDC Primary 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri3_agr_crops",
                    title = "Simple Farm Tools & Crop Classes",
                    subtopics = listOf("Cutlass, hoe, rake & watering can", "Tuber crops (yam, cassava) & grain crops (maize, millet)"),
                    objectives = listOf("Identify basic farm tools and maintain them safely"),
                    recommendedMinutes = 25,
                    term = "1st Term",
                    learningMaterial = "Clean and dry cutlasses and hoes after use, oil metal blades to stop rust, and store them in a dry shed."
                )
            )
        ),

        // ==================== PRIMARY 4 ====================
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
                    objectives = listOf("Convert between improper fractions and mixed numbers"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Multiply or divide both numerator and denominator by the same whole number to get an equivalent fraction: 2/3 = 4/6 = 6/9. To change 7/4 to a mixed number, divide 7 by 4: 1 remainder 3 -> 1 3/4."
                ),
                SyllabusTopic(
                    id = "pri4_mth_roman_perimeter",
                    title = "Roman Numerals & Perimeter of Shapes",
                    subtopics = listOf("Roman numerals I to C (1–100)", "Perimeter of rectangles & squares", "Area by unit squares"),
                    objectives = listOf("Read Roman numerals up to 100 and calculate perimeter"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "I=1, V=5, X=10, L=50, C=100. Perimeter of a rectangle = 2 × (Length + Breadth)."
                )
            )
        ),
        SyllabusSubject(
            id = "pri4_english",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 4",
            name = "English Studies",
            code = "PRI4-ENG",
            overview = "Adverbs, conjunctions, formal vs informal greetings in letters, and comprehension.",
            authoritativeSource = "NERDC Primary 4 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri4_eng_parts",
                    title = "Adverbs, Conjunctions & Informal Letters",
                    subtopics = listOf("Adverbs of manner & time (-ly)", "Joining clauses with and, but, because", "Writing to a friend or cousin"),
                    objectives = listOf("Join clauses with suitable conjunctions and write an informal letter"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "An informal letter has one address (yours) at the top right, the date, 'Dear [First Name],', friendly paragraphs, and 'Yours sincerely,'."
                )
            )
        ),
        SyllabusSubject(
            id = "pri4_science",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 4",
            name = "Basic Science & Technology",
            code = "PRI4-BST",
            overview = "Changes in nature, weather instruments, human teeth, and computer hardware basics.",
            authoritativeSource = "NERDC Primary 4 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri4_bst_weather",
                    title = "Weather Instruments & Human Teeth",
                    subtopics = listOf("Thermometer, rain gauge & wind vane", "Incisors, canines, premolars & molars", "Temporary vs permanent changes"),
                    objectives = listOf("Distinguish reversible and irreversible changes and care for teeth"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Incisors cut food, canines tear food, and premolars/molars chew and grind food. A rain gauge measures rainfall in millimetres."
                )
            )
        ),
        SyllabusSubject(
            id = "pri4_civic",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 4",
            name = "Civic Education",
            code = "PRI4-CIV",
            overview = "Levels of government in Nigeria, duties of citizens, and traffic regulations.",
            authoritativeSource = "NERDC Primary 4 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri4_civ_gov",
                    title = "Local, State & Federal Government",
                    subtopics = listOf("Local Government Chairman", "State Governor", "Federal President & 36 States + FCT"),
                    objectives = listOf("Outline the three tiers of government in Nigeria"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Nigeria has 3 tiers of government: Federal Government (FCT Abuja), 36 State Governments, and 774 Local Government Areas."
                )
            )
        ),

        // ==================== PRIMARY 5 ====================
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
                    objectives = listOf("Explain the meaning of Nigeria's national symbols and national pledge"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "In the Nigerian Coat of Arms: the black shield represents fertile soil; the silver Y-shape represents Rivers Niger and Benue; the two white horses represent dignity; the red eagle stands for strength; the cactus flowers (Costus spectabilis) represent national beauty; and the motto is 'Unity and Faith, Peace and Progress'."
                ),
                SyllabusTopic(
                    id = "pri5_civ_safety",
                    title = "Pressure Groups & Disaster Preparedness",
                    subtopics = listOf("NEMA & FRSC roles", "Helping neighbours in emergencies"),
                    objectives = listOf("State how citizens support unity and community safety"),
                    recommendedMinutes = 25,
                    term = "3rd Term",
                    learningMaterial = "FRSC (Federal Road Safety Corps) promotes safe driving, while NEMA (National Emergency Management Agency) coordinates relief during floods or fires."
                )
            )
        ),
        SyllabusSubject(
            id = "pri5_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 5",
            name = "Mathematics",
            code = "PRI5-MTH",
            overview = "Percentages, decimals, prime numbers, averages, and volume of cuboids.",
            authoritativeSource = "NERDC Primary 5 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri5_mth_decimals_pct",
                    title = "Decimals, Percentages & Mean Averages",
                    subtopics = listOf("Multiplying & dividing decimals by 10/100", "Converting fractions to %", "Calculating arithmetic mean"),
                    objectives = listOf("Convert fractions, decimals, and percentages interchangeably"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Percent means out of 100. To convert a fraction to %, multiply by 100%: 3/4 × 100% = 75%. Mean = (Sum of values) ÷ (Number of values)."
                ),
                SyllabusTopic(
                    id = "pri5_mth_volume",
                    title = "Angles & Volume of Cubes/Cuboids",
                    subtopics = listOf("Acute, right, obtuse & reflex angles", "Volume = Length × Breadth × Height"),
                    objectives = listOf("Classify angles and calculate volumes of rectangular tanks"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "Right angle = 90°, straight line = 180°, full turn = 360°. Volume of a cuboid = L × B × H cubic units (cm³)."
                )
            )
        ),
        SyllabusSubject(
            id = "pri5_english",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 5",
            name = "English Studies",
            code = "PRI5-ENG",
            overview = "Formal letters, active/passive voice introduction, synonyms/antonyms, and verbal reasoning.",
            authoritativeSource = "NERDC Primary 5 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri5_eng_letters",
                    title = "Formal Letters & Reading Comprehension",
                    subtopics = listOf("Two addresses & title heading", "Salutations ('Dear Sir/Madam,')", "Contextual vocabulary"),
                    objectives = listOf("Format a formal letter to a Head Teacher accurately"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "A formal letter has TWO addresses (writer's at top right, receiver's below it on the left), a capitalized/underlined subject heading, polite formal tone, and 'Yours faithfully,' with signature and full name."
                )
            )
        ),
        SyllabusSubject(
            id = "pri5_science",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 5",
            name = "Basic Science & Technology",
            code = "PRI5-BST",
            overview = "Environmental pollution, erosion control, human skeleton, and acids/bases at home.",
            authoritativeSource = "NERDC Primary 5 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri5_bst_erosion",
                    title = "Soil Erosion, Pollution & Human Skeleton",
                    subtopics = listOf("Sheet, rill & gully erosion in Nigeria", "Afforestation & terracing", "Functions of the skeleton"),
                    objectives = listOf("Explain how planting cover crops prevents erosion"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Plant roots bind soil particles together and slow down rainwater runoff. Avoid indiscriminate tree felling and keep gutters clear of plastic waste."
                )
            )
        ),

        // ==================== PRIMARY 6 ====================
        SyllabusSubject(
            id = "pri6_math",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 6",
            name = "Mathematics (Common Entrance Prep)",
            code = "PRI6-MTH",
            overview = "Ratios, percentages, profit and loss in ₦, area, volume, and quantitative reasoning.",
            authoritativeSource = "NERDC Primary 6 Curriculum",
            examFormatDetails = "National Common Entrance Examination (NCEE) Paper I & II Prep",
            topics = listOf(
                SyllabusTopic(
                    id = "pri6_mth_ratio_percent",
                    title = "Ratio, Percentage & Profit/Loss (₦)",
                    subtopics = listOf("Direct proportion", "Percentage discount", "Cost price, selling price & profit %"),
                    objectives = listOf("Solve Naira profit, loss, and discount problems for Common Entrance"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Profit = Selling Price (SP) − Cost Price (CP). Profit % = (Profit ÷ CP) × 100%. Always compute Profit % or Loss % over Cost Price, never Selling Price."
                ),
                SyllabusTopic(
                    id = "pri6_mth_circles_speed",
                    title = "Circles, Speed/Distance/Time & Quantitative Reasoning",
                    subtopics = listOf("Circumference C = πd & Area A = πr²", "Average Speed = Distance ÷ Time", "Number pattern puzzles"),
                    objectives = listOf("Calculate circle area/circumference (π = 22/7) and travel speeds"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Use π = 22/7 whenever the radius or diameter is a multiple of 7. Speed triangle: Distance = Speed × Time."
                ),
                SyllabusTopic(
                    id = "pri6_mth_ncee_mock",
                    title = "Common Entrance Synthesis & Word Problems",
                    subtopics = listOf("Simple interest I = (P×R×T)/100", "Mean, median, mode & bar charts", "NCEE timed drills"),
                    objectives = listOf("Complete multi-step Common Entrance math problems accurately"),
                    recommendedMinutes = 40,
                    term = "3rd Term",
                    learningMaterial = "Simple Interest (₦): I = (P × R × T) ÷ 100. Total Amount = Principal + Interest."
                )
            )
        ),
        SyllabusSubject(
            id = "pri6_english",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 6",
            name = "English Studies (Common Entrance Prep)",
            code = "PRI6-ENG",
            overview = "Verbal aptitude, idioms, direct/indirect speech, grammar accuracy, and NCEE essay.",
            authoritativeSource = "NERDC Primary 6 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri6_eng_verbal",
                    title = "Verbal Reasoning, Speech & Concord",
                    subtopics = listOf("Analogies, word codes & anagrams", "Direct vs reported speech", "Collective nouns & idioms"),
                    objectives = listOf("Solve NCEE verbal aptitude questions and punctuate speech accurately"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "When changing direct speech to reported speech, shift present verbs back one step ('is' -> 'was', 'can' -> 'could') and remove quotation marks."
                )
            )
        ),
        SyllabusSubject(
            id = "pri6_science",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 6",
            name = "Basic Science & Technology",
            code = "PRI6-BST",
            overview = "Solar system, simple machines (levers & pulleys), circulatory system, and magnets.",
            authoritativeSource = "NERDC Primary 6 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri6_bst_machines_solar",
                    title = "Simple Machines & The Solar System",
                    subtopics = listOf("Classes of levers (1st, 2nd, 3rd)", "Pulleys & inclined planes", "Earth's rotation vs revolution"),
                    objectives = listOf("Identify fulcrum, load, and effort in everyday tools"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "First-class lever (scissors, see-saw) has Fulcrum in the middle. Second-class (wheelbarrow, nutcracker) has Load in the middle. Third-class (broom, forceps) has Effort in the middle."
                )
            )
        ),
        SyllabusSubject(
            id = "pri6_social",
            category = CurriculumCategory.PRIMARY,
            levelLabel = "Primary 6",
            name = "Social Studies & Civic Values",
            code = "PRI6-SOS",
            overview = "Nigerian unity, global cooperation, drug safety, and responsible citizenship.",
            authoritativeSource = "NERDC Primary 6 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "pri6_sos_unity",
                    title = "Inter-Ethnic Tolerance & Global Cooperation",
                    subtopics = listOf("Respecting Nigeria's cultural diversity", "Foreign trade & international agencies (UN, ECOWAS)"),
                    objectives = listOf("Explain how tolerance and trade strengthen Nigeria"),
                    recommendedMinutes = 25,
                    term = "2nd Term",
                    learningMaterial = "Unity in diversity means citizens from all Nigerian states and cultures collaborate peacefully for national progress."
                )
            )
        )
    )

    private fun buildJssSubjects(): List<SyllabusSubject> = listOf(
        // ==================== JSS 1 ====================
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
                    objectives = listOf("Express numbers as products of prime factors and compute HCF/LCM"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Write each number as a product of prime powers. HCF uses the lowest power of shared primes; LCM uses the highest power of every prime present."
                ),
                SyllabusTopic(
                    id = "jss1_math_frac",
                    title = "Fractions, Decimals & Percentages",
                    subtopics = listOf("Equivalent & improper fractions", "Converting fractions, decimals & percentages", "Word problems"),
                    objectives = listOf("Convert fluently between fractions, decimals, and percentages"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "To convert a fraction to a percentage, multiply by 100%: 3/4 × 100% = 75%. Always find a common denominator before adding or subtracting unlike fractions."
                ),
                SyllabusTopic(
                    id = "jss1_mth_algebra",
                    title = "Introduction to Algebraic Simplification & Directed Numbers",
                    subtopics = listOf("Number line & negative integers", "Collecting like terms", "Simple linear equations"),
                    objectives = listOf("Add/subtract directed numbers and solve one-step equations"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Remember: subtracting a negative is adding a positive: 5 − (−3) = 5 + 3 = 8. Group like terms carefully: 3x + 2y + 4x − y = 7x + y."
                ),
                SyllabusTopic(
                    id = "jss1_mth_geometry",
                    title = "Angles at a Point, Parallel Lines & Triangles",
                    subtopics = listOf("Vertically opposite, complementary & supplementary angles", "Sum of angles in a triangle (180°)"),
                    objectives = listOf("Calculate unknown angles using basic angle theorems"),
                    recommendedMinutes = 35,
                    term = "3rd Term",
                    learningMaterial = "Angles on a straight line add to 180°. Angles around a point add to 360°. Interior angles of any triangle sum to 180°."
                )
            )
        ),
        SyllabusSubject(
            id = "jss1_english",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "English Language",
            code = "JSS1-ENG",
            overview = "Parts of speech, vowel sounds, narrative paragraphs, and comprehension skills.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_eng_speech",
                    title = "Parts of Speech & Oral Vowel Sounds",
                    subtopics = listOf("8 parts of speech", "Monophthongs (short vs long vowels)", "Topic sentences in paragraphs"),
                    objectives = listOf("Identify parts of speech in context and distinguish /iː/ vs /ɪ/"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Long /iː/ (sheep, beat) stretches longer than short /ɪ/ (ship, bit). Every good paragraph opens with a clear topic sentence."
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
                    objectives = listOf("Classify substances and explain changes of state"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Living things follow MR NIGER D: Movement, Respiration, Nutrition, Irritability, Growth, Excretion, Reproduction, and Death."
                ),
                SyllabusTopic(
                    id = "jss1_bsc_energy_space",
                    title = "Forms of Energy, Force & Sanitation",
                    subtopics = listOf("Renewable vs non-renewable energy", "Balanced vs unbalanced forces", "Refuse & sewage disposal"),
                    objectives = listOf("Distinguish solar/hydro energy from fossil fuels"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Solar panels and Kainji hydroelectric dams provide renewable energy; crude oil and coal are non-renewable fossil fuels."
                )
            )
        ),
        SyllabusSubject(
            id = "jss1_basic_tech",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "Basic Technology",
            code = "JSS1-BTC",
            overview = "Workshop safety, engineering materials (wood, metals, plastics), and freehand sketching.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_btc_materials",
                    title = "Workshop Safety & Engineering Materials",
                    subtopics = listOf("Safety rules & PPE", "Hardwood vs softwood", "Ferrous vs non-ferrous metals", "Drawing board & Tee-square"),
                    objectives = listOf("Identify common Nigerian timber species and workshop safety gear"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Hardwoods (iroko, mahogany, obeche) have broad leaves and shed seasonally; ferrous metals contain iron and rust if unpainted."
                )
            )
        ),
        SyllabusSubject(
            id = "jss1_civic",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "Civic Education",
            code = "JSS1-CIV",
            overview = "National values, honesty, cooperation, self-reliance, and Nigerian citizenship.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_civ_values",
                    title = "Honesty, Cooperation & Citizenship",
                    subtopics = listOf("Attributes of honesty & contentment", "Acquiring Nigerian citizenship (birth, registration, naturalisation)"),
                    objectives = listOf("State the modes of acquiring Nigerian citizenship under the 1999 Constitution"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "Under the 1999 Nigerian Constitution, citizenship is acquired by birth, registration, or naturalisation."
                )
            )
        ),
        SyllabusSubject(
            id = "jss1_business",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "Business Studies",
            code = "JSS1-BUS",
            overview = "Introduction to commerce, departments in an office, factors of production, and ethics.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_bus_office",
                    title = "The Office, Factors of Production & Occupation",
                    subtopics = listOf("Small vs large offices", "Land, Labour, Capital & Entrepreneur", "Industrial, commercial & service occupations"),
                    objectives = listOf("Match each factor of production to its reward"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Factors & Rewards: Land earns Rent; Labour earns Wages/Salaries; Capital earns Interest; Entrepreneur earns Profit."
                )
            )
        ),
        SyllabusSubject(
            id = "jss1_ict",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 1",
            name = "Computer Studies (ICT)",
            code = "JSS1-ICT",
            overview = "Historical development of computers, input/output devices, and computer room ethics.",
            authoritativeSource = "NERDC JSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss1_ict_basics",
                    title = "Generations of Computers & Hardware Devices",
                    subtopics = listOf("Abacus to microprocessors", "Input, processing (CPU), storage & output units", "Data vs information"),
                    objectives = listOf("Classify peripheral devices as input, output, or storage"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Raw facts are Data; processed, meaningful data is Information. The CPU has the Control Unit (CU), Arithmetic Logic Unit (ALU), and Registers."
                )
            )
        ),

        // ==================== JSS 2 ====================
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
                    objectives = listOf("Apply a² + b² = c² to solve right-angled triangle problems"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "In any right-angled triangle, the longest side opposite the 90° angle is the hypotenuse (c): c² = a² + b². Common integer triples are (3, 4, 5), (5, 12, 13), and (8, 15, 17)."
                ),
                SyllabusTopic(
                    id = "jss2_mth_standard_form",
                    title = "Standard Form, Algebraic Expansion & Inequalities",
                    subtopics = listOf("Expressing numbers as A × 10ⁿ (1 ≤ A < 10)", "Expanding brackets", "Linear inequalities on number lines"),
                    objectives = listOf("Convert large/small numbers to standard form and solve inequalities"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "When dividing or multiplying an inequality by a negative number, ALWAYS reverse the inequality sign (< becomes >)."
                )
            )
        ),
        SyllabusSubject(
            id = "jss2_english",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 2",
            name = "English Language",
            code = "JSS2-ENG",
            overview = "Tense consistency, question tags, diphthongs, and descriptive/narrative writing.",
            authoritativeSource = "NERDC JSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss2_eng_tags",
                    title = "Question Tags & Consonant Clusters",
                    subtopics = listOf("Positive statement -> negative tag", "Subject pronouns in tags", "Diphthongs (/eɪ/, /aɪ/, /ɔɪ/)"),
                    objectives = listOf("Supply accurate question tags to statements"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Positive statements take negative tags ('She studies hard, doesn't she?'); negative statements take positive tags ('They aren't late, are they?')."
                )
            )
        ),
        SyllabusSubject(
            id = "jss2_basic_science",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 2",
            name = "Basic Science",
            code = "JSS2-BSC",
            overview = "Habitats, rusting & corrosion, kinetic energy, crude oil/petrochemicals, and digestion.",
            authoritativeSource = "NERDC JSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss2_bsc_petrochem",
                    title = "Crude Oil, Petrochemicals & Rusting",
                    subtopics = listOf("Refining Nigerian crude oil", "Conditions for rusting (oxygen + moisture)", "Methods of preventing rust"),
                    objectives = listOf("Name fractions of crude oil and explain rust prevention"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Iron rusts only when BOTH water (moisture) and oxygen (air) are present. Painting, greasing, galvanizing (zinc coating), and oiling block air and water."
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
                    objectives = listOf("Record Naira cash and bank transactions accurately"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Golden rule: Debit (Dr) the receiver / receipts; Credit (Cr) the giver / payments. A Contra Entry (marked 'C') occurs when cash is paid into the bank or withdrawn from bank for office cash."
                ),
                SyllabusTopic(
                    id = "jss2_bus_consumer",
                    title = "Banking Services, Insurance & Consumer Rights",
                    subtopics = listOf("Savings vs current accounts", "Cheques & POS", "8 basic consumer rights in Nigeria"),
                    objectives = listOf("Compare banking services and state consumer protection agencies (FCCPC, NAFDAC)"),
                    recommendedMinutes = 30,
                    term = "3rd Term",
                    learningMaterial = "In Nigeria, NAFDAC checks food/drug safety, SON sets product standards, and FCCPC protects consumers against unfair trade."
                )
            )
        ),
        SyllabusSubject(
            id = "jss2_civic",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 2",
            name = "Civic Education",
            code = "JSS2-CIV",
            overview = "Federation, rule of law, electoral malpractice prevention, and integrity.",
            authoritativeSource = "NERDC JSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss2_civ_federation",
                    title = "Nigerian Federation & Rule of Law",
                    subtopics = listOf("Exclusive, Concurrent & Residual lists", "Equality before the law", "Principles of integrity"),
                    objectives = listOf("Distinguish legislative lists in Nigeria's federal system"),
                    recommendedMinutes = 30,
                    term = "1st Term",
                    learningMaterial = "Exclusive list belongs solely to the Federal Government (defence, currency, foreign affairs); Concurrent list is shared with States (education, health)."
                )
            )
        ),
        SyllabusSubject(
            id = "jss2_ict",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 2",
            name = "Computer Studies (ICT)",
            code = "JSS2-ICT",
            overview = "Number bases in computing, BASIC programming introduction, and software categories.",
            authoritativeSource = "NERDC JSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss2_ict_software",
                    title = "System vs Application Software & Binary Basics",
                    subtopics = listOf("Operating systems vs utilities", "Bits, bytes, KB, MB, GB", "Simple BASIC PRINT/INPUT"),
                    objectives = listOf("Convert kilobytes to bytes and distinguish OS from application software"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "1 Byte = 8 Bits. 1 Kilobyte (KB) = 1,024 Bytes. Operating systems (Android, Linux, Windows) manage hardware so applications can run."
                )
            )
        ),

        // ==================== JSS 3 ====================
        SyllabusSubject(
            id = "jss3_math",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "Mathematics (BECE Prep)",
            code = "JSS3-MTH",
            overview = "Simultaneous linear equations, factorization, similarity, and BECE problem solving.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            examFormatDetails = "BECE / JSCE Paper I & II Readiness",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_mth_simultaneous",
                    title = "Simultaneous Linear Equations",
                    subtopics = listOf("Elimination method", "Substitution method", "Graphical solution"),
                    objectives = listOf("Solve simultaneous equations and model word problems"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "To solve by elimination, multiply one or both equations so a variable has equal coefficients, then add (opposite signs) or subtract (same signs) to eliminate it."
                ),
                SyllabusTopic(
                    id = "jss3_mth_factorization",
                    title = "Factorization, Formula Transposition & Trigonometry",
                    subtopics = listOf("Difference of two squares a²−b²", "Changing the subject of a formula", "SOHCAHTOA in right triangles"),
                    objectives = listOf("Factorize quadratic expressions and compute sin, cos, tan ratios"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "SOHCAHTOA: Sin θ = Opp/Hyp, Cos θ = Adj/Hyp, Tan θ = Opp/Adj. Difference of two squares: a² − b² = (a − b)(a + b)."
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
            examFormatDetails = "BECE Paper I (Objective/Grammar) & Paper II (Composition/Literature)",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_eng_literature",
                    title = "Figures of Speech & Prose Appreciation",
                    subtopics = listOf("Simile, metaphor, personification & irony", "Plot, theme & characterization"),
                    objectives = listOf("Analyze literary devices in BECE set texts"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Simile compares using 'like' or 'as' ('brave as a lion'); Metaphor makes a direct comparison ('he is a lion'); Personification gives human qualities to non-human objects."
                ),
                SyllabusTopic(
                    id = "jss3_eng_voice",
                    title = "Active/Passive Voice & BECE Composition",
                    subtopics = listOf("Transforming active to passive across tenses", "Debates & formal reports"),
                    objectives = listOf("Convert active sentences to passive voice without losing tense"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "In passive voice, the object becomes the grammatical subject + 'be' verb + past participle: 'The students cleaned the lab' -> 'The lab was cleaned by the students'."
                )
            )
        ),
        SyllabusSubject(
            id = "jss3_basic_science",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "Basic Science (BECE Prep)",
            code = "JSS3-BSC",
            overview = "Heredity basics, radioactivity, electric circuits, magnetism, and ozone depletion.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_bsc_circuits",
                    title = "Simple Electric Circuits, Magnetism & Radioactivity",
                    subtopics = listOf("Series vs parallel bulbs", "Magnetic fields & compasses", "Alpha, beta & gamma uses"),
                    objectives = listOf("Trace current paths and list safe uses of radiation in medicine"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "In a series circuit, if one bulb blows, the circuit breaks and all go out. In parallel, each branch gets full voltage independently."
                )
            )
        ),
        SyllabusSubject(
            id = "jss3_civic",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "Civic Education (BECE Prep)",
            code = "JSS3-CIV",
            overview = "1999 Nigerian Constitution, INEC & free elections, human trafficking prevention.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_civ_elections",
                    title = "Electoral Processes, INEC & Constitutional Supremacy",
                    subtopics = listOf("Voter registration & PVC", "Functions of INEC & NAPTIP", "Supremacy of the Constitution"),
                    objectives = listOf("Explain how credible elections sustain Nigerian democracy"),
                    recommendedMinutes = 30,
                    term = "2nd Term",
                    learningMaterial = "INEC conducts federal and gubernatorial elections in Nigeria. The 1999 Constitution is supreme—any law inconsistent with it is void to the extent of its inconsistency."
                )
            )
        ),
        SyllabusSubject(
            id = "jss3_business",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "Business Studies (BECE Prep)",
            code = "JSS3-BUS",
            overview = "Trial balance, trading & profit and loss accounts, petty cash book, and shorthand/keyboarding.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_bus_final_accounts",
                    title = "Trial Balance & Trading, Profit and Loss Account (₦)",
                    subtopics = listOf("Extracting ledger balances", "Gross profit vs Net profit", "Balance sheet layout"),
                    objectives = listOf("Prepare a simple Trial Balance and compute Net Profit in ₦"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Gross Profit = Sales − Cost of Goods Sold. Net Profit = Gross Profit − Operating Expenses. Assets and Expenses normally carry Debit balances; Liabilities, Capital, and Revenue carry Credit balances."
                )
            )
        ),
        SyllabusSubject(
            id = "jss3_ict",
            category = CurriculumCategory.JSS,
            levelLabel = "JSS 3",
            name = "Computer Studies (BECE Prep)",
            code = "JSS3-ICT",
            overview = "Spreadsheets, logic gates (AND/OR/NOT), internet safety, and digital divide.",
            authoritativeSource = "NERDC JSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "jss3_ict_spreadsheets",
                    title = "Spreadsheets, Logic Gates & Internet Ethics",
                    subtopics = listOf("Cells, rows, columns & =SUM()/=AVERAGE()", "AND, OR & NOT truth tables", "Preventing cyberbullying & malware"),
                    objectives = listOf("Write basic spreadsheet formulas and complete AND/OR/NOT truth tables"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Every spreadsheet formula starts with '=' (e.g., =SUM(B2:B10)). An AND gate outputs 1 only when all inputs are 1."
                )
            )
        )
    )

    private fun buildSssSubjects(): List<SyllabusSubject> = listOf(
        // ==================== SSS 1 ====================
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
                    id = "sss1_math_sets",
                    title = "Set Theory & Venn Diagrams",
                    subtopics = listOf("Union, intersection & complement", "Two- and three-set Venn diagrams"),
                    objectives = listOf("Solve real-world cardinality problems with Venn diagrams"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "For two sets A and B: n(A ∪ B) = n(A) + n(B) − n(A ∩ B). Start filling Venn diagrams from the innermost intersection (A ∩ B ∩ C) outward."
                ),
                SyllabusTopic(
                    id = "sss1_mth_modular_logs",
                    title = "Indices, Logarithms & Modular Arithmetic",
                    subtopics = listOf("Standard laws of indices & fractional powers", "Logarithm tables for multiplication/division", "Addition/multiplication modulo n"),
                    objectives = listOf("Evaluate expressions using indices, logs, and modular arithmetic"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "Modular arithmetic wraps around like a clock: 17 ≡ 2 (mod 5) because 17 divided by 5 leaves remainder 2."
                )
            )
        ),
        SyllabusSubject(
            id = "sss1_english",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "English Language",
            code = "SSS1-ENG",
            overview = "Nominalization, clause structure, registers of agriculture/sports, and descriptive essays.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_eng_clauses",
                    title = "Phrase & Clause Functions + Registers",
                    subtopics = listOf("Noun & adjectival clauses", "Subject/object complement", "Registers of agriculture, health & sports"),
                    objectives = listOf("State grammatical name and function of underlined expressions"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "To identify grammatical function: first ask 'does it contain a finite verb?' (Clause) or 'no finite verb?' (Phrase), then test if it acts as subject, object, or modifier."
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
                    objectives = listOf("Derive dimensions of physical quantities and compute mechanical power"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Dimensions use [M] mass, [L] length, [T] time. Force = ma -> [M L T⁻²]; Work/Energy = F·d -> [M L² T⁻²]; Power = Work/t -> [M L² T⁻³]."
                ),
                SyllabusTopic(
                    id = "sss1_phy_heat_electrostatics",
                    title = "Thermal Expansion, Heat Transfer & Electrostatics",
                    subtopics = listOf("Linear & cubic expansivity", "Conduction, convection & radiation", "Gold-leaf electroscope"),
                    objectives = listOf("Compute linear expansion ΔL = α L₁ Δθ and explain vacuum flask insulation"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "In a vacuum flask, the vacuum blocks conduction and convection, while silvered inner walls reflect thermal radiation."
                )
            )
        ),
        SyllabusSubject(
            id = "sss1_chemistry",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "Chemistry",
            code = "SSS1-CHM",
            overview = "Separation techniques, particulate nature of matter, laws of chemical combination, and carbon.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_chm_separation",
                    title = "Separation Techniques & Particulate Nature of Matter",
                    subtopics = listOf("Fractional distillation, chromatography & crystallization", "Atoms, molecules & Daltons theory", "Balancing chemical equations"),
                    objectives = listOf("Choose appropriate separation methods for Nigerian industrial mixtures"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Use fractional distillation for miscible liquids with different boiling points (ethanol/water, crude oil), separating funnel for immiscible liquids (kerosene/water), and chromatography for ink dyes."
                )
            )
        ),
        SyllabusSubject(
            id = "sss1_biology",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "Biology",
            code = "SSS1-BIO",
            overview = "Five kingdoms classification, cell structure, nutrition, and ecology basics.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_bio_classification",
                    title = "Classification of Living Things & Cell Organization",
                    subtopics = listOf("Monera, Protista, Fungi, Plantae, Animalia", "Binomial nomenclature", "Levels of organization (Cell -> Organism)"),
                    objectives = listOf("Classify specimens accurately and state organelle roles"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Levels of organization: Cell (nerve cell) -> Tissue (muscle) -> Organ (heart) -> System (circulatory) -> Organism (human)."
                )
            )
        ),
        SyllabusSubject(
            id = "sss1_civic",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "Civic Education",
            code = "SSS1-CIV",
            overview = "Youth empowerment, HIV/AIDS awareness, citizenship, and UDHR fundamental rights.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_civ_rights",
                    title = "Youth Empowerment & Human Rights (UDHR)",
                    subtopics = listOf("Vocational & digital skills", "7 core freedoms of UDHR", "Constituted authority"),
                    objectives = listOf("Explain how skill acquisition reduces unemployment and protects rights"),
                    recommendedMinutes = 35,
                    term = "2nd Term",
                    learningMaterial = "Youth empowerment equips young Nigerians with communicative, vocational, and artistic/digital skills for self-reliance."
                )
            )
        ),
        SyllabusSubject(
            id = "sss1_economics",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 1",
            name = "Economics",
            code = "SSS1-ECO",
            overview = "Scarcity, opportunity cost, production possibilities, and Nigerian economic systems.",
            authoritativeSource = "NERDC SSS 1 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss1_eco_scarcity",
                    title = "Scarcity, Choice, Scale of Preference & Opportunity Cost",
                    subtopics = listOf("Lionel Robbins definition", "Opportunity cost in ₦ choices", "Mean, median, mode & pie charts"),
                    objectives = listOf("Distinguish money cost from opportunity cost"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Opportunity cost is the next best alternative forgone. If a student has ₦2,000 and buys a textbook instead of data, the data bundle is the opportunity cost."
                )
            )
        ),

        // ==================== SSS 2 ====================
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
                    objectives = listOf("Interpret reaction energy diagrams and calculate ΔH"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Exothermic reactions release heat to the surroundings (ΔH is negative, products sit lower than reactants). Endothermic reactions absorb heat (ΔH is positive)."
                ),
                SyllabusTopic(
                    id = "sss2_chm_halogens_nitrogen",
                    title = "Halogens, Nitrogen & Sulfur Chemistry",
                    subtopics = listOf("Displacement reactions of Cl₂, Br₂, I₂", "Haber process (NH₃)", "Contact process (H₂SO₄)"),
                    objectives = listOf("Write equations for industrial ammonia and tetraoxosulphate(VI) acid synthesis"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "In the Haber process (N₂ + 3H₂ ⇌ 2NH₃), iron catalyst, ~450°C, and 200 atm optimize rate and yield."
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
                    objectives = listOf("Trace oxygenated and deoxygenated blood through heart chambers"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Deoxygenated blood enters the Right Atrium via the vena cava -> Right Ventricle -> Pulmonary Artery -> Lungs. Oxygenated blood returns via Pulmonary Vein -> Left Atrium -> thick-walled Left Ventricle -> Aorta."
                ),
                SyllabusTopic(
                    id = "sss2_bio_respiration",
                    title = "Aerobic/Anaerobic Respiration & Gaseous Exchange",
                    subtopics = listOf("Glycolysis & ATP", "Gills, tracheae, skin & mammalian alveoli", "Stomata & lenticels in plants"),
                    objectives = listOf("Compare energy yield of aerobic vs anaerobic respiration"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "Aerobic respiration releases ~38 ATP per glucose molecule with CO₂ + H₂O; anaerobic respiration in yeast yields ethanol + CO₂ + 2 ATP."
                )
            )
        ),
        SyllabusSubject(
            id = "sss2_math",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 2",
            name = "Mathematics",
            code = "SSS2-MTH",
            overview = "Quadratic equations, sequences & series (AP/GP), circle geometry, and probability.",
            authoritativeSource = "NERDC SSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss2_mth_sequences",
                    title = "Arithmetic (AP) & Geometric Progressions (GP)",
                    subtopics = listOf("nth term & sum of AP", "nth term & sum to infinity of GP", "Compound depreciation"),
                    objectives = listOf("Find missing terms and sums of AP and GP sequences"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "AP: Tₙ = a + (n−1)d; Sₙ = (n/2)[2a + (n−1)d]. GP: Tₙ = arⁿ⁻¹; S∞ = a/(1−r) when |r| < 1."
                )
            )
        ),
        SyllabusSubject(
            id = "sss2_physics",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 2",
            name = "Physics",
            code = "SSS2-PHY",
            overview = "Equilibrium of forces, simple harmonic motion, gas laws, and optics.",
            authoritativeSource = "NERDC SSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss2_phy_optics",
                    title = "Refraction, Lenses & Simple Harmonic Motion",
                    subtopics = listOf("Snell's law & total internal reflection", "Converging/diverging lenses", "Simple pendulum T = 2π√(L/g)"),
                    objectives = listOf("Solve lens equation 1/f = 1/u + 1/v and calculate pendulum period"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "Real images have positive v (v > 0); virtual images have negative v (v < 0). Total internal reflection occurs only when light travels from denser to less dense medium at i > critical angle."
                )
            )
        ),
        SyllabusSubject(
            id = "sss2_english",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 2",
            name = "English Language",
            code = "SSS2-ENG",
            overview = "Argumentative essays, summary techniques, emphatic stress, and concord.",
            authoritativeSource = "NERDC SSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss2_eng_summary",
                    title = "Summary Writing & Argumentative Structure",
                    subtopics = listOf("Removing examples & illustrations", "Writing crisp declarative sentences", "Rebuttal paragraphs"),
                    objectives = listOf("Condense long passages into exact requested summary sentences"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "Never copy whole sentences verbatim or include examples in WASSCE/NECO summaries; state each required point in a complete, concise sentence."
                )
            )
        ),
        SyllabusSubject(
            id = "sss2_government",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 2",
            name = "Government",
            code = "SSS2-GOV",
            overview = "Pre-colonial Nigerian political systems, colonialism, and early constitutional milestones.",
            authoritativeSource = "NERDC SSS 2 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss2_gov_precolonial",
                    title = "Pre-Colonial Igbo, Yoruba & Hausa-Fulani Systems",
                    subtopics = listOf("Oyo Mesi & Ogboni checks", "Emirate centralization", "Igbo acephalous village democracy"),
                    objectives = listOf("Compare governance and accountability in pre-colonial Nigeria"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "The Oyo Empire checked the Alaafin through the Oyo Mesi (led by Bashorun) and the Ogboni secret society; Hausa-Fulani Emirates operated centralized Islamic governance; Igbo societies used participatory village assemblies."
                )
            )
        ),

        // ==================== SSS 3 ====================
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
                    objectives = listOf("Find equations of tangents and lines from geometric conditions"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Two lines with gradients m₁ and m₂ are parallel if m₁ = m₂, and perpendicular if m₁·m₂ = −1. Circle with centre (a, b) and radius r: (x − a)² + (y − b)² = r²."
                ),
                SyllabusTopic(
                    id = "sss3_mth_calculus",
                    title = "Differentiation, Integration & Latitude/Longitude",
                    subtopics = listOf("Turning points & curve sketching", "Area under curve", "Great & small circle distances on Earth"),
                    objectives = listOf("Locate maxima/minima and compute Earth surface distances in km"),
                    recommendedMinutes = 45,
                    term = "2nd Term",
                    learningMaterial = "Radius of a parallel of latitude α° is r = R cos α. Arc length along a great circle: (θ/360) × 2πR."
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
                    objectives = listOf("Prepare partnership appropriation and capital accounts in Naira (₦)"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "In Appropriation Account (₦): Start with Net Profit, ADD Interest on Drawings, then DEDUCT Partner Salaries and Interest on Capital before sharing the residual profit in the agreed ratio."
                ),
                SyllabusTopic(
                    id = "sss3_acc_company",
                    title = "Company Accounts, Share Issue & Public Sector (₦)",
                    subtopics = listOf("Ordinary vs preference shares", "Income Statement & Statement of Financial Position", "Consolidated Revenue Fund"),
                    objectives = listOf("Prepare limited company financial statements in accordance with Nigerian standards"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "Public sector accounting in Nigeria follows IPSAS/treasury rules: revenue goes into the Consolidated Revenue Fund and capital expenditure requires legislative appropriation."
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_english",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "English Language",
            code = "SSS3-ENG",
            overview = "Full WASSCE/NECO/UTME mastery of essay, summary, comprehension, lexis, and test of orals.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_eng_exam_synthesis",
                    title = "Essay, Summary & Oral English Exam Mastery",
                    subtopics = listOf("450-word essay planning", "Rhyme & consonant contrast", "Idiomatic usage"),
                    objectives = listOf("Write error-free 450-word essays under exam timing"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "Allocate 5 minutes to outline, 30 minutes to write 4–5 well-developed paragraphs, and 10 minutes to proofread tense, concord, spelling, and punctuation."
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_physics",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Physics",
            code = "SSS3-PHY",
            overview = "A.C. circuits, electromagnetic induction, photoelectric effect, and nuclear physics.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_phy_ac_quantum",
                    title = "A.C. Circuits, Photoelectric Effect & Nuclear Physics",
                    subtopics = listOf("RLC impedance & resonance", "Einstein photoelectric equation hf = Φ + ½mv²", "Half-life & binding energy"),
                    objectives = listOf("Calculate RLC resonance frequency and nuclear decay remaining mass"),
                    recommendedMinutes = 45,
                    term = "1st Term",
                    learningMaterial = "Resonance in a series RLC circuit occurs when X_L = X_C, giving minimum impedance Z = R and resonant frequency f₀ = 1 / (2π√(LC))."
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_chemistry",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Chemistry",
            code = "SSS3-CHM",
            overview = "Metals & extraction, petrochemicals, giant molecules, and qualitative practical mastery.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_chm_metals_polymers",
                    title = "Extraction of Metals & Macromolecules",
                    subtopics = listOf("Blast furnace (Iron) & Hall-Héroult (Al)", "Carbohydrates, proteins & synthetic polymers", "Soap & saponification"),
                    objectives = listOf("Write blast furnace reduction reactions and contrast soap vs detergents"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Soap forms scum in hard water because Ca²⁺/Mg²⁺ ions precipitate fatty acid anions, whereas synthetic detergents stay soluble."
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_biology",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Biology",
            code = "SSS3-BIO",
            overview = "Nervous coordination, sense organs, genetics, evolution, and ecology synthesis.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_bio_coordination",
                    title = "Nervous System, Endocrine Hormones & Reflex Arc",
                    subtopics = listOf("Brain regions & spinal cord", "Reflex arc pathway", "Insulin, adrenaline & thyroxine"),
                    objectives = listOf("Trace a reflex impulse from receptor to effector and explain diabetes regulation"),
                    recommendedMinutes = 40,
                    term = "1st Term",
                    learningMaterial = "Reflex arc pathway: Stimulus -> Receptor -> Sensory neurone -> Relay neurone (spinal cord) -> Motor neurone -> Effector (muscle/gland) -> Response."
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_literature",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Literature-in-English",
            code = "SSS3-LIT",
            overview = "WASSCE/NECO African & Non-African drama, prose, and poetry critical analysis.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_lit_criticism",
                    title = "Unseen Poetry & Drama Critical Appreciation",
                    subtopics = listOf("Tone, mood & diction", "Tragic flaw & dramatic irony", "Structured textual evidence"),
                    objectives = listOf("Analyze poetic devices and dramatic conflict using textual evidence"),
                    recommendedMinutes = 40,
                    term = "2nd Term",
                    learningMaterial = "In literature essays, follow Point -> Evidence (character action/quote) -> Explanation -> Link back to the question prompt."
                )
            )
        ),
        SyllabusSubject(
            id = "sss3_civic",
            category = CurriculumCategory.SSS,
            levelLabel = "SSS 3",
            name = "Civic Education",
            code = "SSS3-CIV",
            overview = "Public service, human rights defence, civil society, and national integration.",
            authoritativeSource = "NERDC SSS 3 Curriculum",
            topics = listOf(
                SyllabusTopic(
                    id = "sss3_civ_public_service",
                    title = "Public Service, Civil Society & National Integration",
                    subtopics = listOf("Neutrality & anonymity of civil servants", "SERVICOM & anti-corruption", "Popular participation"),
                    objectives = listOf("Identify ways to improve efficiency and accountability in Nigeria's public service"),
                    recommendedMinutes = 35,
                    term = "1st Term",
                    learningMaterial = "Civil servants uphold permanence, political neutrality, and anonymity—advising ministers while implementing lawful policies consistently."
                )
            )
        )
    )
}
