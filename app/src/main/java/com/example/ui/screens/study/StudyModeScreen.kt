package com.example.ui.screens.study

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiRepository
import com.example.ui.components.NexoraBrandedBackground
import androidx.compose.material3.ScrollableTabRow
import com.example.ui.components.CameraCaptureDialog
import com.example.ui.components.DailyStudyReminderCard
import com.example.ui.components.HandsFreeVoiceQuestioningDialog
import com.example.ui.components.LearningPathStudio
import com.example.ui.components.OfflineStudyVaultView
import com.example.ui.components.PomodoroFocusTimerCard
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class SubjectInfo(
    val name: String,
    val nativeName: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val sampleTopics: List<String>
)

data class PedagogicalMethod(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val badge: String
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudyModeScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onStartStudy: () -> Unit,
    onStartVoiceTutor: () -> Unit,
    onOpenFlashcards: () -> Unit = {}
) {
    val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val subjects = remember {
        listOf(
            SubjectInfo(
                name = "Mathematics",
                nativeName = "ಗಣಿತ / गणित",
                description = "Calculus, Linear Algebra, Trigonometry, Geometry, LaTeX & Step-by-Step proofs",
                icon = Icons.Default.Calculate,
                color = Color(0xFF6366F1),
                sampleTopics = listOf("Calculus & Derivatives", "Linear Algebra & Matrices", "Trigonometric Proofs", "Probability & Statistics")
            ),
            SubjectInfo(
                name = "Science & Physics",
                nativeName = "ಭೌತಶಾಸ್ತ್ರ / भौतिक विज्ञान",
                description = "Mechanics, Thermodynamics, Optics, Quantum Physics & SI Unit derivations",
                icon = Icons.Default.Science,
                color = Color(0xFF06B6D4),
                sampleTopics = listOf("Laws of Motion & Forces", "Thermodynamics & Heat", "Optics & Light Waves", "Electromagnetism")
            ),
            SubjectInfo(
                name = "Chemistry",
                nativeName = "ರಸಾಯನಶಾಸ್ತ್ರ / रसायन",
                description = "Organic reaction mechanisms, Stoichiometry, IUPAC naming & Periodic trends",
                icon = Icons.Default.Science,
                color = Color(0xFF10B981),
                sampleTopics = listOf("Organic Mechanisms", "Stoichiometry & Moles", "Periodic Trends", "Chemical Bonding")
            ),
            SubjectInfo(
                name = "Biology",
                nativeName = "ಜೀವಶಾಸ್ತ್ರ / जीव विज्ञान",
                description = "Genetics, Cellular respiration, Human anatomy, Ecology & Medical physiology",
                icon = Icons.Default.MenuBook,
                color = Color(0xFF22C55E),
                sampleTopics = listOf("Cellular Respiration & DNA", "Genetics & Heredity", "Human Anatomy", "Ecology & Evolution")
            ),
            SubjectInfo(
                name = "Computer Science",
                nativeName = "ಕಂಪ್ಯೂಟರ್ ವಿಜ್ಞಾನ / कंप्यूटर",
                description = "Data Structures, Algorithms (Big-O), Kotlin, Python, System Design & Debugging",
                icon = Icons.Default.Code,
                color = Color(0xFF3B82F6),
                sampleTopics = listOf("Algorithms & Big-O", "Data Structures (Trees/Graphs)", "Kotlin & Jetpack Compose", "System Architecture")
            ),
            SubjectInfo(
                name = "Kannada",
                nativeName = "ಕನ್ನಡ ಭಾಷೆ ಮತ್ತು ಸಾಹಿತ್ಯ",
                description = "ಕನ್ನಡ ವ್ಯಾಕರಣ (ಸಂಧಿ, ಸಮಾಸ, ಛಂದಸ್ಸು), ಕವಿ ಪರಿಚಯ, ಗಾದೆಗಳ ವಿಸ್ತರಣೆ ಮತ್ತು ಪ್ರಬಂಧ",
                icon = Icons.Default.Translate,
                color = Color(0xFFEAB308),
                sampleTopics = listOf("ಕನ್ನಡ ವ್ಯಾಕರಣ (ಸಂಧಿ & ಸಮಾಸ)", "ಕವಿ ಪರಿಚಯ (ಪಂಪ, ಕುವೆಂಪು)", "ಗಾದೆ ಮಾತುಗಳ ವಿಸ್ತರಣೆ", "ಪ್ರಬಂಧ ರಚನೆ & ಪರೀಕ್ಷೆ")
            ),
            SubjectInfo(
                name = "Hindi",
                nativeName = "हिंदी भाषा एवं साहित्य",
                description = "हिंदी व्याकरण (समास, संधि, रस, छंद, अलंकार), दोहे (कबीर, तुलसी) व निबंध",
                icon = Icons.Default.Language,
                color = Color(0xFFF97316),
                sampleTopics = listOf("हिंदी व्याकरण (समास व संधि)", "कबीर व तुलसी के दोहे", "अलंकार एवं रस विचार", "निबंध एवं पत्र लेखन")
            ),
            SubjectInfo(
                name = "Arabic",
                nativeName = "اللغة العربية والعلوم",
                description = "النحو، الصرف، البلاغة، الإعراب، فقه اللغة وتفسير النصوص الكلاسيكية",
                icon = Icons.Default.Language,
                color = Color(0xFF14B8A6),
                sampleTopics = listOf("قواعد النحو والإعراب", "علم الصرف والميزان الصرفي", "البلاغة والتشبيه والاستعارة", "تحليل النصوص الأدبية")
            ),
            SubjectInfo(
                name = "English Literature",
                nativeName = "Language & Literature",
                description = "Rhetorical devices, PEEL essay writing, grammar mechanics & critical analysis",
                icon = Icons.Default.MenuBook,
                color = Color(0xFF8B5CF6),
                sampleTopics = listOf("Essay Structuring (PEEL/Thesis)", "Grammar & Sentence Mechanics", "Poetry & Literary Analysis", "Critical Reading Comprehension")
            ),
            SubjectInfo(
                name = "Social Science",
                nativeName = "ಸಮಾಜ ವಿಜ್ಞಾನ / इतिहास",
                description = "World & Indian history timelines, civics, democratic constitutions & geography",
                icon = Icons.Default.Public,
                color = Color(0xFFEC4899),
                sampleTopics = listOf("Historical Timelines & Treaties", "Constitution & Democratic Civics", "Physical & Economic Geography", "Macroeconomics Principles")
            )
        )
    }

    val pedagogicalMethods = remember {
        listOf(
            PedagogicalMethod("STEP_BY_STEP", "Step-by-Step Solver", "Formulas, methodical derivations & verification", "📐", "Most Popular"),
            PedagogicalMethod("SOCRATIC", "Socratic Questioning", "Guided hints and probing questions to trigger eureka", "🧠", "Deep Thinking"),
            PedagogicalMethod("QUIZ", "Quiz & Active Recall", "Diagnostic practice questions with instant rationales", "📝", "Self-Testing"),
            PedagogicalMethod("EXAM_PREP", "High-Yield Exam Strategy", "Formulas, cheat sheets, trap choices & shortcuts", "🎯", "Score Booster"),
            PedagogicalMethod("FEYNMAN", "Feynman Simplifier (ELI5)", "Clear real-world analogies without heavy jargon", "💡", "Intuition"),
            PedagogicalMethod("ESSAY_FEEDBACK", "Rubric & Code Grader", "Constructive evaluation with line-by-line rewrites", "✍️", "Review"),
            PedagogicalMethod("LANGUAGE_IMMERSION", "Bilingual Immersion", "Word-by-word grammar breakdown & etymology", "🌐", "Bilingual")
        )
    }

    val educationLevels = remember {
        listOf(
            "Elementary / Middle",
            "High School (AP/IB)",
            "College / University",
            "Competitive Exams (JEE/NEET/SAT/GRE)"
        )
    }

    val quickTutorPrompts = remember {
        listOf(
            "🧩 Break down step-by-step with formulas and derivations",
            "🧪 Explain this concept using a vivid real-world experiment",
            "📐 Prove this theorem/formula from first principles",
            "📝 Generate 3 high-yield practice questions with answers",
            "⚠️ What are the top 3 common mistakes students make?",
            "💡 Explain this like I am a 10-year-old (Feynman method)",
            "🔍 Inspect my solution and pinpoint where I made an error",
            "⏱️ Give me a rapid 60-second summary and formula cheat sheet"
        )
    }

    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.name == uiState.subject } ?: subjects[0])
    }
    var selectedLevel by remember {
        mutableStateOf(uiState.studyLevel.ifBlank { educationLevels[1] })
    }
    var selectedMethod by remember {
        mutableStateOf(pedagogicalMethods.find { it.id == uiState.studyMethod } ?: pedagogicalMethods[0])
    }
    var customGoalText by remember {
        mutableStateOf(uiState.customStudyGoal)
    }
    var unlimitedCreditsActive by remember {
        mutableStateOf(uiState.unlimitedCreditEnabled)
    }
    var showContextPreview by remember {
        mutableStateOf(false)
    }
    var showCameraDialog by remember {
        mutableStateOf(false)
    }
    var problemBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }
    var problemBase64 by remember {
        mutableStateOf<String?>(null)
    }
    var problemPromptText by remember {
        mutableStateOf("Please analyze this academic problem step-by-step with all formulas, principles, and clear derivations.")
    }
    var selectedVisionTask by remember {
        mutableStateOf("STEP_BY_STEP")
    }

    // Continuous Voice-to-Text & Hands-Free Follow-up State
    val isListening by chatViewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by chatViewModel.voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val isContinuousVoiceActive by chatViewModel.voiceManager.isContinuousActive.collectAsStateWithLifecycle()
    val recognizedSpeechText by chatViewModel.voiceManager.recognizedText.collectAsStateWithLifecycle()
    val audioRmsLevel by chatViewModel.voiceManager.audioRmsLevel.collectAsStateWithLifecycle()

    // Learning Paths & Offline Vault State Flows from Room
    val userLearningPaths by chatViewModel.userLearningPaths.collectAsStateWithLifecycle()
    val cachedStudyMaterials by chatViewModel.cachedStudyMaterials.collectAsStateWithLifecycle()
    val favoriteStudyMaterials by chatViewModel.favoriteStudyMaterials.collectAsStateWithLifecycle()
    var selectedStudyTab by remember { mutableStateOf(0) } // 0: Solver & Tutor, 1: Learning Path, 2: Offline Vault

    var handsFreeAutoFollowUp by remember { mutableStateOf(true) }
    var selectedVoiceLanguage by remember { mutableStateOf(uiState.voiceTutorLanguage.ifBlank { "en-US" }) }
    var liveVoiceQuestionDraft by remember { mutableStateOf("") }
    var showHandsFreeVoiceDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            chatViewModel.startContinuousVoiceStudy(selectedVoiceLanguage)
            Toast.makeText(context, "🎙️ Hands-Free Continuous Voice Tutor Active!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Microphone permission is required for hands-free voice interface", Toast.LENGTH_SHORT).show()
        }
    }

    // Sync live recognized voice into draft
    LaunchedEffect(recognizedSpeechText) {
        if (recognizedSpeechText.isNotBlank()) {
            liveVoiceQuestionDraft = recognizedSpeechText
        }
    }

    // Set up voice callbacks for hands-free continuous follow-ups
    DisposableEffect(Unit) {
        chatViewModel.voiceManager.onSpeechFinalResult = { speech ->
            if (speech.isNotBlank()) {
                liveVoiceQuestionDraft = speech
            }
        }

        chatViewModel.voiceManager.onSpeakingFinished = {
            if (handsFreeAutoFollowUp && hasMicPermission) {
                scope.launch {
                    delay(350)
                    chatViewModel.voiceManager.startListening(selectedVoiceLanguage)
                }
            }
        }

        onDispose {
            chatViewModel.voiceManager.stopContinuousListening()
            chatViewModel.voiceManager.onSpeechFinalResult = null
            chatViewModel.voiceManager.onSpeakingFinished = null
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                val base64 = AiRepository.bitmapToBase64(bitmap)
                problemBitmap = bitmap
                problemBase64 = base64
                Toast.makeText(context, "Problem photo loaded! Choose an action or solve.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(PrimaryIndigo, SecondaryCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Study Hub & World Degrees",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "NEXORA AI • BY S.K AI TECH",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = FuturisticGoldLight,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Flashcard Decks Studio Action
                    IconButton(
                        onClick = onOpenFlashcards,
                        modifier = Modifier.testTag("study_top_flashcards_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Style,
                            contentDescription = "Flashcard Decks",
                            tint = FuturisticCyanAccent
                        )
                    }

                    // Camera Problem Capture Action
                    IconButton(
                        onClick = { showCameraDialog = true },
                        modifier = Modifier.testTag("study_top_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Scan Problem with Camera",
                            tint = PrimaryIndigo
                        )
                    }

                    // Unlimited credits indicator pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = "Unlimited Credits",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "FREE ∞",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // STUDY HUB TOP NAVIGATION TABS (TUTOR, WORLD DEGREES, YT LECTURES, ROADMAPS, VAULT)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF131826),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedStudyTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    edgePadding = 6.dp,
                    indicator = {},
                    divider = {}
                ) {
                    val tabs = listOf(
                        Pair("Tutor & Focus", Icons.Default.School),
                        Pair("World Degrees & Lessons", Icons.Default.MenuBook),
                        Pair("Top YouTube Lectures", Icons.Default.OndemandVideo),
                        Pair(if (userLearningPaths.isNotEmpty()) "Roadmaps (${userLearningPaths.size})" else "Roadmaps", Icons.Default.AutoAwesome),
                        Pair(if (cachedStudyMaterials.isNotEmpty()) "Vault (${cachedStudyMaterials.size})" else "Vault", Icons.Default.Book)
                    )

                    tabs.forEachIndexed { index, (label, icon) ->
                        val isSelected = selectedStudyTab == index
                        Tab(
                            selected = isSelected,
                            onClick = { selectedStudyTab = index },
                            text = {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) {
                                        when (index) {
                                            0 -> PrimaryIndigo
                                            1 -> Color(0xFF8B5CF6)
                                            2 -> Color(0xFFDC2626)
                                            3 -> FuturisticGoldPrimary
                                            else -> SecondaryCyan
                                        }
                                    } else Color.Transparent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) {
                                                if (index == 3 || index == 4) Color.Black else Color.White
                                            } else Color.Gray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = label,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) {
                                                if (index == 3 || index == 4) Color.Black else Color.White
                                            } else Color.LightGray
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedStudyTab == 1) {
                // TAB 1: ALL WORLD DEGREES & GRADE LESSONS (6 SECTIONS)
                WorldDegreesStudyHub(
                    aiRepository = chatViewModel.aiRepository,
                    onStartStudyWithPrompt = { prompt ->
                        chatViewModel.configureStudySession(
                            subject = selectedSubject.name,
                            level = selectedLevel,
                            method = "STEP_BY_STEP",
                            goal = prompt
                        )
                        chatViewModel.startNewChat("STUDY", selectedSubject.name)
                        onStartStudy()
                        chatViewModel.sendMessage(prompt)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (selectedStudyTab == 2) {
                // TAB 2: TOP YOUTUBE EDUCATIONAL & LECTURE VIDEOS (ENGLISH, KANNADA, HINDI, ALL LANGUAGES)
                YouTubeLecturesStudio(
                    aiRepository = chatViewModel.aiRepository,
                    currentDegreeCode = null,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (selectedStudyTab == 3) {
                // TAB 3: STEP-BY-STEP LEARNING PATH ROADMAP STUDIO
                val activePath = uiState.activeLearningPath ?: userLearningPaths.firstOrNull()

                // DAILY STUDY REMINDER ALARM & MOTIVATION CONTROLLER
                DailyStudyReminderCard(
                    activeSubject = activePath?.topic ?: selectedSubject.name,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LearningPathStudio(
                    learningPaths = userLearningPaths,
                    activePath = activePath,
                    isGenerating = uiState.isGeneratingLearningPath,
                    defaultSubject = selectedSubject.name,
                    onGeneratePath = { subject, topic, level, goal ->
                        chatViewModel.generateLearningPath(subject, topic, level, goal)
                    },
                    onToggleTask = { pathId, milestoneId, taskId, done ->
                        chatViewModel.toggleLearningTask(pathId, milestoneId, taskId, done)
                    },
                    onSelectPath = { path ->
                        chatViewModel.selectLearningPath(path)
                    },
                    onDeletePath = { pathId ->
                        chatViewModel.deleteLearningPath(pathId)
                    },
                    onLaunchStudyForTask = { taskTitle, subject ->
                        chatViewModel.configureStudySession(
                            subject = subject,
                            level = selectedLevel,
                            method = "STEP_BY_STEP",
                            goal = "Master $taskTitle"
                        )
                        chatViewModel.startNewChat("STUDY", subject)
                        onStartStudy()
                        chatViewModel.sendMessage("Please guide me step-by-step through: $taskTitle")
                    }
                )
            } else if (selectedStudyTab == 4) {
                // TAB 4: OFFLINE STUDY VAULT (ROOM DB CACHED NOTES & DERIVATIONS)
                OfflineStudyVaultView(
                    cachedMaterials = cachedStudyMaterials,
                    favoriteMaterials = favoriteStudyMaterials,
                    onToggleFavorite = { id, isFav ->
                        chatViewModel.toggleFavoriteMaterial(id, isFav)
                    },
                    onDeleteMaterial = { id ->
                        chatViewModel.deleteStudyMaterial(id)
                    }
                )
            } else {
                // TAB 0: INTERACTIVE TUTOR, FOCUS TIMER, CAMERA VISION SOLVER & CURRICULUM
                // DAILY STUDY REMINDERS ACCORDION / CARD
                DailyStudyReminderCard(
                    activeSubject = selectedSubject.name,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // BUILT-IN POMODORO FOCUS TIMER CARD
                PomodoroFocusTimerCard(
                    activeSubject = selectedSubject.name,
                    onLaunchStudySession = {
                        chatViewModel.configureStudySession(
                            subject = selectedSubject.name,
                            level = selectedLevel,
                            method = selectedMethod.id,
                            goal = customGoalText
                        )
                        chatViewModel.startNewChat("STUDY", selectedSubject.name)
                        onStartStudy()
                    },
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // CAMERA SCAN & VISUAL PROBLEM SOLVER CARD
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("camera_problem_solver_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryIndigo.copy(alpha = 0.35f))
                ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(PrimaryIndigo, SecondaryCyan))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Camera Problem Solver",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Multimodal Neural 3.5 Visual Analysis",
                                    fontSize = 11.sp,
                                    color = PrimaryIndigo,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryIndigo.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "NEXORA AI",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryIndigo,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Snap or upload photos of handwritten equations, textbook problems, science diagrams, or essays for instant step-by-step visual explanations.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Buttons to capture or upload
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showCameraDialog = true },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                                .testTag("camera_capture_problem_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Take Photo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("gallery_upload_problem_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gallery", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }

                    // Problem Preview & Analysis Options (if image captured)
                    AnimatedVisibility(visible = problemBitmap != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Captured Academic Problem",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        IconButton(
                                            onClick = {
                                                problemBitmap = null
                                                problemBase64 = null
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove photo",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    problemBitmap?.let { bmp ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color.Black.copy(alpha = 0.05f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "Captured Problem Preview",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Quick Vision Task Chips
                                    Text(
                                        text = "Choose Visual Analysis Goal:",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            "STEP_BY_STEP" to "📐 Step-by-Step Solution",
                                            "FIND_ERROR" to "🔍 Find Mistake in My Work",
                                            "EXPLAIN_CONCEPT" to "💡 Explain Principles (ELI5)",
                                            "SIMILAR_PRACTICE" to "📝 Generate 3 Similar Problems"
                                        ).forEach { (taskId, taskTitle) ->
                                            val isSelected = selectedVisionTask == taskId
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isSelected) PrimaryIndigo.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, PrimaryIndigo) else null,
                                                modifier = Modifier.clickable {
                                                    selectedVisionTask = taskId
                                                    problemPromptText = when (taskId) {
                                                        "STEP_BY_STEP" -> "Please analyze this ${selectedSubject.name} problem step-by-step with all equations, formulas, derivations, and final verification."
                                                        "FIND_ERROR" -> "Please carefully inspect this handwritten work, identify where any errors occurred, and explain the correct method."
                                                        "EXPLAIN_CONCEPT" -> "Please explain the fundamental concepts and principles shown in this image with an intuitive real-world analogy."
                                                        else -> "Please solve this problem and generate 3 similar high-yield practice problems with detailed solutions."
                                                    }
                                                }
                                            ) {
                                                Text(
                                                    text = taskTitle,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = problemPromptText,
                                        onValueChange = { problemPromptText = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("problem_prompt_input"),
                                        shape = RoundedCornerShape(10.dp),
                                        placeholder = { Text("Instructions for NEXORA AI...", fontSize = 12.sp) },
                                        maxLines = 3,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryIndigo
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            if (problemBitmap != null && problemBase64 != null) {
                                                chatViewModel.configureStudySession(
                                                    subject = selectedSubject.name,
                                                    level = selectedLevel,
                                                    method = selectedMethod.id,
                                                    goal = customGoalText
                                                )
                                                chatViewModel.attachImage(
                                                    problemBitmap!!,
                                                    problemBase64!!,
                                                    "problem_photo_${System.currentTimeMillis()}.jpg"
                                                )
                                                chatViewModel.startNewChat("STUDY", selectedSubject.name)
                                                chatViewModel.sendMessage(problemPromptText)
                                                onStartStudy()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("solve_problem_ai_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("⚡ Solve with NEXORA AI", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            // UNLIMITED CREDITS HERO CARD & ENGINE CONTROL
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("unlimited_credits_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF1E1B4B),
                                    Color(0xFF312E81)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF10B981).copy(alpha = 0.25f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AllInclusive,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "UNLIMITED CREDITS ACTIVE",
                                            color = Color(0xFF34D399),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }

                            Switch(
                                checked = unlimitedCreditsActive,
                                onCheckedChange = { checked ->
                                    unlimitedCreditsActive = checked
                                    chatViewModel.toggleUnlimitedCredits(checked)
                                    Toast.makeText(
                                        context,
                                        if (checked) "⚡ Unlimited NEXORA AI Credits Activated!" else "Standard Quota Set",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10B981),
                                    uncheckedThumbColor = Color.LightGray,
                                    uncheckedTrackColor = Color.DarkGray
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Infinite Learning & High-Speed Neural Tier",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Zero token caps, unrestricted formula derivations, full multimodal image analysis, and unlimited voice-to-voice tutoring sessions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Features Badges Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Tokens", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                    Text("∞ Unlimited", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Speed", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                    Text("⚡ Turbo Stream", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Grounding", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                    Text("🔍 Real-Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CONTINUOUS HANDS-FREE VOICE TUTOR & FOLLOW-UP Q&A CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continuous_voice_tutor_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (isListening) Color(0xFFEF4444) else if (isContinuousVoiceActive) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header with animated mic
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                            val pulseScale by infiniteTransition.animateFloat(
                                initialValue = 0.92f,
                                targetValue = 1.08f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(800, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "mic_scale"
                            )

                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isListening) Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316)))
                                        else if (isSpeaking) Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4)))
                                        else Brush.linearGradient(listOf(PrimaryIndigo, SecondaryCyan))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Default.Mic else if (isSpeaking) Icons.Default.VolumeUp else Icons.Default.Hearing,
                                    contentDescription = "Voice State",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Hands-Free Voice Tutor",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ask continuous follow-up questions hands-free",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        // State Status Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isListening -> Color(0xFFEF4444).copy(alpha = 0.18f)
                                isSpeaking -> Color(0xFF10B981).copy(alpha = 0.18f)
                                uiState.isStreaming -> PrimaryIndigo.copy(alpha = 0.18f)
                                isContinuousVoiceActive -> Color(0xFF6366F1).copy(alpha = 0.18f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isListening -> Color(0xFFEF4444)
                                                isSpeaking -> Color(0xFF10B981)
                                                uiState.isStreaming -> PrimaryIndigo
                                                isContinuousVoiceActive -> Color(0xFF6366F1)
                                                else -> Color.Gray
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = when {
                                        isListening -> "LISTENING"
                                        isSpeaking -> "SPEAKING"
                                        uiState.isStreaming -> "THINKING"
                                        isContinuousVoiceActive -> "CONTINUOUS ON"
                                        else -> "READY"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        isListening -> Color(0xFFEF4444)
                                        isSpeaking -> Color(0xFF10B981)
                                        uiState.isStreaming -> PrimaryIndigo
                                        isContinuousVoiceActive -> Color(0xFF6366F1)
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Audio Level Waveform Visualizer
                    if (isListening || isContinuousVoiceActive) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val barCount = 18
                                for (i in 0 until barCount) {
                                    val factor = ((i % 5) + 1) / 5f
                                    val barHeight = if (isListening) {
                                        (8.dp + (audioRmsLevel * 2.2f * factor).dp).coerceIn(6.dp, 32.dp)
                                    } else {
                                        6.dp
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(
                                                if (isListening) Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B)))
                                                else Brush.verticalGradient(listOf(PrimaryIndigo.copy(alpha = 0.4f), PrimaryIndigo.copy(alpha = 0.2f)))
                                            )
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Live Speech-to-Text Transcription Draft Box
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("speech_transcription_box"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (liveVoiceQuestionDraft.isNotBlank()) PrimaryIndigo.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isListening) "🎙️ Transcribing speech in real-time:" else "🗣️ Spoken Question / Follow-up:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isListening) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (liveVoiceQuestionDraft.isNotBlank()) {
                                    Text(
                                        text = "Clear",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.clickable {
                                            liveVoiceQuestionDraft = ""
                                            chatViewModel.voiceManager.clearRecognizedText()
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (liveVoiceQuestionDraft.isNotBlank()) "“$liveVoiceQuestionDraft”"
                                else "Speak your question into the mic or tap 'Start Hands-Free' below...",
                                fontSize = 13.sp,
                                fontStyle = if (liveVoiceQuestionDraft.isBlank()) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal,
                                color = if (liveVoiceQuestionDraft.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Language Selection Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Speech Language:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "en-US" to "🇺🇸 EN",
                                "kn-IN" to "🇮🇳 ಕನ್ನಡ",
                                "hi-IN" to "🇮🇳 हिंदी",
                                "ar-SA" to "🇸🇦 عربي"
                            ).forEach { (code, label) ->
                                val isSelected = selectedVoiceLanguage == code
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedVoiceLanguage = code
                                        chatViewModel.setVoiceTutorLanguage(code)
                                        if (isContinuousVoiceActive) {
                                            chatViewModel.startContinuousVoiceStudy(code)
                                        }
                                    },
                                    label = { Text(label, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryIndigo,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Hands-Free Auto Follow-up Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hands-Free Auto Follow-Up",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Keep mic active after tutor answers for subsequent questions",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        Switch(
                            checked = handsFreeAutoFollowUp,
                            onCheckedChange = {
                                handsFreeAutoFollowUp = it
                                chatViewModel.setVoiceTutorHandsFree(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryIndigo
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Spoken Follow-up Prompts
                    Text(
                        text = "Quick Follow-Up Prompts (Tap or speak):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Explain step 2 again",
                            "Give me a real-world example",
                            "Can you simplify this for me?",
                            "Why does that formula work?",
                            "Test my knowledge with a quiz question",
                            "What is the easiest way to remember this?"
                        ).forEach { prompt ->
                            SuggestionChip(
                                onClick = {
                                    liveVoiceQuestionDraft = prompt
                                },
                                label = { Text(prompt, fontSize = 11.sp) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Toggle Continuous Listening Button
                        Button(
                            onClick = {
                                if (hasMicPermission) {
                                    if (isContinuousVoiceActive || isListening) {
                                        chatViewModel.stopContinuousVoiceStudy()
                                        Toast.makeText(context, "Voice listening paused", Toast.LENGTH_SHORT).show()
                                    } else {
                                        chatViewModel.startContinuousVoiceStudy(selectedVoiceLanguage)
                                        Toast.makeText(context, "🎙️ Hands-free listening started! Speak your question.", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                                .testTag("toggle_continuous_voice_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening || isContinuousVoiceActive) Color(0xFFEF4444) else PrimaryIndigo
                            )
                        ) {
                            Icon(
                                imageVector = if (isListening || isContinuousVoiceActive) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isListening || isContinuousVoiceActive) "Stop Mic" else "Start Hands-Free",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }

                        // Hands-Free RecognizerIntent Modal Dialog Button
                        OutlinedButton(
                            onClick = { showHandsFreeVoiceDialog = true },
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("open_voice_dialog_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "Voice Dialog Modal",
                                tint = FuturisticGoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Send / Ask Tutor Button
                        Button(
                            onClick = {
                                val query = liveVoiceQuestionDraft.trim()
                                if (query.isNotBlank()) {
                                    chatViewModel.configureStudySession(
                                        subject = selectedSubject.name,
                                        level = selectedLevel,
                                        method = selectedMethod.id,
                                        goal = customGoalText
                                    )
                                    if (problemBitmap != null && problemBase64 != null) {
                                        chatViewModel.attachImage(
                                            problemBitmap!!,
                                            problemBase64!!,
                                            "problem_photo_${System.currentTimeMillis()}.jpg"
                                        )
                                    }
                                    chatViewModel.startNewChat("STUDY", selectedSubject.name)
                                    chatViewModel.sendMessage(query)
                                    liveVoiceQuestionDraft = ""
                                    onStartStudy()
                                } else {
                                    // If no query yet, launch voice tutor
                                    chatViewModel.configureStudySession(
                                        subject = selectedSubject.name,
                                        level = selectedLevel,
                                        method = selectedMethod.id,
                                        goal = customGoalText
                                    )
                                    chatViewModel.setMode("VOICE_TUTOR", selectedSubject.name)
                                    chatViewModel.startVoiceTutorSession(selectedSubject.name, selectedLevel)
                                    onStartVoiceTutor()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("ask_voice_tutor_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (liveVoiceQuestionDraft.isNotBlank()) Color(0xFF10B981) else SecondaryCyan
                            )
                        ) {
                            Icon(
                                imageVector = if (liveVoiceQuestionDraft.isNotBlank()) Icons.Default.Send else Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (liveVoiceQuestionDraft.isNotBlank()) "Ask Tutor" else "Voice Orb",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 1: PEDAGOGICAL TUTOR STRATEGY / METHOD
            Text(
                text = "1. SELECT PEDAGOGICAL TUTOR METHOD",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pedagogicalMethods.forEach { method ->
                    val isSelected = selectedMethod.id == method.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedMethod = method
                                chatViewModel.setStudyMethod(method.id)
                            }
                            .testTag("method_card_${method.id.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryIndigo.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryIndigo) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryIndigo.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(method.iconEmoji, fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = method.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) PrimaryIndigo.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = method.badge,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = method.subtitle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 2: ACADEMIC LEVEL
            Text(
                text = "2. SELECT TARGET EDUCATION LEVEL",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                educationLevels.forEach { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = {
                            selectedLevel = level
                            chatViewModel.setStudyLevel(level)
                        },
                        label = { Text(level, fontSize = 11.5.sp, fontWeight = FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryIndigo.copy(alpha = 0.18f),
                            selectedLabelColor = PrimaryIndigo
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 3: SUBJECT CONTEXT MATRIX
            Text(
                text = "3. SELECT SUBJECT & DOMAIN CONTEXT",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                subjects.forEach { subject ->
                    val isSelected = selectedSubject.name == subject.name
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedSubject = subject
                                chatViewModel.setMode("STUDY", subject.name)
                            }
                            .testTag("subject_card_${subject.name.lowercase().replace(" ", "_")}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) subject.color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, subject.color) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(subject.color.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = subject.icon,
                                        contentDescription = subject.name,
                                        tint = subject.color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = subject.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = subject.nativeName,
                                            fontSize = 11.5.sp,
                                            color = subject.color,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = subject.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }

                            // Sample topic pills for selected subject
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Quick Topic Focus:",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = subject.color
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    subject.sampleTopics.forEach { topic ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = subject.color.copy(alpha = 0.15f),
                                            modifier = Modifier.clickable {
                                                customGoalText = topic
                                                chatViewModel.setCustomStudyGoal(topic)
                                                Toast.makeText(context, "Set focus: $topic", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Text(
                                                text = topic,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = subject.color,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 4: CUSTOM SYLLABUS & CONTEXT INJECTION
            Text(
                text = "4. CUSTOM TOPIC OR SYLLABUS INJECTION",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = customGoalText,
                onValueChange = {
                    customGoalText = it
                    chatViewModel.setCustomStudyGoal(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_study_goal_input"),
                shape = RoundedCornerShape(14.dp),
                placeholder = {
                    Text(
                        "e.g. Focus on Chapter 5 Laws of Motion, or Kannada Sandhi proofs...",
                        fontSize = 12.5.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (customGoalText.isNotBlank()) {
                        IconButton(onClick = {
                            customGoalText = ""
                            chatViewModel.setCustomStudyGoal("")
                        }) {
                            Text("✕", fontSize = 14.sp, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryIndigo,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // SECTION 5: STRUCTURED TUTOR PROMPT GENERATORS
            Text(
                text = "5. STRUCTURED TUTOR PROMPTS (QUICK LAUNCH)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                quickTutorPrompts.forEach { prompt ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                chatViewModel.configureStudySession(
                                    subject = selectedSubject.name,
                                    level = selectedLevel,
                                    method = selectedMethod.id,
                                    goal = customGoalText
                                )
                                chatViewModel.startNewChat("STUDY", selectedSubject.name)
                                chatViewModel.sendMessage(prompt)
                                onStartStudy()
                            }
                            .testTag("tutor_prompt_chip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = prompt,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Expandable Context Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showContextPreview = !showContextPreview },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Preview Injected Neural System Context",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }
                        Icon(
                            imageVector = if (showContextPreview) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = showContextPreview) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("🎯 Target: ${selectedSubject.name} (${selectedLevel})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("🧠 Method: ${selectedMethod.title}", fontSize = 11.sp)
                                    Text("⚡ Credits: Unlimited Enterprise Tier (∞ Tokens)", fontSize = 11.sp, color = Color(0xFF10B981))
                                    if (customGoalText.isNotBlank()) {
                                        Text("📌 Goal: $customGoalText", fontSize = 11.sp, color = PrimaryIndigo)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PRIMARY LAUNCH ACTION BUTTONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Camera Scan Problem Action
                Button(
                    onClick = { showCameraDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("launch_camera_problem_action"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4F46E5)
                    )
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Snap Problem",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Voice Tutor Button
                Button(
                    onClick = {
                        chatViewModel.configureStudySession(
                            subject = selectedSubject.name,
                            level = selectedLevel,
                            method = selectedMethod.id,
                            goal = customGoalText
                        )
                        chatViewModel.setMode("VOICE_TUTOR", selectedSubject.name)
                        chatViewModel.startVoiceTutorSession(selectedSubject.name, selectedLevel)
                        onStartVoiceTutor()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("launch_voice_tutor_action"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryIndigo
                    )
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Voice Tutor",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Text Study Chat Button
                Button(
                    onClick = {
                        chatViewModel.configureStudySession(
                            subject = selectedSubject.name,
                            level = selectedLevel,
                            method = selectedMethod.id,
                            goal = customGoalText
                        )
                        chatViewModel.startNewChat("STUDY", selectedSubject.name)
                        onStartStudy()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("launch_text_study_action"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F172A)
                    )
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Study Chat",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

            Spacer(modifier = Modifier.height(16.dp))

            // A.Y.S AI TEAM BRAND FOOTER
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF101524),
                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ays_team_footer_badge")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = FuturisticGoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APP CREATED BY A.Y.S AI TEAM",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = FuturisticGoldLight,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Text(
                        text = "v3.0 • Offline Ready",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showCameraDialog) {
        CameraCaptureDialog(
            onDismiss = { showCameraDialog = false },
            onPhotoCaptured = { bitmap ->
                val base64 = AiRepository.bitmapToBase64(bitmap)
                problemBitmap = bitmap
                problemBase64 = base64
                Toast.makeText(context, "Problem photo captured! Ready for visual analysis.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showHandsFreeVoiceDialog) {
        HandsFreeVoiceQuestioningDialog(
            chatViewModel = chatViewModel,
            initialPrompt = "Ask ${selectedSubject.name} Tutor (Voice Question)...",
            contextTitle = "${selectedSubject.name} Tutor",
            onDismiss = { showHandsFreeVoiceDialog = false },
            onDirectSendQuestion = { question ->
                chatViewModel.configureStudySession(
                    subject = selectedSubject.name,
                    level = selectedLevel,
                    method = selectedMethod.id,
                    goal = customGoalText
                )
                if (problemBitmap != null && problemBase64 != null) {
                    chatViewModel.attachImage(
                        problemBitmap!!,
                        problemBase64!!,
                        "problem_photo_${System.currentTimeMillis()}.jpg"
                    )
                }
                chatViewModel.startNewChat("STUDY", selectedSubject.name)
                chatViewModel.sendMessage(question)
                onStartStudy()
            }
        )
    }
}
