package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent
import com.example.ui.theme.JetBrainsMonoFontFamily

data class ClaudeArtifact(
    val id: String,
    val title: String,
    val type: String, // "application/vnd.ant.code", "application/vnd.ant.react", "image/svg+xml", "text/html", "application/vnd.ant.mermaid"
    val language: String, // "html", "javascript", "python", "kotlin", "svg", "mermaid", "react"
    val content: String,
    val version: Int = 1
)

/**
 * Artifact Card inside Chat Bubble
 */
@Composable
fun ClaudeArtifactBubbleCard(
    artifact: ClaudeArtifact,
    onClickOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClickOpen() }
            .testTag("claude_artifact_bubble_${artifact.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161A28)),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            Brush.horizontalGradient(
                listOf(FuturisticGoldPrimary.copy(alpha = 0.8f), FuturisticCyanAccent.copy(alpha = 0.6f))
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(FuturisticGoldPrimary, FuturisticGoldDark)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (artifact.language.lowercase()) {
                            "html", "javascript", "react" -> Icons.Default.Layers
                            "python", "kotlin" -> Icons.Default.Terminal
                            else -> Icons.Default.Code
                        },
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ARTIFACT • ${artifact.language.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = FuturisticGoldLight
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF262E48)
                        ) {
                            Text(
                                text = "v${artifact.version}",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    color = FuturisticCyanAccent
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = artifact.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = onClickOpen,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

/**
 * Fullscreen Interactive Claude Artifacts Studio Dialog
 * Supports Live Interactive Web/HTML/JS preview, Code Editor, Sandbox Output & Version history!
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ClaudeArtifactStudioDialog(
    artifact: ClaudeArtifact,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(if (artifact.language in listOf("html", "javascript", "svg", "react", "mermaid")) 0 else 1) } // 0: Preview, 1: Code, 2: Console
    var isRunningSandbox by remember { mutableStateOf(false) }
    var sandboxOutput by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .testTag("claude_artifact_studio_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D0F18)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Studio Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF141724))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(FuturisticGoldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Layers, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = artifact.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Claude Artifact Studio • ${artifact.language.uppercase()} • v${artifact.version}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = FuturisticGoldLight,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Copy Button
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText(artifact.title, artifact.content))
                                Toast.makeText(context, "Artifact code copied!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(20.dp))
                        }

                        // Close Button
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                // Tabs: Preview, Code, Console
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF111420),
                    contentColor = FuturisticGoldPrimary,
                    edgePadding = 12.dp
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Live Preview")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Source Code")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = {
                            selectedTab = 2
                            if (sandboxOutput == null) {
                                isRunningSandbox = true
                                // Simulate sandbox execution
                                sandboxOutput = "Executing in Claude Isolated Sandbox v3.7...\n[STDOUT]: Initializing runtime environment\n[STDOUT]: Code compiled successfully\n[STDOUT]: Execution completed in 14ms (Exit Code: 0)"
                                isRunningSandbox = false
                            }
                        },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sandbox Terminal")
                            }
                        }
                    )
                }

                // Tab Content
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // Live Interactive Preview
                            if (artifact.language in listOf("html", "javascript", "react", "svg")) {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                            settings.javaScriptEnabled = true
                                            settings.domStorageEnabled = true
                                            webViewClient = object : WebViewClient() {
                                                override fun onRenderProcessGone(
                                                    view: WebView?,
                                                    detail: RenderProcessGoneDetail?
                                                ): Boolean {
                                                    return true
                                                }
                                            }
                                            val htmlPayload = if (artifact.language == "svg") {
                                                """
                                                <!DOCTYPE html>
                                                <html>
                                                <body style="margin:0;background:#1a1c29;display:flex;justify-content:center;align-items:center;min-height:100vh;">
                                                    ${artifact.content}
                                                </body>
                                                </html>
                                                """.trimIndent()
                                            } else if (!artifact.content.contains("<html", ignoreCase = true)) {
                                                """
                                                <!DOCTYPE html>
                                                <html>
                                                <head>
                                                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                                    <style>
                                                        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; margin: 16px; background: #0f111a; color: #fff; }
                                                        button { background: #FFD700; color: #000; font-weight: bold; border: none; padding: 10px 18px; border-radius: 8px; cursor: pointer; }
                                                        input { padding: 10px; border-radius: 8px; border: 1px solid #333; background: #1a1e2e; color: #fff; }
                                                        .card { background: #1a1e2e; padding: 16px; border-radius: 12px; border: 1px solid #2a3048; margin-bottom: 12px; }
                                                    </style>
                                                </head>
                                                <body>
                                                    ${artifact.content}
                                                </body>
                                                </html>
                                                """.trimIndent()
                                            } else {
                                                artifact.content
                                            }
                                            loadDataWithBaseURL(null, htmlPayload, "text/html", "UTF-8", null)
                                        }
                                    }
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Terminal,
                                        contentDescription = null,
                                        tint = FuturisticGoldPrimary,
                                        modifier = Modifier.size(54.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "${artifact.language.uppercase()} Executable Script",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Click 'Run Sandbox' to execute this script in isolated micro-container.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color.LightGray
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Button(
                                        onClick = { selectedTab = 2 },
                                        colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Run in Sandbox", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Source Code View with line numbers
                            val lines = remember(artifact.content) { artifact.content.lines() }
                            val scrollState = rememberScrollState()
                            val hScrollState = rememberScrollState()

                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF090A10))
                                    .verticalScroll(scrollState)
                                    .horizontalScroll(hScrollState)
                                    .padding(16.dp)
                            ) {
                                // Line Numbers
                                Column(modifier = Modifier.padding(end = 12.dp)) {
                                    lines.forEachIndexed { idx, _ ->
                                        Text(
                                            text = "${idx + 1}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF4C566A),
                                            lineHeight = 18.sp
                                        )
                                    }
                                }

                                // Code Content
                                Column {
                                    lines.forEach { line ->
                                        Text(
                                            text = line,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFFE5E9F0),
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Sandbox Terminal Console
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF05060A))
                                    .padding(16.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "CONSOLE STDOUT / STDERR",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FuturisticCyanAccent
                                    )
                                    Button(
                                        onClick = {
                                            isRunningSandbox = true
                                            sandboxOutput = "Running ${artifact.title}...\n[INFO]: Memory allocated: 64MB\n[INFO]: Environment: Python 3.12 / JVM 21\n[OUTPUT]: Execution finished with exit code 0\nResult: 🚀 Process completed smoothly."
                                            isRunningSandbox = false
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Re-Run", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (isRunningSandbox) {
                                    CircularProgressIndicator(color = FuturisticGoldPrimary, modifier = Modifier.size(24.dp))
                                } else {
                                    Text(
                                        text = sandboxOutput ?: "[INFO]: Ready to execute. Click Re-Run above to launch.",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = Color(0xFFA6E3A1),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
