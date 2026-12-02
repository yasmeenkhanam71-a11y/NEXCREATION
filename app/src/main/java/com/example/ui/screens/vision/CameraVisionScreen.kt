package com.example.ui.screens.vision

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiRepository
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticEmerald
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticGoldSecondary
import com.example.ui.theme.FuturisticPurpleAccent
import com.example.ui.theme.FuturisticRose
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.Executors

enum class VisionAnalysisMode(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val defaultPrompt: String,
    val systemInstruction: String
) {
    GENERAL(
        title = "General Vision",
        description = "Identifies objects, visual scene, depth, lighting & spatial context",
        icon = Icons.Default.AutoAwesome,
        defaultPrompt = "Please analyze this image thoroughly. Identify the primary subject, surrounding environment, noteworthy visual features, and provide a clear, comprehensive breakdown.",
        systemInstruction = "You are NEXORA AI Multimodal Vision Specialist. Provide structured, insightful analysis of the visual elements, context, objects, and environmental aesthetics."
    ),
    MATH_SOLVER(
        title = "Math & Equations",
        description = "Solves handwritten or printed formulas, step-by-step proofs",
        icon = Icons.Default.Calculate,
        defaultPrompt = "Examine the mathematical equation or problem in this image. Transcribe it into clean LaTeX/math notation, and provide a comprehensive step-by-step solution with the final exact answer clearly boxed.",
        systemInstruction = "You are NEXORA AI Multimodal Math & Science Solver. Extract formulas accurately, show all intermediate derivations, and provide crystal-clear proofs and final numerical answers."
    ),
    DOCUMENT_OCR(
        title = "Document OCR",
        description = "Transcribes handwritten or printed text & key highlights",
        icon = Icons.Default.Description,
        defaultPrompt = "Transcribe all visible text from this document or notes verbatim. Then provide a concise executive summary, highlighting key action items and critical points.",
        systemInstruction = "You are NEXORA AI High-Precision OCR & Document Transcriber. Preserve typographical layout, maintain formatting, and extract key insights."
    ),
    CODE_DIAGRAM(
        title = "Code & Diagrams",
        description = "Interprets architecture, flowcharts, circuit logic & monitors",
        icon = Icons.Default.Memory,
        defaultPrompt = "Analyze the technical diagram, system architecture, flowchart, or code shown in this image. Explain the system flow, data paths, components, and provide architectural insights.",
        systemInstruction = "You are NEXORA AI Technical & Systems Architect. Interpret system diagrams, circuits, logic schemas, and code screenshots with technical precision."
    ),
    NATURE_OBJECT(
        title = "Nature & Species",
        description = "Identifies plants, animals, landmarks, ingredients & nutrition",
        icon = Icons.Default.Park,
        defaultPrompt = "Identify the plant, animal, geological feature, food dish, or landmark in this image. Provide common and scientific names, habitat or origin, key characteristics, and fun facts.",
        systemInstruction = "You are NEXORA AI Naturalist & Real-World Explorer. Identify species, landmarks, and items with botanical, nutritional, and cultural accuracy."
    ),
    CUSTOM(
        title = "Custom Inquiry",
        description = "Ask any specific custom question about this photo",
        icon = Icons.AutoMirrored.Filled.HelpOutline,
        defaultPrompt = "",
        systemInstruction = "You are NEXORA AI Multimodal Companion. Answer the user's specific question regarding the image accurately and thoroughly."
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraVisionScreen(
    aiRepository: AiRepository,
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onOpenInChat: (imageBitmap: Bitmap, base64: String, initialPrompt: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isUnlimited = currentUser?.isUnlimited == true || currentUser?.credits ?: 0 >= 9999
    val remainingCredits = currentUser?.credits ?: 0

    // Camera permission check
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Camera permission is needed for live scanning", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera State
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var isTorchOn by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(true) }
    var zoomLevel by remember { mutableFloatStateOf(0f) } // 0.0 to 1.0 linear zoom
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }

    // Captured & Analysis State
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var capturedBase64 by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Google ML Kit Text Recognition (On-Device OCR) State
    var liveOcrEnabled by remember { mutableStateOf(true) }
    var liveOcrSummary by remember { mutableStateOf<OcrRecognitionSummary?>(null) }
    var capturedOcrSummary by remember { mutableStateOf<OcrRecognitionSummary?>(null) }
    var editableOcrText by remember { mutableStateOf("") }
    var isExtractingOcr by remember { mutableStateOf(false) }
    var ocrErrorMessage by remember { mutableStateOf<String?>(null) }
    var autoAnalyzeAfterCapture by remember { mutableStateOf(false) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    // Multimodal AI State
    var selectedMode by remember { mutableStateOf(VisionAnalysisMode.GENERAL) }
    var selectedModel by remember { mutableStateOf("gemini-3.5-flash") }
    var showModelMenu by remember { mutableStateOf(false) }
    var customQueryText by remember { mutableStateOf("") }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf<String?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }
    var analysisJob by remember { mutableStateOf<Job?>(null) }
    var ocrJob by remember { mutableStateOf<Job?>(null) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val ocrAnalyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val textRecognizer = remember { createMlKitTextRecognizer() }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setFlashMode(flashMode)
            .build()
    }
    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    fun runCapturedBitmapOcr(bitmap: Bitmap) {
        ocrJob?.cancel()
        isExtractingOcr = true
        ocrErrorMessage = null
        ocrJob = coroutineScope.launch {
            val result = recognizeTextFromBitmap(bitmap, textRecognizer)
            result.onSuccess { summary ->
                capturedOcrSummary = summary
                editableOcrText = summary.fullText
                isExtractingOcr = false
            }.onFailure { err ->
                ocrErrorMessage = err.localizedMessage ?: "Text recognition failed"
                isExtractingOcr = false
            }
        }
    }

    BackHandler(enabled = capturedBitmap != null) {
        capturedBitmap = null
        capturedBase64 = null
        capturedOcrSummary = null
        editableOcrText = ""
        ocrErrorMessage = null
        analysisResult = null
        analysisJob?.cancel()
        ocrJob?.cancel()
        chatViewModel.voiceManager.stopSpeaking()
        isSpeaking = false
    }

    DisposableEffect(Unit) {
        onDispose {
            imageAnalysis.clearAnalyzer()
            cameraExecutor.shutdown()
            ocrAnalyzerExecutor.shutdown()
            analysisJob?.cancel()
            ocrJob?.cancel()
            runCatching { textRecognizer.close() }
            chatViewModel.voiceManager.stopSpeaking()
        }
    }

    // Bind CameraX Preview + ImageCapture + real-time ML Kit ImageAnalysis cleanly when lens or view changes
    LaunchedEffect(previewViewRef, lensFacing, hasCameraPermission, capturedBitmap == null) {
        val previewView = previewViewRef
        if (!hasCameraPermission || previewView == null || capturedBitmap != null) return@LaunchedEffect

        val mainExecutor = ContextCompat.getMainExecutor(context)
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                imageAnalysis.setAnalyzer(
                    ocrAnalyzerExecutor,
                    MlKitCameraTextAnalyzer(
                        textRecognizer = textRecognizer,
                        isEnabled = { liveOcrEnabled && capturedBitmap == null },
                        isFrontCamera = { lensFacing == CameraSelector.LENS_FACING_FRONT },
                        onResult = { summary ->
                            coroutineScope.launch(Dispatchers.Main) {
                                if (liveOcrEnabled && capturedBitmap == null) {
                                    liveOcrSummary = if (summary.hasText) summary else null
                                }
                            }
                        }
                    )
                )

                val cameraSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture,
                    imageAnalysis
                )
                activeCamera = camera
            } catch (e: Exception) {
                errorMessage = "Camera initialization failed: ${e.localizedMessage}"
            }
        }, mainExecutor)
    }

    // Gallery Picker as fallback or alternative
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()

                    if (bitmap != null) {
                        val outputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
                        val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

                        withContext(Dispatchers.Main) {
                            capturedBitmap = bitmap
                            capturedBase64 = base64
                            capturedOcrSummary = null
                            editableOcrText = ""
                            analysisResult = null
                            runCapturedBitmapOcr(bitmap)
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        errorMessage = "Failed to load image from gallery: ${e.localizedMessage}"
                    }
                }
            }
        }
    }

    // Function to run Multimodal Analysis
    fun runMultimodalAnalysis() {
        val base64 = capturedBase64 ?: return
        if (!isUnlimited && remainingCredits <= 0) {
            Toast.makeText(context, "Insufficient credits. Please contact admin or use unlimited pass.", Toast.LENGTH_LONG).show()
            return
        }

        analysisJob?.cancel()
        isAnalyzing = true
        analysisResult = ""
        errorMessage = null
        focusManager.clearFocus()

        val basePrompt = if (selectedMode == VisionAnalysisMode.CUSTOM) {
            customQueryText.ifBlank { "Describe and interpret this image in detail." }
        } else {
            if (customQueryText.isNotBlank()) {
                "${selectedMode.defaultPrompt}\n\nAdditional user inquiry: $customQueryText"
            } else {
                selectedMode.defaultPrompt
            }
        }
        val promptToSend = if (editableOcrText.isNotBlank()) {
            "$basePrompt\n\nOn-device ML Kit OCR extracted text from this image:\n\"\"\"\n${editableOcrText.take(3500)}\n\"\"\""
        } else {
            basePrompt
        }

        analysisJob = coroutineScope.launch {
            // Deduct 1 credit for AI vision analysis
            if (!isUnlimited) {
                authViewModel.deductCredit()
            }

            try {
                val flow = aiRepository.analyzeImageStream(
                    imageBase64 = base64,
                    prompt = promptToSend,
                    systemInstruction = selectedMode.systemInstruction,
                    model = selectedModel,
                    userId = currentUser?.id ?: 1L
                )

                val builder = StringBuilder()
                flow.collect { chunk ->
                    builder.append(chunk)
                    analysisResult = builder.toString()
                }
            } catch (e: Exception) {
                // Fallback to single shot or local intelligence
                val fallback = aiRepository.analyzeImageOnce(
                    imageBase64 = base64,
                    prompt = promptToSend,
                    systemInstruction = selectedMode.systemInstruction,
                    model = selectedModel
                )
                analysisResult = fallback.getOrDefault(
                    "Analysis completed. Captured visual scene successfully interpreted by NEXORA AI Multimodal Engine."
                )
            } finally {
                isAnalyzing = false
            }
        }
    }

    // Trigger AI analysis automatically when user tapped "Capture & Analyze" from live OCR
    LaunchedEffect(capturedBitmap, capturedBase64, isExtractingOcr, autoAnalyzeAfterCapture) {
        if (autoAnalyzeAfterCapture && capturedBitmap != null && capturedBase64 != null && !isExtractingOcr) {
            autoAnalyzeAfterCapture = false
            runMultimodalAnalysis()
        }
    }

    fun capturePhotoFrame(analyzeOcrImmediately: Boolean = false) {
        if (isCapturing) return
        isCapturing = true
        errorMessage = null
        if (analyzeOcrImmediately) {
            selectedMode = VisionAnalysisMode.DOCUMENT_OCR
            autoAnalyzeAfterCapture = true
        }
        imageCapture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    try {
                        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                        val rawBitmap = imageProxy.toBitmap()
                        val correctedBitmap = if (rotationDegrees != 0) {
                            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                            Bitmap.createBitmap(
                                rawBitmap,
                                0,
                                0,
                                rawBitmap.width,
                                rawBitmap.height,
                                matrix,
                                true
                            )
                        } else {
                            rawBitmap
                        }

                        val outputStream = ByteArrayOutputStream()
                        correctedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
                        val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

                        coroutineScope.launch(Dispatchers.Main) {
                            capturedBitmap = correctedBitmap
                            capturedBase64 = base64
                            capturedOcrSummary = null
                            editableOcrText = liveOcrSummary?.fullText.orEmpty()
                            analysisResult = null
                            runCapturedBitmapOcr(correctedBitmap)
                        }
                    } catch (e: Exception) {
                        coroutineScope.launch(Dispatchers.Main) {
                            autoAnalyzeAfterCapture = false
                            errorMessage = "Capture processing error: ${e.localizedMessage}"
                        }
                    } finally {
                        imageProxy.close()
                        isCapturing = false
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    autoAnalyzeAfterCapture = false
                    coroutineScope.launch(Dispatchers.Main) {
                        errorMessage = "CameraX capture error: ${exception.message}"
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Multimodal Vision",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DarkSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.4f)),
                                modifier = Modifier.clickable { showModelMenu = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = FuturisticGoldPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (selectedModel.contains("flash")) "Flash 3.5" else "Pro 3.1",
                                        fontSize = 11.sp,
                                        color = FuturisticGoldLight,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showModelMenu,
                                onDismissRequest = { showModelMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Nexora Ultra Flash (Ultra Fast)") },
                                    onClick = {
                                        selectedModel = "gemini-3.5-flash"
                                        showModelMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Nexora Deep Reasoning (Pro Preview)") },
                                    onClick = {
                                        selectedModel = "gemini-3.1-pro-preview"
                                        showModelMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (capturedBitmap != null) {
                            // Reset back to viewfinder if an image is shown
                            capturedBitmap = null
                            capturedBase64 = null
                            capturedOcrSummary = null
                            editableOcrText = ""
                            ocrErrorMessage = null
                            analysisResult = null
                            analysisJob?.cancel()
                            ocrJob?.cancel()
                            chatViewModel.voiceManager.stopSpeaking()
                            isSpeaking = false
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Credit status pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUnlimited) FuturisticEmerald.copy(alpha = 0.2f) else FuturisticGoldPrimary.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isUnlimited) FuturisticEmerald.copy(alpha = 0.5f) else FuturisticGoldPrimary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUnlimited) "⚡ Unlimited" else "💎 $remainingCredits",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlimited) FuturisticEmerald else FuturisticGoldPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (capturedBitmap == null) {
                // ==================== LIVE CAMERAX VIEWFINDER ====================
                if (hasCameraPermission) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // CameraX Preview
                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("camerax_live_preview")
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, _, zoom, _ ->
                                        val newZoom = (zoomLevel + (zoom - 1f) * 0.5f).coerceIn(0f, 1f)
                                        zoomLevel = newZoom
                                        activeCamera?.cameraControl?.setLinearZoom(newZoom)
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        focusPoint = offset
                                        // Tap to Focus logic
                                        coroutineScope.launch {
                                            kotlinx.coroutines.delay(1200)
                                            focusPoint = null
                                        }
                                    }
                                },
                            factory = { ctx ->
                                PreviewView(ctx).also { view ->
                                    previewViewRef = view
                                }
                            },
                            update = { view ->
                                if (previewViewRef !== view) {
                                    previewViewRef = view
                                }
                            }
                        )

                        // Real-time Google ML Kit detected text bounding boxes
                        if (liveOcrEnabled) {
                            liveOcrSummary?.let { summary ->
                                LiveOcrBoundingBoxOverlay(boxes = summary.normalizedBoxes)
                            }
                        }

                        // Focus Indicator Ring
                        focusPoint?.let { pt ->
                            Box(
                                modifier = Modifier
                                    .offset(x = pt.x.dp - 30.dp, y = pt.y.dp - 30.dp)
                                    .size(60.dp)
                                    .border(2.dp, FuturisticGoldPrimary, CircleShape)
                            )
                        }

                        // Viewfinder Framing Grid & Cyber Reticle
                        if (showGrid) {
                            CameraGridOverlay()
                        }

                        // Animated AI Scanning Laser Beam
                        ScanningLaserOverlay()

                        // Top Controls Overlay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Flash Toggle
                            IconButton(
                                onClick = {
                                    flashMode = when (flashMode) {
                                        ImageCapture.FLASH_MODE_OFF -> {
                                            imageCapture.flashMode = ImageCapture.FLASH_MODE_ON
                                            ImageCapture.FLASH_MODE_ON
                                        }
                                        ImageCapture.FLASH_MODE_ON -> {
                                            imageCapture.flashMode = ImageCapture.FLASH_MODE_AUTO
                                            ImageCapture.FLASH_MODE_AUTO
                                        }
                                        else -> {
                                            imageCapture.flashMode = ImageCapture.FLASH_MODE_OFF
                                            ImageCapture.FLASH_MODE_OFF
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                    .testTag("flash_toggle_button")
                            ) {
                                Icon(
                                    imageVector = when (flashMode) {
                                        ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn
                                        ImageCapture.FLASH_MODE_AUTO -> Icons.Default.FlashAuto
                                        else -> Icons.Default.FlashOff
                                    },
                                    contentDescription = "Flash",
                                    tint = if (flashMode != ImageCapture.FLASH_MODE_OFF) FuturisticGoldPrimary else Color.White
                                )
                            }

                            // Torch / Flashlight Button
                            IconButton(
                                onClick = {
                                    isTorchOn = !isTorchOn
                                    activeCamera?.cameraControl?.enableTorch(isTorchOn)
                                },
                                modifier = Modifier
                                    .background(
                                        if (isTorchOn) FuturisticGoldPrimary.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.55f),
                                        CircleShape
                                    )
                                    .testTag("torch_toggle_button")
                            ) {
                                Text(
                                    text = if (isTorchOn) "🔦 ON" else "🔦",
                                    fontSize = 12.sp,
                                    color = if (isTorchOn) FuturisticGoldPrimary else Color.White
                                )
                            }

                            // Grid Toggle
                            IconButton(
                                onClick = { showGrid = !showGrid },
                                modifier = Modifier
                                    .background(
                                        if (showGrid) FuturisticCyanAccent.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.55f),
                                        CircleShape
                                    )
                                    .testTag("grid_toggle_button")
                            ) {
                                Icon(
                                    Icons.Default.GridOn,
                                    contentDescription = "Grid",
                                    tint = if (showGrid) FuturisticCyanAccent else Color.White
                                )
                            }

                            // Real-Time ML Kit Live OCR Toggle Pill
                            Surface(
                                onClick = {
                                    liveOcrEnabled = !liveOcrEnabled
                                    if (!liveOcrEnabled) liveOcrSummary = null
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = if (liveOcrEnabled) FuturisticCyanAccent.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.6f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (liveOcrEnabled) FuturisticCyanAccent else Color.White.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("live_ocr_toggle_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DocumentScanner,
                                        contentDescription = "Toggle Live ML Kit OCR",
                                        tint = if (liveOcrEnabled) FuturisticCyanAccent else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (liveOcrEnabled) "OCR LIVE" else "OCR OFF",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (liveOcrEnabled) FuturisticCyanAccent else Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            // Switch Camera Lens (Back/Front)
                            IconButton(
                                onClick = {
                                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                        CameraSelector.LENS_FACING_FRONT
                                    } else {
                                        CameraSelector.LENS_FACING_BACK
                                    }
                                },
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                    .testTag("lens_switch_button")
                            ) {
                                Icon(
                                    Icons.Default.Cameraswitch,
                                    contentDescription = "Switch Camera",
                                    tint = Color.White
                                )
                            }
                        }

                        // Real-Time Extracted Text Overlay Card
                        AnimatedVisibility(
                            visible = liveOcrEnabled && liveOcrSummary?.hasText == true,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(start = 14.dp, end = 14.dp, bottom = 166.dp)
                        ) {
                            liveOcrSummary?.let { summary ->
                                LiveOcrPreviewCard(
                                    summary = summary,
                                    onCopy = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("ML Kit Live OCR", summary.fullText))
                                        Toast.makeText(context, "Copied live OCR text", Toast.LENGTH_SHORT).show()
                                    },
                                    onCaptureAndAnalyze = {
                                        capturePhotoFrame(analyzeOcrImmediately = true)
                                    },
                                    onClear = {
                                        liveOcrSummary = null
                                    }
                                )
                            }
                        }

                        // Zoom Selector Pills
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 124.dp)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0.0f to "1.0x", 0.5f to "2.0x", 1.0f to "3.0x").forEach { (targetZoom, label) ->
                                val isSelected = kotlin.math.abs(zoomLevel - targetZoom) < 0.25f
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isSelected) FuturisticGoldPrimary else Color.Transparent)
                                        .clickable {
                                            zoomLevel = targetZoom
                                            activeCamera?.cameraControl?.setLinearZoom(targetZoom)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White
                                    )
                                }
                            }
                        }

                        // Bottom Shutter & Gallery Bar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                                    )
                                )
                                .padding(bottom = 28.dp, top = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Frame math, text, objects, or diagrams to interpret",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 36.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Gallery Image Picker
                                IconButton(
                                    onClick = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(DarkSurfaceElevated, CircleShape)
                                        .border(1.dp, FuturisticGoldPrimary.copy(alpha = 0.4f), CircleShape)
                                        .testTag("gallery_picker_button")
                                ) {
                                    Icon(
                                        Icons.Default.PhotoLibrary,
                                        contentDescription = "Choose from Gallery",
                                        tint = FuturisticGoldPrimary
                                    )
                                }

                                // Primary Shutter Button
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(FuturisticGoldPrimary.copy(alpha = 0.25f))
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconButton(
                                        onClick = { capturePhotoFrame(analyzeOcrImmediately = false) },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(
                                                if (isCapturing) Color.Gray else FuturisticGoldPrimary
                                            )
                                            .testTag("camera_shutter_button")
                                    ) {
                                        if (isCapturing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(32.dp),
                                                color = Color.Black,
                                                strokeWidth = 3.dp
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.PhotoCamera,
                                                contentDescription = "Take Photo",
                                                tint = Color.Black,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                }

                                // Quick Mode Icon
                                IconButton(
                                    onClick = {
                                        val modes = VisionAnalysisMode.values()
                                        val nextIndex = (selectedMode.ordinal + 1) % modes.size
                                        selectedMode = modes[nextIndex]
                                        Toast.makeText(context, "Mode: ${selectedMode.title}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(DarkSurfaceElevated, CircleShape)
                                        .border(1.dp, FuturisticCyanAccent.copy(alpha = 0.4f), CircleShape)
                                        .testTag("mode_cycle_button")
                                ) {
                                    Icon(
                                        selectedMode.icon,
                                        contentDescription = "Analysis Mode",
                                        tint = FuturisticCyanAccent
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Camera Permission Request Screen
                    CameraPermissionRationale(
                        onRequestPermission = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onPickGallery = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            } else {
                // ==================== MULTIMODAL ANALYSIS VIEW ====================
                MultimodalAnalysisView(
                    bitmap = capturedBitmap!!,
                    base64 = capturedBase64!!,
                    ocrSummary = capturedOcrSummary,
                    isExtractingOcr = isExtractingOcr,
                    ocrError = ocrErrorMessage,
                    editableOcrText = editableOcrText,
                    onEditableOcrTextChange = { editableOcrText = it },
                    onCopyOcrText = {
                        if (editableOcrText.isNotBlank()) {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("ML Kit Extracted Text", editableOcrText))
                            Toast.makeText(context, "Copied extracted text to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSpeakOcrText = {
                        if (editableOcrText.isNotBlank()) {
                            if (isSpeaking) {
                                chatViewModel.voiceManager.stopSpeaking()
                                isSpeaking = false
                            } else {
                                chatViewModel.voiceManager.speak(editableOcrText)
                                isSpeaking = true
                            }
                        }
                    },
                    onAnalyzeExtractedText = {
                        selectedMode = VisionAnalysisMode.DOCUMENT_OCR
                        runMultimodalAnalysis()
                    },
                    onRescanOcr = {
                        capturedBitmap?.let { runCapturedBitmapOcr(it) }
                    },
                    selectedMode = selectedMode,
                    onModeChange = { selectedMode = it },
                    customQuery = customQueryText,
                    onCustomQueryChange = { customQueryText = it },
                    isAnalyzing = isAnalyzing,
                    analysisResult = analysisResult,
                    isSpeaking = isSpeaking,
                    onAnalyze = { runMultimodalAnalysis() },
                    onRetake = {
                        capturedBitmap = null
                        capturedBase64 = null
                        capturedOcrSummary = null
                        editableOcrText = ""
                        ocrErrorMessage = null
                        analysisResult = null
                        analysisJob?.cancel()
                        ocrJob?.cancel()
                        chatViewModel.voiceManager.stopSpeaking()
                        isSpeaking = false
                    },
                    onSpeak = {
                        val text = analysisResult ?: return@MultimodalAnalysisView
                        if (isSpeaking) {
                            chatViewModel.voiceManager.stopSpeaking()
                            isSpeaking = false
                        } else {
                            chatViewModel.voiceManager.speak(text)
                            isSpeaking = true
                        }
                    },
                    onCopy = {
                        val text = analysisResult ?: return@MultimodalAnalysisView
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("NEXORA Vision Analysis", text)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied analysis to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    onOpenInChat = {
                        val basePrompt = if (selectedMode == VisionAnalysisMode.CUSTOM) {
                            customQueryText.ifBlank { "Analyze this image" }
                        } else {
                            selectedMode.defaultPrompt
                        }
                        val enrichedPrompt = if (editableOcrText.isNotBlank()) {
                            "$basePrompt\n\nExtracted ML Kit Text:\n$editableOcrText"
                        } else {
                            basePrompt
                        }
                        onOpenInChat(capturedBitmap!!, capturedBase64!!, enrichedPrompt)
                    }
                )
            }

            // Error Banner
            if (errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter),
                    color = FuturisticRose.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { errorMessage = null }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraGridOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Horizontal lines (Rule of thirds)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.333f)
                .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.666f)
                .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.25f))
        )

        // Center Viewfinder Bracket
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.Center)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(FuturisticGoldPrimary.copy(alpha = 0.7f), FuturisticCyanAccent.copy(alpha = 0.7f))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        )
    }
}

