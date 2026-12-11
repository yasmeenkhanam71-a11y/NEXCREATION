package com.example.ui.screens.platform

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.LabsItemStateEntity
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissAmberWash
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet

data class InnovationPrototypeItem(
    val id: String,
    val domain: String,
    val stage: String,
    val title: String,
    val readinessPct: Int,
    val evidenceLevel: String,
    val description: String,
    val references: String
)

val nexoraInnovationPrototypes = listOf(
    InnovationPrototypeItem(
        id = "proto_hybrid_rag_local",
        domain = "Artificial Intelligence",
        stage = "Beta",
        title = "Zero-Leakage Local + Cloud Hybrid RAG Router",
        readinessPct = 82,
        evidenceLevel = "Experimental Benchmark",
        description = "Routes PII-bearing documents through local on-device indexing before composing privacy-filtered reasoning prompts.",
        references = "Lewis et al. (RAG, NeurIPS 2020); NEXORA Labs Internal Benchmark v2.4"
    ),
    InnovationPrototypeItem(
        id = "proto_zk_audit_verify",
        domain = "Blockchain & Security",
        stage = "Alpha",
        title = "Read-Only Smart Contract Invariant Checker",
        readinessPct = 64,
        evidenceLevel = "Experimental Hypothesis",
        description = "Static ABI & timelock invariant evaluator detecting unbounded proxy upgrade permissions before signing.",
        references = "EIP-1967 Proxy Storage Slots; OpenZeppelin Governance Audits"
    ),
    InnovationPrototypeItem(
        id = "proto_quantum_pde_solver",
        domain = "Physics & Mathematics",
        stage = "Prototype",
        title = "Adaptive Spectral Solver for Wave & Heat Equations",
        readinessPct = 48,
        evidenceLevel = "Established Theory · Prototype UI",
        description = "Interactive numerical solver comparing explicit Euler stability limits against Crank-Nicolson schemes.",
        references = "Trefethen, Spectral Methods in MATLAB (SIAM); Press et al., Numerical Recipes"
    ),
    InnovationPrototypeItem(
        id = "proto_orbital_mechanics",
        domain = "Space & Astronomy",
        stage = "Alpha",
        title = "Hohmann Transfer & Delta-V Mission Planner",
        readinessPct = 71,
        evidenceLevel = "Established Astrodynamics",
        description = "Computes orbital transfer velocities, synodic launch windows, and Oberth-effect savings for LEO-to-Mars trajectories.",
        references = "Bate, Mueller & White, Fundamentals of Astrodynamics; NASA JPL Horizons"
    ),
    InnovationPrototypeItem(
        id = "proto_bio_protein_fold",
        domain = "Biotechnology",
        stage = "Prototype",
        title = "Secondary Structure Motif & GC-Content Analyzer",
        readinessPct = 55,
        evidenceLevel = "Established Bioinformatics",
        description = "Evaluates DNA melting temperature, codon usage bias, and hydrophobic patch distribution locally.",
        references = "NCBI GenBank Specifications; Jumper et al. (Nature 2021)"
    )
)

