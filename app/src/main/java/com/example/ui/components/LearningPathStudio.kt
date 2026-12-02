package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LearningMilestone
import com.example.data.model.LearningPath
import com.example.data.model.LearningTask
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningPathStudio(
    learningPaths: List<LearningPath>,
    activePath: LearningPath?,
    isGenerating: Boolean,
    defaultSubject: String,
    onGeneratePath: (subject: String, topic: String, level: String, goal: String) -> Unit,
    onToggleTask: (pathId: Long, milestoneId: String, taskId: String, isCompleted: Boolean) -> Unit,
    onSelectPath: (LearningPath) -> Unit,
    onDeletePath: (Long) -> Unit,
    onLaunchStudyForTask: (taskTitle: String, subject: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputTopic by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("High School (AP/IB)") }
    var customGoal by remember { mutableStateOf("") }
    var showGenerateForm by remember { mutableStateOf(learningPaths.isEmpty()) }

    val popularTopicSuggestions = remember(defaultSubject) {
        when (defaultSubject) {
            "Mathematics" -> listOf("Calculus & Derivatives", "Linear Algebra & Matrices", "Trigonometric Proofs", "Probability & Statistics")
            "Science & Physics" -> listOf("Newtonian Mechanics", "Quantum Physics Basics", "Thermodynamics & Heat", "Electromagnetism")
            "Chemistry" -> listOf("Organic Reaction Mechanisms", "Stoichiometry & Moles", "Chemical Bonding", "Periodic Trends")
            "Biology" -> listOf("DNA Replication & Genetics", "Cellular Respiration", "Human Anatomy Systems", "Ecology & Evolution")
            "Computer Science" -> listOf("Data Structures (Trees/Graphs)", "Algorithms & Big-O", "Kotlin & Jetpack Compose", "System Design")
            "Kannada" -> listOf("ಕನ್ನಡ ವ್ಯಾಕರಣ (ಸಂಧಿ & ಸಮಾಸ)", "ಕವಿ ಪರಿಚಯ ಮತ್ತು ಕೃತಿಗಳು", "ಗಾದೆಗಳ ವಿಸ್ತರಣೆ", "ಪ್ರಬಂಧ ರಚನೆ")
            "Hindi" -> listOf("हिंदी व्याकरण (समास एवं संधि)", "कबीर व तुलसी के दोहे", "रस, छंद एवं अलंकार", "निबंध लेखन")
            "Arabic" -> listOf("قواعد النحو والإعراب", "علم الصرف والميزان", "البلاغة والتشبيه", "تحليل النصوص")
            else -> listOf("Foundations & Key Concepts", "Step-by-Step Problem Solving", "Advanced Mastery & Exam Strategy")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("learning_path_studio_container"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner with A.Y.S AI TEAM Badge
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(FuturisticGoldPrimary, SecondaryCyan)))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(FuturisticGoldPrimary, FuturisticGoldDark))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Route,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Step-by-Step Learning Roadmaps",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Milestones • Dynamic Progress Tracking",
                                fontSize = 11.5.sp,
                                color = Color.LightGray
                            )
                        }
                    }

                    // A.Y.S AI TEAM Brand Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FuturisticGoldPrimary.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = FuturisticGoldPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "A.Y.S AI TEAM",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = FuturisticGoldLight,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Break down complex subjects into bite-sized milestones, actionable derivations, and mastery checks that update dynamically as you complete each task.",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle Generator Form Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showGenerateForm = !showGenerateForm },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showGenerateForm) Color(0xFF2A3144) else FuturisticGoldPrimary,
                            contentColor = if (showGenerateForm) Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("toggle_generate_roadmap_button")
                    ) {
                        Icon(
                            imageVector = if (showGenerateForm) Icons.Default.ExpandLess else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showGenerateForm) "Hide Roadmap Creator" else "+ Generate New Roadmap",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }

        // Generator Input Form
        AnimatedVisibility(
            visible = showGenerateForm,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("learning_path_form_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131826)),
                border = BorderStroke(1.dp, FuturisticCyanAccent.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customize Your Learning Journey",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = FuturisticCyanAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Target Subject: $defaultSubject",
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Topic Input
                    OutlinedTextField(
                        value = inputTopic,
                        onValueChange = { inputTopic = it },
                        label = { Text("What concept or topic do you want to master?") },
                        placeholder = { Text("e.g. Calculus Derivatives, Organic Mechanisms, Tree Algorithms...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("learning_path_topic_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FuturisticGoldPrimary,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedLabelColor = FuturisticGoldPrimary
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Topic Suggestions Chips
                    Text(
                        text = "High-Yield Suggestions for $defaultSubject:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        popularTopicSuggestions.forEach { topicSuggestion ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (inputTopic == topicSuggestion) FuturisticGoldPrimary.copy(alpha = 0.25f) else Color(0xFF1E2333),
                                border = BorderStroke(
                                    1.dp,
                                    if (inputTopic == topicSuggestion) FuturisticGoldPrimary else Color.DarkGray.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.clickable { inputTopic = topicSuggestion }
                            ) {
                                Text(
                                    text = topicSuggestion,
                                    fontSize = 11.sp,
                                    color = if (inputTopic == topicSuggestion) FuturisticGoldPrimary else Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Academic Level Selector Chips
                    Text(
                        text = "Target Academic Rigor:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val levels = listOf(
                        "Middle School",
                        "High School (AP/IB)",
                        "University / College",
                        "Competitive (JEE/SAT)"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        levels.forEach { lvl ->
                            val isSelected = selectedLevel == lvl
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) SecondaryCyan.copy(alpha = 0.25f) else Color(0xFF1E2333),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) SecondaryCyan else Color.Transparent
                                ),
                                modifier = Modifier.clickable { selectedLevel = lvl }
                            ) {
                                Text(
                                    text = lvl,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) SecondaryCyan else Color.LightGray,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Optional Custom Goal
                    OutlinedTextField(
                        value = customGoal,
                        onValueChange = { customGoal = it },
                        label = { Text("Specific Focus / Goal (Optional)") },
                        placeholder = { Text("e.g. Master proof derivations and exam trap choices") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FuturisticCyanAccent,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedLabelColor = FuturisticCyanAccent
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Submit Generation Button
                    Button(
                        onClick = {
                            val topicToUse = inputTopic.ifBlank { "Core Foundations of $defaultSubject" }
                            onGeneratePath(defaultSubject, topicToUse, selectedLevel, customGoal)
                            showGenerateForm = false
                        },
                        enabled = !isGenerating,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticGoldPrimary,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_generate_learning_path_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("A.Y.S AI Architect Designing Roadmap...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Step-by-Step Roadmap", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }
                }
            }
        }

        // List of Existing Saved Roadmaps
        if (learningPaths.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Your Saved Roadmaps (${learningPaths.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    learningPaths.forEach { path ->
                        val isSelected = activePath?.localId == path.localId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) FuturisticGoldPrimary.copy(alpha = 0.22f) else DarkSurface,
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) FuturisticGoldPrimary else Color.DarkGray.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .clickable { onSelectPath(path) }
                                .testTag("roadmap_chip_${path.localId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (path.isCompleted) Icons.Default.CheckCircle else Icons.Default.Timeline,
                                    contentDescription = null,
                                    tint = if (path.isCompleted) Color(0xFF10B981) else FuturisticGoldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = path.topic.take(22) + if (path.topic.length > 22) "..." else "",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = if (isSelected) FuturisticGoldLight else Color.White
                                    )
                                    Text(
                                        text = "${path.progressPercentage}% completed • ${path.completedTasks}/${path.totalTasks} tasks",
                                        fontSize = 10.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Roadmap Milestones & Tasks Interactive Tree
        if (activePath != null) {
            ActiveLearningPathCard(
                path = activePath,
                onToggleTask = onToggleTask,
                onDeletePath = onDeletePath,
                onLaunchStudyForTask = onLaunchStudyForTask
            )
        } else if (learningPaths.isEmpty() && !showGenerateForm) {
            // Empty State
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = FuturisticGoldPrimary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No Active Roadmap Yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Click 'Generate New Roadmap' above to let A.Y.S AI TEAM build a step-by-step curriculum for any subject.",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveLearningPathCard(
    path: LearningPath,
    onToggleTask: (pathId: Long, milestoneId: String, taskId: String, isCompleted: Boolean) -> Unit,
    onDeletePath: (Long) -> Unit,
    onLaunchStudyForTask: (taskTitle: String, subject: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedMilestoneIds by remember {
        mutableStateOf(path.milestones.map { it.id }.toSet())
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_learning_path_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(
            1.5.dp,
            if (path.isCompleted) Color(0xFF10B981).copy(alpha = 0.7f) else FuturisticGoldPrimary.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Path Header with Title, Level, and Delete Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FuturisticGoldPrimary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = path.subject.uppercase(),
                                color = FuturisticGoldPrimary,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SecondaryCyan.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = path.targetLevel,
                                color = SecondaryCyan,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = path.topic,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color.White
                    )

                    if (path.summary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = path.summary,
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            lineHeight = 16.sp
                        )
                    }
                }

                IconButton(
                    onClick = { onDeletePath(path.localId) },
                    modifier = Modifier.testTag("delete_roadmap_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Roadmap",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Bar & Dynamic Percentage
            val animatedProgress by animateFloatAsState(
                targetValue = (path.progressPercentage / 100f).coerceIn(0f, 1f),
                animationSpec = tween(500),
                label = "roadmap_progress"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF151A29))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (path.isCompleted) Icons.Default.EmojiEvents else Icons.Default.Timeline,
                            contentDescription = null,
                            tint = if (path.isCompleted) Color(0xFF10B981) else FuturisticGoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (path.isCompleted) "🎉 Complete Mastery Achieved!" else "Roadmap Progress",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (path.isCompleted) Color(0xFF10B981) else Color.White
                        )
                    }

                    Text(
                        text = "${path.completedTasks}/${path.totalTasks} Tasks (${path.progressPercentage}%)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (path.isCompleted) Color(0xFF10B981) else FuturisticGoldPrimary,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (path.isCompleted) Color(0xFF10B981) else FuturisticGoldPrimary,
                    trackColor = Color(0xFF262D42),
                    strokeCap = StrokeCap.Round
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Milestones Timeline List
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                path.milestones.forEachIndexed { index, milestone ->
                    val isExpanded = expandedMilestoneIds.contains(milestone.id)
                    val isUnlocked = milestone.isUnlocked || index == 0
                    val isCompleted = milestone.isCompleted

                    MilestoneNodeCard(
                        milestone = milestone,
                        milestoneIndex = index + 1,
                        isUnlocked = isUnlocked,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedMilestoneIds = if (isExpanded) {
                                expandedMilestoneIds - milestone.id
                            } else {
                                expandedMilestoneIds + milestone.id
                            }
                        },
                        onToggleTask = { taskId, done ->
                            onToggleTask(path.localId, milestone.id, taskId, done)
                        },
                        onLaunchStudy = { taskTitle ->
                            onLaunchStudyForTask(taskTitle, path.subject)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MilestoneNodeCard(
    milestone: LearningMilestone,
    milestoneIndex: Int,
    isUnlocked: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleTask: (taskId: String, isCompleted: Boolean) -> Unit,
    onLaunchStudy: (taskTitle: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val nodeColor by animateColorAsState(
        targetValue = when {
            milestone.isCompleted -> Color(0xFF10B981)
            isUnlocked -> FuturisticGoldPrimary
            else -> Color.DarkGray
        },
        label = "nodeColor"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF101524),
        border = BorderStroke(1.dp, nodeColor.copy(alpha = if (isUnlocked) 0.5f else 0.2f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("milestone_card_${milestone.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Milestone Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (milestone.isCompleted) Color(0xFF10B981)
                                else if (isUnlocked) FuturisticGoldPrimary
                                else Color.DarkGray
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (milestone.isCompleted) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        } else if (!isUnlocked) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = "$milestoneIndex",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Color.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = milestone.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = if (isUnlocked) Color.White else Color.Gray
                            )
                        }
                        Text(
                            text = "${milestone.tasks.count { it.isCompleted }}/${milestone.tasks.size} tasks done" +
                                    if (milestone.isCompleted) " • Completed ✨" else if (!isUnlocked) " • Locked" else "",
                            fontSize = 11.sp,
                            color = if (milestone.isCompleted) Color(0xFF10B981) else Color.LightGray
                        )
                    }
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Color.LightGray
                    )
                }
            }

            if (milestone.description.isNotBlank() && isExpanded) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = milestone.description,
                    fontSize = 11.5.sp,
                    color = Color.LightGray,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(start = 42.dp)
                )
            }

            // Tasks List
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    milestone.tasks.forEach { task ->
                        TaskItemRow(
                            task = task,
                            isMilestoneUnlocked = isUnlocked,
                            onToggleDone = { done -> onToggleTask(task.id, done) },
                            onLaunchStudy = { onLaunchStudy(task.title) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskItemRow(
    task: LearningTask,
    isMilestoneUnlocked: Boolean,
    onToggleDone: (Boolean) -> Unit,
    onLaunchStudy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (task.isCompleted) Color(0xFF162326) else Color(0xFF171C2B),
        border = BorderStroke(
            1.dp,
            if (task.isCompleted) Color(0xFF10B981).copy(alpha = 0.4f) else Color.DarkGray.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Task Completion Checkbox
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleDone(it) },
                enabled = isMilestoneUnlocked,
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF10B981),
                    checkmarkColor = Color.Black,
                    uncheckedColor = Color.LightGray
                ),
                modifier = Modifier
                    .size(24.dp)
                    .testTag("checkbox_${task.id}")
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Task Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Action Type Badge (READ / SOLVE / PRACTICE / QUIZ)
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = when (task.actionType) {
                            "SOLVE" -> FuturisticGoldPrimary.copy(alpha = 0.2f)
                            "QUIZ" -> SecondaryCyan.copy(alpha = 0.2f)
                            "PRACTICE" -> Color(0xFFEC4899).copy(alpha = 0.2f)
                            else -> Color(0xFF6366F1).copy(alpha = 0.2f)
                        }
                    ) {
                        Text(
                            text = task.actionType,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                            color = when (task.actionType) {
                                "SOLVE" -> FuturisticGoldPrimary
                                "QUIZ" -> SecondaryCyan
                                "PRACTICE" -> Color(0xFFEC4899)
                                else -> Color(0xFF818CF8)
                            },
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = task.title,
                        fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (task.isCompleted) Color.Gray else Color.White,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                }

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        lineHeight = 14.sp
                    )
                }

                if (task.keyConcepts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        task.keyConcepts.forEach { concept ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF232A3D)
                            ) {
                                Text(
                                    text = concept,
                                    fontSize = 9.sp,
                                    color = Color.LightGray,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Time & Practice Bridge Action
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${task.estimatedMinutes}m",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FuturisticGoldPrimary.copy(alpha = 0.15f),
                    modifier = Modifier.clickable { onLaunchStudy() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Solve",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = FuturisticGoldPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = FuturisticGoldPrimary,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}
