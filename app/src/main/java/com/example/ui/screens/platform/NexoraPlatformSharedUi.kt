package com.example.ui.screens.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NEXORA_DIVISION_DESTINATIONS
import com.example.ui.components.NexoraBrandedBackground
import com.example.ui.components.NexoraDrawerSheetContent
import com.example.ui.components.QuantumBottomNavBar
import com.example.ui.components.QuantumNavigationRail
import com.example.ui.components.QuantumWindowSize
import com.example.ui.components.quantumWindowSizeForWidth
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexoraDivisionScaffold(
    title: String,
    badgeLabel: String,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    badgeColor: Color = SwissPrimaryBlue,
    userName: String? = null,
    userEmail: String? = null,
    showBackOverride: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NexoraDrawerSheetContent(
                currentRoute = currentRoute,
                userName = userName,
                userEmail = userEmail,
                onNavigate = onNavigate,
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val windowSize = quantumWindowSizeForWidth(maxWidth)
            val isCompact = windowSize == QuantumWindowSize.COMPACT

            NexoraBrandedBackground {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (!isCompact) {
                        QuantumNavigationRail(
                            currentRoute = currentRoute,
                            onNavigate = onNavigate,
                            onOpenAllTools = { scope.launch { drawerState.open() } }
                        )
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Color.Transparent,
                        topBar = {
                            Column {
                                CenterAlignedTopAppBar(
                                    title = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = title,
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = SwissTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = badgeLabel,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 0.85.sp,
                                                color = badgeColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    navigationIcon = {
                                        if (showBackOverride) {
                                            IconButton(
                                                onClick = onBack,
                                                modifier = Modifier.testTag("division_back_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Back",
                                                    tint = SwissTextPrimary
                                                )
                                            }
                                        } else if (isCompact) {
                                            IconButton(
                                                onClick = { scope.launch { drawerState.open() } },
                                                modifier = Modifier.testTag("division_slidebar_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Menu,
                                                    contentDescription = "Open NEXORA Slidebar",
                                                    tint = SwissTextPrimary
                                                )
                                            }
                                        } else {
                                            IconButton(
                                                onClick = onBack,
                                                modifier = Modifier.testTag("division_back_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Back",
                                                    tint = SwissTextPrimary
                                                )
                                            }
                                        }
                                    },
                                    actions = actions,
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                                )

                                // Compact persistent 5-division quick switcher strip on mobile phones
                                if (isCompact && !showBackOverride) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(SwissSurface.copy(alpha = 0.92f))
                                            .horizontalScroll(rememberScrollState())
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NEXORA_DIVISION_DESTINATIONS.forEach { dest ->
                                            val active = currentRoute == dest.route
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (active) SwissBlueWash else SwissSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (active) SwissPrimaryBlue.copy(alpha = 0.45f) else SwissBorder
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable { if (!active) onNavigate(dest.route) }
                                                    .testTag("division_quick_switch_${dest.route}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (active) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = null,
                                                        tint = if (active) SwissPrimaryBlue else SwissTextSecondary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = dest.label,
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (active) SwissPrimaryBlue else SwissTextSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                }
                            }
                        },
                        bottomBar = {
                            if (isCompact) {
                                QuantumBottomNavBar(
                                    currentRoute = currentRoute,
                                    onNavigate = onNavigate
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 820.dp)
                            ) {
                                content(PaddingValues(horizontal = 16.dp, vertical = 10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NexoraDivisionTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    accentColor: Color = SwissPrimaryBlue,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (selected) accentColor else SwissSurface,
                border = BorderStroke(1.dp, if (selected) accentColor else SwissBorder),
                shadowElevation = if (selected) 3.dp else 0.dp,
                modifier = Modifier
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onSelect(idx) }
                    .testTag("division_tab_${label.lowercase().replace(" ", "_")}")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else SwissTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun NexoraSwissCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SwissBorder,
    containerColor: Color = SwissSurface,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, com.example.ui.theme.Nexarvis3DBevelBorderGradient),
        shadowElevation = 10.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(com.example.ui.theme.Nexarvis3DCardSurfaceGradient)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(com.example.ui.theme.Nexarvis3DWhiteGlowHighlight)
            )
            content()
        }
    }
}

@Composable
fun NexoraSectionBanner(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    subtitle: String,
    accentColor: Color = SwissPrimaryBlue
) {
    NexoraSwissCard(
        borderColor = accentColor.copy(alpha = 0.25f),
        containerColor = SwissSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.12f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = eyebrow,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwissTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    color = SwissTextSecondary
                )
            }
        }
    }
}

@Composable
fun nexoraInputColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SwissPrimaryBlue,
    unfocusedBorderColor = SwissBorder,
    focusedContainerColor = SwissSurface,
    unfocusedContainerColor = SwissSurfaceSubtle.copy(alpha = 0.55f),
    focusedTextColor = SwissTextPrimary,
    unfocusedTextColor = SwissTextPrimary,
    focusedLabelColor = SwissPrimaryBlue,
    unfocusedLabelColor = SwissTextSecondary
)

