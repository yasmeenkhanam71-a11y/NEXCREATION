package com.example.ui.screens.platform

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissAmberWash
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.theme.SwissVioletWash
import com.example.ui.viewmodel.NexoraPlatformViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs

private data class AcademyChapter(
    val title: String,
    val formula: String,
    val content: String
)

private data class AcademyBook(
    val key: String,
    val title: String,
    val subject: String, // "Mathematics" or "Science"
    val discipline: String,
    val level: String, // "Foundational", "Intermediate", "Advanced"
    val description: String,
    val chapters: List<AcademyChapter>
)

private data class AssessmentQuestion(
    val prompt: String,
    val options: List<String> = emptyList(), // empty => numeric-response question
    val correctIndex: Int = -1,
    val numericAnswer: Double? = null,
    val numericUnit: String = "",
    val workedSolution: String
)

private data class AssessmentPaper(
    val key: String,
    val title: String,
    val subject: String,
    val level: String,
    val durationMinutes: Int,
    val questions: List<AssessmentQuestion>
)

private val academyBooks = listOf(
    AcademyBook(
        key = "book_algebra_core",
        title = "Foundations of Algebra & Functions",
        subject = "Mathematics",
        discipline = "Algebra",
        level = "Foundational",
        description = "Linear equations, quadratic roots, functions, and algebraic modeling with worked examples.",
        chapters = listOf(
            AcademyChapter(
                "1. Linear Equations & Slope",
                "y = m·x + b   |   m = (y₂ - y₁) / (x₂ - x₁)",
                "A linear function expresses a constant rate of change between two variables. The slope m measures vertical rise per unit horizontal run, while b marks where the line crosses the y-axis."
            ),
            AcademyChapter(
                "2. Quadratic Formula & Discriminant",
                "x = (-b ± √(b² - 4ac)) / (2a)",
                "Every quadratic ax² + bx + c = 0 has roots governed by the discriminant Δ = b² - 4ac. When Δ > 0 there are two real roots; Δ = 0 yields one repeated root; Δ < 0 produces complex conjugate roots."
            )
        )
    ),
    AcademyBook(
        key = "book_geometry_euclidean",
        title = "Euclidean Geometry & Trigonometry",
        subject = "Mathematics",
        discipline = "Geometry",
        level = "Foundational",
        description = "Triangle congruence, circle theorems, Pythagorean identities, and right-triangle trigonometry.",
        chapters = listOf(
            AcademyChapter(
                "1. Pythagorean Theorem & Distance",
                "a² + b² = c²   |   d = √((x₂-x₁)² + (y₂-y₁)²)",
                "In any right triangle, the square of the hypotenuse equals the sum of the squares of the legs. Extending this to the Cartesian plane gives the Euclidean distance metric."
            ),
            AcademyChapter(
                "2. Circle Area & Trigonometric Ratios",
                "A = πr²  |  sin²θ + cos²θ = 1",
                "The unit circle links angles to coordinates (cos θ, sin θ), enabling wave modeling, navigation, and structural vector decomposition."
            )
        )
    ),
    AcademyBook(
        key = "book_calculus_primer",
        title = "Calculus: Limits, Derivatives & Integrals",
        subject = "Mathematics",
        discipline = "Calculus",
        level = "Intermediate",
        description = "Instantaneous rates of change, optimization, and accumulation of area under curves.",
        chapters = listOf(
            AcademyChapter(
                "1. The Derivative as Rate of Change",
                "f'(x) = lim(h→0) [f(x + h) - f(x)] / h",
                "Differentiation measures instantaneous velocity or tangent slope. The power rule states d/dx(xⁿ) = n·xⁿ⁻¹, making polynomial differentiation fast and systematic."
            ),
            AcademyChapter(
                "2. Fundamental Theorem of Calculus",
                "∫[a→b] f(x) dx = F(b) - F(a)",
                "Integration reverses differentiation. Evaluating a definite integral computes the signed area between a continuous curve and the horizontal axis across [a, b]."
            )
        )
    ),
    AcademyBook(
        key = "book_statistics_prob",
        title = "Probability, Distributions & Statistical Inference",
        subject = "Mathematics",
        discipline = "Statistics",
        level = "Advanced",
        description = "Bayes' theorem, normal variance, confidence intervals, and hypothesis testing.",
        chapters = listOf(
            AcademyChapter(
                "1. Bayes' Theorem & Conditional Probability",
                "P(A|B) = [P(B|A) · P(A)] / P(B)",
                "Bayesian inference updates prior belief probabilities whenever new empirical evidence arrives, powering medical diagnostics, risk pricing, and machine learning classifiers."
            ),
            AcademyChapter(
                "2. Standard Deviation & Z-Scores",
                "z = (x - μ) / σ   |   σ = √(Σ(xᵢ - μ)² / N)",
                "A Z-score standardizes any observation in units of standard deviation from the population mean, allowing direct percentile comparison across normal distributions."
            )
        )
    ),
    AcademyBook(
        key = "book_physics_mechanics",
        title = "Classical Physics: Motion & Energy",
        subject = "Science",
        discipline = "Physics",
        level = "Foundational",
        description = "Newton's laws, kinematics, conservation of momentum, and kinetic/potential energy.",
        chapters = listOf(
            AcademyChapter(
                "1. Newton's Second Law & Kinematics",
                "F = m · a   |   v² = v₀² + 2·a·Δx",
                "Net force determines acceleration inversely proportional to mass. Under constant acceleration, displacement grows quadratically with time: Δx = v₀t + ½at²."
            ),
            AcademyChapter(
                "2. Conservation of Mechanical Energy",
                "E = ½mv² + mgh = constant",
                "In the absence of friction or air drag, mechanical energy transforms smoothly between gravitational potential energy (mgh) and kinetic energy (½mv²)."
            )
        )
    ),
    AcademyBook(
        key = "book_chemistry_atoms",
        title = "General Chemistry: Atoms & Stoichiometry",
        subject = "Science",
        discipline = "Chemistry",
        level = "Intermediate",
        description = "Atomic orbitals, molar mass conversions, chemical bonding, and ideal gas behavior.",
        chapters = listOf(
            AcademyChapter(
                "1. Moles & Avogadro's Constant",
                "n = m / M   |   Nₐ = 6.022 × 10²³ mol⁻¹",
                "One mole connects microscopic particle counts to laboratory gram scales. Balancing chemical equations ensures conservation of mass across reactants and products."
            ),
            AcademyChapter(
                "2. Ideal Gas Law",
                "P · V = n · R · T   (R = 0.0821 L·atm/mol·K)",
                "Gas pressure scales proportionally with temperature and molar amount, and inversely with container volume."
            )
        )
    ),
    AcademyBook(
        key = "book_biology_cells",
        title = "Cellular Biology & Molecular Genetics",
        subject = "Science",
        discipline = "Biology",
        level = "Foundational",
        description = "Eukaryotic organelles, cellular respiration, DNA replication, and Mendelian inheritance.",
        chapters = listOf(
            AcademyChapter(
                "1. Cellular Respiration & ATP",
                "C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + ~36 ATP",
                "Mitochondria convert chemical energy stored in glucose into adenosine triphosphate (ATP) through glycolysis, the citric acid cycle, and oxidative phosphorylation."
            ),
            AcademyChapter(
                "2. Central Dogma of Molecular Biology",
                "DNA  →(Transcription)→  mRNA  →(Translation)→  Protein",
                "Genetic instructions encoded in DNA nucleotide triplets are transcribed into messenger RNA and decoded by ribosomes to assemble functional polypeptide chains."
            )
        )
    ),
    AcademyBook(
        key = "book_earth_space",
        title = "Earth Systems, Climate & Astrophysics",
        subject = "Science",
        discipline = "Earth & Space",
        level = "Advanced",
        description = "Plate tectonics, atmospheric radiative balance, Kepler's planetary laws, and stellar evolution.",
        chapters = listOf(
            AcademyChapter(
                "1. Kepler's Third Law & Orbital Mechanics",
                "T² = (4π² / GM) · a³",
                "The square of a planet's orbital period scales directly with the cube of its semi-major axis, letting astronomers compute exoplanet distances and stellar masses."
            ),
            AcademyChapter(
                "2. Earth's Radiative Energy Balance",
                "F_in = (S₀ / 4) · (1 - α)   |   F_out = σT⁴",
                "Planetary surface temperature equilibrates where absorbed solar shortwave irradiance balances outgoing infrared thermal radiation governed by albedo α and greenhouse opacity."
            )
        )
    )
)

