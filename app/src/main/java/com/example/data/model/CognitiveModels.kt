package com.example.data.model

import androidx.compose.ui.graphics.Color

data class MindGraphNode(
    val id: String,
    val title: String,
    val description: String,
    val category: String, // "CORE", "THEORY", "APPLICATION", "CHALLENGE", "FUTURE"
    val relatedNodeIds: List<String> = emptyList(),
    val iconEmoji: String = "💡"
)

data class ConsensusEngineScore(
    val engineName: String,
    val engineType: String, // "Formal Logic", "Empirical Science", "Creative Synthesis"
    val scorePercent: Int,
    val verdict: String,
    val keyCritique: String
)

data class ConsensusReport(
    val overallConsensusPercent: Int = 99,
    val engines: List<ConsensusEngineScore>,
    val verifiedSynthesis: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class CognitivePerspective(
    val id: String,
    val label: String,
    val iconEmoji: String,
    val description: String
) {
    BALANCED("balanced", "Balanced Pro", "⚖️", "Complete comprehensive synthesis"),
    ELI5("eli5", "ELI5 Simpler", "👶", "Simple terms, playful intuitive analogies"),
    PHD("phd", "PhD Rigor", "🎓", "Academic proofs, formal notation & deep theory"),
    EXECUTIVE("executive", "Executive Brief", "💼", "Fast 30-sec actionable strategy & decisions"),
    ENGINEER("engineer", "Full-Stack Dev", "💻", "Architectures, algorithms, code & benchmarks"),
    FUTURISTIC("futuristic", "2050 Vision", "🔮", "Next-frontier paradigm shifts & future impact")
}
