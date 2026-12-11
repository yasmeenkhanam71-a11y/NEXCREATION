package com.example.builder

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class BuilderWorkspaceTab(val label: String) {
    CHAT("Chat"),
    PREVIEW("Preview"),
    CODE("Code")
}

enum class ViewportPreset(
    val label: String,
    val widthDp: Int?,
    val heightDp: Int?
) {
    MOBILE("Mobile (390px)", 390, 740),
    TABLET("Tablet (768px)", 768, 920),
    DESKTOP("Desktop (100%)", null, null)
}

enum class BuildStepStatus {
    PENDING,
    RUNNING,
    DONE
}

data class BuildPlanStep(
    val index: Int,
    val title: String,
    val status: String = BuildStepStatus.PENDING.name
) {
    val stepStatus: BuildStepStatus
        get() = runCatching { BuildStepStatus.valueOf(status) }.getOrDefault(BuildStepStatus.PENDING)
}

data class BuilderFile(
    val name: String,
    val language: String,
    val content: String
)

data class BuilderCheckpoint(
    val id: String,
    val versionNumber: Int,
    val label: String,
    val timestampLabel: String,
    val files: List<BuilderFile>
)

data class BuilderChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String,
    val attachedImageName: String? = null,
    val buildSteps: List<BuildPlanStep> = emptyList(),
    val elapsedSeconds: Int = 0,
    val modifiedFiles: List<String> = emptyList(),
    val checkpointId: String? = null,
    val previousCheckpointId: String? = null
)

data class BuilderProject(
    val id: String,
    val name: String,
    val templateKey: String,
    val updatedAtMs: Long,
    val files: List<BuilderFile>,
    val messages: List<BuilderChatMessage>,
    val checkpoints: List<BuilderCheckpoint>,
    val activeCheckpointIndex: Int
)

enum class ConsoleSeverity {
    INFO,
    WARN,
    ERROR
}

data class ConsoleLogEntry(
    val id: String,
    val severity: ConsoleSeverity,
    val message: String,
    val source: String,
    val timestampLabel: String
)

enum class DiffLineType {
    CONTEXT,
    ADDED,
    REMOVED
}

data class DiffLine(
    val type: DiffLineType,
    val text: String
)

object NexoraAppBuilderBundler {

    private const val CONSOLE_BRIDGE_SCRIPT = """
<script>
(function() {
  if (window.__nexoraBridgeInstalled) return;
  window.__nexoraBridgeInstalled = true;
  function send(level, msg, src) {
    try {
      if (window.NexoraConsole && window.NexoraConsole.onLog) {
        window.NexoraConsole.onLog(String(level), String(msg), String(src || 'runtime'));
      }
    } catch (e) {}
  }
  ['log', 'info', 'warn', 'error'].forEach(function(fn) {
    var orig = console[fn];
    console[fn] = function() {
      var parts = [];
      for (var i = 0; i < arguments.length; i++) {
        var a = arguments[i];
        try {
          parts.push(typeof a === 'object' ? JSON.stringify(a) : String(a));
        } catch (e) {
          parts.push(String(a));
        }
      }
      send(fn === 'error' ? 'ERROR' : (fn === 'warn' ? 'WARN' : 'INFO'), parts.join(' '), 'console.' + fn);
      if (orig) orig.apply(console, arguments);
    };
  });
  window.addEventListener('error', function(e) {
    send('ERROR', (e.message || 'Script error') + (e.lineno ? ' (line ' + e.lineno + ')' : ''), e.filename || 'app.js');
  });
  window.addEventListener('unhandledrejection', function(e) {
    var reason = e && e.reason ? (e.reason.message || String(e.reason)) : 'Unhandled promise rejection';
    send('ERROR', reason, 'Promise');
  });
})();
</script>
"""

