package com.example.ui.screens.platform

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import java.util.Locale

@Immutable
private data class RecentUnitConversion(
    val category: String,
    val fromUnit: String,
    val toUnit: String,
    val inputDisplay: String,
    val outputDisplay: String
)

private fun categoryIcon(category: String): ImageVector = when (category) {
    "Length" -> Icons.Default.Straighten
    "Mass" -> Icons.Default.Scale
    "Temperature" -> Icons.Default.Thermostat
    "Area" -> Icons.Default.SquareFoot
    "Volume" -> Icons.Default.WaterDrop
    "Speed" -> Icons.Default.Speed
    "Data" -> Icons.Default.Storage
    "Time" -> Icons.Default.Schedule
    "Energy" -> Icons.Default.Bolt
    else -> Icons.Default.Straighten
}

@Composable
fun NexoraUnitConverterView(
    contentPadding: PaddingValues,
    initialCategory: String = "Length"
) {
    val context = LocalContext.current
    val deviceLocale = remember { Locale.getDefault() }

    var unitCategory by remember { mutableStateOf(if (initialCategory in NEXORA_UNIT_SPECS) initialCategory else "Length") }
    val specs = NEXORA_UNIT_SPECS[unitCategory].orEmpty()

    var fromUnit by remember(unitCategory) { mutableStateOf(specs.firstOrNull()?.name ?: "Meters") }
    var toUnit by remember(unitCategory) { mutableStateOf(specs.getOrElse(1) { specs.first() }.name) }
    var precision by remember { mutableIntStateOf(4) }

    var fromInput by remember { mutableStateOf("100") }
    var toInput by remember {
        val initVal = convertUnitValueWithFormula("Length", "Meters", "Kilometers", 100.0, deviceLocale).first
        mutableStateOf(formatLocalizedValue(initVal, 4, deviceLocale))
    }
    var lastEditedSource by remember { mutableStateOf("FROM") }
    var swapTurns by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapTurns * 180f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "unit_swap_rotation"
    )

    val recentConversions = remember { mutableStateListOf<RecentUnitConversion>() }

    // Synchronize bidirectional values cleanly when units, category, or precision change
    val parsedActiveValue = remember(fromInput, toInput, lastEditedSource, fromUnit, toUnit, unitCategory, precision) {
        if (lastEditedSource == "FROM") {
            val v = parseLocalizedDouble(fromInput, deviceLocale) ?: 0.0
            val (converted, formula) = convertUnitValueWithFormula(unitCategory, fromUnit, toUnit, v, deviceLocale)
            Triple(v, converted, formula)
        } else {
            val vTo = parseLocalizedDouble(toInput, deviceLocale) ?: 0.0
            val (convertedFrom, _) = convertUnitValueWithFormula(unitCategory, toUnit, fromUnit, vTo, deviceLocale)
            val (_, formula) = convertUnitValueWithFormula(unitCategory, fromUnit, toUnit, convertedFrom, deviceLocale)
            Triple(convertedFrom, vTo, formula)
        }
    }

    val effectiveFromNumeric = parsedActiveValue.first
    val effectiveToNumeric = parsedActiveValue.second
    val formulaReadout = parsedActiveValue.third

    val displayFromText = if (lastEditedSource == "FROM") fromInput else formatLocalizedValue(effectiveFromNumeric, precision, deviceLocale)
    val displayToText = if (lastEditedSource == "TO") toInput else formatLocalizedValue(effectiveToNumeric, precision, deviceLocale)

    val allUnitRows = remember(unitCategory, fromUnit, effectiveFromNumeric, precision) {
        convertAllUnitsInCategory(unitCategory, fromUnit, effectiveFromNumeric, precision, deviceLocale)
    }

    fun recordRecent(inDisplay: String, outDisplay: String) {
        val entry = RecentUnitConversion(unitCategory, fromUnit, toUnit, inDisplay, outDisplay)
        recentConversions.removeAll { it.category == entry.category && it.fromUnit == entry.fromUnit && it.toUnit == entry.toUnit && it.inputDisplay == entry.inputDisplay }
        recentConversions.add(0, entry)
        if (recentConversions.size > 5) recentConversions.removeAt(recentConversions.lastIndex)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .testTag("unit_converter_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Zero-network localized engine badge bar
        item(key = "unit_locale_bar") {
            NexoraSwissCard(borderColor = SwissEmerald.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(SwissEmerald)
                        )
                        Column {
                            Text(
                                text = "LOCALIZED ON-DEVICE ENGINE",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.7.sp,
                                color = SwissEmerald
                            )
                            Text(
                                text = "Locale ${deviceLocale.toLanguageTag().uppercase()} · 0 network calls",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = SwissTextSecondary
                            )
                        }
                    }

                    // Precision selector pills
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(2, 4, 6).forEach { p ->
                            val selected = precision == p
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) SwissPrimaryBlue else SwissSurfaceSubtle,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { precision = p }
                                    .testTag("unit_precision_$p")
                            ) {
                                Text(
                                    text = "${p}dp",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else SwissTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category rail (9 engineering & daily domains)
        item(key = "unit_categories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NEXORA_UNIT_SPECS.keys.forEach { cat ->
                    val active = unitCategory == cat
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) SwissPrimaryBlue else SwissSurface,
                        border = BorderStroke(1.dp, if (active) SwissPrimaryBlue else SwissBorder),
                        shadowElevation = if (active) 3.dp else 0.dp,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (unitCategory != cat) {
                                    unitCategory = cat
                                    lastEditedSource = "FROM"
                                }
                            }
                            .testTag("unit_cat_${cat.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                tint = if (active) Color.White else SwissPrimaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cat,
                                fontFamily = InterFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else SwissTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Bidirectional Neo-Swiss Converter Workbench Card
        item(key = "unit_workbench") {
            NexoraSwissCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick numeric presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "01 / TWO-WAY CONVERSION",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = SwissTextMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("1", "10", "100", "1000").forEach { preset ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SwissSurfaceSubtle,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            lastEditedSource = "FROM"
                                            fromInput = preset
                                        }
                                ) {
                                    Text(
                                        text = preset,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SwissPrimaryBlue,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // FROM block
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("FROM · $fromUnit", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SwissTextSecondary)
                            Surface(shape = RoundedCornerShape(8.dp), color = SwissBlueWash) {
                                Text(
                                    text = unitSymbolFor(unitCategory, fromUnit),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SwissPrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = displayFromText,
                            onValueChange = { next ->
                                lastEditedSource = "FROM"
                                fromInput = next
                            },
                            placeholder = { Text("Enter value", fontFamily = InterFontFamily) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = nexoraInputColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tools_unit_input")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            specs.forEach { spec ->
                                FilterChip(
                                    selected = fromUnit == spec.name,
                                    onClick = { fromUnit = spec.name },
                                    label = { Text("${spec.name} (${spec.symbol})", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SwissBlueWash,
                                        selectedLabelColor = SwissPrimaryBlue
                                    )
                                )
                            }
                        }
                    }

                    // Animated Swap Divider Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = SwissBorder)
                        Surface(
                            shape = CircleShape,
                            color = SwissPrimaryBlue,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val tmp = fromUnit
                                    fromUnit = toUnit
                                    toUnit = tmp
                                    swapTurns++
                                    lastEditedSource = "FROM"
                                    fromInput = displayFromText
                                }
                                .testTag("unit_swap_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = "Swap From and To Units",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .rotate(swapRotation)
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.weight(1f), color = SwissBorder)
                    }

                    // TO block (also directly editable for bidirectional calculation!)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TO · $toUnit", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SwissPrimaryBlue)
                            Surface(shape = RoundedCornerShape(8.dp), color = SwissEmeraldWash) {
                                Text(
                                    text = unitSymbolFor(unitCategory, toUnit),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SwissEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = displayToText,
                            onValueChange = { next ->
                                lastEditedSource = "TO"
                                toInput = next
                            },
                            placeholder = { Text("Result", fontFamily = InterFontFamily) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = nexoraInputColors(),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val copyText = "$displayToText ${unitSymbolFor(unitCategory, toUnit)}"
                                        copyToClipboard(context, "Converted Value", copyText)
                                        recordRecent(displayFromText, displayToText)
                                    },
                                    modifier = Modifier.testTag("unit_copy_result_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Converted Result", tint = SwissPrimaryBlue)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tools_unit_output")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            specs.forEach { spec ->
                                FilterChip(
                                    selected = toUnit == spec.name,
                                    onClick = { toUnit = spec.name },
                                    label = { Text("${spec.name} (${spec.symbol})", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SwissEmeraldWash,
                                        selectedLabelColor = SwissEmerald
                                    )
                                )
                            }
                        }
                    }

                    // Highlighted Formula & Copy Readout Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SwissBlueWash,
                        border = BorderStroke(1.dp, SwissPrimaryBlue.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "EXACT CONVERSION FORMULA",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SwissPrimaryBlue
                                )
                                Text(
                                    text = "$displayFromText ${unitSymbolFor(unitCategory, fromUnit)} = $displayToText ${unitSymbolFor(unitCategory, toUnit)}",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = SwissTextPrimary
                                )
                                Text(
                                    text = formulaReadout,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = SwissTextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SwissSurface,
                                border = BorderStroke(1.dp, SwissBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        recordRecent(displayFromText, displayToText)
                                        copyToClipboard(
                                            context,
                                            "Conversion",
                                            "$displayFromText ${unitSymbolFor(unitCategory, fromUnit)} = $displayToText ${unitSymbolFor(unitCategory, toUnit)}"
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = SwissPrimaryBlue, modifier = Modifier.size(14.dp))
                                    Text("Pin", fontFamily = InterFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = SwissPrimaryBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // All-Units Instant Reference Matrix
        item(key = "unit_matrix_header") {
            Text(
                text = "02 / ALL ${unitCategory.uppercase()} EQUIVALENTS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                color = SwissTextMuted,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        item(key = "unit_matrix_card") {
            NexoraSwissCard {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    allUnitRows.forEachIndexed { idx, row ->
                        val isTarget = row.spec.name == toUnit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isTarget) SwissBlueWash.copy(alpha = 0.55f) else Color.Transparent)
                                .clickable {
                                    toUnit = row.spec.name
                                    copyToClipboard(context, row.spec.name, "${row.formattedValue} ${row.spec.symbol}")
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isTarget) SwissPrimaryBlue else SwissSurfaceSubtle
                                ) {
                                    Text(
                                        text = row.spec.symbol,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTarget) Color.White else SwissTextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = row.spec.name,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isTarget) FontWeight.SemiBold else FontWeight.Medium,
                                    color = SwissTextPrimary
                                )
                            }
                            Text(
                                text = row.formattedValue,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isTarget) SwissPrimaryBlue else SwissTextPrimary
                            )
                        }
                        if (idx < allUnitRows.lastIndex) {
                            HorizontalDivider(color = SwissBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }

        // Pinned / Recent Session Conversions
        if (recentConversions.isNotEmpty()) {
            item(key = "unit_recent_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = SwissTextMuted, modifier = Modifier.size(15.dp))
                    Text(
                        text = "03 / RECENT SESSION CONVERSIONS",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        color = SwissTextMuted
                    )
                }
            }

            items(recentConversions) { rec ->
                NexoraSwissCard(
                    modifier = Modifier.clickable {
                        unitCategory = rec.category
                        fromUnit = rec.fromUnit
                        toUnit = rec.toUnit
                        lastEditedSource = "FROM"
                        fromInput = rec.inputDisplay
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = rec.category.uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                color = SwissPrimaryBlue
                            )
                            Text(
                                text = "${rec.inputDisplay} ${unitSymbolFor(rec.category, rec.fromUnit)} → ${rec.outputDisplay} ${unitSymbolFor(rec.category, rec.toUnit)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = SwissTextPrimary
                            )
                        }
                        Text(
                            text = "Restore",
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissPrimaryBlue
                        )
                    }
                }
            }
        }
    }
}
