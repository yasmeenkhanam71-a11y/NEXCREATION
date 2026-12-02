package com.example.ui.screens.code

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.data.repository.PythonPromptAnalysis
import com.example.service.PythonExecutionResult
import com.example.service.PythonFunctionMeta
import com.example.service.PythonRunnerEngine
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * High-performance, full-featured Python Function and System Studio for NEXORA AI by S.K AI TECH.
 * Features:
 * - AI Prompt Analyzer & Python Code Generator: Breaks down prompts into intent, architecture, complexity, and edge cases,
 *   then generates production Python 3.12 code conforming directly to the analysis.
 * - Standard Library Catalog with native algorithmic benchmarks.
 * - Custom Function Builder & Parameter Testing.
 * - Live Interactive REPL Terminal with stdout, execution timing, and memory telemetry.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonSystemScreen(
    aiRepository: AiRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: com.example.ui.viewmodel.AuthViewModel? = null,
    onNavigateToUpgrade: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showUpgradeDialog by remember { mutableStateOf(false) }

    // 0: AI Prompt Studio, 1: Function Library, 2: Custom Builder, 3: Interactive REPL
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember {
        listOf("All", "Custom / AI", "Mathematics", "Data Science", "Algorithms", "Text & NLP", "Security")
    }

    // AI Prompt Analyzer & Generator State
    var aiPromptInput by remember {
        mutableStateOf("Create a financial Value at Risk (VaR) and Monte Carlo portfolio simulation in Python with risk metrics")
    }
    var analysisDepth by remember { mutableStateOf("Deep Architectural") }
    var targetComplexity by remember { mutableStateOf("Optimal O(n log n)") }
    var isAnalyzingAndGenerating by remember { mutableStateOf(false) }
    var analysisProgressPhase by remember { mutableStateOf("") }
    var promptAnalysisResult by remember { mutableStateOf<PythonPromptAnalysis?>(null) }

    // Quick prompt suggestion pills
    val quickPrompts = remember {
        listOf(
            "Portfolio VaR & Monte Carlo Risk Simulation",
            "Dijkstra Graph Shortest Path with Priority Queue",
            "NLP Tokenizer, Frequency & Lexical Density",
            "SHA-256 / HMAC Cryptographic Hash Verifier",
            "Matrix SVD & Eigen Decomposition Solver",
            "LRU Cache with O(1) Get & Put Operations",
            "Web Data Extractor with Regex & Schema Validator"
        )
    }

    // Execution state
    var isExecuting by remember { mutableStateOf(false) }
    var executionResult by remember {
        mutableStateOf<PythonExecutionResult?>(null)
    }

    // Custom Function Editor State
    var customFunctionName by remember { mutableStateOf("calculate_metrics") }
    var customFunctionArgs by remember { mutableStateOf("x=10, y=25") }
    var customFunctionCode by remember {
        mutableStateOf(
            """def calculate_metrics(x: int, y: int) -> dict:
    sum_val = x + y
    product = x * y
    ratio = y / x if x != 0 else 0
    print(f"[NEXORA Python] Computed sum={sum_val}, product={product}, ratio={ratio:.2f}")
    return {"sum": sum_val, "product": product, "ratio": round(ratio, 4)}"""
        )
    }

    // Interactive REPL script state
    var replScript by remember {
        mutableStateOf(
            """# NEXORA AI by S.K AI TECH - Python 3.12 Engine
import math

def nexora_neural_step(weights, inputs):
    dot = sum(w * i for w, i in zip(weights, inputs))
    activation = 1.0 / (1.0 + math.exp(-dot))
    print(f"Computed dot product: {dot:.4f} -> Sigmoid: {activation:.4f}")
    return activation

weights = [0.25, 0.45, 0.85]
inputs = [1.2, 0.8, 2.1]
result = nexora_neural_step(weights, inputs)
print("Execution output:", result)"""
        )
    }

    // Function parameter inputs state map
    val argInputs = remember {
        mutableStateMapOf<String, String>().apply {
            PythonRunnerEngine.functionLibrary.forEach { func ->
                func.defaultArgs.forEach { (k, v) ->
                    put("${func.id}_$k", v)
                }
            }
        }
    }

    fun analyzeAndGenerate() {
        if (isAnalyzingAndGenerating || aiPromptInput.isBlank()) return
        if (authViewModel != null && !authViewModel.hasAvailableCredits()) {
            showUpgradeDialog = true
            return
        }
        authViewModel?.let { scope.launch { it.deductCredit(1) } }

        isAnalyzingAndGenerating = true
        analysisProgressPhase = "Phase 1/3: Analyzing Prompt Intent & In/Out Specs..."
        scope.launch {
            delay(300)
            analysisProgressPhase = "Phase 2/3: Formulating Algorithmic Architecture & Edge Cases..."
            val result = aiRepository.analyzePromptAndGeneratePython(
                prompt = aiPromptInput,
                depth = analysisDepth,
                targetComplexity = targetComplexity,
                includeTests = true
            )
            analysisProgressPhase = "Phase 3/3: Validating Python 3.12 Implementation & AST..."
            delay(200)
            isAnalyzingAndGenerating = false
            if (result.isSuccess) {
                promptAnalysisResult = result.getOrNull()
                Toast.makeText(context, "Prompt analysis and Python code generated!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun executeLibraryFunction(func: PythonFunctionMeta) {
        if (isExecuting) return
        isExecuting = true
        scope.launch {
            delay(100)
            val currentArgs = func.defaultArgs.keys.associateWith { k ->
                argInputs["${func.id}_$k"] ?: func.defaultArgs[k] ?: ""
            }
            val res = PythonRunnerEngine.executePython(
                script = func.code,
                functionToCall = func.id,
                args = currentArgs
            )
            executionResult = res
            isExecuting = false
            Toast.makeText(context, "Function ${func.name} executed!", Toast.LENGTH_SHORT).show()
        }
    }

    fun executeCustomFunction() {
        if (isExecuting) return
        isExecuting = true
        scope.launch {
            delay(120)
            val parsedArgs = customFunctionArgs.split(",").associate { pair ->
                val p = pair.split("=")
                if (p.size == 2) p[0].trim() to p[1].trim() else p[0].trim() to "0"
            }
            val res = PythonRunnerEngine.executePython(
                script = customFunctionCode,
                functionToCall = customFunctionName,
                args = parsedArgs
            )
            executionResult = res
            isExecuting = false
        }
    }

    fun executeRepl() {
        if (isExecuting) return
        isExecuting = true
        scope.launch {
            delay(150)
            val res = PythonRunnerEngine.executePython(script = replScript)
            executionResult = res
            isExecuting = false
        }
    }

    fun executeCodeDirectly(code: String) {
        if (isExecuting) return
        isExecuting = true
        scope.launch {
            delay(150)
            val res = PythonRunnerEngine.executePython(script = code)
            executionResult = res
            isExecuting = false
            Toast.makeText(context, "Executed in Python 3.12 Engine!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFFFBBF24)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Functions, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Python System Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "NEXORA AI • PROMPT ANALYZER & PYTHON 3.12",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = FuturisticGoldLight,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val activeCode = when (selectedTab) {
                            0 -> promptAnalysisResult?.generatedPythonCode ?: aiPromptInput
                            1 -> PythonRunnerEngine.functionLibrary.firstOrNull()?.code ?: ""
                            2 -> customFunctionCode
                            else -> replScript
                        }
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("python_code", activeCode))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Code", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0C101A))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Top Tab Switcher (Scrollable for compact screens)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF111827),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    edgePadding = 6.dp,
                    indicator = {},
                    divider = {}
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = if (selectedTab == 0) FuturisticGoldLight else Color.Gray, modifier = Modifier.size(14.dp))
                                Text(
                                    "AI Prompt Studio",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 0) FuturisticGoldLight else Color.Gray,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Functions, contentDescription = null, tint = if (selectedTab == 1) SecondaryCyan else Color.Gray, modifier = Modifier.size(14.dp))
                                Text(
                                    "Library (${PythonRunnerEngine.functionLibrary.size})",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 1) SecondaryCyan else Color.Gray,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = if (selectedTab == 2) Color(0xFF60A5FA) else Color.Gray, modifier = Modifier.size(14.dp))
                                Text(
                                    "Function Builder",
                                    fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 2) Color(0xFF60A5FA) else Color.Gray,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Terminal, contentDescription = null, tint = if (selectedTab == 3) Color(0xFF10B981) else Color.Gray, modifier = Modifier.size(14.dp))
                                Text(
                                    "Interactive REPL",
                                    fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 3) Color(0xFF10B981) else Color.Gray,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Shared Execution Console & Output Card (shown whenever result is available)
            if (executionResult != null) {
                val res = executionResult!!
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (res.success) Color(0xFF10B981).copy(alpha = 0.5f) else Color.Red.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = null,
                                    tint = if (res.success) Color(0xFF10B981) else Color.Red,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (res.success) "Execution Finished (Exit 0)" else "Execution Error",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (res.success) Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "${res.executionTimeMs}ms",
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = Color.LightGray
                                )
                                Text(
                                    "~${res.memoryFootprintKb.toInt()}KB",
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = res.stdout,
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF05070B), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        )

                        if (res.returnValue != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Return Value: ${res.returnValue}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = FuturisticGoldLight
                            )
                        }
                    }
                }
            }

            // Main Content Body based on selected tab
            when (selectedTab) {
                0 -> {
                    // TAB 0: AI PROMPT ANALYZER & PYTHON GENERATOR
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header Banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF131A2A),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(FuturisticGoldPrimary, SecondaryCyan))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Prompt Analysis & Python Generator",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        "Analyzes your prompt for intent, complexity, and constraints, then generates production Python 3.12 code according to it.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }

                        // Quick Prompt Suggestions
                        Text("Suggested Computational Prompts:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(quickPrompts) { promptSnippet ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF161E2E),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF283548)),
                                    modifier = Modifier.clickable {
                                        aiPromptInput = promptSnippet
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = FuturisticGoldLight, modifier = Modifier.size(12.dp))
                                        Text(promptSnippet, fontSize = 10.5.sp, color = Color(0xFFE2E8F0))
                                    }
                                }
                            }
                        }

                        // User Prompt Input Field
                        OutlinedTextField(
                            value = aiPromptInput,
                            onValueChange = { aiPromptInput = it },
                            label = { Text("Enter prompt to analyze and implement in Python") },
                            placeholder = { Text("e.g. Implement Dijkstra's algorithm with priority queue and cycle detection...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("python_prompt_input"),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.5.sp, color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryCyan,
                                unfocusedBorderColor = Color(0xFF374151),
                                focusedContainerColor = Color(0xFF0B0F19),
                                unfocusedContainerColor = Color(0xFF0B0F19)
                            )
                        )

                        // Configuration Row (Analysis Depth & Complexity)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Analysis Depth", fontSize = 10.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("Deep Architectural", "Algorithmic Focus", "Fast Code").forEach { depth ->
                                        val isSel = analysisDepth == depth
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isSel) PrimaryIndigo else Color(0xFF131826),
                                            modifier = Modifier.clickable { analysisDepth = depth }
                                        ) {
                                            Text(
                                                text = depth.split(" ").first(),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSel) Color.White else Color.Gray,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text("Complexity Target", fontSize = 10.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("Optimal O(n log n)", "Linear O(n)", "Any").forEach { comp ->
                                        val isSel = targetComplexity == comp
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isSel) Color(0xFF065F46) else Color(0xFF131826),
                                            modifier = Modifier.clickable { targetComplexity = comp }
                                        ) {
                                            Text(
                                                text = comp.substringBefore(" ").take(10),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSel) Color(0xFF6EE7B7) else Color.Gray,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Primary Action Button
                        Button(
                            onClick = { analyzeAndGenerate() },
                            enabled = !isAnalyzingAndGenerating && aiPromptInput.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("analyze_and_generate_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FuturisticGoldPrimary,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isAnalyzingAndGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Analyzing & Synthesizing Python...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Analyze Prompt & Generate Python",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        // Progress Phase Indicator
                        if (isAnalyzingAndGenerating) {
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                    color = FuturisticGoldLight,
                                    trackColor = Color(0xFF1F2937)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    analysisProgressPhase,
                                    fontSize = 10.5.sp,
                                    color = FuturisticGoldLight,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        }

                        // Display Prompt Analysis & Generated Python Code
                        if (promptAnalysisResult != null) {
                            val res = promptAnalysisResult!!

                            // SECTION 1: PROMPT ANALYSIS REPORT
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.Psychology, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                                            Text(
                                                "PROMPT ANALYSIS REPORT",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = SecondaryCyan,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF1E293B)
                                        ) {
                                            Text(
                                                "Verified",
                                                fontSize = 10.sp,
                                                color = Color(0xFF10B981),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Intent Summary
                                    Text("Intent & Objective:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(
                                        res.intentSummary,
                                        fontSize = 11.5.sp,
                                        color = Color(0xFFCBD5E1),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF080D1A), RoundedCornerShape(6.dp))
                                            .padding(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Technical Requirements
                                    Text("Technical Requirements & AST Decomposition:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    res.technicalRequirements.forEach { req ->
                                        Row(
                                            modifier = Modifier.padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                            Text(req, fontSize = 11.sp, color = Color(0xFF94A3B8))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Complexity & Modules Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Complexity Target", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFF1E293B)
                                            ) {
                                                Text(
                                                    res.targetComplexity,
                                                    fontSize = 10.5.sp,
                                                    color = FuturisticGoldLight,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Recommended Modules", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text(
                                                res.recommendedModules.joinToString(", "),
                                                fontSize = 10.5.sp,
                                                color = SecondaryCyan,
                                                fontFamily = JetBrainsMonoFontFamily
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Edge cases & Guardrails
                                    Text("Edge Cases & Failure Guardrails:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    res.edgeCases.forEach { ec ->
                                        Text(
                                            "• $ec",
                                            fontSize = 10.5.sp,
                                            color = Color(0xFFFBBF24),
                                            modifier = Modifier.padding(vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            // SECTION 2: GENERATED PYTHON 3.12 CODE
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF060911)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.Code, contentDescription = null, tint = FuturisticGoldLight, modifier = Modifier.size(18.dp))
                                            Text(
                                                "GENERATED PYTHON SOLUTION",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = FuturisticGoldLight,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                        Text(
                                            "Python 3.12",
                                            fontSize = 10.sp,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = Color.Gray
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Code Box
                                    Text(
                                        text = res.generatedPythonCode,
                                        fontSize = 11.5.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = Color(0xFFF1F5F9),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF04060A), RoundedCornerShape(8.dp))
                                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                            .padding(10.dp)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Action Buttons Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Run in Engine
                                        Button(
                                            onClick = { executeCodeDirectly(res.generatedPythonCode) },
                                            enabled = !isExecuting,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1.3f).testTag("run_generated_python_button")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Run in Engine", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        // Send to REPL
                                        Button(
                                            onClick = {
                                                replScript = res.generatedPythonCode
                                                selectedTab = 3
                                                Toast.makeText(context, "Loaded into Interactive REPL", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1.1f)
                                        ) {
                                            Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Open REPL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        // Save to Library
                                        Button(
                                            onClick = {
                                                val cleanId = res.intentSummary.take(16).lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "")
                                                val newMeta = PythonFunctionMeta(
                                                    id = if (cleanId.isNotBlank()) cleanId else "custom_ai_${System.currentTimeMillis() % 1000}",
                                                    name = res.intentSummary.take(30),
                                                    category = "Custom / AI",
                                                    signature = res.inputOutputSpec,
                                                    description = res.intentSummary,
                                                    code = res.generatedPythonCode,
                                                    defaultArgs = emptyMap(),
                                                    complexity = res.targetComplexity
                                                )
                                                PythonRunnerEngine.addCustomFunction(newMeta)
                                                selectedCategory = "Custom / AI"
                                                Toast.makeText(context, "Saved to Function Library!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2937)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: FUNCTION LIBRARY CATALOG
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Category Filter Chips
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(categories) { cat ->
                                val isSelected = selectedCategory == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = if (isSelected) PrimaryIndigo else Color(0xFF131826),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val filteredFunctions = remember(selectedCategory, PythonRunnerEngine.functionLibrary) {
                            if (selectedCategory == "All") PythonRunnerEngine.functionLibrary
                            else PythonRunnerEngine.functionLibrary.filter { it.category == selectedCategory }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredFunctions) { func ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = func.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "${func.signature} • ${func.complexity}",
                                                    fontSize = 10.5.sp,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = FuturisticGoldLight
                                                )
                                            }
                                            Button(
                                                onClick = { executeLibraryFunction(func) },
                                                enabled = !isExecuting,
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Run", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = func.description,
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Arguments Input Row
                                        if (func.defaultArgs.isNotEmpty()) {
                                            Text("Function Arguments:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                            func.defaultArgs.forEach { (argName, _) ->
                                                val stateKey = "${func.id}_$argName"
                                                val currentVal = argInputs[stateKey] ?: func.defaultArgs[argName] ?: ""
                                                OutlinedTextField(
                                                    value = currentVal,
                                                    onValueChange = { argInputs[stateKey] = it },
                                                    label = { Text(argName, fontSize = 10.sp) },
                                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily, color = Color.White),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 2.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = SecondaryCyan,
                                                        unfocusedBorderColor = Color(0xFF374151)
                                                    ),
                                                    singleLine = true
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: CUSTOM FUNCTION BUILDER
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Define and Execute Custom Python Function",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customFunctionName,
                                onValueChange = { customFunctionName = it },
                                label = { Text("Function Name") },
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = JetBrainsMonoFontFamily, color = Color.White),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = customFunctionArgs,
                                onValueChange = { customFunctionArgs = it },
                                label = { Text("Arguments (e.g. x=10, y=20)") },
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = JetBrainsMonoFontFamily, color = Color.White),
                                modifier = Modifier.weight(1.5f),
                                singleLine = true
                            )
                        }

                        Text("Function Body (Python 3.12):", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = customFunctionCode,
                            onValueChange = { customFunctionCode = it },
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = JetBrainsMonoFontFamily, color = Color(0xFFF3F4F6)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryCyan,
                                unfocusedBorderColor = Color(0xFF374151),
                                focusedContainerColor = Color(0xFF0B0F19),
                                unfocusedContainerColor = Color(0xFF0B0F19)
                            )
                        )

                        Button(
                            onClick = { executeCustomFunction() },
                            enabled = !isExecuting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("execute_custom_python_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isExecuting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Execute Python Function", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 3: INTERACTIVE REPL
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Interactive Python REPL & Terminal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Button(
                                onClick = { executeRepl() },
                                enabled = !isExecuting,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Run Script", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = replScript,
                            onValueChange = { replScript = it },
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.5.sp, fontFamily = JetBrainsMonoFontFamily, color = Color(0xFFF3F4F6)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryCyan,
                                unfocusedBorderColor = Color(0xFF374151),
                                focusedContainerColor = Color(0xFF060910),
                                unfocusedContainerColor = Color(0xFF060910)
                            )
                        )
                    }
                }
            }
        }
    }

    if (showUpgradeDialog) {
        com.example.ui.components.UpgradeNotificationDialog(
            onDismiss = { showUpgradeDialog = false },
            onUpgrade = {
                showUpgradeDialog = false
                onNavigateToUpgrade?.invoke()
            },
            currentCredits = 0,
            maxCredits = 150
        )
    }
}