    /**
     * Combines multi-file project (index.html, styles.css, app.js + extra CSS/JS files)
     * into a single self-contained HTML document for isolated WebView rendering or HTML download.
     */
    fun assembleHtmlDocument(
        files: List<BuilderFile>,
        includeConsoleBridge: Boolean = true
    ): String {
        val htmlFile = files.firstOrNull { it.name.equals("index.html", ignoreCase = true) }
            ?: files.firstOrNull { it.name.endsWith(".html", ignoreCase = true) }
        val cssBundle = files
            .filter { it.name.endsWith(".css", ignoreCase = true) }
            .joinToString("\n\n") { "/* === ${it.name} === */\n${it.content}" }
        val jsBundle = files
            .filter { it.name.endsWith(".js", ignoreCase = true) || it.name.endsWith(".jsx", ignoreCase = true) }
            .joinToString("\n\n") { "// === ${it.name} ===\n${it.content}" }

        var html = htmlFile?.content?.takeIf { it.isNotBlank() } ?: """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>Nexora App Preview</title>
            </head>
            <body>
              <div id="app"></div>
            </body>
            </html>
        """.trimIndent()

        // Strip external relative links to styles.css / app.js so inline versions load cleanly offline
        html = html
            .replace(Regex("""<link[^>]*href=["'](?:\./|/)?styles\.css["'][^>]*>""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""<script[^>]*src=["'](?:\./|/)?app\.js["'][^>]*>\s*</script>""", RegexOption.IGNORE_CASE), "")

        val headInjection = buildString {
            if (includeConsoleBridge) appendLine(CONSOLE_BRIDGE_SCRIPT)
            if (cssBundle.isNotBlank()) {
                appendLine("<style>")
                appendLine(cssBundle)
                appendLine("</style>")
            }
        }

        val headCloseIdx = html.indexOf("</head>", ignoreCase = true)
        html = if (headCloseIdx >= 0) {
            html.substring(0, headCloseIdx) + headInjection + "\n" + html.substring(headCloseIdx)
        } else {
            "$headInjection\n$html"
        }

        if (jsBundle.isNotBlank()) {
            val scriptBlock = "<script>\n$jsBundle\n</script>"
            val bodyCloseIdx = html.indexOf("</body>", ignoreCase = true)
            html = if (bodyCloseIdx >= 0) {
                html.substring(0, bodyCloseIdx) + scriptBlock + "\n" + html.substring(bodyCloseIdx)
            } else {
                "$html\n$scriptBlock"
            }
        }
        return html
    }

    /**
     * Packages all project files + a standalone preview-bundle.html into a valid ZIP byte array.
     */
    fun exportProjectAsZipBytes(project: BuilderProject): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            project.files.forEach { file ->
                zos.putNextEntry(ZipEntry(file.name))
                zos.write(file.content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            val bundledHtml = assembleHtmlDocument(project.files, includeConsoleBridge = false)
            zos.putNextEntry(ZipEntry("standalone-preview.html"))
            zos.write(bundledHtml.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return baos.toByteArray()
    }

    /**
     * Computes a clean line-by-line diff between two file versions for the Diff / Compare modal.
     */
    fun computeSimpleDiff(oldText: String, newText: String): List<DiffLine> {
        val oldLines = if (oldText.isEmpty()) emptyList() else oldText.lines()
        val newLines = if (newText.isEmpty()) emptyList() else newText.lines()
        val oldSet = oldLines.toSet()
        val newSet = newLines.toSet()
        val result = mutableListOf<DiffLine>()

        oldLines.forEach { line ->
            if (line !in newSet) {
                result += DiffLine(DiffLineType.REMOVED, line)
            }
        }
        newLines.forEach { line ->
            if (line !in oldSet) {
                result += DiffLine(DiffLineType.ADDED, line)
            } else {
                result += DiffLine(DiffLineType.CONTEXT, line)
            }
        }
        return result.take(260)
    }

    fun inferLanguage(fileName: String): String = when {
        fileName.endsWith(".html", ignoreCase = true) -> "html"
        fileName.endsWith(".css", ignoreCase = true) -> "css"
        fileName.endsWith(".js", ignoreCase = true) -> "javascript"
        fileName.endsWith(".ts", ignoreCase = true) -> "typescript"
        fileName.endsWith(".json", ignoreCase = true) -> "json"
        else -> "text"
    }
}