@Composable
fun LabsExperimentStudioSection(
    savedLog: String,
    onSaveExperimentLog: (String) -> Unit,
    onAskAiResearchAssistant: (String) -> Unit
) {
    val context = LocalContext.current
    var experimentTitle by remember { mutableStateOf("Latency & Accuracy Comparison: Local vs Cloud Math Routing") }
    var hypothesis by remember { mutableStateOf("Offloading deterministic equations to on-device solvers cuts median latency by >85% with zero numerical drift.") }
    var independentVar by remember { mutableStateOf("Execution Engine (Local Kotlin vs Cloud LLM)") }
    var dependentVar by remember { mutableStateOf("Median Latency (ms) & Exact Match Rate (%)") }
    var observations by remember { mutableStateOf(savedLog.ifBlank { "Trial 1: Local solver completed 20 quadratic equations in 3 ms (100% exact)." }) }

    var checkPreregistered by remember { mutableStateOf(true) }
    var checkControlledVars by remember { mutableStateOf(true) }
    var checkCitationsLogged by remember { mutableStateOf(false) }
    var checkReproducibleSeed by remember { mutableStateOf(false) }

    val checksDone = listOf(checkPreregistered, checkControlledVars, checkCitationsLogged, checkReproducibleSeed).count { it }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = SwissAmber, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Experiment Studio & Hypothesis Log",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = SwissTextPrimary
                        )
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = SwissAmberWash) {
                        Text(
                            text = "HYPOTHESIS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            color = SwissAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "Clearly separate experimental hypotheses from established literature. Persist structured logs locally and critique designs with the AI Research Assistant.",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = SwissTextSecondary
                )

                OutlinedTextField(
                    value = experimentTitle,
                    onValueChange = { experimentTitle = it },
                    label = { Text("Experiment Title") },
                    singleLine = true,
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth().testTag("labs_experiment_title")
                )
                OutlinedTextField(
                    value = hypothesis,
                    onValueChange = { hypothesis = it },
                    label = { Text("Testable Hypothesis") },
                    minLines = 2,
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = independentVar,
                        onValueChange = { independentVar = it },
                        label = { Text("Independent Var") },
                        singleLine = true,
                        colors = nexoraInputColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dependentVar,
                        onValueChange = { dependentVar = it },
                        label = { Text("Dependent Var") },
                        singleLine = true,
                        colors = nexoraInputColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = observations,
                    onValueChange = { observations = it },
                    label = { Text("Observations, Data & Conclusions") },
                    minLines = 3,
                    colors = nexoraInputColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Reproducibility Checklist
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SwissSurfaceSubtle,
                    border = BorderStroke(1.dp, SwissBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "REPRODUCIBILITY CHECKLIST ($checksDone/4)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = SwissPrimaryBlue
                        )
                        ChecklistRow("Hypothesis stated prior to observation", checkPreregistered) { checkPreregistered = it }
                        ChecklistRow("Control & dependent variables isolated", checkControlledVars) { checkControlledVars = it }
                        ChecklistRow("Primary literature citations verified", checkCitationsLogged) { checkCitationsLogged = it }
                        ChecklistRow("Deterministic seed / dataset snapshot logged", checkReproducibleSeed) { checkReproducibleSeed = it }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val formatted = "[$experimentTitle]\nHypothesis: $hypothesis\nIV: $independentVar | DV: $dependentVar\nReproducibility: $checksDone/4\nObservations: $observations"
                            onSaveExperimentLog(formatted)
                            Toast.makeText(context, "Experiment log saved to NEXORA Labs!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SwissEmerald),
                        modifier = Modifier.weight(1f).testTag("labs_save_experiment_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Log", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            val prompt = "Act as NEXORA AI Research Assistant. Review this experimental design, identify confounding variables, suggest peer-reviewed references, and list 3 unanswered questions:\n\nTitle: $experimentTitle\nHypothesis: $hypothesis\nIndependent Variable: $independentVar\nDependent Variable: $dependentVar\nObservations: $observations"
                            onAskAiResearchAssistant(prompt)
                        },
                        modifier = Modifier.weight(1f).testTag("labs_ai_review_experiment_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Review", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabsInnovationTrackerSection(
    labsStates: Map<String, LabsItemStateEntity>,
    onVoteGraduation: (String) -> Unit,
    onAskAiResearchAssistant: (String) -> Unit
) {
    var stageFilter by remember { mutableStateOf("All") }
    val stages = listOf("All", "Prototype", "Alpha", "Beta")
    val filtered = remember(stageFilter) {
        if (stageFilter == "All") nexoraInnovationPrototypes
        else nexoraInnovationPrototypes.filter { it.stage.equals(stageFilter, ignoreCase = true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stages.forEach { st ->
                FilterChip(
                    selected = stageFilter == st,
                    onClick = { stageFilter = st },
                    label = { Text(st, fontFamily = InterFontFamily, fontSize = 12.sp) }
                )
            }
        }

        filtered.forEach { item ->
            val votes = labsStates[item.id]?.graduationVotes ?: 0
            NexoraSwissCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                            Text(
                                text = "${item.domain.uppercase()} · ${item.stage.uppercase()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = SwissPrimaryBlue,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(999.dp), color = SwissEmeraldWash) {
                            Text(
                                text = "${item.readinessPct}% READY",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = SwissEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = item.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = SwissTextPrimary
                    )
                    Text(
                        text = item.description,
                        fontFamily = InterFontFamily,
                        fontSize = 12.5.sp,
                        color = SwissTextSecondary
                    )
                    Text(
                        text = "Evidence Status: ${item.evidenceLevel}\nReferences: ${item.references}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = SwissViolet
                    )

                    LinearProgressIndicator(
                        progress = { item.readinessPct / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = SwissPrimaryBlue,
                        trackColor = SwissSurfaceSubtle
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onVoteGraduation(item.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Support ($votes)", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                onAskAiResearchAssistant("Explain the scientific principles, open challenges, and references behind '${item.title}' (${item.domain}). Reference starting points: ${item.references}")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Brief", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = SwissTextPrimary
        )
    }
}
