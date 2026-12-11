package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.repository.AdminRepository
import com.example.data.repository.AiRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.ChatRepository
import com.example.data.repository.FlashcardRepository
import com.example.data.repository.QuizRepository
import com.example.service.VoiceManager
import com.example.service.DeviceControlManager
import com.example.service.AutomationWorkStudioEngine
import com.example.service.NexarvisCommandEngine
import com.example.service.NexarvisPluginRegistry
import com.example.ui.navigation.Screen
import com.example.ui.screens.admin.AdminScreen
import com.example.ui.screens.agent.AgentModeScreen
import com.example.ui.screens.appbuilder.AppWebStudioScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.automation.AutomationWorkStudioScreen
import com.example.ui.screens.chat.ChatScreen
import com.example.ui.components.NexoraBrandedBackground
import com.example.ui.components.NexoraProUpgradeGate
import com.example.ui.screens.code.CodeStudioScreen
import com.example.ui.screens.code.PythonSystemScreen
import com.example.ui.screens.create.CreateCenterScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.crypto.CryptoCurrencyScreen
import com.example.ui.screens.device.DeviceControlScreen
import com.example.ui.screens.engineering.EngineeringStudiesScreen
import com.example.ui.screens.files.FileAnalysisScreen
import com.example.ui.screens.nexarvis.NexarvisCommandCentreScreen
import com.example.ui.screens.office.OfficeToolsScreen
import com.example.ui.screens.planner.DatePlannerScreen
import com.example.ui.screens.plugins.PluginHubScreen
import com.example.ui.screens.prompt.PromptGeneratorScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.project.ProjectWorkspaceScreen
import com.example.ui.screens.study.FlashcardsStudioScreen
import com.example.ui.screens.study.StudyModeScreen
import com.example.ui.screens.study.VoiceTutorScreen
import com.example.ui.screens.transcribe.AudioTranscribeScreen
import com.example.ui.screens.payment.PaymentScreen
import com.example.ui.screens.platform.NexoraAcademyScreen
import com.example.ui.screens.platform.NexoraLabsScreen
import com.example.ui.screens.platform.NexoraPrismScreen
import com.example.ui.screens.platform.NexoraSolutionsScreen
import com.example.ui.screens.platform.NexoraToolsScreen
import com.example.ui.screens.upgrade.UpgradeScreen
import com.example.ui.screens.vision.CameraVisionScreen
import com.example.ui.screens.voice.LiveVoiceScreen
import com.example.ui.theme.NexoraAiTheme
import com.example.ui.theme.VisionAiTheme
import com.example.ui.screens.codeacademy.CodeAcademyScreen
import com.example.ui.screens.kids.KidsLearningScreen
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.CodeAcademyViewModel
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.NexarvisViewModel
import com.example.ui.viewmodel.NexoraPlatformViewModel

class MainActivity : ComponentActivity() {

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = androidx.activity.SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        // Pre-warm TLS/HTTP2 socket to AI backend so first question answers immediately
        com.example.data.api.NexoraAiClient.warmUpConnectionAsync()

        val database = AppDatabase.getInstance(applicationContext)
        val authRepository = AuthRepository(database.userDao(), applicationContext)
        val chatRepository = ChatRepository(database.chatDao(), database.messageDao())
        val adminRepository = AdminRepository(database.adminDao(), database.userDao())
        val aiRepository = AiRepository(database.adminDao())
        val quizRepository = QuizRepository(database.quizDao(), aiRepository)
        val flashcardRepository = FlashcardRepository(database.flashcardDao())
        val learningPathRepository = com.example.data.repository.LearningPathRepository(database.learningPathDao(), aiRepository)
        val studyMaterialRepository = com.example.data.repository.StudyMaterialRepository(database.studyMaterialDao())
        val voiceManager = VoiceManager(applicationContext)