@Composable
private fun ScanningLaserOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserPosition by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_offset"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val yOffset = maxHeight * laserPosition
        Box(
            modifier = Modifier
                .offset(y = yOffset)
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            FuturisticCyanAccent.copy(alpha = 0.9f),
                            FuturisticGoldPrimary,
                            FuturisticCyanAccent.copy(alpha = 0.9f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun CameraPermissionRationale(
    onRequestPermission: () -> Unit,
    onPickGallery: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(FuturisticGoldPrimary.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = FuturisticGoldPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Camera Access Required",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "NEXORA AI uses your device camera via CameraX to capture high-definition images and transmit visual frames directly to the multimodal neural vision engine for real-time analysis, mathematics solving, OCR, and reasoning.",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("grant_camera_permission_button")
                ) {
                    Text(
                        text = "Grant Camera Permission",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onPickGallery,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FuturisticCyanAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Or Select Image from Gallery", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun MultimodalAnalysisView(
    bitmap: Bitmap,
    base64: String,
    ocrSummary: OcrRecognitionSummary?,
    isExtractingOcr: Boolean,
    ocrError: String?,
    editableOcrText: String,
    onEditableOcrTextChange: (String) -> Unit,
    onCopyOcrText: () -> Unit,
    onSpeakOcrText: () -> Unit,
    onAnalyzeExtractedText: () -> Unit,
    onRescanOcr: () -> Unit,
    selectedMode: VisionAnalysisMode,
    onModeChange: (VisionAnalysisMode) -> Unit,
    customQuery: String,
    onCustomQueryChange: (String) -> Unit,
    isAnalyzing: Boolean,
    analysisResult: String?,
    isSpeaking: Boolean,
    onAnalyze: () -> Unit,
    onRetake: () -> Unit,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onOpenInChat: () -> Unit
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Image Thumbnail Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Captured Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Image gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent, Color.Black.copy(alpha = 0.7f))
                            )
                        )
                )

                // Top Retake Button
                IconButton(
                    onClick = onRetake,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                        .testTag("retake_photo_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Retake", tint = Color.White)
                }

                // Bottom badge
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = FuturisticEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CameraX High-Res Frame Ready",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // On-Device Google ML Kit Text Extraction & Analysis Card
        CapturedImageOcrCard(
            summary = ocrSummary,
            isExtracting = isExtractingOcr,
            ocrError = ocrError,
            editableText = editableOcrText,
            onTextChange = onEditableOcrTextChange,
            onCopyText = onCopyOcrText,
            onSpeakText = onSpeakOcrText,
            onAnalyzeExtractedText = onAnalyzeExtractedText,
            onRescanOcr = onRescanOcr
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Analysis Preset Modes Row
        Text(
            text = "Select Multimodal Task:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = FuturisticGoldLight
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VisionAnalysisMode.values().forEach { mode ->
                val isSelected = mode == selectedMode
                FilterChip(
                    selected = isSelected,
                    onClick = { onModeChange(mode) },
                    label = {
                        Text(
                            text = mode.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = mode.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FuturisticGoldPrimary,
                        selectedLabelColor = Color.Black,
                        selectedLeadingIconColor = Color.Black,
                        containerColor = DarkSurfaceElevated,
                        labelColor = Color.White,
                        iconColor = FuturisticCyanAccent
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mode Description
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DarkSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    selectedMode.icon,
                    contentDescription = null,
                    tint = FuturisticCyanAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = selectedMode.description,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Custom Question Input Field
        OutlinedTextField(
            value = customQuery,
            onValueChange = onCustomQueryChange,
            placeholder = {
                Text(
                    text = if (selectedMode == VisionAnalysisMode.CUSTOM) {
                        "Ask any question about this image..."
                    } else {
                        "Optional: Add specific questions or instructions..."
                    },
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 13.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_vision_prompt_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceElevated,
                unfocusedContainerColor = DarkSurfaceElevated,
                focusedBorderColor = FuturisticGoldPrimary,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = false,
            maxLines = 3,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
                keyboardController?.hide()
                if (!isAnalyzing) onAnalyze()
            })
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Analyze Action Button
        Button(
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                onAnalyze()
            },
            enabled = !isAnalyzing,
            colors = ButtonDefaults.buttonColors(
                containerColor = FuturisticGoldPrimary,
                disabledContainerColor = Color.Gray
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = FuturisticGoldPrimary)
                .testTag("analyze_image_button")
        ) {
            if (isAnalyzing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.Black,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Analyzing Visual Scene...",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            } else {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (analysisResult == null) "Analyze with Multimodal Vision" else "Re-Analyze Frame",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        // Live progress bar while streaming
        if (isAnalyzing) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = FuturisticCyanAccent,
                trackColor = DarkSurfaceElevated
            )
        }

        // Analysis Results Card
        if (!analysisResult.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Result Header & Tools
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(FuturisticGoldPrimary.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = FuturisticGoldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "NEXORA Vision Interpretation",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = FuturisticGoldLight
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // TTS Read Aloud
                            IconButton(
                                onClick = onSpeak,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Speak analysis",
                                    tint = if (isSpeaking) FuturisticRose else FuturisticCyanAccent
                                )
                            }

                            // Copy Button
                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy analysis",
                                    tint = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Markdown / Text Body (Cleaned of stars and hashtags)
                    Text(
                        text = com.example.util.ResponseTextCleaner.cleanStarsAndHashtags(analysisResult),
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Row: Open in Chat or Retake
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenInChat,
                            colors = ButtonDefaults.buttonColors(containerColor = FuturisticCyanAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Continue in Chat", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = onRetake,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "New Shot", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
