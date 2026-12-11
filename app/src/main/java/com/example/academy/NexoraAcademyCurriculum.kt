package com.example.academy

import kotlin.math.min

object NexoraAcademyCurriculum {

    val TOPIC_LADDERS: List<String> = listOf(
        "All Topics",
        "Algebra",
        "Geometry",
        "Forces & Motion",
        "Electricity",
        "Organic Chemistry",
        "Atomic Structure",
        "Cell Biology",
        "Calculus"
    )

    val CHAPTERS: List<AcademyChapter> = listOf(
        // ==================== TIER 1: MIDDLE SCHOOL (CLASSES 6, 7 & 8) ====================
        buildChapter(
            code = "M6.1",
            title = "Whole Numbers, Integers & Number Line",
            grade = AcademyGrade.CLASS_6,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Algebra",
            summary = "Master number line operations, signed integers, additive inverses, and properties of arithmetic.",
            concepts = listOf(
                "1. Directed Numbers & Zero" to "Integers extend whole numbers to negative values. Moving right adds; moving left subtracts. Zero is neither positive nor negative.",
                "2. Sign Rules for Addition" to "Same signs add magnitudes and keep the common sign. Opposite signs subtract magnitudes and keep the larger magnitude's sign.",
                "3. Distributive Law" to "a × (b + c) = a×b + a×c lets you break hard mental multiplications into easy chunks."
            ),
            formulas = listOf(
                "Additive Inverse: a + (-a) = 0",
                "Subtraction Rule: a - (-b) = a + b",
                "Distributive Property: a(b + c) = ab + ac",
                "Absolute Value: |-x| = x for x ≥ 0"
            ),
            diagram = "  ◄─── (-4) ── (-3) ── (-2) ── (-1) ── [0] ── (+1) ── (+2) ── (+3) ── (+4) ───►\n         Left = Smaller / Subtract                 Right = Larger / Add",
            examples = listOf(
                WorkedExample(
                    title = "Subtracting a Negative Integer",
                    problem = "Evaluate: (-12) - (-19)",
                    steps = listOf(
                        "Rewrite subtracting a negative as addition: -(-19) = +19",
                        "Now compute -12 + 19 (opposite signs → subtract 19 - 12 = 7)",
                        "Since 19 > 12 and 19 is positive, the answer is +7."
                    ),
                    finalAnswer = "+7"
                ),
                WorkedExample(
                    title = "Fast Mental Multiplication",
                    problem = "Calculate 27 × 102 using distributive law",
                    steps = listOf(
                        "Split 102 into (100 + 2)",
                        "Apply distributive law: 27 × 100 + 27 × 2 = 2700 + 54"
                    ),
                    finalAnswer = "2754"
                )
            ),
            ytQuery = "Class 6 Integers and Number Line full chapter concept lecture",
            ytVideoId = "dQw4w9WgXcQ",
            quiz = listOf(
                mcq(
                    "q_m6_1", "What is the value of (-8) - (-5)?",
                    listOf("-13", "-3", "+3", "+13"), 1,
                    listOf(
                        "Misconception: You treated -(-5) as -5 instead of +5. Subtracting a negative moves RIGHT on the number line.",
                        "Correct! -8 - (-5) = -8 + 5 = -3.",
                        "Misconception: You subtracted 8 - 5 = 3 but kept the wrong sign; |-8| > |5| so the sign stays negative.",
                        "Misconception: You added 8 + 5 and flipped both signs. Keep -8 unchanged."
                    ), "2. Sign Rules for Addition", "Algebra"
                ),
                mcq(
                    "q_m6_2", "Which integer is greater: -15 or -4?",
                    listOf("-15", "-4", "They are equal", "Cannot compare negative numbers"), 1,
                    listOf(
                        "Misconception: Ignoring the minus sign makes 15 look bigger, but -15 is further LEFT on the number line.",
                        "Correct! -4 lies to the right of -15 on the number line, so -4 > -15.",
                        "Misconception: Different positions on the number line cannot be equal.",
                        "Misconception: All real integers are ordered along the number line."
                    ), "1. Directed Numbers & Zero", "Algebra"
                ),
                mcq(
                    "q_m6_3", "Using distributive property, 14 × (10 + 3) equals:",
                    listOf("140 + 3", "140 + 42", "14 + 30", "140 × 42"), 1,
                    listOf(
                        "Misconception: You forgot to multiply 14 by the second term (3).",
                        "Correct! 14×10 + 14×3 = 140 + 42 = 182.",
                        "Misconception: Multiplication distributes over both terms inside the bracket.",
                        "Misconception: Distributive law keeps the '+' sign between products, not '×'."
                    ), "3. Distributive Law", "Algebra"
                ),
                mcq(
                    "q_m6_4", "What is the additive inverse of -23?",
                    listOf("-23", "0", "+23", "1/23"), 2,
                    listOf(
                        "Misconception: Adding -23 + (-23) gives -46, not 0.",
                        "Misconception: 0 is the additive identity, not the inverse of -23.",
                        "Correct! -23 + (+23) = 0.",
                        "Misconception: 1/23 is the multiplicative reciprocal, not additive inverse."
                    ), "1. Directed Numbers & Zero", "Algebra"
                ),
                mcq(
                    "q_m6_5", "Starting at -2 on a number line and moving 7 units right lands on:",
                    listOf("-9", "-5", "+5", "+9"), 2,
                    listOf(
                        "Misconception: Moving RIGHT adds (+7); moving left would give -9.",
                        "Misconception: You kept the negative sign even though +7 outweighs -2.",
                        "Correct! -2 + 7 = +5.",
                        "Misconception: You added 2 + 7 without accounting for the negative start."
                    ), "1. Directed Numbers & Zero", "Algebra"
                )
            )
        ),
        buildChapter(
            code = "P6.1",
            title = "Motion, Measurement & Simple Circuits",
            grade = AcademyGrade.CLASS_6,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Electricity",
            summary = "Understand SI units, rectilinear/circular motion, and how a closed electric circuit lights a bulb.",
            concepts = listOf(
                "1. SI Units of Length" to "1 km = 1000 m, 1 m = 100 cm, 1 cm = 10 mm. Always avoid parallax error by placing your eye directly above the scale mark.",
                "2. Closed vs Open Circuit" to "Electric current flows from positive (+) to negative (-) terminal only through a complete conducting loop.",
                "3. Conductors & Insulators" to "Metals like copper and aluminum conduct electricity; rubber, plastic, and dry wood insulate and protect us."
            ),
            formulas = listOf(
                "1 km = 1000 m = 100,000 cm",
                "Average Speed = Total Distance / Total Time",
                "Closed Switch = Continuous Path → Bulb Glows"
            ),
            diagram = "   (+) [ Cell ] (-) ─── [ Switch (Closed) ] ─── ( ☀ Bulb ) ───┐\n    └──────────────────────── Copper Wire ──────────────────────┘",
            examples = listOf(
                WorkedExample(
                    title = "Converting Distance Units",
                    problem = "A school bus travels 4.25 km. Express this distance in meters.",
                    steps = listOf("Use 1 km = 1000 m", "Multiply 4.25 × 1000 = 4250 m"),
                    finalAnswer = "4250 m"
                )
            ),
            ytQuery = "Class 6 Electricity and Circuits Physics full explanation",
            ytVideoId = "mc979OhitAg",
            quiz = listOf(
                mcq(
                    "q_p6_1", "Why does a bulb NOT glow when the switch is open?",
                    listOf("Cell runs out instantly", "Air gap breaks the conducting path", "Wires become insulators", "Bulb filament melts"), 1,
                    listOf(
                        "Misconception: An open switch actually preserves cell charge because no current flows.",
                        "Correct! Air is an insulator, so an open switch breaks the closed loop.",
                        "Misconception: Copper wire remains a conductor whether switched on or off.",
                        "Misconception: A filament only melts on excessive current, not an open switch."
                    ), "2. Closed vs Open Circuit", "Electricity"
                ),
                mcq(
                    "q_p6_2", "Which material is a good electrical conductor?",
                    listOf("Dry cotton thread", "Rubber glove", "Copper wire", "Plastic scale"), 2,
                    listOf(
                        "Misconception: Dry cotton has no free electrons and acts as an insulator.",
                        "Misconception: Electricians wear rubber gloves specifically because rubber blocks current.",
                        "Correct! Copper has free electrons and conducts electric current easily.",
                        "Misconception: Plastic is an insulator used to coat wires safely."
                    ), "3. Conductors & Insulators", "Electricity"
                ),
                mcq(
                    "q_p6_3", "How many centimeters are in 3.5 meters?",
                    listOf("35 cm", "350 cm", "3500 cm", "0.35 cm"), 1,
                    listOf(
                        "Misconception: You multiplied by 10 instead of 100 (1 m = 100 cm).",
                        "Correct! 3.5 × 100 = 350 cm.",
                        "Misconception: 1000 converts meters to millimeters, not centimeters.",
                        "Misconception: Converting a larger unit (m) to smaller (cm) increases the number."
                    ), "1. SI Units of Length", "Electricity"
                ),
                mcq(
                    "q_p6_4", "Motion of a ceiling fan blade around its axle is an example of:",
                    listOf("Rectilinear motion", "Circular / Rotational motion", "Random motion", "Static equilibrium"), 1,
                    listOf(
                        "Misconception: Rectilinear motion is along a straight line.",
                        "Correct! Each point on the blade traces a circle around the fixed axle.",
                        "Misconception: Fan blades follow a repeating circular path, not random paths.",
                        "Misconception: A spinning fan is in motion, not static."
                    ), "1. SI Units of Length", "Forces & Motion"
                ),
                mcq(
                    "q_p6_5", "To avoid parallax error while reading a ruler, your eye must be:",
                    listOf("Tilted to the left", "Directly vertically above the mark", "As far away as possible", "Tilted to the right"), 1,
                    listOf(
                        "Misconception: Viewing from the left shifts the apparent reading higher.",
                        "Correct! Viewing perpendicularly directly above eliminates parallax shift.",
                        "Misconception: Distance doesn't fix an angled line of sight.",
                        "Misconception: Viewing from the right shifts the apparent reading lower."
                    ), "1. SI Units of Length", "Forces & Motion"
                )
            )
        ),
        buildChapter(
            code = "M7.1",
            title = "Simple Linear Equations & Triangles",
            grade = AcademyGrade.CLASS_7,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Geometry",
            summary = "Solve one-variable equations by balancing both sides and master triangle angle-sum and exterior angle theorems.",
            concepts = listOf(
                "1. Transposition & Balance" to "Whatever operation you apply to the LHS of an equation must be applied to the RHS to preserve equality.",
                "2. Angle Sum of a Triangle" to "The sum of the three interior angles of any Euclidean triangle is always 180°.",
                "3. Exterior Angle Property" to "An exterior angle of a triangle equals the sum of its two interior opposite angles."
            ),
            formulas = listOf(
                "ax + b = c  ⇒  x = (c - b) / a",
                "∠A + ∠B + ∠C = 180°",
                "Exterior ∠ = Sum of 2 Interior Opposite Angles",
                "Triangle Inequality: a + b > c"
            ),
            diagram = "           A (50°)\n          / \\\n         /   \\\n   B (60°)───C (70°) ──► Exterior ∠ = 50° + 60° = 110°",
            examples = listOf(
                WorkedExample(
                    title = "Solving a Linear Equation",
                    problem = "Solve: 3x - 7 = 14",
                    steps = listOf("Add 7 to both sides: 3x = 21", "Divide both sides by 3: x = 7"),
                    finalAnswer = "x = 7"
                )
            ),
            ytQuery = "Class 7 Triangle and its Properties Maths lecture",
            ytVideoId = "mLeNaZcy-hE",
            quiz = listOf(
                mcq(
                    "q_m7_1", "Solve for x: 4x + 5 = 29",
                    listOf("x = 8.5", "x = 6", "x = 7", "x = 24"), 1,
                    listOf(
                        "Misconception: You added 5 to 29 instead of subtracting 5 when transposing across '='.",
                        "Correct! 4x = 29 - 5 = 24, so x = 24 / 4 = 6.",
                        "Misconception: Check 4(7)+5 = 33 ≠ 29.",
                        "Misconception: 24 is the value of 4x; don't forget to divide by 4."
                    ), "1. Transposition & Balance", "Algebra"
                ),
                mcq(
                    "q_m7_2", "Two angles of a triangle are 45° and 75°. Find the third angle.",
                    listOf("50°", "60°", "70°", "120°"), 1,
                    listOf(
                        "Misconception: 45 + 75 = 120; 180 - 120 is 60°, not 50°.",
                        "Correct! 180° - (45° + 75°) = 60°.",
                        "Misconception: Adding 70° gives 190°, exceeding 180°.",
                        "Misconception: 120° is the sum of the first two angles, not the remaining angle."
                    ), "2. Angle Sum of a Triangle", "Geometry"
                ),
                mcq(
                    "q_m7_3", "Can sides of lengths 3 cm, 4 cm, and 8 cm form a triangle?",
                    listOf("Yes, scalene triangle", "No, because 3 + 4 < 8", "Yes, obtuse triangle", "Only if right-angled"), 1,
                    listOf(
                        "Misconception: Always test Triangle Inequality before classifying sides.",
                        "Correct! The sum of any two sides must exceed the third: 3 + 4 = 7 < 8.",
                        "Misconception: Even an obtuse triangle must satisfy a + b > c.",
                        "Misconception: Right triangles also obey a + b > c."
                    ), "2. Angle Sum of a Triangle", "Geometry"
                ),
                mcq(
                    "q_m7_4", "If two interior opposite angles are 40° and 65°, the exterior angle is:",
                    listOf("75°", "105°", "115°", "25°"), 1,
                    listOf(
                        "Misconception: 75° is the third interior angle (180 - 105), not the exterior angle.",
                        "Correct! Exterior angle = 40° + 65° = 105°.",
                        "Misconception: Re-check addition: 40 + 65 = 105.",
                        "Misconception: Exterior angle is the SUM, not difference, of interior opposite angles."
                    ), "3. Exterior Angle Property", "Geometry"
                ),
                mcq(
                    "q_m7_5", "In an isosceles triangle with vertex angle 40°, each base angle equals:",
                    listOf("40°", "70°", "140°", "50°"), 1,
                    listOf(
                        "Misconception: Only the two base angles are equal; 40+40+40 = 120° ≠ 180°.",
                        "Correct! (180° - 40°) / 2 = 70°.",
                        "Misconception: 140° is the sum of BOTH base angles; divide by 2.",
                        "Misconception: 40 + 50 + 50 = 140° ≠ 180°."
                    ), "2. Angle Sum of a Triangle", "Geometry"
                )
            )
        ),
        buildChapter(
            code = "B7.1",
            title = "Nutrition, Respiration & Cell Structure",
            grade = AcademyGrade.CLASS_7,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Explore photosynthesis in chloroplasts, cellular respiration in mitochondria, and essential cell organelles.",
            concepts = listOf(
                "1. Photosynthesis Equation" to "Green plants convert CO₂ and water into glucose and O₂ using sunlight trapped by chlorophyll inside chloroplasts.",
                "2. Aerobic vs Anaerobic Respiration" to "Aerobic respiration breaks down glucose with O₂ to release high ATP energy; anaerobic respiration in muscles forms lactic acid.",
                "3. Core Cell Organelles" to "Nucleus controls genetics, Mitochondria generate ATP, Vacuoles store sap, and Plant Cells have a rigid cellulose cell wall."
            ),
            formulas = listOf(
                "6CO₂ + 6H₂O + Sunlight → C₆H₁₂O₆ + 6O₂",
                "Aerobic: Glucose + O₂ → CO₂ + H₂O + High Energy (ATP)",
                "Plant Cell = Cell Wall + Chloroplast + Large Vacuole"
            ),
            diagram = "  ┌──────────── Plant Cell ────────────┐\n  │ [Cell Wall]  (Nucleus)  (Chloroplast)│\n  │ [Large Vacuole]   (Mitochondria=ATP)│\n  └────────────────────────────────────┘",
            examples = listOf(
                WorkedExample(
                    title = "Identifying Plant vs Animal Cell",
                    problem = "A cell under a microscope shows a rigid outer wall and green plastids. Identify it.",
                    steps = listOf("Check rigid cellulose outer boundary → Cell Wall", "Check green plastids → Chloroplasts", "Both features belong uniquely to plant cells."),
                    finalAnswer = "Plant Cell"
                )
            ),
            ytQuery = "Class 7 Nutrition in Plants and Cell Structure Biology lecture",
            ytVideoId = "URUJD5NEXC8",
            quiz = listOf(
                mcq(
                    "q_b7_1", "Which organelle is known as the powerhouse of the cell?",
                    listOf("Nucleus", "Mitochondria", "Ribosome", "Golgi body"), 1,
                    listOf(
                        "Misconception: The nucleus is the control center holding DNA, not the ATP powerhouse.",
                        "Correct! Mitochondria perform aerobic respiration to release ATP energy.",
                        "Misconception: Ribosomes synthesize proteins.",
                        "Misconception: Golgi bodies package and transport proteins."
                    ), "3. Core Cell Organelles", "Cell Biology"
                ),
                mcq(
                    "q_b7_2", "Which gas is released during photosynthesis?",
                    listOf("Carbon dioxide", "Oxygen", "Nitrogen", "Methane"), 1,
                    listOf(
                        "Misconception: CO₂ is absorbed as a reactant during photosynthesis, not released.",
                        "Correct! Water splitting in sunlight releases O₂ gas.",
                        "Misconception: Plants do not produce nitrogen gas in photosynthesis.",
                        "Misconception: Methane is not produced by photosynthesis."
                    ), "1. Photosynthesis Equation", "Cell Biology"
                ),
                mcq(
                    "q_b7_3", "Strenuous exercise causes muscle cramps due to buildup of:",
                    listOf("Glucose", "Lactic acid", "Chlorophyll", "Starch"), 1,
                    listOf(
                        "Misconception: Glucose is consumed during exercise, not accumulated as a cramp toxin.",
                        "Correct! Temporary oxygen shortage triggers anaerobic respiration forming lactic acid.",
                        "Misconception: Chlorophyll is a plant pigment.",
                        "Misconception: Starch is a plant storage carbohydrate."
                    ), "2. Aerobic vs Anaerobic Respiration", "Cell Biology"
                ),
                mcq(
                    "q_b7_4", "Which structure is present in plant cells but absent in animal cells?",
                    listOf("Cell membrane", "Cytoplasm", "Cellulose cell wall", "Nucleus"), 2,
                    listOf(
                        "Misconception: Both plant and animal cells have a plasma/cell membrane.",
                        "Misconception: Cytoplasm is present in all living cells.",
                        "Correct! Plant cells have an extra rigid cellulose cell wall.",
                        "Misconception: Both eukaryotic plant and animal cells contain a nucleus."
                    ), "3. Core Cell Organelles", "Cell Biology"
                ),
                mcq(
                    "q_b7_5", "Tiny pores on leaves for gas exchange are called:",
                    listOf("Villi", "Stomata", "Alveoli", "Nephrons"), 1,
                    listOf(
                        "Misconception: Villi absorb nutrients in the human small intestine.",
                        "Correct! Stomata surrounded by guard cells regulate CO₂/O₂ and transpiration.",
                        "Misconception: Alveoli are air sacs in human lungs.",
                        "Misconception: Nephrons are filtration units in kidneys."
                    ), "1. Photosynthesis Equation", "Cell Biology"
                )
            )
        ),
        buildChapter(
            code = "M8.1",
            title = "Algebraic Identities & Factorisation",
            grade = AcademyGrade.CLASS_8,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Algebra",
            summary = "Master the four core algebraic identities, splitting the middle term, and fast numerical expansion.",
            concepts = listOf(
                "1. Square of a Binomial" to "(a + b)² always includes the middle cross-term 2ab. Never write (a + b)² = a² + b²!",
                "2. Difference of Squares" to "a² - b² factors cleanly into (a - b)(a + b), making expressions like 99² - 1² effortless.",
                "3. Factorisation by Grouping" to "Extract the highest common factor (HCF) first, then check standard identities or split the middle term."
            ),
            formulas = listOf(
                "(a + b)² = a² + 2ab + b²",
                "(a - b)² = a² - 2ab + b²",
                "a² - b² = (a - b)(a + b)",
                "(x + a)(x + b) = x² + (a + b)x + ab"
            ),
            diagram = "  ┌──────────┬─────┐\n  │    a²    │ ab  │ a     Area = (a + b)²\n  ├──────────┼─────┤            = a² + 2ab + b²\n  │    ab    │ b²  │ b\n  └──────────┴─────┘\n       a        b",
            examples = listOf(
                WorkedExample(
                    title = "Expanding (2x + 3y)²",
                    problem = "Expand (2x + 3y)² using standard identity.",
                    steps = listOf(
                        "Identify a = 2x and b = 3y",
                        "Compute a² = 4x², 2ab = 2(2x)(3y) = 12xy, b² = 9y²"
                    ),
                    finalAnswer = "4x² + 12xy + 9y²"
                ),
                WorkedExample(
                    title = "Factorising Difference of Squares",
                    problem = "Factorise 49p² - 36",
                    steps = listOf("Write as (7p)² - 6²", "Apply a² - b² = (a - b)(a + b)"),
                    finalAnswer = "(7p - 6)(7p + 6)"
                )
            ),
            ytQuery = "Class 8 Algebraic Expressions and Identities full lecture",
            ytVideoId = "ZBalWWHYFJQ",
            quiz = listOf(
                mcq(
                    "q_m8_1", "Expand (x + 5)²:",
                    listOf("x² + 25", "x² + 10x + 25", "x² + 5x + 25", "2x + 10"), 1,
                    listOf(
                        "Misconception: Classic trap! You dropped the middle cross-term 2ab = 2(x)(5) = 10x.",
                        "Correct! (x + 5)² = x² + 2(x)(5) + 5² = x² + 10x + 25.",
                        "Misconception: Remember the factor of 2 in 2ab; it's 10x, not 5x.",
                        "Misconception: Squaring multiplies the expression by itself, not by 2."
                    ), "1. Square of a Binomial", "Algebra"
                ),
                mcq(
                    "q_m8_2", "Evaluate 103² - 97² mentally using identities:",
                    listOf("600", "1200", "36", "200"), 1,
                    listOf(
                        "Misconception: 103 + 97 = 200 and 103 - 97 = 6; multiply 200 × 6 = 1200.",
                        "Correct! (103 - 97)(103 + 97) = 6 × 200 = 1200.",
                        "Misconception: 36 is (103 - 97)², NOT 103² - 97².",
                        "Misconception: 200 is only the sum factor (a + b); multiply by (a - b) = 6."
                    ), "2. Difference of Squares", "Algebra"
                ),
                mcq(
                    "q_m8_3", "Factorise x² - 9x + 20:",
                    listOf("(x - 4)(x - 5)", "(x + 4)(x + 5)", "(x - 2)(x - 10)", "(x - 4)(x + 5)"), 0,
                    listOf(
                        "Correct! (-4) + (-5) = -9 and (-4)(-5) = +20.",
                        "Misconception: Both signs positive would give +9x instead of -9x.",
                        "Misconception: -2 + (-10) = -12, not -9.",
                        "Misconception: (-4)(+5) = -20, not +20."
                    ), "3. Factorisation by Grouping", "Algebra"
                ),
                mcq(
                    "q_m8_4", "Expand (3a - 2b)²:",
                    listOf("9a² - 4b²", "9a² - 12ab + 4b²", "9a² - 6ab - 4b²", "3a² - 12ab + 2b²"), 1,
                    listOf(
                        "Misconception: You confused (a - b)² with a² - b² and omitted -2ab.",
                        "Correct! (3a)² - 2(3a)(2b) + (2b)² = 9a² - 12ab + 4b².",
                        "Misconception: (-2b)² is ALWAYS positive (+4b²), and 2ab is 12ab.",
                        "Misconception: Remember to square the coefficients 3² = 9 and 2² = 4."
                    ), "1. Square of a Binomial", "Algebra"
                ),
                mcq(
                    "q_m8_5", "What is the HCF of 12x²y and 18xy²?",
                    listOf("6xy", "36x²y²", "6x²y²", "3xy"), 0,
                    listOf(
                        "Correct! HCF(12,18)=6 and lowest powers are x¹ and y¹ → 6xy.",
                        "Misconception: 36x²y² is the LCM, not the HCF.",
                        "Misconception: Use the MINIMUM exponent of each variable for HCF.",
                        "Misconception: 3 divides both, but 6 is the HIGHEST common factor."
                    ), "3. Factorisation by Grouping", "Algebra"
                )
            )
        ),
        buildChapter(
            code = "P8.1",
            title = "Force, Pressure & Friction",
            grade = AcademyGrade.CLASS_8,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Forces & Motion",
            summary = "Relate force, contact area, and pressure (P = F/A), fluid pressure, and static vs sliding friction.",
            concepts = listOf(
                "1. Pressure = Force / Area" to "For the same force, shrinking contact area increases pressure sharply (sharp knives, nails); enlarging area reduces pressure (wide school bag straps).",
                "2. Atmospheric & Liquid Pressure" to "Liquid pressure increases with depth and acts equally in all directions at the same depth.",
                "3. Friction Hierarchy" to "Static friction > Sliding friction > Rolling friction. Ball bearings replace sliding with rolling to slash friction."
            ),
            formulas = listOf(
                "Pressure: P = F / A   (SI unit: Pascal, 1 Pa = 1 N/m²)",
                "Net Force (same direction) = F₁ + F₂",
                "Net Force (opposite direction) = |F₁ - F₂|",
                "f_static > f_sliding > f_rolling"
            ),
            diagram = "       Force F (N) ↓\n     ┌───────────────┐\n     │ Contact Area A │  ⇒  Smaller A = Higher Pressure P\n     └───────────────┘",
            examples = listOf(
                WorkedExample(
                    title = "Calculating Pressure",
                    problem = "A force of 300 N acts on an area of 0.5 m². Find the pressure.",
                    steps = listOf("Use P = F / A", "P = 300 / 0.5 = 600 Pa"),
                    finalAnswer = "600 Pa"
                )
            ),
            ytQuery = "Class 8 Force and Pressure Physics concept video",
            ytVideoId = "kKKM8Y-u7ds",
            quiz = listOf(
                mcq(
                    "q_p8_1", "Why do school bags have wide straps?",
                    listOf("To increase total weight", "To increase contact area and lower pressure on shoulders", "To increase friction", "To reduce gravitational force"), 1,
                    listOf(
                        "Misconception: Strap width doesn't aim to increase weight.",
                        "Correct! Since P = F/A, larger area A lowers pressure P for the same weight.",
                        "Misconception: Comfort comes from lower pressure, not higher friction.",
                        "Misconception: Gravity on the bag depends only on its mass."
                    ), "1. Pressure = Force / Area", "Forces & Motion"
                ),
                mcq(
                    "q_p8_2", "A force of 120 N acts over 4 m². What is the pressure?",
                    listOf("480 Pa", "30 Pa", "124 Pa", "0.033 Pa"), 1,
                    listOf(
                        "Misconception: You multiplied F × A instead of dividing F / A.",
                        "Correct! P = 120 / 4 = 30 Pa.",
                        "Misconception: Force and area cannot be added.",
                        "Misconception: You inverted the formula as A / F."
                    ), "1. Pressure = Force / Area", "Forces & Motion"
                ),
                mcq(
                    "q_p8_3", "Which friction is generally the SMALLEST for the same load?",
                    listOf("Static friction", "Sliding friction", "Rolling friction", "All are identical"), 2,
                    listOf(
                        "Misconception: Static friction is the largest because surface interlocks are settled.",
                        "Misconception: Sliding friction is smaller than static, but still larger than rolling.",
                        "Correct! Rolling friction is smallest—that is why suitcases have wheels.",
                        "Misconception: Friction depends strongly on rolling vs sliding contact."
                    ), "3. Friction Hierarchy", "Forces & Motion"
                ),
                mcq(
                    "q_p8_4", "At the bottom of a water tank, liquid pressure is:",
                    listOf("Zero", "Minimum", "Maximum", "Independent of depth"), 2,
                    listOf(
                        "Misconception: The entire water column presses down on the bottom.",
                        "Misconception: Pressure is minimum near the top surface.",
                        "Correct! Liquid pressure grows proportionally with depth h.",
                        "Misconception: Deeper points bear more fluid weight above them."
                    ), "2. Atmospheric & Liquid Pressure", "Forces & Motion"
                ),
                mcq(
                    "q_p8_5", "Two teams pull a rope in opposite directions with 250 N and 190 N. Net force is:",
                    listOf("440 N", "60 N toward the 250 N team", "0 N", "190 N"), 1,
                    listOf(
                        "Misconception: Opposite forces subtract; same-direction forces add.",
                        "Correct! 250 - 190 = 60 N in the direction of the stronger pull.",
                        "Misconception: Net force is zero only when opposite pulls are equal.",
                        "Misconception: Always take the difference of opposing forces."
                    ), "1. Pressure = Force / Area", "Forces & Motion"
                )
            )
        ),

        // ==================== TIER 2: HIGH SCHOOL / SSLC CORE (CLASSES 9 & 10) ====================
        buildChapter(
            code = "M9.1",
            title = "Polynomials, Remainder Theorem & Lines",
            grade = AcademyGrade.CLASS_9,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Algebra",
            summary = "Understand degree, zeroes of a polynomial, Remainder & Factor Theorems, and angle theorems on parallel lines.",
            concepts = listOf(
                "1. Zeroes of a Polynomial" to "A real number c is a zero of p(x) if p(c) = 0. A polynomial of degree n has at most n real zeroes.",
                "2. Remainder & Factor Theorem" to "Dividing p(x) by (x - a) leaves remainder p(a). Thus (x - a) is a factor iff p(a) = 0.",
                "3. Parallel Lines & Transversal" to "Corresponding angles and alternate interior angles are equal; co-interior angles sum to 180°."
            ),
            formulas = listOf(
                "Remainder when p(x) ÷ (x - a) is p(a)",
                "(x - a) is a factor of p(x) ⇔ p(a) = 0",
                "a³ + b³ = (a + b)(a² - ab + b²)",
                "a³ - b³ = (a - b)(a² + ab + b²)"
            ),
            diagram = "  p(x) ÷ (x - a)  ──►  Plug x = a  ──►  p(a) = 0 ?  YES → Factor!  NO → Remainder",
            examples = listOf(
                WorkedExample(
                    title = "Applying Remainder Theorem",
                    problem = "Find the remainder when p(x) = x³ - 3x² + 4x - 5 is divided by (x - 2).",
                    steps = listOf("Set x - 2 = 0 ⇒ x = 2", "Compute p(2) = 8 - 12 + 8 - 5 = -1"),
                    finalAnswer = "Remainder = -1"
                )
            ),
            ytQuery = "Class 9 Polynomials Remainder and Factor Theorem lecture",
            ytVideoId = "J5K8q8e5n5s",
            quiz = listOf(
                mcq(
                    "q_m9_1", "Find the remainder when p(x) = x² - 5x + 6 is divided by (x - 4):",
                    listOf("0", "2", "-2", "42"), 1,
                    listOf(
                        "Misconception: 2 and 3 are zeroes, not 4. Plug x = 4 carefully.",
                        "Correct! p(4) = 16 - 20 + 6 = 2.",
                        "Misconception: Watch the sign: 16 - 20 = -4, then -4 + 6 = +2.",
                        "Misconception: You substituted x = -4 instead of x = +4."
                    ), "2. Remainder & Factor Theorem", "Algebra"
                ),
                mcq(
                    "q_m9_2", "What is the zero of the linear polynomial p(x) = 3x + 9?",
                    listOf("+3", "-3", "0", "-9"), 1,
                    listOf(
                        "Misconception: Setting 3x + 9 = 0 gives 3x = -9, so x is negative.",
                        "Correct! 3(-3) + 9 = 0.",
                        "Misconception: p(0) = 9 ≠ 0.",
                        "Misconception: Don't forget to divide -9 by the coefficient 3."
                    ), "1. Zeroes of a Polynomial", "Algebra"
                ),
                mcq(
                    "q_m9_3", "If (x - 1) is a factor of 2x² + kx + 3, then k equals:",
                    listOf("5", "-5", "1", "-1"), 1,
                    listOf(
                        "Misconception: You solved 2 + k + 3 = 0 without flipping the sign of 5.",
                        "Correct! p(1) = 2(1) + k(1) + 3 = 0 ⇒ k = -5.",
                        "Misconception: Plug x = 1 into every term: 2 + k + 3 = 0.",
                        "Misconception: 2 + (-1) + 3 = 4 ≠ 0."
                    ), "2. Remainder & Factor Theorem", "Algebra"
                ),
                mcq(
                    "q_m9_4", "Co-interior angles on the same side of a transversal intersecting parallel lines sum to:",
                    listOf("90°", "180°", "360°", "They are always equal"), 1,
                    listOf(
                        "Misconception: 90° is complementary; co-interior angles are supplementary.",
                        "Correct! Co-interior angles are supplementary (sum = 180°).",
                        "Misconception: 360° is a full circle.",
                        "Misconception: They are equal only when the transversal is perpendicular (90° each)."
                    ), "3. Parallel Lines & Transversal", "Geometry"
                ),
                mcq(
                    "q_m9_5", "What is the degree of the non-zero constant polynomial p(x) = 7?",
                    listOf("7", "1", "0", "Undefined"), 2,
                    listOf(
                        "Misconception: 7 is the value/coefficient, not the exponent of x.",
                        "Misconception: Degree 1 corresponds to linear polynomials like 7x.",
                        "Correct! 7 = 7x⁰, so its degree is 0.",
                        "Misconception: Only the zero polynomial (0) has an undefined degree."
                    ), "1. Zeroes of a Polynomial", "Algebra"
                )
            )
        ),
        buildChapter(
            code = "C9.1",
            title = "Atoms, Molecules & Mole Concept",
            grade = AcademyGrade.CLASS_9,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Atomic Structure",
            summary = "Connect atomic mass, Avogadro's number, molar mass, and laws of chemical combination.",
            concepts = listOf(
                "1. Law of Conservation of Mass" to "Total mass of reactants equals total mass of products in any closed chemical reaction.",
                "2. The Mole & Avogadro Constant" to "1 mole of any substance contains exactly 6.022 × 10²³ particles and weighs its molar mass in grams.",
                "3. Chemical Formulae" to "Crisscross valencies of cation and anion to write neutral ionic formulas (e.g., Al³⁺ and O²⁻ → Al₂O₃)."
            ),
            formulas = listOf(
                "n (moles) = Given Mass (m) / Molar Mass (M)",
                "Number of Particles N = n × N_A  (N_A = 6.022 × 10²³)",
                "Molar Mass of H₂O = 2(1) + 16 = 18 g/mol",
                "Molar Mass of CO₂ = 12 + 2(16) = 44 g/mol"
            ),
            diagram = "  Mass (g)  ──[ ÷ Molar Mass ]──►  Moles (n)  ──[ × 6.022×10²³ ]──►  Particles (N)",
            examples = listOf(
                WorkedExample(
                    title = "Calculating Moles of Water",
                    problem = "How many moles are present in 54 g of water (H₂O)?",
                    steps = listOf("Molar mass of H₂O = 18 g/mol", "n = m / M = 54 / 18 = 3 moles"),
                    finalAnswer = "3 moles"
                )
            ),
            ytQuery = "Class 9 Atoms and Molecules Mole Concept Chemistry lecture",
            ytVideoId = "wI56mHUDpgQ",
            quiz = listOf(
                mcq(
                    "q_c9_1", "How many moles are in 88 g of CO₂ (C=12, O=16)?",
                    listOf("1 mole", "2 moles", "4 moles", "0.5 moles"), 1,
                    listOf(
                        "Misconception: 1 mole of CO₂ weighs 44 g, so 88 g is double that.",
                        "Correct! Molar mass = 12 + 32 = 44 g/mol ⇒ 88 / 44 = 2 moles.",
                        "Misconception: Did you divide by 22? Remember CO₂ has TWO oxygen atoms (12+32=44).",
                        "Misconception: You inverted M/m instead of computing m/M."
                    ), "2. The Mole & Avogadro Constant", "Atomic Structure"
                ),
                mcq(
                    "q_c9_2", "Write the correct chemical formula for Aluminum Oxide (Al³⁺, O²⁻):",
                    listOf("AlO", "Al₂O₃", "Al₃O₂", "AlO₂"), 1,
                    listOf(
                        "Misconception: Charges +3 and -2 do not balance in a 1:1 ratio.",
                        "Correct! Crisscrossing valencies gives 2 Al³⁺ (+6) and 3 O²⁻ (-6) → Al₂O₃.",
                        "Misconception: You kept the valencies on the same element instead of crisscrossing them.",
                        "Misconception: AlO₂ has net charge -1, not neutral."
                    ), "3. Chemical Formulae", "Atomic Structure"
                ),
                mcq(
                    "q_c9_3", "1 mole of oxygen atoms contains how many atoms?",
                    listOf("16 atoms", "6.022 × 10²³ atoms", "32 atoms", "6.022 × 10²² atoms"), 1,
                    listOf(
                        "Misconception: 16 g is the molar MASS, not the number of atoms.",
                        "Correct! By definition, 1 mole always equals Avogadro's number 6.022 × 10²³.",
                        "Misconception: 32 g is the molar mass of O₂ molecules.",
                        "Misconception: Watch the exponent: it is 10²³, not 10²²."
                    ), "2. The Mole & Avogadro Constant", "Atomic Structure"
                ),
                mcq(
                    "q_c9_4", "In a closed flask, 10 g of reactant A reacts fully with 15 g of B. Total product mass is:",
                    listOf("5 g", "25 g", "150 g", "12.5 g"), 1,
                    listOf(
                        "Misconception: Mass is conserved (added), never subtracted.",
                        "Correct! Law of Conservation of Mass: 10 g + 15 g = 25 g.",
                        "Misconception: Masses add rather than multiply.",
                        "Misconception: Do not average reactant masses."
                    ), "1. Law of Conservation of Mass", "Atomic Structure"
                ),
                mcq(
                    "q_c9_5", "What is the molar mass of Calcium Carbonate (CaCO₃: Ca=40, C=12, O=16)?",
                    listOf("68 g/mol", "100 g/mol", "84 g/mol", "112 g/mol"), 1,
                    listOf(
                        "Misconception: You counted only ONE oxygen atom instead of three (3 × 16 = 48).",
                        "Correct! 40 + 12 + 3(16) = 100 g/mol.",
                        "Misconception: You counted only two oxygen atoms.",
                        "Misconception: Re-check addition: 40 + 12 + 48 = 100."
                    ), "2. The Mole & Avogadro Constant", "Atomic Structure"
                )
            )
        ),
        buildChapter(
            code = "M10.1",
            title = "Quadratic Equations & Nature of Roots",
            grade = AcademyGrade.CLASS_10,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Algebra",
            summary = "Solve ax² + bx + c = 0 by factorisation and quadratic formula, and classify roots with discriminant D = b² - 4ac.",
            concepts = listOf(
                "1. Standard Form & Quadratic Formula" to "Every quadratic ax² + bx + c = 0 (a ≠ 0) has roots x = [-b ± √(b² - 4ac)] / 2a.",
                "2. Discriminant Diagnostics" to "D > 0 gives two distinct real roots; D = 0 gives two equal real roots; D < 0 means no real roots.",
                "3. Sum & Product of Roots" to "Without even solving for α and β, α + β = -b/a and αβ = c/a."
            ),
            formulas = listOf(
                "x = (-b ± √(b² - 4ac)) / (2a)",
                "Discriminant: D = b² - 4ac",
                "Sum of roots: α + β = -b/a",
                "Product of roots: α·β = c/a"
            ),
            diagram = "  D = b² - 4ac ──┬──► D > 0 : Parabola crosses X-axis twice (2 distinct roots)\n                 ├──► D = 0 : Touches X-axis at 1 vertex (equal roots)\n                 └──► D < 0 : Never touches X-axis (complex roots)",
            examples = listOf(
                WorkedExample(
                    title = "Finding Roots via Quadratic Formula",
                    problem = "Solve 2x² - 7x + 3 = 0",
                    steps = listOf(
                        "a = 2, b = -7, c = 3",
                        "D = (-7)² - 4(2)(3) = 49 - 24 = 25 ⇒ √D = 5",
                        "x = (7 ± 5) / 4 ⇒ x = 3 or x = 1/2"
                    ),
                    finalAnswer = "x = 3, 1/2"
                )
            ),
            ytQuery = "Class 10 Quadratic Equations full lecture board exam",
            ytVideoId = "IlNAJl36-10",
            quiz = listOf(
                mcq(
                    "q_m10_1", "Find the discriminant D of 3x² - 6x + 3 = 0 and nature of roots:",
                    listOf("D = 0; two equal real roots", "D = 72; two distinct real roots", "D = -36; no real roots", "D = 36; two distinct roots"), 0,
                    listOf(
                        "Correct! D = (-6)² - 4(3)(3) = 36 - 36 = 0 → equal real roots.",
                        "Misconception: You added +4ac instead of subtracting -4ac.",
                        "Misconception: (-6)² is +36, NEVER -36.",
                        "Misconception: You forgot to subtract 4ac = 36."
                    ), "2. Discriminant Diagnostics", "Algebra"
                ),
                mcq(
                    "q_m10_2", "For 2x² - 5x + 6 = 0, what is the sum of its roots?",
                    listOf("-5/2", "+5/2", "3", "-3"), 1,
                    listOf(
                        "Misconception: Formula is -b/a. Since b = -5, -(-5)/2 = +5/2!",
                        "Correct! α + β = -(-5)/2 = +5/2.",
                        "Misconception: 6/2 = 3 is the PRODUCT of roots (c/a), not the sum.",
                        "Misconception: Watch both the formula (-b/a) and sign."
                    ), "3. Sum & Product of Roots", "Algebra"
                ),
                mcq(
                    "q_m10_3", "If x² + kx + 9 = 0 has equal real roots, positive k equals:",
                    listOf("3", "6", "9", "36"), 1,
                    listOf(
                        "Misconception: You forgot the factor of 4 inside D = b² - 4ac.",
                        "Correct! k² - 4(1)(9) = 0 ⇒ k² = 36 ⇒ k = 6.",
                        "Misconception: √36 is 6, not 9.",
                        "Misconception: 36 is k²; take the square root to get k."
                    ), "2. Discriminant Diagnostics", "Algebra"
                ),
                mcq(
                    "q_m10_4", "Which equation has NO real roots?",
                    listOf("x² - 4 = 0", "x² + 4x + 4 = 0", "x² + 2x + 5 = 0", "x² - 5x + 6 = 0"), 2,
                    listOf(
                        "Misconception: x = ±2 are two real roots.",
                        "Misconception: (x + 2)² = 0 has equal real root x = -2.",
                        "Correct! D = 2² - 4(1)(5) = 4 - 20 = -16 < 0 → no real roots.",
                        "Misconception: (x - 2)(x - 3) = 0 has real roots 2 and 3."
                    ), "2. Discriminant Diagnostics", "Algebra"
                ),
                mcq(
                    "q_m10_5", "Solve x² - 3x - 10 = 0:",
                    listOf("x = 5, -2", "x = -5, 2", "x = 5, 2", "x = 10, -1"), 0,
                    listOf(
                        "Correct! (x - 5)(x + 2) = 0 ⇒ x = 5 or x = -2.",
                        "Misconception: Signs are inverted! Check sum: 5 + (-2) = +3 = -b/a.",
                        "Misconception: Product must be -10, so roots have opposite signs.",
                        "Misconception: 10 + (-1) = 9 ≠ 3."
                    ), "1. Standard Form & Quadratic Formula", "Algebra"
                )
            )
        ),
        buildChapter(
            code = "P10.2",
            title = "Electricity: Ohm's Law, Circuits & Power",
            grade = AcademyGrade.CLASS_10,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Electricity",
            summary = "Analyze series and parallel resistor networks, Ohm's law (V = IR), Joule heating, and commercial energy units (kWh).",
            concepts = listOf(
                "1. Ohm's Law & Resistance" to "At constant temperature, V = IR. Resistance R = ρL/A increases with wire length L and drops with cross-sectional area A.",
                "2. Series vs Parallel Networks" to "Series shares the SAME current (R_eq = R₁ + R₂). Parallel shares the SAME voltage (1/R_eq = 1/R₁ + 1/R₂), reducing total resistance.",
                "3. Electric Power & Heating" to "P = VI = I²R = V²/R. 1 kWh (1 unit) = 3.6 × 10⁶ Joules."
            ),
            formulas = listOf(
                "V = I · R   |   R = ρ · L / A",
                "Series: R_s = R₁ + R₂ + ...   |   Parallel: 1/R_p = 1/R₁ + 1/R₂",
                "Power: P = V·I = I²R = V²/R",
                "Joule Heat: H = I²Rt   |   1 kWh = 3.6 × 10⁶ J"
            ),
            diagram = "  Series:   ──[ R₁ ]──[ R₂ ]──► Same I, V splits\n  Parallel: ──┬──[ R₁ ]──┬──► Same V, I splits (R_p < smallest R)",
            examples = listOf(
                WorkedExample(
                    title = "Parallel Equivalent Resistance",
                    problem = "Two resistors 6 Ω and 3 Ω are connected in parallel across a 12 V battery. Find total current.",
                    steps = listOf(
                        "1/R_p = 1/6 + 1/3 = 3/6 = 1/2 ⇒ R_p = 2 Ω",
                        "I = V / R_p = 12 V / 2 Ω = 6 A"
                    ),
                    finalAnswer = "R_p = 2 Ω, I = 6 A"
                )
            ),
            ytQuery = "Class 10 Electricity Ohms Law Series Parallel full lecture",
            ytVideoId = "F_vLWkkOETI",
            quiz = listOf(
                mcq(
                    "q_p10_1", "Two 10 Ω resistors are connected in PARALLEL. Their equivalent resistance is:",
                    listOf("20 Ω", "5 Ω", "10 Ω", "0.2 Ω"), 1,
                    listOf(
                        "Misconception: 20 Ω is the SERIES sum. Parallel connection always lowers resistance.",
                        "Correct! 1/R_p = 1/10 + 1/10 = 2/10 ⇒ R_p = 5 Ω.",
                        "Misconception: Adding a second parallel path doubles conductance and halves resistance.",
                        "Misconception: 0.2 is 1/R_p! Remember to take the reciprocal at the end."
                    ), "2. Series vs Parallel Networks", "Electricity"
                ),
                mcq(
                    "q_p10_2", "If a wire's length is doubled while its cross-sectional area stays constant, its resistance:",
                    listOf("Halves", "Doubles", "Becomes 4×", "Stays unchanged"), 1,
                    listOf(
                        "Misconception: Resistance is directly proportional to length L (R = ρL/A), not inversely.",
                        "Correct! Doubling L with fixed A doubles R.",
                        "Misconception: 4× happens only when a wire is STRETCHED to double length (which also halves A).",
                        "Misconception: Longer wire means more electron collisions, increasing R."
                    ), "1. Ohm's Law & Resistance", "Electricity"
                ),
                mcq(
                    "q_p10_3", "A 220 V electric iron draws 5 A current. What is its power rating?",
                    listOf("44 W", "1100 W", "225 W", "550 W"), 1,
                    listOf(
                        "Misconception: 220 / 5 = 44 Ω is RESISTANCE, not power!",
                        "Correct! P = V × I = 220 × 5 = 1100 W (1.1 kW).",
                        "Misconception: Power multiplies V and I, never adds them.",
                        "Misconception: Re-check multiplication: 220 × 5 = 1100."
                    ), "3. Electric Power & Heating", "Electricity"
                ),
                mcq(
                    "q_p10_4", "Why are household appliances wired in parallel rather than series?",
                    listOf("Each gets full 220 V and independent switching", "To increase total circuit resistance", "To make all bulbs dim equally", "To use less copper wire"), 0,
                    listOf(
                        "Correct! Parallel circuits supply full rated voltage to every appliance independently.",
                        "Misconception: Parallel wiring actually decreases net resistance.",
                        "Misconception: Series wiring dims bulbs by splitting voltage.",
                        "Misconception: Parallel wiring ensures safety and independent control, not less wire."
                    ), "2. Series vs Parallel Networks", "Electricity"
                ),
                mcq(
                    "q_p10_5", "1 kilowatt-hour (1 commercial unit of electricity) equals:",
                    listOf("1000 J", "3.6 × 10⁶ J", "3600 J", "3.6 × 10³ J"), 1,
                    listOf(
                        "Misconception: 1000 W is power for 1 second, not 1 hour (3600 s).",
                        "Correct! 1000 W × 3600 s = 3,600,000 J = 3.6 × 10⁶ J.",
                        "Misconception: 3600 J is 1 Watt-hour, missing the 'kilo' (1000).",
                        "Misconception: Check zeros: 10³ × 3.6 × 10³ = 3.6 × 10⁶ J."
                    ), "3. Electric Power & Heating", "Electricity"
                )
            )
        ),
        buildChapter(
            code = "B10.1",
            title = "Life Processes, Genetics & Control",
            grade = AcademyGrade.CLASS_10,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Understand human circulation, reflex arcs, Mendelian monohybrid crosses (3:1 ratio), and DNA heredity.",
            concepts = listOf(
                "1. Double Circulation" to "Human hearts pump blood twice per cycle: pulmonary loop (heart ↔ lungs) and systemic loop (heart ↔ body) to keep oxygenated blood separate.",
                "2. Reflex Arc Pathway" to "Receptor → Sensory Neuron → Spinal Cord (Interneuron) → Motor Neuron → Effector muscle for millisecond safety responses.",
                "3. Mendel's Monohybrid Cross" to "Crossing two heterozygous tall pea plants (Tt × Tt) produces phenotypic ratio 3 Tall : 1 Short and genotypic ratio 1 TT : 2 Tt : 1 tt."
            ),
            formulas = listOf(
                "Monohybrid Phenotypic Ratio (F₂) = 3 : 1",
                "Monohybrid Genotypic Ratio (F₂) = 1 : 2 : 1 (TT : Tt : tt)",
                "Dihybrid Phenotypic Ratio (F₂) = 9 : 3 : 3 : 1"
            ),
            diagram = "  Punnett (Tt × Tt):   T    t\n                    T [TT] [Tt]  → 3 Tall : 1 Short\n                    t [Tt] [tt]",
            examples = listOf(
                WorkedExample(
                    title = "Predicting Offspring Ratio",
                    problem = "Cross a heterozygous tall plant (Tt) with a pure dwarf plant (tt). Find tall %.",
                    steps = listOf("Gametes: (T, t) × (t)", "Offspring: Tt, tt → 1 Tall : 1 Dwarf"),
                    finalAnswer = "50% Tall, 50% Dwarf"
                )
            ),
            ytQuery = "Class 10 Heredity and Evolution Mendel Genetics lecture",
            ytVideoId = "Mehz7tCxjSE",
            quiz = listOf(
                mcq(
                    "q_b10_1", "In Mendel's F₂ generation of Tt × Tt, what is the GENOTYPIC ratio?",
                    listOf("3 : 1", "1 : 2 : 1", "9 : 3 : 3 : 1", "1 : 1"), 1,
                    listOf(
                        "Misconception: 3 : 1 is the PHENOTYPIC (visible trait) ratio, not genotypic!",
                        "Correct! Genotypes are 1 TT : 2 Tt : 1 tt.",
                        "Misconception: 9:3:3:1 is for a dihybrid (two-trait) cross.",
                        "Misconception: 1:1 occurs in a test cross (Tt × tt)."
                    ), "3. Mendel's Monohybrid Cross", "Cell Biology"
                ),
                mcq(
                    "q_b10_2", "Which blood vessel carries oxygenated blood from the lungs to the heart?",
                    listOf("Pulmonary artery", "Pulmonary vein", "Vena cava", "Aorta"), 1,
                    listOf(
                        "Misconception: Pulmonary artery is the exception that carries DEOXYGENATED blood to lungs.",
                        "Correct! Pulmonary vein carries oxygen-rich blood from lungs to the left atrium.",
                        "Misconception: Vena cava brings deoxygenated blood from the body.",
                        "Misconception: Aorta carries oxygenated blood FROM heart to body."
                    ), "1. Double Circulation", "Cell Biology"
                ),
                mcq(
                    "q_b10_3", "Immediate reflex actions (like pulling away from heat) are coordinated mainly by:",
                    listOf("Cerebrum", "Spinal cord", "Cerebellum", "Pituitary gland"), 1,
                    listOf(
                        "Misconception: Waiting for conscious cerebrum processing would be too slow.",
                        "Correct! The spinal cord forms the fast reflex arc.",
                        "Misconception: Cerebellum controls posture and balance.",
                        "Misconception: Pituitary secretes endocrine hormones."
                    ), "2. Reflex Arc Pathway", "Cell Biology"
                ),
                mcq(
                    "q_b10_4", "The gap between two neurons where chemical neurotransmitters cross is called:",
                    listOf("Axon", "Synapse", "Dendrite", "Nephron"), 1,
                    listOf(
                        "Misconception: Axon is the long conducting fiber of one neuron.",
                        "Correct! Electrical impulses convert to chemical signals across the synapse.",
                        "Misconception: Dendrites receive incoming signals.",
                        "Misconception: Nephron is in the kidney."
                    ), "2. Reflex Arc Pathway", "Cell Biology"
                ),
                mcq(
                    "q_b10_5", "Which chamber of the human heart pumps oxygenated blood to the entire body?",
                    listOf("Right atrium", "Right ventricle", "Left ventricle", "Left atrium"), 2,
                    listOf(
                        "Misconception: Right atrium receives deoxygenated blood.",
                        "Misconception: Right ventricle pumps blood only to the lungs.",
                        "Correct! The thick-walled left ventricle pumps high-pressure blood into the aorta.",
                        "Misconception: Left atrium receives blood from lungs and passes it to the left ventricle."
                    ), "1. Double Circulation", "Cell Biology"
                )
            )
        ),

        // ==================== TIER 3: SENIOR SECONDARY / PU 1 & PU 2 (CLASSES 11 & 12) ====================
        buildChapter(
            code = "M-PU1.1",
            title = "Trigonometric Functions & Limits",
            grade = AcademyGrade.PU_1,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Calculus",
            summary = "Master radian measure, compound angle identities, ASTC sign quadrant rules, and standard algebraic/trig limits.",
            concepts = listOf(
                "1. Radians & ASTC Rule" to "π radians = 180°. Quadrant signs: All (Q1), Sin (Q2), Tan (Q3), Cos (Q4) positive.",
                "2. Compound & Double Angles" to "sin(A±B) = sinA cosB ± cosA sinB; cos 2A = cos²A - sin²A = 2cos²A - 1 = 1 - 2sin²A.",
                "3. Fundamental Limits" to "lim(x→0) (sin x)/x = 1 (x MUST be in radians!) and lim(x→a) (xⁿ - aⁿ)/(x - a) = n·aⁿ⁻¹."
            ),
            formulas = listOf(
                "sin(A + B) = sinA·cosB + cosA·sinB",
                "cos 2θ = 2cos²θ - 1 = 1 - 2sin²θ",
                "lim(x→0) (sin x / x) = 1  (x in radians)",
                "lim(x→a) (xⁿ - aⁿ)/(x - a) = n · aⁿ⁻¹"
            ),
            diagram = "       Q2: Sin(+)  │  Q1: All(+)\n      ─────────────┼─────────────\n       Q3: Tan(+)  │  Q4: Cos(+)",
            examples = listOf(
                WorkedExample(
                    title = "Evaluating Standard Limit",
                    problem = "Evaluate lim(x→0) (sin 5x) / (3x)",
                    steps = listOf(
                        "Rewrite as (5/3) · [sin(5x) / (5x)]",
                        "As x → 0, 5x → 0 so sin(5x)/(5x) → 1"
                    ),
                    finalAnswer = "5/3"
                )
            ),
            ytQuery = "PU 1 Class 11 Limits and Trigonometry full lecture",
            ytVideoId = "riXcZT2ICjA",
            quiz = listOf(
                mcq(
                    "q_mpu1_1", "Evaluate lim(x→0) (sin 4x) / x:",
                    listOf("1", "4", "1/4", "0"), 1,
                    listOf(
                        "Misconception: You ignored the coefficient 4 inside sin(4x). Match denominator to 4x!",
                        "Correct! Multiply and divide by 4: 4 · [sin(4x)/(4x)] → 4.",
                        "Misconception: The 4 multiplies the limit rather than dividing it.",
                        "Misconception: 0/0 is an indeterminate form, NOT automatically 0."
                    ), "3. Fundamental Limits", "Calculus"
                ),
                mcq(
                    "q_mpu1_2", "Convert 150° into radians:",
                    listOf("2π/3", "5π/6", "3π/4", "7π/6"), 1,
                    listOf(
                        "Misconception: 2π/3 = 120°.",
                        "Correct! 150 × (π/180) = 5π/6.",
                        "Misconception: 3π/4 = 135°.",
                        "Misconception: 7π/6 = 210°."
                    ), "1. Radians & ASTC Rule", "Calculus"
                ),
                mcq(
                    "q_mpu1_3", "Evaluate lim(x→2) (x⁴ - 16) / (x - 2):",
                    listOf("8", "32", "16", "0"), 1,
                    listOf(
                        "Misconception: Using n·aⁿ⁻¹ with n=4, a=2 gives 4 × 2³ = 32.",
                        "Correct! 4 × 2³ = 32.",
                        "Misconception: 2⁴ = 16; remember the exponent drops to n - 1 = 3 and multiplies by 4.",
                        "Misconception: Direct substitution yields 0/0, which must be factored or evaluated via limit formula."
                    ), "3. Fundamental Limits", "Calculus"
                ),
                mcq(
                    "q_mpu1_4", "In Quadrant III (180° < θ < 270°), which functions are positive?",
                    listOf("sin & csc", "tan & cot", "cos & sec", "All functions"), 1,
                    listOf(
                        "Misconception: Sin is positive in Q1 and Q2.",
                        "Correct! By ASTC, tan and cot are positive in Quadrant III.",
                        "Misconception: Cos is positive in Q1 and Q4.",
                        "Misconception: All are positive only in Quadrant I."
                    ), "1. Radians & ASTC Rule", "Calculus"
                ),
                mcq(
                    "q_mpu1_5", "What is the exact value of cos(2θ) if sin θ = 3/5?",
                    listOf("7/25", "16/25", "9/25", "-7/25"), 0,
                    listOf(
                        "Correct! cos(2θ) = 1 - 2sin²θ = 1 - 2(9/25) = 7/25.",
                        "Misconception: 16/25 is cos²θ, not cos(2θ).",
                        "Misconception: 9/25 is sin²θ.",
                        "Misconception: 1 - 18/25 is positive +7/25."
                    ), "2. Compound & Double Angles", "Calculus"
                )
            )
        ),
        buildChapter(
            code = "P-PU1.1",
            title = "Laws of Motion, Vectors & Projectiles",
            grade = AcademyGrade.PU_1,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Forces & Motion",
            summary = "Decompose 2D projectile trajectories, draw Free Body Diagrams (FBDs), and apply Newton's Second Law.",
            concepts = listOf(
                "1. Vector Resolution" to "Any vector A at angle θ resolves into horizontal Aₓ = A cosθ and vertical Aᵧ = A sinθ components.",
                "2. Projectile Independence" to "Horizontal velocity u cosθ remains constant (aₓ = 0) while vertical motion obeys gravity (aᵧ = -g).",
                "3. Newton's Laws & FBD" to "Isolate the body, draw weight mg, normal N, tension T, and friction f, then apply ΣF = ma along each axis."
            ),
            formulas = listOf(
                "Time of Flight: T = (2u sinθ) / g",
                "Max Height: H = (u² sin²θ) / (2g)",
                "Horizontal Range: R = (u² sin 2θ) / g  (Max at θ = 45°)",
                "ΣF = m · a   |   f_max = μ_s · N"
            ),
            diagram = "       uᵧ=u·sinθ ▲   . . . (vᵧ = 0 at peak H, vₓ = u·cosθ)\n                 │ .       .\n                 ●───────────► uₓ=u·cosθ   (Range R)",
            examples = listOf(
                WorkedExample(
                    title = "Maximum Range of a Projectile",
                    problem = "A ball is thrown at 20 m/s at 45° (g = 10 m/s²). Find horizontal range.",
                    steps = listOf("R = u² sin(90°) / g", "R = (400 × 1) / 10 = 40 m"),
                    finalAnswer = "40 m"
                )
            ),
            ytQuery = "PU 1 Class 11 Projectile Motion and Laws of Motion Physics lecture",
            ytVideoId = "aY8z2qO44WA",
            quiz = listOf(
                mcq(
                    "q_ppu1_1", "At the highest point of a projectile's path (launched at 45°), its velocity is:",
                    listOf("Zero", "u cos 45° horizontally", "u sin 45° vertically", "Equal to launch speed u"), 1,
                    listOf(
                        "Misconception: Only the VERTICAL component vᵧ is zero at the peak; horizontal vₓ never stops!",
                        "Correct! At peak height, vᵧ = 0 and v = u cos 45° horizontally.",
                        "Misconception: Vertical velocity becomes zero at the highest point.",
                        "Misconception: Speed is minimized at the peak because vᵧ = 0."
                    ), "2. Projectile Independence", "Forces & Motion"
                ),
                mcq(
                    "q_ppu1_2", "At what launch angle θ is horizontal range R maximized on level ground?",
                    listOf("30°", "45°", "60°", "90°"), 1,
                    listOf(
                        "Misconception: sin(2×30°) = sin 60° = 0.866 < 1.",
                        "Correct! sin(2θ) peaks at 1 when 2θ = 90° ⇒ θ = 45°.",
                        "Misconception: 60° gives the same range as 30° (complementary angles).",
                        "Misconception: 90° shoots straight up with zero horizontal range."
                    ), "2. Projectile Independence", "Forces & Motion"
                ),
                mcq(
                    "q_ppu1_3", "A 4 kg block is pulled with 20 N on a frictionless floor. Its acceleration is:",
                    listOf("80 m/s²", "5 m/s²", "0.2 m/s²", "16 m/s²"), 1,
                    listOf(
                        "Misconception: You multiplied F × m instead of dividing a = F / m.",
                        "Correct! a = F / m = 20 / 4 = 5 m/s².",
                        "Misconception: You inverted the ratio as m / F.",
                        "Misconception: Force and mass cannot be subtracted."
                    ), "3. Newton's Laws & FBD", "Forces & Motion"
                ),
                mcq(
                    "q_ppu1_4", "Which pair of launch angles gives the EXACT SAME horizontal range for equal speed?",
                    listOf("20° and 40°", "30° and 60°", "45° and 90°", "15° and 45°"), 1,
                    listOf(
                        "Misconception: Complementary angles (θ and 90° - θ) share equal range.",
                        "Correct! 30° + 60° = 90°, so sin(60°) = sin(120°).",
                        "Misconception: 90° gives zero range while 45° gives maximum range.",
                        "Misconception: 15° pairs with 75°, not 45°."
                    ), "2. Projectile Independence", "Forces & Motion"
                ),
                mcq(
                    "q_ppu1_5", "What is the acceleration of a projectile at the topmost point?",
                    listOf("0 m/s²", "g downwards", "g upwards", "Depends on horizontal speed"), 1,
                    listOf(
                        "Misconception: Zero vertical velocity does NOT mean zero acceleration! Gravity acts continuously.",
                        "Correct! Gravity pulls downward with constant acceleration g throughout flight.",
                        "Misconception: Gravitational acceleration always points downward toward Earth.",
                        "Misconception: Horizontal velocity has zero effect on vertical gravitational pull."
                    ), "2. Projectile Independence", "Forces & Motion"
                )
            )
        ),
        buildChapter(
            code = "C-PU1.3",
            title = "Chemical Bonding, VSEPR & Hybridisation",
            grade = AcademyGrade.PU_1,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Atomic Structure",
            summary = "Predict molecular geometry using VSEPR theory, sp/sp²/sp³ hybridisation, sigma/pi bonds, and dipole moments.",
            concepts = listOf(
                "1. VSEPR Repulsion Order" to "Lone-pair–Lone-pair > Lone-pair–Bond-pair > Bond-pair–Bond-pair. Lone pairs compress bond angles (CH₄ 109.5° → NH₃ 107° → H₂O 104.5°).",
                "2. Hybridisation Quick Formula" to "Steric Number SN = (σ bonds + lone pairs). SN=2 → sp (linear), SN=3 → sp² (trigonal planar), SN=4 → sp³ (tetrahedral).",
                "3. Sigma (σ) vs Pi (π) Bonds" to "Single bond = 1σ; Double bond = 1σ + 1π; Triple bond = 1σ + 2π. Only σ bonds and lone pairs determine hybridisation."
            ),
            formulas = listOf(
                "Steric Number = (σ bonds around central atom) + (Lone Pairs)",
                "Bond Angles (sp³): CH₄ = 109.5° > NH₃ = 107° > H₂O = 104.5°",
                "Bond Order (MO Theory) = ½ (N_b - N_a)"
            ),
            diagram = "  CH₄ (0 LP): 109.5° Tetrahedral\n  NH₃ (1 LP): 107.0° Trigonal Pyramidal\n  H₂O (2 LP): 104.5° Bent / V-Shaped",
            examples = listOf(
                WorkedExample(
                    title = "Finding Hybridisation of NH₃",
                    problem = "Determine the hybridisation and shape of Ammonia (NH₃).",
                    steps = listOf("Nitrogen has 3 N-H σ bonds + 1 lone pair", "Steric Number = 4 → sp³ hybridisation", "1 lone pair yields Trigonal Pyramidal shape (~107°)"),
                    finalAnswer = "sp³, Trigonal Pyramidal"
                )
            ),
            ytQuery = "PU 1 Class 11 Chemical Bonding VSEPR Hybridisation lecture",
            ytVideoId = "nxebQZUVvTg",
            quiz = listOf(
                mcq(
                    "q_cpu1_1", "Why is the H-O-H bond angle in H₂O (104.5°) smaller than in CH₄ (109.5°)?",
                    listOf("Oxygen is sp² hybridised", "Two lone pairs on O repel bond pairs more strongly", "Hydrogen atoms attract each other", "Water has pi bonds"), 1,
                    listOf(
                        "Misconception: Water has SN = 2σ + 2LP = 4, so O is sp³, not sp².",
                        "Correct! LP–LP and LP–BP repulsions compress the H-O-H angle from 109.5° to 104.5°.",
                        "Misconception: Lone-pair repulsion on the central atom controls angle compression.",
                        "Misconception: H₂O contains only single σ bonds."
                    ), "1. VSEPR Repulsion Order", "Atomic Structure"
                ),
                mcq(
                    "q_cpu1_2", "How many σ and π bonds are in an acetylene (H-C≡C-H) molecule?",
                    listOf("3σ and 2π", "2σ and 3π", "5σ and 0π", "1σ and 2π"), 0,
                    listOf(
                        "Correct! Two C-H σ bonds + one C-C σ bond = 3σ, plus 2π in the triple bond.",
                        "Misconception: Every covalent link starts with 1σ; don't forget the two C-H single bonds.",
                        "Misconception: A triple bond always contains 1σ and 2π bonds.",
                        "Misconception: 1σ + 2π counts only the C≡C bond, omitting both C-H bonds."
                    ), "3. Sigma (σ) vs Pi (π) Bonds", "Atomic Structure"
                ),
                mcq(
                    "q_cpu1_3", "What is the hybridisation and geometry of BF₃?",
                    listOf("sp³, tetrahedral", "sp², trigonal planar", "sp, linear", "sp³d, T-shaped"), 1,
                    listOf(
                        "Misconception: Boron has only 3 valence electrons → 3σ + 0 LP = SN 3, not 4.",
                        "Correct! SN = 3 gives sp² hybridisation and 120° trigonal planar geometry.",
                        "Misconception: sp linear requires SN = 2 (e.g., BeCl₂, CO₂).",
                        "Misconception: Boron has no d-orbitals in shell 2."
                    ), "2. Hybridisation Quick Formula", "Atomic Structure"
                ),
                mcq(
                    "q_cpu1_4", "Why is the net dipole moment of CO₂ zero despite polar C=O bonds?",
                    listOf("Carbon is more electronegative", "Linear symmetry cancels the two equal opposite bond dipoles", "CO₂ has ionic bonds", "Oxygen has no lone pairs"), 1,
                    listOf(
                        "Misconception: Oxygen is more electronegative than carbon.",
                        "Correct! O=C=O is linear (180°), so the two equal bond vectors cancel to zero.",
                        "Misconception: CO₂ is covalent.",
                        "Misconception: Each oxygen has two lone pairs, yet vector symmetry cancels dipoles."
                    ), "2. Hybridisation Quick Formula", "Atomic Structure"
                ),
                mcq(
                    "q_cpu1_5", "Using MO theory, what is the bond order of N₂ (10 bonding, 4 antibonding e⁻)?",
                    listOf("2", "3", "2.5", "1"), 1,
                    listOf(
                        "Misconception: ½(10 - 4) = 3, which corresponds to N≡N triple bond.",
                        "Correct! Bond Order = ½(10 - 4) = 3.",
                        "Misconception: 2.5 is for N₂⁺ or NO, not neutral N₂.",
                        "Misconception: Re-check ½(N_b - N_a)."
                    ), "3. Sigma (σ) vs Pi (π) Bonds", "Atomic Structure"
                )
            )
        ),
        buildChapter(
            code = "M-PU2.1",
            title = "Differentiation, Chain Rule & Integration",
            grade = AcademyGrade.PU_2,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Calculus",
            summary = "Master derivatives of composite functions via Chain Rule, maxima/minima, and definite integrals by substitution.",
            concepts = listOf(
                "1. Chain Rule for Composite Functions" to "If y = f(g(x)), then dy/dx = f'(g(x)) · g'(x). Always peel the outer function first and multiply by the inner derivative.",
                "2. Local Maxima & Minima" to "Find critical points where f'(x) = 0. If f''(c) < 0 → Local Maximum; if f''(c) > 0 → Local Minimum.",
                "3. Fundamental Theorem of Calculus" to "∫[a to b] f(x)dx = F(b) - F(a), where F'(x) = f(x). Never omit +C in indefinite integrals!"
            ),
            formulas = listOf(
                "d/dx [xⁿ] = n·xⁿ⁻¹   |   d/dx [eᵃˣ] = a·eᵃˣ",
                "Chain Rule: d/dx [f(g(x))] = f'(g(x)) · g'(x)",
                "∫ xⁿ dx = xⁿ⁺¹/(n+1) + C  (n ≠ -1)",
                "∫ (1/x) dx = ln|x| + C"
            ),
            diagram = "  f(x) ──[ Differentiate (Slope) ]──► f'(x) ──[ Integrate (Area) ]──► f(x) + C",
            examples = listOf(
                WorkedExample(
                    title = "Chain Rule Derivative",
                    problem = "Find dy/dx for y = sin(3x² + 1)",
                    steps = listOf("Outer derivative: cos(3x² + 1)", "Inner derivative of (3x² + 1) = 6x", "Multiply both together"),
                    finalAnswer = "6x · cos(3x² + 1)"
                )
            ),
            ytQuery = "PU 2 Class 12 Differentiation Chain Rule and Integration full lecture",
            ytVideoId = "WUvTyaaNkzM",
            quiz = listOf(
                mcq(
                    "q_mpu2_1", "Find d/dx [sin(5x)]:",
                    listOf("cos(5x)", "5 cos(5x)", "-5 cos(5x)", "cos(5)"), 1,
                    listOf(
                        "Misconception: You forgot the Chain Rule inner derivative d/dx(5x) = 5!",
                        "Correct! Outer derivative cos(5x) × inner derivative 5 = 5 cos(5x).",
                        "Misconception: Derivative of sin is +cos (derivative of cos is -sin).",
                        "Misconception: Keep the argument (5x) intact inside cos."
                    ), "1. Chain Rule for Composite Functions", "Calculus"
                ),
                mcq(
                    "q_mpu2_2", "Evaluate ∫₀² 3x² dx:",
                    listOf("6", "8", "12", "4"), 1,
                    listOf(
                        "Misconception: 6x is the DERIVATIVE of 3x², not its integral!",
                        "Correct! Antiderivative is x³; evaluate [x³]₀² = 8 - 0 = 8.",
                        "Misconception: Remember to divide by the new power (3): 3x³/3 = x³.",
                        "Misconception: 2³ = 8, not 4."
                    ), "3. Fundamental Theorem of Calculus", "Calculus"
                ),
                mcq(
                    "q_mpu2_3", "At a critical point where f'(c) = 0 and f''(c) < 0, the curve has a:",
                    listOf("Local Minimum", "Local Maximum", "Point of Inflection", "Vertical Asymptote"), 1,
                    listOf(
                        "Misconception: Concave down (f'' < 0) curves like an arch ∩, which peaks at a MAXIMUM.",
                        "Correct! f''(c) < 0 confirms concave-down local maximum.",
                        "Misconception: Inflection requires f''(c) = 0 with a sign change.",
                        "Misconception: Vertical asymptotes occur where f is undefined."
                    ), "2. Local Maxima & Minima", "Calculus"
                ),
                mcq(
                    "q_mpu2_4", "What is ∫ (1/x) dx?",
                    listOf("x⁰ + C", "ln|x| + C", "-1/x² + C", "x + C"), 1,
                    listOf(
                        "Misconception: Power rule fails at n = -1 because division by (n+1)=0 is undefined.",
                        "Correct! Since d/dx(ln|x|) = 1/x, the integral is ln|x| + C.",
                        "Misconception: -1/x² is the DERIVATIVE of 1/x, not its integral.",
                        "Misconception: ∫ 1 dx = x + C, not ∫ (1/x) dx."
                    ), "3. Fundamental Theorem of Calculus", "Calculus"
                ),
                mcq(
                    "q_mpu2_5", "Find d/dx [e^(2x)]:",
                    listOf("e^(2x)", "2e^(2x)", "2xe^(2x-1)", "e^(2x)/2"), 1,
                    listOf(
                        "Misconception: Apply Chain Rule: multiply by d/dx(2x) = 2.",
                        "Correct! d/dx[e^(2x)] = 2e^(2x).",
                        "Misconception: Never apply the polynomial power rule to an exponential base e.",
                        "Misconception: Dividing by 2 is INTEGRATION, not differentiation."
                    ), "1. Chain Rule for Composite Functions", "Calculus"
                )
            )
        ),
        buildChapter(
            code = "P-PU2.1",
            title = "Electrostatics, Gauss's Law & Capacitors",
            grade = AcademyGrade.PU_2,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Electricity",
            summary = "Master Coulomb's Law, Electric Field & Potential, Gauss's Law flux symmetry, and parallel-plate capacitor networks.",
            concepts = listOf(
                "1. Coulomb's Law & Electric Field" to "F = k q₁q₂ / r² and E = F/q₀ = kq/r². Field lines emerge from +q and terminate on -q without ever crossing.",
                "2. Gauss's Law" to "Total electric flux through any closed Gaussian surface depends ONLY on enclosed charge: Φ = q_enclosed / ε₀.",
                "3. Capacitors in Series & Parallel" to "Capacitor combination formulas are the EXACT OPPOSITE of resistors! Parallel adds (C_p = C₁ + C₂); Series takes reciprocals."
            ),
            formulas = listOf(
                "F = (1 / 4πε₀) · (q₁q₂ / r²)   (k = 9 × 10⁹ N·m²/C²)",
                "Gauss's Law: ∮ E · dA = q_in / ε₀",
                "Parallel-Plate Capacitor: C = K · ε₀ · A / d",
                "Energy Stored: U = ½ CV² = Q² / (2C)"
            ),
            diagram = "  Capacitors: Parallel C_p = C₁ + C₂  |  Series 1/C_s = 1/C₁ + 1/C₂\n  Dielectric K inserted (battery disconnected) ⇒ C↑ (K×), V↓ (V/K), Q same",
            examples = listOf(
                WorkedExample(
                    title = "Energy in a Charged Capacitor",
                    problem = "A 4 μF capacitor is charged to 100 V. Calculate stored electrostatic energy.",
                    steps = listOf("Use U = ½ C V²", "U = 0.5 × (4 × 10⁻⁶) × (100)² = 2 × 10⁻² J"),
                    finalAnswer = "0.02 J (20 mJ)"
                )
            ),
            ytQuery = "PU 2 Class 12 Electrostatics Gauss Law Capacitors concept video",
            ytVideoId = "mdulzEfQXDE",
            quiz = listOf(
                mcq(
                    "q_ppu2_1", "Two 6 μF capacitors are connected in SERIES. Their equivalent capacitance is:",
                    listOf("12 μF", "3 μF", "6 μF", "36 μF"), 1,
                    listOf(
                        "Misconception: You used the RESISTOR series rule! Capacitors in series use 1/C_s = 1/C₁ + 1/C₂.",
                        "Correct! 1/C_s = 1/6 + 1/6 = 2/6 ⇒ C_s = 3 μF.",
                        "Misconception: Placing capacitors in series increases effective plate separation, lowering C.",
                        "Misconception: Do not multiply capacitances."
                    ), "3. Capacitors in Series & Parallel", "Electricity"
                ),
                mcq(
                    "q_ppu2_2", "If the distance between two point charges is doubled, the electrostatic force becomes:",
                    listOf("Half", "One-fourth", "Double", "Four times"), 1,
                    listOf(
                        "Misconception: Coulomb's law is INVERSE-SQUARE (1/r²), not 1/r!",
                        "Correct! F ∝ 1/r², so doubling r reduces F by 2² = 4 times.",
                        "Misconception: Increasing distance weakens electrostatic attraction/repulsion.",
                        "Misconception: Force scales inversely with r²."
                    ), "1. Coulomb's Law & Electric Field", "Electricity"
                ),
                mcq(
                    "q_ppu2_3", "A charge +q sits inside a cube of side a. If the cube side is doubled to 2a, total electric flux:",
                    listOf("Doubles", "Becomes 4×", "Remains unchanged (q/ε₀)", "Becomes 1/4"), 2,
                    listOf(
                        "Misconception: Flux depends on enclosed charge, not Gaussian surface size!",
                        "Misconception: Surface area grows 4× while E drops 4×, leaving flux constant.",
                        "Correct! By Gauss's Law, Φ = q_in / ε₀ regardless of surface dimensions.",
                        "Misconception: E drops by 1/4, but area increases by 4×, cancelling out."
                    ), "2. Gauss's Law", "Electricity"
                ),
                mcq(
                    "q_ppu2_4", "Why can two electric field lines NEVER intersect?",
                    listOf("Charges repel", "An intersection would imply two directions of E at one point", "Field lines are circular", "Gauss's law forbids it"), 1,
                    listOf(
                        "Misconception: Even with multiple charges, net E has one unique vector at every point.",
                        "Correct! Tangent gives the unique direction of net electric field E.",
                        "Misconception: Electrostatic field lines are open curves, not closed loops.",
                        "Misconception: The fundamental reason is uniqueness of the electric field vector."
                    ), "1. Coulomb's Law & Electric Field", "Electricity"
                ),
                mcq(
                    "q_ppu2_5", "Inserting a dielectric slab (K = 4) between plates of a parallel-plate capacitor changes C by:",
                    listOf("Dividing C by 4", "Multiplying C by 4", "No change", "Multiplying C by 16"), 1,
                    listOf(
                        "Misconception: Dielectrics reduce internal E, letting plates store MORE charge per volt.",
                        "Correct! C' = K · C = 4C.",
                        "Misconception: Dielectric constant K directly scales capacitance.",
                        "Misconception: C scales linearly with K, not K²."
                    ), "3. Capacitors in Series & Parallel", "Electricity"
                )
            )
        ),
        buildChapter(
            code = "C-PU2.1",
            title = "Organic Chemistry: Haloalkanes, SN1/SN2 & Aldehydes",
            grade = AcademyGrade.PU_2,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Organic Chemistry",
            summary = "Distinguish SN1 vs SN2 reaction mechanisms, carbocation stability, and Aldol / Cannizzaro carbonyl tests.",
            concepts = listOf(
                "1. SN2 vs SN1 Mechanisms" to "SN2 is 1-step backside attack favored by 1° halides (inversion of configuration). SN1 is 2-step via carbocation favored by 3° halides (racemisation).",
                "2. Carbocation Stability" to "3° > 2° > 1° > CH₃⁺ due to hyperconjugation and +I inductive stabilization.",
                "3. Aldehyde vs Ketone Tests" to "Aldehydes reduce Tollens' reagent (silver mirror) and Fehling's solution (red Cu₂O ppt); ketones generally do not."
            ),
            formulas = listOf(
                "SN2 Rate = k [R-X][Nu⁻]  (Reactivity: CH₃X > 1° > 2° > 3°)",
                "SN1 Rate = k [R-X]       (Reactivity: 3° > 2° > 1° > CH₃X)",
                "Aldol Condensation: Needs α-Hydrogen  |  Cannizzaro: NO α-Hydrogen"
            ),
            diagram = "  SN2 (1°): Nu⁻ ──► C—X  (1-step Walden Inversion)\n  SN1 (3°): R₃C—X → R₃C⁺ (Planar) → Racemic Mixture (±)",
            examples = listOf(
                WorkedExample(
                    title = "Distinguishing Propanal and Propanone",
                    problem = "Give one chemical test to distinguish propanal (aldehyde) from propanone (ketone).",
                    steps = listOf("Warm both with Tollens' reagent [Ag(NH₃)₂]⁺", "Propanal forms a bright silver mirror; propanone gives no reaction."),
                    finalAnswer = "Tollens' Test (Silver Mirror for Propanal)"
                )
            ),
            ytQuery = "PU 2 Class 12 Organic Chemistry SN1 SN2 Aldehydes full lecture",
            ytVideoId = "h5x72n5v9c4",
            quiz = listOf(
                mcq(
                    "q_cpu2_1", "Which alkyl halide reacts FASTEST via an SN2 mechanism?",
                    listOf("(CH₃)₃C-Br (3°)", "(CH₃)₂CH-Br (2°)", "CH₃-Br (Methyl)", "C₆H₅-Br (Aryl)"), 2,
                    listOf(
                        "Misconception: Bulky 3° halides block backside Nu⁻ attack—they prefer SN1, not SN2!",
                        "Misconception: 2° has more steric hindrance than methyl bromide.",
                        "Correct! Minimal steric hindrance makes CH₃-Br fastest in SN2.",
                        "Misconception: Aryl halides resist nucleophilic substitution due to partial C=Br double bond character."
                    ), "1. SN2 vs SN1 Mechanisms", "Organic Chemistry"
                ),
                mcq(
                    "q_cpu2_2", "Which compound undergoes Cannizzaro reaction (no α-hydrogen)?",
                    listOf("Acetaldehyde (CH₃CHO)", "Formaldehyde (HCHO)", "Acetone (CH₃COCH₃)", "Propanal (CH₃CH₂CHO)"), 1,
                    listOf(
                        "Misconception: CH₃CHO has 3 α-hydrogens, so it undergoes Aldol condensation instead.",
                        "Correct! HCHO (and benzaldehyde) lacks α-H and disproportionates in Cannizzaro reaction.",
                        "Misconception: Acetone has 6 α-hydrogens.",
                        "Misconception: Propanal has 2 α-hydrogens."
                    ), "3. Aldehyde vs Ketone Tests", "Organic Chemistry"
                ),
                mcq(
                    "q_cpu2_3", "The order of carbocation stability is:",
                    listOf("1° > 2° > 3°", "3° > 2° > 1°", "CH₃⁺ > 3° > 2°", "All are equally stable"), 1,
                    listOf(
                        "Misconception: That is SN2 reactivity order, NOT carbocation stability!",
                        "Correct! More alkyl groups provide greater +I effect and hyperconjugation (3° > 2° > 1°).",
                        "Misconception: Methyl carbocation has zero alkyl groups and is least stable.",
                        "Misconception: Alkyl substitution dramatically stabilizes positive charge."
                    ), "2. Carbocation Stability", "Organic Chemistry"
                ),
                mcq(
                    "q_cpu2_4", "Tollens' reagent produces a silver mirror with:",
                    listOf("Aldehydes", "Alkanes", "Ethers", "Simple Ketones"), 0,
                    listOf(
                        "Correct! Aldehydes reduce ammoniacal AgNO₃ to metallic silver.",
                        "Misconception: Alkanes are unreactive toward mild oxidants.",
                        "Misconception: Ethers do not reduce Tollens' reagent.",
                        "Misconception: Ketones resist mild oxidation by Tollens' reagent."
                    ), "3. Aldehyde vs Ketone Tests", "Organic Chemistry"
                ),
                mcq(
                    "q_cpu2_5", "SN1 reaction of an optically active 3° halide predominantly yields:",
                    listOf("100% retention", "100% inversion", "Racemic mixture", "Elimination only"), 2,
                    listOf(
                        "Misconception: Planar carbocation allows attack from both faces, not just one.",
                        "Misconception: Complete inversion is the hallmark of SN2, not SN1.",
                        "Correct! Front and back attack on the planar sp² carbocation produces racemisation.",
                        "Misconception: SN1 is substitution, not elimination."
                    ), "1. SN2 vs SN1 Mechanisms", "Organic Chemistry"
                )
            )
        ),
        buildChapter(
            code = "B-PU2.1",
            title = "Molecular Basis of Inheritance & Biotech",
            grade = AcademyGrade.PU_2,
            subject = ScienceMathSubject.BIOLOGY,
            topicTag = "Cell Biology",
            summary = "Decode DNA semi-conservative replication, Central Dogma (DNA → RNA → Protein), PCR amplification, and restriction enzymes.",
            concepts = listOf(
                "1. Chargaff's Base Pairing" to "In dsDNA, Adenine pairs with Thymine (2 H-bonds) and Guanine pairs with Cytosine (3 H-bonds): %A = %T and %G = %C.",
                "2. Central Dogma & Genetic Code" to "Replication copies DNA (5'→3'); Transcription forms mRNA (U replaces T); Translation reads 64 triplet codons (AUG = Start; UAA/UAG/UGA = Stop).",
                "3. PCR & Restriction Enzymes" to "Restriction endonucleases cut palindromic DNA sequences (e.g. EcoRI at GAATTC). PCR amplifies DNA via Denaturation → Annealing → Extension (Taq polymerase)."
            ),
            formulas = listOf(
                "Chargaff Rule: A = T, G = C, (A + G) = (T + C) = 50%",
                "DNA Polymerization Direction: ALWAYS 5' → 3'",
                "PCR Copies after n cycles = 2ⁿ"
            ),
            diagram = "  DNA ──[Transcription]──► mRNA (5'→3') ──[Translation @ Ribosome]──► Polypeptide",
            examples = listOf(
                WorkedExample(
                    title = "Chargaff Percentage Calculation",
                    problem = "If double-stranded DNA contains 22% Adenine, find % Guanine.",
                    steps = listOf("A = T = 22%, so A + T = 44%", "Remaining G + C = 100% - 44% = 56%", "Since G = C, G = 56% / 2 = 28%"),
                    finalAnswer = "28% Guanine"
                )
            ),
            ytQuery = "PU 2 Class 12 Molecular Basis of Inheritance DNA Replication lecture",
            ytVideoId = "itsb2SqR-R0",
            quiz = listOf(
                mcq(
                    "q_bpu2_1", "A double-stranded DNA sample has 30% Cytosine. What is the % of Adenine?",
                    listOf("30%", "20%", "40%", "70%"), 1,
                    listOf(
                        "Misconception: 30% is Guanine (C = G), not Adenine!",
                        "Correct! C + G = 60%, leaving A + T = 40% ⇒ A = 20%.",
                        "Misconception: 40% is A + T combined; divide by 2 for Adenine alone.",
                        "Misconception: 70% would ignore the matching Guanine strand."
                    ), "1. Chargaff's Base Pairing", "Cell Biology"
                ),
                mcq(
                    "q_bpu2_2", "In which direction does DNA polymerase ALWAYS synthesize a new strand?",
                    listOf("3' → 5'", "5' → 3'", "Both directions equally", "Randomly"), 1,
                    listOf(
                        "Misconception: DNA polymerase READS the template 3'→5', so it BUILDS the new strand 5'→3'!",
                        "Correct! Nucleotides are added only to the free 3'-OH end (5' → 3').",
                        "Misconception: Strict enzymatic geometry restricts synthesis to 5' → 3'.",
                        "Misconception: Polymerization direction is strictly conserved across all life."
                    ), "2. Central Dogma & Genetic Code", "Cell Biology"
                ),
                mcq(
                    "q_bpu2_3", "Which mRNA codon acts as the universal START codon coding for Methionine?",
                    listOf("UAA", "AUG", "UGA", "UAG"), 1,
                    listOf(
                        "Misconception: UAA is a STOP (nonsense) codon.",
                        "Correct! AUG initiates translation and codes for Methionine.",
                        "Misconception: UGA is a STOP codon.",
                        "Misconception: UAG is a STOP codon."
                    ), "2. Central Dogma & Genetic Code", "Cell Biology"
                ),
                mcq(
                    "q_bpu2_4", "The heat-stable enzyme used in PCR extension is:",
                    listOf("DNA Ligase", "Taq Polymerase", "RNA Primase", "Helicase"), 1,
                    listOf(
                        "Misconception: DNA ligase joins sticky ends, it doesn't perform PCR thermal extension.",
                        "Correct! Taq polymerase from Thermus aquaticus survives 94°C denaturation.",
                        "Misconception: Primase synthesizes short RNA primers in vivo.",
                        "Misconception: Heat denatures DNA in PCR instead of helicase."
                    ), "3. PCR & Restriction Enzymes", "Cell Biology"
                ),
                mcq(
                    "q_bpu2_5", "Starting from 1 DNA molecule, how many copies exist after 5 PCR cycles?",
                    listOf("10", "32", "25", "16"), 1,
                    listOf(
                        "Misconception: PCR doubles exponentially (2ⁿ), not linearly (2×n).",
                        "Correct! 2⁵ = 32 DNA copies.",
                        "Misconception: 5² = 25 reverses base and exponent.",
                        "Misconception: 16 is 2⁴ (after 4 cycles)."
                    ), "3. PCR & Restriction Enzymes", "Cell Biology"
                )
            )
        ),

        // ==================== TOP FOUNDATION BOOKS SHELF (IIT-JEE / NEET / KCET) ====================
        buildChapter(
            code = "F-ALG.1",
            title = "Number Systems & Algebraic Foundations",
            grade = AcademyGrade.FOUNDATION,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Algebra",
            summary = "IIT-JEE / KCET Foundation track: modular arithmetic, surds, inequalities (AM ≥ GM), and quadratic transformations.",
            concepts = listOf(
                "1. AM–GM Inequality" to "For any positive reals a, b > 0: (a + b)/2 ≥ √(ab), with equality iff a = b. Instantly solves optimization problems without calculus!",
                "2. Rationalizing Surds" to "Multiply numerator & denominator by the conjugate (√a - √b) to eliminate irrational denominators.",
                "3. Wavy Curve Method" to "Plot roots of factored rational inequalities on the number line and alternate signs from right (+)."
            ),
            formulas = listOf(
                "AM ≥ GM: (a + b)/2 ≥ √(ab)  ⇒  x + 1/x ≥ 2 for x > 0",
                "(√a + √b)(√a - √b) = a - b",
                "log_a(xy) = log_a(x) + log_a(y)"
            ),
            diagram = "  For x > 0:   x + 1/x  ≥  2√(x · 1/x) = 2   (Minimum = 2 at x = 1)",
            examples = listOf(
                WorkedExample(
                    title = "Instant Minimum via AM-GM",
                    problem = "Find minimum value of 4x + 9/x for x > 0.",
                    steps = listOf("Apply AM ≥ GM: (4x + 9/x)/2 ≥ √(4x · 9/x) = √36 = 6", "Multiply by 2: 4x + 9/x ≥ 12"),
                    finalAnswer = "Minimum = 12 (at x = 3/2)"
                )
            ),
            ytQuery = "IIT JEE Foundation Number Systems AM GM Inequality lecture",
            ytVideoId = "3d6DsjIBzJ4",
            quiz = listOf(
                mcq(
                    "q_falg_1", "What is the minimum value of x + 16/x for x > 0?",
                    listOf("4", "8", "16", "2"), 1,
                    listOf(
                        "Misconception: 4 is √(16), which is GM. Remember AM = (a+b)/2 ≥ GM, so a+b ≥ 2√(ab)!",
                        "Correct! x + 16/x ≥ 2√(16) = 8 (achieved at x = 4).",
                        "Misconception: 16 occurs at x = 1 (1 + 16 = 17), not the minimum.",
                        "Misconception: 2 is the minimum for x + 1/x, not x + 16/x."
                    ), "1. AM–GM Inequality", "Algebra"
                ),
                mcq(
                    "q_falg_2", "Rationalize 1 / (√5 - √3):",
                    listOf("(√5 + √3) / 2", "(√5 - √3) / 2", "(√5 + √3) / 8", "√5 + √3"), 0,
                    listOf(
                        "Correct! Multiply by (√5 + √3)/(√5 + √3) ⇒ (√5 + √3)/(5 - 3).",
                        "Misconception: Use the CONJUGATE with a '+' sign to eliminate cross terms.",
                        "Misconception: (√5)² - (√3)² = 5 - 3 = 2, not 5 + 3 = 8.",
                        "Misconception: Don't drop the denominator 5 - 3 = 2."
                    ), "2. Rationalizing Surds", "Algebra"
                ),
                mcq(
                    "q_falg_3", "Solve log₂(x) = 5:",
                    listOf("10", "25", "32", "64"), 2,
                    listOf(
                        "Misconception: log₂(x) = 5 means 2⁵ = x, not 2 × 5!",
                        "Misconception: Base is 2, exponent is 5 (not 5²).",
                        "Correct! 2⁵ = 32.",
                        "Misconception: 64 is 2⁶."
                    ), "1. AM–GM Inequality", "Algebra"
                ),
                mcq(
                    "q_falg_4", "For x > 0, equality in (a + b)/2 ≥ √(ab) holds when:",
                    listOf("a = 0", "a = b", "a = 2b", "a + b = 1"), 1,
                    listOf(
                        "Misconception: AM-GM requires positive numbers; equality is when terms match.",
                        "Correct! AM = GM strictly when a = b.",
                        "Misconception: Unequal positive terms always make AM > GM.",
                        "Misconception: Sum doesn't force equality unless a = b."
                    ), "1. AM–GM Inequality", "Algebra"
                ),
                mcq(
                    "q_falg_5", "Solve inequality (x - 1)(x - 4) < 0:",
                    listOf("x < 1 or x > 4", "1 < x < 4", "x > 4", "x < 1"), 1,
                    listOf(
                        "Misconception: Outside the roots, both factors share the same sign so product is POSITIVE.",
                        "Correct! Between roots 1 and 4, (x-1) > 0 and (x-4) < 0 so product < 0.",
                        "Misconception: For x > 4, product is positive.",
                        "Misconception: For x < 1, negative × negative = positive."
                    ), "3. Wavy Curve Method", "Algebra"
                )
            )
        ),
        buildChapter(
            code = "F-MECH.1",
            title = "Classical Mechanics & Vectors",
            grade = AcademyGrade.FOUNDATION,
            subject = ScienceMathSubject.PHYSICS,
            topicTag = "Forces & Motion",
            summary = "IIT-JEE / NEET Foundation: Dot & Cross products, Work-Energy Theorem, conservation of momentum, and Atwood pulleys.",
            concepts = listOf(
                "1. Dot & Cross Products" to "A·B = AB cosθ (scalar; zero if perpendicular). |A×B| = AB sinθ (vector perpendicular to plane; zero if parallel).",
                "2. Work-Energy Theorem" to "Net work done by ALL forces equals change in kinetic energy: W_net = ΔK = ½mv² - ½mu².",
                "3. Momentum Conservation" to "When net external force is zero, total linear momentum Σp = m₁v₁ + m₂v₂ stays conserved even in inelastic collisions!"
            ),
            formulas = listOf(
                "A · B = AₓBₓ + AᵧBᵧ + A_zB_z = AB cosθ",
                "W_net = ΔK = ½mv² - ½mu²",
                "Atwood Acceleration: a = [(m₂ - m₁)/(m₁ + m₂)] · g"
            ),
            diagram = "  Dot Product = 0  ⇔  Vectors ⊥ (90°)\n  Cross Product = 0 ⇔  Vectors ∥ (0° or 180°)",
            examples = listOf(
                WorkedExample(
                    title = "Testing Perpendicular Vectors",
                    problem = "Find k if A = 2i + 3j and B = 6i - kj are perpendicular.",
                    steps = listOf("Set A · B = 0", "2(6) + 3(-k) = 0 ⇒ 12 = 3k ⇒ k = 4"),
                    finalAnswer = "k = 4"
                )
            ),
            ytQuery = "IIT JEE NEET Foundation Vectors Work Energy Theorem Mechanics lecture",
            ytVideoId = "fNk_zzaMoSs",
            quiz = listOf(
                mcq(
                    "q_fmech_1", "Two vectors A = 3i + 4j and B = 4i - 3j have an angle between them of:",
                    listOf("0°", "45°", "90°", "180°"), 2,
                    listOf(
                        "Misconception: Parallel vectors have proportional components.",
                        "Misconception: Compute dot product A·B first: 12 - 12 = 0!",
                        "Correct! A · B = (3)(4) + (4)(-3) = 0 ⇒ vectors are perpendicular (90°).",
                        "Misconception: 180° would yield A·B = -25."
                    ), "1. Dot & Cross Products", "Forces & Motion"
                ),
                mcq(
                    "q_fmech_2", "In an inelastic collision between two isolated carts, which quantity is ALWAYS conserved?",
                    listOf("Kinetic energy only", "Linear momentum", "Both KE and momentum", "Speed of each cart"), 1,
                    listOf(
                        "Misconception: Kinetic energy converts into heat/sound during inelastic collisions.",
                        "Correct! With zero external force, total linear momentum is always conserved.",
                        "Misconception: Only ELASTIC collisions conserve kinetic energy.",
                        "Misconception: Individual speeds change upon impact."
                    ), "3. Momentum Conservation", "Forces & Motion"
                ),
                mcq(
                    "q_fmech_3", "Masses 3 kg and 5 kg hang on a frictionless Atwood pulley (g = 10 m/s²). Acceleration is:",
                    listOf("2.5 m/s²", "5 m/s²", "10 m/s²", "1.25 m/s²"), 0,
                    listOf(
                        "Correct! a = (5 - 3)/(5 + 3) × 10 = (2/8) × 10 = 2.5 m/s².",
                        "Misconception: Divide net force (20 N) by TOTAL mass (8 kg), not 4 kg.",
                        "Misconception: Only free-falling bodies accelerate at full g.",
                        "Misconception: Check numerator: (5 - 3)g = 20 N, 20 / 8 = 2.5."
                    ), "2. Work-Energy Theorem", "Forces & Motion"
                ),
                mcq(
                    "q_fmech_4", "Work done by centripetal force on a satellite in circular orbit is:",
                    listOf("Maximum", "Zero", "Negative", "Equal to mv²"), 1,
                    listOf(
                        "Misconception: Force is perpendicular (90°) to displacement at every instant!",
                        "Correct! W = F·s·cos(90°) = 0.",
                        "Misconception: Negative work requires angle > 90°.",
                        "Misconception: Centripetal force changes direction, not kinetic energy."
                    ), "2. Work-Energy Theorem", "Forces & Motion"
                ),
                mcq(
                    "q_fmech_5", "If kinetic energy of a body increases by 4×, its linear momentum changes by:",
                    listOf("4×", "2×", "16×", "√2×"), 1,
                    listOf(
                        "Misconception: K = p²/(2m), so p = √(2mK) scales as √K, not linearly!",
                        "Correct! √4 = 2× increase in momentum.",
                        "Misconception: You squared 4 instead of taking square root.",
                        "Misconception: √2× happens when K doubles."
                    ), "2. Work-Energy Theorem", "Forces & Motion"
                )
            )
        ),
        buildChapter(
            code = "F-ATOM.1",
            title = "Atomic Structure & Quantum Orbitals",
            grade = AcademyGrade.FOUNDATION,
            subject = ScienceMathSubject.CHEMISTRY,
            topicTag = "Atomic Structure",
            summary = "JEE/NEET Foundation: Bohr's hydrogen spectrum, de Broglie wavelength, quantum numbers (n, l, m, s), and Aufbau filling.",
            concepts = listOf(
                "1. Bohr Hydrogen Energy Levels" to "E_n = -13.6 / n² eV. Ground state n=1 is -13.6 eV; n=2 is -3.4 eV; ionization energy = +13.6 eV.",
                "2. Four Quantum Numbers" to "n (shell), l (subshell 0..n-1: s,p,d,f), m (-l..+l), s (±½). Pauli Exclusion: no two electrons share all 4 quantum numbers.",
                "3. (n + l) Aufbau Rule" to "Orbitals fill in ascending (n + l) order; e.g., 4s (4+0=4) fills before 3d (3+2=5)."
            ),
            formulas = listOf(
                "E_n = -13.6 · (Z² / n²) eV",
                "de Broglie Wavelength: λ = h / (mv)",
                "Max electrons in shell n = 2n²  |  in subshell l = 2(2l + 1)"
            ),
            diagram = "  n=3: -1.51 eV ─────────────\n  n=2: -3.40 eV ─────────────  (ΔE = 10.2 eV for 2 → 1 Lyman)\n  n=1: -13.6 eV ═════════════",
            examples = listOf(
                WorkedExample(
                    title = "Comparing 4s and 3d Energy",
                    problem = "Why does 4s fill before 3d in potassium (Z=19)?",
                    steps = listOf("For 4s: n + l = 4 + 0 = 4", "For 3d: n + l = 3 + 2 = 5", "Lower (n + l) has lower energy → 4s fills first."),
                    finalAnswer = "4s has lower (n + l) = 4 < 5"
                )
            ),
            ytQuery = "IIT JEE NEET Atomic Structure Quantum Numbers Bohr Model lecture",
            ytVideoId = "cKzh5yeUcJc",
            quiz = listOf(
                mcq(
                    "q_fatom_1", "What is the energy of an electron in the n = 2 orbit of a Hydrogen atom?",
                    listOf("-13.6 eV", "-3.4 eV", "-6.8 eV", "+3.4 eV"), 1,
                    listOf(
                        "Misconception: -13.6 eV is n = 1 ground state.",
                        "Correct! E₂ = -13.6 / 2² = -13.6 / 4 = -3.4 eV.",
                        "Misconception: Divide by n² (4), not n (2)!",
                        "Misconception: Bound atomic electrons always have NEGATIVE total energy."
                    ), "1. Bohr Hydrogen Energy Levels", "Atomic Structure"
                ),
                mcq(
                    "q_fatom_2", "Which set of quantum numbers (n, l, m, s) is IMPOSSIBLE?",
                    listOf("(3, 2, -2, +½)", "(2, 2, 0, -½)", "(4, 0, 0, +½)", "(3, 1, +1, -½)"), 1,
                    listOf(
                        "Misconception: 3d orbital (n=3, l=2, m=-2) is completely valid.",
                        "Correct! l can only range from 0 to (n - 1); for n=2, l cannot be 2!",
                        "Misconception: 4s orbital (n=4, l=0, m=0) is valid.",
                        "Misconception: 3p orbital (n=3, l=1, m=+1) is valid."
                    ), "2. Four Quantum Numbers", "Atomic Structure"
                ),
                mcq(
                    "q_fatom_3", "How many maximum electrons can occupy the d-subshell (l = 2)?",
                    listOf("6", "10", "14", "2"), 1,
                    listOf(
                        "Misconception: 6 is for p-subshell (l=1).",
                        "Correct! 2(2l + 1) = 2(5) = 10 electrons across 5 d-orbitals.",
                        "Misconception: 14 is for f-subshell (l=3).",
                        "Misconception: 2 is for s-subshell (l=0)."
                    ), "2. Four Quantum Numbers", "Atomic Structure"
                ),
                mcq(
                    "q_fatom_4", "According to (n + l) rule, which orbital fills FIRST?",
                    listOf("3d", "4p", "4s", "5s"), 2,
                    listOf(
                        "Misconception: 3d has n+l = 5, higher than 4s (4).",
                        "Misconception: 4p has n+l = 5.",
                        "Correct! 4s has the lowest n+l = 4 + 0 = 4.",
                        "Misconception: 5s has n+l = 5."
                    ), "3. (n + l) Aufbau Rule", "Atomic Structure"
                ),
                mcq(
                    "q_fatom_5", "If a particle's momentum doubles, its de Broglie wavelength λ:",
                    listOf("Doubles", "Halves", "Stays constant", "Quadruples"), 1,
                    listOf(
                        "Misconception: λ = h/p is INVERSELY proportional to momentum p.",
                        "Correct! Doubling p halves λ.",
                        "Misconception: Higher momentum means shorter matter wavelength.",
                        "Misconception: λ scales as 1/p, not p²."
                    ), "1. Bohr Hydrogen Energy Levels", "Atomic Structure"
                )
            )
        ),
        buildChapter(
            code = "F-CALC.1",
            title = "Calculus & Trigonometry Essentials",
            grade = AcademyGrade.FOUNDATION,
            subject = ScienceMathSubject.MATHEMATICS,
            topicTag = "Calculus",
            summary = "JEE/KCET Foundation bridge: L'Hôpital's Rule, integration by parts (ILATE), and trigonometric substitution shortcuts.",
            concepts = listOf(
                "1. L'Hôpital's Rule" to "For 0/0 or ∞/∞ indeterminate limits, lim f(x)/g(x) = lim f'(x)/g'(x). Never use it unless the form is truly indeterminate!",
                "2. Integration by Parts (ILATE)" to "∫ u dv = uv - ∫ v du. Pick u in priority order: Inverse trig, Log, Algebraic, Trig, Exponential.",
                "3. King's Property of Definite Integrals" to "∫[a to b] f(x)dx = ∫[a to b] f(a + b - x)dx simplifies symmetric trig integrals in two lines!"
            ),
            formulas = listOf(
                "L'Hôpital (0/0): lim f(x)/g(x) = lim f'(x)/g'(x)",
                "∫ u·dv = u·v - ∫ v·du  (ILATE priority)",
                "∫₀^(π/2) sinⁿx / (sinⁿx + cosⁿx) dx = π / 4"
            ),
            diagram = "  ILATE Priority for u:   [I]nverse → [L]og → [A]lgebraic → [T]rig → [E]xponential",
            examples = listOf(
                WorkedExample(
                    title = "King's Property Shortcut",
                    problem = "Evaluate I = ∫₀^(π/2) [√sin x / (√sin x + √cos x)] dx",
                    steps = listOf(
                        "Replace x with (π/2 - x): I = ∫₀^(π/2) [√cos x / (√cos x + √sin x)] dx",
                        "Add both: 2I = ∫₀^(π/2) 1 dx = π/2 ⇒ I = π/4"
                    ),
                    finalAnswer = "π/4"
                )
            ),
            ytQuery = "IIT JEE Calculus LHopital Rule Integration by Parts ILATE lecture",
            ytVideoId = "rfG8ce4nNh0",
            quiz = listOf(
                mcq(
                    "q_fcalc_1", "Using L'Hôpital's Rule, evaluate lim(x→0) (eˣ - 1) / x:",
                    listOf("0", "1", "e", "∞"), 1,
                    listOf(
                        "Misconception: Direct plug-in gives 0/0 (indeterminate), not 0.",
                        "Correct! Differentiating top & bottom gives lim(x→0) eˣ / 1 = e⁰ = 1.",
                        "Misconception: e⁰ = 1, not e¹.",
                        "Misconception: Both numerator and denominator vanish at the same rate."
                    ), "1. L'Hôpital's Rule", "Calculus"
                ),
                mcq(
                    "q_fcalc_2", "In ∫ x · ln(x) dx using ILATE, which function should be chosen as 'u'?",
                    listOf("x", "ln(x)", "Either works identically", "x·ln(x)"), 1,
                    listOf(
                        "Misconception: Choosing u = x leaves dv = ln(x)dx which is harder to integrate.",
                        "Correct! In ILATE, Logarithmic (L) precedes Algebraic (A), so u = ln(x).",
                        "Misconception: ILATE order dramatically simplifies the remaining integral.",
                        "Misconception: Product must split into u and dv."
                    ), "2. Integration by Parts (ILATE)", "Calculus"
                ),
                mcq(
                    "q_fcalc_3", "Evaluate ∫₀^(π/2) [sin³x / (sin³x + cos³x)] dx using King's Property:",
                    listOf("π/2", "π/4", "1", "0"), 1,
                    listOf(
                        "Misconception: π/2 is 2I; remember to divide by 2!",
                        "Correct! 2I = π/2 ⇒ I = π/4.",
                        "Misconception: The integral of 1 from 0 to π/2 is π/2, then halve it.",
                        "Misconception: Integrand is strictly positive on (0, π/2)."
                    ), "3. King's Property of Definite Integrals", "Calculus"
                ),
                mcq(
                    "q_fcalc_4", "When is L'Hôpital's Rule VALID to apply?",
                    listOf("Any fraction limit", "Only for 0/0 or ∞/∞ forms", "Whenever denominator is non-zero", "Only for polynomials"), 1,
                    listOf(
                        "Misconception: Applying L'Hôpital to a non-indeterminate limit like (x+2)/(x+1) as x→0 gives the WRONG answer!",
                        "Correct! Always verify 0/0 or ∞/∞ before differentiating numerator and denominator.",
                        "Misconception: If denominator ≠ 0, just substitute directly.",
                        "Misconception: L'Hôpital works for trig, exp, and log functions too."
                    ), "1. L'Hôpital's Rule", "Calculus"
                ),
                mcq(
                    "q_fcalc_5", "Find ∫ x · eˣ dx:",
                    listOf("x·eˣ + C", "eˣ(x - 1) + C", "eˣ(x + 1) + C", "½x²eˣ + C"), 1,
                    listOf(
                        "Misconception: Remember to subtract ∫ v du = ∫ eˣ dx = eˣ!",
                        "Correct! u=x, dv=eˣdx ⇒ x·eˣ - ∫ eˣdx = eˣ(x - 1) + C.",
                        "Misconception: Formula has a MINUS sign: uv - ∫ v du.",
                        "Misconception: Integral of a product is NOT the product of integrals!"
                    ), "2. Integration by Parts (ILATE)", "Calculus"
                )
            )
        )
    ).plus(NexoraAcademyStandardLessons.EXTRA_STANDARD_LESSONS)
        .sortedBy { it.grade.ordinal }