        val authViewModel = AuthViewModel(authRepository)
        val chatViewModel = ChatViewModel(
            chatRepository = chatRepository,
            aiRepository = aiRepository,
            voiceManager = voiceManager,
            quizRepository = quizRepository,
            learningPathRepository = learningPathRepository,
            studyMaterialRepository = studyMaterialRepository,
            authRepository = authRepository,
            flashcardRepository = flashcardRepository
        )
        val dashboardViewModel = DashboardViewModel(chatRepository, adminRepository)
        val adminViewModel = AdminViewModel(adminRepository)
        val platformViewModel = NexoraPlatformViewModel(database.nexoraPlatformDao())
        val deviceControlManager = DeviceControlManager(applicationContext)
        val automationEngine = AutomationWorkStudioEngine(applicationContext, deviceControlManager, aiRepository)
        val nexarvisPluginRegistry = NexarvisPluginRegistry(applicationContext, deviceControlManager)
        val nexarvisCommandEngine = NexarvisCommandEngine(
            context = applicationContext,
            deviceControlManager = deviceControlManager,
            automationEngine = automationEngine,
            pluginRegistry = nexarvisPluginRegistry
        )
        val nexarvisRepository = com.example.data.repository.NexarvisRepository(database.nexarvisDao())
        val nexarvisToolRegistry = com.example.nexarvis.core.NexarvisToolRegistry()
        com.example.nexarvis.android.NexarvisCapabilityBridge.registerAllTools(
            registry = nexarvisToolRegistry,
            commandEngine = nexarvisCommandEngine,
            platformDao = database.nexoraPlatformDao(),
            nexarvisRepository = nexarvisRepository
        )
        val nexarvisOrchestrator = com.example.nexarvis.core.NexarvisIntelligenceOrchestrator(nexarvisToolRegistry)
        val nexarvisViewModel = NexarvisViewModel(
            appContext = applicationContext,
            commandEngine = nexarvisCommandEngine,
            deviceControlManager = deviceControlManager,
            automationEngine = automationEngine,
            pluginRegistry = nexarvisPluginRegistry,
            voiceManager = voiceManager,
            toolRegistry = nexarvisToolRegistry,
            orchestrator = nexarvisOrchestrator,
            repository = nexarvisRepository
        )
        val codeAcademyViewModel = CodeAcademyViewModel(
            appContext = applicationContext,
            aiRepository = aiRepository,
            voiceManager = voiceManager
        )

        // Initialize Daily Study Notification Channel & Reschedule if active
        com.example.notification.NotificationHelper.createNotificationChannel(applicationContext)
        com.example.notification.StudyReminderScheduler.rescheduleIfEnabled(applicationContext)

        val navTarget = intent?.getStringExtra(com.example.notification.NotificationHelper.EXTRA_NAV_DESTINATION)

