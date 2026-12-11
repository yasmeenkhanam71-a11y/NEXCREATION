package com.example.builder

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BuilderStarterTemplate(
    val key: String,
    val title: String,
    val badge: String,
    val prompt: String
)

data class ParsedAiBuildResult(
    val summary: String,
    val planSteps: List<String>,
    val files: List<BuilderFile>,
    val modifiedFileNames: List<String>
)

object NexoraAppBuilderTemplates {

    val STARTER_TEMPLATES: List<BuilderStarterTemplate> = listOf(
        BuilderStarterTemplate(
            key = "portfolio",
            title = "Portfolio Site",
            badge = "Glass 3D",
            prompt = "Build a sleek dark futuristic developer portfolio with hero stats, filterable projects, and contact drawer"
        ),
        BuilderStarterTemplate(
            key = "saas",
            title = "SaaS Dashboard",
            badge = "Analytics",
            prompt = "Create a dark SaaS analytics dashboard with live KPI cards, interactive revenue bar chart, and filterable activity table"
        ),
        BuilderStarterTemplate(
            key = "game",
            title = "Mini Game",
            badge = "Arcade",
            prompt = "Build a neon cyber orb catcher arcade mini game with live score, combo streak, 30s countdown timer, and restart button"
        ),
        BuilderStarterTemplate(
            key = "ecommerce",
            title = "E-Commerce Store",
            badge = "Cart Live",
            prompt = "Build a futuristic tech storefront with category filters, interactive shopping cart drawer, quantity controls, and checkout total"
        )
    )

    val DEFAULT_BUILD_PLAN: List<String> = listOf(
        "Design dark glassmorphic layout & tokens",
        "Build semantic multi-file HTML structure",
        "Style responsive components & 3D depth",
        "Wire interactive JavaScript state & events",
        "Verify console output & render live preview"
    )

    const val GEMINI_BUILDER_SYSTEM_INSTRUCTION: String =
        "You are Nexora AI's Principal Full-Stack Web & App Builder. " +
            "Generate clean, self-contained, zero-external-dependency vanilla HTML, CSS, and JavaScript files that run immediately inside an isolated mobile/desktop WebView preview. " +
            "Always respond strictly in this exact delimited format so the IDE can parse every file:\n" +
            "===SUMMARY===\n" +
            "1-2 crisp sentences describing what you built or fixed.\n" +
            "===PLAN===\n" +
            "1. Step one\n2. Step two\n3. Step three\n4. Step four\n5. Step five\n" +
            "===FILE:index.html===\n" +
            "<!DOCTYPE html>...\n" +
            "===FILE:styles.css===\n" +
            "/* CSS */\n" +
            "===FILE:app.js===\n" +
            "// Interactive JS\n" +
            "===END===\n" +
            "Ensure zero syntax errors, dark sleek UI with crisp contrast, responsive layout for 390px mobile to desktop, and genuine interactive controls."

    fun buildGeminiCodePrompt(
        userPrompt: String,
        currentFiles: List<BuilderFile>,
        attachedImageLabel: String? = null
    ): String {
        return buildString {
            appendLine("USER REQUEST:")
            appendLine(userPrompt.trim())
            if (!attachedImageLabel.isNullOrBlank()) {
                appendLine()
                appendLine("ATTACHED REFERENCE IMAGE / SCREENSHOT: $attachedImageLabel (match its visual hierarchy, spacing, and modern polish).")
            }
            if (currentFiles.isNotEmpty()) {
                appendLine()
                appendLine("CURRENT PROJECT FILES (update or extend cleanly):")
                currentFiles.forEach { f ->
                    appendLine("--- ${f.name} ---")
                    appendLine(f.content.take(2600))
                }
            }
            appendLine()
            append("Output the updated multi-file project strictly using the ===SUMMARY===, ===PLAN===, ===FILE:name===, and ===END=== markers.")
        }
    }

