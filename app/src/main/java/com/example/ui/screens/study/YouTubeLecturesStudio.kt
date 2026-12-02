package com.example.ui.screens.study

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
 * Data Model for a Top YouTube Educational / Lecture Video
 */
data class YouTubeLecture(
    val id: String,
    val title: String,
    val channel: String,
    val language: String,
    val languageNative: String,
    val views: String,
    val duration: String,
    val category: String,
    val degreeOrGrade: String,
    val youtubeUrl: String,
    val description: String,
    val isVerified: Boolean = true
)

/**
 * Curated Top YouTube Lectures & Educational Videos across English, Kannada, Hindi, and All Languages
 */
object YouTubeLecturesCatalog {

    val languages = listOf(
        Pair("ALL", "🌐 All Languages"),
        Pair("EN", "🇬🇧 English"),
        Pair("KN", "🇮🇳 ಕನ್ನಡ (Kannada)"),
        Pair("HI", "🇮🇳 हिंदी (Hindi)"),
        Pair("TA", "🇮🇳 தமிழ் (Tamil)"),
        Pair("TE", "🇮🇳 తెలుగు (Telugu)"),
        Pair("ML", "🇮🇳 മലയാളം (Malayalam)"),
        Pair("MR", "🇮🇳 मराठी (Marathi)"),
        Pair("BN", "🇮🇳 বাংলা (Bengali)"),
        Pair("UR", "🇵🇰 اردو (Urdu)"),
        Pair("ES", "🇪🇸 Español (Spanish)"),
        Pair("FR", "🇫🇷 Français (French)"),
        Pair("DE", "🇩🇪 Deutsch (German)"),
        Pair("AR", "🇸🇦 العربية (Arabic)")
    )

