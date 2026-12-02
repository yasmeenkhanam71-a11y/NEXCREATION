package com.example.ui.screens.study

import androidx.compose.ui.graphics.Color

/**
 * Data Model for a Specific Lesson / Chapter in a Degree or Grade
 */
data class GradeLesson(
    val id: String,
    val title: String,
    val subject: String,
    val estimatedMinutes: Int,
    val keyConcepts: List<String>,
    val summaryNotes: String,
    val formulaOrTakeaway: String,
    val practiceQuestions: List<String>
)

/**
 * Degree / Grade Model covering all global academic levels
 */
data class AcademicDegree(
    val id: String,
    val code: String,
    val name: String,
    val category: String, // "School (1-10)", "Senior Secondary (11-12)", "Undergraduate (UG)", "Postgraduate (PG)", "Doctoral (PhD)", "Professional Certs"
    val field: String,
    val iconEmoji: String,
    val color: Color,
    val description: String,
    val lessons: List<GradeLesson>
)

/**
 * Global Degrees & Grade Lessons Catalog for NEXORA AI by S.K AI TECH.
 * Features comprehensive coverage from Primary/Grade 1 to 12, to UG, PG, PhD, and Global Certifications.
 */
object WorldDegreesCatalog {

    val degrees: List<AcademicDegree> = listOf(
        // ==================== 1. SCHOOL & SECONDARY ====================
        AcademicDegree(
            id = "grade_10_secondary",
            code = "Grade 10",
            name = "10th Standard / Matriculation / SSLC / CBSE",
            category = "School (1-10)",
            field = "Secondary Education",
            iconEmoji = "🎒",
            color = Color(0xFF6366F1),
            description = "Complete board exam curriculum covering Quadratic Equations, Optics, Chemical Reactions, and Heredity.",
            lessons = listOf(
                GradeLesson(
                    id = "g10_math_quad",
                    title = "Quadratic Equations & Arithmetic Progressions",
                    subject = "Mathematics",
                    estimatedMinutes = 45,
                    keyConcepts = listOf("Quadratic Formula: x = (-b ± √(b² - 4ac)) / 2a", "Nature of roots (Discriminant D)", "AP nth term: a_n = a + (n-1)d", "Sum of n terms: S_n = n/2 * (2a + (n-1)d)"),
                    summaryNotes = "A quadratic equation is of form ax² + bx + c = 0. If D > 0, two distinct real roots exist. If D = 0, equal real roots. If D < 0, complex roots.",
                    formulaOrTakeaway = "D = b² - 4ac; Real & Distinct if D > 0.",
                    practiceQuestions = listOf("Solve 2x² - 7x + 3 = 0 using quadratic formula.", "Find the 20th term of AP: 4, 9, 14, 19...")
                ),
                GradeLesson(
                    id = "g10_phy_light",
                    title = "Light: Reflection & Refraction (Ray Optics)",
                    subject = "Physics",
                    estimatedMinutes = 50,
                    keyConcepts = listOf("Mirror formula: 1/f = 1/v + 1/u", "Lens formula: 1/f = 1/v - 1/u", "Snell's Law: n₁ sin θ₁ = n₂ sin θ₂", "Power of Lens: P = 1 / f (in meters)"),
                    summaryNotes = "Concave mirrors form real/inverted images except when object is between pole and focus. Convex lenses converge light; concave lenses diverge light.",
                    formulaOrTakeaway = "1/f = 1/v + 1/u for spherical mirrors.",
                    practiceQuestions = listOf("A concave mirror of focal length 15cm forms an image at 30cm. Find object distance.", "State Snell's Law and calculate refractive index.")
                ),
                GradeLesson(
                    id = "g10_chem_rxn",
                    title = "Chemical Reactions & Periodic Classification",
                    subject = "Chemistry",
                    estimatedMinutes = 40,
                    keyConcepts = listOf("Types of Reactions: Combination, Decomposition, Displacement, Redox", "Oxidation vs Reduction (OIL RIG)", "Periodic Trends: Electronegativity, Ionization Energy"),
                    summaryNotes = "Balancing chemical equations adheres to conservation of mass. Periodic trends repeat across periods and down groups due to electron shielding.",
                    formulaOrTakeaway = "Redox: Oxidation is loss of electrons; Reduction is gain.",
                    practiceQuestions = listOf("Balance: Fe + H2O -> Fe3O4 + H2.", "Why does atomic radius decrease across a period?")
                )
            )
        ),

        // ==================== 2. SENIOR SECONDARY (11-12) ====================
        AcademicDegree(
            id = "grade_12_science",
            code = "Grade 12 Science",
            name = "12th Standard / PUC / CBSE PCMB",
            category = "Senior Secondary (11-12)",
            field = "Science (PCMB)",
            iconEmoji = "🔬",
            color = Color(0xFF06B6D4),
            description = "Calculus, Integrals, Electromagnetic Induction, Organic Aldehydes, and Genetics.",
            lessons = listOf(
                GradeLesson(
                    id = "g12_calc_int",
                    title = "Calculus: Definite & Indefinite Integrals",
                    subject = "Mathematics",
                    estimatedMinutes = 60,
                    keyConcepts = listOf("Integration by parts: ∫ u v dx = u ∫ v dx - ∫ (u' ∫ v dx) dx", "Substitution method", "Fundamental Theorem of Calculus", "Area under curve"),
                    summaryNotes = "Integration computes accumulation of quantities and areas. Fundamental Theorem connects differentiation and integration.",
                    formulaOrTakeaway = "∫ x^n dx = (x^(n+1))/(n+1) + C",
                    practiceQuestions = listOf("Evaluate ∫ x * e^(2x) dx using integration by parts.", "Find the area bounded by y = x² and y = 4.")
                ),
                GradeLesson(
                    id = "g12_phy_emi",
                    title = "Electromagnetic Induction & Alternating Current",
                    subject = "Physics",
                    estimatedMinutes = 55,
                    keyConcepts = listOf("Faraday's Law of Induction: ε = -dΦ/dt", "Lenz's Law & Conservation of Energy", "Self and Mutual Inductance", "LCR Series Resonance: ω = 1/√(LC)"),
                    summaryNotes = "Changing magnetic flux induces an electromotive force (EMF). In AC circuits, impedance Z = √(R² + (X_L - X_C)²).",
                    formulaOrTakeaway = "Resonant frequency: f₀ = 1 / (2π √(LC))",
                    practiceQuestions = listOf("State Lenz's law and explain its origin in energy conservation.", "Derive impedance for a series LCR AC circuit.")
                )
            )
        ),

        // ==================== 3. UNDERGRADUATE (UG) ====================
        AcademicDegree(
            id = "btech_cse",
            code = "B.Tech CSE",
            name = "Bachelor of Technology in Computer Science",
            category = "Undergraduate (UG)",
            field = "Engineering & Technology",
            iconEmoji = "💻",
            color = Color(0xFF3B82F6),
            description = "Operating Systems, Distributed Systems, Data Structures & Algorithms, and Compiler Design.",
            lessons = listOf(
                GradeLesson(
                    id = "btech_os_sync",
                    title = "Operating Systems: Concurrency, Semaphores & Deadlocks",
                    subject = "Computer Science",
                    estimatedMinutes = 50,
                    keyConcepts = listOf("Critical Section Problem", "Peterson's Algorithm", "Counting & Binary Semaphores", "Banker's Algorithm for Deadlock Avoidance"),
                    summaryNotes = "Deadlock requires 4 simultaneous conditions: Mutual Exclusion, Hold and Wait, No Preemption, and Circular Wait. Semaphores control concurrent thread access.",
                    formulaOrTakeaway = "Deadlock Prevention: Break circular wait by ordering resources.",
                    practiceQuestions = listOf("Implement a producer-consumer problem using binary semaphores.", "Explain Banker's safety algorithm with a resource allocation matrix.")
                ),
                GradeLesson(
                    id = "btech_dsa_dp",
                    title = "Algorithms: Dynamic Programming & Bellman-Ford",
                    subject = "Computer Science",
                    estimatedMinutes = 60,
                    keyConcepts = listOf("Overlapping Subproblems & Optimal Substructure", "0/1 Knapsack", "Longest Common Subsequence (LCS)", "Shortest Path with Negative Edges"),
                    summaryNotes = "DP trades memory for time via memoization or tabulation. Bellman-Ford detects negative weight cycles in O(V*E) time.",
                    formulaOrTakeaway = "Knapsack DP relation: dp[i][w] = max(dp[i-1][w], val[i-1] + dp[i-1][w-wt[i-1]])",
                    practiceQuestions = listOf("Derive the state transition equation for Longest Common Subsequence.", "How does Bellman-Ford identify negative weight cycles?")
                ),
                GradeLesson(
                    id = "btech_db_acid",
                    title = "Database Systems: B+ Trees, Concurrency & ACID",
                    subject = "Computer Science",
                    estimatedMinutes = 45,
                    keyConcepts = listOf("ACID Properties: Atomicity, Consistency, Isolation, Durability", "Two-Phase Locking (2PL)", "B+ Tree indexing fan-out", "Write-Ahead Logging (WAL)"),
                    summaryNotes = "B+ trees keep data sorted and allow logarithmic searches, insertions, and deletions with high fanout for disk page efficiency.",
                    formulaOrTakeaway = "B+ Tree node capacity: M-1 keys, M pointers per node.",
                    practiceQuestions = listOf("Differentiate between strict 2PL and rigorous 2PL.", "Explain WAL protocol and ARIES recovery algorithm.")
                )
            )
        ),
        AcademicDegree(
            id = "mbbs_medicine",
            code = "MBBS",
            name = "Bachelor of Medicine & Bachelor of Surgery",
            category = "Undergraduate (UG)",
            field = "Medicine & Health Sciences",
            iconEmoji = "🩺",
            color = Color(0xFF10B981),
            description = "Clinical Anatomy, Physiology, Pathology, Pharmacology, and Cardiovascular Medicine.",
            lessons = listOf(
                GradeLesson(
                    id = "mbbs_cardio_cycle",
                    title = "Cardiovascular Physiology: Cardiac Cycle & ECG Mechanics",
                    subject = "Medical Physiology",
                    estimatedMinutes = 55,
                    keyConcepts = listOf("Ventricular systole & diastole phases", "Wiggers diagram correlation", "P-QRS-T wave cardiac vector", "Frank-Starling Law of the Heart"),
                    summaryNotes = "The cardiac cycle orchestrates isovolumetric contraction, ventricular ejection, isovolumetric relaxation, and ventricular filling. P wave represents atrial depolarization; QRS represents ventricular depolarization.",
                    formulaOrTakeaway = "Cardiac Output = Stroke Volume × Heart Rate (CO = SV × HR)",
                    practiceQuestions = listOf("Interpret ST-elevation and pathological Q waves in Acute Myocardial Infarction.", "Trace the pressure changes in the left ventricle during the Wiggers diagram cycle.")
                ),
                GradeLesson(
                    id = "mbbs_patho_inflam",
                    title = "General Pathology: Acute & Chronic Inflammation",
                    subject = "Pathology",
                    estimatedMinutes = 50,
                    keyConcepts = listOf("Vascular changes: Vasodilation & Increased permeability", "Cellular events: Margination, Rolling, Adhesion, Transmigration", "Chemical Mediators: Histamine, Prostaglandins, Cytokines", "Granulomatous inflammation"),
                    summaryNotes = "Acute inflammation is characterized by exudation of fluid and neutrophil emigration. Chronic inflammation features mononuclear infiltration (macrophages, lymphocytes) and tissue repair with fibrosis.",
                    formulaOrTakeaway = "Cardinal signs: Rubor (redness), Calor (heat), Tumor (swelling), Dolor (pain), Functio laesa.",
                    practiceQuestions = listOf("Explain leukocyte adhesion cascade molecules (Selectins & Integrins).", "Describe the histopathology of a caseating tuberculous granuloma.")
                )
            )
        ),
        AcademicDegree(
            id = "bba_bcom",
            code = "B.Com / BBA",
            name = "Bachelor of Commerce / Business Administration",
            category = "Undergraduate (UG)",
            field = "Commerce & Management",
            iconEmoji = "📊",
            color = Color(0xFFF59E0B),
            description = "Corporate Financial Accounting, Cost Auditing, Business Law, and Working Capital Management.",
            lessons = listOf(
                GradeLesson(
                    id = "bcom_fin_acc",
                    title = "Financial Statements: Balance Sheet & Cash Flow Statement",
                    subject = "Accounting",
                    estimatedMinutes = 45,
                    keyConcepts = listOf("Accounting Equation: Assets = Liabilities + Equity", "Cash Flow from Operating, Investing, and Financing activities", "Accrual vs Cash Accounting", "Depreciation Methods (SLM vs WDV)"),
                    summaryNotes = "Financial statements communicate financial position and operating performance. Indirect cash flow adjusts net income for non-cash expenses and working capital changes.",
                    formulaOrTakeaway = "Assets = Liabilities + Owner's Equity.",
                    practiceQuestions = listOf("Prepare a Cash Flow Statement from operating activities using the indirect method.", "Differentiate Straight Line Method vs Written Down Value method.")
                )
            )
        ),

        // ==================== 4. POSTGRADUATE (PG) ====================
        AcademicDegree(
            id = "mtech_ai",
            code = "M.Tech AI",
            name = "Master of Technology in Artificial Intelligence & Robotics",
            category = "Postgraduate (PG)",
            field = "Advanced Engineering",
            iconEmoji = "🧠",
            color = Color(0xFF8B5CF6),
            description = "Transformer Architectures, Diffusion Models, Reinforcement Learning (PPO), and Distributed Training.",
            lessons = listOf(
                GradeLesson(
                    id = "mtech_trans_attn",
                    title = "Deep Learning: Multi-Head Scaled Dot-Product Attention",
                    subject = "Artificial Intelligence",
                    estimatedMinutes = 60,
                    keyConcepts = listOf("Attention(Q, K, V) = softmax(QK^T / √d_k) V", "Positional Encodings (RoPE & Sinusoidal)", "KV Caching & FlashAttention GPU memory IO", "LayerNorm & Residual Connections"),
                    summaryNotes = "Transformers replace recurrence with self-attention, allowing global contextual modeling in parallel. Multi-head attention projects queries, keys, and values into subspaces.",
                    formulaOrTakeaway = "Attention(Q, K, V) = softmax(Q K^T / √d_k) V",
                    practiceQuestions = listOf("Why is the dot-product divided by √d_k in scaled attention?", "Explain FlashAttention tiled SRAM kernel optimizations.")
                ),
                GradeLesson(
                    id = "mtech_rl_ppo",
                    title = "Reinforcement Learning: Proximal Policy Optimization (PPO)",
                    subject = "Robotics & Control",
                    estimatedMinutes = 55,
                    keyConcepts = listOf("Policy Gradient Theorem", "Generalized Advantage Estimation (GAE)", "Clipping objective: L^CLIP(θ)", "Actor-Critic Network architecture"),
                    summaryNotes = "PPO ensures stable policy updates by clipping the probability ratio, preventing disastrously large gradient steps in reinforcement learning.",
                    formulaOrTakeaway = "L^CLIP = E[ min(r_t(θ) Â_t, clip(r_t(θ), 1-ε, 1+ε) Â_t) ]",
                    practiceQuestions = listOf("Derive the clipped surrogate objective for PPO.", "How does GAE balance bias and variance in policy updates?")
                )
            )
        ),
        AcademicDegree(
            id = "mba_global",
            code = "MBA",
            name = "Master of Business Administration",
            category = "Postgraduate (PG)",
            field = "Management & Strategy",
            iconEmoji = "💼",
            color = Color(0xFFEC4899),
            description = "Corporate Valuation (DCF), Venture Capital, Supply Chain Operations, and Strategic Leadership.",
            lessons = listOf(
                GradeLesson(
                    id = "mba_val_dcf",
                    title = "Corporate Finance: Discounted Cash Flow (DCF) Valuation",
                    subject = "Corporate Finance",
                    estimatedMinutes = 50,
                    keyConcepts = listOf("Unlevered Free Cash Flow (UFCF) forecasting", "Weighted Average Cost of Capital (WACC)", "Terminal Value: Gordon Growth vs Exit Multiple", "Enterprise Value to Equity Value Bridge"),
                    summaryNotes = "DCF discounts projected cash flows to present value using WACC. Enterprise value represents the total operating value of the business before adjusting for net debt.",
                    formulaOrTakeaway = "WACC = (E/V × Re) + (D/V × Rd × (1 - Tc))",
                    practiceQuestions = listOf("Calculate WACC given Beta=1.2, Rf=4%, MRP=5.5%, Debt/Equity=0.4, Tax=25%.", "How sensitive is terminal value to a 1% change in perpetual growth rate?")
                )
            )
        ),
        AcademicDegree(
            id = "md_cardio",
            code = "MD / MS",
            name = "Doctor of Medicine (MD) / Master of Surgery (MS)",
            category = "Postgraduate (PG)",
            field = "Advanced Medicine",
            iconEmoji = "💉",
            color = Color(0xFF14B8A6),
            description = "Interventional Cardiology, Critical Care Protocols, Neurosurgery, and Evidence-Based Therapeutics.",
            lessons = listOf(
                GradeLesson(
                    id = "md_acs_proto",
                    title = "Cardiology: Acute Coronary Syndrome (ACS) Management",
                    subject = "Internal Medicine",
                    estimatedMinutes = 60,
                    keyConcepts = listOf("STEMI vs NSTEMI diagnostic criteria", "Dual Antiplatelet Therapy (DAPT)", "Primary Percutaneous Coronary Intervention (PCI) window (<90 mins)", "TIMI and GRACE risk scores"),
                    summaryNotes = "Door-to-balloon time of <90 minutes is vital for STEMI. High-sensitivity troponin assays differentiate unstable angina from NSTEMI.",
                    formulaOrTakeaway = "Primary PCI door-to-balloon target: <90 minutes.",
                    practiceQuestions = listOf("Outline the immediate medical stabilization protocol for acute anterior wall STEMI.", "Compare efficacy and bleeding risks of Ticagrelor vs Clopidogrel in ACS.")
                )
            )
        ),

        // ==================== 5. DOCTORAL & RESEARCH ====================
        AcademicDegree(
            id = "phd_research",
            code = "PhD / Post-Doc",
            name = "Doctor of Philosophy & Post-Doctoral Fellowship",
            category = "Doctoral (PhD)",
            field = "Scientific Research & Academia",
            iconEmoji = "🎓",
            color = Color(0xFFFFD700),
            description = "Research Methodology, Hypothesis Testing, Peer-Reviewed Publication (IEEE/Nature), and Patent Drafting.",
            lessons = listOf(
                GradeLesson(
                    id = "phd_stat_hypo",
                    title = "Research Methodology: Statistical Hypothesis & p-Values",
                    subject = "Scientific Methodology",
                    estimatedMinutes = 55,
                    keyConcepts = listOf("Null vs Alternative Hypothesis (H0 vs H1)", "Type I (α) and Type II (β) errors", "ANOVA, Chi-square & Non-parametric tests", "Effect size (Cohen's d) and Power analysis (1-β)"),
                    summaryNotes = "Statistical significance (p < 0.05) must be corroborated with effect size and replicability. Power analysis determines minimum required sample size to avoid Type II errors.",
                    formulaOrTakeaway = "Power = 1 - β; Cohen's d = (μ1 - μ2) / s_pooled",
                    practiceQuestions = listOf("Explain Bonferroni correction for family-wise error rate in multiple hypothesis testing.", "Construct a complete research proposal methodology for a controlled clinical trial.")
                )
            )
        ),

        // ==================== 6. GLOBAL PROFESSIONAL CERTS ====================
        AcademicDegree(
            id = "global_certs",
            code = "USMLE / GATE / UPSC / CA",
            name = "Global Competitive & Professional Credentials",
            category = "Professional Certs",
            field = "Competitive Exams",
            iconEmoji = "🏆",
            color = Color(0xFFEF4444),
            description = "High-Yield Question Banks, Time-Management Strategies, Negative Marking Avoidance, and Mock Simulators.",
            lessons = listOf(
                GradeLesson(
                    id = "cert_usmle_step1",
                    title = "USMLE Step 1: High-Yield Biochemical Genetics & Pharmacology",
                    subject = "Medical Licensing",
                    estimatedMinutes = 60,
                    keyConcepts = listOf("Lysosomal Storage Diseases (Tay-Sachs, Gaucher, Fabry)", "Cytochrome P450 Inducers and Inhibitors", "Autosomal Recessive vs Dominant pedigrees", "Hardy-Weinberg equilibrium"),
                    summaryNotes = "USMLE Step 1 tests fundamental mechanisms through multi-step clinical vignettes. Recognize hallmark enzyme deficiencies and histopathological signs.",
                    formulaOrTakeaway = "Hardy-Weinberg: p² + 2pq + q² = 1; p + q = 1",
                    practiceQuestions = listOf("A 6-month-old presents with cherry-red macular spot and motor regression. Identify the defective enzyme.", "List top 5 CYP450 inducers using mnemonic.")
                )
            )
        )
    )
}
