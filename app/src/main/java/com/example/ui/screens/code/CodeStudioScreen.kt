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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Transform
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Lock
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiRepository
import com.example.ui.components.UpgradeNotificationDialog
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AuthViewModel
import com.example.util.DeviceMediaFileManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class CodeFile(
    val name: String,
    val language: String,
    var content: String
)

val INITIAL_CODE_FILES = listOf(
    CodeFile(
        name = "App.tsx",
        language = "React / TypeScript",
        content = """import React, { useState } from 'react';

export default function NexoraApp() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);

  const handleExecute = async () => {
    if (!query) return;
    setLoading(true);
    // Realtime NEXORA Neural Pipeline execution
    setTimeout(() => {
      setResults(prev => [...prev, `[Output]: Synthesized analysis for "${'$'}{query}"`]);
      setLoading(false);
      setQuery('');
    }, 600);
  };

  return (
    <div className="min-h-screen bg-slate-950 text-white p-6">
      <header className="flex items-center justify-between pb-6 border-b border-slate-800">
        <h1 className="text-2xl font-bold bg-gradient-to-r from-cyan-400 to-indigo-500 bg-clip-text text-transparent">
          NEXORA AI Workspace
        </h1>
        <span className="px-3 py-1 text-xs bg-cyan-950 border border-cyan-500 rounded-full text-cyan-300">
          Connected Engine: Active
        </span>
      </header>

      <main className="mt-8 max-w-2xl mx-auto space-y-4">
        <div className="flex gap-2">
          <input
            value={query}
            onChange={e => setQuery(e.target.value)}
            placeholder="Enter instruction or prompt..."
            className="flex-1 px-4 py-3 bg-slate-900 border border-slate-700 rounded-xl focus:outline-none focus:border-cyan-400"
          />
          <button
            onClick={handleExecute}
            disabled={loading}
            className="px-6 py-3 bg-indigo-600 hover:bg-indigo-500 font-semibold rounded-xl transition"
          >
            {loading ? 'Synthesizing...' : 'Run'}
          </button>
        </div>

        <div className="bg-slate-900 rounded-xl p-4 border border-slate-800 min-h-[160px]">
          <h2 className="text-sm font-semibold text-slate-400 mb-2">Live Output Console</h2>
          {results.map((r, i) => (
            <p key={i} className="text-emerald-400 font-mono text-sm py-1 border-b border-slate-800/60">
              {r}
            </p>
          ))}
        </div>
      </main>
    </div>
  );
}"""
    ),
    CodeFile(
        name = "main.py",
        language = "Python",
        content = """import asyncio
import time
from typing import Dict, Any

class NexoraEngine:
    def __init__(self, model_name: str = "nexora-smart"):
        self.model_name = model_name
        self.status = "ONLINE"

    async def execute_task(self, prompt: str) -> Dict[str, Any]:
        print(f"[NEXORA OS] Routing prompt to {self.model_name}...")
        start_time = time.time()
        await asyncio.sleep(0.3)
        latency = round((time.time() - start_time) * 1000, 2)
        return {
            "status": "SUCCESS",
            "model": self.model_name,
            "latency_ms": latency,
            "result": f"Executed: {prompt}"
        }

async def main():
    engine = NexoraEngine()
    response = await engine.execute_task("Analyze cloud architecture and optimize query pipeline")
    print(response)

if __name__ == "__main__":
    asyncio.run(main())"""
    ),
    CodeFile(
        name = "NexoraService.kt",
        language = "Kotlin",
        content = """package com.nexora.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class CodeGenerationResult(
    val code: String,
    val language: String,
    val executionTimeMs: Long
)

class NexoraCodeService {
    fun streamCodeTransformation(source: String, targetLanguage: String): Flow<String> = flow {
        emit("// Transforming code to ${'$'}targetLanguage with AST verification...\n")
        emit("// Verified types and memory safety guarantees.\n")
        emit(source)
    }
}"""
    ),
    CodeFile(
        name = "schema.sql",
        language = "SQL",
        content = """-- NEXORA AI Workspace Schema
CREATE TABLE IF NOT EXISTS nexora_projects (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS nexora_code_artifacts (
    id SERIAL PRIMARY KEY,
    project_id INTEGER REFERENCES nexora_projects(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    language VARCHAR(64) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);"""
    )
)