    val lectures = listOf(
        // ================= KANNADA (ಕನ್ನಡ) =================
        YouTubeLecture(
            id = "kn_btech_os",
            title = "Operating Systems Full Course in Kannada - ಪ್ರಕ್ರಿಯೆ & ಮೆಮೊರಿ ನಿರ್ವಹಣೆ",
            channel = "Kannada Tech & Engineering Tutorials",
            language = "KN",
            languageNative = "ಕನ್ನಡ",
            views = "450K views",
            duration = "1:24:10",
            category = "Computer Science",
            degreeOrGrade = "B.Tech CSE / BCA",
            youtubeUrl = "https://www.youtube.com/results?search_query=operating+systems+full+course+kannada",
            description = "Complete B.Tech Operating Systems syllabus in Kannada: Process scheduling, Deadlocks, Semaphores, and Paging explained clearly with real-life examples."
        ),
        YouTubeLecture(
            id = "kn_sslc_math",
            title = "SSLC 10th Maths Full Syllabus Revision in Kannada - ಗಣಿತ ಪರೀಕ್ಷಾ ತಯಾರಿ",
            channel = "Karnataka Education Board Master",
            language = "KN",
            languageNative = "ಕನ್ನಡ",
            views = "1.2M views",
            duration = "2:15:45",
            category = "Mathematics",
            degreeOrGrade = "Grade 10 / SSLC",
            youtubeUrl = "https://www.youtube.com/results?search_query=sslc+maths+revision+kannada",
            description = "High-yield formulas, quadratic equations, arithmetic progression, and geometry theorems explained in pure Kannada for top SSLC board scores."
        ),
        YouTubeLecture(
            id = "kn_puc_physics",
            title = "2nd PUC Physics - Ray Optics & Electromagnetism in Kannada",
            channel = "PUC Science Kannada Academy",
            language = "KN",
            languageNative = "ಕನ್ನಡ",
            views = "680K views",
            duration = "1:42:00",
            category = "Physics",
            degreeOrGrade = "Grade 12 Science / 2nd PUC",
            youtubeUrl = "https://www.youtube.com/results?search_query=2nd+puc+physics+kannada",
            description = "Step-by-step derivations of Snell's Law, lens maker formula, and Faraday's laws in Kannada with solved Karnataka board numericals."
        ),
        YouTubeLecture(
            id = "kn_py_prog",
            title = "Python Programming Complete Tutorial in Kannada - ಪೈಥಾನ್ ಕಲಿಯಿರಿ",
            channel = "Kannada Coding Hub",
            language = "KN",
            languageNative = "ಕನ್ನಡ",
            views = "890K views",
            duration = "3:10:20",
            category = "Programming & AI",
            degreeOrGrade = "All Degrees / BCA / B.Tech",
            youtubeUrl = "https://www.youtube.com/results?search_query=python+programming+kannada+full+course",
            description = "Learn Python programming from variables, loops, functions to Object Oriented Programming in Kannada with hands-on examples."
        ),

        // ================= HINDI (हिंदी) =================
        YouTubeLecture(
            id = "hi_dsa_full",
            title = "Data Structures & Algorithms in Hindi - Complete Placement Roadmap",
            channel = "Apna College & CodeWithHarry",
            language = "HI",
            languageNative = "हिंदी",
            views = "4.8M views",
            duration = "8:35:12",
            category = "Computer Science",
            degreeOrGrade = "B.Tech CSE / MCA / BCA",
            youtubeUrl = "https://www.youtube.com/results?search_query=dsa+in+hindi+full+course",
            description = "Master arrays, linked lists, trees, dynamic programming, and graph algorithms in Hindi with coding interview problems."
        ),
        YouTubeLecture(
            id = "hi_class10_science",
            title = "Class 10th Science Full One-Shot Revision in Hindi - भौतिक, रसायन, जीव विज्ञान",
            channel = "Physics Wallah - Alakh Pandey",
            language = "HI",
            languageNative = "हिंदी",
            views = "7.2M views",
            duration = "4:50:30",
            category = "Science",
            degreeOrGrade = "Grade 10 / CBSE",
            youtubeUrl = "https://www.youtube.com/results?search_query=class+10+science+one+shot+hindi",
            description = "One-shot complete revision of chemical reactions, electricity, magnetic effects, and life processes with animated visual diagrams."
        ),
        YouTubeLecture(
            id = "hi_neet_biology",
            title = "NEET & MBBS Biology: Human Physiology Full Hindi Lecture",
            channel = "Unacademy NEET & PW Med",
            language = "HI",
            languageNative = "हिंदी",
            views = "3.1M views",
            duration = "3:40:15",
            category = "Medical",
            degreeOrGrade = "MBBS / NEET-UG",
            youtubeUrl = "https://www.youtube.com/results?search_query=neet+biology+human+physiology+hindi",
            description = "Detailed breakdown of the human cardiovascular, respiratory, and nervous systems in Hindi with high-yield NCERT and MBBS exam notes."
        ),
        YouTubeLecture(
            id = "hi_upsc_history",
            title = "Modern Indian History in Hindi - UPSC & State PSC Complete Series",
            channel = "Drishti IAS",
            language = "HI",
            languageNative = "हिंदी",
            views = "2.9M views",
            duration = "5:12:00",
            category = "Humanities & Civil Services",
            degreeOrGrade = "UPSC / B.A / Post-Grad",
            youtubeUrl = "https://www.youtube.com/results?search_query=modern+indian+history+hindi+upsc",
            description = "From the Battle of Plassey to the 1947 Indian Independence movement. Comprehensive historical timelines and analytical perspectives."
        ),

        // ================= ENGLISH =================
        YouTubeLecture(
            id = "en_mit_linear_alg",
            title = "MIT 18.06 Linear Algebra - Gilbert Strang Master Lectures",
            channel = "MIT OpenCourseWare",
            language = "EN",
            languageNative = "English",
            views = "9.5M views",
            duration = "48:12",
            category = "Mathematics",
            degreeOrGrade = "B.Tech / B.Sc / M.Tech",
            youtubeUrl = "https://www.youtube.com/results?search_query=mit+18.06+linear+algebra+gilbert+strang",
            description = "The world's premier university lecture on vector spaces, nullspaces, eigenvalues, eigenvectors, and singular value decomposition (SVD)."
        ),
        YouTubeLecture(
            id = "en_ninja_nerd_cardio",
            title = "Cardiovascular Physiology: Cardiac Cycle, Wiggers & ECG Interpretation",
            channel = "Ninja Nerd Lectures",
            language = "EN",
            languageNative = "English",
            views = "3.4M views",
            duration = "1:15:30",
            category = "Medicine",
            degreeOrGrade = "MBBS / MD / USMLE",
            youtubeUrl = "https://www.youtube.com/results?search_query=ninja+nerd+cardiac+cycle+ecg",
            description = "In-depth whiteboard breakdown of atrial and ventricular pressure gradients, heart sounds S1-S4, and ECG wave alignment."
        ),
        YouTubeLecture(
            id = "en_stanford_cs229",
            title = "Stanford CS229: Machine Learning by Andrew Ng - Deep Foundations",
            channel = "Stanford Online",
            language = "EN",
            languageNative = "English",
            views = "6.1M views",
            duration = "1:08:40",
            category = "AI & ML",
            degreeOrGrade = "M.Tech AI / PhD / B.Tech",
            youtubeUrl = "https://www.youtube.com/results?search_query=stanford+cs229+machine+learning+andrew+ng",
            description = "Mathematical foundations of gradient descent, support vector machines, neural backpropagation, and kernel methods."
        ),
        YouTubeLecture(
            id = "en_harvard_cs50",
            title = "CS50 Introduction to Computer Science - David J. Malan",
            channel = "Harvard University CS50",
            language = "EN",
            languageNative = "English",
            views = "14.2M views",
            duration = "2:20:00",
            category = "Computer Science",
            degreeOrGrade = "All Degrees / B.Tech / BCA",
            youtubeUrl = "https://www.youtube.com/results?search_query=harvard+cs50+full+lecture",
            description = "Engaging, high-energy introduction to algorithmic thinking, computational problem solving, C, Python, and memory management."
        ),

        // ================= TAMIL, TELUGU, MALAYALAM =================
        YouTubeLecture(
            id = "ta_engg_math",
            title = "Engineering Mathematics Calculus in Tamil - பொறியியல் கணிதம்",
            channel = "Tamil Engineering Academy",
            language = "TA",
            languageNative = "தமிழ்",
            views = "380K views",
            duration = "1:05:20",
            category = "Mathematics",
            degreeOrGrade = "B.Tech / B.E Anna University",
            youtubeUrl = "https://www.youtube.com/results?search_query=engineering+mathematics+tamil",
            description = "Multiple integrals, Fourier series, and Laplace transforms explained in clear Tamil for university semester exams."
        ),
        YouTubeLecture(
            id = "te_python_ml",
            title = "Python and AI Fundamentals in Telugu - పైథాన్ పూర్తి కోర్సు",
            channel = "Telugu Tech & Coding",
            language = "TE",
            languageNative = "తెలుగు",
            views = "520K views",
            duration = "2:10:00",
            category = "Programming",
            degreeOrGrade = "B.Tech / MCA",
            youtubeUrl = "https://www.youtube.com/results?search_query=python+course+in+telugu",
            description = "Complete Python data science tutorial in Telugu from scratch to data analytics libraries."
        ),
        YouTubeLecture(
            id = "ml_science_med",
            title = "Medical & Anatomy Concepts in Malayalam - മെഡിക്കൽ ലക്ചറുകൾ",
            channel = "Malayalam Med Academy",
            language = "ML",
            languageNative = "മലയാളം",
            views = "240K views",
            duration = "52:40",
            category = "Medicine & Science",
            degreeOrGrade = "MBBS / B.Sc Nursing",
            youtubeUrl = "https://www.youtube.com/results?search_query=medical+lectures+malayalam",
            description = "Human anatomy and physiology principles clearly articulated in Malayalam with clinical correlation."
        ),

        // ================= INTERNATIONAL LANGUAGES (SPANISH, FRENCH, GERMAN, ARABIC) =================
        YouTubeLecture(
            id = "es_calculo_uni",
            title = "Cálculo Diferencial e Integral Universitario en Español",
            channel = "JulioProfe & Matemáticas con Juan",
            language = "ES",
            languageNative = "Español",
            views = "3.8M views",
            duration = "1:32:00",
            category = "Mathematics",
            degreeOrGrade = "Undergraduate / Prepa",
            youtubeUrl = "https://www.youtube.com/results?search_query=calculo+integral+julioprofe",
            description = "Explicación magistral paso a paso de límites, derivadas e integrales para ingeniería y ciencias."
        ),
        YouTubeLecture(
            id = "ar_computer_science",
            title = "أساسيات علم الحاسوب والخوارزميات باللغة العربية",
            channel = "Tariq Coding & Tech Arabia",
            language = "AR",
            languageNative = "العربية",
            views = "920K views",
            duration = "1:45:00",
            category = "Computer Science",
            degreeOrGrade = "B.Tech / Bachelor IT",
            youtubeUrl = "https://www.youtube.com/results?search_query=computer+science+in+arabic",
            description = "شرح كامل لمبادئ الخوارزميات، هياكل البيانات، وهندسة البرمجيات باللغة العربية الفصحى."
        )
    )
}