        setContent {
            val isDarkTheme by authViewModel.appDarkMode.collectAsStateWithLifecycle()

            NexoraAiTheme(darkTheme = isDarkTheme) {
                NexoraBrandedBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NexoraAiApp(
                            authViewModel = authViewModel,
                            chatViewModel = chatViewModel,
                            dashboardViewModel = dashboardViewModel,
                            adminViewModel = adminViewModel,
                            platformViewModel = platformViewModel,
                            nexarvisViewModel = nexarvisViewModel,
                            nexarvisCommandEngine = nexarvisCommandEngine,
                            codeAcademyViewModel = codeAcademyViewModel,
                            aiRepository = aiRepository,
                            deviceControlManager = deviceControlManager,
                            automationEngine = automationEngine,
                            initialNavTarget = navTarget
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NexoraAiApp(
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel,
    dashboardViewModel: DashboardViewModel,
    adminViewModel: AdminViewModel,
    platformViewModel: NexoraPlatformViewModel,
    nexarvisViewModel: NexarvisViewModel,
    nexarvisCommandEngine: NexarvisCommandEngine,
    codeAcademyViewModel: CodeAcademyViewModel,
    aiRepository: AiRepository,
    deviceControlManager: DeviceControlManager,
    automationEngine: AutomationWorkStudioEngine,
    initialNavTarget: String? = null,
    onAuthenticated: () -> Unit = {}
) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isSessionChecked by authViewModel.isSessionChecked.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Enforce authentication gate: never allow unauthenticated access to protected routes
    LaunchedEffect(isSessionChecked, currentUser, currentRoute) {
        if (isSessionChecked && currentUser == null && currentRoute != null && currentRoute != Screen.Auth.route) {
            navController.navigate(Screen.Auth.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(initialNavTarget, currentUser) {
        if (currentUser != null) {
            when (initialNavTarget) {
                "study_mode" -> navController.navigate(Screen.StudyMode.route) { launchSingleTop = true }
                "nexarvis" -> navController.navigate(Screen.Nexarvis.route) { launchSingleTop = true }
            }
        }
    }

    val hasActiveSession = authViewModel.hasActiveSession()
    val startDestination = if (hasActiveSession || currentUser != null) Screen.Dashboard.route else Screen.Auth.route

    val navigateToRoute: (String) -> Unit = { route ->
        when (route) {
            "dashboard" -> navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Dashboard.route) { inclusive = false }
                launchSingleTop = true
            }
            "chat" -> navController.navigate(Screen.Chat.route) { launchSingleTop = true }
            "flashcards" -> navController.navigate(Screen.Flashcards.route) { launchSingleTop = true }
            "create_center" -> navController.navigate(Screen.CreateCenter.route) { launchSingleTop = true }
            "study_mode" -> navController.navigate(Screen.StudyMode.route) { launchSingleTop = true }
            "voice_tutor" -> navController.navigate(Screen.VoiceTutor.route) { launchSingleTop = true }
            "agent_mode" -> navController.navigate(Screen.AgentMode.route) { launchSingleTop = true }
            "prompt_generator", "music_studio", "image_studio", "video_studio" -> navController.navigate(Screen.PromptGenerator.route) { launchSingleTop = true }
            "voice_conversation" -> navController.navigate(Screen.VoiceConversation.route) { launchSingleTop = true }
            "audio_transcribe" -> navController.navigate(Screen.AudioTranscribe.route) { launchSingleTop = true }
            "profile" -> navController.navigate(Screen.Profile.route) { launchSingleTop = true }
            "admin" -> navController.navigate(Screen.Admin.route) { launchSingleTop = true }
            "engineering_studies" -> navController.navigate(Screen.EngineeringStudies.route) { launchSingleTop = true }
            "crypto_currency" -> navController.navigate(Screen.CryptoCurrency.route) { launchSingleTop = true }
            "camera_vision" -> navController.navigate(Screen.CameraVision.route) { launchSingleTop = true }
            "app_web_studio" -> navController.navigate(Screen.AppWebStudio.route) { launchSingleTop = true }
            "python_system" -> navController.navigate(Screen.PythonSystem.route) { launchSingleTop = true }
            "nexora_prism" -> navController.navigate(Screen.NexoraPrism.route) { launchSingleTop = true }
            "nexora_tools" -> navController.navigate(Screen.NexoraTools.route) { launchSingleTop = true }
            "nexora_solutions" -> navController.navigate(Screen.NexoraSolutions.route) { launchSingleTop = true }
            "nexora_labs" -> navController.navigate(Screen.NexoraLabs.route) { launchSingleTop = true }
            "nexora_academy" -> navController.navigate(Screen.NexoraAcademy.route) { launchSingleTop = true }
            "nexarvis" -> navController.navigate(Screen.Nexarvis.route) { launchSingleTop = true }
            "date_planner" -> navController.navigate(Screen.DatePlanner.route) { launchSingleTop = true }
            "code_academy" -> navController.navigate(Screen.CodeAcademy.route) { launchSingleTop = true }
            "kids_learning" -> navController.navigate(Screen.KidsLearning.route) { launchSingleTop = true }
            else -> navController.navigate(route) { launchSingleTop = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                authViewModel = authViewModel,
                onAuthSuccess = {
                    onAuthenticated()
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Chat.route) {
            ChatScreen(
                authViewModel = authViewModel,
                chatViewModel = chatViewModel,
                onNavigate = navigateToRoute
            )
        }

        composable(Screen.PromptGenerator.route) {
            val userId = currentUser?.id ?: 1L
            PromptGeneratorScreen(
                aiRepository = aiRepository,
                userId = userId,
                onBack = { navController.popBackStack() },
                onSendToChat = { engineeredPrompt ->
                    chatViewModel.startNewChat("CHAT", "General")
                    chatViewModel.sendMessage(engineeredPrompt)
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                }
            )
        }

        composable(Screen.VoiceConversation.route) {
            LiveVoiceScreen(
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onSaveToChat = { title, transcript ->
                    chatViewModel.appendTranscriptToChat(title, transcript)
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                },
                onNavigate = navigateToRoute,
                nexarvisCommandEngine = nexarvisCommandEngine
            )
        }

        composable(Screen.AudioTranscribe.route) {
            AudioTranscribeScreen(
                chatViewModel = chatViewModel,
                aiRepository = aiRepository,
                onBack = { navController.popBackStack() },
                onInsertIntoChat = { text ->
                    chatViewModel.sendMessage(text)
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.AudioTranscribe.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                authViewModel = authViewModel,
                dashboardViewModel = dashboardViewModel,
                chatViewModel = chatViewModel,
                onNavigate = { route ->
                    if (route != "dashboard") navigateToRoute(route)
                }
            )
        }

        composable(Screen.StudyMode.route) {
            StudyModeScreen(
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onStartStudy = {
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.StudyMode.route) { inclusive = true }
                    }
                },
                onStartVoiceTutor = {
                    navController.navigate(Screen.VoiceTutor.route)
                },
                onOpenFlashcards = {
                    navController.navigate(Screen.Flashcards.route)
                }
            )
        }

        composable(Screen.VoiceTutor.route) {
            VoiceTutorScreen(
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onOpenInChat = {
                    navController.navigate(Screen.Chat.route)
                }
            )
        }

        composable(Screen.AgentMode.route) {
            AgentModeScreen(
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onLaunchAgent = {
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.AgentMode.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = navigateToRoute
            )
        }

        composable(Screen.Admin.route) {
            AdminScreen(
                adminViewModel = adminViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.EngineeringStudies.route) {
            val userId = currentUser?.id ?: 1L
            EngineeringStudiesScreen(
                aiRepository = aiRepository,
                userId = userId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CryptoCurrency.route) {
            val userId = currentUser?.id ?: 1L
            CryptoCurrencyScreen(
                aiRepository = aiRepository,
                userId = userId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CameraVision.route) {
            CameraVisionScreen(
                aiRepository = aiRepository,
                authViewModel = authViewModel,
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onOpenInChat = { bitmap, base64, initialPrompt ->
                    chatViewModel.attachImage(bitmap, base64, "camera_vision.jpg")
                    chatViewModel.sendMessage(initialPrompt)
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.CameraVision.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AppWebStudio.route) {
            AppWebStudioScreen(
                aiRepository = aiRepository,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToUpgrade = { navController.navigate(Screen.Upgrade.route) }
            )
        }

        composable(Screen.CodeStudio.route) {
            NexoraProUpgradeGate(
                moduleTitle = "Coding Studio",
                moduleDescription = "Upgrade your NEXORA plan to unlock the multi-language AI Code Studio, debugger, and sandbox runner — or log in with your Lifetime Secret VIP account.",
                isUnlocked = currentUser?.isUnlimited == true,
                onUpgradeClick = { navController.navigate(Screen.Upgrade.route) { launchSingleTop = true } },
                onBack = { navController.popBackStack() }
            ) {
                CodeStudioScreen(
                    aiRepository = aiRepository,
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToUpgrade = { navController.navigate(Screen.Upgrade.route) }
                )
            }
        }

        composable(Screen.PluginHub.route) {
            NexoraProUpgradeGate(
                moduleTitle = "Plugin System",
                moduleDescription = "Upgrade your NEXORA plan to activate modular AI plugins, connectors, and system integrations — or log in with your Lifetime Secret VIP account.",
                isUnlocked = currentUser?.isUnlimited == true,
                onUpgradeClick = { navController.navigate(Screen.Upgrade.route) { launchSingleTop = true } },
                onBack = { navController.popBackStack() }
            ) {
                PluginHubScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.ProjectWorkspace.route) {
            ProjectWorkspaceScreen(
                authViewModel = authViewModel,
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                onNavigateToUpgrade = { navController.navigate(Screen.Upgrade.route) }
            )
        }

        composable(Screen.FileAnalysis.route) {
            FileAnalysisScreen(
                aiRepository = aiRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CreateCenter.route) {
            CreateCenterScreen(
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                aiRepository = aiRepository
            )
        }

        composable(Screen.Upgrade.route) {
            UpgradeScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToPayment = { navController.navigate(Screen.Payment.route) }
            )
        }

        composable(Screen.Payment.route) {
            PaymentScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PythonSystem.route) {
            NexoraProUpgradeGate(
                moduleTitle = "Python System",
                moduleDescription = "Upgrade your NEXORA plan to run live Python code, scientific scripts, and interactive notebook drills — or log in with your Lifetime Secret VIP account.",
                isUnlocked = currentUser?.isUnlimited == true,
                onUpgradeClick = { navController.navigate(Screen.Upgrade.route) { launchSingleTop = true } },
                onBack = { navController.popBackStack() }
            ) {
                PythonSystemScreen(
                    aiRepository = aiRepository,
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToUpgrade = { navController.navigate(Screen.Upgrade.route) }
                )
            }
        }

        composable(Screen.OfficeTools.route) {
            OfficeToolsScreen(
                aiRepository = aiRepository,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToUpgrade = { navController.navigate(Screen.Upgrade.route) }
            )
        }

        composable(Screen.DeviceControl.route) {
            DeviceControlScreen(
                deviceControlManager = deviceControlManager,
                onBack = { navController.popBackStack() },
                onNavigateToAutomation = { navController.navigate(Screen.AutomationStudio.route) }
            )
        }

        composable(Screen.AutomationStudio.route) {
            AutomationWorkStudioScreen(
                automationEngine = automationEngine,
                onBack = { navController.popBackStack() },
                onNavigateToDeviceControl = { navController.navigate(Screen.DeviceControl.route) }
            )
        }

        composable(Screen.Flashcards.route) {
            FlashcardsStudioScreen(
                chatViewModel = chatViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToChat = {
                    navController.navigate(Screen.Chat.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.NexoraPrism.route) {
            NexoraPrismScreen(
                platformViewModel = platformViewModel,
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                userName = currentUser?.name,
                userEmail = currentUser?.email,
                onOpenFullCryptoLab = {
                    navController.navigate(Screen.CryptoCurrency.route) { launchSingleTop = true }
                }
            )
        }

        composable(Screen.NexoraTools.route) {
            NexoraToolsScreen(
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                userName = currentUser?.name,
                userEmail = currentUser?.email
            )
        }

        composable(Screen.NexoraSolutions.route) {
            NexoraSolutionsScreen(
                platformViewModel = platformViewModel,
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                userName = currentUser?.name,
                userEmail = currentUser?.email
            )
        }

        composable(Screen.NexoraLabs.route) {
            NexoraLabsScreen(
                platformViewModel = platformViewModel,
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                userName = currentUser?.name,
                userEmail = currentUser?.email,
                onDiscussInChat = { prompt ->
                    chatViewModel.sendMessage(prompt)
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                },
                onGenerateFlashcards = { prompt ->
                    chatViewModel.sendMessage(prompt)
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                    chatViewModel.openFlashcardsDialog()
                }
            )
        }

        composable(Screen.NexoraAcademy.route) {
            NexoraAcademyScreen(
                platformViewModel = platformViewModel,
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() },
                userName = currentUser?.name,
                userEmail = currentUser?.email,
                codeAcademyViewModel = codeAcademyViewModel,
                aiRepository = aiRepository,
                isProUnlocked = currentUser?.isUnlimited == true,
                onReviewMistakesInChat = { prompt ->
                    chatViewModel.sendMessage(prompt)
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                },
                onStudyInFlashcards = { prompt ->
                    chatViewModel.sendMessage(prompt)
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                    chatViewModel.openFlashcardsDialog()
                }
            )
        }

        composable(Screen.Nexarvis.route) {
            NexarvisCommandCentreScreen(
                viewModel = nexarvisViewModel,
                operatorName = currentUser?.name,
                onNavigate = navigateToRoute,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.DatePlanner.route) {
            DatePlannerScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CodeAcademy.route) {
            NexoraProUpgradeGate(
                moduleTitle = "Code Academy",
                moduleDescription = "Upgrade your NEXORA plan to access all 20 programming languages, live Python IDE, and Cybersecurity Labs — or log in with your Lifetime Secret VIP account.",
                isUnlocked = currentUser?.isUnlimited == true,
                onUpgradeClick = { navController.navigate(Screen.Upgrade.route) { launchSingleTop = true } },
                onBack = { navController.popBackStack() }
            ) {
                CodeAcademyScreen(
                    viewModel = codeAcademyViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.KidsLearning.route) {
            KidsLearningScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