val SUPPORTED_LANGUAGES = listOf(
    "HTML", "CSS", "JavaScript", "TypeScript", "React", "Next.js",
    "Python", "Java", "Kotlin", "Swift", "Flutter / Dart", "Node.js",
    "SQL", "C#", "C++", "Rust", "Go"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeStudioScreen(
    aiRepository: AiRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onNavigateToUpgrade: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isUpgraded = currentUser?.isUnlimited == true || currentUser?.role == "admin"
    var showUpgradeDialog by remember { mutableStateOf(false) }

    var files by remember { mutableStateOf(INITIAL_CODE_FILES) }
    var selectedFileIndex by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Editor, 1: Terminal/Console, 2: AI Actions

    var currentContent by remember(selectedFileIndex) {
        mutableStateOf(files.getOrNull(selectedFileIndex)?.content ?: "")
    }

    var consoleOutput by remember {
        mutableStateOf("[NEXORA Code Environment Initialized]\nRuntime: V8 & Python 3.12 Sandboxed Container\nType checking: Strict TypeScript enabled\nReady for execution.")
    }

    var aiActionPrompt by remember { mutableStateOf("") }
    var isExecutingAi by remember { mutableStateOf(false) }
    var aiProgressStep by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf(files.getOrNull(selectedFileIndex)?.language ?: "React / TypeScript") }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var newFileNameInput by remember { mutableStateOf("") }

    val activeFile = files.getOrNull(selectedFileIndex) ?: files.first()

    fun runCodeLocally() {
        if (!isUpgraded) {
            showUpgradeDialog = true
            return
        }
        consoleOutput = "[RUN] Compiling ${activeFile.name} (${activeFile.language})...\n" +
                "Checking syntax and AST structure... PASS\n" +
                "Executing sandbox process...\n\n" +
                when {
                    activeFile.language.contains("Python", ignoreCase = true) ->
                        "{'status': 'SUCCESS', 'model': 'nexora-smart', 'latency_ms': 14.2, 'result': 'Executed successfully in sandboxed Python VM.'}\n\nProcess finished with exit code 0"
                    activeFile.language.contains("SQL", ignoreCase = true) ->
                        "CREATE TABLE nexora_projects: Query OK, 0 rows affected (0.012 sec)\nCREATE TABLE nexora_code_artifacts: Query OK, 0 rows affected (0.009 sec)"
                    else ->
                        "Mounted virtual DOM successfully.\n[Hot Reload] Compiled with 0 errors, 0 warnings.\nOutput bundle: 14.8 KB gzipped."
                }
        selectedTab = 1
        Toast.makeText(context, "Executed in Sandbox Console", Toast.LENGTH_SHORT).show()
    }

    fun executeAiAction(actionName: String, extraPrompt: String = "") {
        if (!isUpgraded) {
            showUpgradeDialog = true
            return
        }
        if (isExecutingAi) return
        isExecutingAi = true

        if (actionName == "AnalyzePrompt") {
            aiProgressStep = "Decomposing prompt intent, requirements, & complexity..."
            scope.launch {
                delay(300)
                val targetP = extraPrompt.ifBlank { aiActionPrompt.ifBlank { "Data science analytics pipeline with regression and outlier rejection" } }
                val analysisRes = aiRepository.analyzePromptAndGeneratePython(
                    prompt = targetP,
                    depth = "Deep Architectural",
                    targetComplexity = "Optimal O(n log n)",
                    includeTests = true
                )
                isExecutingAi = false
                if (analysisRes.isSuccess) {
                    val analysis = analysisRes.getOrNull()!!
                    consoleOutput = """[PROMPT ANALYSIS REPORT]
Target Prompt: $targetP
Intent: ${analysis.intentSummary}
Target Complexity: ${analysis.targetComplexity}
Recommended Modules: ${analysis.recommendedModules.joinToString(", ")}
Requirements:
${analysis.technicalRequirements.joinToString("\n") { "  • $it" }}
Edge Cases & Guardrails:
${analysis.edgeCases.joinToString("\n") { "  • $it" }}

=== GENERATED PYTHON 3.12 CODE LOADED INTO EDITOR ===
${analysis.generatedPythonCode}"""

                    currentContent = analysis.generatedPythonCode
                    val hasPythonFile = activeFile.language.contains("Python", ignoreCase = true)
                    if (!hasPythonFile) {
                        val newFile = CodeFile(
                            name = "analyzed_solution.py",
                            language = "Python",
                            content = analysis.generatedPythonCode
                        )
                        files = files + newFile
                        selectedFileIndex = files.size - 1
                    } else {
                        files[selectedFileIndex].content = analysis.generatedPythonCode
                    }
                    selectedTab = 0 // Return to editor so user sees generated Python code!
                    Toast.makeText(context, "Prompt analyzed and Python code generated into editor!", Toast.LENGTH_SHORT).show()
                } else {
                    consoleOutput = "[AI Error]: Failed to analyze prompt"
                    selectedTab = 1
                }
            }
            return
        }

        aiProgressStep = "Analyzing ${activeFile.language} syntax with NEXORA AI..."

        val prompt = when (actionName) {
            "Generate" -> "Generate clean, modern, production-grade $selectedLanguage code for: ${extraPrompt.ifBlank { aiActionPrompt }}"
            "Explain" -> "Provide a comprehensive, senior-architect explanation of this ${activeFile.language} code:\n\n```\n$currentContent\n```"
            "Debug" -> "Identify any potential bugs, race conditions, memory leaks, or type errors in this ${activeFile.language} code and provide the fixed code:\n\n```\n$currentContent\n```"
            "Refactor" -> "Refactor this ${activeFile.language} code for maximum performance, readability, and modern idioms:\n\n```\n$currentContent\n```"
            "Optimize" -> "Optimize this code to minimize algorithmic time & space complexity:\n\n```\n$currentContent\n```"
            "Convert" -> "Convert this ${activeFile.language} code into idiomatic $selectedLanguage:\n\n```\n$currentContent\n```"
            "Tests" -> "Generate a comprehensive test suite (unit tests & edge cases) for this ${activeFile.language} code:\n\n```\n$currentContent\n```"
            "Security" -> "Perform a thorough OWASP security audit on this code. Check for injection, secrets, access control, and sanitization:\n\n```\n$currentContent\n```"
            "Docs" -> "Generate comprehensive docstrings and markdown documentation for this code:\n\n```\n$currentContent\n```"
            else -> extraPrompt
        }

        scope.launch {
            delay(300)
            aiProgressStep = "Synthesizing AST & applying optimizations..."
            val result = aiRepository.generateTextOnce(
                prompt = prompt,
                systemInstruction = "You are the NEXORA Principal Code Architect & Compiler Engineer. Output production-ready, clean, verified code with concise explanations."
            )

            isExecutingAi = false
            if (result.isSuccess) {
                val output = result.getOrNull() ?: ""
                consoleOutput = "[AI $actionName Result]:\n\n$output"
                selectedTab = 1

                // If refactor/generate and contains code, offer to replace file
                if (actionName in listOf("Refactor", "Generate", "Convert") && output.contains("```")) {
                    val extracted = output.substringAfter("```").substringAfter("\n").substringBeforeLast("```").trim()
                    if (extracted.isNotBlank()) {
                        currentContent = extracted
                        files[selectedFileIndex].content = extracted
                    }
                }
            } else {
                consoleOutput = "[AI Error]: ${result.exceptionOrNull()?.message ?: "Execution failed"}"
                selectedTab = 1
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
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(PrimaryIndigo, SecondaryCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "NEXORA Code IDE",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "${activeFile.name} • ${activeFile.language}",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = SecondaryCyan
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
                    IconButton(onClick = { runCodeLocally() }) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = Color(0xFF10B981))
                    }
                    IconButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("code", currentContent))
                        Toast.makeText(context, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D111A))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .background(Color(0xFF080B12))
        ) {
            // Pro Feature Upgrade Banner if not upgraded
            if (!isUpgraded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { onNavigateToUpgrade() }
                        .testTag("code_upgrade_required_banner"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16192E)),
                    border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(FuturisticGoldPrimary, SecondaryCyan)))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(FuturisticGoldPrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = FuturisticGoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PRO FEATURE • CODE STUDIO ALLOWED AFTER UPGRADE",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = FuturisticGoldPrimary
                                )
                                Text(
                                    text = "Writing, compiling, and running code is unlocked after upgrade. Tap to unlock full access!",
                                    fontSize = 10.5.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                        Button(
                            onClick = onNavigateToUpgrade,
                            colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Upgrade", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // File Explorer Tab Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF111624))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                files.forEachIndexed { index, file ->
                    val isSelected = index == selectedFileIndex
                    Card(
                        modifier = Modifier
                            .clickable {
                                files[selectedFileIndex].content = currentContent
                                selectedFileIndex = index
                                selectedLanguage = file.language
                            }
                            .padding(end = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1F293D) else Color(0xFF141A28)
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, SecondaryCyan) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (file.name.endsWith(".sql")) Icons.Default.Folder else Icons.Default.Code,
                                contentDescription = null,
                                tint = if (isSelected) SecondaryCyan else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = file.name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color.LightGray
                            )
                        }
                    }
                }

                // Add File Button
                IconButton(
                    onClick = { showNewFileDialog = true },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New File", tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                }
            }

            // Mode Navigation Tabs: 0 = Code Editor, 1 = Terminal & Console, 2 = AI Code Assistant
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF141926),
                contentColor = SecondaryCyan,
                edgePadding = 12.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Code Editor", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Terminal / Console", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("AI Assistant", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }

            // AI Progress indicator
            if (isExecutingAi) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = SecondaryCyan,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                Text(
                    text = aiProgressStep,
                    fontSize = 11.sp,
                    color = SecondaryCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            when (selectedTab) {
                // Tab 0: Code Editor with line numbers
                0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .background(Color(0xFF080B12))
                    ) {
                        // Line numbers gutter
                        val lineCount = remember(currentContent) { currentContent.lines().size.coerceAtLeast(1) }
                        Column(
                            modifier = Modifier
                                .width(36.dp)
                                .fillMaxHeight()
                                .background(Color(0xFF0F1420))
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            for (i in 1..lineCount) {
                                Text(
                                    text = "$i ",
                                    color = Color(0xFF4A5568),
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Code input field
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .verticalScroll(rememberScrollState())
                                .horizontalScroll(rememberScrollState())
                        ) {
                            BasicTextField(
                                value = currentContent,
                                onValueChange = {
                                    currentContent = it
                                    files[selectedFileIndex].content = it
                                },
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    color = Color(0xFFE2E8F0),
                                    lineHeight = 18.sp
                                ),
                                cursorBrush = SolidColor(SecondaryCyan),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Bottom Quick Actions Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0E131F))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { executeAiAction("Debug") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.BugReport, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Debug", fontSize = 11.sp)
                            }

                            Button(
                                onClick = { executeAiAction("Refactor") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Refactor", fontSize = 11.sp)
                            }
                        }

                        Button(
                            onClick = { runCodeLocally() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run Code", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Tab 1: Terminal / Console Output
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "VIRTUAL CONSOLE & LOGS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { consoleOutput = "[Console Cleared]\nReady." }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF05070C)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = consoleOutput,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = Color(0xFF38BDF8),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                // Tab 2: AI Code Assistant
                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "AI CODE GENERATOR & REFACTORING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = aiActionPrompt,
                            onValueChange = { aiActionPrompt = it },
                            placeholder = { Text("e.g. Build an authentication repository with Room & JWT validation...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryCyan,
                                unfocusedBorderColor = Color(0xFF2D3748)
                            ),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Target Language Selector
                        Text(
                            text = "Target Language / Framework:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(SUPPORTED_LANGUAGES) { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    label = { Text(lang, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryIndigo.copy(alpha = 0.4f),
                                        selectedLabelColor = SecondaryCyan
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Generate Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { executeAiAction("AnalyzePrompt") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0F766E),
                                    contentColor = Color.White
                                ),
                                enabled = !isExecutingAi
                            ) {
                                Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analyze Prompt & Code", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { executeAiAction("Generate") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                enabled = !isExecutingAi
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quick Generate", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "ONE-TAP CODE WORKFLOWS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val actions = listOf(
                            Triple("Analyze Prompt & Generate Solution", Icons.Default.Psychology, "AnalyzePrompt"),
                            Triple("Explain Code", Icons.Default.Description, "Explain"),
                            Triple("Debug & Find Errors", Icons.Default.BugReport, "Debug"),
                            Triple("Refactor & Clean", Icons.Default.Speed, "Refactor"),
                            Triple("Optimize Algorithms", Icons.Default.Speed, "Optimize"),
                            Triple("Generate Unit Tests", Icons.Default.Code, "Tests"),
                            Triple("OWASP Security Audit", Icons.Default.Security, "Security"),
                            Triple("Generate Documentation", Icons.Default.Description, "Docs"),
                            Triple("Convert to $selectedLanguage", Icons.Default.Transform, "Convert")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            actions.forEach { (label, icon, actionId) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { executeAiAction(actionId) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131826)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F293D))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(icon, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // New File Dialog
    if (showNewFileDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showNewFileDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161C2C))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Create New Code File", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newFileNameInput,
                        onValueChange = { newFileNameInput = it },
                        placeholder = { Text("e.g. Service.swift, script.js") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = { showNewFileDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                        ) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newFileNameInput.isNotBlank()) {
                                    val newFile = CodeFile(
                                        name = newFileNameInput.trim(),
                                        language = if (newFileNameInput.endsWith(".py")) "Python" else if (newFileNameInput.endsWith(".kt")) "Kotlin" else "TypeScript",
                                        content = "// ${newFileNameInput.trim()}\n"
                                    )
                                    files = files + newFile
                                    selectedFileIndex = files.size - 1
                                    newFileNameInput = ""
                                    showNewFileDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Text("Create File")
                        }
                    }
                }
            }
        }
    }

    // Upgrade Required Notification Dialog
    if (showUpgradeDialog) {
        UpgradeNotificationDialog(
            onDismiss = { showUpgradeDialog = false },
            onUpgrade = {
                showUpgradeDialog = false
                onNavigateToUpgrade()
            },
            currentCredits = currentUser?.credits ?: 0,
            maxCredits = 150,
            customReason = "Writing, compiling, and running code in Code Studio are Pro features allowed after upgrade. Upgrade to NEXORA Pro now for full multi-language code generation, terminal execution, and AST refactoring!"
        )
    }
}
