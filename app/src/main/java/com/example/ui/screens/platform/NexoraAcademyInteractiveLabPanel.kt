package com.example.ui.screens.platform

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AcademyProgressEntity
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import java.util.Locale
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt

@Immutable
data class PeriodicElementSpec(
    val atomicNumber: Int,
    val symbol: String,
    val name: String,
    val atomicMass: String,
    val category: String,
    val phase: String,
    val config: String,
    val realWorldUse: String
)

val academyPeriodicElements = listOf(
    PeriodicElementSpec(1, "H", "Hydrogen", "1.008 u", "Nonmetal", "Gas", "1s¹", "Fuel cells, ammonia synthesis, stellar fusion"),
    PeriodicElementSpec(2, "He", "Helium", "4.0026 u", "Noble Gas", "Gas", "1s²", "MRI superconducting magnets, cryogenics"),
    PeriodicElementSpec(3, "Li", "Lithium", "6.94 u", "Alkali Metal", "Solid", "[He] 2s¹", "Rechargeable EV & smartphone batteries"),
    PeriodicElementSpec(6, "C", "Carbon", "12.011 u", "Nonmetal", "Solid", "[He] 2s² 2p²", "Organic molecules, graphene, steel alloys"),
    PeriodicElementSpec(7, "N", "Nitrogen", "14.007 u", "Nonmetal", "Gas", "[He] 2s² 2p³", "78% of Earth's air, fertilizers, amino acids"),
    PeriodicElementSpec(8, "O", "Oxygen", "15.999 u", "Nonmetal", "Gas", "[He] 2s² 2p⁴", "Cellular respiration, combustion, rocket oxidizer"),
    PeriodicElementSpec(10, "Ne", "Neon", "20.180 u", "Noble Gas", "Gas", "[He] 2s² 2p⁶", "High-voltage gas-discharge lamps & lasers"),
    PeriodicElementSpec(11, "Na", "Sodium", "22.990 u", "Alkali Metal", "Solid", "[Ne] 3s¹", "Nerve impulse conduction, NaCl electrolytes"),
    PeriodicElementSpec(12, "Mg", "Magnesium", "24.305 u", "Alkaline Earth", "Solid", "[Ne] 3s²", "Chlorophyll core, aerospace light alloys"),
    PeriodicElementSpec(14, "Si", "Silicon", "28.085 u", "Metalloid", "Solid", "[Ne] 3s² 3p²", "Semiconductor microchips & solar photovoltaics"),
    PeriodicElementSpec(17, "Cl", "Chlorine", "35.45 u", "Halogen", "Gas", "[Ne] 3s² 3p⁵", "Water purification, PVC polymers, table salt"),
    PeriodicElementSpec(18, "Ar", "Argon", "39.948 u", "Noble Gas", "Gas", "[Ne] 3s² 3p⁶", "Inert shielding gas for welding & bulbs"),
    PeriodicElementSpec(19, "K", "Potassium", "39.098 u", "Alkali Metal", "Solid", "[Ar] 4s¹", "Plant nutrition & cellular membrane potential"),
    PeriodicElementSpec(20, "Ca", "Calcium", "40.078 u", "Alkaline Earth", "Solid", "[Ar] 4s²", "Bone mineralization, muscle contraction, cement"),
    PeriodicElementSpec(26, "Fe", "Iron", "55.845 u", "Transition Metal", "Solid", "[Ar] 3d⁶ 4s²", "Hemoglobin oxygen transport, structural steel"),
    PeriodicElementSpec(29, "Cu", "Copper", "63.546 u", "Transition Metal", "Solid", "[Ar] 3d¹⁰ 4s¹", "Electrical wiring, motors, heat exchangers"),
    PeriodicElementSpec(47, "Ag", "Silver", "107.87 u", "Transition Metal", "Solid", "[Kr] 4d¹⁰ 5s¹", "Highest electrical conductivity, optics, solar"),
    PeriodicElementSpec(79, "Au", "Gold", "196.97 u", "Transition Metal", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s¹", "Corrosion-free electronics & infrared shielding"),
    PeriodicElementSpec(92, "U", "Uranium", "238.03 u", "Actinide", "Solid", "[Rn] 5f³ 6d¹ 7s²", "Nuclear fission power & radiometric dating")
)

fun computeKinematics(initialVelocity: Double, acceleration: Double, timeSeconds: Double): Pair<Double, Double> {
    val finalV = initialVelocity + acceleration * timeSeconds
    val displacement = initialVelocity * timeSeconds + 0.5 * acceleration * timeSeconds * timeSeconds
    return finalV to displacement
}

fun computeOhmsLaw(voltage: Double, resistance: Double): Pair<Double, Double> {
    val safeR = if (resistance <= 0.0) 1.0 else resistance
    val current = voltage / safeR
    val power = voltage * current
    return current to power
}

fun computeGeometryMetrics(shape: String, paramA: Double, paramB: Double): String {
    val a = paramA.coerceAtLeast(0.0)
    val b = paramB.coerceAtLeast(0.0)
    return when (shape) {
        "Circle" -> String.format(Locale.US, "Radius r = %.2f\nArea = πr² = %.4f\nCircumference = 2πr = %.4f", a, PI * a * a, 2 * PI * a)
        "Sphere" -> String.format(Locale.US, "Radius r = %.2f\nVolume = (4/3)πr³ = %.4f\nSurface Area = 4πr² = %.4f", a, (4.0 / 3.0) * PI * a.pow(3), 4 * PI * a * a)
        "Cylinder" -> String.format(Locale.US, "Radius r = %.2f, Height h = %.2f\nVolume = πr²h = %.4f\nTotal Surface Area = %.4f", a, b, PI * a * a * b, 2 * PI * a * (a + b))
        else -> {
            val hyp = sqrt(a * a + b * b)
            String.format(Locale.US, "Legs a = %.2f, b = %.2f\nHypotenuse c = %.4f\nArea = ½ab = %.4f | Perimeter = %.4f", a, b, hyp, 0.5 * a * b, a + b + hyp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyInteractiveLabsSection(
    progressList: List<AcademyProgressEntity>,
    totalBooksCount: Int,
    totalPapersCount: Int
) {
    val booksStarted = remember(progressList) { progressList.count { it.itemType == "BOOK" && it.progressPercent > 0 } }
    val booksCompleted = remember(progressList) { progressList.count { it.itemType == "BOOK" && it.progressPercent >= 100 } }
    val savedOffline = remember(progressList) { progressList.count { it.isSavedOffline } }
    val avgScore = remember(progressList) {
        val scores = progressList.mapNotNull { it.lastScorePercent }
        if (scores.isEmpty()) null else scores.average().toInt()
    }

    // Periodic Table Explorer state
    var elementFilter by remember { mutableStateOf("All") }
    var selectedElement by remember { mutableStateOf(academyPeriodicElements[3]) } // Carbon default
    val elementCategories = listOf("All", "Nonmetal", "Noble Gas", "Alkali Metal", "Transition Metal", "Metalloid")
    val filteredElements = remember(elementFilter) {
        if (elementFilter == "All") academyPeriodicElements
        else academyPeriodicElements.filter { it.category == elementFilter }
    }

    // Physics Formula Workbench state
    var uInput by remember { mutableStateOf("10") }
    var aInput by remember { mutableStateOf("9.8") }
    var tInput by remember { mutableStateOf("4") }

    var vInput by remember { mutableStateOf("12") }
    var rInput by remember { mutableStateOf("4") }

    // Geometry Visualizer state
    var selectedShape by remember { mutableStateOf("Right Triangle") }
    var dimA by remember { mutableStateOf("6") }
    var dimB by remember { mutableStateOf("8") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Student Learning Dashboard Card
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.School, contentDescription = null, tint = SwissPrimaryBlue, modifier = Modifier.size(20.dp))
                    Text("Student Learning Dashboard", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.5.sp, color = SwissTextPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AcademyStatBox("BOOKS READ", "$booksCompleted / $totalBooksCount", SwissPrimaryBlue, Modifier.weight(1f))
                    AcademyStatBox("OFFLINE", "$savedOffline saved", SwissEmerald, Modifier.weight(1f))
                    AcademyStatBox("AVG QUIZ", avgScore?.let { "$it%" } ?: "—", SwissViolet, Modifier.weight(1f))
                }
                val masteryFraction = ((booksStarted + (avgScore ?: 0) / 25f) / (totalBooksCount.coerceAtLeast(1) + 4f)).coerceIn(0f, 1f)
                Text(
                    text = "Curriculum Mastery Progress · $booksStarted active books · $totalPapersCount mock papers available",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = SwissTextSecondary
                )
                LinearProgressIndicator(
                    progress = { masteryFraction },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                    color = SwissEmerald,
                    trackColor = SwissSurfaceSubtle
                )
            }
        }

        // Interactive Periodic Table Explorer
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = SwissViolet, modifier = Modifier.size(20.dp))
                    Text("Interactive Periodic Table Explorer", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    elementCategories.forEach { cat ->
                        FilterChip(
                            selected = elementFilter == cat,
                            onClick = { elementFilter = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredElements.forEach { el ->
                        val active = el.atomicNumber == selectedElement.atomicNumber
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SwissBlueWash else SwissSurfaceSubtle,
                            border = BorderStroke(1.dp, if (active) SwissPrimaryBlue else SwissBorder),
                            modifier = Modifier
                                .clickable { selectedElement = el }
                                .testTag("periodic_el_${el.symbol}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("${el.atomicNumber}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SwissTextSecondary)
                                Text(el.symbol, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (active) SwissPrimaryBlue else SwissTextPrimary)
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SwissSurfaceSubtle,
                    border = BorderStroke(1.dp, SwissPrimaryBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${selectedElement.atomicNumber} · ${selectedElement.name} (${selectedElement.symbol}) — ${selectedElement.category}",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = SwissPrimaryBlue
                        )
                        Text(
                            text = "Mass: ${selectedElement.atomicMass}  |  Phase: ${selectedElement.phase}  |  Config: ${selectedElement.config}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = SwissTextPrimary
                        )
                        Text(
                            text = "Applications: ${selectedElement.realWorldUse}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = SwissTextSecondary
                        )
                    }
                }
            }
        }

        // Physics & Geometry Formula Workbench
        NexoraSwissCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = SwissEmerald, modifier = Modifier.size(20.dp))
                    Text("Physics & Geometry Interactive Workbench", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                }

                Text("Kinematics: v = u + at  |  s = ut + ½at²", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissPrimaryBlue)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = uInput, onValueChange = { uInput = it }, label = { Text("u (m/s)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = aInput, onValueChange = { aInput = it }, label = { Text("a (m/s²)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = tInput, onValueChange = { tInput = it }, label = { Text("t (s)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                }
                val (finalV, dispS) = computeKinematics(uInput.toDoubleOrNull() ?: 0.0, aInput.toDoubleOrNull() ?: 0.0, tInput.toDoubleOrNull() ?: 0.0)
                Surface(shape = RoundedCornerShape(10.dp), color = SwissEmeraldWash, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = String.format(Locale.US, "Final Velocity v = %.2f m/s   |   Displacement s = %.2f m", finalV, dispS),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = SwissEmerald,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("Ohm's Law & Electrical Power: I = V/R  |  P = VI", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissAmber)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = vInput, onValueChange = { vInput = it }, label = { Text("Voltage (V)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rInput, onValueChange = { rInput = it }, label = { Text("Resistance (Ω)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                }
                val (amps, watts) = computeOhmsLaw(vInput.toDoubleOrNull() ?: 0.0, rInput.toDoubleOrNull() ?: 1.0)
                Surface(shape = RoundedCornerShape(10.dp), color = SwissBlueWash, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = String.format(Locale.US, "Current I = %.3f A   |   Power P = %.2f W", amps, watts),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = SwissPrimaryBlue,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("Geometry Visualizer", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissViolet)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Right Triangle", "Circle", "Cylinder", "Sphere").forEach { shape ->
                        FilterChip(
                            selected = selectedShape == shape,
                            onClick = { selectedShape = shape },
                            label = { Text(shape, fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dimA,
                        onValueChange = { dimA = it },
                        label = { Text(if (selectedShape == "Right Triangle") "Leg a" else "Radius r") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = nexoraInputColors(),
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedShape == "Right Triangle" || selectedShape == "Cylinder") {
                        OutlinedTextField(
                            value = dimB,
                            onValueChange = { dimB = it },
                            label = { Text(if (selectedShape == "Cylinder") "Height h" else "Leg b") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = nexoraInputColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                val geoResult = computeGeometryMetrics(selectedShape, dimA.toDoubleOrNull() ?: 0.0, dimB.toDoubleOrNull() ?: 0.0)
                Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                    Text(geoResult, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextPrimary, modifier = Modifier.padding(10.dp))
                }
            }
        }
    }
}

@Composable
private fun AcademyStatBox(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SwissSurfaceSubtle,
        border = BorderStroke(1.dp, SwissBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SwissTextSecondary)
            Text(value, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = accent)
        }
    }
}
