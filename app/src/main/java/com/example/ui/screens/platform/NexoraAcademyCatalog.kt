package com.example.ui.screens.platform

import kotlin.math.abs

enum class AcademySubject(
    val displayName: String,
    val shortLabel: String,
    val targetCollectionNote: String
) {
    MATHEMATICS("Mathematics", "Math", "20+ books & chapter collections"),
    PHYSICS("Physics", "Physics", "15+ books"),
    CHEMISTRY("Chemistry", "Chemistry", "15+ books"),
    BIOLOGY("Biology", "Biology", "15+ books"),
    COMPUTER_SCIENCE("Computer Science", "CS", "20+ books & courses"),
    ASTRONOMY_EARTH("Astronomy & Earth Science", "Astronomy & Earth", "10+ books"),
    ENGINEERING("Engineering", "Engineering", "15+ references")
}

enum class AcademyDifficulty(val displayName: String) {
    FOUNDATIONAL("Foundational"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class AcademyChapter(
    val number: Int,
    val title: String,
    val keyEquationOrConcept: String,
    val summary: String
)

data class AcademyBook(
    val key: String,
    val title: String,
    val authors: String,
    val publisher: String,
    val subject: AcademySubject,
    val difficulty: AcademyDifficulty,
    val edition: String,
    val publicationYear: Int,
    val readingFormat: String,
    val sourceUrl: String,
    val license: String,
    val attribution: String,
    val canRedistributeLocally: Boolean,
    val description: String,
    val chapters: List<AcademyChapter>,
    val relatedPaperKey: String,
    val isFlagship: Boolean = false
)

data class AcademyResourceLibrary(
    val id: String,
    val name: String,
    val summary: String,
    val licenseNote: String,
    val url: String
)

data class AssessmentQuestion(
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = -1,
    val numericAnswer: Double? = null,
    val numericUnit: String = "",
    val workedSolution: String
)

data class AssessmentPaper(
    val key: String,
    val title: String,
    val subject: AcademySubject,
    val difficulty: AcademyDifficulty,
    val durationMinutes: Int,
    val questions: List<AssessmentQuestion>
)

object NexoraAcademyCatalog {

    val resourceLibraries: List<AcademyResourceLibrary> = listOf(
        AcademyResourceLibrary(
            id = "openstax",
            name = "OpenStax",
            summary = "Peer-reviewed, openly licensed college and high-school textbooks available free online and in PDF.",
            licenseNote = "CC BY 4.0 (Rice University)",
            url = "https://openstax.org/subjects"
        ),
        AcademyResourceLibrary(
            id = "mit_ocw",
            name = "MIT OpenCourseWare",
            summary = "University-level lecture notes, full syllabi, assignments, exams, and video courses from MIT.",
            licenseNote = "CC BY-NC-SA 4.0",
            url = "https://ocw.mit.edu"
        ),
        AcademyResourceLibrary(
            id = "libretexts",
            name = "LibreTexts",
            summary = "Modular open-access textbooks spanning mathematics, chemistry, physics, biology, geology, and engineering.",
            licenseNote = "CC BY / CC BY-NC-SA (varies by module)",
            url = "https://libretexts.org"
        ),
        AcademyResourceLibrary(
            id = "ck12",
            name = "CK-12",
            summary = "Interactive school-level STEM FlexBooks, practice exercises, and concept simulations.",
            licenseNote = "CK-12 Curriculum License (link to reader)",
            url = "https://www.ck12.org"
        )
    )

    val books: List<AcademyBook> = listOf(
        // =====================================================================
        // MATHEMATICS
        // =====================================================================
        AcademyBook(
            key = "openstax_algebra_trig_2e",
            title = "Algebra and Trigonometry 2e",
            authors = "Jay Abramson et al.",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2021,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/algebra-and-trigonometry-2e",
            license = "CC BY 4.0",
            attribution = "Access for free at openstax.org — OpenStax, Rice University (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Comprehensive foundation covering functions, polynomial and rational equations, exponential/logarithmic models, trigonometric identities, and analytic geometry.",
            relatedPaperKey = "paper_math_foundations",
            isFlagship = true,
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Prerequisites & Equations",
                    "ax² + bx + c = 0  ⇒  x = (-b ± √(b² - 4ac)) / (2a)",
                    "Establishes real-number axioms, exponents, radicals, linear equations, and quadratic root analysis via the discriminant Δ = b² - 4ac."
                ),
                AcademyChapter(
                    2,
                    "Functions & Transformations",
                    "(f ∘ g)(x) = f(g(x))   |   f⁻¹(f(x)) = x",
                    "Defines domain, range, average rate of change, composite functions, graphical shifts/scaling, and conditions for one-to-one invertibility."
                ),
                AcademyChapter(
                    3,
                    "Exponential & Logarithmic Functions",
                    "y = a·bˣ   ⇔   log_b(y/a) = x",
                    "Models compound interest, radioactive decay, and logistic growth using natural base e and logarithmic change-of-base identities."
                ),
                AcademyChapter(
                    4,
                    "Trigonometric Functions & Identities",
                    "sin²θ + cos²θ = 1   |   c² = a² + b² - 2ab·cos(C)",
                    "Connects the unit circle to periodic waves, inverse trigonometric functions, Law of Sines, Law of Cosines, and polar coordinates."
                )
            )
        ),
        AcademyBook(
            key = "openstax_precalculus_2e",
            title = "Precalculus 2e",
            authors = "Jay Abramson et al.",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2021,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/precalculus-2e",
            license = "CC BY 4.0",
            attribution = "Access for free at openstax.org — OpenStax, Rice University (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Bridges algebra and calculus through polynomial behavior, trigonometric analysis, vectors, conic sections, sequences, and an introduction to limits.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Polynomial & Rational Behavior",
                    "f(x) = aₙxⁿ + … + a₀   |   Asymptotes as x → ±∞",
                    "Analyzes end behavior, multiplicity of zeros, vertical/horizontal/slant asymptotes, and partial fraction decomposition."
                ),
                AcademyChapter(
                    2,
                    "Vectors, Parametric Curves & Conics",
                    "u · v = |u||v| cos θ   |   (x-h)²/a² + (y-k)²/b² = 1",
                    "Applies 2D vectors to force decomposition and classifies ellipses, hyperbolas, and parabolas by eccentricity and focal geometry."
                ),
                AcademyChapter(
                    3,
                    "Sequences, Series & Limits Preview",
                    "S_∞ = a₁ / (1 - r)   (|r| < 1)   |   lim(x→c) f(x) = L",
                    "Introduces geometric series convergence, binomial theorem expansion, and graphical/algebraic limits preparing for single-variable calculus."
                )
            )
        ),
        AcademyBook(
            key = "openstax_calculus_v1",
            title = "Calculus, Volume 1",
            authors = "Gilbert Strang & Edwin Herman",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/calculus-volume-1",
            license = "CC BY-NC-SA 4.0",
            attribution = "Gilbert Strang & Edwin Herman, OpenStax (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Single-variable differential and integral calculus covering limits, continuity, differentiation rules, optimization, Riemann sums, and the Fundamental Theorem of Calculus.",
            relatedPaperKey = "paper_math_foundations",
            isFlagship = true,
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Limits & Continuity",
                    "lim(x→a) f(x) = L   ⇔   ∀ε>0 ∃δ>0: 0<|x-a|<δ ⇒ |f(x)-L|<ε",
                    "Builds intuition and epsilon-delta rigor for limits, one-sided limits, the Squeeze Theorem, and Intermediate Value Theorem."
                ),
                AcademyChapter(
                    2,
                    "Derivatives & Chain Rule",
                    "f'(x) = lim(h→0) [f(x+h) - f(x)] / h   |   d/dx[f(g(x))] = f'(g(x))·g'(x)",
                    "Develops power, product, quotient, chain, and implicit differentiation rules to model instantaneous velocity and tangent lines."
                ),
                AcademyChapter(
                    3,
                    "Applications of Differentiation",
                    "f'(c) = 0  (Critical Point)   |   f''(c) > 0 ⇒ Local Minimum",
                    "Uses Mean Value Theorem, curve sketching, related rates, Newton's method, and L'Hôpital's rule to solve optimization problems."
                ),
                AcademyChapter(
                    4,
                    "Integration & Fundamental Theorem",
                    "∫[a→b] f(x) dx = F(b) - F(a)   where F'(x) = f(x)",
                    "Connects antiderivatives with signed area accumulation via Riemann sums and u-substitution."
                )
            )
        ),
        AcademyBook(
            key = "openstax_calculus_v2",
            title = "Calculus, Volume 2",
            authors = "Gilbert Strang & Edwin Herman",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/calculus-volume-2",
            license = "CC BY-NC-SA 4.0",
            attribution = "Gilbert Strang & Edwin Herman, OpenStax (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Integration techniques, volumes of revolution, differential equations, infinite sequences and series, Taylor polynomials, and polar calculus.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Techniques of Integration",
                    "∫ u dv = u·v - ∫ v du",
                    "Covers integration by parts, trigonometric substitution, partial fractions, and improper integral convergence tests."
                ),
                AcademyChapter(
                    2,
                    "Infinite Series & Power Series",
                    "f(x) = Σ [f⁽ⁿ⁾(a) / n!] · (x - a)ⁿ",
                    "Establishes ratio, root, integral, and alternating series tests alongside Taylor and Maclaurin series approximations."
                ),
                AcademyChapter(
                    3,
                    "Introduction to Differential Equations",
                    "dy/dt = k·y·(1 - y/K)",
                    "Solves separable and first-order linear ODEs using integrating factors, slope fields, and Euler's numerical method."
                )
            )
        ),
        AcademyBook(
            key = "openstax_calculus_v3",
            title = "Calculus, Volume 3",
            authors = "Gilbert Strang & Edwin Herman",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/calculus-volume-3",
            license = "CC BY-NC-SA 4.0",
            attribution = "Gilbert Strang & Edwin Herman, OpenStax (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Multivariable and vector calculus: 3D vectors, partial derivatives, gradients, multiple integrals, line/surface integrals, and Stokes' and Divergence theorems.",
            relatedPaperKey = "paper_math_foundations",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Partial Derivatives & Gradients",
                    "∇f(x,y,z) = ⟨∂f/∂x, ∂f/∂y, ∂f/∂z⟩   |   D_u f = ∇f · u",
                    "Computes directional rates of change, tangent planes, and constrained extrema via Lagrange multipliers ∇f = λ∇g."
                ),
                AcademyChapter(
                    2,
                    "Multiple Integrals in Polar & Spherical Coordinates",
                    "∭_E f dV = ∭ f(ρ,φ,θ) · ρ² sin(φ) dρ dφ dθ",
                    "Evaluates mass, center of gravity, and flux over curved 2D and 3D regions using Jacobian coordinate transformations."
                ),
                AcademyChapter(
                    3,
                    "Vector Calculus Theorems",
                    "∬_S (∇ × F) · dS = ∮_C F · dr   |   ∭_E (∇ · F) dV = ∬_S F · dS",
                    "Unifies Green's, Stokes', and Gauss's Divergence theorems—the mathematical backbone of fluid dynamics and electromagnetism."
                )
            )
        ),
        AcademyBook(
            key = "openstax_intro_stats_2e",
            title = "Introductory Statistics 2e",
            authors = "Barbara Illowsky & Susan Dean",
            publisher = "OpenStax",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "2nd Edition",
            publicationYear = 2023,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/introductory-statistics-2e",
            license = "CC BY 4.0",
            attribution = "Barbara Illowsky & Susan Dean, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Sampling design, descriptive statistics, probability distributions, Central Limit Theorem, confidence intervals, hypothesis testing, ANOVA, and linear regression.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Probability & Bayes' Theorem",
                    "P(A|B) = [P(B|A) · P(A)] / P(B)",
                    "Formalizes sample spaces, independence, conditional probability, and discrete binomial and Poisson distributions."
                ),
                AcademyChapter(
                    2,
                    "Normal Distribution & Central Limit Theorem",
                    "z = (x̄ - μ) / (σ / √n)",
                    "Shows why sample means converge to a normal distribution for large n, enabling standardized Z and Student-t inference."
                ),
                AcademyChapter(
                    3,
                    "Hypothesis Testing & Regression",
                    "ŷ = b₀ + b₁x   |   p-value < α ⇒ Reject H₀",
                    "Applies p-values, Type I/II error analysis, chi-square goodness-of-fit, and least-squares regression diagnostics."
                )
            )
        ),

        // =====================================================================
        // PHYSICS
        // =====================================================================
        AcademyBook(
            key = "openstax_college_physics_2e",
            title = "College Physics 2e",
            authors = "Paul Peter Urone & Roger Hinrichs",
            publisher = "OpenStax",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/college-physics-2e",
            license = "CC BY 4.0",
            attribution = "Paul Peter Urone & Roger Hinrichs, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Algebra-based introductory physics covering kinematics, Newtonian dynamics, fluids, thermodynamics, electricity, magnetism, optics, and modern physics.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Kinematics & Projectile Motion",
                    "Δx = v₀t + ½at²   |   v² = v₀² + 2aΔx",
                    "Resolves 1D and 2D motion into independent horizontal and vertical velocity components under uniform gravity."
                ),
                AcademyChapter(
                    2,
                    "Work, Energy & Momentum",
                    "W = F·d·cosθ   |   p = m·v   |   E = ½mv² + mgh",
                    "Connects impulse-momentum conservation in collisions with mechanical energy transformations and power output."
                ),
                AcademyChapter(
                    3,
                    "Circuits, Waves & Optics",
                    "V = I·R   |   v = f·λ   |   n₁ sin θ₁ = n₂ sin θ₂",
                    "Applies Ohm's law, Kirchhoff's rules, harmonic wave interference, and thin-lens ray tracing."
                )
            )
        ),
        AcademyBook(
            key = "openstax_university_physics_v1",
            title = "University Physics, Volume 1",
            authors = "Samuel J. Ling, Jeff Sanny & William Moebs",
            publisher = "OpenStax",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/university-physics-volume-1",
            license = "CC BY 4.0",
            attribution = "Samuel J. Ling, Jeff Sanny & William Moebs, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Calculus-based mechanics, sound, oscillations, and waves for physics and engineering students.",
            relatedPaperKey = "paper_physics_mechanics",
            isFlagship = true,
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Vectors & Calculus Kinematics",
                    "v(t) = dr/dt   |   a(t) = dv/dt = d²r/dt²",
                    "Derives position, velocity, and acceleration trajectories in 3D Cartesian and polar frames using vector derivatives."
                ),
                AcademyChapter(
                    2,
                    "Newton's Laws & Rotational Dynamics",
                    "ΣF = dp/dt   |   Στ = I·α   |   L = r × p",
                    "Extends Newtonian dynamics to circular motion, drag forces, moment of inertia tensors, torque, and angular momentum conservation."
                ),
                AcademyChapter(
                    3,
                    "Gravitation, Oscillations & Waves",
                    "F = G·m₁m₂ / r²   |   d²x/dt² + ω²x = 0",
                    "Analyzes orbital mechanics, simple harmonic oscillators, resonance, standing waves, and acoustic Doppler shifts."
                )
            )
        ),
        AcademyBook(
            key = "openstax_university_physics_v2",
            title = "University Physics, Volume 2",
            authors = "Samuel J. Ling, Jeff Sanny & William Moebs",
            publisher = "OpenStax",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/university-physics-volume-2",
            license = "CC BY 4.0",
            attribution = "Samuel J. Ling, Jeff Sanny & William Moebs, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Calculus-based thermodynamics, electrostatics, electric potential, capacitance, DC/AC circuits, magnetism, and Maxwell's equations.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Laws of Thermodynamics & Entropy",
                    "ΔU = Q - W   |   ΔS ≥ ∫ dQ / T",
                    "Covers kinetic theory of gases, Carnot heat engines, thermodynamic cycles, and statistical entropy."
                ),
                AcademyChapter(
                    2,
                    "Gauss's Law & Electric Potential",
                    "∮ E · dA = Q_enc / ε₀   |   E = -∇V",
                    "Computes electric fields for symmetric charge distributions, capacitance networks, and dielectric energy density."
                ),
                AcademyChapter(
                    3,
                    "Electromagnetic Induction & Maxwell's Equations",
                    "∮ E · dl = -dΦ_B / dt   |   c = 1 / √(μ₀ε₀)",
                    "Synthesizes Biot-Savart, Ampère-Maxwell, and Faraday's laws into self-propagating electromagnetic waves."
                )
            )
        ),
        AcademyBook(
            key = "openstax_university_physics_v3",
            title = "University Physics, Volume 3",
            authors = "Samuel J. Ling, Jeff Sanny & William Moebs",
            publisher = "OpenStax",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/university-physics-volume-3",
            license = "CC BY 4.0",
            attribution = "Samuel J. Ling, Jeff Sanny & William Moebs, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Wave optics, special relativity, quantum mechanics, atomic/molecular structure, condensed matter physics, nuclear physics, and particle cosmology.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Interference, Diffraction & Relativity",
                    "γ = 1 / √(1 - v²/c²)   |   E² = (pc)² + (mc²)²",
                    "Explores Young's double-slit diffraction, Lorentz transformations, time dilation, and relativistic mass-energy equivalence."
                ),
                AcademyChapter(
                    2,
                    "Quantum Mechanics & Schrödinger Equation",
                    "iℏ ∂ψ/∂t = [-ℏ²/(2m) ∇² + V] ψ   |   Δx·Δp ≥ ℏ/2",
                    "Derives quantized energy eigenvalues for particle-in-a-box, quantum tunneling, and hydrogen atomic orbitals."
                ),
                AcademyChapter(
                    3,
                    "Nuclear & Particle Physics",
                    "N(t) = N₀·e^(-λt)   |   ΔE = Δm·c²",
                    "Examines binding energy per nucleon, fission/fusion reactions, and the Standard Model of quarks, leptons, and gauge bosons."
                )
            )
        ),

        // =====================================================================
        // CHEMISTRY
        // =====================================================================
        AcademyBook(
            key = "openstax_chemistry_2e",
            title = "Chemistry 2e",
            authors = "Paul Flowers, Klaus Theopold, Richard Langley & William R. Robinson",
            publisher = "OpenStax",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2019,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/chemistry-2e",
            license = "CC BY 4.0",
            attribution = "Paul Flowers et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Two-semester general chemistry covering stoichiometry, thermochemistry, quantum atomic theory, molecular geometry, kinetics, equilibrium, acids/bases, and electrochemistry.",
            relatedPaperKey = "paper_chem_bio",
            isFlagship = true,
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Atoms, Moles & Stoichiometry",
                    "n = m / M   |   N_A = 6.022 × 10²³ mol⁻¹",
                    "Balances chemical equations, identifies limiting reactants, calculates percent yield, and analyzes aqueous molarity."
                ),
                AcademyChapter(
                    2,
                    "Thermochemistry & Gases",
                    "P·V = n·R·T   |   ΔH°_rxn = ΣΔH°_f(products) - ΣΔH°_f(reactants)",
                    "Applies calorimetry, Hess's law, enthalpy of formation, and kinetic molecular theory of ideal and real gases."
                ),
                AcademyChapter(
                    3,
                    "Chemical Equilibrium & Acids/Bases",
                    "K_c = [C]^c[D]^d / ([A]^a[B]^b)   |   pH = pK_a + log([A⁻]/[HA])",
                    "Predicts equilibrium shifts via Le Châtelier's principle, buffer capacity via Henderson-Hasselbalch, and titration curves."
                ),
                AcademyChapter(
                    4,
                    "Gibbs Free Energy & Electrochemistry",
                    "ΔG° = ΔH° - T·ΔS° = -n·F·E°_cell",
                    "Links reaction spontaneity to standard reduction potentials and Nernst equation cell voltages in batteries and electrolysis."
                )
            )
        ),
        AcademyBook(
            key = "openstax_chemistry_atoms_first_2e",
            title = "Chemistry: Atoms First 2e",
            authors = "Paul Flowers, Edward J. Neth, William R. Robinson, Klaus Theopold & Richard Langley",
            publisher = "OpenStax",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "2nd Edition",
            publicationYear = 2019,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/chemistry-atoms-first-2e",
            license = "CC BY 4.0",
            attribution = "Paul Flowers et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Atoms-first sequence starting with quantum electronic structure and molecular orbital bonding before moving into macroscopic stoichiometry and reactivity.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Electronic Structure & Periodic Trends",
                    "E_n = -2.179 × 10⁻¹⁸ J / n²   |   (n, l, m_l, m_s)",
                    "Explains atomic spectra, quantum numbers, electron configurations, ionization energy, and electronegativity."
                ),
                AcademyChapter(
                    2,
                    "Molecular Geometry & Hybridization",
                    "Bond Order = ½ (Bonding e⁻ - Antibonding e⁻)",
                    "Uses Lewis structures, VSEPR repulsion geometry, valence bond sp/sp²/sp³ hybridization, and MO diagrams."
                ),
                AcademyChapter(
                    3,
                    "Intermolecular Forces & Kinetics",
                    "k = A · e^(-E_a / RT)",
                    "Connects dipole-dipole and hydrogen bonding to boiling points, phase diagrams, rate laws, and Arrhenius activation energy."
                )
            )
        ),
        AcademyBook(
            key = "openstax_organic_chemistry",
            title = "Organic Chemistry",
            authors = "John McMurry",
            publisher = "OpenStax",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "10th Edition (OpenStax)",
            publicationYear = 2023,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/organic-chemistry",
            license = "CC BY-NC-SA 4.0",
            attribution = "John McMurry, Organic Chemistry (10e), OpenStax (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "University organic chemistry covering stereochemistry, reaction mechanisms, spectroscopy, aromaticity, carbonyl chemistry, and biomolecules.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Structure, Functional Groups & Stereochemistry",
                    "Cahn-Ingold-Prelog (R/S)   |   2ⁿ Maximum Stereoisomers",
                    "Examines alkanes, conformational analysis, chirality centers, enantiomers, diastereomers, and optical activity."
                ),
                AcademyChapter(
                    2,
                    "Substitution & Elimination Mechanisms",
                    "SN2: Rate = k[RX][Nu⁻]   |   SN1: Rate = k[RX]",
                    "Contrasts concerted backside attack (SN2/E2) with carbocation intermediates (SN1/E1) across protic and aprotic solvents."
                ),
                AcademyChapter(
                    3,
                    "Spectroscopy & Carbonyl Synthesis",
                    "IR (C=O ~1715 cm⁻¹)   |   ¹H NMR Chemical Shift δ (ppm)",
                    "Uses IR, mass spectrometry, and ¹H/¹³C NMR to deduce structures and plans multistep aldol, Grignard, and acyl syntheses."
                )
            )
        ),

        // =====================================================================
        // BIOLOGY
        // =====================================================================
        AcademyBook(
            key = "openstax_concepts_of_biology",
            title = "Concepts of Biology",
            authors = "Samantha Fowler, Rebecca Roush & James Wise",
            publisher = "OpenStax",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "1st Edition",
            publicationYear = 2013,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/concepts-biology",
            license = "CC BY 4.0",
            attribution = "Samantha Fowler, Rebecca Roush & James Wise, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Accessible introductory biology covering cellular foundation, genetics, evolution, biodiversity, physiology, and ecosystem ecology.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Cell Structure & Energy Harvest",
                    "C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + ATP",
                    "Compares prokaryotic and eukaryotic cells, membrane transport, photosynthesis, and aerobic respiration."
                ),
                AcademyChapter(
                    2,
                    "Inheritance & Natural Selection",
                    "p² + 2pq + q² = 1  (Hardy-Weinberg Equilibrium)",
                    "Introduces mitosis, meiosis, Mendelian Punnett ratios, population allele frequencies, and speciation."
                )
            )
        ),
        AcademyBook(
            key = "openstax_biology_2e",
            title = "Biology 2e",
            authors = "Mary Ann Clark, Matthew Douglas & Jung Choi",
            publisher = "OpenStax",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "2nd Edition",
            publicationYear = 2018,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/biology-2e",
            license = "CC BY 4.0",
            attribution = "Mary Ann Clark, Matthew Douglas & Jung Choi, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Comprehensive majors-level biology spanning biochemistry, cell signaling, molecular genetics, biotechnology, evolutionary trees, and vertebrate physiology.",
            relatedPaperKey = "paper_chem_bio",
            isFlagship = true,
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Macromolecules & Cellular Metabolism",
                    "ΔG = ΔH - TΔS   |   ATP + H₂O → ADP + P_i",
                    "Details protein folding, enzyme kinetics, glycolysis, citric acid cycle, oxidative phosphorylation, and C3/C4 photosynthesis."
                ),
                AcademyChapter(
                    2,
                    "Molecular Genetics & Gene Expression",
                    "DNA (3'→5') →[Transcription]→ mRNA (5'→3') →[Translation]→ Polypeptide",
                    "Explains semi-conservative DNA replication, operons, eukaryotic epigenetics, CRISPR, and recombinant genomics."
                ),
                AcademyChapter(
                    3,
                    "Evolutionary Processes & Phylogeny",
                    "Cladistics · Drift · Selection · Gene Flow",
                    "Synthesizes molecular clocks, homology, allopatric/sympatric speciation, and evolutionary developmental biology."
                ),
                AcademyChapter(
                    4,
                    "Physiology, Immunity & Ecology",
                    "Homeostasis · Action Potential (-70 mV → +40 mV)",
                    "Examines neural signaling, adaptive B/T-cell immunity, endocrine feedback loops, and global biogeochemical cycles."
                )
            )
        ),
        AcademyBook(
            key = "openstax_anatomy_physiology_2e",
            title = "Anatomy and Physiology 2e",
            authors = "J. Gordon Betts et al.",
            publisher = "OpenStax",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "2nd Edition",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/anatomy-and-physiology-2e",
            license = "CC BY 4.0",
            attribution = "J. Gordon Betts et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Two-semester human anatomy and physiology organized by body systems with clinical homeostasis frameworks.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Tissues, Skeletal & Muscular Systems",
                    "Sarcomere Sliding Filament: Actin + Myosin + Ca²⁺ + ATP",
                    "Covers histology, bone remodeling, joint biomechanics, and excitation-contraction coupling in skeletal muscle."
                ),
                AcademyChapter(
                    2,
                    "Cardiovascular & Respiratory Physiology",
                    "CO = HR × SV   |   MAP ≈ DP + ⅓(SP - DP)",
                    "Analyzes cardiac conduction, Frank-Starling law, alveolar gas exchange, and hemoglobin oxygen dissociation."
                ),
                AcademyChapter(
                    3,
                    "Nervous & Renal Regulation",
                    "GFR ≈ 125 mL/min   |   Nephron Countercurrent Multiplier",
                    "Explains autonomic pathways, synaptic plasticity, fluid-electrolyte balance, and acid-base homeostasis."
                )
            )
        ),
        AcademyBook(
            key = "openstax_microbiology",
            title = "Microbiology",
            authors = "Nina Parker, Mark Schneegurt, Anh-Hue Thi Tu, Philip Lister & Brian M. Forster",
            publisher = "OpenStax",
            subject = AcademySubject.BIOLOGY,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "1st Edition",
            publicationYear = 2016,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/microbiology",
            license = "CC BY 4.0",
            attribution = "Nina Parker et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Allied-health and university microbiology covering bacterial/viral structure, microbial metabolism, antimicrobial mechanisms, pathogenesis, and immunology.",
            relatedPaperKey = "paper_chem_bio",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Microbial Structure & Growth",
                    "N_t = N₀ · 2ⁿ   (Exponential Binary Fission)",
                    "Distinguishes Gram-positive/negative cell walls, archaea, bacteriophages, biofilms, and growth-curve phases."
                ),
                AcademyChapter(
                    2,
                    "Antimicrobials & Host Defense",
                    "MIC (Minimum Inhibitory Concentration) · Innate vs Adaptive Immunity",
                    "Reviews beta-lactam/ribosomal drug targets, horizontal gene transfer of resistance, and vaccine-induced immunity."
                )
            )
        ),

        // =====================================================================
        // COMPUTER SCIENCE
        // =====================================================================
        AcademyBook(
            key = "openstax_intro_python",
            title = "Introduction to Python Programming",
            authors = "Udayan Das, Aubrey Lawson, Chris Mayfield & Narges Norouzi",
            publisher = "OpenStax",
            subject = AcademySubject.COMPUTER_SCIENCE,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "1st Edition",
            publicationYear = 2024,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/introduction-python-programming",
            license = "CC BY 4.0",
            attribution = "Udayan Das et al., OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Hands-on introduction to computational thinking, Python control flow, functions, data structures, recursion, classes, and file processing.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Variables, Expressions & Control Flow",
                    "if / elif / else   |   for x in iterable   |   while cond",
                    "Builds algorithmic fluency with numeric types, Boolean logic, short-circuit evaluation, and loop invariants."
                ),
                AcademyChapter(
                    2,
                    "Functions, Lists & Dictionaries",
                    "O(1) Dict Lookup   |   def solve(items: list[int]) -> int",
                    "Covers modular decomposition, scoping, mutability, list comprehensions, hash-table dictionaries, and set operations."
                ),
                AcademyChapter(
                    3,
                    "Object-Oriented Design & Recursion",
                    "Base Case + Recursive Step   |   Encapsulation & Composition",
                    "Introduces classes, dunder methods, exception handling, CSV/JSON file I/O, and recursive divide-and-conquer."
                )
            )
        ),
        AcademyBook(
            key = "mit_ocw_math_for_cs",
            title = "Mathematics for Computer Science",
            authors = "Eric Lehman, F. Thomson Leighton & Albert R. Meyer",
            publisher = "MIT OpenCourseWare (6.042J)",
            subject = AcademySubject.COMPUTER_SCIENCE,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "MIT OCW Edition",
            publicationYear = 2018,
            readingFormat = "MIT OCW Web & Course PDF",
            sourceUrl = "https://ocw.mit.edu/courses/6-042j-mathematics-for-computer-science-spring-2015/",
            license = "CC BY-NC-SA 4.0",
            attribution = "Eric Lehman, F. Thomson Leighton & Albert R. Meyer — MIT OpenCourseWare (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Discrete mathematics for computer science: formal proofs, strong induction, number theory, graph theory, combinatorics, and discrete probability.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Logic, Proofs & Mathematical Induction",
                    "P(0) ∧ [∀n: P(n) → P(n+1)]  ⇒  ∀n P(n)",
                    "Masters direct proof, contradiction, Well-Ordering Principle, strong induction, and state-machine invariants."
                ),
                AcademyChapter(
                    2,
                    "Number Theory & Graph Theory",
                    "a·x + b·y = gcd(a,b)   |   |V| - |E| + |F| = 2",
                    "Develops modular arithmetic behind RSA cryptography, bipartite matchings, spanning trees, and DAG scheduling."
                ),
                AcademyChapter(
                    3,
                    "Asymptotics, Counting & Probability",
                    "E[X + Y] = E[X] + E[Y]   |   P(X ≥ c) ≤ E[X] / c",
                    "Covers Master Theorem recurrences, pigeonhole principle, expectation linearity, Markov/Chebyshev bounds, and random walks."
                )
            )
        ),
        AcademyBook(
            key = "mit_ocw_intro_algorithms",
            title = "Introduction to Algorithms (MIT 6.006 / 6.046J)",
            authors = "Erik Demaine, Srini Devadas & Jason Ku (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.COMPUTER_SCIENCE,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "MIT OCW Course Notes",
            publicationYear = 2020,
            readingFormat = "MIT OCW Lectures, Notes & Problem Sets",
            sourceUrl = "https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-spring-2020/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 6.006 Course Materials (CC BY-NC-SA 4.0). Publisher textbook referenced separately.",
            canRedistributeLocally = false,
            description = "University algorithms curriculum covering asymptotic analysis, sorting, hashing, balanced trees, shortest paths, dynamic programming, and NP-completeness.",
            relatedPaperKey = "paper_stats_cs",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Data Structures, Sorting & Hashing",
                    "MergeSort: T(n) = 2T(n/2) + Θ(n) = Θ(n log n)",
                    "Analyzes dynamic arrays, heaps, universal hashing, AVL/Red-Black balanced trees, and lower bounds on comparison sorting."
                ),
                AcademyChapter(
                    2,
                    "Graph Search & Shortest Paths",
                    "BFS O(V+E)  |  Dijkstra O((V+E) log V)  |  Bellman-Ford O(VE)",
                    "Solves topological sort, strongly connected components, single-source shortest paths, and minimum spanning trees."
                ),
                AcademyChapter(
                    3,
                    "Dynamic Programming & Complexity",
                    "SRTBOT: Subproblems · Relate · Topo-order · Base · Original · Time",
                    "Applies memoization and bottom-up DP to sequence alignment, knapsack, and shortest paths, concluding with P vs NP reductions."
                )
            )
        ),

        // =====================================================================
        // ASTRONOMY & EARTH SCIENCE
        // =====================================================================
        AcademyBook(
            key = "openstax_astronomy_2e",
            title = "Astronomy 2e",
            authors = "Andrew Fraknoi, David Morrison & Sidney C. Wolff",
            publisher = "OpenStax",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "2nd Edition",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Chapter Notes",
            sourceUrl = "https://openstax.org/details/books/astronomy-2e",
            license = "CC BY 4.0",
            attribution = "Andrew Fraknoi, David Morrison & Sidney C. Wolff, OpenStax (CC BY 4.0).",
            canRedistributeLocally = true,
            description = "Modern astronomy from celestial mechanics and spectroscopy to exoplanets, stellar evolution, black holes, galaxies, and Big Bang cosmology.",
            relatedPaperKey = "paper_astronomy_earth",
            isFlagship = true,
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Orbits, Gravity & Light Spectroscopy",
                    "P² = a³ (AU, yr)   |   λ_max · T = 2.898 × 10⁻³ m·K",
                    "Applies Kepler's laws, Newton's gravitation, blackbody Wien's law, and Doppler redshift to measure celestial motion."
                ),
                AcademyChapter(
                    2,
                    "Planetary Systems & Exoplanets",
                    "Transit Depth ≈ (R_planet / R_star)²",
                    "Explores solar-system formation, terrestrial vs jovian atmospheres, radial-velocity wobble, and habitable-zone exoplanets."
                ),
                AcademyChapter(
                    3,
                    "Stars, Black Holes & Cosmology",
                    "L = 4πR²σT⁴   |   v = H₀ · d   |   R_s = 2GM / c²",
                    "Charts the Hertzsprung-Russell diagram, main-sequence fusion, supernovae, Schwarzschild black holes, and cosmic expansion."
                )
            )
        ),
        AcademyBook(
            key = "opengeo_intro_geology",
            title = "An Introduction to Geology",
            authors = "Chris Johnson, Matthew D. Affolter, Paul Inkenbrandt & Cam Mosher",
            publisher = "OpenGeology (SLCC Open Textbook)",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "Open Edition",
            publicationYear = 2020,
            readingFormat = "Web Reader & Open Figures",
            sourceUrl = "https://opengeology.org/textbook/",
            license = "CC BY-NC-SA 4.0",
            attribution = "Johnson, Affolter, Inkenbrandt & Mosher — OpenGeology.org (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Physical geology covering plate tectonics, mineral chemistry, igneous/sedimentary/metamorphic rock cycles, geologic time, earthquakes, and water systems.",
            relatedPaperKey = "paper_astronomy_earth",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Plate Tectonics & Earth's Interior",
                    "Divergent · Convergent Subduction · Transform Boundaries",
                    "Connects mantle convection, paleomagnetic seafloor stripes, and seismic P/S-wave shadows to crustal plate motion."
                ),
                AcademyChapter(
                    2,
                    "Minerals, Rock Cycle & Radiometric Time",
                    "N(t) = N₀ · (½)^(t / t_½)",
                    "Classifies silicate minerals and rock formations while establishing absolute isotopic age dating and stratigraphic principles."
                )
            )
        ),
        AcademyBook(
            key = "libretexts_earth_science",
            title = "Earth Science Open Textbook Collection",
            authors = "LibreTexts Geosciences Contributors",
            publisher = "LibreTexts Geosciences",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "Modular Open Edition",
            publicationYear = 2023,
            readingFormat = "LibreTexts Online & Modular PDF",
            sourceUrl = "https://geo.libretexts.org/",
            license = "CC BY-NC-SA 4.0",
            attribution = "LibreTexts Geosciences Library (geo.libretexts.org).",
            canRedistributeLocally = true,
            description = "Integrated Earth system science spanning atmospheric circulation, oceanography, radiative climate forcing, hydrology, and natural hazard resilience.",
            relatedPaperKey = "paper_astronomy_earth",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Atmosphere & Radiative Energy Balance",
                    "F_in = (S₀ / 4)(1 - α)   |   F_out = σT⁴",
                    "Models solar insolation, albedo feedback, Coriolis wind belts, and greenhouse infrared absorption."
                ),
                AcademyChapter(
                    2,
                    "Oceans, Cryosphere & Carbon Cycle",
                    "Thermohaline Circulation · Carbonate-Silicate Weathering",
                    "Examines ocean heat transport, El Niño-Southern Oscillation, glacial mass balance, and long-term carbon reservoirs."
                )
            )
        ),

        // =====================================================================
        // FOUNDATIONAL ENGINEERING
        // =====================================================================
        AcademyBook(
            key = "libretexts_engineering_statics",
            title = "Engineering Statics: Open and Interactive",
            authors = "Daniel Baker & William Haynes",
            publisher = "LibreTexts Engineering",
            subject = AcademySubject.ENGINEERING,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            edition = "Open Interactive Edition",
            publicationYear = 2023,
            readingFormat = "Web, Interactive Diagrams & PDF",
            sourceUrl = "https://eng.libretexts.org/Bookshelves/Mechanical_Engineering/Engineering_Statics%3A_Open_and_Interactive_(Baker_and_Haynes)",
            license = "CC BY-NC-SA 4.0",
            attribution = "Daniel Baker & William Haynes, LibreTexts Engineering (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Foundational mechanical and civil statics: 2D/3D force vectors, free-body diagrams, rigid-body equilibrium, trusses, centroids, friction, and moments of inertia.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Force Vectors & Free-Body Equilibrium",
                    "ΣF_x = 0   |   ΣF_y = 0   |   ΣM_O = 0",
                    "Constructs determinate free-body diagrams and computes 3D moments M = r × F for brackets, beams, and cables."
                ),
                AcademyChapter(
                    2,
                    "Truss Analysis, Shear & Bending Moments",
                    "dV/dx = -w(x)   |   dM/dx = V(x)",
                    "Solves pin-jointed trusses by method of joints/sections and constructs beam shear-force and bending-moment diagrams."
                )
            )
        ),
        AcademyBook(
            key = "mit_ocw_circuits_electronics",
            title = "Circuits and Electronics (MIT 6.002)",
            authors = "Anant Agarwal & Jeffrey Lang (Course Materials)",
            publisher = "MIT OpenCourseWare",
            subject = AcademySubject.ENGINEERING,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            edition = "MIT OCW Edition",
            publicationYear = 2019,
            readingFormat = "MIT OCW Web, Lecture Notes & Labs",
            sourceUrl = "https://ocw.mit.edu/courses/6-002-circuits-and-electronics-spring-2007/",
            license = "CC BY-NC-SA 4.0",
            attribution = "MIT OpenCourseWare 6.002 — Agarwal & Lang (CC BY-NC-SA 4.0). Commercial textbook linked via publisher.",
            canRedistributeLocally = false,
            description = "Foundational electrical engineering covering lumped circuit abstraction, nodal analysis, Thévenin equivalents, MOSFET switches, op-amps, and frequency response.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "Kirchhoff Laws & Network Theorems",
                    "ΣI_node = 0   |   ΣV_loop = 0   |   V_th, R_th",
                    "Simplifies linear resistor networks with nodal analysis, superposition, and Thévenin/Norton equivalents."
                ),
                AcademyChapter(
                    2,
                    "Transient RC/RL Circuits & Op-Amps",
                    "τ = R·C   |   v_C(t) = V_f + (V_i - V_f)·e^(-t/τ)",
                    "Models first- and second-order dynamic response, sinusoidal impedance Z(jω), and negative-feedback amplifier design."
                )
            )
        ),
        AcademyBook(
            key = "libretexts_engineering_thermo",
            title = "Introduction to Engineering Thermodynamics",
            authors = "Claire Yu Yan",
            publisher = "BCcampus / LibreTexts Engineering",
            subject = AcademySubject.ENGINEERING,
            difficulty = AcademyDifficulty.ADVANCED,
            edition = "Open Engineering Edition",
            publicationYear = 2022,
            readingFormat = "Web, PDF & Worked Examples",
            sourceUrl = "https://eng.libretexts.org/",
            license = "CC BY-NC-SA 4.0",
            attribution = "Claire Yu Yan — Open Engineering Textbook / LibreTexts (CC BY-NC-SA 4.0).",
            canRedistributeLocally = true,
            description = "Engineering thermodynamics covering pure substance steam tables, closed/open-system energy balance, entropy generation, Rankine power cycles, and refrigeration.",
            relatedPaperKey = "paper_physics_mechanics",
            chapters = listOf(
                AcademyChapter(
                    1,
                    "First Law for Control Volumes",
                    "Q̇ - Ẇ = ṁ[(h₂ - h₁) + ½(V₂² - V₁²) + g(z₂ - z₁)]",
                    "Applies steady-flow energy equations to turbines, compressors, nozzles, pumps, and heat exchangers."
                ),
                AcademyChapter(
                    2,
                    "Second Law, Exergy & Power Cycles",
                    "η_Carnot = 1 - T_L / T_H",
                    "Evaluates isentropic efficiency, Rankine steam plants, Brayton gas turbines, and vapor-compression COP."
                )
            )
        )
    ) + NexoraAcademyScienceMathExpansion.extraBooks

    val papers: List<AssessmentPaper> = listOf(
        AssessmentPaper(
            key = "paper_math_foundations",
            title = "Mathematics: Algebra & Calculus Paper 1",
            subject = AcademySubject.MATHEMATICS,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            durationMinutes = 12,
            questions = listOf(
                AssessmentQuestion(
                    prompt = "Solve for x: 3x - 7 = 14",
                    options = listOf("x = 5", "x = 7", "x = 9", "x = 21"),
                    correctIndex = 1,
                    workedSolution = "Add 7 to both sides to obtain 3x = 21, then divide by 3 to get x = 7."
                ),
                AssessmentQuestion(
                    prompt = "What is the derivative of f(x) = 4x³ - 2x?",
                    options = listOf("12x² - 2", "4x² - 2", "12x³ - 2", "8x² - 1"),
                    correctIndex = 0,
                    workedSolution = "By the power rule, d/dx(4x³) = 12x² and d/dx(-2x) = -2."
                ),
                AssessmentQuestion(
                    prompt = "Numeric response: Evaluate the definite integral ∫[0→2] 3x² dx.",
                    numericAnswer = 8.0,
                    numericUnit = "",
                    workedSolution = "An antiderivative of 3x² is x³. Evaluating x³ from 0 to 2 yields 2³ - 0³ = 8."
                )
            )
        ),
        AssessmentPaper(
            key = "paper_physics_mechanics",
            title = "University Physics: Mechanics & Energy Paper",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.INTERMEDIATE,
            durationMinutes = 12,
            questions = listOf(
                AssessmentQuestion(
                    prompt = "A 4 kg block accelerates at 3 m/s². What is the net force acting on it?",
                    options = listOf("7 N", "12 N", "0.75 N", "16 N"),
                    correctIndex = 1,
                    workedSolution = "Newton's Second Law gives F = m·a = 4 kg × 3 m/s² = 12 N."
                ),
                AssessmentQuestion(
                    prompt = "In static equilibrium for a rigid body, which pair of conditions must both hold?",
                    options = listOf(
                        "ΣF = 0 and Στ = 0",
                        "ΣF > 0 and Στ = 0",
                        "ΣF = 0 and v = constant ≠ 0 only",
                        "Kinetic energy must equal potential energy"
                    ),
                    correctIndex = 0,
                    workedSolution = "Static equilibrium requires zero net force (ΣF = 0) and zero net torque/moment (Στ = 0)."
                ),
                AssessmentQuestion(
                    prompt = "Numeric response: Calculate the kinetic energy (in Joules) of a 2 kg mass moving at 5 m/s.",
                    numericAnswer = 25.0,
                    numericUnit = "J",
                    workedSolution = "KE = ½mv² = 0.5 × 2 × 5² = 25 J."
                )
            )
        ),
        AssessmentPaper(
            key = "paper_chem_bio",
            title = "Chemistry & Biology Core Assessment",
            subject = AcademySubject.CHEMISTRY,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            durationMinutes = 12,
            questions = listOf(
                AssessmentQuestion(
                    prompt = "At constant temperature, halving the volume of an ideal gas will:",
                    options = listOf("Halve the pressure", "Double the pressure", "Keep pressure constant", "Reduce moles by half"),
                    correctIndex = 1,
                    workedSolution = "By Boyle's Law (P₁V₁ = P₂V₂), pressure is inversely proportional to volume at constant T and n."
                ),
                AssessmentQuestion(
                    prompt = "In molecular biology, which process synthesizes mRNA from a DNA template strand?",
                    options = listOf("Translation", "Transcription", "Glycolysis", "Mitosis"),
                    correctIndex = 1,
                    workedSolution = "RNA polymerase reads the DNA template strand during transcription to build complementary mRNA."
                ),
                AssessmentQuestion(
                    prompt = "Numeric response: A solution has [H⁺] = 1 × 10⁻⁴ M. Enter its pH.",
                    numericAnswer = 4.0,
                    numericUnit = "pH",
                    workedSolution = "pH = -log₁₀[H⁺] = -log₁₀(10⁻⁴) = 4."
                )
            )
        ),
        AssessmentPaper(
            key = "paper_stats_cs",
            title = "Statistics, Python & Algorithms Paper",
            subject = AcademySubject.COMPUTER_SCIENCE,
            difficulty = AcademyDifficulty.ADVANCED,
            durationMinutes = 15,
            questions = listOf(
                AssessmentQuestion(
                    prompt = "What is the worst-case time complexity of Merge Sort on n elements?",
                    options = listOf("O(n)", "O(n log n)", "O(n²)", "O(log n)"),
                    correctIndex = 1,
                    workedSolution = "Merge Sort solves T(n) = 2T(n/2) + Θ(n), which evaluates to Θ(n log n) by the Master Theorem."
                ),
                AssessmentQuestion(
                    prompt = "In Python, what is the average-case lookup time complexity for a key in a dict?",
                    options = listOf("O(1)", "O(log n)", "O(n)", "O(n log n)"),
                    correctIndex = 0,
                    workedSolution = "Python dictionaries are implemented as hash tables, giving O(1) amortized average lookup."
                ),
                AssessmentQuestion(
                    prompt = "Numeric response: If μ = 50 and σ = 5, what is the Z-score of x = 60?",
                    numericAnswer = 2.0,
                    numericUnit = "σ",
                    workedSolution = "z = (x - μ) / σ = (60 - 50) / 5 = 2.0."
                )
            )
        ),
        AssessmentPaper(
            key = "paper_astronomy_earth",
            title = "Astronomy & Earth Science Assessment",
            subject = AcademySubject.ASTRONOMY_EARTH,
            difficulty = AcademyDifficulty.FOUNDATIONAL,
            durationMinutes = 10,
            questions = listOf(
                AssessmentQuestion(
                    prompt = "According to Kepler's Third Law (P² = a³), a planet orbiting the Sun at a = 4 AU has an orbital period P of:",
                    options = listOf("2 years", "4 years", "8 years", "16 years"),
                    correctIndex = 2,
                    workedSolution = "P² = 4³ = 64, so P = √64 = 8 years."
                ),
                AssessmentQuestion(
                    prompt = "Which type of tectonic boundary forms deep oceanic trenches and volcanic arcs?",
                    options = listOf("Divergent ridge", "Convergent subduction zone", "Transform fault", "Passive margin"),
                    correctIndex = 1,
                    workedSolution = "At convergent subduction zones, denser oceanic lithosphere sinks beneath overriding crust."
                )
            )
        )
    )

    val flagshipBooks: List<AcademyBook>
        get() = books.filter { it.isFlagship }

    val totalChapterCount: Int
        get() = books.sumOf { it.chapters.size }

    private val indexedChapters: List<IndexedChapterDoc> by lazy {
        books.flatMap { book ->
            book.chapters.mapIndexed { idx, chapter ->
                IndexedChapterDoc(
                    book = book,
                    chapterIndex = idx,
                    chapter = chapter,
                    titleLower = chapter.title.lowercase(),
                    conceptLower = chapter.keyEquationOrConcept.lowercase(),
                    summaryLower = chapter.summary.lowercase(),
                    bookMetaLower = "${book.title} ${book.authors} ${book.publisher} ${book.subject.displayName} ${book.subject.shortLabel} ${book.description}".lowercase()
                )
            }
        }
    }

    fun subjectBookAndChapterCounts(): Map<AcademySubject, Pair<Int, Int>> =
        AcademySubject.entries.associateWith { subj ->
            val matching = books.filter { it.subject == subj }
            matching.size to matching.sumOf { it.chapters.size }
        }

    fun findPaper(paperKey: String): AssessmentPaper? = papers.firstOrNull { it.key == paperKey }

    fun filterBooks(
        query: String,
        subject: AcademySubject?,
        difficulty: AcademyDifficulty?,
        flagshipOnly: Boolean = false
    ): List<AcademyBook> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        return books.filter { b ->
            val matchFlagship = !flagshipOnly || b.isFlagship
            val matchSubject = subject == null || b.subject == subject
            val matchDifficulty = difficulty == null || b.difficulty == difficulty
            val matchQuery = tokens.isEmpty() || tokens.all { token ->
                b.title.lowercase().contains(token) ||
                    b.authors.lowercase().contains(token) ||
                    b.publisher.lowercase().contains(token) ||
                    b.subject.displayName.lowercase().contains(token) ||
                    b.subject.shortLabel.lowercase().contains(token) ||
                    b.description.lowercase().contains(token) ||
                    b.chapters.any { ch ->
                        ch.title.lowercase().contains(token) ||
                            ch.keyEquationOrConcept.lowercase().contains(token) ||
                            ch.summary.lowercase().contains(token)
                    }
            }
            matchFlagship && matchSubject && matchDifficulty && matchQuery
        }
    }

    /**
     * Searches the indexed chapters across all 54 curated textbooks, supporting subject filtering
     * (e.g. Physics, Mathematics), difficulty filtering, and multi-keyword relevance ranking.
     */
    fun searchChapterIndex(
        query: String = "",
        subject: AcademySubject? = null,
        difficulty: AcademyDifficulty? = null
    ): List<AcademyChapterIndexEntry> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        val results = mutableListOf<AcademyChapterIndexEntry>()

        for (doc in indexedChapters) {
            if (subject != null && doc.book.subject != subject) continue
            if (difficulty != null && doc.book.difficulty != difficulty) continue

            if (tokens.isEmpty()) {
                results += AcademyChapterIndexEntry(
                    book = doc.book,
                    chapterIndex = doc.chapterIndex,
                    chapter = doc.chapter,
                    relevanceScore = if (doc.book.isFlagship) 10 else 5
                )
                continue
            }

            var score = 0
            var allMatched = true
            for (token in tokens) {
                var tokenScore = 0
                if (doc.titleLower.contains(token)) tokenScore += 12
                if (doc.conceptLower.contains(token)) tokenScore += 9
                if (doc.summaryLower.contains(token)) tokenScore += 5
                if (doc.bookMetaLower.contains(token)) tokenScore += 3
                if (tokenScore == 0) {
                    allMatched = false
                    break
                }
                score += tokenScore
            }

            if (allMatched) {
                results += AcademyChapterIndexEntry(
                    book = doc.book,
                    chapterIndex = doc.chapterIndex,
                    chapter = doc.chapter,
                    relevanceScore = score
                )
            }
        }

        return if (tokens.isEmpty()) {
            results
        } else {
            results.sortedWith(
                compareByDescending<AcademyChapterIndexEntry> { it.relevanceScore }
                    .thenBy { it.book.title }
                    .thenBy { it.chapter.number }
            )
        }
    }

    fun isQuestionCorrect(
        q: AssessmentQuestion,
        selectedMcq: Int?,
        numericInput: String?
    ): Boolean {
        return if (q.numericAnswer != null) {
            val entered = numericInput?.trim()?.toDoubleOrNull() ?: return false
            abs(entered - q.numericAnswer) <= 0.05
        } else {
            selectedMcq == q.correctIndex
        }
    }

    fun lessonQuizFor(book: AcademyBook, chapter: AcademyChapter): List<AssessmentQuestion> =
        NexoraAcademyScienceMathExpansion.buildLessonQuiz(book, chapter)

    fun lessonQaFor(book: AcademyBook, chapter: AcademyChapter): List<LessonQuestionAnswer> =
        NexoraAcademyScienceMathExpansion.buildLessonQa(book, chapter)
}

data class AcademyChapterIndexEntry(
    val book: AcademyBook,
    val chapterIndex: Int,
    val chapter: AcademyChapter,
    val relevanceScore: Int
)

private data class IndexedChapterDoc(
    val book: AcademyBook,
    val chapterIndex: Int,
    val chapter: AcademyChapter,
    val titleLower: String,
    val conceptLower: String,
    val summaryLower: String,
    val bookMetaLower: String
)