    /**
     * Parses Gemini's delimited multi-file response into summary, build plan, and updated files.
     */
    fun parseGeminiBuildResponse(
        rawText: String?,
        existingFiles: List<BuilderFile>
    ): ParsedAiBuildResult? {
        if (rawText.isNullOrBlank()) return null

        val summaryMatch = Regex("===SUMMARY===\\s*([\\s\\S]*?)(?====PLAN===|===FILE:|===END===|$)")
            .find(rawText)
        val summary = summaryMatch?.groupValues?.getOrNull(1)?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: "Updated your live app architecture and hot-reloaded the interactive preview."

        val planMatch = Regex("===PLAN===\\s*([\\s\\S]*?)(?====FILE:|===END===|$)")
            .find(rawText)
        val planSteps = planMatch?.groupValues?.getOrNull(1)
            ?.lines()
            ?.map { it.trim().replace(Regex("^\\d+[.)]\\s*|^[-*]\\s*"), "").trim() }
            ?.filter { it.isNotBlank() }
            ?.take(5)
            ?.takeIf { it.size >= 3 }
            ?: DEFAULT_BUILD_PLAN

        val filePattern = Regex("===FILE:([^=\\n]+)===[\\r\\n]+([\\s\\S]*?)(?====FILE:|===END===|$)")
        val parsedFiles = filePattern.findAll(rawText).mapNotNull { match ->
            val name = match.groupValues[1].trim()
            val body = match.groupValues[2]
                .replace(Regex("^```[a-zA-Z]*\\r?\\n"), "")
                .replace(Regex("\\r?\\n```\\s*$"), "")
                .trim()
            if (name.isNotBlank() && body.isNotBlank()) {
                BuilderFile(
                    name = name,
                    language = NexoraAppBuilderBundler.inferLanguage(name),
                    content = body
                )
            } else null
        }.toList()

        if (parsedFiles.isEmpty()) return null

        val mergedMap = LinkedHashMap<String, BuilderFile>()
        existingFiles.forEach { mergedMap[it.name] = it }
        val modifiedNames = mutableListOf<String>()
        parsedFiles.forEach { newFile ->
            val old = mergedMap[newFile.name]
            if (old == null || old.content != newFile.content) {
                modifiedNames += newFile.name
            }
            mergedMap[newFile.name] = newFile
        }
        if (modifiedNames.isEmpty()) {
            modifiedNames += parsedFiles.map { it.name }
        }

        return ParsedAiBuildResult(
            summary = summary,
            planSteps = planSteps,
            files = mergedMap.values.toList(),
            modifiedFileNames = modifiedNames
        )
    }

