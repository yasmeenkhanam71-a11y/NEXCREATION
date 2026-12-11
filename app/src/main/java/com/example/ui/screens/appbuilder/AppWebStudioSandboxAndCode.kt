package com.example.ui.screens.appbuilder

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.builder.BuilderCheckpoint
import com.example.builder.BuilderFile
import com.example.builder.ConsoleLogEntry
import com.example.builder.ConsoleSeverity
import com.example.builder.DiffLineType
import com.example.builder.NexoraAppBuilderBundler
import com.example.builder.ViewportPreset
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText

private class NexoraWebConsoleBridge(
    private val onReceiveLog: (ConsoleSeverity, String, String) -> Unit
) {
    @JavascriptInterface
    fun onLog(level: String, message: String, source: String) {
        val severity = when (level.uppercase()) {
            "ERROR" -> ConsoleSeverity.ERROR
            "WARN" -> ConsoleSeverity.WARN
            else -> ConsoleSeverity.INFO
        }
        onReceiveLog(severity, message, source)
    }
}

/**
 * Live interactive WebView Sandbox with Device Viewport Switcher (390px / 768px / 100%),
 * Orientation Rotation, Reload, Fullscreen, and Screenshot capture.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BuilderLivePreviewPane(
    assembledHtml: String,
    reloadNonce: Int,
    viewport: ViewportPreset,
    isLandscape: Boolean,
    showCodeModeToggle: Boolean,
    isCodeModeActive: Boolean,
    onToggleCodeMode: (Boolean) -> Unit,
    onSelectViewport: (ViewportPreset) -> Unit,
    onToggleOrientation: () -> Unit,
    onReload: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onCaptureScreenshot: (Bitmap) -> Unit,
    onConsoleLog: (ConsoleSeverity, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF060A14))
    ) {
        // Preview Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NexarvisSurface)
                .border(0.5.dp, NexarvisBorder)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showCodeModeToggle) {
                ToolbarPill(
                    label = "Preview",
                    icon = Icons.Default.Visibility,
                    selected = !isCodeModeActive,
                    onClick = { onToggleCodeMode(false) }
                )
                ToolbarPill(
                    label = "Code",
                    icon = Icons.Default.Code,
                    selected = isCodeModeActive,
                    onClick = { onToggleCodeMode(true) }
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            // Viewport Switcher
            ToolbarIconChip(
                icon = Icons.Default.Smartphone,
                contentDescription = "Mobile 390px",
                selected = viewport == ViewportPreset.MOBILE,
                onClick = { onSelectViewport(ViewportPreset.MOBILE) },
                tag = "builder_viewport_mobile"
            )
            ToolbarIconChip(
                icon = Icons.Default.TabletMac,
                contentDescription = "Tablet 768px",
                selected = viewport == ViewportPreset.TABLET,
                onClick = { onSelectViewport(ViewportPreset.TABLET) },
                tag = "builder_viewport_tablet"
            )
            ToolbarIconChip(
                icon = Icons.Default.DesktopWindows,
                contentDescription = "Desktop 100%",
                selected = viewport == ViewportPreset.DESKTOP,
                onClick = { onSelectViewport(ViewportPreset.DESKTOP) },
                tag = "builder_viewport_desktop"
            )

            if (viewport != ViewportPreset.DESKTOP) {
                ToolbarIconChip(
                    icon = Icons.Default.ScreenRotation,
                    contentDescription = "Rotate orientation",
                    selected = isLandscape,
                    onClick = onToggleOrientation,
                    tag = "builder_rotate_viewport"
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Quick Actions: Reload, Fullscreen, Screenshot
            ToolbarIconChip(
                icon = Icons.Default.Refresh,
                contentDescription = "Reload preview",
                selected = false,
                onClick = onReload,
                tag = "builder_reload_preview"
            )
            ToolbarIconChip(
                icon = Icons.Default.Fullscreen,
                contentDescription = "Open fullscreen preview",
                selected = false,
                onClick = onOpenFullscreen,
                tag = "builder_fullscreen_preview"
            )
            ToolbarIconChip(
                icon = Icons.Default.CameraAlt,
                contentDescription = "Capture screenshot",
                selected = false,
                onClick = {
                    val wv = webViewRef
                    if (wv != null && wv.width > 0 && wv.height > 0) {
                        val bmp = Bitmap.createBitmap(wv.width, wv.height, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bmp)
                        wv.draw(canvas)
                        onCaptureScreenshot(bmp)
                    }
                },
                tag = "builder_screenshot_preview"
            )
        }

        // Sandbox Frame Area (scrollable when viewport exceeds screen size on phones)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (viewport == ViewportPreset.DESKTOP) Modifier
                    else Modifier
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            val frameModifier = when (viewport) {
                ViewportPreset.DESKTOP -> Modifier.fillMaxSize()
                ViewportPreset.MOBILE -> {
                    val w = if (isLandscape) 640.dp else 360.dp
                    val h = if (isLandscape) 360.dp else 660.dp
                    Modifier
                        .width(w)
                        .height(h)
                        .clip(RoundedCornerShape(22.dp))
                        .border(2.dp, NexarvisCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                }
                ViewportPreset.TABLET -> {
                    val w = if (isLandscape) 860.dp else 680.dp
                    val h = if (isLandscape) 600.dp else 780.dp
                    Modifier
                        .width(w)
                        .height(h)
                        .clip(RoundedCornerShape(20.dp))
                        .border(2.dp, NexarvisViolet.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                }
            }

            Box(modifier = frameModifier.background(Color(0xFF080D19))) {
                SandboxWebView(
                    assembledHtml = assembledHtml,
                    reloadNonce = reloadNonce,
                    onConsoleLog = onConsoleLog,
                    onWebViewReady = { webViewRef = it },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxWebView(
    assembledHtml: String,
    reloadNonce: Int,
    onConsoleLog: (ConsoleSeverity, String, String) -> Unit,
    onWebViewReady: (WebView) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var lastLoadedKey by remember { mutableStateOf("") }
    val latestConsoleCallback by rememberUpdatedState(onConsoleLog)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.allowContentAccess = true
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                setBackgroundColor(android.graphics.Color.parseColor("#080D19"))
                addJavascriptInterface(
                    NexoraWebConsoleBridge { sev, msg, src -> latestConsoleCallback(sev, msg, src) },
                    "NexoraConsole"
                )
                webViewClient = WebViewClient()
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(cm: ConsoleMessage?): Boolean {
                        if (cm != null) {
                            val sev = when (cm.messageLevel()) {
                                ConsoleMessage.MessageLevel.ERROR -> ConsoleSeverity.ERROR
                                ConsoleMessage.MessageLevel.WARNING -> ConsoleSeverity.WARN
                                else -> ConsoleSeverity.INFO
                            }
                            latestConsoleCallback(
                                sev,
                                cm.message() ?: "",
                                "${cm.sourceId()?.substringAfterLast('/') ?: "sandbox"}:${cm.lineNumber()}"
                            )
                        }
                        return true
                    }

                    override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                        if (!message.isNullOrBlank()) {
                            latestConsoleCallback(ConsoleSeverity.INFO, "Alert: $message", "window.alert")
                            Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
                        }
                        result?.confirm()
                        return true
                    }

                    override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                        if (!message.isNullOrBlank()) {
                            latestConsoleCallback(ConsoleSeverity.INFO, "Confirm: $message", "window.confirm")
                        }
                        result?.confirm()
                        return true
                    }
                }
                onWebViewReady(this)
            }
        },
        update = { wv ->
            onWebViewReady(wv)
            val key = "$reloadNonce::${assembledHtml.hashCode()}"
            if (lastLoadedKey != key) {
                lastLoadedKey = key
                wv.loadDataWithBaseURL(
                    "https://nexora.local/",
                    assembledHtml,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }
    )
}

/**
 * Multi-File Code Editor with Collapsible File Explorer, Dark Syntax Highlighting,
 * Manual Editing, Apply & Run, and Copy Code.
 */