    fun chaptersForGrade(grade: AcademyGrade): List<AcademyChapter> =
        CHAPTERS.filter { it.grade == grade }

    val LEVEL_FINDER_QUESTIONS: List<LevelFinderQuestion> = listOf(
        LevelFinderQuestion(
            id = "lf_1",
            prompt = "Evaluate (-7) - (-12):",
            options = listOf("-19", "+5", "-5", "+19"),
            correctIndex = 1,
            weightLevel = 1
        ),
        LevelFinderQuestion(
            id = "lf_2",
            prompt = "Expand (x + 4)²:",
            options = listOf("x² + 16", "x² + 8x + 16", "x² + 4x + 16", "2x + 8"),
            correctIndex = 1,
            weightLevel = 2
        ),
        LevelFinderQuestion(
            id = "lf_3",
            prompt = "Two 8 Ω resistors are connected in PARALLEL. Equivalent resistance is:",
            options = listOf("16 Ω", "4 Ω", "8 Ω", "2 Ω"),
            correctIndex = 1,
            weightLevel = 2
        ),
        LevelFinderQuestion(
            id = "lf_4",
            prompt = "Discriminant D = b² - 4ac of x² - 6x + 9 = 0 indicates:",
            options = listOf("No real roots", "Two equal real roots", "Two distinct irrational roots", "Undefined roots"),
            correctIndex = 1,
            weightLevel = 3
        ),
        LevelFinderQuestion(
            id = "lf_5",
            prompt = "Evaluate d/dx [sin(3x)]:",
            options = listOf("cos(3x)", "3 cos(3x)", "-3 cos(3x)", "sin(3)"),
            correctIndex = 1,
            weightLevel = 4
        ),
        LevelFinderQuestion(
            id = "lf_6",
            prompt = "Minimum value of x + 9/x for x > 0 (using AM ≥ GM) is:",
            options = listOf("3", "6", "9", "18"),
            correctIndex = 1,
            weightLevel = 4
        )
    )

