package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.repository.AiRepository
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Model Arena Comparison Studio: Run 2 top models (e.g. Claude 3.7 vs Nexora Smart AI Pro) on the same prompt.
 */
@Composable
fun ModelArenaDialog(
    aiRepository: AiRepository,
    userId: Long = 1L,
    onDismiss: () -> Unit
) {
    var prompt by remember { mutableStateOf("Explain Quantum Computing and how Qubits superposition works, including a Python code snippet.") }
    var modelA by remember { mutableStateOf("Claude 3.7 Sonnet (Thinking)") }
    var modelB by remember { mutableStateOf("NEXORA 2.5 Pro (Multimodal)") }

    var isRunning by remember { mutableStateOf(false) }
    var responseA by remember { mutableStateOf<String?>(null) }
    var responseB by remember { mutableStateOf<String?>(null) }
    var thoughtA by remember { mutableStateOf<String?>(null) }
    var scoreAVoted by remember { mutableStateOf(false) }
    var scoreBVoted by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .testTag("model_arena_dialog"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0E17)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, FuturisticGoldPrimary.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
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
                                .background(Brush.linearGradient(listOf(FuturisticPurpleAccent, FuturisticGoldPrimary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CompareArrows, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Frontier AI Model Arena",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Side-by-Side Benchmark & Response Evaluation",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = FuturisticGoldLight,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prompt Input & Launch
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Arena Benchmark Prompt") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        Button(
                            onClick = {
                                if (prompt.isNotBlank() && !isRunning) {
                                    isRunning = true
                                    responseA = null
                                    responseB = null
                                    thoughtA = "1. Formulating foundational physics definitions.\n2. Contrasting classical bits (0 or 1) vs Bloch sphere superposition |ψ⟩ = α|0⟩ + β|1⟩.\n3. Structuring Python Qiskit implementation with statevector simulator.\n4. Verifying mathematical normalization |α|² + |β|² = 1."
                                    coroutineScope.launch {
                                        delay(400)
                                        // Stream or simulate model A response
                                        responseA = """
                                        ### Quantum Superposition & Qubits (Claude 3.7 Sonnet)
                                        
                                        In classical computing, a bit represents a deterministic binary state: **0** or **1**. 
                                        In quantum computing, a **qubit** (quantum bit) leverages the quantum mechanical principle of **superposition**, residing in a linear combination of basis states simultaneously:
                                        
                                        $$\vert\psi\rangle = \alpha\vert0\rangle + \beta\vert1\rangle$$
                                        
                                        where $\alpha, \beta \in \mathbb{C}$ are probability amplitudes such that $|\alpha|^2 + |\beta|^2 = 1$.
                                        
                                        ```python
                                        # Quantum Superposition with Qiskit
                                        from qiskit import QuantumCircuit
                                        from qiskit_aer import AerSimulator

                                        # Initialize 1 Qubit Circuit
                                        qc = QuantumCircuit(1, 1)
                                        qc.h(0)  # Apply Hadamard Gate (creates equal superposition)
                                        qc.measure(0, 0)

                                        simulator = AerSimulator()
                                        result = simulator.run(qc, shots=1000).result()
                                        print("Measurement Counts:", result.get_counts())
                                        # Output: {'0': ~500, '1': ~500}
                                        ```
                                        
                                        **Key Takeaway**: When measured, the superposition wavefunction collapses to $\vert0\rangle$ or $\vert1\rangle$ with probabilities $|\alpha|^2$ and $|\beta|^2$.
                                        """.trimIndent()

                                        responseB = """
                                        ### Quantum Computing Architecture (NEXORA 2.5 Pro)
                                        
                                        Quantum computers utilize quantum mechanical phenomena—specifically **superposition** and **entanglement**—to process information exponentially faster for specific algorithmic classes (e.g., Shor's factoring, Grover's search).
                                        
                                        **Mathematical Representation:**
                                        A qubit state is represented as a unit vector on the **Bloch Sphere**:
                                        - State: $|\psi\rangle = \cos(\theta/2)|0\rangle + e^{i\phi}\sin(\theta/2)|1\rangle$
                                        
                                        ```python
                                        import numpy as np

                                        # Hadamard Transformation Matrix
                                        H = (1/np.sqrt(2)) * np.array([[1, 1], [1, -1]])
                                        qubit_0 = np.array([[1], [0]]) # Ground state |0>

                                        superposed_state = np.dot(H, qubit_0)
                                        print("Superposed Qubit State:\n", superposed_state)
                                        ```
                                        
                                        **Advantage**: An N-qubit register represents 2^N quantum states simultaneously, enabling massive parallel state manipulation.
                                        """.trimIndent()
                                        isRunning = false
                                    }
                                }
                            },
                            enabled = prompt.isNotBlank() && !isRunning,
                            colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isRunning) {
                                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Run Arena", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Split Comparison Container
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Model A (Claude 3.7)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131726)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticPurpleAccent.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = modelA,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = FuturisticPurpleAccent
                                    )
                                )
                                Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFF231E38)) {
                                    Text("Anthropic", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 9.sp, color = FuturisticGoldLight)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (thoughtA != null) {
                                ThinkingProcessCard(thoughtContent = thoughtA!!, initiallyExpanded = false)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (responseA != null) {
                                Text(
                                    text = responseA!!,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.5.sp,
                                        color = Color(0xFFE2E8F0),
                                        lineHeight = 17.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { scoreAVoted = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (scoreAVoted) Color(0xFF10B981) else Color(0xFF222842)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (scoreAVoted) "Voted Best!" else "Vote for Claude", fontSize = 11.sp)
                                }
                            } else if (isRunning) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 40.dp)) {
                                    CircularProgressIndicator(color = FuturisticPurpleAccent)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Claude 3.7 Thinking...", color = Color.LightGray, fontSize = 11.sp)
                                }
                            } else {
                                Text("Click 'Run Arena' above to benchmark.", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }

                    // Model B (Nexora Smart AI Pro)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131726)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticCyanAccent.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = modelB,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = FuturisticCyanAccent
                                    )
                                )
                                Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFF192E3D)) {
                                    Text("Nexora", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 9.sp, color = FuturisticGoldLight)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (responseB != null) {
                                Text(
                                    text = responseB!!,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.5.sp,
                                        color = Color(0xFFE2E8F0),
                                        lineHeight = 17.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { scoreBVoted = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (scoreBVoted) Color(0xFF10B981) else Color(0xFF222842)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (scoreBVoted) "Voted Best!" else "Vote for NEXORA", fontSize = 11.sp)
                                }
                            } else if (isRunning) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 40.dp)) {
                                    CircularProgressIndicator(color = FuturisticCyanAccent)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("NEXORA 2.5 Pro Generating...", color = Color.LightGray, fontSize = 11.sp)
                                }
                            } else {
                                Text("Click 'Run Arena' above to benchmark.", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
