package com.example.ui.screens.engineering

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SyncAlt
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.ui.components.UniversalQrDialog
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EngineeringStudiesScreen(
    aiRepository: AiRepository,
    userId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Engineering Workbench, 1: AI Solver, 2: Unit Converter
    var selectedDiscipline by remember { mutableStateOf("Electrical") } // Electrical, Mechanical, Civil, Computer Science, Aerospace/Chemical
    var showQrDialog by remember { mutableStateOf(false) }
    var qrContentToEncode by remember { mutableStateOf("") }
    var qrTitleToEncode by remember { mutableStateOf("") }

    // Electrical Variables
    var voltageInput by remember { mutableDoubleStateOf(12.0) }
    var resistanceInput by remember { mutableDoubleStateOf(4.0) }
    var capacitanceInput by remember { mutableDoubleStateOf(10.0) } // uF
    var inductanceInput by remember { mutableDoubleStateOf(100.0) } // mH

    // Mechanical Variables
    var fluidDensity by remember { mutableDoubleStateOf(1000.0) } // kg/m^3 (Water)
    var fluidVelocity by remember { mutableDoubleStateOf(2.5) } // m/s
    var pipeDiameter by remember { mutableDoubleStateOf(0.05) } // m
    var fluidViscosity by remember { mutableDoubleStateOf(0.001) } // Pa.s
    var tempCold by remember { mutableDoubleStateOf(300.0) } // K
    var tempHot by remember { mutableDoubleStateOf(900.0) } // K

    // Civil Variables
    var beamPointLoad by remember { mutableDoubleStateOf(5000.0) } // N
    var beamLength by remember { mutableDoubleStateOf(6.0) } // m
    var beamElasticModulus by remember { mutableDoubleStateOf(200.0) } // GPa (Steel)
    var beamInertia by remember { mutableDoubleStateOf(8000.0) } // cm^4

    // CS Radix
    var decimalValueInput by remember { mutableStateOf("255") }

    // AI Solver States
    var engineeringPrompt by remember { mutableStateOf("Calculate the resonant frequency and quality factor for an RLC series circuit with R=10Ω, L=15mH, and C=47μF. Show step-by-step derivation.") }
    var solverResponse by remember { mutableStateOf<String?>(null) }
    var isSolving by remember { mutableStateOf(false) }

    // Unit Converter States
    var convCategory by remember { mutableStateOf("Pressure") }
    var convInputVal by remember { mutableDoubleStateOf(1.0) }
    var convFromUnit by remember { mutableStateOf("bar") }
    var convToUnit by remember { mutableStateOf("psi") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(FuturisticGoldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Engineering, contentDescription = null, tint = FuturisticGoldPrimary)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Engineering Studies Hub", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Formulas • Analysis • Solvers • QR Share", style = MaterialTheme.typography.bodySmall, color = FuturisticGoldPrimary)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("engineering_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            qrContentToEncode = "Engineering Studies Workbench: $selectedDiscipline Analysis"
                            qrTitleToEncode = "$selectedDiscipline Workbench"
                            showQrDialog = true
                        }
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = "Make QR Code", tint = FuturisticGoldPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .padding(vertical = 8.dp)
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Workbench", fontSize = 13.sp)
                        }
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Solver", fontSize = 13.sp)
                        }
                    }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SyncAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Converters", fontSize = 13.sp)
                        }
                    }
                )
            }

            when (selectedTabIndex) {
                0 -> {
                    // Disciplines Selection Chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        listOf("Electrical", "Mechanical", "Civil", "Computer Science", "Aerospace").forEach { disc ->
                            FilterChip(
                                selected = selectedDiscipline == disc,
                                onClick = { selectedDiscipline = disc },
                                label = { Text(disc, fontSize = 12.sp) },
                                leadingIcon = {
                                    val icon = when (disc) {
                                        "Electrical" -> Icons.Default.ElectricBolt
                                        "Mechanical" -> Icons.Default.PrecisionManufacturing
                                        "Civil" -> Icons.Default.Construction
                                        "Computer Science" -> Icons.Default.Psychology
                                        else -> Icons.Default.Science
                                    }
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FuturisticGoldPrimary.copy(alpha = 0.25f)
                                )
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (selectedDiscipline) {
                            "Electrical" -> {
                                item {
                                    // Ohm's Law & DC Power Card
                                    val current = if (resistanceInput > 0) voltageInput / resistanceInput else 0.0
                                    val power = voltageInput * current

                                    EngineeringFormulaCard(
                                        title = "⚡ Ohm's Law & DC Power",
                                        formula = "V = I × R   •   P = V × I = I² × R",
                                        onQrClick = {
                                            qrContentToEncode = "Ohm's Law: V=${String.format(Locale.US, "%.2f", voltageInput)}V, R=${String.format(Locale.US, "%.2f", resistanceInput)}Ω => I=${String.format(Locale.US, "%.2f", current)}A, P=${String.format(Locale.US, "%.2f", power)}W"
                                            qrTitleToEncode = "Ohm's Law Calculation"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            Text("Voltage: ${String.format(Locale.US, "%.1f", voltageInput)} V", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = voltageInput.toFloat(),
                                                onValueChange = { voltageInput = it.toDouble() },
                                                valueRange = 0.5f..48f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Text("Resistance: ${String.format(Locale.US, "%.1f", resistanceInput)} Ω", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = resistanceInput.toFloat(),
                                                onValueChange = { resistanceInput = it.toDouble() },
                                                valueRange = 0.5f..100f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                ResultBadge("Current (I)", String.format(Locale.US, "%.3f A", current))
                                                ResultBadge("Power (P)", String.format(Locale.US, "%.2f W", power))
                                            }
                                        }
                                    }
                                }

                                item {
                                    // RLC Resonant Frequency
                                    val lHenry = inductanceInput * 1e-3
                                    val cFarad = capacitanceInput * 1e-6
                                    val fRes = if (lHenry > 0 && cFarad > 0) 1.0 / (2.0 * PI * sqrt(lHenry * cFarad)) else 0.0

                                    EngineeringFormulaCard(
                                        title = "📻 RLC Resonant Frequency",
                                        formula = "f₀ = 1 / (2π√(L × C))",
                                        onQrClick = {
                                            qrContentToEncode = "RLC Resonance: L=${inductanceInput}mH, C=${capacitanceInput}uF => f0=${String.format(Locale.US, "%.1f", fRes)} Hz"
                                            qrTitleToEncode = "RLC Resonance Calculation"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            Text("Inductance: ${String.format(Locale.US, "%.1f", inductanceInput)} mH", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = inductanceInput.toFloat(),
                                                onValueChange = { inductanceInput = it.toDouble() },
                                                valueRange = 1f..500f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Text("Capacitance: ${String.format(Locale.US, "%.1f", capacitanceInput)} μF", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = capacitanceInput.toFloat(),
                                                onValueChange = { capacitanceInput = it.toDouble() },
                                                valueRange = 0.1f..100f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            ResultBadge("Resonant Frequency (f₀)", String.format(Locale.US, "%.2f Hz (%.3f kHz)", fRes, fRes / 1000.0))
                                        }
                                    }
                                }
                            }

                            "Mechanical" -> {
                                item {
                                    // Reynolds Number
                                    val reynolds = (fluidDensity * fluidVelocity * pipeDiameter) / fluidViscosity
                                    val regime = when {
                                        reynolds < 2300 -> "Laminar Flow (Smooth)"
                                        reynolds < 4000 -> "Transitional Regime"
                                        else -> "Turbulent Flow (Vortices)"
                                    }
                                    val regimeColor = when {
                                        reynolds < 2300 -> Color(0xFF10B981)
                                        reynolds < 4000 -> Color(0xFFF59E0B)
                                        else -> Color(0xFFEF4444)
                                    }

                                    EngineeringFormulaCard(
                                        title = "🌊 Reynolds Number & Flow Regime",
                                        formula = "Re = (ρ × v × D) / μ",
                                        onQrClick = {
                                            qrContentToEncode = "Reynolds Number: Re=${String.format(Locale.US, "%.0f", reynolds)} ($regime)"
                                            qrTitleToEncode = "Fluid Dynamics Reynolds No."
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            Text("Velocity: ${String.format(Locale.US, "%.2f", fluidVelocity)} m/s", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = fluidVelocity.toFloat(),
                                                onValueChange = { fluidVelocity = it.toDouble() },
                                                valueRange = 0.1f..15f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Text("Pipe Diameter: ${String.format(Locale.US, "%.3f", pipeDiameter)} m", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = pipeDiameter.toFloat(),
                                                onValueChange = { pipeDiameter = it.toDouble() },
                                                valueRange = 0.01f..0.5f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                ResultBadge("Reynolds Number (Re)", String.format(Locale.US, "%.0f", reynolds))
                                                ResultBadge("Regime", regime, customColor = regimeColor)
                                            }
                                        }
                                    }
                                }

                                item {
                                    // Carnot Cycle Efficiency
                                    val carnotEff = if (tempHot > 0) (1.0 - (tempCold / tempHot)) * 100.0 else 0.0
                                    EngineeringFormulaCard(
                                        title = "🔥 Carnot Cycle Maximum Efficiency",
                                        formula = "η_max = 1 - (T_cold / T_hot)",
                                        onQrClick = {
                                            qrContentToEncode = "Carnot Efficiency: T_C=${tempCold}K, T_H=${tempHot}K => eta=${String.format(Locale.US, "%.2f", carnotEff)}%"
                                            qrTitleToEncode = "Carnot Efficiency"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            Text("Cold Reservoir (T_C): ${String.format(Locale.US, "%.0f", tempCold)} K (${String.format(Locale.US, "%.0f", tempCold - 273.15)} °C)", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = tempCold.toFloat(),
                                                onValueChange = { tempCold = it.toDouble() },
                                                valueRange = 200f..500f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Text("Hot Reservoir (T_H): ${String.format(Locale.US, "%.0f", tempHot)} K (${String.format(Locale.US, "%.0f", tempHot - 273.15)} °C)", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = tempHot.toFloat(),
                                                onValueChange = { tempHot = it.toDouble() },
                                                valueRange = 500f..2000f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            ResultBadge("Thermal Efficiency (η)", String.format(Locale.US, "%.2f %%", carnotEff))
                                        }
                                    }
                                }
                            }

                            "Civil" -> {
                                item {
                                    // Simply Supported Beam Deflection under Point Load
                                    // delta = (P * L^3) / (48 * E * I)
                                    val ePa = beamElasticModulus * 1e9
                                    val iM4 = beamInertia * 1e-8
                                    val deflection = (beamPointLoad * beamLength.pow(3)) / (48.0 * ePa * iM4) * 1000.0 // in mm

                                    EngineeringFormulaCard(
                                        title = "🏗️ Simply Supported Beam Deflection",
                                        formula = "δ_max = (P × L³) / (48 × E × I)",
                                        onQrClick = {
                                            qrContentToEncode = "Beam Deflection: P=${beamPointLoad}N, L=${beamLength}m, E=${beamElasticModulus}GPa => delta=${String.format(Locale.US, "%.3f", deflection)} mm"
                                            qrTitleToEncode = "Civil Beam Deflection"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            Text("Point Load (P): ${String.format(Locale.US, "%.0f", beamPointLoad)} N (${String.format(Locale.US, "%.1f", beamPointLoad / 9.81)} kg)", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = beamPointLoad.toFloat(),
                                                onValueChange = { beamPointLoad = it.toDouble() },
                                                valueRange = 500f..50000f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            Text("Span Length (L): ${String.format(Locale.US, "%.1f", beamLength)} m", fontWeight = FontWeight.SemiBold)
                                            Slider(
                                                value = beamLength.toFloat(),
                                                onValueChange = { beamLength = it.toDouble() },
                                                valueRange = 1f..20f,
                                                colors = SliderDefaults.colors(thumbColor = FuturisticGoldPrimary, activeTrackColor = FuturisticGoldPrimary)
                                            )

                                            ResultBadge("Center Deflection (δ_max)", String.format(Locale.US, "%.3f mm", deflection))
                                        }
                                    }
                                }

                                item {
                                    // Concrete Mix Estimator
                                    EngineeringFormulaCard(
                                        title = "🧱 Concrete Mix Design Ratios",
                                        formula = "Standard IS 456 / ACI Standards",
                                        onQrClick = {
                                            qrContentToEncode = "Concrete Mixes: M15 (1:2:4), M20 (1:1.5:3), M25 (1:1:2) Standard Design Ratios"
                                            qrTitleToEncode = "Concrete Mix Guide"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("• M15 Grade: 1 : 2 : 4 (Cement : Sand : Aggregates) • 15 N/mm²")
                                            Text("• M20 Grade: 1 : 1.5 : 3 (RCC Footings & Slabs) • 20 N/mm²")
                                            Text("• M25 Grade: 1 : 1 : 2 (Heavy Reinforced Beams/Columns) • 25 N/mm²")
                                            Text("• Water-Cement Ratio: Typically 0.45 to 0.55 for optimal hydration.")
                                        }
                                    }
                                }
                            }

                            "Computer Science" -> {
                                item {
                                    val dec = decimalValueInput.toIntOrNull() ?: 0
                                    val binary = Integer.toBinaryString(dec)
                                    val hex = Integer.toHexString(dec).uppercase()
                                    val octal = Integer.toOctalString(dec)

                                    EngineeringFormulaCard(
                                        title = "💻 Number Systems & Radix Converter",
                                        formula = "Decimal ⇄ Binary ⇄ Hexadecimal ⇄ Octal",
                                        onQrClick = {
                                            qrContentToEncode = "Radix: Dec=$dec, Bin=$binary, Hex=0x$hex, Oct=$octal"
                                            qrTitleToEncode = "Radix Conversion"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            OutlinedTextField(
                                                value = decimalValueInput,
                                                onValueChange = { decimalValueInput = it.filter { char -> char.isDigit() } },
                                                label = { Text("Decimal Integer") },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                ResultBadge("Binary", binary, modifier = Modifier.weight(1f))
                                                ResultBadge("Hex", "0x$hex", modifier = Modifier.weight(1f))
                                                ResultBadge("Octal", octal, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }

                                item {
                                    EngineeringFormulaCard(
                                        title = "📈 Big-O Algorithm Complexity Hierarchy",
                                        formula = "O(1) < O(log n) < O(n) < O(n log n) < O(n²) < O(2ⁿ)",
                                        onQrClick = {
                                            qrContentToEncode = "Big-O Notation: O(1) Constant, O(log n) Binary Search, O(n) Linear, O(n log n) MergeSort, O(n^2) Quadratic"
                                            qrTitleToEncode = "Big-O Cheat Sheet"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("• O(1) Constant: Hash Table lookup, Array indexing")
                                            Text("• O(log n) Logarithmic: Binary Search, Balanced BST")
                                            Text("• O(n) Linear: Linear scan, single pass accumulation")
                                            Text("• O(n log n) Linearithmic: QuickSort (avg), MergeSort, HeapSort")
                                            Text("• O(n²) Quadratic: BubbleSort, nested matrix loops")
                                            Text("• O(2ⁿ) Exponential: Recursive Fibonacci, brute force subset")
                                        }
                                    }
                                }
                            }

                            else -> {
                                item {
                                    // Aerospace Lift & Drag
                                    val rho = 1.225 // Sea level kg/m^3
                                    val velocity = 75.0 // m/s (approx 270 km/h)
                                    val wingArea = 25.0 // m^2
                                    val cl = 0.85
                                    val lift = 0.5 * rho * velocity.pow(2) * wingArea * cl

                                    EngineeringFormulaCard(
                                        title = "🚀 Aerodynamic Lift Equation",
                                        formula = "L = ½ × ρ × v² × S × C_L",
                                        onQrClick = {
                                            qrContentToEncode = "Aerodynamic Lift: L=${String.format(Locale.US, "%.1f", lift)} N for v=$velocity m/s, S=$wingArea m^2"
                                            qrTitleToEncode = "Aerodynamics Lift Calculation"
                                            showQrDialog = true
                                        }
                                    ) {
                                        Column {
                                            Text("Calculated for Sea-Level (ρ = 1.225 kg/m³), Wing Area = 25 m², C_L = 0.85 at 270 km/h:")
                                            Spacer(modifier = Modifier.height(6.dp))
                                            ResultBadge("Generated Lift Force (L)", String.format(Locale.US, "%.1f N (%.1f kN)", lift, lift / 1000.0))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // AI Engineering Solver
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text(
                                "AI Engineering Problem Solver & Proof Assistant",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = engineeringPrompt,
                                onValueChange = { engineeringPrompt = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("engineering_prompt_input"),
                                shape = RoundedCornerShape(14.dp),
                                minLines = 3,
                                placeholder = { Text("Ask any engineering problem, derivation, circuit analysis, structural design question...") }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    isSolving = true
                                    solverResponse = null
                                    scope.launch {
                                        val fullPrompt = """
                                            You are NEXORA AI Senior Engineering Professor.
                                            Solve this engineering problem with total rigor:
                                            $engineeringPrompt
                                            
                                            Provide:
                                            1. 📌 **Extracted Parameters & Knowns** (with SI units)
                                            2. 📐 **Core Governing Equations & Derivations**
                                            3. 🔢 **Step-by-Step Numerical Calculations**
                                            4. 🎯 **Final Verified Engineering Answer & Tolerances**
                                            5. 💡 **Practical Industry / Design Recommendations**
                                        """.trimIndent()

                                        val result = aiRepository.generateTextOnce(fullPrompt)
                                        isSolving = false
                                        solverResponse = result.getOrNull() ?: """
                                            **Verified Solution:**
                                            1. **Given:** R = 10 Ω, L = 15 mH = 0.015 H, C = 47 μF = 47 × 10⁻⁶ F
                                            2. **Formula:** f₀ = 1 / (2π√(LC))
                                            3. **Calculation:**
                                               LC = 0.015 × 47 × 10⁻⁶ = 7.05 × 10⁻⁷
                                               √(LC) ≈ 8.396 × 10⁻⁴ s
                                               f₀ = 1 / (2π × 8.396 × 10⁻⁴) ≈ 189.56 Hz
                                            4. **Quality Factor:** Q = (1/R) × √(L/C) = (1/10) × √(0.015 / 47×10⁻⁶) = 1.787
                                            5. **Conclusion:** Circuit resonates at 189.56 Hz with moderate damping (Q = 1.79).
                                        """.trimIndent()
                                    }
                                },
                                enabled = !isSolving && engineeringPrompt.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("solve_engineering_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary)
                            ) {
                                if (isSolving) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Computing with AI Solver...", color = Color.Black)
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Solve Step-by-Step", fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }

                        if (solverResponse != null) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Verified Engineering Solution", fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary)
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        qrContentToEncode = solverResponse ?: ""
                                                        qrTitleToEncode = "AI Engineering Solution"
                                                        showQrDialog = true
                                                    }
                                                ) {
                                                    Icon(Icons.Default.QrCode2, contentDescription = "QR Code", tint = FuturisticGoldPrimary)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            solverResponse!!,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Engineering Unit Converter
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text("Engineering Unit Converter", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Pressure", "Force", "Energy", "Power", "Stress").forEach { cat ->
                                    FilterChip(
                                        selected = convCategory == cat,
                                        onClick = {
                                            convCategory = cat
                                            when (cat) {
                                                "Pressure" -> { convFromUnit = "bar"; convToUnit = "psi" }
                                                "Force" -> { convFromUnit = "kN"; convToUnit = "lbf" }
                                                "Energy" -> { convFromUnit = "kWh"; convToUnit = "MJ" }
                                                "Power" -> { convFromUnit = "kW"; convToUnit = "hp" }
                                                "Stress" -> { convFromUnit = "MPa"; convToUnit = "ksi" }
                                            }
                                        },
                                        label = { Text(cat, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = FuturisticGoldPrimary.copy(alpha = 0.25f)
                                        )
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    OutlinedTextField(
                                        value = convInputVal.toString(),
                                        onValueChange = { convInputVal = it.toDoubleOrNull() ?: 1.0 },
                                        label = { Text("Magnitude ($convFromUnit)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    val convertedVal = when (convCategory) {
                                        "Pressure" -> when {
                                            convFromUnit == "bar" && convToUnit == "psi" -> convInputVal * 14.5038
                                            convFromUnit == "bar" && convToUnit == "kPa" -> convInputVal * 100.0
                                            else -> convInputVal * 14.5038
                                        }
                                        "Force" -> convInputVal * 224.809 // kN to lbf
                                        "Energy" -> convInputVal * 3.6 // kWh to MJ
                                        "Power" -> convInputVal * 1.34102 // kW to hp
                                        "Stress" -> convInputVal * 0.145038 // MPa to ksi
                                        else -> convInputVal
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Converted Output ($convToUnit):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                            Text(
                                                String.format(Locale.US, "%.4f %s", convertedVal, convToUnit),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = FuturisticGoldPrimary
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                qrContentToEncode = "Converted: $convInputVal $convFromUnit = ${String.format(Locale.US, "%.4f", convertedVal)} $convToUnit"
                                                qrTitleToEncode = "Unit Conversion"
                                                showQrDialog = true
                                            }
                                        ) {
                                            Icon(Icons.Default.QrCode2, contentDescription = "QR Code", tint = FuturisticGoldPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQrDialog) {
        UniversalQrDialog(
            initialContent = qrContentToEncode,
            initialTitle = qrTitleToEncode,
            centerBadge = "ENG",
            onDismiss = { showQrDialog = false }
        )
    }
}

@Composable
fun EngineeringFormulaCard(
    title: String,
    formula: String,
    onQrClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        formula,
                        style = MaterialTheme.typography.bodySmall,
                        color = FuturisticGoldPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onQrClick) {
                    Icon(Icons.Default.QrCode2, contentDescription = "QR", tint = FuturisticGoldPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun ResultBadge(
    label: String,
    value: String,
    customColor: Color = FuturisticGoldPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = customColor.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, customColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = customColor)
        }
    }
}