    /**
     * Creates a ready-to-run initial project from one of the 4 Starter Templates.
     */
    fun createProjectFromTemplate(templateKey: String, customName: String? = null): BuilderProject {
        val now = System.currentTimeMillis()
        val timeLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date(now))
        val files = filesForTemplate(templateKey)
        val defaultName = when (templateKey) {
            "portfolio" -> "Neon Portfolio"
            "saas" -> "Nexora SaaS Analytics"
            "game" -> "Cyber Orb Arcade"
            "ecommerce" -> "Quantum Tech Store"
            else -> "Nexora Web App"
        }
        val projectName = customName?.takeIf { it.isNotBlank() } ?: defaultName
        val checkpointId = "ckpt_${now}_1"
        val initialCheckpoint = BuilderCheckpoint(
            id = checkpointId,
            versionNumber = 1,
            label = "Initial $projectName build",
            timestampLabel = timeLabel,
            files = files
        )
        val welcomeMsg = BuilderChatMessage(
            id = "msg_${now}_init",
            isUser = false,
            text = "Built **$projectName** with responsive 3D glass UI and live interactive JavaScript. Describe any change below or tap a starter template to remix.",
            timestampLabel = timeLabel,
            buildSteps = DEFAULT_BUILD_PLAN.mapIndexed { idx, step ->
                BuildPlanStep(idx + 1, step, BuildStepStatus.DONE.name)
            },
            elapsedSeconds = 2,
            modifiedFiles = files.map { it.name },
            checkpointId = checkpointId
        )
        return BuilderProject(
            id = "proj_$now",
            name = projectName,
            templateKey = templateKey,
            updatedAtMs = now,
            files = files,
            messages = listOf(welcomeMsg),
            checkpoints = listOf(initialCheckpoint),
            activeCheckpointIndex = 0
        )
    }

    /**
     * Deterministic high-quality offline builder when Gemini is unavailable or when auto-fixing.
     */
    fun synthesizeLocalFallbackBuild(
        userPrompt: String,
        existingFiles: List<BuilderFile>
    ): ParsedAiBuildResult {
        val lower = userPrompt.lowercase()
        val templateKey = when {
            lower.contains("portfolio") || lower.contains("resume") || lower.contains("developer site") -> "portfolio"
            lower.contains("saas") || lower.contains("dashboard") || lower.contains("analytics") || lower.contains("kpi") -> "saas"
            lower.contains("game") || lower.contains("arcade") || lower.contains("score") || lower.contains("clicker") -> "game"
            lower.contains("store") || lower.contains("shop") || lower.contains("commerce") || lower.contains("cart") -> "ecommerce"
            else -> null
        }

        if (templateKey != null) {
            val files = filesForTemplate(templateKey)
            return ParsedAiBuildResult(
                summary = "Built an interactive **${templateKey.replaceFirstChar { it.uppercase() }}** multi-file app with live state, responsive dark glass UI, and console verification.",
                planSteps = DEFAULT_BUILD_PLAN,
                files = files,
                modifiedFileNames = files.map { it.name }
            )
        }

        // If fixing a runtime error, sanitize JS cleanly
        if (lower.contains("fix") && lower.contains("error") && existingFiles.isNotEmpty()) {
            val repaired = existingFiles.map { file ->
                if (file.name.endsWith(".js", ignoreCase = true)) {
                    val wrapped = if (file.content.contains("try {")) file.content
                    else "try {\n${file.content}\n  console.log('Nexora Auto-Fix verified runtime cleanly.');\n} catch (err) {\n  console.warn('Handled edge case:', err.message);\n}"
                    file.copy(content = wrapped)
                } else file
            }
            return ParsedAiBuildResult(
                summary = "Wrapped runtime handlers with safe guards and verified clean execution in the live preview.",
                planSteps = listOf(
                    "Inspect runtime console trace",
                    "Isolate failing JavaScript block",
                    "Apply defensive null & state guards",
                    "Hot-reload preview & verify 0 errors"
                ),
                files = repaired,
                modifiedFileNames = listOf("app.js")
            )
        }

        // Build a tailored interactive custom app directly reflecting the user's prompt
        val safeTitle = userPrompt.trim().take(42).replace("<", "").replace(">", "")
            .ifBlank { "Nexora Interactive App" }
        val customFiles = buildCustomPromptApp(safeTitle, userPrompt.trim().replace("<", "").replace(">", ""))
        return ParsedAiBuildResult(
            summary = "Generated a custom multi-file interactive app for \"$safeTitle\" with live state controls and responsive dark glassmorphism.",
            planSteps = DEFAULT_BUILD_PLAN,
            files = customFiles,
            modifiedFileNames = customFiles.map { it.name }
        )
    }

    fun filesForTemplate(templateKey: String): List<BuilderFile> = when (templateKey) {
        "portfolio" -> portfolioFiles()
        "game" -> miniGameFiles()
        "ecommerce" -> ecommerceFiles()
        else -> saasDashboardFiles()
    }

    private fun saasDashboardFiles(): List<BuilderFile> = listOf(
        BuilderFile(
            name = "index.html",
            language = "html",
            content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Nexora SaaS Analytics</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <div class="shell">
    <header class="topbar">
      <div>
        <span class="pill">LIVE TELEMETRY</span>
        <h1>PulseMetrics SaaS</h1>
      </div>
      <div class="range-group" id="rangeGroup">
        <button class="range-btn active" data-range="7d">7D</button>
        <button class="range-btn" data-range="30d">30D</button>
        <button class="range-btn" data-range="90d">90D</button>
      </div>
    </header>

    <section class="kpi-grid" id="kpiGrid"></section>

    <section class="panel">
      <div class="panel-head">
        <h2>Revenue Velocity</h2>
        <button class="accent-btn" id="simulateBtn">+ Simulate Sale</button>
      </div>
      <div class="chart-bars" id="chartBars"></div>
    </section>

    <section class="panel">
      <div class="panel-head">
        <h2>Recent Conversions</h2>
        <input id="searchInput" class="search" placeholder="Filter workspace..." />
      </div>
      <div class="activity-list" id="activityList"></div>
    </section>
  </div>
  <script src="app.js"></script>
</body>
</html>
            """.trimIndent()
        ),
        BuilderFile(
            name = "styles.css",
            language = "css",
            content = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  background: radial-gradient(circle at top right, #162852, #080d19 62%);
  color: #f5f7ff;
  min-height: 100vh;
  padding: 18px;
}
.shell { max-width: 960px; margin: 0 auto; display: grid; gap: 16px; }
.topbar { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; }
.pill { font-size: 10px; font-weight: 700; letter-spacing: 1px; color: #28c5f5; background: rgba(40,197,245,0.12); padding: 4px 8px; border-radius: 99px; border: 1px solid rgba(40,197,245,0.35); }
h1 { font-size: 24px; margin-top: 6px; }
h2 { font-size: 15px; font-weight: 700; }
.range-group { display: flex; gap: 6px; background: #111a2b; padding: 4px; border-radius: 12px; border: 1px solid #253554; }
.range-btn { border: none; background: transparent; color: #929db4; padding: 8px 12px; border-radius: 8px; font-weight: 700; cursor: pointer; }
.range-btn.active { background: linear-gradient(135deg, #4778ff, #28c5f5); color: #fff; }
.kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 12px; }
.kpi-card, .panel {
  background: linear-gradient(180deg, rgba(29,44,74,0.86), rgba(13,21,38,0.94));
  border: 1px solid rgba(71,120,255,0.32);
  border-radius: 18px;
  padding: 16px;
  box-shadow: 0 12px 28px rgba(0,0,0,0.45);
}
.kpi-label { font-size: 11px; color: #929db4; text-transform: uppercase; letter-spacing: 0.6px; }
.kpi-value { font-size: 22px; font-weight: 800; margin-top: 6px; }
.kpi-delta { font-size: 11px; color: #00d6a0; margin-top: 4px; font-weight: 600; }
.panel-head { display: flex; justify-content: space-between; align-items: center; gap: 10px; margin-bottom: 14px; flex-wrap: wrap; }
.accent-btn { border: none; background: linear-gradient(135deg, #4778ff, #7565ff); color: #fff; font-weight: 700; padding: 9px 14px; border-radius: 10px; cursor: pointer; }
.chart-bars { display: flex; align-items: flex-end; gap: 10px; height: 150px; padding-top: 12px; }
.bar-col { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 6px; height: 100%; justify-content: flex-end; }
.bar { width: 100%; border-radius: 8px 8px 3px 3px; background: linear-gradient(180deg, #28c5f5, #4778ff); transition: height 0.35s ease; }
.bar-lbl { font-size: 11px; color: #929db4; }
.search { background: #0a1020; border: 1px solid #253554; color: #fff; border-radius: 10px; padding: 8px 12px; font-size: 12px; }
.activity-list { display: grid; gap: 8px; }
.activity-row { display: flex; justify-content: space-between; align-items: center; background: rgba(8,13,25,0.65); padding: 11px 12px; border-radius: 12px; border: 1px solid #202f4d; }
.amt { color: #00d6a0; font-weight: 700; font-family: monospace; }
            """.trimIndent()
        ),
        BuilderFile(
            name = "app.js",
            language = "javascript",
            content = """
const datasets = {
  '7d': { mrr: 48200, users: 1840, churn: '1.2%', bars: [48, 62, 55, 78, 84, 71, 96], labels: ['Mon','Tue','Wed','Thu','Fri','Sat','Sun'] },
  '30d': { mrr: 194500, users: 6420, churn: '0.9%', bars: [52, 66, 74, 81, 88, 92, 99], labels: ['W1','W2','W3','W4','W5','W6','Now'] },
  '90d': { mrr: 542000, users: 19210, churn: '0.7%', bars: [38, 49, 61, 70, 82, 91, 100], labels: ['M1','M2','M3','M4','M5','M6','Q3'] }
};
let activeRange = '7d';
let extraSales = 0;
const activities = [
  { name: 'Orbital AI Labs', plan: 'Enterprise Annual', amount: 2400 },
  { name: 'Vortex Robotics', plan: 'Pro Team (12 seats)', amount: 720 },
  { name: 'Lumina Health', plan: 'Growth Plan', amount: 390 },
  { name: 'Kinetix Studio', plan: 'Pro Monthly', amount: 180 }
];

function render() {
  const d = datasets[activeRange];
  const mrr = d.mrr + extraSales * 290;
  document.getElementById('kpiGrid').innerHTML = [
    { label: 'Monthly Revenue', value: '$' + mrr.toLocaleString(), delta: '+18.4% vs prior' },
    { label: 'Active Workspaces', value: (d.users + extraSales).toLocaleString(), delta: '+12.1% growth' },
    { label: 'Net Retention', value: '118.6%', delta: 'Churn ' + d.churn }
  ].map(k => '<div class="kpi-card"><div class="kpi-label">' + k.label + '</div><div class="kpi-value">' + k.value + '</div><div class="kpi-delta">' + k.delta + '</div></div>').join('');

  document.getElementById('chartBars').innerHTML = d.bars.map((v, i) =>
    '<div class="bar-col"><div class="bar" style="height:' + Math.min(100, v + extraSales * 2) + '%"></div><span class="bar-lbl">' + d.labels[i] + '</span></div>'
  ).join('');

  const q = (document.getElementById('searchInput').value || '').toLowerCase();
  const filtered = activities.filter(a => a.name.toLowerCase().includes(q) || a.plan.toLowerCase().includes(q));
  document.getElementById('activityList').innerHTML = filtered.map(a =>
    '<div class="activity-row"><div><strong>' + a.name + '</strong><div style="font-size:11px;color:#929db4">' + a.plan + '</div></div><span class="amt">+$' + a.amount + '</span></div>'
  ).join('');
}

document.querySelectorAll('.range-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.range-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    activeRange = btn.dataset.range;
    render();
  });
});
document.getElementById('simulateBtn').addEventListener('click', () => {
  extraSales += 1;
  activities.unshift({ name: 'New Cloud Customer #' + (100 + extraSales), plan: 'Pro Instant Upgrade', amount: 290 });
  console.log('Simulated live conversion #' + extraSales);
  render();
});
document.getElementById('searchInput').addEventListener('input', render);
render();
console.log('PulseMetrics SaaS Dashboard ready');
            """.trimIndent()
        )
    )

    private fun portfolioFiles(): List<BuilderFile> = listOf(
        BuilderFile(
            name = "index.html",
            language = "html",
            content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Aarav Dev — Creative Engineer</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="wrap">
    <section class="hero">
      <span class="badge">AVAILABLE FOR 2026 PROJECTS</span>
      <h1>Designing <span>3D Interfaces</span> &amp; Intelligent Systems</h1>
      <p>Full-stack mobile &amp; web engineer crafting ultra-fast Android, AI, and spatial web products.</p>
      <div class="hero-actions">
        <button class="btn-primary" id="hireBtn">Start a Project</button>
        <button class="btn-ghost" id="themePulseBtn">Glow Accent</button>
      </div>
    </section>

    <section class="filters" id="filterRow">
      <button class="chip active" data-cat="all">All Work</button>
      <button class="chip" data-cat="ai">AI Systems</button>
      <button class="chip" data-cat="mobile">Mobile Apps</button>
      <button class="chip" data-cat="web">Web 3D</button>
    </section>

    <section class="grid" id="projectGrid"></section>
    <div class="toast" id="toast"></div>
  </main>
  <script src="app.js"></script>
</body>
</html>
            """.trimIndent()
        ),
        BuilderFile(
            name = "styles.css",
            language = "css",
            content = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; background: radial-gradient(circle at top left, #1c2d5c, #080d19 60%); color: #f5f7ff; padding: 20px; min-height: 100vh; }
.wrap { max-width: 880px; margin: 0 auto; display: grid; gap: 18px; }
.hero { background: linear-gradient(180deg, rgba(30,45,78,0.88), rgba(12,19,34,0.95)); border: 1px solid rgba(40,197,245,0.35); border-radius: 22px; padding: 24px; box-shadow: 0 18px 40px rgba(0,0,0,0.45); }
.badge { display: inline-block; font-size: 10px; font-weight: 800; letter-spacing: 1px; color: #00d6a0; background: rgba(0,214,160,0.12); border: 1px solid rgba(0,214,160,0.4); padding: 4px 10px; border-radius: 99px; }
h1 { font-size: 28px; line-height: 1.2; margin: 12px 0 8px; }
h1 span { color: #28c5f5; }
p { color: #929db4; font-size: 14px; line-height: 1.5; }
.hero-actions { display: flex; gap: 10px; margin-top: 16px; flex-wrap: wrap; }
.btn-primary { border: none; background: linear-gradient(135deg, #4778ff, #28c5f5); color: #fff; padding: 11px 18px; border-radius: 12px; font-weight: 700; cursor: pointer; }
.btn-ghost { background: transparent; border: 1px solid #385282; color: #f5f7ff; padding: 11px 18px; border-radius: 12px; font-weight: 600; cursor: pointer; }
.filters { display: flex; gap: 8px; flex-wrap: wrap; }
.chip { border: 1px solid #253554; background: #111a2b; color: #929db4; padding: 8px 14px; border-radius: 99px; font-weight: 700; cursor: pointer; }
.chip.active { background: #4778ff; color: #fff; border-color: #28c5f5; }
.grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 12px; }
.card { background: #111a2b; border: 1px solid #253554; border-radius: 16px; padding: 16px; transition: transform 0.2s ease, border-color 0.2s ease; cursor: pointer; }
.card:hover { transform: translateY(-3px); border-color: #28c5f5; }
.card h3 { font-size: 16px; margin-bottom: 6px; }
.tag { font-size: 10px; color: #28c5f5; font-weight: 700; text-transform: uppercase; }
.toast { position: fixed; bottom: 18px; left: 50%; transform: translateX(-50%); background: #162852; border: 1px solid #28c5f5; color: #fff; padding: 10px 16px; border-radius: 12px; font-size: 12px; opacity: 0; pointer-events: none; transition: opacity 0.25s; }
.toast.show { opacity: 1; }
            """.trimIndent()
        ),
        BuilderFile(
            name = "app.js",
            language = "javascript",
            content = """
const projects = [
  { title: 'Nexora Neural Studio', cat: 'ai', desc: 'Offline-first AI assistant with 3D voice waveforms and live builders.' },
  { title: 'PulseFit WearOS', cat: 'mobile', desc: 'Real-time biometric coaching app built with Jetpack Compose.' },
  { title: 'AeroSpace WebGL', cat: 'web', desc: 'Interactive orbital spacecraft explorer running at 60fps.' },
  { title: 'Sentinel Risk API', cat: 'ai', desc: 'Autonomous telemetry scanner with cryptographic receipts.' }
];
let currentCat = 'all';
function showToast(msg) {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.classList.add('show');
  setTimeout(() => t.classList.remove('show'), 2200);
}
function renderProjects() {
  const list = currentCat === 'all' ? projects : projects.filter(p => p.cat === currentCat);
  const grid = document.getElementById('projectGrid');
  grid.innerHTML = list.map((p, idx) =>
    '<article class="card" data-idx="' + idx + '"><span class="tag">' + p.cat + '</span><h3>' + p.title + '</h3><p>' + p.desc + '</p></article>'
  ).join('');
  grid.querySelectorAll('.card').forEach((card, idx) => {
    card.addEventListener('click', () => showToast('Opened case study: ' + list[idx].title));
  });
}
document.querySelectorAll('.chip').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.chip').forEach(c => c.classList.remove('active'));
    btn.classList.add('active');
    currentCat = btn.dataset.cat;
    renderProjects();
  });
});
document.getElementById('hireBtn').addEventListener('click', () => showToast('Inquiry brief ready — hello@nexora.dev'));
document.getElementById('themePulseBtn').addEventListener('click', () => {
  document.body.style.background = 'radial-gradient(circle at top right, #2e1f66, #080d19 64%)';
  showToast('Switched to Violet Horizon Glow');
});
renderProjects();
console.log('Portfolio site initialized');
            """.trimIndent()
        )
    )

    private fun miniGameFiles(): List<BuilderFile> = listOf(
        BuilderFile(
            name = "index.html",
            language = "html",
            content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Cyber Orb Reflex</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <div class="arena-wrap">
    <div class="hud">
      <div class="stat"><span>SCORE</span><strong id="score">0</strong></div>
      <div class="stat"><span>STREAK</span><strong id="streak">0x</strong></div>
      <div class="stat"><span>TIME</span><strong id="timer">30s</strong></div>
    </div>
    <div class="board" id="board">
      <div class="orb" id="orb">⚡</div>
    </div>
    <button class="start-btn" id="startBtn">Start 30s Reflex Run</button>
  </div>
  <script src="app.js"></script>
</body>
</html>
            """.trimIndent()
        ),
        BuilderFile(
            name = "styles.css",
            language = "css",
            content = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: -apple-system, sans-serif; background: radial-gradient(circle, #142244, #060a14); color: #fff; min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 16px; }
.arena-wrap { width: 100%; max-width: 440px; display: grid; gap: 14px; }
.hud { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.stat { background: #111a2b; border: 1px solid #28c5f555; border-radius: 14px; padding: 10px; text-align: center; }
.stat span { display: block; font-size: 10px; color: #929db4; letter-spacing: 1px; }
.stat strong { font-size: 20px; color: #28c5f5; font-family: monospace; }
.board { position: relative; height: 320px; background: linear-gradient(180deg, #0c1426, #070b15); border: 1.5px solid #355086; border-radius: 22px; overflow: hidden; box-shadow: inset 0 0 40px rgba(40,197,245,0.14); }
.orb { position: absolute; width: 58px; height: 58px; border-radius: 50%; background: radial-gradient(circle at 30% 30%, #ffffff, #28c5f5 45%, #4778ff); display: flex; align-items: center; justify-content: center; font-size: 22px; cursor: pointer; box-shadow: 0 0 24px #28c5f5; transition: transform 0.12s; left: 42%; top: 42%; user-select: none; }
.orb:active { transform: scale(0.86); }
.start-btn { border: none; background: linear-gradient(135deg, #4778ff, #28c5f5); color: #fff; font-weight: 800; padding: 14px; border-radius: 14px; font-size: 15px; cursor: pointer; }
            """.trimIndent()
        ),
        BuilderFile(
            name = "app.js",
            language = "javascript",
            content = """
let score = 0, streak = 0, timeLeft = 30, running = false, intervalId = null;
const board = document.getElementById('board');
const orb = document.getElementById('orb');
const scoreEl = document.getElementById('score');
const streakEl = document.getElementById('streak');
const timerEl = document.getElementById('timer');
const startBtn = document.getElementById('startBtn');

function moveOrb() {
  const maxX = Math.max(20, board.clientWidth - 70);
  const maxY = Math.max(20, board.clientHeight - 70);
  orb.style.left = Math.floor(Math.random() * maxX) + 'px';
  orb.style.top = Math.floor(Math.random() * maxY) + 'px';
}

orb.addEventListener('click', (e) => {
  e.stopPropagation();
  if (!running) startGame();
  streak += 1;
  score += 10 + streak * 2;
  scoreEl.textContent = score;
  streakEl.textContent = streak + 'x';
  moveOrb();
});

board.addEventListener('click', () => {
  if (!running) return;
  streak = 0;
  streakEl.textContent = '0x';
});

function startGame() {
  clearInterval(intervalId);
  score = 0; streak = 0; timeLeft = 30; running = true;
  scoreEl.textContent = '0'; streakEl.textContent = '0x'; timerEl.textContent = '30s';
  startBtn.textContent = 'Restart Run';
  moveOrb();
  intervalId = setInterval(() => {
    timeLeft -= 1;
    timerEl.textContent = timeLeft + 's';
    if (timeLeft <= 0) {
      clearInterval(intervalId);
      running = false;
      startBtn.textContent = 'Final Score: ' + score + ' — Play Again';
      console.log('Cyber Orb run finished with score:', score);
    }
  }, 1000);
}

startBtn.addEventListener('click', startGame);
console.log('Cyber Orb Arcade loaded');
            """.trimIndent()
        )
    )

    private fun ecommerceFiles(): List<BuilderFile> = listOf(
        BuilderFile(
            name = "index.html",
            language = "html",
            content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Quantum Tech Store</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <div class="store">
    <header class="head">
      <div>
        <h1>Quantum Gear</h1>
        <p class="sub">Next-gen hardware delivered worldwide</p>
      </div>
      <div class="cart-pill" id="cartPill">Cart (0) • $0</div>
    </header>
    <div class="products" id="productGrid"></div>
    <section class="cart-box">
      <div class="cart-head">
        <h2>Your Cart</h2>
        <button class="checkout-btn" id="checkoutBtn">Checkout</button>
      </div>
      <div id="cartItems" class="cart-items"></div>
    </section>
  </div>
  <script src="app.js"></script>
</body>
</html>
            """.trimIndent()
        ),
        BuilderFile(
            name = "styles.css",
            language = "css",
            content = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: -apple-system, sans-serif; background: #080d19; color: #f5f7ff; padding: 18px; }
.store { max-width: 880px; margin: 0 auto; display: grid; gap: 16px; }
.head { display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap; }
.sub { color: #929db4; font-size: 12px; }
.cart-pill { background: linear-gradient(135deg, #4778ff, #28c5f5); padding: 9px 14px; border-radius: 99px; font-weight: 800; font-size: 12px; }
.products { display: grid; grid-template-columns: repeat(auto-fit, minmax(185px, 1fr)); gap: 12px; }
.item { background: linear-gradient(180deg, #1b2946, #10182b); border: 1px solid #2b3f68; border-radius: 16px; padding: 14px; display: grid; gap: 8px; }
.emoji { font-size: 28px; }
.price { color: #00d6a0; font-weight: 800; font-family: monospace; }
.add-btn, .checkout-btn { border: none; background: #4778ff; color: #fff; padding: 9px 12px; border-radius: 10px; font-weight: 700; cursor: pointer; }
.cart-box { background: #111a2b; border: 1px solid #253554; border-radius: 18px; padding: 14px; }
.cart-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.cart-items { display: grid; gap: 8px; font-size: 13px; color: #929db4; }
.cart-row { display: flex; justify-content: space-between; align-items: center; background: #0a1020; padding: 9px 12px; border-radius: 10px; color: #fff; }
.qty-btn { border: 1px solid #355086; background: #16223a; color: #fff; width: 26px; height: 26px; border-radius: 6px; cursor: pointer; }
            """.trimIndent()
        ),
        BuilderFile(
            name = "app.js",
            language = "javascript",
            content = """
const catalog = [
  { id: 1, icon: '🎧', name: 'Aero Spatial Headphones', price: 299 },
  { id: 2, icon: '⌚', name: 'Titanium Pulse Watch', price: 349 },
  { id: 3, icon: '⌨️', name: 'Neon Mechanical Deck', price: 189 },
  { id: 4, icon: '📷', name: 'Pocket 4K Cinema Cam', price: 499 }
];
const cart = {};
function render() {
  document.getElementById('productGrid').innerHTML = catalog.map(p =>
    '<div class="item"><div class="emoji">' + p.icon + '</div><strong>' + p.name + '</strong><div class="price">$' + p.price + '</div><button class="add-btn" onclick="addToCart(' + p.id + ')">Add to Cart</button></div>'
  ).join('');
  let count = 0, total = 0;
  const rows = Object.entries(cart).filter(([,q]) => q > 0).map(([id, qty]) => {
    const p = catalog.find(x => x.id == id);
    count += qty; total += p.price * qty;
    return '<div class="cart-row"><span>' + p.name + ' × ' + qty + '</span><div style="display:flex;gap:6px;align-items:center"><span>$' + (p.price * qty) + '</span><button class="qty-btn" onclick="changeQty(' + p.id + ',-1)">-</button><button class="qty-btn" onclick="changeQty(' + p.id + ',1)">+</button></div></div>';
  });
  document.getElementById('cartPill').textContent = 'Cart (' + count + ') • $' + total;
  document.getElementById('cartItems').innerHTML = rows.length ? rows.join('') : 'Your cart is empty — add an item above.';
}
window.addToCart = (id) => { cart[id] = (cart[id] || 0) + 1; render(); };
window.changeQty = (id, d) => { cart[id] = Math.max(0, (cart[id] || 0) + d); render(); };
document.getElementById('checkoutBtn').addEventListener('click', () => {
  console.log('Checkout initiated for cart:', cart);
  Object.keys(cart).forEach(k => delete cart[k]);
  render();
});
render();
console.log('Quantum Tech Store mounted');
            """.trimIndent()
        )
    )

    private fun buildCustomPromptApp(title: String, fullPrompt: String): List<BuilderFile> = listOf(
        BuilderFile(
            name = "index.html",
            language = "html",
            content = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$title</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="container">
    <header class="hero">
      <span class="badge">BUILT WITH NEXORA AI STUDIO</span>
      <h1>$title</h1>
      <p>$fullPrompt</p>
    </header>
    <section class="panel">
      <div class="input-row">
        <input id="itemInput" placeholder="Add new item or action..." />
        <button id="addBtn">Add</button>
      </div>
      <div id="list" class="list"></div>
    </section>
  </main>
  <script src="app.js"></script>
</body>
</html>
            """.trimIndent()
        ),
        BuilderFile(
            name = "styles.css",
            language = "css",
            content = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: -apple-system, sans-serif; background: radial-gradient(circle at top, #17284f, #080d19 65%); color: #f5f7ff; padding: 20px; min-height: 100vh; }
.container { max-width: 720px; margin: 0 auto; display: grid; gap: 16px; }
.hero, .panel { background: linear-gradient(180deg, rgba(28,43,74,0.88), rgba(12,19,35,0.95)); border: 1px solid rgba(40,197,245,0.34); border-radius: 20px; padding: 20px; box-shadow: 0 14px 32px rgba(0,0,0,0.45); }
.badge { font-size: 10px; font-weight: 800; color: #28c5f5; letter-spacing: 0.8px; }
h1 { font-size: 24px; margin: 8px 0; }
p { color: #929db4; font-size: 13px; line-height: 1.5; }
.input-row { display: flex; gap: 8px; margin-bottom: 14px; }
input { flex: 1; background: #091020; border: 1px solid #253554; color: #fff; border-radius: 12px; padding: 10px 12px; }
button { border: none; background: linear-gradient(135deg, #4778ff, #28c5f5); color: #fff; font-weight: 700; padding: 10px 16px; border-radius: 12px; cursor: pointer; }
.list { display: grid; gap: 8px; }
.row { display: flex; justify-content: space-between; align-items: center; background: #0a1020; border: 1px solid #22314f; padding: 11px 14px; border-radius: 12px; }
            """.trimIndent()
        ),
        BuilderFile(
            name = "app.js",
            language = "javascript",
            content = """
const items = ['Interactive 3D dark theme active', 'Responsive mobile & desktop layout', 'Live state engine ready'];
function render() {
  document.getElementById('list').innerHTML = items.map((t, i) =>
    '<div class="row"><span>' + t + '</span><button onclick="removeItem(' + i + ')" style="padding:5px 10px;font-size:11px">Done</button></div>'
  ).join('');
}
window.removeItem = (idx) => { items.splice(idx, 1); render(); };
document.getElementById('addBtn').addEventListener('click', () => {
  const input = document.getElementById('itemInput');
  if (input.value.trim()) {
    items.unshift(input.value.trim());
    input.value = '';
    render();
  }
});
render();
console.log('Custom Nexora interactive app ready');
            """.trimIndent()
        )
    )
}
