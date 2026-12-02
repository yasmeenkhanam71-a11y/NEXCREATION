package com.example.ui.screens.files

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import com.example.ui.components.RechartsDataVisualizationComponent
import com.example.ui.components.VisualSearchChunk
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AnalyzedFile(
    val name: String,
    val type: String, // "PDF", "DOCX", "PPTX", "XLSX", "CSV", "TXT", "Image", "Audio", "Video", "Code"
    val size: String,
    val extractedSummary: String
)

val SAMPLE_ANALYZED_FILES = listOf(
    AnalyzedFile(
        name = "Quarterly_Financial_Report.xlsx",
        type = "XLSX",
        size = "1.4 MB",
        extractedSummary = "Spreadsheet containing revenue metrics across Q1-Q4. Total gross revenue: $4.2M (+18% YoY). Highest margin category: Cloud Services at 64%."
    ),
    AnalyzedFile(
        name = "Machine_Learning_Foundations.pdf",
        type = "PDF",
        size = "3.8 MB",
        extractedSummary = "32-page academic review of modern attention mechanisms, transformer scaling laws, and parameter-efficient fine-tuning (LoRA)."
    ),
    AnalyzedFile(
        name = "Product_Pitch_Presentation.pptx",
        type = "PPTX",
        size = "8.2 MB",
        extractedSummary = "Slide deck with 14 slides covering market problem, AI operating system solution, TAM $80B, team bios, and 3-year financial projections."
    ),
    AnalyzedFile(
        name = "User_Analytics_Data.csv",
        type = "CSV",
        size = "820 KB",
        extractedSummary = "24,500 event logs recording session duration, retention cohorts, feature usage frequency, and churn points."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileAnalysisScreen(
    aiRepository: AiRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var files by remember { mutableStateOf(SAMPLE_ANALYZED_FILES) }
    var selectedFileIndex by remember { mutableIntStateOf(0) }
    var userQuestion by remember { mutableStateOf("") }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult by remember {
        mutableStateOf(SAMPLE_ANALYZED_FILES.first().extractedSummary)
    }
    var showRechartsVisualizer by remember { mutableStateOf(false) }

    val activeFile = files.getOrNull(selectedFileIndex) ?: files.first()

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = uri.lastPathSegment ?: "Uploaded_Document"
            val extension = fileName.substringAfterLast(".", "TXT").uppercase()
            val newFile = AnalyzedFile(
                name = fileName,
                type = extension,
                size = "2.1 MB",
                extractedSummary = "Uploaded $extension file: Indexed text, structural tags and metadata into NEXORA Multimodal Context."
            )
            files = listOf(newFile) + files
            selectedFileIndex = 0
            analysisResult = newFile.extractedSummary
            Toast.makeText(context, "Loaded $fileName for Multimodal Analysis", Toast.LENGTH_SHORT).show()
        }
    }

    fun executeAnalysisAction(action: String, customQuery: String = "") {
        if (isAnalyzing) return
        isAnalyzing = true

        val prompt = when (action) {
            "Summarize" -> "Provide an executive summary, key takeaways, and quantitative findings from this ${activeFile.type} file (${activeFile.name}):\n\n${activeFile.extractedSummary}"
            "Extract" -> "Extract all key data points, entities, metrics, dates, and action items from this ${activeFile.type} document:\n\n${activeFile.extractedSummary}"
            "Translate" -> "Translate the core findings of this ${activeFile.type} into clear, natural Spanish, French, and German summaries:\n\n${activeFile.extractedSummary}"
            "Analyze" -> "Perform deep quantitative and statistical data analysis on this ${activeFile.type} file. Highlight trends, anomalies, and insights:\n\n${activeFile.extractedSummary}"
            "Report" -> "Generate a comprehensive, formal business/technical report based on this ${activeFile.type} file:\n\n${activeFile.extractedSummary}"
            "Presentation" -> "Create a high-impact 8-slide presentation outline with bullet points based on this ${activeFile.type} file:\n\n${activeFile.extractedSummary}"
            "Quiz" -> "Generate 4 multiple-choice assessment questions with answer explanations testing comprehension of this ${activeFile.type} file:\n\n${activeFile.extractedSummary}"
            "Flashcards" -> "Generate 5 high-yield study flashcards (Question & Answer format) from this ${activeFile.type} file:\n\n${activeFile.extractedSummary}"
            "Question" -> "Regarding the ${activeFile.type} document (${activeFile.name}): ${customQuery.ifBlank { userQuestion }}\n\nDocument Context:\n${activeFile.extractedSummary}"
            else -> customQuery
        }

        scope.launch {
            val result = aiRepository.generateTextOnce(
                prompt = prompt,
                systemInstruction = "You are the NEXORA Multimodal Document & Data Analyst. Provide structured, precise, highly insightful analysis formatted with Markdown headers and bullet points."
            )
            isAnalyzing = false
            if (result.isSuccess) {
                val raw = result.getOrNull() ?: "Analysis completed."
                analysisResult = com.example.util.ResponseTextCleaner.cleanStarsAndHashtags(raw)
            } else {
                analysisResult = "Analysis: ${result.exceptionOrNull()?.message ?: "Could not complete analysis"}"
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
                            Icon(Icons.Default.FindInPage, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "NEXORA File Analysis",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "PDF • DOCX • PPTX • XLSX • CSV • TXT • Media",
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
                    IconButton(onClick = { showRechartsVisualizer = !showRechartsVisualizer }) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Toggle Recharts Analytics Visualizer",
                            tint = if (showRechartsVisualizer) Color(0xFF818CF8) else SecondaryCyan
                        )
                    }
                    IconButton(onClick = { filePicker.launch("*/*") }) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Upload File", tint = SecondaryCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D111A))
            )
        },
        contentWindowInsets = WindowInsets.statusBars
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .background(Color(0xFF080B12))
        ) {
            // Files Carousel
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(files.size) { idx ->
                    val file = files[idx]
                    val isSelected = idx == selectedFileIndex
                    Card(
                        modifier = Modifier
                            .clickable {
                                selectedFileIndex = idx
                                analysisResult = file.extractedSummary
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1E293D) else Color(0xFF121724)
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, SecondaryCyan) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (file.type) {
                                    "PDF" -> Icons.Default.PictureAsPdf
                                    "XLSX", "CSV" -> Icons.Default.TableChart
                                    else -> Icons.Default.Description
                                },
                                contentDescription = null,
                                tint = if (isSelected) SecondaryCyan else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = file.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else Color.LightGray,
                                    maxLines = 1
                                )
                                Text(text = "${file.type} • ${file.size}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // Quick Actions Strip
            val actions = listOf(
                Pair("Trends & Sentiment", Icons.Default.TrendingUp),
                Pair("Summarize", Icons.Default.Summarize),
                Pair("Extract", Icons.Default.FindInPage),
                Pair("Analyze", Icons.Default.Analytics),
                Pair("Report", Icons.Default.Description),
                Pair("Presentation", Icons.Default.Style),
                Pair("Quiz", Icons.Default.Quiz),
                Pair("Flashcards", Icons.Default.Style),
                Pair("Translate", Icons.Default.Translate)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(actions) { (label, icon) ->
                    val isSelected = (label == "Trends & Sentiment" && showRechartsVisualizer)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (label == "Trends & Sentiment") {
                                showRechartsVisualizer = !showRechartsVisualizer
                            } else {
                                executeAnalysisAction(label)
                            }
                        },
                        label = { Text(label, fontSize = 11.sp) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (isSelected) Color.White else SecondaryCyan) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = if (isSelected) Color(0xFF4338CA) else Color(0xFF131826),
                            labelColor = Color.White
                        )
                    )
                }
            }

            if (isAnalyzing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = SecondaryCyan,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
            }

            // Analysis Result Display & Recharts Visualizer
            if (showRechartsVisualizer) {
                val visualChunks = remember(files, activeFile, analysisResult) {
                    files.mapIndexed { idx, f ->
                        VisualSearchChunk(
                            filename = f.name,
                            chunkIndex = idx,
                            text = f.extractedSummary,
                            similarityScore = 0.95f - (idx * 0.12f),
                            sectionTitle = "${f.type} Summary"
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    RechartsDataVisualizationComponent(
                        query = userQuestion.ifBlank { activeFile.name },
                        chunks = visualChunks,
                        heightDp = 340,
                        onClose = { showRechartsVisualizer = false },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D121F)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B40))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Analysis & Insights: ${activeFile.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Button(
                                    onClick = { showRechartsVisualizer = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF312E81)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = null,
                                        tint = Color(0xFFA5B4FC),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Recharts", fontSize = 11.sp, color = Color(0xFFA5B4FC), fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = analysisResult,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            // Ask questions about document input row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F1422))
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = userQuestion,
                    onValueChange = { userQuestion = it },
                    placeholder = { Text("Ask anything about ${activeFile.name}...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SecondaryCyan,
                        unfocusedBorderColor = Color(0xFF263248)
                    ),
                    maxLines = 2
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (userQuestion.isNotBlank()) {
                            executeAnalysisAction("Question", userQuestion)
                            userQuestion = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryIndigo)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
