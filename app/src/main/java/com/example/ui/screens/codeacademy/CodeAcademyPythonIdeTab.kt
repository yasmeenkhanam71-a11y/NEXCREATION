package com.example.ui.screens.codeacademy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codeacademy.CodeAcademySandboxEngine
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.CodeAcademyUiState
import com.example.ui.viewmodel.CodeAcademyViewModel

@Composable
fun PythonStudioIdeTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val activeProject = state.projects.firstOrNull { it.id == state.activeProjectId } ?: state.projects.first()
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }

    if (showNewProjectDialog) {
        AlertDialog(
            onDismissRequest = { showNewProjectDialog = false; newItemName = "" },
            containerColor = AcademyColors.BgSurface,
            title = { Text("Create New Python Project", color = AcademyColors.TextPrimary, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    placeholder = { Text("e.g. Data Pipeline Lab", color = AcademyColors.TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AcademyColors.TextPrimary,
                        unfocusedTextColor = AcademyColors.TextPrimary,
                        focusedBorderColor = AcademyColors.NeonBlue,
                        unfocusedBorderColor = AcademyColors.BorderSubtle
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createNewPythonProject(newItemName)
                        showNewProjectDialog = false
                        newItemName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.ElectricBlue)
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewProjectDialog = false; newItemName = "" }) {
                    Text("Cancel", color = AcademyColors.TextSecondary)
                }
            }
        )
    }

    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false; newItemName = "" },
            containerColor = AcademyColors.BgSurface,
            title = { Text("New Python File", color = AcademyColors.TextPrimary, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    placeholder = { Text("e.g. helper.py", color = AcademyColors.TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AcademyColors.TextPrimary,
                        unfocusedTextColor = AcademyColors.TextPrimary,
                        focusedBorderColor = AcademyColors.NeonBlue,
                        unfocusedBorderColor = AcademyColors.BorderSubtle
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createNewPythonFile(newItemName)
                        showNewFileDialog = false
                        newItemName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.ElectricBlue)
                ) { Text("Add File") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false; newItemName = "" }) {
                    Text("Cancel", color = AcademyColors.TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Multi-Project Switcher & File Explorer
        item {
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Projects", tint = AcademyColors.NeonBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "PROFESSIONAL PYTHON STUDIO",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = AcademyColors.NeonBlue
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AcademyColors.NeonPurple.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple),
                        modifier = Modifier.clickable { showNewProjectDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New Project", tint = AcademyColors.TextPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Project", fontSize = 11.sp, fontFamily = SpaceGroteskFontFamily, color = AcademyColors.TextPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.projects.forEach { proj ->
                        AcademyNeonPill(
                            text = proj.name,
                            selected = proj.id == activeProject.id,
                            accent = AcademyColors.NeonPurple,
                            onClick = { viewModel.selectPythonProject(proj.id) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "FILE EXPLORER",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = AcademyColors.TextMuted
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    activeProject.files.forEach { file ->
                        val active = file.name == state.activeFileName
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) AcademyColors.NeonBlue.copy(alpha = 0.2f) else AcademyColors.BgEditor,
                            border = BorderStroke(1.dp, if (active) AcademyColors.NeonBlue else AcademyColors.BorderSubtle),
                            modifier = Modifier.clickable { viewModel.selectPythonFile(file.name) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = file.name,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = if (active) AcademyColors.TextPrimary else AcademyColors.TextSecondary
                                )
                                if (activeProject.files.size > 1) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Delete ${file.name}",
                                        tint = AcademyColors.TextMuted,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { viewModel.deletePythonFile(file.name) }
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademyColors.BgElevated,
                        border = BorderStroke(1.dp, AcademyColors.BorderSubtle),
                        modifier = Modifier.clickable { showNewFileDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add File", tint = AcademyColors.NeonBlue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("File", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = AcademyColors.NeonBlue)
                        }
                    }
                }
            }
        }

        // Action Toolbar + Syntax-Highlighted Code Editor
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.runIdeCode(runAsTestSuite = false) },
                    colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.Success),
                    modifier = Modifier.testTag("python_ide_run_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Run", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Run", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { viewModel.runIdeCode(runAsTestSuite = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.ElectricBlue),
                    modifier = Modifier.testTag("python_ide_test_button")
                ) {
                    Icon(Icons.Default.Science, contentDescription = "Test", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = viewModel::toggleIdeDebugMode,
                    border = BorderStroke(1.dp, if (state.ideDebugMode) AcademyColors.Warning else AcademyColors.BorderSubtle)
                ) {
                    Icon(Icons.Default.BugReport, contentDescription = "Debug", tint = if (state.ideDebugMode) AcademyColors.Warning else AcademyColors.TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (state.ideDebugMode) "Debug: ON" else "Debug", color = if (state.ideDebugMode) AcademyColors.Warning else AcademyColors.TextPrimary)
                }
                OutlinedButton(
                    onClick = viewModel::formatIdeCode,
                    border = BorderStroke(1.dp, AcademyColors.NeonPurple)
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = "Format", tint = AcademyColors.NeonPurple, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Format", color = AcademyColors.TextPrimary)
                }
                OutlinedButton(
                    onClick = viewModel::exportActivePythonProject,
                    border = BorderStroke(1.dp, AcademyColors.NeonBlue)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save & Export", tint = AcademyColors.NeonBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save & Export", color = AcademyColors.TextPrimary)
                }
            }

            state.ideExportStatus?.let { status ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = status,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = AcademyColors.Success
                )
            }

            Spacer(Modifier.height(10.dp))
            AcademyCodeEditor(
                code = state.ideCode,
                onCodeChange = viewModel::updateIdeCode,
                label = "${activeProject.name} / ${state.activeFileName}",
                testTag = "python_ide_editor",
                diagnostics = state.ideDiagnostics,
                completions = state.ideCompletions,
                onApplyCompletion = viewModel::applyIdeCompletion,
                onAutoIndent = viewModel::autoIndentIdeLine,
                minLines = 11
            )
        }

        // Output Console & Step Debugger Trace
        item {
            Academy3DCard(
                accentColor = when {
                    state.ideRunResult == null -> AcademyColors.BorderSubtle
                    state.ideRunResult.success -> AcademyColors.Success
                    else -> AcademyColors.Error
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Terminal, contentDescription = "Console", tint = AcademyColors.NeonBlue, modifier = Modifier.size(16.dp))
                        Text(
                            text = "OUTPUT CONSOLE & ISOLATED SANDBOX",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AcademyColors.NeonBlue
                        )
                    }
                    state.ideRunResult?.let { r ->
                        Text(
                            text = "${r.executionTimeMs}ms · ${r.memoryKb}KB · ${r.stepsExecuted} steps",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AcademyColors.TextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val runResult = state.ideRunResult
                if (runResult == null) {
                    Text(
                        text = "Press Run or Test to execute inside the isolated NEXORA Python sandbox (timeout 1500ms, memory & syscall guarded).",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = AcademyColors.TextMuted
                    )
                } else {
                    if (runResult.stdout.isNotBlank()) {
                        Text(
                            text = runResult.stdout,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = AcademyColors.Success
                        )
                    }
                    if (runResult.stderr.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = runResult.stderr,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = AcademyColors.Error
                        )
                    }
                    if (runResult.debugTrace.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "STEP DEBUGGER TRACE (${runResult.debugTrace.size} snapshots)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = AcademyColors.Warning
                        )
                        Spacer(Modifier.height(6.dp))
                        runResult.debugTrace.take(8).forEach { step ->
                            val vars = step.variablesSnapshot.entries.joinToString(", ") { "${it.key}=${it.value}" }
                            Text(
                                text = "L${step.lineNumber}: ${step.statement}" + if (vars.isNotBlank()) "  -> {$vars}" else "",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = AcademyColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Interactive Terminal / REPL
        item {
            Academy3DCard(accentColor = AcademyColors.NeonPurple) {
                Text(
                    text = "INTERACTIVE TERMINAL & PYTHON REPL",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademyColors.NeonPurple
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AcademyColors.BgEditor)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.ideTerminalHistory.takeLast(6).forEach { entry ->
                        Text(
                            text = entry,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = AcademyColors.TextPrimary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.ideTerminalInput,
                        onValueChange = viewModel::updateIdeTerminalInput,
                        placeholder = { Text(">>> sum([10, 20, 30]) or 'pip list'", color = AcademyColors.TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AcademyColors.NeonBlue,
                            unfocusedBorderColor = AcademyColors.BorderSubtle,
                            focusedTextColor = AcademyColors.TextPrimary,
                            unfocusedTextColor = AcademyColors.TextPrimary,
                            focusedContainerColor = AcademyColors.BgEditor,
                            unfocusedContainerColor = AcademyColors.BgEditor
                        ),
                        modifier = Modifier.weight(1f).testTag("python_ide_terminal_input")
                    )
                    IconButton(
                        onClick = viewModel::executeTerminalCommand,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AcademyColors.ElectricBlue)
                            .testTag("python_ide_terminal_run")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Execute terminal command", tint = AcademyColors.TextPrimary)
                    }
                }
            }
        }

        // Python Package Manager
        item {
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Inventory2, contentDescription = "Packages", tint = AcademyColors.NeonBlue, modifier = Modifier.size(16.dp))
                    Text(
                        text = "PYTHON PACKAGE MANAGER (SANDBOX SAFE)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AcademyColors.NeonBlue
                    )
                }
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CodeAcademySandboxEngine.SAFE_INSTALLABLE_PACKAGES.forEach { (pkg, desc) ->
                        val installed = pkg in activeProject.installedPackages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AcademyColors.BgEditor)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pkg, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                                Text(desc, fontFamily = InterFontFamily, fontSize = 11.sp, color = AcademyColors.TextSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            if (installed) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Installed", tint = AcademyColors.Success, modifier = Modifier.size(16.dp))
                                    Text("Installed", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = AcademyColors.Success)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { viewModel.installPythonPackage(pkg) },
                                    border = BorderStroke(1.dp, AcademyColors.NeonBlue),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = "Install $pkg", tint = AcademyColors.NeonBlue, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Install", fontSize = 11.sp, color = AcademyColors.NeonBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Embedded AI Code Assistant
        item {
            Academy3DCard(accentColor = AcademyColors.NeonPurple) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Psychology, contentDescription = "AI Code Assistant", tint = AcademyColors.NeonPurple, modifier = Modifier.size(18.dp))
                    Text(
                        text = "AI CODE ASSISTANT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AcademyColors.NeonPurple
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcademyNeonPill(
                        text = "Explain Every Line",
                        selected = false,
                        accent = AcademyColors.NeonBlue,
                        onClick = { viewModel.askIdeAiAssistant("Explain every line of this Python file in beginner-friendly language.") }
                    )
                    AcademyNeonPill(
                        text = "Find & Fix Errors",
                        selected = false,
                        accent = AcademyColors.Error,
                        onClick = { viewModel.askIdeAiAssistant("Find any bugs, syntax errors, or edge cases in this Python file and show the clean fix.") }
                    )
                    AcademyNeonPill(
                        text = "Optimize & Add Tests",
                        selected = false,
                        accent = AcademyColors.Success,
                        onClick = { viewModel.askIdeAiAssistant("Refactor this Python code for readability and add assertion unit tests.") }
                    )
                }
                if (state.ideAiAssistantLoading) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AcademyColors.NeonBlue, strokeWidth = 2.dp)
                        Text("Analyzing code with NEXORA AI...", fontFamily = InterFontFamily, fontSize = 12.sp, color = AcademyColors.TextSecondary)
                    }
                } else if (state.ideAiAssistantReply.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = state.ideAiAssistantReply,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = AcademyColors.TextPrimary
                    )
                }
            }
        }
    }
}
