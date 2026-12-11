package com.example.ui.screens.create

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.NexoraToolsCoreEngine
import com.example.tools.NexoraToolsVaultStore
import com.example.tools.ToolConsoleId
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import java.io.File
import java.util.Locale

private fun consoleIcon(id: ToolConsoleId): ImageVector = when (id) {
    ToolConsoleId.CONVERT -> Icons.Rounded.SwapHoriz
    ToolConsoleId.CALCULATOR -> Icons.Rounded.Calculate
    ToolConsoleId.MONEY_FINANCE -> Icons.Rounded.AccountBalance
    ToolConsoleId.DATES_TIME -> Icons.Rounded.CalendarMonth
    ToolConsoleId.PDF -> Icons.Rounded.PictureAsPdf
    ToolConsoleId.IMAGES -> Icons.Rounded.Image
    ToolConsoleId.SCAN_READ -> Icons.Rounded.DocumentScanner
    ToolConsoleId.QR_BARCODES -> Icons.Rounded.QrCode2
    ToolConsoleId.TEXT_DEV -> Icons.Rounded.Code
    ToolConsoleId.PASSWORDS_SAFETY -> Icons.Rounded.Security
    ToolConsoleId.FILES_BATCH -> Icons.Rounded.FolderZip
    ToolConsoleId.VIDEO -> Icons.Rounded.VideoLibrary
    ToolConsoleId.COLOUR -> Icons.Rounded.Palette
    ToolConsoleId.ON_CHAIN -> Icons.Rounded.Link
    ToolConsoleId.TRADING_MATHS -> Icons.Rounded.ShowChart
}

private fun consoleGradient(id: ToolConsoleId): List<Color> = when (id) {
    ToolConsoleId.CONVERT -> listOf(NexarvisSuccess, NexarvisCyan)
    ToolConsoleId.CALCULATOR -> listOf(NexarvisPrimaryBlue, NexarvisCyan)
    ToolConsoleId.MONEY_FINANCE -> listOf(NexarvisSuccess, NexarvisPrimaryBlue)
    ToolConsoleId.DATES_TIME -> listOf(NexarvisCyan, NexarvisViolet)
    ToolConsoleId.PDF -> listOf(NexarvisPrimaryBlue, NexarvisViolet)
    ToolConsoleId.IMAGES -> listOf(NexarvisCyan, NexarvisPrimaryBlue)
    ToolConsoleId.SCAN_READ -> listOf(NexarvisViolet, NexarvisPrimaryBlue)
    ToolConsoleId.QR_BARCODES -> listOf(NexarvisViolet, NexarvisCyan)
    ToolConsoleId.TEXT_DEV -> listOf(NexarvisPrimaryBlue, NexarvisCyan)
    ToolConsoleId.PASSWORDS_SAFETY -> listOf(NexarvisSuccess, NexarvisViolet)
    ToolConsoleId.FILES_BATCH -> listOf(NexarvisWarning, NexarvisPrimaryBlue)
    ToolConsoleId.VIDEO -> listOf(NexarvisViolet, NexarvisWarning)
    ToolConsoleId.COLOUR -> listOf(NexarvisCyan, NexarvisViolet)
    ToolConsoleId.ON_CHAIN -> listOf(NexarvisViolet, NexarvisCyan)
    ToolConsoleId.TRADING_MATHS -> listOf(NexarvisSuccess, NexarvisCyan)
}