private val academyPapers = listOf(
    AssessmentPaper(
        key = "paper_math_diag_1",
        title = "Mathematics Diagnostic Paper 1",
        subject = "Mathematics",
        level = "Foundational",
        durationMinutes = 10,
        questions = listOf(
            AssessmentQuestion(
                prompt = "Solve for x: 3x - 7 = 14",
                options = listOf("x = 5", "x = 7", "x = 9", "x = 21"),
                correctIndex = 1,
                workedSolution = "Add 7 to both sides: 3x = 21, then divide by 3 to get x = 7."
            ),
            AssessmentQuestion(
                prompt = "What is the derivative of f(x) = 4x³ - 2x?",
                options = listOf("12x² - 2", "4x² - 2", "12x³ - 2", "8x² - 1"),
                correctIndex = 0,
                workedSolution = "Apply the power rule term-by-term: d/dx(4x³) = 12x² and d/dx(-2x) = -2."
            ),
            AssessmentQuestion(
                prompt = "Numeric Response: A right triangle has legs of length 6 and 8. Enter the length of the hypotenuse.",
                numericAnswer = 10.0,
                numericUnit = "units",
                workedSolution = "By the Pythagorean theorem, c = √(6² + 8²) = √(36 + 64) = √100 = 10."
            )
        )
    ),
    AssessmentPaper(
        key = "paper_science_phys_1",
        title = "Science & Physics Assessment Set A",
        subject = "Science",
        level = "Intermediate",
        durationMinutes = 10,
        questions = listOf(
            AssessmentQuestion(
                prompt = "A 4 kg object accelerates at 3 m/s². What is the net force?",
                options = listOf("7 N", "12 N", "0.75 N", "16 N"),
                correctIndex = 1,
                workedSolution = "By Newton's Second Law F = m·a = 4 kg × 3 m/s² = 12 N."
            ),
            AssessmentQuestion(
                prompt = "At constant temperature, halving the volume of an ideal gas will:",
                options = listOf("Halve the pressure", "Double the pressure", "Keep pressure constant", "Quadruple temperature"),
                correctIndex = 1,
                workedSolution = "By Boyle's Law (P₁V₁ = P₂V₂), pressure and volume are inversely proportional."
            ),
            AssessmentQuestion(
                prompt = "Numeric Response: Calculate the kinetic energy (in Joules) of a 2 kg mass moving at 5 m/s.",
                numericAnswer = 25.0,
                numericUnit = "J",
                workedSolution = "KE = ½mv² = 0.5 × 2 × 5² = 25 Joules."
            )
        )
    ),
    AssessmentPaper(
        key = "paper_stats_bio_adv",
        title = "Statistics & Molecular Science Paper B",
        subject = "Science",
        level = "Advanced",
        durationMinutes = 12,
        questions = listOf(
            AssessmentQuestion(
                prompt = "In the Central Dogma, which process synthesizes mRNA from a DNA template?",
                options = listOf("Translation", "Transcription", "Glycolysis", "Mitosis"),
                correctIndex = 1,
                workedSolution = "RNA polymerase reads the DNA template strand during transcription to produce mRNA."
            ),
            AssessmentQuestion(
                prompt = "Numeric Response: If population mean μ = 50 and σ = 5, what is the Z-score for observation x = 60?",
                numericAnswer = 2.0,
                numericUnit = "σ",
                workedSolution = "z = (x - μ) / σ = (60 - 50) / 5 = 2.0."
            )
        )
    )
)