/**
 * Interactive YouTube Lectures Studio Component with Multi-Language Filtering
 */
@Composable
fun YouTubeLecturesStudio(
    aiRepository: AiRepository,
    currentDegreeCode: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedLangCode by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedVideoForAiSummary by remember { mutableStateOf<YouTubeLecture?>(null) }
    var aiSummaryText by remember { mutableStateOf("") }
    var isGeneratingSummary by remember { mutableStateOf(false) }

    fun openYouTubeUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Opening YouTube in browser: $url", Toast.LENGTH_SHORT).show()
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(browserIntent)
        }
    }

    fun generateAiSummary(video: YouTubeLecture) {
        selectedVideoForAiSummary = video
        isGeneratingSummary = true
        aiSummaryText = ""

        scope.launch {
            val prompt = """Provide a high-yield, structured executive educational study summary of this top university/school lecture:
Title: "${video.title}"
Channel: ${video.channel}
Category: ${video.category}
Degree/Grade Level: ${video.degreeOrGrade}
Language: ${video.languageNative} (${video.language})

Structure your response into:
1. 🎯 Core Learning Objectives & Key Takeaways
2. 📐 Essential Formulas, Derivations, or Clinical Rules
3. ⚠️ Common Exam Traps & Pitfalls to Avoid
4. 📝 3 Quick Active Recall Questions to Test Understanding"""

            val res = aiRepository.generateTextOnce(
                prompt = prompt,
                systemInstruction = "You are the NEXORA AI Global Tutor by S.K AI TECH. Deliver ultra-high-yield lecture syntheses."
            )
            isGeneratingSummary = false
            if (res.isSuccess) {
                aiSummaryText = res.getOrNull() ?: "Summary generated successfully."
            } else {
                aiSummaryText = "Could not synthesize AI summary: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    val filteredLectures = remember(selectedLangCode, searchQuery, currentDegreeCode) {
        YouTubeLecturesCatalog.lectures.filter { lecture ->
            val matchLang = (selectedLangCode == "ALL" || lecture.language.equals(selectedLangCode, ignoreCase = true))
            val matchQuery = searchQuery.isBlank() ||
                    lecture.title.contains(searchQuery, ignoreCase = true) ||
                    lecture.channel.contains(searchQuery, ignoreCase = true) ||
                    lecture.category.contains(searchQuery, ignoreCase = true) ||
                    lecture.degreeOrGrade.contains(searchQuery, ignoreCase = true)
            matchLang && matchQuery
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFDC2626)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.OndemandVideo,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        "Top YouTube Lectures & Tutorials",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "English, Kannada, Hindi, and All Languages Supported",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.5.sp,
                        color = SecondaryCyan
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFDC2626).copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.5f))
            ) {
                Text(
                    text = "HD LECTURES",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF87171),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar with Direct Search on YouTube Action
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search YouTube video lectures, topics, channels...", fontSize = 11.5.sp, color = Color.Gray) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = {
                        val encoded = Uri.encode("$searchQuery ${if (selectedLangCode != "ALL") selectedLangCode else ""}")
                        openYouTubeUrl("https://www.youtube.com/results?search_query=$encoded")
                    }) {
                        Icon(Icons.Default.OpenInNew, contentDescription = "Search on YouTube App", tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SecondaryCyan,
                unfocusedBorderColor = Color(0xFF1F2937),
                focusedContainerColor = Color(0xFF0F172A),
                unfocusedContainerColor = Color(0xFF0F172A),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Multi-Language Filter Chips Strip
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(YouTubeLecturesCatalog.languages) { (code, label) ->
                val isSelected = selectedLangCode == code
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedLangCode = code },
                    label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = if (isSelected) Color(0xFFDC2626) else Color(0xFF131826),
                        labelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // AI Video Lecture Summary Modal Dialog / Card
        if (selectedVideoForAiSummary != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(16.dp))
                            Text(
                                "AI Lecture Synthesis & Notes",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = FuturisticGoldLight
                            )
                        }
                        IconButton(onClick = { selectedVideoForAiSummary = null }, modifier = Modifier.size(24.dp)) {
                            Text("✕", color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedVideoForAiSummary!!.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isGeneratingSummary) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            CircularProgressIndicator(color = FuturisticGoldPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("NEXORA AI is synthesizing key lecture concepts...", fontSize = 11.sp, color = Color.Gray)
                        }
                    } else {
                        Text(
                            text = aiSummaryText,
                            fontSize = 11.sp,
                            color = Color(0xFFE2E8F0),
                            lineHeight = 17.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF090D16), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        )
                    }
                }
            }
        }

        // List of Curated YouTube Lectures
        if (filteredLectures.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No pre-curated videos found for this filter.", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val enc = Uri.encode(searchQuery.ifBlank { "University lectures in $selectedLangCode" })
                            openYouTubeUrl("https://www.youtube.com/results?search_query=$enc")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Search YouTube for \"$searchQuery\"", fontSize = 11.sp)
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredLectures.forEach { lecture ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2937))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Top Row: Language & Degree Badges
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (lecture.language) {
                                            "KN" -> Color(0xFFEAB308).copy(alpha = 0.2f)
                                            "HI" -> Color(0xFFF97316).copy(alpha = 0.2f)
                                            "EN" -> Color(0xFF3B82F6).copy(alpha = 0.2f)
                                            else -> Color(0xFF10B981).copy(alpha = 0.2f)
                                        }
                                    ) {
                                        Text(
                                            text = "${lecture.languageNative} (${lecture.language})",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (lecture.language) {
                                                "KN" -> Color(0xFFFDE047)
                                                "HI" -> Color(0xFFFDBA74)
                                                "EN" -> Color(0xFF93C5FD)
                                                else -> Color(0xFF6EE7B7)
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF1F2937)
                                    ) {
                                        Text(
                                            text = lecture.degreeOrGrade,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SecondaryCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(lecture.duration, fontSize = 10.sp, color = Color.LightGray, fontFamily = JetBrainsMonoFontFamily)
                                    Text("•", fontSize = 10.sp, color = Color.Gray)
                                    Text(lecture.views, fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Video Title
                            Text(
                                text = lecture.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Channel info
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(13.dp))
                                Text(lecture.channel, fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                                if (lecture.isVerified) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Verified Channel", tint = SecondaryCyan, modifier = Modifier.size(12.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lecture.description,
                                fontSize = 10.5.sp,
                                color = Color(0xFF64748B),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Actions Row: "Watch on YouTube" & "AI Summary"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { openYouTubeUrl(lecture.youtubeUrl) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Watch on YouTube", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { generateAiSummary(lecture) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AI Notes", fontSize = 11.sp, color = FuturisticGoldLight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
