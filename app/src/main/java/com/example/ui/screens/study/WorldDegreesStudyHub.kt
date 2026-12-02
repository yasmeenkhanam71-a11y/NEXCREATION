package com.example.ui.screens.study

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch

/**
 * World Degrees & Grade Lessons Hub for NEXORA AI by S.K AI TECH.
 * Features degree selectors from School (1-10) to PG and PhD,
 * with Grade-specific lessons and 6 distinct Sections/Options.
 */
@Composable
fun WorldDegreesStudyHub(
    aiRepository: AiRepository,
    onStartStudyWithPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val categories = remember {
        listOf(
            "Undergraduate (UG)",
            "Postgraduate (PG)",
            "School (1-10)",
            "Senior Secondary (11-12)",
            "Doctoral (PhD)",
            "Professional Certs"
        )
    }

    var selectedCategory by remember { mutableStateOf(categories[0]) }

    val degreesInCategory = remember(selectedCategory) {
        WorldDegreesCatalog.degrees.filter { it.category == selectedCategory }
    }

    var selectedDegree by remember(selectedCategory) {
        mutableStateOf(degreesInCategory.firstOrNull() ?: WorldDegreesCatalog.degrees[0])
    }

    var selectedLessonIndex by remember(selectedDegree) {
        mutableIntStateOf(0)
    }

    val activeLesson = remember(selectedDegree, selectedLessonIndex) {
        selectedDegree.lessons.getOrNull(selectedLessonIndex) ?: selectedDegree.lessons.firstOrNull()
    }

    // 6 Distinct Sections / Options
    val studySections = remember {
        listOf(
            Pair("Core Lessons & Syllabus", Icons.Default.MenuBook),
            Pair("AI Interactive Tutor", Icons.Default.AutoAwesome),
            Pair("Lecture Notes & Cheat Sheets", Icons.Default.Description),
            Pair("Practical & Labs", Icons.Default.Science),
            Pair("Exam Simulator & MCQs", Icons.Default.Quiz),
            Pair("Top YouTube Lectures", Icons.Default.OndemandVideo)
        )
    }

    var selectedSectionIndex by remember { mutableIntStateOf(0) }

    // AI Interactive Solver State
    var aiCustomQuestion by remember { mutableStateOf("") }
    var aiSolutionResult by remember { mutableStateOf("") }
    var isGeneratingSolution by remember { mutableStateOf(false) }

    fun solveWithAi(prompt: String) {
        isGeneratingSolution = true
        aiSolutionResult = ""
        scope.launch {
            val fullPrompt = """You are the World-Class Academic Professor and Dean for ${selectedDegree.name} (${selectedDegree.code}).
The student is studying the lesson: "${activeLesson?.title ?: selectedDegree.name}".
Specific Problem/Question:
$prompt

Deliver an authoritative, step-by-step master derivation and explanation including:
1. 🎯 Foundational Principles & Theorems
2. 📐 Step-by-Step Mathematical Derivation or Clinical/Engineering Protocol
3. 💡 Intuitive Analogy (ELI5 Feynman Style)
4. ⚠️ High-Yield Exam Traps & Common Misconceptions
5. 📝 Verification / Check Step"""

            val res = aiRepository.generateTextOnce(
                prompt = fullPrompt,
                systemInstruction = "You are NEXORA AI Global Degree Tutor by S.K AI TECH. Deliver rigorous, inspiring pedagogical explanations."
            )
            isGeneratingSolution = false
            if (res.isSuccess) {
                aiSolutionResult = res.getOrNull() ?: ""
            } else {
                aiSolutionResult = "Error generating solution: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Degree Category Selector
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = if (isSelected) PrimaryIndigo else Color(0xFF131826),
                        labelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Degree Horizontal Selector
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(degreesInCategory) { deg ->
                val isSelected = selectedDegree.id == deg.id
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) deg.color.copy(alpha = 0.22f) else Color(0xFF111827),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) deg.color else Color(0xFF1F2937)
                    ),
                    modifier = Modifier.clickable {
                        selectedDegree = deg
                        selectedLessonIndex = 0
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(deg.iconEmoji, fontSize = 16.sp)
                        Column {
                            Text(
                                text = deg.code,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) deg.color else Color.White
                            )
                            Text(
                                text = deg.field,
                                fontSize = 9.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Selected Degree Summary Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(selectedDegree.iconEmoji, fontSize = 22.sp)
                        Column {
                            Text(
                                text = selectedDegree.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${selectedDegree.category} • ${selectedDegree.lessons.size} Lessons available",
                                fontSize = 10.5.sp,
                                color = SecondaryCyan
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = selectedDegree.color.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = selectedDegree.code,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = selectedDegree.color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedDegree.description,
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Particular Grade Lessons Horizontal Carousel
        Text(
            text = "📚 Lessons of ${selectedDegree.code}:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(selectedDegree.lessons.indices.toList()) { idx ->
                val lesson = selectedDegree.lessons[idx]
                val isSelected = selectedLessonIndex == idx
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) Color(0xFF1E1B4B) else Color(0xFF111827),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) Color(0xFF818CF8) else Color(0xFF1F2937)
                    ),
                    modifier = Modifier.clickable { selectedLessonIndex = idx }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Ch ${idx + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) FuturisticGoldLight else Color.Gray)
                            Text("•", fontSize = 10.sp, color = Color.Gray)
                            Text("${lesson.estimatedMinutes}m", fontSize = 9.sp, color = Color.LightGray)
                        }
                        Text(
                            text = lesson.title.split(":").firstOrNull() ?: lesson.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else Color.LightGray,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 6 DIFFERENT SECTIONS / OPTIONS TAB ROW
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedSectionIndex,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                edgePadding = 8.dp
            ) {
                studySections.forEachIndexed { sIdx, (title, icon) ->
                    Tab(
                        selected = selectedSectionIndex == sIdx,
                        onClick = { selectedSectionIndex = sIdx },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (selectedSectionIndex == sIdx) SecondaryCyan else Color.Gray)
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedSectionIndex == sIdx) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedSectionIndex == sIdx) Color.White else Color.Gray
                                )
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ACTIVE SECTION CONTENT DISPLAY
        if (activeLesson != null) {
            when (selectedSectionIndex) {
                // Section 0: Core Lessons & Syllabus
                0 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = activeLesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Subject: ${activeLesson.subject} • ${activeLesson.estimatedMinutes} Mins Comprehensive Mastery",
                                fontSize = 11.sp,
                                color = SecondaryCyan
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Key Syllabus Concepts:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = FuturisticGoldLight)
                            activeLesson.keyConcepts.forEach { concept ->
                                Row(
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("•", color = FuturisticGoldPrimary, fontWeight = FontWeight.Bold)
                                    Text(concept, fontSize = 11.sp, color = Color(0xFFE2E8F0))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Core Lecture Summary:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = FuturisticGoldLight)
                            Text(
                                text = activeLesson.summaryNotes,
                                fontSize = 11.sp,
                                color = Color(0xFFCBD5E1),
                                lineHeight = 17.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF090D16), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF1E1B4B),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4338CA))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("💡", fontSize = 14.sp)
                                    Text(
                                        text = "Formula / High-Yield Rule: ${activeLesson.formulaOrTakeaway}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFA5B4FC)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 1: AI Interactive Tutor
                1 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "AI Smart Tutor for ${selectedDegree.code}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "Ask any doubt or request a complete derivation for \"${activeLesson.title}\"",
                                fontSize = 10.5.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = aiCustomQuestion,
                                onValueChange = { aiCustomQuestion = it },
                                placeholder = { Text("e.g. Derive the step-by-step formula or explain with an analogy...", fontSize = 11.sp, color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SecondaryCyan,
                                    unfocusedBorderColor = Color(0xFF374151),
                                    focusedContainerColor = Color(0xFF090D16),
                                    unfocusedContainerColor = Color(0xFF090D16),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val q = aiCustomQuestion.ifBlank { "Explain ${activeLesson.title} with step-by-step derivation and real-world examples." }
                                        solveWithAi(q)
                                    },
                                    enabled = !isGeneratingSolution,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    if (isGeneratingSolution) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Solve with NEXORA AI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = {
                                        onStartStudyWithPrompt("Let's study ${selectedDegree.code}: ${activeLesson.title}. Please test my understanding.")
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Open in Chat Mode", fontSize = 11.sp, color = SecondaryCyan)
                                }
                            }

                            if (aiSolutionResult.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = aiSolutionResult,
                                    fontSize = 11.sp,
                                    color = Color(0xFFE2E8F0),
                                    lineHeight = 17.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF060910), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // Section 2: Lecture Notes & Cheat Sheets
                2 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("High-Yield Formula & Rule Sheet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FuturisticGoldLight)
                                IconButton(onClick = {
                                    clipboardManager.setText(AnnotatedString("${activeLesson.title}\n${activeLesson.formulaOrTakeaway}\n${activeLesson.summaryNotes}"))
                                    Toast.makeText(context, "Copied notes to clipboard", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF1E1B4B),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4338CA))
                            ) {
                                Text(
                                    text = activeLesson.formulaOrTakeaway,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = Color(0xFFE0E7FF),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Rapid Flashcard Points:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            activeLesson.keyConcepts.forEachIndexed { i, c ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                                ) {
                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("#${i+1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(c, fontSize = 11.sp, color = Color.LightGray)
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 3: Practical & Labs
                3 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Practical Laboratory / Case Study Protocol", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Hands-on verification of ${activeLesson.title}:",
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "1. Experimental Objective: Measure and validate theoretical equations against observed baseline.\n2. Required Apparatus / Environment: Standard precision instruments / Python 3.12 sandbox.\n3. Observation Matrix: Record values across varying input parameters.\n4. Error Analysis: Account for experimental uncertainty and systematic drift.",
                                fontSize = 11.sp,
                                color = Color(0xFFCBD5E1),
                                lineHeight = 18.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF090D16), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            )
                        }
                    }
                }

                // Section 4: Exam Simulator & MCQs
                4 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("High-Yield Exam Practice Questions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FuturisticGoldLight)
                            Spacer(modifier = Modifier.height(6.dp))
                            activeLesson.practiceQuestions.forEachIndexed { index, q ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Q${index + 1}: $q", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = { solveWithAi("Solve this exam question step-by-step: $q") },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF312E81)),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFFA5B4FC))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Show Step-by-Step Solution", fontSize = 10.sp, color = Color(0xFFA5B4FC))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 5: Top YouTube Lectures (English, Kannada, Hindi, All Languages)
                5 -> {
                    YouTubeLecturesStudio(
                        aiRepository = aiRepository,
                        currentDegreeCode = selectedDegree.code,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