fun writeLocalPdfDocument(
    context: Context,
    targetUri: Uri,
    title: String,
    subtitle: String,
    bodyLines: List<String>
): Result<Unit> = runCatching {
    val pdf = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val titlePaint = Paint().apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textSize = 18f
        color = android.graphics.Color.parseColor("#141B2D")
        isAntiAlias = true
    }
    val subPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textSize = 10f
        color = android.graphics.Color.parseColor("#315BDB")
        isAntiAlias = true
    }
    val bodyPaint = Paint().apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textSize = 11.5f
        color = android.graphics.Color.parseColor("#1F2937")
        isAntiAlias = true
    }

    val wrapped = mutableListOf<String>()
    bodyLines.forEach { raw ->
        if (raw.isBlank()) {
            wrapped += ""
        } else {
            val words = raw.split(" ")
            var line = ""
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (bodyPaint.measureText(candidate) <= pageWidth - 88f) {
                    line = candidate
                } else {
                    if (line.isNotEmpty()) wrapped += line
                    line = word
                }
            }
            if (line.isNotEmpty()) wrapped += line
        }
    }

    var pageNumber = 1
    var index = 0
    while (index < wrapped.size || pageNumber == 1) {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        var y = 52f
        if (pageNumber == 1) {
            canvas.drawText(title, 44f, y, titlePaint)
            y += 18f
            canvas.drawText(subtitle, 44f, y, subPaint)
            y += 24f
        }
        while (index < wrapped.size && y < pageHeight - 54f) {
            canvas.drawText(wrapped[index], 44f, y, bodyPaint)
            y += 16.5f
            index++
        }
        canvas.drawText("NEXORA Platform · Page $pageNumber", 44f, pageHeight - 24f, subPaint)
        pdf.finishPage(page)
        pageNumber++
        if (index >= wrapped.size) break
    }

    context.contentResolver.openOutputStream(targetUri)?.use { out ->
        pdf.writeTo(out)
    } ?: error("Unable to open output stream for PDF")
    pdf.close()
}

fun inspectLocalPdfPreview(
    context: Context,
    sourceUri: Uri
): Result<Pair<Int, Bitmap?>> = runCatching {
    val pfd = context.contentResolver.openFileDescriptor(sourceUri, "r")
        ?: error("Unable to open selected PDF")
    pfd.use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            val count = renderer.pageCount
            val preview = if (count > 0) {
                renderer.openPage(0).use { page ->
                    val targetW = 480
                    val targetH = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * targetW).toInt().coerceIn(220, 720)
                    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    canvas.drawColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                }
            } else {
                null
            }
            count to preview
        }
    }
}

fun mergeLocalPdfDocuments(
    context: Context,
    sourceUris: List<Uri>,
    targetUri: Uri
): Result<Int> = runCatching {
    val outPdf = PdfDocument()
    var outPageNumber = 1
    try {
        for (srcUri in sourceUris) {
            val pfd = context.contentResolver.openFileDescriptor(srcUri, "r") ?: continue
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    for (i in 0 until renderer.pageCount) {
                        renderer.openPage(i).use { page ->
                            val w = page.width.coerceAtLeast(100)
                            val h = page.height.coerceAtLeast(100)
                            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                            Canvas(bmp).drawColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)

                            val pageInfo = PdfDocument.PageInfo.Builder(w, h, outPageNumber++).create()
                            val outPage = outPdf.startPage(pageInfo)
                            outPage.canvas.drawBitmap(bmp, 0f, 0f, null)
                            outPdf.finishPage(outPage)
                            bmp.recycle()
                        }
                    }
                }
            }
        }
        val writtenPages = outPageNumber - 1
        if (writtenPages <= 0) error("No readable pages found in selected PDFs")
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            outPdf.writeTo(out)
        } ?: error("Unable to open output stream for merged PDF")
        writtenPages
    } finally {
        outPdf.close()
    }
}

fun splitLocalPdfDocument(
    context: Context,
    sourceUri: Uri,
    startPage1Based: Int,
    endPage1Based: Int,
    targetUri: Uri
): Result<Int> = runCatching {
    val pfd = context.contentResolver.openFileDescriptor(sourceUri, "r")
        ?: error("Unable to open source PDF")
    val outPdf = PdfDocument()
    var exported = 0
    try {
        pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                val maxIdx = (renderer.pageCount - 1).coerceAtLeast(0)
                val fromIdx = (startPage1Based - 1).coerceIn(0, maxIdx)
                val toIdx = (endPage1Based - 1).coerceIn(fromIdx, maxIdx)
                for (i in fromIdx..toIdx) {
                    renderer.openPage(i).use { page ->
                        val w = page.width.coerceAtLeast(100)
                        val h = page.height.coerceAtLeast(100)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        Canvas(bmp).drawColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)

                        val pageInfo = PdfDocument.PageInfo.Builder(w, h, ++exported).create()
                        val outPage = outPdf.startPage(pageInfo)
                        outPage.canvas.drawBitmap(bmp, 0f, 0f, null)
                        outPdf.finishPage(outPage)
                        bmp.recycle()
                    }
                }
            }
        }
        if (exported <= 0) error("No pages extracted")
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            outPdf.writeTo(out)
        } ?: error("Unable to open output stream for split PDF")
        exported
    } finally {
        outPdf.close()
    }
}
