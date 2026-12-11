package com.example.academy

/**
 * Supplemental structured lessons so EVERY standard from Class 6 through PU 2
 * has complete, offline-ready coverage across Mathematics, Physics, Chemistry, and Biology.
 */
object NexoraAcademyStandardLessons {

    val EXTRA_STANDARD_LESSONS: List<AcademyChapter> = listOf(
        // -------------------- CLASS 6 (6TH STANDARD) --------------------
        lesson(
            code = "M6.2",
            title = "Fractions, Decimals, Ratios & Basic Geometry",
            grade = AcademyGrade.CLASS_6,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Geometry",
            summary = "Equivalent fractions, decimal place value, ratio comparison, angles, and perimeter/area of rectangles.",
            concepts = listOf(
                "1. Equivalent Fractions & Simplest Form" to "Multiplying or dividing numerator and denominator by the same non-zero number keeps the fraction value unchanged: 2/3 = 4/6 = 6/9.",
                "2. Decimals & Place Value" to "Tenths (1/10 = 0.1), hundredths (1/100 = 0.01). Always align decimal points vertically when adding or subtracting.",
                "3. Perimeter & Area" to "Perimeter is the outer boundary length (P = 2(l + b)); Area is the surface covered inside (A = l × b)."
            ),
            formulas = listOf(
                "Perimeter of rectangle = 2 × (l + b)",
                "Area of rectangle = l × b | Area of square = side²",
                "Ratio a : b = a / b (same units required)"
            ),
            diagram = """
                l = 8 cm
                +------------------+
                |   Area = l × b   | b = 5 cm
                |   = 40 cm²       |
                +------------------+
                Perimeter = 2(8 + 5) = 26 cm
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Finding Area & Perimeter of a Park",
                    problem = "A rectangular garden is 12 m long and 7 m wide. Find its perimeter and area.",
                    steps = listOf(
                        "Perimeter = 2 × (12 + 7) = 2 × 19 = 38 m.",
                        "Area = 12 × 7 = 84 m²."
                    ),
                    finalAnswer = "Perimeter = 38 m, Area = 84 m²"
                )
            ),
            ytQuery = "Class 6 Maths Fractions Decimals Perimeter Area NCERT",
            ytVideoId = "0yO2mP9uT7E",
            quiz = listOf(
                mcq(
                    "q_m62_1",
                    "What is the perimeter of a square with side 9 cm?",
                    listOf("18 cm", "36 cm", "81 cm", "27 cm"),
                    1,
                    listOf(
                        "Misconception: You only added two sides instead of all four.",
                        "Correct! Perimeter of a square = 4 × side = 4 × 9 = 36 cm.",
                        "Misconception: 81 cm² is the AREA (9 × 9), not the perimeter.",
                        "Misconception: A square has 4 equal sides, not 3."
                    ),
                    "3. Perimeter & Area",
                    "Geometry"
                ),
                mcq(
                    "q_m62_2",
                    "Which fraction is equivalent to 3/4?",
                    listOf("6/12", "9/12", "12/20", "6/10"),
                    1,
                    listOf(
                        "Misconception: 6/12 simplifies to 1/2.",
                        "Correct! Multiplying both top and bottom by 3 gives 9/12.",
                        "Misconception: 12/20 simplifies to 3/5.",
                        "Misconception: 6/10 simplifies to 3/5."
                    ),
                    "1. Equivalent Fractions & Simplest Form",
                    "Number Systems"
                )
            )
        ),
        lesson(
            code = "C6.1",
            title = "Sorting Materials, Separation of Substances & Changes",
            grade = AcademyGrade.CLASS_6,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Atomic Structure",
            summary = "Properties of materials (solubility, transparency, density), filtration, evaporation, and reversible vs irreversible changes.",
            concepts = listOf(
                "1. Material Properties" to "Materials are grouped by lustre, hardness, solubility in water, float/sink density, and transparency (transparent, translucent, opaque).",
                "2. Separation Methods" to "Handpicking, sieving, sedimentation & decantation, filtration (insoluble solid from liquid), and evaporation (dissolved salt from water).",
                "3. Reversible vs Irreversible Changes" to "Melting ice or folding paper is reversible; burning paper or cooking food creates new substances and is irreversible."
            ),
            formulas = listOf(
                "Insoluble solid + liquid → Filtration",
                "Soluble solid + liquid → Evaporation / Distillation",
                "Physical change = Reversible | Chemical change = Usually Irreversible"
            ),
            diagram = """
                Sand + Salt + Water
                      |
                [Filtration] --> Residue: Sand
                      |
                 Salt Water
                      |
                [Evaporation] --> Salt Crystals
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Separating Salt and Sand",
                    problem = "How do you separate a mixture of dry sand and table salt?",
                    steps = listOf(
                        "Add water and stir: salt dissolves completely while sand remains insoluble.",
                        "Filter through filter paper: sand stays on the paper; saltwater passes through.",
                        "Heat the saltwater to evaporate water and recover solid salt."
                    ),
                    finalAnswer = "Dissolve → Filter (sand) → Evaporate (salt)"
                )
            ),
            ytQuery = "Class 6 Science Separation of Substances NCERT full chapter",
            ytVideoId = "kR9nJ2mW8Ls",
            quiz = listOf(
                mcq(
                    "q_c61_1",
                    "Which method separates dissolved common salt from seawater?",
                    listOf("Sieving", "Filtration", "Evaporation", "Winnowing"),
                    2,
                    listOf(
                        "Misconception: Sieving separates dry solids of different particle sizes.",
                        "Misconception: Dissolved salt passes right through filter paper.",
                        "Correct! Evaporation removes water vapor and leaves salt crystals behind.",
                        "Misconception: Winnowing uses wind to separate light husk from heavier grain."
                    ),
                    "2. Separation Methods",
                    "Atomic Structure"
                )
            )
        ),
        lesson(
            code = "B6.1",
            title = "Components of Food, Getting to Know Plants & Habitats",
            grade = AcademyGrade.CLASS_6,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Carbohydrates, proteins, fats, vitamins, deficiency diseases, plant parts (roots, leaves, transpiration), and adaptations.",
            concepts = listOf(
                "1. Balanced Diet & Nutrients" to "Carbohydrates and fats give energy; proteins build and repair body tissues; vitamins and minerals protect against diseases.",
                "2. Plant Structure & Photosynthesis" to "Taproots and fibrous roots anchor plants and absorb water. Leaves carry out photosynthesis and transpiration via stomata.",
                "3. Habitats & Adaptation" to "Desert camels store fat in humps and lose very little water; fish have streamlined bodies and gills for aquatic habitats."
            ),
            formulas = listOf(
                "Starch test: Iodine solution turns Blue-Black",
                "Protein test: Copper sulphate + Caustic soda turns Violet",
                "Photosynthesis: CO₂ + H₂O + Sunlight → Glucose + O₂"
            ),
            diagram = """
                Sunlight + CO₂ ---> [ LEAF (Chlorophyll) ] ---> Oxygen (O₂)
                                           ^
                                    Water via Stem
                                           ^
                                   [ ROOTS in Soil ]
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Testing a Potato Slice for Starch",
                    problem = "Two drops of dilute iodine are added to a raw potato slice. What happens and why?",
                    steps = listOf(
                        "Potato tubers store energy in the form of starch (a carbohydrate).",
                        "Iodine reacts with starch molecules to produce a deep blue-black color."
                    ),
                    finalAnswer = "Turns blue-black, confirming starch is present"
                )
            ),
            ytQuery = "Class 6 Science Components of Food Getting to Know Plants NCERT",
            ytVideoId = "vP7cX1rN4Qk",
            quiz = listOf(
                mcq(
                    "q_b61_1",
                    "Which nutrient group is primarily responsible for body building and tissue repair?",
                    listOf("Carbohydrates", "Proteins", "Roughage", "Water"),
                    1,
                    listOf(
                        "Misconception: Carbohydrates are primary energy-giving foods.",
                        "Correct! Proteins are body-building foods needed for growth and repair.",
                        "Misconception: Roughage (dietary fibre) helps digestion but doesn't build muscle.",
                        "Misconception: Water transports nutrients and regulates temperature."
                    ),
                    "1. Balanced Diet & Nutrients",
                    "Cell Biology"
                )
            )
        ),

        // -------------------- CLASS 7 (7TH STANDARD) --------------------
        lesson(
            code = "P7.1",
            title = "Heat Transfer, Light Reflection & Electric Current Effects",
            grade = AcademyGrade.CLASS_7,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Electricity",
            summary = "Conduction, convection, radiation, plane & spherical mirrors, electromagnets, and heating effect of electric current.",
            concepts = listOf(
                "1. Modes of Heat Transfer" to "Conduction occurs in solids, convection in liquids and gases (sea breeze & land breeze), and radiation requires no medium (Sun to Earth).",
                "2. Reflection & Mirrors" to "Plane mirrors form virtual, erect, same-size laterally inverted images. Concave mirrors can focus light; convex mirrors give wide rear-view fields.",
                "3. Heating & Magnetic Effects of Current" to "A current-carrying coil around iron acts as an electromagnet. Fuses melt when excess current flows to protect circuits."
            ),
            formulas = listOf(
                "Angle of incidence (i) = Angle of reflection (r)",
                "Normal human body temperature = 37 °C = 98.6 °F",
                "Heat flows spontaneously from Higher Temp → Lower Temp"
            ),
            diagram = """
                Incident Ray      Normal      Reflected Ray
                       \            |            /
                        \    i      |     r     /
                         \          |          /
                ======================================= Plane Mirror
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Why Sea Breeze Blows in the Daytime",
                    problem = "Explain why cool air blows from sea toward land during a sunny afternoon.",
                    steps = listOf(
                        "Land heats up faster than seawater during daytime.",
                        "Warm air above land rises, creating lower pressure.",
                        "Cooler air from above the sea moves inland to replace it (convection)."
                    ),
                    finalAnswer = "Daytime convection current creates a cool sea breeze"
                )
            ),
            ytQuery = "Class 7 Science Heat Light Electric Current NCERT",
            ytVideoId = "qT4wH8nL2Pm",
            quiz = listOf(
                mcq(
                    "q_p71_1",
                    "By which mode does heat from the Sun reach Earth through empty space?",
                    listOf("Conduction", "Convection", "Radiation", "Evaporation"),
                    2,
                    listOf(
                        "Misconception: Conduction requires direct particle-to-particle contact in matter.",
                        "Misconception: Convection requires a moving fluid (liquid or gas).",
                        "Correct! Radiation travels as electromagnetic waves without needing any medium.",
                        "Misconception: Evaporation is a liquid-to-gas phase change."
                    ),
                    "1. Modes of Heat Transfer",
                    "Forces & Motion"
                )
            )
        ),
        lesson(
            code = "C7.1",
            title = "Acids, Bases, Salts & Physical vs Chemical Changes",
            grade = AcademyGrade.CLASS_7,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Organic Chemistry",
            summary = "Natural indicators (litmus, turmeric, china rose), neutralisation reactions, rusting of iron, and crystallisation.",
            concepts = listOf(
                "1. Acids & Bases" to "Acids taste sour and turn blue litmus RED (e.g., lemon juice, vinegar). Bases feel soapy and turn red litmus BLUE (e.g., baking soda, soap).",
                "2. Neutralisation" to "Acid + Base → Salt + Water + Heat. Used in antacids (milk of magnesia neutralises excess stomach HCl) and soil treatment.",
                "3. Preventing Rusting" to "Rusting of iron needs BOTH oxygen and water (moisture). Painting, greasing, or galvanisation (zinc coating) blocks them."
            ),
            formulas = listOf(
                "Acid + Base → Salt + Water + Heat",
                "HCl + NaOH → NaCl + H₂O",
                "Fe + O₂ + H₂O → Fe₂O₃·xH₂O (Rust)"
            ),
            diagram = """
                Blue Litmus --[Acid]--> RED
                Red Litmus  --[Base]--> BLUE
                Acid + Base ----------> Salt + Water (Neutral)
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Treating an Ant Bite",
                    problem = "Why does rubbing moist baking soda soothe a painful ant sting?",
                    steps = listOf(
                        "An ant injects formic acid into the skin.",
                        "Baking soda (sodium hydrogen carbonate) is a mild base.",
                        "The base neutralises the formic acid, relieving irritation."
                    ),
                    finalAnswer = "Neutralisation of formic acid by mild base"
                )
            ),
            ytQuery = "Class 7 Science Acids Bases and Salts NCERT",
            ytVideoId = "nK2mW7pX9Rq",
            quiz = listOf(
                mcq(
                    "q_c71_1",
                    "What colour does a basic soap solution turn red litmus paper?",
                    listOf("Remains red", "Turns blue", "Turns colourless", "Turns black"),
                    1,
                    listOf(
                        "Misconception: Acids keep red litmus red; bases change it.",
                        "Correct! Bases turn red litmus paper blue (remember: Base = Blue).",
                        "Misconception: Phenolphthalein is colourless in acid, not litmus.",
                        "Misconception: Litmus only shifts between red and blue."
                    ),
                    "1. Acids & Bases",
                    "Organic Chemistry"
                )
            )
        ),

        // -------------------- CLASS 8 (8TH STANDARD) --------------------
        lesson(
            code = "C8.1",
            title = "Metals, Non-Metals, Combustion & Flame Zones",
            grade = AcademyGrade.CLASS_8,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Atomic Structure",
            summary = "Malleability, ductility, displacement reactions, ignition temperature, fire control, and luminous vs non-luminous flame zones.",
            concepts = listOf(
                "1. Metals vs Non-Metals" to "Metals are malleable, ductile, sonorous, and good conductors, forming basic oxides. Non-metals are brittle and form acidic oxides.",
                "2. Reactivity & Displacement" to "A more reactive metal displaces a less reactive metal from its salt solution: Zn + CuSO₄ → ZnSO₄ + Cu.",
                "3. Combustion & Flame Zones" to "Combustion needs fuel, oxygen, and ignition temperature. The outermost blue zone of a candle flame has complete combustion and is the hottest."
            ),
            formulas = listOf(
                "Metal + Acid → Salt + H₂ gas (burns with 'pop' sound)",
                "Zn + CuSO₄ (Blue) → ZnSO₄ (Colourless) + Cu (Reddish-brown)",
                "Calorific Value = Heat Produced (kJ) / Mass of Fuel (kg)"
            ),
            diagram = """
                   (  Blue Outer Zone  )  <-- Hottest (Complete Combustion)
                  ( Yellow Middle Zone  ) <-- Moderately Hot (Unburnt C)
                 (  Dark Inner Zone      )<-- Least Hot (Wax Vapours)
                         | |
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Calculating Calorific Value",
                    problem = "Burning 2.5 kg of a fuel produces 112,500 kJ of heat. Find its calorific value.",
                    steps = listOf(
                        "Calorific Value = Heat / Mass = 112,500 / 2.5.",
                        "112,500 ÷ 2.5 = 45,000 kJ/kg."
                    ),
                    finalAnswer = "45,000 kJ/kg"
                )
            ),
            ytQuery = "Class 8 Science Combustion and Flame Metals Non-Metals NCERT",
            ytVideoId = "sW9tK3vL6Bn",
            quiz = listOf(
                mcq(
                    "q_c81_1",
                    "Which zone of a candle flame do goldsmiths use to melt gold because it is the hottest?",
                    listOf("Innermost dark zone", "Middle luminous yellow zone", "Outermost non-luminous blue zone", "Wax base"),
                    2,
                    listOf(
                        "Misconception: The dark inner zone contains unburnt wax vapour and is coolest.",
                        "Misconception: The yellow zone has partial combustion.",
                        "Correct! Complete combustion occurs in the outermost blue zone, making it the hottest.",
                        "Misconception: Wax at the wick base is just melting."
                    ),
                    "3. Combustion & Flame Zones",
                    "Atomic Structure"
                )
            )
        ),
        lesson(
            code = "B8.1",
            title = "Microorganisms, Cell Organelles & Crop Production",
            grade = AcademyGrade.CLASS_8,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Bacteria, fungi, protozoa, viruses, nitrogen fixation, pasteurisation, vaccination, and cell structure.",
            concepts = listOf(
                "1. Useful vs Harmful Microbes" to "Lactobacillus sets curd, Yeast ferments sugar to alcohol/CO₂, Rhizobium fixes atmospheric nitrogen in legume root nodules.",
                "2. Vaccination & Antibiotics" to "Antibiotics kill bacteria (not viruses). Vaccines train the immune system with weakened/dead microbes to build antibodies.",
                "3. Pasteurisation" to "Heating milk to about 70 °C for 15–30 seconds and suddenly chilling prevents microbial growth."
            ),
            formulas = listOf(
                "Fermentation: Sugar + Yeast → Alcohol + CO₂",
                "Nitrogen Cycle: Atmospheric N₂ --(Rhizobium)--> Soil Nitrates",
                "Pasteurisation: ~70 °C (15–30 s) → Rapid Cooling"
            ),
            diagram = """
                [Atmospheric N₂] --(Rhizobium / Lightning)--> [Soil Nitrates]
                       ^                                            |
                (Denitrifying bacteria)                     (Plants & Animals)
                       |                                            v
                [Nitrogenous Waste] <----------------------- [Decomposers]
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Why Yeast Makes Bread Dough Rise",
                    problem = "Why does dough mixed with yeast double in volume after two hours?",
                    steps = listOf(
                        "Yeast respires rapidly and converts sugars in dough into carbon dioxide gas.",
                        "CO₂ gas bubbles get trapped inside the stretchy dough matrix, making it puffy."
                    ),
                    finalAnswer = "Trapped CO₂ gas produced by yeast fermentation"
                )
            ),
            ytQuery = "Class 8 Science Microorganisms Friend and Foe NCERT",
            ytVideoId = "mD4zR8kY1Wq",
            quiz = listOf(
                mcq(
                    "q_b81_1",
                    "Which bacterium lives in root nodules of leguminous plants and fixes nitrogen?",
                    listOf("Lactobacillus", "Rhizobium", "Amoeba", "Penicillium"),
                    1,
                    listOf(
                        "Misconception: Lactobacillus converts milk into curd.",
                        "Correct! Rhizobium forms a symbiotic relationship with legumes to fix N₂.",
                        "Misconception: Amoeba is a single-celled protozoan.",
                        "Misconception: Penicillium is a fungus that produces penicillin."
                    ),
                    "1. Useful vs Harmful Microbes",
                    "Cell Biology"
                )
            )
        ),

        // -------------------- CLASS 9 (9TH STANDARD) --------------------
        lesson(
            code = "P9.1",
            title = "Motion, Newton's Laws, Gravitation & Work-Energy",
            grade = AcademyGrade.CLASS_9,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Forces & Motion",
            summary = "Equations of uniformly accelerated motion, momentum conservation, universal gravitation, kinetic & potential energy.",
            concepts = listOf(
                "1. Equations of Motion" to "For constant acceleration a: v = u + at, s = ut + ½at², and v² - u² = 2as.",
                "2. Newton's Second & Third Laws" to "Force F = ma = Δp/Δt. Momentum p = mv is conserved in isolated collisions.",
                "3. Universal Gravitation & Energy" to "F = G·m₁m₂/r². Kinetic Energy KE = ½mv², Potential Energy PE = mgh, and total mechanical energy is conserved."
            ),
            formulas = listOf(
                "v = u + at | s = ut + ½at² | v² = u² + 2as",
                "F = ma | Momentum p = mv",
                "KE = ½mv² | PE = mgh | Power P = W / t"
            ),
            diagram = """
                Velocity (v)
                  |       /
                v |-----/ |  Slope = acceleration (a)
                  |    /  |  Area under graph = displacement (s)
                u |---/   |
                  +-------+---> Time (t)
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Stopping Distance of a Car",
                    problem = "A car moving at 20 m/s brakes uniformly at -4 m/s². How far does it travel before stopping?",
                    steps = listOf(
                        "Given u = 20 m/s, v = 0 m/s, a = -4 m/s².",
                        "Use v² - u² = 2as → 0 - 400 = 2(-4)s.",
                        "s = 400 / 8 = 50 m."
                    ),
                    finalAnswer = "50 m"
                )
            ),
            ytQuery = "Class 9 Physics Motion Laws of Motion Work Energy NCERT",
            ytVideoId = "rT5xL9cM2Va",
            quiz = listOf(
                mcq(
                    "q_p91_1",
                    "If the velocity of a moving body is doubled, its kinetic energy becomes:",
                    listOf("Half", "Double", "Four times", "Unchanged"),
                    2,
                    listOf(
                        "Misconception: Higher speed increases kinetic energy, not decreases it.",
                        "Misconception: KE depends on v², not linearly on v.",
                        "Correct! Since KE = ½mv², replacing v by 2v multiplies KE by 2² = 4.",
                        "Misconception: Speed directly changes kinetic energy."
                    ),
                    "3. Universal Gravitation & Energy",
                    "Forces & Motion"
                )
            )
        ),
        lesson(
            code = "B9.1",
            title = "The Fundamental Unit of Life & Plant/Animal Tissues",
            grade = AcademyGrade.CLASS_9,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Osmosis, plasma membrane, mitochondria, lysosomes, meristematic vs permanent plant tissues, and epithelial/connective/nervous tissues.",
            concepts = listOf(
                "1. Osmosis & Tonicity" to "In a hypotonic solution a cell swells; in a hypertonic solution it shrinks; in an isotonic solution there is no net water movement.",
                "2. Key Cell Organelles" to "Mitochondria synthesize ATP (powerhouse); Ribosomes make proteins; Lysosomes digest waste; Chloroplasts perform photosynthesis.",
                "3. Plant & Animal Tissues" to "Xylem transports water upward; Phloem transports food both ways. Neurons transmit rapid electrical impulses."
            ),
            formulas = listOf(
                "Mitochondria → ATP Energy | Ribosomes → Protein Synthesis",
                "Xylem → Water & Minerals | Phloem → Food (Translocation)",
                "Hypotonic → Cell Swells | Hypertonic → Cell Shrinks"
            ),
            diagram = """
                [Cell Wall (Plants)] -> [Plasma Membrane]
                  |-- Nucleus (DNA control)
                  |-- Mitochondria (ATP)
                  |-- Endoplasmic Reticulum + Ribosomes (Proteins)
                  |-- Golgi Apparatus (Packaging)
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Why Raisins Swell in Plain Water",
                    problem = "Dried raisins placed in pure water swell up overnight. Which process explains this?",
                    steps = listOf(
                        "Pure water outside has a higher water concentration than inside the sugary raisin (hypotonic medium).",
                        "Water enters across the semi-permeable membrane by endosmosis."
                    ),
                    finalAnswer = "Endosmosis (water moves into the hypotonic raisin cells)"
                )
            ),
            ytQuery = "Class 9 Biology Fundamental Unit of Life Tissues NCERT",
            ytVideoId = "cN8pW4xK7Jh",
            quiz = listOf(
                mcq(
                    "q_b91_1",
                    "Which plant vascular tissue transports food manufactured in leaves to all parts of the plant?",
                    listOf("Xylem", "Phloem", "Parenchyma", "Sclerenchyma"),
                    1,
                    listOf(
                        "Misconception: Xylem carries water and dissolved minerals from roots upward.",
                        "Correct! Phloem carries food (sucrose) from leaves to other parts (translocation).",
                        "Misconception: Parenchyma stores food and performs photosynthesis.",
                        "Misconception: Sclerenchyma provides rigid mechanical strength."
                    ),
                    "3. Plant & Animal Tissues",
                    "Cell Biology"
                )
            )
        ),

        // -------------------- CLASS 10 / SSLC (10TH STANDARD) --------------------
        lesson(
            code = "M10.2",
            title = "Trigonometry, Arithmetic Progressions & Coordinate Geometry",
            grade = AcademyGrade.CLASS_10,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Trigonometry",
            summary = "Trigonometric ratios & identities, heights and distances, AP nth term & sum, distance and section formulas for SSLC/Board exams.",
            concepts = listOf(
                "1. Core Trigonometric Identities" to "sin²θ + cos²θ = 1, 1 + tan²θ = sec²θ, and 1 + cot²θ = cosec²θ for acute angles.",
                "2. Arithmetic Progressions (AP)" to "Each term differs by a constant common difference d: aₙ = a + (n - 1)d and Sₙ = (n/2)[2a + (n - 1)d].",
                "3. Coordinate Geometry" to "Distance between (x₁, y₁) and (x₂, y₂) is √[(x₂ - x₁)² + (y₂ - y₁)²]."
            ),
            formulas = listOf(
                "sin²θ + cos²θ = 1 | tan θ = sin θ / cos θ",
                "AP: aₙ = a + (n - 1)d | Sₙ = (n/2)(a + l)",
                "Distance = √[(x₂ - x₁)² + (y₂ - y₁)²]"
            ),
            diagram = """
                      /|
                   h / | Opposite (sin θ = Opp / Hyp)
                    /  |
                   /θ__|
                   Adjacent (cos θ = Adj / Hyp)
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "10th Term of an Arithmetic Progression",
                    problem = "Find the 10th term of the AP: 5, 9, 13, 17, ...",
                    steps = listOf(
                        "First term a = 5, common difference d = 9 - 5 = 4.",
                        "a₁₀ = a + (10 - 1)d = 5 + 9(4) = 5 + 36 = 41."
                    ),
                    finalAnswer = "41"
                )
            ),
            ytQuery = "Class 10 Maths Trigonometry Arithmetic Progression NCERT SSLC",
            ytVideoId = "bT6qV3mK9Np",
            quiz = listOf(
                mcq(
                    "q_m102_1",
                    "What is the exact value of sin²(35°) + cos²(35°)?",
                    listOf("0", "1/2", "1", "2"),
                    2,
                    listOf(
                        "Misconception: Squares of sine and cosine sum to 1, never 0.",
                        "Misconception: Value does not depend on the angle θ.",
                        "Correct! By the fundamental identity sin²θ + cos²θ = 1 for every angle θ.",
                        "Misconception: Maximum value of the sum is always 1."
                    ),
                    "1. Core Trigonometric Identities",
                    "Trigonometry"
                )
            )
        ),
        lesson(
            code = "C10.1",
            title = "Chemical Reactions, Acids-Bases-Salts & Carbon Compounds",
            grade = AcademyGrade.CLASS_10,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Organic Chemistry",
            summary = "Balancing equations, redox reactions, pH scale, chlor-alkali process, homologous series, ethanol, and ethanoic acid.",
            concepts = listOf(
                "1. Types of Reactions & Redox" to "Combination, decomposition, displacement, double displacement, and redox (oxidation = gain of O / loss of e⁻; reduction = loss of O / gain of e⁻).",
                "2. pH Scale (0 to 14)" to "pH < 7 is acidic (high H⁺), pH = 7 is neutral, pH > 7 is basic (high OH⁻). Tooth decay begins below pH 5.5.",
                "3. Carbon's Catenation & Homologous Series" to "Carbon forms 4 strong covalent bonds. Alkanes CₙH₂ₙ₊₂, Alkenes CₙH₂ₙ, Alkynes CₙH₂ₙ₋₂ differ by -CH₂- (14 u)."
            ),
            formulas = listOf(
                "Alkanes: CₙH₂ₙ₊₂ | Alkenes: CₙH₂ₙ | Alkynes: CₙH₂ₙ₋₂",
                "Esterification: CH₃COOH + C₂H₅OH ⇌ CH₃COOC₂H₅ + H₂O",
                "Plaster of Paris: CaSO₄·½H₂O + 1½H₂O → CaSO₄·2H₂O (Gypsum)"
            ),
            diagram = """
                pH:  0 ---- 3 ---- 6 --[7]-- 8 ---- 11 ---- 14
                    Strong Acid  Weak  Neutral  Weak   Strong Base
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Identifying Alkane vs Alkene",
                    problem = "Classify C₄H₈ and C₄H₁₀ into alkane or alkene.",
                    steps = listOf(
                        "For n = 4: Alkanes follow CₙH₂ₙ₊₂ → C₄H₁₀ (Butane).",
                        "Alkenes follow CₙH₂ₙ → C₄H₈ (Butene)."
                    ),
                    finalAnswer = "C₄H₁₀ = Alkane (Butane), C₄H₈ = Alkene (Butene)"
                )
            ),
            ytQuery = "Class 10 Chemistry Chemical Reactions Carbon and its Compounds NCERT",
            ytVideoId = "hP9kL2mV5Qs",
            quiz = listOf(
                mcq(
                    "q_c101_1",
                    "A solution turns pH paper dark blue and has pH 11. It is a:",
                    listOf("Strong acid", "Neutral salt", "Basic solution", "Pure water"),
                    2,
                    listOf(
                        "Misconception: Strong acids have pH 0–2 (red/orange).",
                        "Misconception: Neutral solutions have pH = 7.",
                        "Correct! Any aqueous solution with pH > 7 is basic (alkaline).",
                        "Misconception: Pure water has pH = 7."
                    ),
                    "2. pH Scale (0 to 14)",
                    "Organic Chemistry"
                )
            )
        ),

        // -------------------- PU 1 / CLASS 11 (1ST PUC) --------------------
        lesson(
            code = "P-PU1.2",
            title = "Thermodynamics, Rotational Motion & Simple Harmonic Motion",
            grade = AcademyGrade.PU_1,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Forces & Motion",
            summary = "First & Second Laws of Thermodynamics, Carnot efficiency, moment of inertia, torque, and SHM time period.",
            concepts = listOf(
                "1. First Law of Thermodynamics" to "ΔQ = ΔU + ΔW. In an isothermal ideal gas process ΔU = 0; in an adiabatic process ΔQ = 0.",
                "2. Rotational Dynamics" to "Torque τ = Iα, Angular momentum L = Iω (conserved when external torque is zero), Rotational KE = ½Iω².",
                "3. Simple Harmonic Motion (SHM)" to "Restoring acceleration a = -ω²x. Spring period T = 2π√(m/k); simple pendulum T = 2π√(l/g)."
            ),
            formulas = listOf(
                "ΔQ = ΔU + PΔV | Carnot Efficiency η = 1 - (T₂ / T₁)",
                "τ = Iα | L = Iω | KE_rot = ½Iω²",
                "SHM: a = -ω²x | T_pendulum = 2π√(l/g)"
            ),
            diagram = """
                Hot Reservoir (T₁)
                       | Q₁
                [ Heat Engine ] ---> Work W = Q₁ - Q₂
                       | Q₂
                Cold Sink (T₂)        η = 1 - T₂/T₁
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Carnot Engine Efficiency",
                    problem = "Find the maximum efficiency of a Carnot engine operating between 600 K and 300 K.",
                    steps = listOf(
                        "η = 1 - (T₂ / T₁) = 1 - (300 / 600).",
                        "η = 1 - 0.5 = 0.5 = 50%."
                    ),
                    finalAnswer = "50%"
                )
            ),
            ytQuery = "Class 11 PU 1 Physics Thermodynamics Rotational Motion SHM",
            ytVideoId = "wR8nK4pQ2Lx",
            quiz = listOf(
                mcq(
                    "q_ppu12_1",
                    "In an isothermal expansion of an ideal gas, the change in internal energy (ΔU) is:",
                    listOf("Positive", "Negative", "Zero", "Equal to work done"),
                    2,
                    listOf(
                        "Misconception: Internal energy of an ideal gas depends only on temperature.",
                        "Misconception: Temperature stays constant in an isothermal process.",
                        "Correct! Constant temperature means ΔT = 0, so ΔU = nCᵥΔT = 0.",
                        "Misconception: ΔQ equals work done W when ΔU = 0."
                    ),
                    "1. First Law of Thermodynamics",
                    "Forces & Motion"
                )
            )
        ),
        lesson(
            code = "B-PU1.1",
            title = "Biomolecules, Cell Cycle (Mitosis/Meiosis) & Photosynthesis",
            grade = AcademyGrade.PU_1,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Enzymes, DNA/RNA building blocks, mitosis vs meiosis crossing-over, C3 Calvin cycle, C4 pathway, and ATP yield.",
            concepts = listOf(
                "1. Biomolecules & Enzymes" to "Proteins are chains of amino acids linked by peptide bonds. Enzymes lower activation energy without being consumed.",
                "2. Mitosis vs Meiosis" to "Mitosis produces 2 identical diploid (2n) daughter cells for growth. Meiosis produces 4 haploid (n) gametes with crossing-over in Prophase I.",
                "3. Photosynthesis (Light & Dark Reactions)" to "Light reaction in thylakoids generates ATP, NADPH, and O₂. Calvin cycle (C3) in stroma fixes CO₂ using RuBisCO."
            ),
            formulas = listOf(
                "Mitosis: 2n → 2 × (2n) | Meiosis: 2n → 4 × (n)",
                "Calvin Cycle: 6 CO₂ + 18 ATP + 12 NADPH → 1 Glucose",
                "Crossing-over occurs in Pachytene stage of Prophase I"
            ),
            diagram = """
                Thylakoid (Light Rxn): H₂O + Light --> O₂ + ATP + NADPH
                                                             |
                Stroma (Calvin Cycle):  CO₂ + ATP + NADPH --> Glucose
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Chromosome Number After Meiosis",
                    problem = "A diploid human germ cell has 46 chromosomes. How many chromosomes are in each gamete after meiosis?",
                    steps = listOf(
                        "Meiosis is reductional division: 2n → n.",
                        "46 ÷ 2 = 23 chromosomes per gamete."
                    ),
                    finalAnswer = "23 chromosomes (haploid, n)"
                )
            ),
            ytQuery = "Class 11 PU 1 Biology Cell Cycle Photosynthesis NCERT",
            ytVideoId = "fM3kP9wX6Yt",
            quiz = listOf(
                mcq(
                    "q_bpu11_1",
                    "Where in the chloroplast does the Calvin cycle (CO₂ fixation) take place?",
                    listOf("Thylakoid lumen", "Stroma", "Outer membrane", "Cristae"),
                    1,
                    listOf(
                        "Misconception: Light reactions and water splitting happen at the thylakoid membrane.",
                        "Correct! Enzymatic CO₂ fixation (Calvin cycle) occurs in the chloroplast stroma.",
                        "Misconception: Outer membrane is permeable and not the site of carbon fixation.",
                        "Misconception: Cristae are inside mitochondria, not chloroplasts."
                    ),
                    "3. Photosynthesis (Light & Dark Reactions)",
                    "Cell Biology"
                )
            )
        ),

        // -------------------- PU 2 / CLASS 12 (2ND PUC) --------------------
        lesson(
            code = "M-PU2.2",
            title = "Matrices, Determinants, Vectors & 3D Geometry",
            grade = AcademyGrade.PU_2,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Algebra",
            summary = "Matrix multiplication, inverse via adjoint, solving linear systems AX = B, dot & cross products, and shortest distance between skew lines.",
            concepts = listOf(
                "1. Matrices & Inverse" to "A square matrix A is invertible iff |A| ≠ 0, with A⁻¹ = (1/|A|)·adj(A). Used to solve AX = B as X = A⁻¹B.",
                "2. Vector Dot & Cross Products" to "a·b = |a||b|cosθ (zero if perpendicular). |a × b| = |a||b|sinθ gives the area of the parallelogram spanned by a and b.",
                "3. 3D Lines & Direction Cosines" to "Direction cosines satisfy l² + m² + n² = 1. Line equation: r = a + λb."
            ),
            formulas = listOf(
                "A⁻¹ = adj(A) / |A| (when |A| ≠ 0)",
                "a · b = a₁b₁ + a₂b₂ + a₃b₃ = |a||b| cos θ",
                "l² + m² + n² = 1"
            ),
            diagram = """
                | a   b |
                | c   d |   =>  det(A) = ad - bc
                Inverse A⁻¹ = (1 / (ad - bc)) × |  d  -b |
                                                | -c   a |
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Finding Determinant of a 2×2 Matrix",
                    problem = "Evaluate the determinant of A = [[5, 3], [2, 4]].",
                    steps = listOf(
                        "|A| = (5 × 4) - (3 × 2).",
                        "|A| = 20 - 6 = 14 (invertible since 14 ≠ 0)."
                    ),
                    finalAnswer = "|A| = 14"
                )
            ),
            ytQuery = "Class 12 PU 2 Maths Matrices Determinants Vectors 3D NCERT",
            ytVideoId = "zL7pQ2mV4Kr",
            quiz = listOf(
                mcq(
                    "q_mpu22_1",
                    "A square matrix A has an inverse A⁻¹ if and only if:",
                    listOf("|A| = 0", "|A| ≠ 0", "A is symmetric", "All entries are positive"),
                    1,
                    listOf(
                        "Misconception: When |A| = 0 the matrix is singular and has no inverse.",
                        "Correct! Non-zero determinant (|A| ≠ 0) guarantees A⁻¹ = adj(A)/|A| exists.",
                        "Misconception: Non-symmetric matrices can also be invertible.",
                        "Misconception: Entries can be negative or zero as long as |A| ≠ 0."
                    ),
                    "1. Matrices & Inverse",
                    "Algebra"
                )
            )
        ),
        lesson(
            code = "P-PU2.2",
            title = "Magnetism, EMI, Ray/Wave Optics & Modern Physics",
            grade = AcademyGrade.PU_2,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Electricity",
            summary = "Lorentz force, Faraday's & Lenz's laws, AC impedance, Young's double-slit interference, photoelectric effect, and Bohr atom.",
            concepts = listOf(
                "1. Electromagnetic Induction (EMI)" to "Faraday's law: induced emf ε = -dΦ/dt. Lenz's law ensures induced current opposes the flux change (energy conservation).",
                "2. Wave Optics (YDSE)" to "Fringe width β = λD/d. Constructive interference occurs when path difference = nλ; destructive at (n + ½)λ.",
                "3. Photoelectric Effect & de Broglie" to "Einstein's equation: K_max = hν - φ₀. Matter wavelength λ = h / p = h / (mv)."
            ),
            formulas = listOf(
                "ε = -dΦ_B / dt | F = q(v × B)",
                "YDSE Fringe Width: β = λD / d",
                "Photoelectric: K_max = hν - φ₀ | λ = h / p"
            ),
            diagram = """
                Photon (hν) ---> [ Metal Surface (φ₀) ] ---> Photoelectron (K_max)
                                  K_max = hν - φ₀
            """.trimIndent(),
            examples = listOf(
                WorkedExample(
                    title = "Maximum Kinetic Energy of Photoelectrons",
                    problem = "Light of photon energy 4.5 eV strikes a metal of work function 2.1 eV. Find K_max.",
                    steps = listOf(
                        "Use Einstein's photoelectric equation: K_max = hν - φ₀.",
                        "K_max = 4.5 eV - 2.1 eV = 2.4 eV."
                    ),
                    finalAnswer = "2.4 eV"
                )
            ),
            ytQuery = "Class 12 PU 2 Physics EMI Wave Optics Photoelectric Effect NCERT",
            ytVideoId = "kM9vR3pT8Ws",
            quiz = listOf(
                mcq(
                    "q_ppu22_1",
                    "In Young's Double Slit Experiment, if slit separation d is halved, fringe width β becomes:",
                    listOf("Half", "Double", "Four times", "Unchanged"),
                    1,
                    listOf(
                        "Misconception: β is inversely proportional to d.",
                        "Correct! Since β = λD/d, halving d doubles the fringe width β.",
                        "Misconception: d appears to the first power, not squared.",
                        "Misconception: Slit spacing directly controls fringe separation."
                    ),
                    "2. Wave Optics (YDSE)",
                    "Electricity"
                )
            )
        )
    )

    private fun lesson(
        code: String,
        title: String,
        grade: AcademyGrade,
        subject: ScienceMathSubject,
        topicTag: String,
        summary: String,
        concepts: List<Pair<String, String>>,
        formulas: List<String>,
        diagram: String,
        examples: List<WorkedExample>,
        ytQuery: String,
        ytVideoId: String,
        quiz: List<DiagnosticMcqQuestion>
    ): AcademyChapter = AcademyChapter(
        code = code,
        title = title,
        grade = grade,
        tier = grade.tier,
        subject = subject,
        topicTag = topicTag,
        summary = summary,
        coreConcepts = concepts,
        formulaSheet = formulas,
        diagramSchematic = diagram,
        workedExamples = examples,
        youtubeLessons = listOf(
            YouTubeLessonRef(
                title = "${grade.label}: $title (Full Concept Lecture)",
                channelHint = "Curated YouTube Classroom",
                durationLabel = "18 min",
                searchQuery = ytQuery,
                embedVideoId = ytVideoId
            ),
            YouTubeLessonRef(
                title = "Solved Numericals & Board Practice — $title",
                channelHint = "YouTube Problem Solving",
                durationLabel = "14 min",
                searchQuery = "${grade.label} $title solved examples",
                embedVideoId = ytVideoId
            )
        ),
        diagnosticQuiz = ensureFiveQuestionQuiz(
            code = code,
            title = title,
            topicTag = topicTag,
            concepts = concepts,
            formulas = formulas,
            examples = examples,
            seedQuiz = quiz
        )
    )

    private fun ensureFiveQuestionQuiz(
        code: String,
        title: String,
        topicTag: String,
        concepts: List<Pair<String, String>>,
        formulas: List<String>,
        examples: List<WorkedExample>,
        seedQuiz: List<DiagnosticMcqQuestion>
    ): List<DiagnosticMcqQuestion> {
        val result = seedQuiz.toMutableList()
        val slug = code.lowercase().replace(Regex("[^a-z0-9]"), "")

        // Concept-based diagnostic questions derived directly from each lesson's core concepts
        concepts.forEachIndexed { idx, (heading, explanation) ->
            if (result.size >= 5) return@forEachIndexed
            val cleanHeading = heading.replace(Regex("^\\d+\\.\\s*"), "")
            val otherConcepts = concepts.filterIndexed { i, _ -> i != idx }.map { it.second }
            val distractorA = otherConcepts.getOrNull(0)
                ?: "It applies only when temperature and mass are both zero."
            val distractorB = otherConcepts.getOrNull(1)
                ?: "It states that the result never changes regardless of the inputs."
            val distractorC = "None of the above — $cleanHeading has no relationship to $title."
            val correctIdx = idx % 3
            val rawOptions = mutableListOf(distractorA, distractorB, distractorC)
            rawOptions.add(correctIdx, explanation)
            val diagnostics = rawOptions.mapIndexed { optIdx, _ ->
                if (optIdx == correctIdx) {
                    "Correct! That accurately summarizes $cleanHeading."
                } else {
                    "Misconception: Re-read '$heading' in $title to separate this rule from other concepts."
                }
            }
            result += mcq(
                id = "q_${slug}_concept_${idx + 1}",
                prompt = "In '$title', which statement accurately describes $cleanHeading?",
                options = rawOptions,
                correctIndex = correctIdx,
                diagnostics = diagnostics,
                fixSection = heading,
                topicTag = topicTag
            )
        }

        // Formula-sheet recall question if still under 5
        if (result.size < 5 && formulas.isNotEmpty()) {
            val primaryFormula = formulas.first()
            val correctIdx = 1
            val options = listOf(
                "No fixed rule exists for $topicTag in this chapter",
                primaryFormula,
                "Values always halve whenever any variable increases",
                "Only qualitative guesses apply without formulas"
            )
            result += mcq(
                id = "q_${slug}_formula_1",
                prompt = "Which key relation from the '$title' formula sheet is correct?",
                options = options,
                correctIndex = correctIdx,
                diagnostics = listOf(
                    "Misconception: This chapter has an exact quantitative/structural relationship.",
                    "Correct! Memorizing '$primaryFormula' helps solve board and entrance questions fast.",
                    "Misconception: Check the actual proportionality in the formula sheet.",
                    "Misconception: Exact relationships are essential for solving chapter numericals."
                ),
                fixSection = concepts.firstOrNull()?.first ?: title,
                topicTag = topicTag
            )
        }

        // Worked-example application question if still under 5
        if (result.size < 5 && examples.isNotEmpty()) {
            val ex = examples.first()
            val correctIdx = 2
            val options = listOf(
                "Zero / No effect occurs",
                "Cannot be determined from the given information",
                ex.finalAnswer,
                "Opposite of the textbook law"
            )
            result += mcq(
                id = "q_${slug}_example_1",
                prompt = "Application Check (${ex.title}): ${ex.problem}",
                options = options,
                correctIndex = correctIdx,
                diagnostics = listOf(
                    "Misconception: Work through the step-by-step example carefully; the result is non-trivial.",
                    "Misconception: All required values and principles are provided in the problem.",
                    "Correct! ${ex.steps.lastOrNull() ?: ex.finalAnswer}",
                    "Misconception: Apply the core principle shown in the worked example."
                ),
                fixSection = concepts.lastOrNull()?.first ?: title,
                topicTag = topicTag
            )
        }

        return result.take(5)
    }

    private fun mcq(
        id: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        diagnostics: List<String>,
        fixSection: String,
        topicTag: String
    ) = DiagnosticMcqQuestion(
        id = id,
        prompt = prompt,
        options = options,
        correctIndex = correctIndex,
        optionDiagnostics = diagnostics,
        fixSectionTitle = fixSection,
        topicTag = topicTag
    )
}