private fun isQuestionCorrect(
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

@Composable
fun NexoraAcademyScreen(
    platformViewModel: NexoraPlatformViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    userName: String? = null,
    userEmail: String? = null,
    onStudyInFlashcards: (String) -> Unit
) {
    val context = LocalContext.current
    val progressList by platformViewModel.academyProgress.collectAsStateWithLifecycle()
    val progressMap = remember(progressList) { progressList.associateBy { it.itemKey } }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Free Books", "Assessment Papers")
    var subjectFilter by remember { mutableStateOf("All") }
    var levelFilter by remember { mutableStateOf("All Levels") }
    var statusFilter by remember { mutableStateOf("All Status") }

    var activeBook by remember { mutableStateOf<AcademyBook?>(null) }
    var activeChapterIdx by remember(activeBook?.key) { mutableIntStateOf(0) }
    var readerFontSize by remember { mutableIntStateOf(15) }

    var activePaper by remember { mutableStateOf<AssessmentPaper?>(null) }
    var isTimedExamMode by remember(activePaper?.key) { mutableStateOf(true) }
    val selectedAnswers = remember(activePaper?.key) { mutableStateMapOf<Int, Int>() }
    val numericAnswers = remember(activePaper?.key) { mutableStateMapOf<Int, String>() }
    var revealPracticeHints by remember(activePaper?.key) { mutableStateOf(false) }
    var paperSubmitted by remember(activePaper?.key) { mutableStateOf(false) }
    var secondsLeft by remember(activePaper?.key) { mutableIntStateOf(600) }

    var pendingPdfTitle by remember { mutableStateOf("NEXORA Academy") }
    var pendingPdfLines by remember { mutableStateOf<List<String>>(emptyList()) }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            writeLocalPdfDocument(
                context = context,
                targetUri = uri,
                title = pendingPdfTitle,
                subtitle = "NEXORA Academy · Free Printable Open Education Resource",
                bodyLines = pendingPdfLines
            ).onSuccess {
                Toast.makeText(context, "Printable PDF exported!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(activePaper?.key, isTimedExamMode, paperSubmitted) {
        val paper = activePaper
        if (paper != null && isTimedExamMode && !paperSubmitted) {
            secondsLeft = paper.durationMinutes * 60
            while (secondsLeft > 0 && !paperSubmitted) {
                delay(1000)
                secondsLeft -= 1
            }
            if (secondsLeft == 0 && !paperSubmitted) {
                paperSubmitted = true
                val correct = paper.questions.indices.count { i ->
                    isQuestionCorrect(paper.questions[i], selectedAnswers[i], numericAnswers[i])
                }
                val pct = ((correct * 100f) / paper.questions.size.coerceAtLeast(1)).toInt()
                platformViewModel.recordAcademyPaperScore(paper.key, paper.title, paper.subject, pct)
            }
        }
    }

    BackHandler(enabled = activeBook != null || activePaper != null) {
        activeBook = null
        activePaper = null
    }

    NexoraDivisionScaffold(
        title = "NEXORA Academy",
        badgeLabel = "FREE SCIENCE & MATH · ONLINE · OFFLINE · PRINT",
        currentRoute = "nexora_academy",
        onNavigate = onNavigate,
        onBack = {
            if (activeBook != null || activePaper != null) {
                activeBook = null
                activePaper = null
            } else {
                onBack()
            }
        },
        badgeColor = SwissPrimaryBlue,
        userName = userName,
        userEmail = userEmail,
        showBackOverride = activeBook != null || activePaper != null
    ) { contentPadding ->
        val book = activeBook
        val paper = activePaper

        when {
            book != null -> {
                val chapter = book.chapters[activeChapterIdx.coerceIn(0, book.chapters.lastIndex)]
                val isOffline = progressMap[book.key]?.isSavedOffline == true
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "reader_controls") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(book.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = SwissTextPrimary)
                                Text("${book.subject} · ${book.discipline} · ${book.level}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SwissPrimaryBlue)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { readerFontSize = (readerFontSize - 1).coerceAtLeast(12) }) { Text("A-") }
                                        OutlinedButton(onClick = { readerFontSize = (readerFontSize + 1).coerceAtMost(22) }) { Text("A+") }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(onClick = {
                                            platformViewModel.toggleAcademyOffline(book.key, "BOOK", book.title, book.subject)
                                        }) {
                                            Icon(
                                                imageVector = if (isOffline) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                                                contentDescription = "Save Offline",
                                                tint = if (isOffline) SwissEmerald else SwissPrimaryBlue
                                            )
                                        }
                                        IconButton(onClick = {
                                            pendingPdfTitle = book.title
                                            pendingPdfLines = book.chapters.flatMap { ch ->
                                                listOf(ch.title, "Formula: ${ch.formula}", ch.content, "")
                                            }
                                            exportPdfLauncher.launch("${book.key}.pdf")
                                        }) {
                                            Icon(Icons.Default.Print, contentDescription = "Export Printable PDF", tint = SwissPrimaryBlue)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    book.chapters.forEachIndexed { idx, _ ->
                                        FilterChip(
                                            selected = activeChapterIdx == idx,
                                            onClick = {
                                                activeChapterIdx = idx
                                                val pct = (((idx + 1).toFloat() / book.chapters.size) * 100).toInt()
                                                platformViewModel.recordAcademyBookProgress(book.key, book.title, book.subject, pct)
                                            },
                                            label = { Text("Ch ${idx + 1}", fontSize = 11.5.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "reader_chapter") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(chapter.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SwissTextPrimary)
                                Surface(shape = RoundedCornerShape(12.dp), color = SwissBlueWash, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = chapter.formula,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SwissPrimaryBlue,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                Text(
                                    text = chapter.content,
                                    fontFamily = InterFontFamily,
                                    fontSize = readerFontSize.sp,
                                    lineHeight = (readerFontSize + 8).sp,
                                    color = SwissTextPrimary
                                )
                            }
                        }
                    }

                    item(key = "reader_flashcards_cta") {
                        Button(
                            onClick = {
                                platformViewModel.recordAcademyBookProgress(book.key, book.title, book.subject, 100)
                                onStudyInFlashcards("Create interactive study notes and flashcards for ${book.title} — ${chapter.title}: ${chapter.formula}")
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                        ) {
                            Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Flashcards From Chapter", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            paper != null -> {
                val mins = secondsLeft / 60
                val secs = secondsLeft % 60
                val correctCount = paper.questions.indices.count { idx ->
                    isQuestionCorrect(paper.questions[idx], selectedAnswers[idx], numericAnswers[idx])
                }
                val scorePct = ((correctCount * 100f) / paper.questions.size.coerceAtLeast(1)).toInt()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "paper_header") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(paper.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = SwissTextPrimary)
                                        Text("${paper.subject} · ${paper.level} · ${paper.questions.size} questions", fontFamily = InterFontFamily, fontSize = 12.5.sp, color = SwissTextSecondary)
                                    }
                                    Surface(shape = RoundedCornerShape(999.dp), color = if (paperSubmitted) SwissEmeraldWash else SwissBlueWash) {
                                        Text(
                                            text = when {
                                                paperSubmitted -> "SCORE $scorePct%"
                                                isTimedExamMode -> String.format(Locale.US, "%02d:%02d", mins, secs)
                                                else -> "PRACTICE"
                                            },
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (paperSubmitted) SwissEmerald else SwissPrimaryBlue,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                // Practice Mode vs Timed Exam Mode switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !isTimedExamMode,
                                            onClick = { if (!paperSubmitted) isTimedExamMode = false },
                                            label = { Text("Practice Mode", fontSize = 11.5.sp) }
                                        )
                                        FilterChip(
                                            selected = isTimedExamMode,
                                            onClick = { if (!paperSubmitted) isTimedExamMode = true },
                                            label = { Text("Timed Exam", fontSize = 11.5.sp) }
                                        )
                                    }
                                    if (!isTimedExamMode && !paperSubmitted) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Hints", fontSize = 11.5.sp, color = SwissTextSecondary)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Switch(checked = revealPracticeHints, onCheckedChange = { revealPracticeHints = it })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(paper.questions.indices.toList(), key = { "q_$it" }) { qIdx ->
                        val q = paper.questions[qIdx]
                        val chosen = selectedAnswers[qIdx]
                        val numericVal = numericAnswers[qIdx] ?: ""
                        val correct = isQuestionCorrect(q, chosen, numericVal)

                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Q${qIdx + 1}. ${q.prompt}",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = SwissTextPrimary
                                )
                                if (q.numericAnswer != null) {
                                    OutlinedTextField(
                                        value = numericVal,
                                        onValueChange = { if (!paperSubmitted) numericAnswers[qIdx] = it },
                                        enabled = !paperSubmitted,
                                        label = { Text("Enter numeric answer (${q.numericUnit.ifBlank { "value" }})") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        colors = nexoraInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (paperSubmitted) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (correct) SwissEmeraldWash else SwissCoralWash,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (correct) "Correct! (${q.numericAnswer} ${q.numericUnit})" else "Expected: ${q.numericAnswer} ${q.numericUnit}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (correct) SwissEmerald else SwissCoral,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                } else {
                                    q.options.forEachIndexed { optIdx, optText ->
                                        val isChosen = chosen == optIdx
                                        val border = when {
                                            paperSubmitted && optIdx == q.correctIndex -> SwissEmerald
                                            paperSubmitted && isChosen && optIdx != q.correctIndex -> SwissCoral
                                            isChosen -> SwissPrimaryBlue
                                            else -> SwissBorder
                                        }
                                        val bg = when {
                                            paperSubmitted && optIdx == q.correctIndex -> SwissEmeraldWash
                                            paperSubmitted && isChosen && optIdx != q.correctIndex -> SwissCoralWash
                                            isChosen -> SwissBlueWash
                                            else -> SwissSurface
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = bg,
                                            border = BorderStroke(1.2.dp, border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !paperSubmitted) { selectedAnswers[qIdx] = optIdx }
                                        ) {
                                            Text(
                                                text = optText,
                                                fontFamily = InterFontFamily,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                                color = SwissTextPrimary,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                            )
                                        }
                                    }
                                }

                                if (paperSubmitted || (!isTimedExamMode && revealPracticeHints)) {
                                    Text(
                                        text = "Worked Solution: ${q.workedSolution}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.5.sp,
                                        color = SwissPrimaryBlue
                                    )
                                }
                            }
                        }
                    }

                    item(key = "paper_actions") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    paperSubmitted = true
                                    platformViewModel.recordAcademyPaperScore(paper.key, paper.title, paper.subject, scorePct)
                                },
                                enabled = !paperSubmitted,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SwissEmerald),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("academy_submit_paper_button")
                            ) {
                                Text(if (paperSubmitted) "Graded ($scorePct%)" else "Submit & Grade", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    pendingPdfTitle = paper.title
                                    pendingPdfLines = paper.questions.flatMapIndexed { idx, q ->
                                        val opts = if (q.numericAnswer != null) {
                                            listOf("  [Numeric Response Answer Box: ____________ ${q.numericUnit}]")
                                        } else {
                                            q.options.mapIndexed { oIdx, o -> "  (${('A' + oIdx)}) $o" }
                                        }
                                        listOf("Q${idx + 1}. ${q.prompt}") + opts + listOf("")
                                    }
                                    exportPdfLauncher.launch("${paper.key}.pdf")
                                },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Print PDF")
                            }
                        }
                    }
                }
            }

            else -> {
                val filteredBooks = remember(subjectFilter, levelFilter, statusFilter, progressMap) {
                    academyBooks.filter { b ->
                        val prog = progressMap[b.key]
                        val matchSubject = subjectFilter == "All" || b.subject == subjectFilter
                        val matchLevel = levelFilter == "All Levels" || b.level == levelFilter
                        val matchStatus = when (statusFilter) {
                            "Saved Offline" -> prog?.isSavedOffline == true
                            "Completed" -> (prog?.progressPercent ?: 0) >= 100
                            else -> true
                        }
                        matchSubject && matchLevel && matchStatus
                    }
                }
                val filteredPapers = remember(subjectFilter, levelFilter) {
                    academyPapers.filter { p ->
                        val matchSubject = subjectFilter == "All" || p.subject == subjectFilter
                        val matchLevel = levelFilter == "All Levels" || p.level == levelFilter
                        matchSubject && matchLevel
                    }
                }

                // Mastery analytics aggregates
                val gradedPapers = progressList.filter { it.itemType == "PAPER" && it.lastScorePercent != null }
                val avgMastery = if (gradedPapers.isNotEmpty()) gradedPapers.mapNotNull { it.lastScorePercent }.average().toInt() else 0
                val offlineBooksCount = progressList.count { it.itemType == "BOOK" && it.isSavedOffline }
                val completedBooksCount = progressList.count { it.itemType == "BOOK" && it.progressPercent >= 100 }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "academy_banner") {
                        NexoraSectionBanner(
                            icon = Icons.Default.School,
                            eyebrow = "OPEN EDUCATION · FREE FOREVER",
                            title = "Science & Mathematics Books & Papers",
                            subtitle = "8 open STEM textbooks + timed/practice assessment papers with offline caching & printable PDF export.",
                            accentColor = SwissPrimaryBlue
                        )
                    }

                    item(key = "academy_mastery_analytics") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("MASTERY ANALYTICS", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SwissPrimaryBlue)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = SwissBlueWash, modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("AVG SCORE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SwissTextSecondary)
                                            Text("$avgMastery%", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SwissPrimaryBlue)
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(12.dp), color = SwissEmeraldWash, modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("OFFLINE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SwissTextSecondary)
                                            Text("$offlineBooksCount/${academyBooks.size}", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SwissEmerald)
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(12.dp), color = SwissAmberWash, modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("COMPLETED", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SwissTextSecondary)
                                            Text("${completedBooksCount + gradedPapers.size}", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SwissAmber)
                                        }
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (avgMastery / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = SwissEmerald,
                                    trackColor = SwissSurfaceSubtle
                                )
                            }
                        }
                    }

                    item(key = "academy_tabs") {
                        NexoraDivisionTabRow(
                            tabs = tabs,
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it },
                            accentColor = SwissPrimaryBlue
                        )
                    }

                    item(key = "academy_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("All", "Mathematics", "Science").forEach { chip ->
                                    FilterChip(selected = subjectFilter == chip, onClick = { subjectFilter = chip }, label = { Text(chip, fontSize = 11.5.sp) })
                                }
                                listOf("All Levels", "Foundational", "Intermediate", "Advanced").forEach { lvl ->
                                    FilterChip(selected = levelFilter == lvl, onClick = { levelFilter = lvl }, label = { Text(lvl, fontSize = 11.5.sp) })
                                }
                            }
                            if (selectedTab == 0) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("All Status", "Saved Offline", "Completed").forEach { st ->
                                        FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st, fontSize = 11.sp) })
                                    }
                                }
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        items(filteredBooks, key = { it.key }) { itemBook ->
                            val prog = progressMap[itemBook.key]
                            val isSaved = prog?.isSavedOffline == true
                            val pct = prog?.progressPercent ?: 0
                            NexoraSwissCard(
                                modifier = Modifier
                                    .clickable { activeBook = itemBook }
                                    .testTag("academy_book_${itemBook.key}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (itemBook.subject == "Mathematics") SwissBlueWash else SwissVioletWash,
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = if (itemBook.subject == "Mathematics") SwissPrimaryBlue else SwissViolet,
                                            modifier = Modifier.padding(11.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(itemBook.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                                        Text("${itemBook.discipline} · ${itemBook.level} · $pct% read", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, color = SwissPrimaryBlue)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(itemBook.description, fontFamily = InterFontFamily, fontSize = 12.5.sp, color = SwissTextSecondary)
                                    }
                                    IconButton(onClick = {
                                        platformViewModel.toggleAcademyOffline(itemBook.key, "BOOK", itemBook.title, itemBook.subject)
                                    }) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                                            contentDescription = "Save Offline",
                                            tint = if (isSaved) SwissEmerald else SwissTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredPapers, key = { it.key }) { itemPaper ->
                            val bestScore = progressMap[itemPaper.key]?.lastScorePercent
                            NexoraSwissCard(
                                modifier = Modifier
                                    .clickable { activePaper = itemPaper }
                                    .testTag("academy_paper_${itemPaper.key}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(14.dp), color = SwissEmeraldWash, modifier = Modifier.size(46.dp)) {
                                        Icon(Icons.Default.Quiz, contentDescription = null, tint = SwissEmerald, modifier = Modifier.padding(11.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(itemPaper.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissTextPrimary)
                                        Text(
                                            text = "${itemPaper.subject} · ${itemPaper.level} · ${itemPaper.questions.size} Qs · ${itemPaper.durationMinutes} min",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.5.sp,
                                            color = SwissTextSecondary
                                        )
                                    }
                                    if (bestScore != null) {
                                        Surface(shape = RoundedCornerShape(999.dp), color = SwissEmeraldWash) {
                                            Text(
                                                text = "$bestScore%",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                color = SwissEmerald,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