@Composable
fun NexoraToolsSuiteSection(
    onOpenLegacyQuickTool: (StudioQuickToolType) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vaultStore = remember(context) {
        NexoraToolsVaultStore(File(context.filesDir, "nexora_tools_vault.json"))
    }
    var vaultState by remember { mutableStateOf(vaultStore.load()) }

    var omnibarQuery by remember { mutableStateOf("") }
    var droppedFileName by remember { mutableStateOf("") }
    var suggestedConsoles by remember { mutableStateOf<List<ToolConsoleId>>(emptyList()) }
    var viewMode by remember { mutableIntStateOf(0) } // 0 = 15 Consoles View, 1 = A-Z Directory

    var activeConsole by remember { mutableStateOf<ToolConsoleId?>(null) }
    var activeConsoleModeIdx by remember { mutableIntStateOf(0) }
    var showCheckReceipt by remember { mutableStateOf(false) }
    var showChainTools by remember { mutableStateOf(false) }
    var showLocalVault by remember { mutableStateOf(false) }

    val anyFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            var name = "selected_file"
            val mime = context.contentResolver.getType(uri)
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && idx >= 0) {
                        name = cursor.getString(idx) ?: name
                    }
                }
            } catch (_: Exception) {
                // Use fallback name
            }
            droppedFileName = name
            suggestedConsoles = NexoraToolsCoreEngine.suggestConsolesForFile(name, mime)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "nexora_tools_local_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val instantMath = remember(omnibarQuery) {
        NexoraToolsCoreEngine.evaluateOmnibarInstant(omnibarQuery)
    }

    val filteredConsoles = remember(omnibarQuery) {
        val q = omnibarQuery.trim().removePrefix("/").lowercase(Locale.US)
        if (q.isEmpty()) ToolConsoleId.entries
        else ToolConsoleId.entries.filter { c ->
            c.title.lowercase(Locale.US).contains(q) ||
                c.subtitle.lowercase(Locale.US).contains(q) ||
                c.modes.any { it.lowercase(Locale.US).contains(q) }
        }
    }

    val azMatches = remember(omnibarQuery) {
        NexoraToolsCoreEngine.searchDirectory(omnibarQuery)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_quick_tools_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header + Pulsing Emerald Zero-Upload Privacy Banner
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEXORA TOOLS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NexarvisCyan,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Offline-First Utility Suite",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText
                    )
                }
                Text(
                    text = "${NexoraToolsCoreEngine.ALL_AZ_TOOLS.size} Tools",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisViolet,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NexarvisSuccess.copy(alpha = 0.13f),
                border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_tools_local_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(NexarvisSuccess)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Rounded.Lock, contentDescription = "Zero server upload", tint = NexarvisSuccess, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "100% On-Device • Zero Server Upload • Works Offline",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisSuccess,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. Signature 3 Header Workspaces: Check a Receipt • Chain File Tools • Local Vault
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolsHeaderPill(
                icon = Icons.Rounded.ReceiptLong,
                label = "Check a Receipt",
                accent = NexarvisSuccess,
                onClick = { showCheckReceipt = true },
                testTag = "tools_pill_check_receipt"
            )
            ToolsHeaderPill(
                icon = Icons.Rounded.AccountTree,
                label = "Chain File Tools",
                accent = NexarvisCyan,
                onClick = { showChainTools = true },
                testTag = "tools_pill_chain"
            )
            ToolsHeaderPill(
                icon = Icons.Rounded.Inventory2,
                label = "Local Vault (${vaultState.receipts.size})",
                accent = NexarvisViolet,
                onClick = { showLocalVault = true },
                testTag = "tools_pill_vault"
            )
        }

        // 3. `/` Universal Smart Input Bar (Omnibar: Live Math + File Drop Auto-Suggest + Real-Time Search)
        OutlinedTextField(
            value = omnibarQuery,
            onValueChange = { omnibarQuery = it },
            placeholder = {
                Text("/ Type \"5 km in miles\", \"100 USD to INR\", or search 15 consoles...", fontSize = 11.5.sp)
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NexarvisPrimaryBlue.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .clickable { anyFilePicker.launch(arrayOf("*/*")) }
                        .testTag("tools_omnibar_file_drop")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = "Pick any file for smart tool suggestions", tint = NexarvisCyan, modifier = Modifier.size(13.dp))
                        Text("File", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tools_universal_omnibar"),
            shape = RoundedCornerShape(14.dp),
            colors = toolsModalFieldColors()
        )

        // Live Omnibar Instant Math Card
        instantMath?.let { res ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NexarvisCyan.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        activeConsole = res.targetConsole
                        activeConsoleModeIdx = res.targetModeIndex
                    }
                    .testTag("tools_omnibar_instant_result")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(res.expression, fontSize = 11.sp, color = NexarvisSecondaryText)
                        Text(
                            res.answer,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisCyan,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                        Text(res.detail, fontSize = 10.sp, color = NexarvisSuccess)
                    }
                    Text("Open →", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                }
            }
        }

        // File-Drop Smart Console Suggestions
        if (droppedFileName.isNotBlank() && suggestedConsoles.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Matched tools for \"$droppedFileName\" (0 bytes uploaded):",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisViolet
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        suggestedConsoles.forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = NexarvisPrimaryBlue,
                                modifier = Modifier.clickable {
                                    activeConsole = c
                                    activeConsoleModeIdx = 0
                                }
                            ) {
                                Text(c.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }
        }

        // 4. Segmented View Switcher: "15 Consoles View" vs "All Tools (A–Z Directory)"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(NexarvisSurface)
                .border(1.dp, NexarvisBorder, RoundedCornerShape(13.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple(0, "15 Consoles View", Icons.Rounded.Apps),
                Triple(1, "All Tools (A–Z)", Icons.Rounded.SortByAlpha)
            ).forEach { (idx, label, icon) ->
                val selected = viewMode == idx
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) NexarvisPrimaryBlue else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewMode = idx }
                        .testTag(if (idx == 0) "tools_view_consoles" else "tools_view_az")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = if (selected) Color.White else NexarvisSecondaryText, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else NexarvisSecondaryText)
                    }
                }
            }
        }

        // 5. Animated Content: 15 Interactive Consoles Grid OR Alphabetical A-Z Directory
        AnimatedContent(
            targetState = viewMode,
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)))
                    .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
            },
            label = "nexora_tools_view_mode"
        ) { mode ->
            if (mode == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredConsoles.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { console ->
                                ToolConsoleGridCard(
                                    console = console,
                                    onClick = {
                                        activeConsole = console
                                        activeConsoleModeIdx = 0
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.testTag("tools_az_directory_list")) {
                    Text(
                        "${azMatches.size} alphabetical utilities across 15 offline consoles",
                        fontSize = 11.sp,
                        color = NexarvisMutedText,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                    azMatches.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NexarvisSurface,
                            border = BorderStroke(1.dp, NexarvisBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeConsole = entry.consoleId
                                    activeConsoleModeIdx = entry.modeIndex
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                    Text(entry.consoleId.title, fontSize = 10.sp, color = NexarvisSecondaryText)
                                }
                                Surface(shape = RoundedCornerShape(7.dp), color = NexarvisSurfaceElevated) {
                                    Text(
                                        entry.categoryLabel,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NexarvisCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Active Console Modal
    activeConsole?.let { console ->
        NexoraToolConsoleHostDialog(
            consoleId = console,
            initialModeIndex = activeConsoleModeIdx,
            onReceiptCreated = { receipt, fileEntry ->
                vaultState = vaultStore.recordReceipt(receipt, fileEntry)
            },
            onOpenLegacyQuickTool = onOpenLegacyQuickTool,
            onDismiss = { activeConsole = null }
        )
    }

    if (showCheckReceipt) {
        CheckReceiptModalDialog(
            vault = vaultState,
            onDismiss = { showCheckReceipt = false }
        )
    }

    if (showChainTools) {
        ChainFileToolsModalDialog(
            onReceiptCreated = { receipt, fileEntry ->
                vaultState = vaultStore.recordReceipt(receipt, fileEntry)
            },
            onSaveRecipe = { recipe ->
                val next = vaultState.copy(savedChains = listOf(recipe) + vaultState.savedChains)
                vaultState = next
                vaultStore.save(next)
            },
            onDismiss = { showChainTools = false }
        )
    }

    if (showLocalVault) {
        LocalVaultModalDialog(
            vault = vaultState,
            onClearReceipts = {
                val next = vaultState.copy(receipts = emptyList(), recentFiles = emptyList())
                vaultState = next
                vaultStore.save(next)
            },
            onDismiss = { showLocalVault = false }
        )
    }
}

@Composable
private fun ToolsHeaderPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
        }
    }
}

@Composable
private fun ToolConsoleGridCard(
    console: ToolConsoleId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val grad = consoleGradient(console)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, NexarvisBorder),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("tools_card_${console.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(grad)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(consoleIcon(console), contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Surface(shape = RoundedCornerShape(6.dp), color = NexarvisSurfaceElevated) {
                    Text(
                        console.badge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                console.title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = NexarvisWhiteText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                console.subtitle,
                fontSize = 10.sp,
                color = NexarvisSecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.5.sp
            )
        }
    }
}
