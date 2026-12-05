package com.example.ui.screens.platform

data class LessonQuestionAnswer(
    val question: String,
    val answer: String,
    val keyTakeaway: String
)

/**
 * Expanded Science, Mathematics, CS & Engineering Open Textbook Collection
 * + Per-Lesson Quiz & Q&A Engine guaranteeing every chapter in NEXORA Academy
 * has interactive graded quizzes and active-recall Question & Answer drills.
 */
object NexoraAcademyScienceMathExpansion {

    val extraBooks: List<AcademyBook> = listOf(
        // ==================== MATHEMATICS EXPANSION ====================
        AcademyBook(
            key = "openstax_prealgebra_2e",
            title = "Prealgebra 2e",
            authors = "Lynn Marecek, MaryAnne Anthony-Smith & Andrea Honeycutt Mathis",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2020,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/prealgebra-2e",
            license = "CC BY 4.0",
            attribution = "Lynn Marecek et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Builds core arithmetic and algebraic readiness: integers, fractions, decimals, ratios, percentages, linear equations, and introductory geometry.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "Whole Numbers, Integers & Order of Operations", "PEMDAS / BODMAS   |   a(b + c) = ab + ac", "Applies integer arithmetic, absolute value, exponents, and distributive properties to evaluate multi-step numeric expressions."),
                AcademyChapter(2, "Fractions, Ratios & Proportions", "a/b = c/d  ⇔  a·d = b·c", "Simplifies rational expressions, converts between fractions/decimals/percents, and solves real-world unit-rate proportion problems."),
                AcademyChapter(3, "Solving Linear Equations", "ax + b = c  ⇒  x = (c - b) / a", "Uses addition and division properties of equality to isolate variables and translate word statements into algebraic models.")
            )
        ),
        AcademyBook(
            key = "openstax_elementary_algebra_2e",
            title = "Elementary Algebra 2e",
            authors = "Lynn Marecek & MaryAnne Anthony-Smith",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2020,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/elementary-algebra-2e",
            license = "CC BY 4.0",
            attribution = "Lynn Marecek & MaryAnne Anthony-Smith, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Covers linear equations, inequalities, graphing lines, systems of equations, polynomials, factoring, and rational expressions.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "Linear Equations & Inequalities", "y = mx + b   |   m = (y₂ - y₁) / (x₂ - x₁)", "Graphs two-variable linear relationships, computes slope and intercepts, and represents solution sets on number lines."),
                AcademyChapter(2, "Systems of Linear Equations", "Substitution & Elimination   |   Unique / Infinite / No Solution", "Solves 2×2 systems graphically and algebraically for mixture, motion, and break-even problems."),
                AcademyChapter(3, "Polynomials & Factoring", "a² - b² = (a - b)(a + b)   |   ax² + bx + c = 0", "Performs polynomial arithmetic, factors trinomials by grouping, and applies the zero-product property.")
            )
        ),
        AcademyBook(
            key = "openstax_intermediate_algebra_2e",
            title = "Intermediate Algebra 2e",
            authors = "Lynn Marecek & Andrea Honeycutt Mathis",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2020,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/intermediate-algebra-2e",
            license = "CC BY 4.0",
            attribution = "Lynn Marecek & Andrea Honeycutt Mathis, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Advances algebraic mastery into rational functions, radical equations, complex numbers, quadratic formulas, exponential/logarithmic equations, and conic sections.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "Radicals & Complex Numbers", "i² = -1   |   (a + bi)(a - bi) = a² + b²", "Simplifies nth roots, rationalizes denominators, and computes arithmetic in the complex plane."),
                AcademyChapter(2, "Quadratic Equations & Parabolas", "x = (-b ± √(b² - 4ac)) / (2a)", "Uses completing the square, discriminant analysis, and vertex form y = a(x - h)² + k to model trajectories."),
                AcademyChapter(3, "Exponential & Logarithmic Functions", "log_b(xy) = log_b(x) + log_b(y)   |   b^(log_b x) = x", "Solves compound interest, radioactive decay, and logarithmic scale equations.")
            )
        ),
        AcademyBook(
            key = "openstax_college_algebra_2e",
            title = "College Algebra 2e",
            authors = "Jay Abramson et al.",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2021,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/college-algebra-2e",
            license = "CC BY 4.0",
            attribution = "Jay Abramson et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "University college algebra covering functions, transformations, polynomial/rational asymptotes, matrices, determinants, sequences, and binomial theorem.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "Functions, Domain & Transformations", "(f ∘ g)(x) = f(g(x))   |   f⁻¹(f(x)) = x", "Analyzes function symmetry, rate of change, composition, invertibility, and piecewise definitions."),
                AcademyChapter(2, "Polynomial & Rational Asymptotes", "P(x) = Q(x)·D(x) + R(x)   (Division Algorithm)", "Applies synthetic division, Rational Root Theorem, and horizontal/vertical asymptote analysis."),
                AcademyChapter(3, "Matrices, Sequences & Series", "det(A) = ad - bc   |   S_n = a₁(1 - rⁿ)/(1 - r)", "Solves linear systems with Gaussian elimination and evaluates arithmetic/geometric sums.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_linear_algebra",
            title = "Linear Algebra (MIT 18.06)",
            authors = "Gilbert Strang (MIT Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "MIT OCW 18.06",
            publicationYear = 2020,
            readingFormat = "MIT OCW Lectures, Notes & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/18-06-linear-algebra-spring-2010/",
            license = "CC BY-NC-SA 4.0",
            attribution = "Gilbert Strang — MIT OpenCourseWare 18.06 (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Vector spaces, Gaussian elimination, LU/QR factorization, orthogonality, least squares, determinants, eigenvalues, eigenvectors, and Singular Value Decomposition (SVD).",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "Vector Spaces & Four Fundamental Subspaces", "dim(Col A) + dim(Null A) = n   (Rank-Nullity)", "Connects column space, row space, nullspace, and left nullspace to existence and uniqueness of Ax = b."),
                AcademyChapter(2, "Orthogonality, Projections & Least Squares", "AᵀA x̂ = Aᵀb   |   QᵀQ = I", "Applies Gram-Schmidt orthogonalization and projection matrices to fit overdetermined scientific datasets."),
                AcademyChapter(3, "Eigenvalues, Diagonalization & SVD", "A v = λ v   |   A = U Σ Vᵀ", "Decomposes linear operators into principal directions powering stability analysis, PCA, and machine learning.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_differential_equations",
            title = "Differential Equations (MIT 18.03)",
            authors = "Arthur Mattuck, Haynes Miller & Jeremy Orloff",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW 18.03",
            publicationYear = 2019,
            readingFormat = "MIT OCW Course Notes & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/18-03-differential-equations-spring-2010/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 18.03 Differential Equations (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "First-order ODEs, integrating factors, damped harmonic oscillators, Laplace transforms, Fourier series, phase portraits, and nonlinear stability.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "First-Order ODEs & Integrating Factors", "dy/dx + P(x)y = Q(x)   |   μ(x) = e^(∫P dx)", "Solves separable, linear, and autonomous equations with slope fields and Euler numerical approximation."),
                AcademyChapter(2, "Second-Order Linear Systems & Resonance", "m x'' + b x' + k x = F₀ cos(ωt)", "Classifies underdamped, critically damped, and overdamped oscillations alongside forced resonance."),
                AcademyChapter(3, "Laplace Transforms & Phase Planes", "L{f'(t)} = s F(s) - f(0)   |   x' = A x", "Transforms differential equations into algebraic domain and analyzes saddle, spiral, and node equilibria.")
            )
        ),
        AcademyBook(
            key = "open_discrete_mathematics",
            title = "Discrete Mathematics: An Open Introduction",
            authors = "Oscar Levin",
            publisher = "Open Textbook Library",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "4th Edition",
            publicationYear = 2024,
            readingFormat = "Web, PDF & Interactive Exercises",
            sourceUrl = "https://discrete.openmathbooks.org/",
            license = "CC BY-SA 4.0",
            attribution = "Oscar Levin — Discrete Mathematics: An Open Introduction (CC BY-SA 4.0).",
            canRedistributeLocally = true,
            description = "Accessible discrete mathematics covering propositional logic, combinatorics, recurrence relations, graph coloring, planar graphs, and mathematical proof techniques.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(1, "Counting, Permutations & Combinations", "C(n, k) = n! / (k!(n - k)!)", "Applies additive/multiplicative principles, stars-and-bars, and inclusion-exclusion to combinatorial problems."),
                AcademyChapter(2, "Sequences & Recurrence Relations", "a_n = c₁ a_{n-1} + c₂ a_{n-2}", "Solves closed-form recurrences using characteristic roots and strong mathematical induction."),
                AcademyChapter(3, "Graph Theory & Trees", "∑ deg(v) = 2|E|   |   Trees: |E| = |V| - 1", "Analyzes Eulerian/Hamiltonian paths, chromatic number, bipartite matching, and planar graph duality.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_probability",
            title = "Probabilistic Systems Analysis (MIT 6.041)",
            authors = "John Tsitsiklis & Dimitri Bertsekas (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW 6.041",
            publicationYear = 2018,
            readingFormat = "MIT OCW Lectures & Notes",
            sourceUrl = "https://ocw.mit.edu/courses/6-041-probabilistic-systems-analysis-and-applied-probability-fall-2010/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 6.041 Course Materials (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Rigorous probability theory covering axioms, Bayes' rule, discrete/continuous random variables, Poisson/Markov processes, Law of Large Numbers, and Central Limit Theorem.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(1, "Probability Axioms & Bayes' Theorem", "P(A|B) = P(B|A)P(A) / P(B)", "Models conditional probability, statistical independence, and sequential Bayesian belief updating."),
                AcademyChapter(2, "Random Variables, Expectation & Variance", "Var(X) = E[X²] - (E[X])²", "Works with Binomial, Geometric, Poisson, Exponential, and Gaussian distributions and joint PDFs."),
                AcademyChapter(3, "Limit Theorems & Markov Chains", "Z_n = (S_n - nμ) / (σ√n) → N(0, 1)", "Applies Chebyshev inequality, Central Limit Theorem, and steady-state Markov transition matrices.")
            )
        ),

        // ==================== PHYSICS EXPANSION ====================
        AcademyBook(
            key = "openstax_high_school_physics",
            title = "High School Physics",
            authors = "Paul Peter Urone & Roger Hinrichs",
            publisher = "OpenStax",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "1st Edition",
            publicationYear = 2020,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/physics",
            license = "CC BY 4.0",
            attribution = "Paul Peter Urone & Roger Hinrichs, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Conceptual and algebra-based high school physics covering motion, Newton's laws, energy, waves, light, circuits, magnetism, and atomic structure.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Motion, Velocity & Acceleration", "v = v₀ + a·t   |   Δx = v₀t + ½at²", "Distinguishes scalars and vectors, interprets position/velocity graphs, and solves free-fall problems."),
                AcademyChapter(2, "Forces, Work & Energy Conservation", "F = m·a   |   E_mech = ½mv² + mgh", "Draws free-body diagrams, calculates friction, and tracks mechanical energy conservation."),
                AcademyChapter(3, "Waves, Sound & Light", "v = f · λ   |   n₁ sin θ₁ = n₂ sin θ₂", "Explores transverse vs longitudinal waves, Doppler shift, reflection, refraction, and lenses.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_classical_mechanics",
            title = "Classical Mechanics (MIT 8.01)",
            authors = "Peter Dourmashkin & Walter Lewin (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "MIT OCW 8.01SC",
            publicationYear = 2019,
            readingFormat = "MIT OCW Notes, Videos & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/8-01sc-classical-mechanics-fall-2016/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 8.01SC Classical Mechanics (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Calculus-based mechanics: Newtonian dynamics, central forces, momentum systems, rocket propulsion, rigid-body angular momentum, and gyroscopes.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Momentum, Collisions & Rocket Motion", "F_ext = dP/dt   |   Δv = u ln(m₀ / m_f)", "Derives center-of-mass dynamics, elastic/inelastic impulse, and the Tsiolkovsky rocket equation."),
                AcademyChapter(2, "Torque, Moment of Inertia & Angular Momentum", "τ = dL/dt = I·α   |   L = r × p", "Solves rolling-without-slipping dynamics, precession of gyroscopes, and Keplerian orbital angular momentum.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_vibrations_waves",
            title = "Vibrations and Waves (MIT 8.03)",
            authors = "Yen-Jie Lee & A. P. French (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "MIT OCW 8.03",
            publicationYear = 2020,
            readingFormat = "MIT OCW Notes & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/8-03sc-physics-iii-vibrations-and-waves-fall-2016/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 8.03SC Vibrations and Waves (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Coupled oscillators, normal modes, wave equation, Fourier decomposition, electromagnetic waves, polarization, interference, and Fraunhofer diffraction.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Coupled Oscillators & Normal Modes", "∂²y/∂t² = v² ∂²y/∂x²   (1D Wave Equation)", "Finds eigenfrequencies of coupled pendula and derives standing-wave harmonics on continuous strings."),
                AcademyChapter(2, "Electromagnetic Waves & Diffraction", "d sin θ = m λ   |   I(θ) = I₀ (sin β / β)²", "Analyzes Poynting flux, Brewster's angle, Mach-Zehnder interferometry, and diffraction gratings.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_electricity_magnetism",
            title = "Electricity and Magnetism (MIT 8.02)",
            authors = "John Belcher, Peter Dourmashkin & Sen-Ben Liao",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "MIT OCW 8.02",
            publicationYear = 2019,
            readingFormat = "MIT OCW TEAL Course Notes",
            sourceUrl = "https://ocw.mit.edu/courses/8-02-physics-ii-electricity-and-magnetism-spring-2007/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 8.02 Electricity & Magnetism (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Vector calculus electromagnetism: Gauss's law, electric potential, dielectrics, Biot-Savart law, Faraday induction, RLC resonance, and Maxwell's equations.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Electrostatics & Gauss's Law", "∮ E · dA = Q_enc / ε₀   |   E = -∇V", "Computes electric fields for symmetric charge distributions, capacitors, and electrostatic energy density."),
                AcademyChapter(2, "Faraday's Law & Maxwell's Equations", "∮ E · dl = -dΦ_B/dt   |   c = 1 / √(μ₀ε₀)", "Unifies displacement current, mutual inductance, LC oscillations, and light propagation speed.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_quantum_physics_1",
            title = "Quantum Physics I (MIT 8.04)",
            authors = "Allan Adams & Barton Zwiebach (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW 8.04",
            publicationYear = 2019,
            readingFormat = "MIT OCW Lecture Notes & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/8-04-quantum-physics-i-spring-2016/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 8.04 Quantum Physics I (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Wave-particle duality, Schrödinger equation, operators and commutators, harmonic oscillator ladder operators, quantum tunneling, and the hydrogen atom.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Wavefunctions, Operators & Uncertainty", "iℏ ∂ψ/∂t = Ĥψ   |   Δx·Δp ≥ ℏ/2", "Interprets Born probability density |ψ|², Hermitian observables, and canonical commutation [x̂, p̂] = iℏ."),
                AcademyChapter(2, "Bound States, Tunneling & Hydrogen Atom", "E_n = -13.6 eV / n²   |   [L_x, L_y] = iℏ L_z", "Solves infinite/finite potential wells, barrier transmission, and spherical harmonic orbitals.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_statistical_physics",
            title = "Statistical Physics I (MIT 8.044)",
            authors = "Mehran Kardar (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW 8.044",
            publicationYear = 2018,
            readingFormat = "MIT OCW Notes & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/8-044-statistical-physics-i-spring-2013/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 8.044 Statistical Physics I (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Microcanonical and canonical ensembles, Boltzmann entropy, partition functions, Fermi-Dirac and Bose-Einstein quantum gases, and phase transitions.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Entropy & Canonical Partition Function", "S = k_B ln Ω   |   Z = ∑ e^(-β E_i)", "Derives free energy F = -k_B T ln Z, heat capacity, and Maxwell-Boltzmann speed distributions."),
                AcademyChapter(2, "Quantum Gases: Fermions & Bosons", "n̄(ε) = 1 / (e^(β(ε - μ)) ± 1)", "Explains electron degeneracy in metals/white dwarfs and Bose-Einstein condensation.")
            )
        ),

        // ==================== CHEMISTRY EXPANSION ====================
        AcademyBook(
            key = "libretexts_intro_chemistry",
            title = "Introductory Chemistry",
            authors = "Henry Agnew, Marisa Alviar-Agnew & LibreTexts Contributors",
            publisher = "LibreTexts Chemistry",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "Open LibreTexts Edition",
            publicationYear = 2023,
            readingFormat = "Web, PDF & Worked Drills",
            sourceUrl = "https://chem.libretexts.org/Bookshelves/Introductory_Chemistry",
            license = "CC BY-NC-SA 4.0",
            attribution = "LibreTexts Introductory Chemistry Community (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Clear foundational chemistry covering measurement, periodic trends, ionic/covalent naming, chemical reactions, mole calculations, gases, and acid-base pH.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Atomic Structure & Periodic Trends", "Z = protons   |   A = protons + neutrons", "Maps electron shells, valence electrons, electronegativity, ionization energy, and atomic radii."),
                AcademyChapter(2, "Chemical Equations, Moles & Molarity", "n = m / M   |   M = n / V_L   |   M₁V₁ = M₂V₂", "Balances chemical reactions, identifies limiting reagents, and computes dilution concentrations.")
            )
        ),
        AcademyBook(
            key = "libretexts_inorganic_chemistry",
            title = "Inorganic Chemistry (LibreTexts)",
            authors = "Catherine Housecroft, Alan Sharpe & LibreTexts Authors",
            publisher = "LibreTexts Chemistry",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Open Modular Edition",
            publicationYear = 2023,
            readingFormat = "Web & Chapter Notes",
            sourceUrl = "https://chem.libretexts.org/Bookshelves/Inorganic_Chemistry",
            license = "CC BY-NC-SA 4.0",
            attribution = "LibreTexts Inorganic Chemistry Shelf (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Molecular symmetry, group theory, crystal field theory, coordination complexes, solid-state lattices, and organometallic catalysis.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Symmetry, Point Groups & MO Theory", "Character Tables   |   Bond Order = ½(n_b - n_a)", "Assigns point groups (C_2v, D_3h, O_h) and constructs polyatomic molecular orbital diagrams."),
                AcademyChapter(2, "Coordination Complexes & Crystal Field Theory", "Δ_oct (t_2g vs e_g splitting)   |   CFSE", "Predicts high-spin vs low-spin transition metal geometry, magnetism, and d-d optical colors.")
            )
        ),
        AcademyBook(
            key = "libretexts_physical_chemistry",
            title = "Physical Chemistry: Thermodynamics & Kinetics",
            authors = "Howard DeVoe & LibreTexts Physical Chemistry",
            publisher = "LibreTexts Chemistry",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Open Physical Chemistry",
            publicationYear = 2023,
            readingFormat = "Web & Equations Reference",
            sourceUrl = "https://chem.libretexts.org/Bookshelves/Physical_and_Theoretical_Chemistry_Textbook_Maps",
            license = "CC BY 4.0",
            attribution = "Howard DeVoe & LibreTexts Physical Chemistry (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Chemical thermodynamics, Gibbs free energy, phase diagrams, electrochemistry, chemical kinetics, and quantum spectroscopy.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Gibbs Energy & Chemical Equilibrium", "ΔG° = -R T ln K = -n F E°_cell", "Connects spontaneity, reaction quotients Q, Clausius-Clapeyron phase boundaries, and Nernst potentials."),
                AcademyChapter(2, "Reaction Kinetics & Transition State Theory", "k = A · e^(-E_a / RT)   (Arrhenius Law)", "Derives rate laws, steady-state approximations, Michaelis-Menten enzyme kinetics, and activation barriers.")
            )
        ),
        AcademyBook(
            key = "libretexts_analytical_chemistry",
            title = "Analytical Chemistry 2.1",
            authors = "David Harvey",
            publisher = "LibreTexts Chemistry",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "Edition 2.1",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Lab Calculations",
            sourceUrl = "https://chem.libretexts.org/Bookshelves/Analytical_Chemistry/Analytical_Chemistry_2.1_(Harvey)",
            license = "CC BY-NC-SA 4.0",
            attribution = "David Harvey, DePauw University / LibreTexts (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Quantitative analytical chemistry: error propagation, acid-base titrations, UV-Vis Beer-Lambert spectroscopy, chromatography, and mass spectrometry.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Titrimetry, Buffers & Calibration", "pH = pK_a + log([A⁻]/[HA])", "Constructs titration curves, designs buffer systems, and quantifies limit of detection (LOD)."),
                AcademyChapter(2, "Spectroscopy & Chromatography", "A = ε · b · c   (Beer-Lambert Law)", "Analyzes absorbance spectra, HPLC retention factors, and resolution in chemical separation.")
            )
        ),
        AcademyBook(
            key = "libretexts_biochemistry_free",
            title = "Biochemistry Free For All",
            authors = "Kevin Ahern, Indira Rajagopal & Taralyn Tan",
            publisher = "Oregon State University / LibreTexts",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Version 1.3",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Metabolic Maps",
            sourceUrl = "https://bio.libretexts.org/Bookshelves/Biochemistry/Book%3A_Biochemistry_Free_For_All_(Ahern_Rajagopal_and_Tan)",
            license = "CC BY-NC-SA 4.0",
            attribution = "Kevin Ahern, Indira Rajagopal & Taralyn Tan — Oregon State University (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Protein folding, allosteric enzymes, glycolysis, citric acid cycle, oxidative phosphorylation, lipid metabolism, and nucleic acid biosynthesis.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Amino Acids, Proteins & Enzyme Kinetics", "v = V_max [S] / (K_m + [S])", "Explores peptide secondary/tertiary structure, hemoglobin cooperativity, and competitive vs uncompetitive inhibition."),
                AcademyChapter(2, "Bioenergetics & Central Metabolism", "ATP + H₂O → ADP + P_i   (ΔG°' = -30.5 kJ/mol)", "Traces carbon and electron flow across glycolysis, pyruvate dehydrogenase, TCA cycle, and ATP synthase.")
            )
        ),

        // ==================== BIOLOGY EXPANSION ====================
        AcademyBook(
            key = "libretexts_cell_molecular_bio",
            title = "Cell and Molecular Biology",
            authors = "Gerald Bergtrom",
            publisher = "UW-Milwaukee / LibreTexts Biology",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "4th Open Edition",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Concept Diagrams",
            sourceUrl = "https://bio.libretexts.org/Bookshelves/Cell_and_Molecular_Biology",
            license = "CC BY 4.0",
            attribution = "Gerald Bergtrom — LibreTexts Biology (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Deep molecular biology covering membrane transport, signal transduction, chromatin remodeling, transcription regulation, protein trafficking, and cell-cycle checkpoints.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Membranes, Organelles & Signal Transduction", "GPCR → cAMP / Kinase Cascade → Gene Response", "Details phospholipid bilayers, active ion pumps, vesicular transport, and intracellular signaling."),
                AcademyChapter(2, "Gene Regulation & Cell Cycle Checkpoints", "G₁ → S → G₂ → M   |   Cyclin-CDK & p53 Control", "Explains epigenetic histone marks, RNA splicing, CRISPR editing, and oncogene/tumor-suppressor dynamics.")
            )
        ),
        AcademyBook(
            key = "open_genetics_evolution",
            title = "Online Open Genetics & Evolution",
            authors = "Todd Nickle & Isabelle Barrette-Ng",
            publisher = "University of Calgary / LibreTexts",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "Open Genetics 2e",
            publicationYear = 2022,
            readingFormat = "Web & Problem Sets",
            sourceUrl = "https://bio.libretexts.org/Bookshelves/Genetics",
            license = "CC BY-SA 4.0",
            attribution = "Todd Nickle & Isabelle Barrette-Ng — Open Genetics / LibreTexts (CC BY-SA 4.0).",
            canRedistributeLocally = true,
            description = "Mendelian inheritance, linkage mapping, epistasis, population genetics, Hardy-Weinberg equilibrium, phylogenetics, and modern genomics.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Mendelian Ratios & Chromosome Mapping", "Recombination Frequency = (Recombinants / Total) × 100%", "Applies Punnett probabilities, chi-square goodness-of-fit tests, and three-point test crosses."),
                AcademyChapter(2, "Population Genetics & Natural Selection", "p² + 2pq + q² = 1   (Hardy-Weinberg)", "Quantifies allele frequency shifts under genetic drift, gene flow, mutation, and selective pressure.")
            )
        ),
        AcademyBook(
            key = "libretexts_ecology_env_bio",
            title = "Ecology & Environmental Biology",
            authors = "Matthew R. Fisher & OpenStax Contributors",
            publisher = "Open Oregon / LibreTexts",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "Open Environmental Edition",
            publicationYear = 2021,
            readingFormat = "Web, PDF & Case Studies",
            sourceUrl = "https://bio.libretexts.org/Bookshelves/Ecology",
            license = "CC BY 4.0",
            attribution = "Matthew R. Fisher — Environmental Biology / LibreTexts (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Ecosystem energetics, trophic pyramids, biogeochemical cycles, population growth models, biodiversity conservation, and global climate ecology.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Population Ecology & Carrying Capacity", "dN/dt = rN (1 - N/K)   (Logistic Growth)", "Contrasts exponential and logistic dynamics, r/K life-history strategies, and predator-prey cycles."),
                AcademyChapter(2, "Ecosystems, Carbon Cycle & Biodiversity", "10% Trophic Transfer Rule   |   NPP = GPP - R", "Examines primary productivity, nitrogen/carbon cycling, habitat fragmentation, and conservation biology.")
            )
        ),
        AcademyBook(
            key = "open_neuroscience_textbook",
            title = "Neuroscience Online Open Textbook",
            authors = "John H. Byrne et al. (UTHealth)",
            publisher = "UTHealth McGovern / LibreTexts",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Open Neuroscience Edition",
            publicationYear = 2023,
            readingFormat = "Web & Interactive Modules",
            sourceUrl = "https://nba.uth.tmc.edu/neuroscience/",
            license = "CC BY-NC-SA 4.0",
            attribution = "John H. Byrne et al., UTHealth Neuroscience Online (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Cellular neurophysiology, Hodgkin-Huxley action potentials, synaptic plasticity (LTP), sensory cortex, motor systems, and memory consolidation.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(1, "Resting Potential & Action Potentials", "E_ion = (RT / zF) ln([ion]_out / [ion]_in)   (Nernst)", "Models voltage-gated Na⁺/K⁺ channels, myelinated saltatory conduction, and refractory periods."),
                AcademyChapter(2, "Synaptic Transmission & Memory Plasticity", "Hebbian LTP: NMDA Coincidence Detection → AMPA Insertion", "Connects neurotransmitters, hippocampal spatial circuits, and prefrontal executive control.")
            )
        ),

        // ==================== ASTRONOMY & EARTH SCIENCE EXPANSION ====================
        AcademyBook(
            key = "libretexts_physical_geography",
            title = "Physical Geography & Climate Science",
            authors = "R. Adam Dastrup & LibreTexts Geosciences",
            publisher = "LibreTexts Geosciences",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "Open Climate Edition",
            publicationYear = 2023,
            readingFormat = "Web & Visual Maps",
            sourceUrl = "https://geo.libretexts.org/Bookshelves/Geography_(Physical)",
            license = "CC BY-SA 4.0",
            attribution = "R. Adam Dastrup — LibreTexts Geosciences (CC BY-SA 4.0).",
            canRedistributeLocally = true,
            description = "Earth's radiative energy budget, atmospheric circulation, Coriolis deflection, ocean thermohaline currents, glaciology, and climate feedback loops.",
            relatedPaperKey = "paper_astronomy_earth",
            chapters = listOf(
                AcademyChapter(1, "Solar Radiation & Atmospheric Energy Budget", "F = σ T⁴   |   Albedo = Reflected / Incident", "Explains greenhouse radiative forcing, Hadley/Ferrel/Polar cells, and monsoon pressure gradients."),
                AcademyChapter(2, "Climate Systems & Cryosphere Feedbacks", "Coriolis f = 2Ω sin φ", "Examines Milankovitch orbital cycles, ice-albedo amplification, and paleoclimate ice-core records.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_astrophysics",
            title = "Introduction to Astronomy & Astrophysics (MIT 8.282J)",
            authors = "Hale Bradt & Saul Rappaport (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW 8.282J",
            publicationYear = 2019,
            readingFormat = "MIT OCW Lectures & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/8-282j-introduction-to-astronomy-spring-2006/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 8.282J Astrophysics (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Quantitative astrophysics: radiative transfer, stellar hydrostatic equilibrium, white dwarfs, neutron stars, Schwarzschild black holes, dark matter, and cosmology.",
            relatedPaperKey = "paper_astronomy_earth",
            chapters = listOf(
                AcademyChapter(1, "Stellar Structure & Compact Remnants", "dP/dr = -G M(r) ρ(r) / r²   |   R_s = 2GM / c²", "Balances gravity against nuclear fusion pressure, Chandrasekhar degeneracy limit, and event horizon radii."),
                AcademyChapter(2, "Galactic Rotation & Cosmic Expansion", "v = H₀ · d   |   z = Δλ / λ₀", "Analyzes flat galaxy rotation curves as dark matter evidence and Friedmann expanding-universe cosmology.")
            )
        ),
        AcademyBook(
            key = "libretexts_oceanography",
            title = "Introduction to Oceanography",
            authors = "Paul Webb",
            publisher = "Roger Williams University / LibreTexts",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "Open Oceanography Edition",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Diagrams",
            sourceUrl = "https://geo.libretexts.org/Bookshelves/Oceanography/Oceanography_101_(Miracosta)",
            license = "CC BY 4.0",
            attribution = "Paul Webb — Introduction to Oceanography / LibreTexts (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Marine geology, seawater chemistry, Ekman transport, coastal tides, marine primary productivity, and hydrothermal vent ecosystems.",
            relatedPaperKey = "paper_astronomy_earth",
            chapters = listOf(
                AcademyChapter(1, "Seafloor Spreading & Ocean Chemistry", "Salinity ≈ 35 PSU   |   CO₂ + H₂O ⇌ H₂CO₃", "Connects mid-ocean ridges, carbonate buffering, ocean acidification, and dissolved oxygen profiles."),
                AcademyChapter(2, "Ocean Circulation, Waves & Tides", "c = √(g · h)   (Shallow-Water Wave Speed)", "Explains gyres, upwelling zones, spring/neap lunar tides, and tsunami propagation dynamics.")
            )
        ),

        // ==================== COMPUTER SCIENCE & ENGINEERING EXPANSION ====================
        AcademyBook(
            key = "open_data_structures",
            title = "Open Data Structures (in Pseudocode & Java/C++)",
            authors = "Pat Morin",
            publisher = "Athabasca University Press",
            subject = AcademySubject.COMPUTER_SCIENCE,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "0.1G Open Edition",
            publicationYear = 2021,
            readingFormat = "Web, PDF & Source Code",
            sourceUrl = "https://opendatastructures.org/",
            license = "CC BY 4.0",
            attribution = "Pat Morin — Open Data Structures (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Rigorous open textbook on array lists, linked lists, skip lists, hash tables, binary trees, red-black trees, heaps, and graph representations.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(1, "Arrays, Linked Lists & Hash Tables", "Amortized O(1) Resize   |   Chained Hash O(1 + α)", "Analyzes memory locality, dynamic resizing amortization, and collision resolution strategies."),
                AcademyChapter(2, "Balanced Trees, Heaps & Graphs", "Height h = O(log n)   |   Priority Queue push/pop O(log n)", "Implements binary heaps, treaps, red-black trees, and adjacency-list graph traversals.")
            )
        ),
        AcademyBook(
            key = "ostep_operating_systems",
            title = "Operating Systems: Three Easy Pieces",
            authors = "Remzi H. Arpaci-Dusseau & Andrea C. Arpaci-Dusseau",
            publisher = "Arpaci-Dusseau Books (Free Online)",
            subject = AcademySubject.COMPUTER_SCIENCE,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Version 1.10",
            publicationYear = 2023,
            readingFormat = "Authorized Free Online PDF Chapters",
            sourceUrl = "https://pages.cs.wisc.edu/~remzi/OSTEP/",
            license = "Free Online Author License (Link to Reader)",
            attribution = "Remzi & Andrea Arpaci-Dusseau — OSTEP (Free Online Reader).",
            canRedistributeLocally = false,
            description = "Modern operating systems organized around Virtualization (CPU & memory), Concurrency (locks, threads, deadlocks), and Persistence (file systems & journaling).",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(1, "CPU Scheduling & Virtual Memory Paging", "TLB Hit Ratio · Multi-Level Page Tables", "Explores process context switching, MLFQ schedulers, virtual address translation, and page replacement."),
                AcademyChapter(2, "Concurrency, Locks & Crash-Consistent Storage", "Mutex / Semaphore · Write-Ahead Logging (WAL)", "Solves race conditions, condition variables, deadlock avoidance, and journaling file-system recovery.")
            )
        ),
        AcademyBook(
            key = "libretexts_mechanics_materials",
            title = "Mechanics of Materials",
            authors = "Madeline Vable & LibreTexts Engineering",
            publisher = "LibreTexts Engineering",
            subject = AcademySubject.ENGINEERING,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "Open Engineering Edition",
            publicationYear = 2022,
            readingFormat = "Web & Worked Stress Problems",
            sourceUrl = "https://eng.libretexts.org/Bookshelves/Mechanical_Engineering",
            license = "CC BY-NC-SA 4.0",
            attribution = "LibreTexts Mechanical Engineering Shelf (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Axial stress and strain, Hooke's law, torsion of shafts, beam bending moments, Mohr's circle principal stresses, and Euler column buckling.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Stress, Strain & Torsion", "σ = P / A   |   σ = E · ε   |   τ = T·r / J", "Computes factor of safety, thermal expansion stresses, and shear angle of twist in circular shafts."),
                AcademyChapter(2, "Beam Bending & Column Buckling", "σ_bend = -M·y / I   |   P_cr = π² E I / (KL)²", "Constructs shear/moment diagrams, evaluates flexural stress, and checks critical buckling loads.")
            )
        ),
        AcademyBook(
            key = "libretexts_fluid_mechanics",
            title = "Fluid Mechanics (LibreTexts)",
            authors = "Genick Bar-Meir & LibreTexts Engineering",
            publisher = "LibreTexts Engineering",
            subject = AcademySubject.ENGINEERING,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Open Fluid Dynamics",
            publicationYear = 2022,
            readingFormat = "Web & Engineering Tables",
            sourceUrl = "https://eng.libretexts.org/Bookshelves/Civil_Engineering",
            license = "CC BY-SA 4.0",
            attribution = "LibreTexts Fluid Mechanics Community (CC BY-SA 4.0).",
            canRedistributeLocally = true,
            description = "Hydrostatics, Bernoulli's equation, Reynolds number, Navier-Stokes conservation, pipe head loss, boundary layers, and aerodynamic lift/drag.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(1, "Hydrostatics & Bernoulli Energy Balance", "P + ½ρv² + ρgz = const   |   Re = ρvD / μ", "Applies continuity and Bernoulli equations to Venturi meters, nozzles, and laminar/turbulent transitions."),
                AcademyChapter(2, "Navier-Stokes, Pipe Flow & Aerodynamics", "h_f = f (L/D) (v² / 2g)   (Darcy-Weisbach)", "Evaluates Moody chart friction losses, boundary-layer separation, and wing lift/drag coefficients.")
            )
        ),
        AcademyBook(
            key = "mit_ocw_signals_systems",
            title = "Signals and Systems (MIT 6.003)",
            authors = "Dennis Freeman & Alan Oppenheim (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.ENGINEERING,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW 6.003",
            publicationYear = 2020,
            readingFormat = "MIT OCW Notes & Labs",
            sourceUrl = "https://ocw.mit.edu/courses/6-003-signals-and-systems-fall-2011/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 6.003 Signals and Systems (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Linear time-invariant (LTI) systems, convolution, Fourier transforms, Nyquist sampling theorem, Bode frequency response, and Z-transform digital filters.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(1, "LTI Systems & Convolution", "y(t) = (x * h)(t) = ∫ x(τ) h(t - τ) dτ", "Characterizes causality, stability, impulse response, and system poles/zeros in continuous and discrete time."),
                AcademyChapter(2, "Fourier Transforms & Nyquist Sampling", "f_s ≥ 2 f_max   |   X(jω) = ∫ x(t) e^(-jωt) dt", "Designs low-pass/band-pass filters, prevents aliasing, and analyzes feedback control stability.")
            )
        )
    )

    /**
     * Generates 3 chapter-anchored, subject-accurate interactive Quiz Questions for ANY lesson
     * in NEXORA Academy so every single chapter has a complete graded after-lesson quiz.
     */
    fun buildLessonQuiz(book: AcademyBook, chapter: AcademyChapter): List<AssessmentQuestion> {
        val otherChapters = book.chapters.filter { it.number != chapter.number }
        val distractorFormula1 = otherChapters.getOrNull(0)?.keyEquationOrConcept
            ?: subjectFallbackFormula(book.subject, 0)
        val distractorFormula2 = otherChapters.getOrNull(1)?.keyEquationOrConcept
            ?: subjectFallbackFormula(book.subject, 1)
        val distractorFormula3 = subjectFallbackFormula(book.subject, 2)

        val q1 = AssessmentQuestion(
            prompt = "Which core equation or principle directly governs Chapter ${chapter.number} (${chapter.title})?",
            options = listOf(
                chapter.keyEquationOrConcept,
                distractorFormula1,
                distractorFormula2,
                distractorFormula3
            ).distinct().let { list ->
                if (list.size >= 4) list.take(4)
                else list + listOf("E = mc² (Mass-Energy Equivalence)", "PV = nRT (Ideal Gas Law)", "a² + b² = c² (Pythagorean Theorem)").filterNot { it in list }.take(4 - list.size)
            },
            correctIndex = 0,
            workedSolution = "In '${book.title}', Chapter ${chapter.number} (${chapter.title}) centers on: ${chapter.keyEquationOrConcept}. ${chapter.summary}"
        )

        val subjectCheck = buildSubjectSpecificQuizQuestion(book, chapter)
        val applicationCheck = buildApplicationQuizQuestion(book, chapter)

        return listOf(q1, subjectCheck, applicationCheck)
    }

    /**
     * Generates 3 active-recall Questions & Answers (Q&A) after EVERY lesson
     * with clear conceptual explanations and key takeaways.
     */
    fun buildLessonQa(book: AcademyBook, chapter: AcademyChapter): List<LessonQuestionAnswer> {
        val subjectConceptQa = when (book.subject) {
            AcademySubject.MATHEMATICS -> LessonQuestionAnswer(
                question = "How do you avoid the most common algebraic or analytical mistake in '${chapter.title}'?",
                answer = "Always verify domain restrictions, sign conventions, and step-by-step equivalence before simplifying. After computing an answer using ${chapter.keyEquationOrConcept}, substitute a boundary or sample value back into the original expression to verify consistency.",
                keyTakeaway = "Check domain, units/signs, and back-substitute every solution."
            )
            AcademySubject.PHYSICS -> LessonQuestionAnswer(
                question = "What physical assumptions must hold before applying '${chapter.keyEquationOrConcept}'?",
                answer = "Identify the system boundary, list all acting forces or energy transfers, confirm SI units (kg, m, s, K, C), and verify whether idealizations (frictionless, inertial frame, steady-state, or linear regime) apply to the scenario.",
                keyTakeaway = "Sketch the system, check SI dimensional analysis, and verify boundary assumptions."
            )
            AcademySubject.CHEMISTRY -> LessonQuestionAnswer(
                question = "How do molecular structure and conservation laws connect in '${chapter.title}'?",
                answer = "Every quantitative step in ${chapter.title} must conserve mass, charge, and energy. Use ${chapter.keyEquationOrConcept} while tracking stoichiometry, oxidation states, phase states, and limiting reactants.",
                keyTakeaway = "Balance atoms and charge first, then link microscopic bonding to macroscopic measurements."
            )
            AcademySubject.BIOLOGY -> LessonQuestionAnswer(
                question = "How does '${chapter.title}' relate structure to biological function?",
                answer = "In living systems, macromolecular shape, membrane compartmentalization, and regulatory feedback drive function. ${chapter.summary}",
                keyTakeaway = "Link molecular mechanism → cellular structure → organismal homeostasis."
            )
            AcademySubject.ASTRONOMY_EARTH -> LessonQuestionAnswer(
                question = "What observational evidence supports the principles in '${chapter.title}'?",
                answer = "Astronomers and geoscientists combine remote spectroscopy, orbital timing, radiometric dating, and seismic/satellite measurements to test ${chapter.keyEquationOrConcept} across vast space and time scales.",
                keyTakeaway = "Connect physical laws to measurable spectra, orbits, or geological strata."
            )
            AcademySubject.COMPUTER_SCIENCE -> LessonQuestionAnswer(
                question = "How do time complexity, memory layout, and edge cases affect '${chapter.title}'?",
                answer = "Analyze worst-case and amortized bounds alongside empty, single-element, and overflow edge cases. Verify invariants expressed by ${chapter.keyEquationOrConcept} before scaling to large inputs.",
                keyTakeaway = "Prove correctness via loop/structural invariants and verify Big-O bounds."
            )
            AcademySubject.ENGINEERING -> LessonQuestionAnswer(
                question = "How do engineers apply '${chapter.title}' to safe real-world design?",
                answer = "Start with a clear control volume or free-body diagram, apply ${chapter.keyEquationOrConcept} in consistent SI units, check limiting failure modes, and verify an adequate safety factor.",
                keyTakeaway = "Free-body / control-volume diagram → governing law → safety factor verification."
            )
        }

        return listOf(
            LessonQuestionAnswer(
                question = "Q1. What is the central concept of Chapter ${chapter.number}: ${chapter.title}?",
                answer = "${chapter.summary} The core mathematical or conceptual relationship to master is: ${chapter.keyEquationOrConcept}.",
                keyTakeaway = chapter.keyEquationOrConcept
            ),
            subjectConceptQa.copy(question = "Q2. ${subjectConceptQa.question}"),
            LessonQuestionAnswer(
                question = "Q3. How does this lesson connect to the rest of '${book.title}' (${book.difficulty.displayName})?",
                answer = "Published by ${book.publisher} (${book.edition}, ${book.publicationYear}), this lesson builds foundational fluency in ${book.subject.displayName} so you can solve multi-step problems in subsequent chapters and the linked assessment paper.",
                keyTakeaway = "Practice the 3-question lesson quiz above, then export flashcards to reinforce long-term retention."
            )
        )
    }

    private fun buildSubjectSpecificQuizQuestion(book: AcademyBook, chapter: AcademyChapter): AssessmentQuestion {
        val seed = (book.key.hashCode() + chapter.number * 31) and 0x7FFFFFFF
        return when (book.subject) {
            AcademySubject.MATHEMATICS -> when (seed % 3) {
                0 -> AssessmentQuestion(
                    prompt = "Numeric check (${chapter.title}): If f(x) = 3x² - 4x + 5, evaluate f'(2).",
                    numericAnswer = 8.0,
                    numericUnit = "",
                    workedSolution = "Differentiate term by term: f'(x) = 6x - 4. At x = 2, f'(2) = 6(2) - 4 = 8."
                )
                1 -> AssessmentQuestion(
                    prompt = "Concept check (${chapter.title}): What is the solution to 2(x + 3) = 18?",
                    options = listOf("x = 4", "x = 6", "x = 7.5", "x = 12"),
                    correctIndex = 1,
                    workedSolution = "Divide both sides by 2 to get x + 3 = 9, then subtract 3 to obtain x = 6."
                )
                else -> AssessmentQuestion(
                    prompt = "Numeric check (${chapter.title}): What is the determinant of the 2×2 matrix [[5, 2], [3, 4]]?",
                    numericAnswer = 14.0,
                    numericUnit = "",
                    workedSolution = "For [[a, b], [c, d]], det = ad - bc = (5)(4) - (2)(3) = 20 - 6 = 14."
                )
            }
            AcademySubject.PHYSICS -> when (seed % 3) {
                0 -> AssessmentQuestion(
                    prompt = "Numeric check (${chapter.title}): A 4 kg object accelerates at 3.5 m/s². What net force (in N) acts on it?",
                    numericAnswer = 14.0,
                    numericUnit = "N",
                    workedSolution = "By Newton's Second Law, F = m·a = 4 kg × 3.5 m/s² = 14 N."
                )
                1 -> AssessmentQuestion(
                    prompt = "Concept check (${chapter.title}): A wave has frequency 50 Hz and wavelength 4 m. What is its speed?",
                    options = listOf("12.5 m/s", "54 m/s", "200 m/s", "400 m/s"),
                    correctIndex = 2,
                    workedSolution = "Wave speed v = f · λ = 50 Hz × 4 m = 200 m/s."
                )
                else -> AssessmentQuestion(
                    prompt = "Numeric check (${chapter.title}): What is the kinetic energy (in J) of a 2 kg mass moving at 6 m/s?",
                    numericAnswer = 36.0,
                    numericUnit = "J",
                    workedSolution = "K = ½ m v² = 0.5 × 2 × 6² = 36 J."
                )
            }
            AcademySubject.CHEMISTRY -> when (seed % 2) {
                0 -> AssessmentQuestion(
                    prompt = "Numeric check (${chapter.title}): What is the pH of a neutral aqueous solution at 25°C where [H⁺] = 10⁻⁷ M?",
                    numericAnswer = 7.0,
                    numericUnit = "pH",
                    workedSolution = "pH = -log₁₀([H⁺]) = -log₁₀(10⁻⁷) = 7.0."
                )
                else -> AssessmentQuestion(
                    prompt = "Concept check (${chapter.title}): When ΔG° < 0 for a chemical reaction at constant T and P, the process is:",
                    options = listOf("Thermodynamically spontaneous (exergonic)", "Non-spontaneous (endergonic)", "Always endothermic", "At zero equilibrium constant"),
                    correctIndex = 0,
                    workedSolution = "Negative Gibbs free energy (ΔG < 0) indicates a spontaneous forward reaction."
                )
            }
            AcademySubject.BIOLOGY -> when (seed % 2) {
                0 -> AssessmentQuestion(
                    prompt = "Concept check (${chapter.title}): In eukaryotic cells, which organelle generates the majority of ATP via oxidative phosphorylation?",
                    options = listOf("Golgi apparatus", "Mitochondrion", "Lysosome", "Smooth ER"),
                    correctIndex = 1,
                    workedSolution = "The inner mitochondrial membrane houses the electron transport chain and ATP synthase."
                )
                else -> AssessmentQuestion(
                    prompt = "Concept check (${chapter.title}): Which nucleic acid sequence directly directs amino acid assembly at the ribosome?",
                    options = listOf("mRNA codons", "Lipid bilayers", "Cellulose chains", "Hemoglobin subunits"),
                    correctIndex = 0,
                    workedSolution = "Messenger RNA (mRNA) carries triplet codons read by tRNA anticodons during ribosomal translation."
                )
            }
            AcademySubject.ASTRONOMY_EARTH -> AssessmentQuestion(
                prompt = "Concept check (${chapter.title}): According to Kepler's Third Law (P² = a³), what happens to a planet's orbital period P as its semi-major axis a increases?",
                options = listOf("P decreases linearly", "P remains constant", "P increases faster than linearly (P = a^(3/2))", "P depends only on planet mass"),
                correctIndex = 2,
                workedSolution = "Because P = a^(3/2), planets further from their star have significantly longer orbital periods."
            )
            AcademySubject.COMPUTER_SCIENCE -> AssessmentQuestion(
                prompt = "Concept check (${chapter.title}): Which data structure provides O(1) average-case key lookup?",
                options = listOf("Unsorted linked list", "Hash table / Dictionary", "Bubble sort array", "Linear search queue"),
                correctIndex = 1,
                workedSolution = "Hash tables map keys via a hash function directly to bucket indices in O(1) expected time."
            )
            AcademySubject.ENGINEERING -> AssessmentQuestion(
                prompt = "Numeric check (${chapter.title}): A 12 V source drives a 4 Ω resistor. What current (in A) flows through the circuit?",
                numericAnswer = 3.0,
                numericUnit = "A",
                workedSolution = "By Ohm's Law, I = V / R = 12 V / 4 Ω = 3 A."
            )
        }
    }

    private fun buildApplicationQuizQuestion(book: AcademyBook, chapter: AcademyChapter): AssessmentQuestion {
        return AssessmentQuestion(
            prompt = "Synthesis check: Which study & verification workflow best applies Chapter ${chapter.number} (${chapter.title})?",
            options = listOf(
                "Identify governing variables, apply ${chapter.keyEquationOrConcept.take(36)}, and verify units/bounds",
                "Skip governing assumptions and memorize only final numerical constants",
                "Ignore boundary conditions whenever solving multi-step problems",
                "Assume all relationships in ${book.subject.displayName} are strictly linear"
            ),
            correctIndex = 0,
            workedSolution = "Reliable scientific and mathematical problem solving always begins with variable identification, applying the chapter's governing law, and checking dimensional or domain validity."
        )
    }

    private fun subjectFallbackFormula(subject: AcademySubject, idx: Int): String = when (subject) {
        AcademySubject.MATHEMATICS -> listOf("∫ u dv = uv - ∫ v du", "e^(iπ) + 1 = 0", "σ² = (1/N) ∑(x_i - μ)²")[idx % 3]
        AcademySubject.PHYSICS -> listOf("∮ B · dl = μ₀ I_enc", "ΔS ≥ 0 (Second Law)", "E = h·f (Photon Energy)")[idx % 3]
        AcademySubject.CHEMISTRY -> listOf("PV = nRT (Ideal Gas Law)", "ΔH_rxn = ∑ΔH_f(prod) - ∑ΔH_f(react)", "K_w = [H⁺][OH⁻] = 10⁻¹⁴")[idx % 3]
        AcademySubject.BIOLOGY -> listOf("DNA → RNA → Protein", "6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂", "p² + 2pq + q² = 1")[idx % 3]
        AcademySubject.ASTRONOMY_EARTH -> listOf("v = H₀ · d (Hubble Law)", "P² = a³ (Kepler's Third Law)", "F = σ T⁴ (Stefan-Boltzmann)")[idx % 3]
        AcademySubject.COMPUTER_SCIENCE -> listOf("T(n) = 2T(n/2) + Θ(n)", "O(V + E) Graph Traversal", "P(A|B) = P(B|A)P(A)/P(B)")[idx % 3]
        AcademySubject.ENGINEERING -> listOf("∑F = 0, ∑M = 0", "V = I · R", "P + ½ρv² + ρgz = const")[idx % 3]
    }
}