    fun evaluateLevelFinder(answers: Map<String, Int>): LevelFinderResult {
        var score = 0
        var weighted = 0
        LEVEL_FINDER_QUESTIONS.forEach { q ->
            if (answers[q.id] == q.correctIndex) {
                score++
                weighted += q.weightLevel
            }
        }
        val (grade, rationale) = when {
            weighted >= 15 -> AcademyGrade.FOUNDATION to "Strong algebra, physics & calculus fluency — ready for Top Foundation (JEE/NEET/KCET)!"
            weighted >= 11 -> AcademyGrade.PU_2 to "Solid Class 10–11 core — start at Senior Secondary PU 1 / PU 2 tracks."
            weighted >= 7 -> AcademyGrade.CLASS_10 to "Good middle-school foundation — dive into High School / SSLC Core (Classes 9–10)."
            weighted >= 4 -> AcademyGrade.CLASS_8 to "Growing fundamentals — start with Class 8 Identities, Force & Pressure."
            else -> AcademyGrade.CLASS_6 to "Start fresh with Tier 1 Middle School Foundations (Classes 6–7) to lock in core basics!"
        }
        return LevelFinderResult(
            recommendedGrade = grade,
            recommendedTier = grade.tier,
            score = score,
            total = LEVEL_FINDER_QUESTIONS.size,
            rationale = rationale
        )
    }

