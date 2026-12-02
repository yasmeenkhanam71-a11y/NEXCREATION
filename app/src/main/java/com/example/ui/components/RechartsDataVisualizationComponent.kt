package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.json.JSONArray
import org.json.JSONObject

/**
 * Data Model for a Document Search Result Chunk for Visualization
 */
data class VisualSearchChunk(
    val filename: String,
    val chunkIndex: Int,
    val text: String,
    val similarityScore: Float,
    val sectionTitle: String? = null
)

/**
 * Interactive Recharts Data Visualization Component for Jetpack Compose.
 * Displays trends, sentiment trajectory, and distribution derived from document search results.
 */
@Composable
fun RechartsDataVisualizationComponent(
    query: String,
    chunks: List<VisualSearchChunk>,
    modifier: Modifier = Modifier,
    heightDp: Int = 380,
    onClose: (() -> Unit)? = null
) {
    var isFullScreen by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }

    val positiveKeywords = remember {
        setOf(
            "success", "optimal", "growth", "efficient", "breakthrough",
            "solution", "improve", "high", "positive", "increase", "robust",
            "innovative", "reliable", "complete", "gain", "secure", "thrive"
        )
    }

    val negativeKeywords = remember {
        setOf(
            "failure", "risk", "vulnerability", "bottleneck", "decline",
            "error", "bug", "critical", "delay", "loss", "downtime",
            "decrease", "threat", "defect", "damage", "severe", "poor"
        )
    }

    // Build the dynamic Recharts HTML with embedded search data
    val rechartsHtml = remember(query, chunks, refreshKey) {
        buildRechartsHtml(
            query = query,
            chunks = chunks,
            positiveKeywords = positiveKeywords,
            negativeKeywords = negativeKeywords
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFF312E81), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Trends & Analytics",
                            tint = Color(0xFF818CF8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Recharts Trend & Sentiment",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF1E1B4B), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "REACT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA5B4FC)
                                )
                            }
                        }
                        Text(
                            text = if (chunks.isNotEmpty()) "${chunks.size} passages analyzed for \"$query\"" else "No search results to analyze",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { refreshKey++ },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Charts",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { isFullScreen = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Full Screen Visualizer",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Visualizer",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Embedded Recharts WebView
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
            ) {
                RechartsWebViewRenderer(
                    htmlContent = rechartsHtml,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    // Full Screen Modal Dialog
    if (isFullScreen) {
        Dialog(
            onDismissRequest = { isFullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF0B0F19)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = Color(0xFF818CF8)
                            )
                            Text(
                                text = "RAG Recharts Analytics Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        IconButton(onClick = { isFullScreen = false }) {
                            Icon(
                                imageVector = Icons.Default.FullscreenExit,
                                contentDescription = "Exit Fullscreen",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                    ) {
                        RechartsWebViewRenderer(
                            htmlContent = rechartsHtml,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Native Android WebView Wrapper configured for executing React + Recharts
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RechartsWebViewRenderer(
    htmlContent: String,
    modifier: Modifier = Modifier
) {
    var isLoading by remember { mutableStateOf(true) }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }
                    setBackgroundColor(0xFF0F172A.toInt())
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isLoading = false
                        }

                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: RenderProcessGoneDetail?
                        ): Boolean {
                            return true
                        }
                    }
                    loadDataWithBaseURL("https://nexora.applet/", htmlContent, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL("https://nexora.applet/", htmlContent, "text/html", "UTF-8", null)
            }
        )

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF6366F1),
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = "Rendering Recharts Engine...",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

/**
 * Builds the self-contained HTML page containing React, Recharts, and live search data.
 */
private fun buildRechartsHtml(
    query: String,
    chunks: List<VisualSearchChunk>,
    positiveKeywords: Set<String>,
    negativeKeywords: Set<String>
): String {
    // Generate JSON payload of analyzed chunks
    val trendArray = JSONArray()
    val docMap = mutableMapOf<String, MutableMap<String, Int>>()
    var totalPositive = 0
    var totalNeutral = 0
    var totalNegative = 0
    var totalScore = 0f

    chunks.forEachIndexed { index, chunk ->
        val textLower = chunk.text.lowercase()
        var posMatches = 0
        var negMatches = 0

        positiveKeywords.forEach { kw ->
            if (textLower.contains(kw)) posMatches++
        }
        negativeKeywords.forEach { kw ->
            if (textLower.contains(kw)) negMatches++
        }

        val rawScore = when {
            posMatches > negMatches -> (posMatches - negMatches) * 0.35f
            negMatches > posMatches -> (negMatches - posMatches) * -0.35f
            else -> 0.05f
        }
        val clampedScore = kotlin.math.max(-1.0f, kotlin.math.min(1.0f, rawScore))
        val sentimentLabel = when {
            clampedScore >= 0.15f -> "positive"
            clampedScore <= -0.15f -> "negative"
            else -> "neutral"
        }

        totalScore += clampedScore
        when (sentimentLabel) {
            "positive" -> totalPositive++
            "negative" -> totalNegative++
            else -> totalNeutral++
        }

        val pointObj = JSONObject().apply {
            put("point_index", index + 1)
            put("name", "P${index + 1}")
            put("filename", chunk.filename)
            put("section", chunk.sectionTitle ?: "General")
            put("sentimentScore", (clampedScore * 100).toInt())
            put("relevanceScore", (chunk.similarityScore * 100).toInt())
            put("label", sentimentLabel)
            put("excerpt", if (chunk.text.length > 80) chunk.text.substring(0, 80) + "..." else chunk.text)
        }
        trendArray.put(pointObj)

        val docStats = docMap.getOrPut(chunk.filename) {
            mutableMapOf("Positive" to 0, "Neutral" to 0, "Negative" to 0, "total" to 0)
        }
        docStats["total"] = docStats["total"]!! + 1
        when (sentimentLabel) {
            "positive" -> docStats["Positive"] = docStats["Positive"]!! + 1
            "negative" -> docStats["Negative"] = docStats["Negative"]!! + 1
            else -> docStats["Neutral"] = docStats["Neutral"]!! + 1
        }
    }

    val docArray = JSONArray()
    docMap.forEach { (fname, stats) ->
        val dObj = JSONObject().apply {
            put("name", if (fname.length > 12) fname.substring(0, 10) + ".." else fname)
            put("fullName", fname)
            put("Positive", stats["Positive"])
            put("Neutral", stats["Neutral"])
            put("Negative", stats["Negative"])
            put("total", stats["total"])
        }
        docArray.put(dObj)
    }

    val avgScore = if (chunks.isNotEmpty()) totalScore / chunks.size else 0f
    val overallLabel = when {
        avgScore >= 0.15f -> "Positive"
        avgScore <= -0.15f -> "Negative"
        else -> "Neutral"
    }

    val jsonConfig = JSONObject().apply {
        put("query", query)
        put("total_chunks", chunks.size)
        put("avg_sentiment", (avgScore * 100).toInt())
        put("overall_label", overallLabel)
        put("positive_count", totalPositive)
        put("neutral_count", totalNeutral)
        put("negative_count", totalNegative)
        put("trend_points", trendArray)
        put("documents", docArray)
    }.toString()

    return """<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <script src="https://cdn.tailwindcss.com"></script>
  <script src="https://unpkg.com/react@18/umd/react.production.min.js"></script>
  <script src="https://unpkg.com/react-dom@18/umd/react-dom.production.min.js"></script>
  <script src="https://unpkg.com/prop-types@15.8.1/prop-types.min.js"></script>
  <script src="https://unpkg.com/recharts@2.12.7/umd/Recharts.js"></script>
  <style>
    body { background-color: #0b0f19; color: #f8fafc; margin: 0; padding: 10px; font-family: system-ui, sans-serif; }
    .recharts-default-tooltip { background: #0f172a !important; border: 1px solid #334155 !important; border-radius: 8px !important; color: #f8fafc !important; font-size: 11px !important; }
  </style>
</head>
<body>
  <div id="root"></div>
  <script>
    const CONFIG = $jsonConfig;
    const { ResponsiveContainer, AreaChart, Area, Line, BarChart, Bar, PieChart, Pie, Cell, ComposedChart, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ReferenceLine } = window.Recharts;
    const COLORS = { pos: '#10b981', neu: '#64748b', neg: '#ef4444', rel: '#6366f1' };

    function App() {
      const [tab, setTab] = React.useState('trends');
      const pieData = [
        { name: 'Positive', value: CONFIG.positive_count, color: COLORS.pos },
        { name: 'Neutral', value: CONFIG.neutral_count, color: COLORS.neu },
        { name: 'Negative', value: CONFIG.negative_count, color: COLORS.neg }
      ].filter(d => d.value > 0);

      return React.createElement('div', { className: 'space-y-3' },
        // Tabs
        React.createElement('div', { className: 'flex space-x-1.5 border-b border-slate-800 pb-2 text-xs overflow-x-auto' },
          [
            { id: 'trends', label: '📈 Trends & Sentiment' },
            { id: 'docs', label: '📊 File Breakdown' },
            { id: 'donut', label: '🍩 Tone Share' }
          ].map(t => React.createElement('button', {
            key: t.id,
            onClick: () => setTab(t.id),
            className: 'px-3 py-1 rounded-md font-medium ' + (tab === t.id ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white bg-slate-800/60')
          }, t.label))
        ),

        // KPI stats
        React.createElement('div', { className: 'grid grid-cols-3 gap-2 text-center text-xs' },
          React.createElement('div', { className: 'bg-slate-900 p-2 rounded-lg border border-slate-800' },
            React.createElement('div', { className: 'text-slate-400 text-[10px]' }, 'Analyzed Passages'),
            React.createElement('div', { className: 'font-bold text-white text-base' }, CONFIG.total_chunks)
          ),
          React.createElement('div', { className: 'bg-slate-900 p-2 rounded-lg border border-slate-800' },
            React.createElement('div', { className: 'text-slate-400 text-[10px]' }, 'Predominant Tone'),
            React.createElement('div', { className: 'font-bold ' + (CONFIG.overall_label === 'Positive' ? 'text-emerald-400' : CONFIG.overall_label === 'Negative' ? 'text-rose-400' : 'text-slate-300') + ' text-base' }, CONFIG.overall_label)
          ),
          React.createElement('div', { className: 'bg-slate-900 p-2 rounded-lg border border-slate-800' },
            React.createElement('div', { className: 'text-slate-400 text-[10px]' }, 'Avg Polarity'),
            React.createElement('div', { className: 'font-bold text-indigo-400 text-base font-mono' }, (CONFIG.avg_sentiment > 0 ? '+' : '') + CONFIG.avg_sentiment + '%')
          )
        ),

        // Tab: Trends
        tab === 'trends' && React.createElement('div', { style: { width: '100%', height: 240 } },
          React.createElement(ResponsiveContainer, null,
            React.createElement(ComposedChart, { data: CONFIG.trend_points, margin: { top: 10, right: 10, left: -25, bottom: 0 } },
              React.createElement(CartesianGrid, { strokeDasharray: '3 3', stroke: '#1e293b' }),
              React.createElement(XAxis, { dataKey: 'name', stroke: '#64748b', fontSize: 10 }),
              React.createElement(YAxis, { stroke: '#64748b', fontSize: 10, domain: [-100, 100] }),
              React.createElement(ReferenceLine, { y: 0, stroke: '#334155' }),
              React.createElement(Tooltip, {
                content: ({ active, payload }) => {
                  if (active && payload && payload.length) {
                    const p = payload[0].payload;
                    return React.createElement('div', { className: 'bg-slate-900 p-2 border border-slate-700 rounded text-xs' },
                      React.createElement('div', { className: 'font-bold text-white' }, p.filename),
                      React.createElement('div', { className: 'text-emerald-400' }, 'Sentiment: ' + p.sentimentScore + '% (' + p.label + ')'),
                      React.createElement('div', { className: 'text-indigo-400' }, 'Relevance: ' + p.relevanceScore + '%')
                    );
                  }
                  return null;
                }
              }),
              React.createElement(Legend, { wrapperStyle: { fontSize: '10px' } }),
              React.createElement(Area, { type: 'monotone', dataKey: 'sentimentScore', name: 'Sentiment (%)', stroke: COLORS.pos, fill: COLORS.pos, fillOpacity: 0.2 }),
              React.createElement(Line, { type: 'monotone', dataKey: 'relevanceScore', name: 'Relevance (%)', stroke: COLORS.rel, strokeWidth: 2, dot: { r: 2 } })
            )
          )
        ),

        // Tab: File Breakdown
        tab === 'docs' && React.createElement('div', { style: { width: '100%', height: 240 } },
          React.createElement(ResponsiveContainer, null,
            React.createElement(BarChart, { data: CONFIG.documents, margin: { top: 10, right: 10, left: -25, bottom: 10 } },
              React.createElement(CartesianGrid, { strokeDasharray: '3 3', stroke: '#1e293b' }),
              React.createElement(XAxis, { dataKey: 'name', stroke: '#64748b', fontSize: 10 }),
              React.createElement(YAxis, { stroke: '#64748b', fontSize: 10 }),
              React.createElement(Tooltip, null),
              React.createElement(Legend, { wrapperStyle: { fontSize: '10px' } }),
              React.createElement(Bar, { dataKey: 'Positive', fill: COLORS.pos, radius: [2, 2, 0, 0] }),
              React.createElement(Bar, { dataKey: 'Neutral', fill: COLORS.neu, radius: [2, 2, 0, 0] }),
              React.createElement(Bar, { dataKey: 'Negative', fill: COLORS.neg, radius: [2, 2, 0, 0] })
            )
          )
        ),

        // Tab: Donut
        tab === 'donut' && React.createElement('div', { style: { width: '100%', height: 240 } },
          React.createElement(ResponsiveContainer, null,
            React.createElement(PieChart, null,
              React.createElement(Pie, {
                data: pieData,
                cx: '50%',
                cy: '50%',
                innerRadius: 50,
                outerRadius: 80,
                paddingAngle: 3,
                dataKey: 'value'
              }, pieData.map((e, i) => React.createElement(Cell, { key: i, fill: e.color }))),
              React.createElement(Tooltip, null),
              React.createElement(Legend, { wrapperStyle: { fontSize: '10px' } })
            )
          )
        )
      );
    }

    ReactDOM.render(React.createElement(App), document.getElementById('root'));
  </script>
</body>
</html>"""
}