@Composable
fun BuilderCodeEditorPane(
    files: List<BuilderFile>,
    selectedFileName: String,
    draftCode: String,
    showModeToggle: Boolean,
    onTogglePreviewMode: () -> Unit,
    onSelectFile: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onApplyAndRun: () -> Unit,
    onCopyCode: () -> Unit,
    onAddNewFile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var explorerOpen by remember { mutableStateOf(true) }
    var isEditingMode by remember { mutableStateOf(true) }
    var showAddFileRow by remember { mutableStateOf(false) }
    var newFileName by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
    ) {
        // Code Studio Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NexarvisSurface)
                .border(0.5.dp, NexarvisBorder)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showModeToggle) {
                ToolbarPill(
                    label = "Preview",
                    icon = Icons.Default.Visibility,
                    selected = false,
                    onClick = onTogglePreviewMode
                )
            }
            ToolbarPill(
                label = if (explorerOpen) "Hide Files" else "Files",
                icon = Icons.Default.FolderOpen,
                selected = explorerOpen,
                onClick = { explorerOpen = !explorerOpen }
            )
            ToolbarPill(
                label = if (isEditingMode) "Syntax View" else "Edit Code",
                icon = Icons.Default.Code,
                selected = !isEditingMode,
                onClick = { isEditingMode = !isEditingMode }
            )
            ToolbarPill(
                label = "Copy Code",
                icon = Icons.Default.ContentCopy,
                selected = false,
                onClick = onCopyCode,
                tag = "builder_copy_code_button"
            )
            Surface(
                onClick = onApplyAndRun,
                shape = RoundedCornerShape(10.dp),
                color = NexarvisSuccess.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.65f)),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("builder_apply_run_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Apply and Run",
                        tint = NexarvisSuccess,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Apply & Run",
                        color = NexarvisWhiteText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Split File Explorer Sidebar + Editor Canvas
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AnimatedVisibility(visible = explorerOpen) {
                Column(
                    modifier = Modifier
                        .width(136.dp)
                        .fillMaxHeight()
                        .background(NexarvisSurface.copy(alpha = 0.92f))
                        .border(0.5.dp, NexarvisBorder)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EXPLORER",
                            color = NexarvisCyan,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        IconButton(
                            onClick = { showAddFileRow = !showAddFileRow },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add new file",
                                tint = NexarvisCyan,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    if (showAddFileRow) {
                        OutlinedTextField(
                            value = newFileName,
                            onValueChange = { newFileName = it },
                            placeholder = { Text("utils.js", fontSize = 10.sp) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = NexarvisWhiteText,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                        Surface(
                            onClick = {
                                val cleaned = newFileName.trim()
                                if (cleaned.isNotBlank()) {
                                    onAddNewFile(cleaned)
                                    newFileName = ""
                                    showAddFileRow = false
                                }
                            },
                            shape = RoundedCornerShape(6.dp),
                            color = NexarvisPrimaryBlue,
                            modifier = Modifier.fillMaxWidth().height(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Create", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    files.forEach { file ->
                        val active = file.name == selectedFileName
                        val badgeColor = when {
                            file.name.endsWith(".html") -> Color(0xFFFF7A59)
                            file.name.endsWith(".css") -> NexarvisCyan
                            file.name.endsWith(".js") -> Color(0xFFFFD166)
                            else -> NexarvisViolet
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) NexarvisPrimaryBlue.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { onSelectFile(file.name) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = file.name,
                                color = if (active) NexarvisWhiteText else NexarvisSecondaryText,
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Code Editor / Syntax-Highlighted Viewer
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                if (isEditingMode) {
                    OutlinedTextField(
                        value = draftCode,
                        onValueChange = onDraftChange,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFE2E8F0),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NexarvisCyan,
                            unfocusedBorderColor = NexarvisBorder,
                            focusedContainerColor = Color(0xFF0A0F1D),
                            unfocusedContainerColor = Color(0xFF0A0F1D)
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("builder_code_editor_input")
                    )
                } else {
                    val highlighted = remember(draftCode, selectedFileName) {
                        syntaxHighlightCode(draftCode)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A0F1D))
                            .border(1.dp, NexarvisBorder, RoundedCornerShape(12.dp))
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = highlighted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

private fun syntaxHighlightCode(code: String): AnnotatedString = buildAnnotatedString {
    append(code)
    val keywordRegex = Regex("""\b(const|let|var|function|return|if|else|for|while|class|import|export|from|new|try|catch|true|false|null|async|await)\b""")
    val tagRegex = Regex("""</?[a-zA-Z0-9\-]+>?""")
    val stringRegex = Regex("""(["'`])(?:(?=(\\?))\2.)*?\1""")
    val commentRegex = Regex("""(//[^\n]*|/\*[\s\S]*?\*/)""")

    keywordRegex.findAll(code).forEach {
        addStyle(SpanStyle(color = Color(0xFFC084FC), fontWeight = FontWeight.SemiBold), it.range.first, it.range.last + 1)
    }
    tagRegex.findAll(code).forEach {
        addStyle(SpanStyle(color = Color(0xFF38BDF8)), it.range.first, it.range.last + 1)
    }
    stringRegex.findAll(code).forEach {
        addStyle(SpanStyle(color = Color(0xFF34D399)), it.range.first, it.range.last + 1)
    }
    commentRegex.findAll(code).forEach {
        addStyle(SpanStyle(color = Color(0xFF64748B)), it.range.first, it.range.last + 1)
    }
}

/**
 * Compact bottom-right Console Status Bar badge showing error / warning / log counts.
 */
@Composable
fun BuilderConsoleStatusBadge(
    logs: List<ConsoleLogEntry>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errorCount = logs.count { it.severity == ConsoleSeverity.ERROR }
    val warnCount = logs.count { it.severity == ConsoleSeverity.WARN }
    val accent = when {
        errorCount > 0 -> NexarvisError
        warnCount > 0 -> NexarvisWarning
        else -> NexarvisSuccess
    }
    val label = when {
        errorCount > 0 -> "$errorCount Error${if (errorCount == 1) "" else "s"}"
        warnCount > 0 -> "$warnCount Warning${if (warnCount == 1) "" else "s"}"
        else -> "0 Errors • ${logs.size} Logs"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(99.dp),
        color = Color(0xEE0D1526),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .height(38.dp)
            .testTag("builder_console_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (errorCount > 0) Icons.Default.BugReport else Icons.Default.Terminal,
                contentDescription = "Open runtime console",
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = NexarvisWhiteText,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Slide-up Console Drawer with captured logs & 1-click "Fix with Nexora AI" button.
 */
@Composable
fun BuilderConsoleDrawerDialog(
    logs: List<ConsoleLogEntry>,
    onClearLogs: () -> Unit,
    onAutoFixWithAi: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val latestError = logs.lastOrNull { it.severity == ConsoleSeverity.ERROR }
        ?: logs.lastOrNull { it.severity == ConsoleSeverity.WARN }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .clickable(enabled = false) {}
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Live Runtime Console", color = NexarvisWhiteText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Row {
                            IconButton(onClick = onClearLogs) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear console", tint = NexarvisSecondaryText)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close console", tint = NexarvisWhiteText)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF070B14))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (logs.isEmpty()) {
                            item {
                                Text(
                                    text = "Console clean — interact with the live preview to capture logs or runtime exceptions.",
                                    color = NexarvisSecondaryText,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        } else {
                            items(logs, key = { it.id }) { entry ->
                                val color = when (entry.severity) {
                                    ConsoleSeverity.ERROR -> NexarvisError
                                    ConsoleSeverity.WARN -> NexarvisWarning
                                    ConsoleSeverity.INFO -> NexarvisCyan
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(color.copy(alpha = 0.08f))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "[${entry.timestampLabel}] ${entry.severity.name}: ${entry.message} (${entry.source})",
                                        color = color,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val errText = latestError?.let { "${it.severity.name} in ${it.source}: ${it.message}" }
                                ?: "Audit the current HTML, CSS, and JavaScript for any potential runtime or UI bugs and optimize performance."
                            onAutoFixWithAi(errText)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (latestError != null) NexarvisError else NexarvisPrimaryBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("builder_auto_fix_button")
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (latestError != null) "Fix Error with Nexora AI" else "Fix & Optimize with Nexora AI",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Diff / Compare modal showing line-by-line additions & removals between checkpoints.
 */
@Composable
fun BuilderDiffCompareDialog(
    currentCheckpoint: BuilderCheckpoint,
    previousCheckpoint: BuilderCheckpoint?,
    onDismiss: () -> Unit
) {
    var selectedFileName by remember {
        mutableStateOf(currentCheckpoint.files.firstOrNull()?.name ?: "index.html")
    }
    val oldText = previousCheckpoint?.files?.firstOrNull { it.name == selectedFileName }?.content ?: ""
    val newText = currentCheckpoint.files.firstOrNull { it.name == selectedFileName }?.content ?: ""
    val diffLines = remember(oldText, newText) {
        NexoraAppBuilderBundler.computeSimpleDiff(oldText, newText)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.82f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Diff / Compare • v${currentCheckpoint.versionNumber}",
                            color = NexarvisWhiteText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (previousCheckpoint != null) "Comparing v${previousCheckpoint.versionNumber} → v${currentCheckpoint.versionNumber}"
                            else "Initial checkpoint snapshot",
                            color = NexarvisCyan,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close diff", tint = NexarvisWhiteText)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentCheckpoint.files.forEach { file ->
                        ToolbarPill(
                            label = file.name,
                            icon = Icons.Default.Code,
                            selected = file.name == selectedFileName,
                            onClick = { selectedFileName = file.name }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF070B14))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(diffLines) { line ->
                        val bg = when (line.type) {
                            DiffLineType.ADDED -> NexarvisSuccess.copy(alpha = 0.16f)
                            DiffLineType.REMOVED -> NexarvisError.copy(alpha = 0.16f)
                            DiffLineType.CONTEXT -> Color.Transparent
                        }
                        val prefix = when (line.type) {
                            DiffLineType.ADDED -> "+ "
                            DiffLineType.REMOVED -> "- "
                            DiffLineType.CONTEXT -> "  "
                        }
                        val txtColor = when (line.type) {
                            DiffLineType.ADDED -> NexarvisSuccess
                            DiffLineType.REMOVED -> NexarvisError
                            DiffLineType.CONTEXT -> NexarvisSecondaryText
                        }
                        Text(
                            text = prefix + line.text,
                            color = txtColor,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder),
        modifier = Modifier
            .height(36.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else NexarvisCyan,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = if (selected) Color.White else NexarvisWhiteText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ToolbarIconChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder),
        modifier = Modifier
            .size(36.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) Color.White else NexarvisCyan,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