    /**
     * Generates a timed 20-question Weekly Mock Test tailored to [grade], prioritizing chapters
     * from that grade & tier first and filling with cross-topic reinforcement questions up to 20.
     */
    fun generateWeeklyMockTest(grade: AcademyGrade): WeeklyMockTest {
        val primary = CHAPTERS.filter { it.grade == grade }.flatMap { it.diagnosticQuiz }
        val sameTier = CHAPTERS.filter { it.tier == grade.tier && it.grade != grade }.flatMap { it.diagnosticQuiz }
        val broader = CHAPTERS.filter { it.tier != grade.tier }.flatMap { it.diagnosticQuiz }
        val combined = (primary + sameTier + broader).distinctBy { it.id }
        val twentyQuestions = combined.take(min(20, combined.size))
        return WeeklyMockTest(
            id = "weekly_${grade.name.lowercase()}",
            title = "Weekly Sunday Mock Test • ${grade.label}",
            grade = grade,
            durationSeconds = 20 * 60, // 20 minutes for 20 questions
            questions = twentyQuestions
        )
    }

    fun findChapterByCode(code: String): AcademyChapter? =
        CHAPTERS.firstOrNull { it.code.equals(code, ignoreCase = true) }

    fun buildTutorContextPrompt(chapter: AcademyChapter, studentQuestion: String): String = """
        [NEXORA ACADEMY PERSONAL TUTOR]
        Chapter: ${chapter.code} — ${chapter.title} (${chapter.grade.label} • ${chapter.subject.label})
        Topic Ladder: ${chapter.topicTag}
        Key Formulas:
        ${chapter.formulaSheet.joinToString("\n") { "- $it" }}

        Student Question: $studentQuestion

        Respond warmly as a structured Science & Maths teacher:
        1. Explain clearly in simple, intuitive language matching ${chapter.grade.label}.
        2. Show step-by-step reasoning and highlight the key formula used.
        3. Give one quick self-check practice question at the end.
    """.trimIndent()

    fun buildReviewMistakesPrompt(
        testTitle: String,
        score: Int,
        total: Int,
        missedQuestions: List<Pair<DiagnosticMcqQuestion, Int>>
    ): String {
        val summary = missedQuestions.take(6).joinToString("\n") { (q, chosen) ->
            val pickedText = q.options.getOrElse(chosen) { "Skipped" }
            val rightText = q.options.getOrElse(q.correctIndex) { "" }
            "- [${q.topicTag}] Q: ${q.prompt} | Picked: $pickedText | Correct: $rightText"
        }
        return """
            [NEXORA ACADEMY — WEEKLY TEST MISTAKE REVIEW]
            Test: $testTitle | Score: $score / $total
            Missed Questions:
            $summary

            Please act as my Science & Maths mentor:
            1. Diagnose the root concept gaps behind these mistakes.
            2. Walk through the correct step-by-step solution for each missed question.
            3. Give me a focused 15-minute revision plan before next Sunday's test.
        """.trimIndent()
    }

    private fun buildChapter(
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
                searchQuery = "${grade.label} $title solved examples numericals",
                embedVideoId = ytVideoId
            )
        ),
        diagnosticQuiz = quiz
    )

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
