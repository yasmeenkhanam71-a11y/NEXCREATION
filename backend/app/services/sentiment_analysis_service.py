"""
Sentiment and Trend Analysis Engine for RAG Document Search Results
Computes sentiment polarity, confidence, keyword markers, and document-level aggregations.
Generates an interactive, responsive React + Recharts visualization component for WebViews and browser dashboards.
"""

import json
import logging
import math
import re
from typing import List, Dict, Any, Optional

from ..schemas.rag import (
    RetrievedChunkCitation,
    ChunkSentiment,
    DocumentSentimentSummary,
    SentimentTrendPoint,
    RAGAnalyticsResponse,
)

logger = logging.getLogger("nexora.analytics")

# Comprehensive lexical sentiment dictionaries with domain-specific weightings
POSITIVE_LEXICON = {
    "success": 0.85, "successful": 0.85, "successfully": 0.85, "achieved": 0.75, "achievement": 0.80,
    "optimal": 0.80, "optimize": 0.75, "optimized": 0.75, "optimization": 0.75, "growth": 0.70,
    "growing": 0.65, "increase": 0.60, "increased": 0.60, "efficient": 0.80, "efficiency": 0.80,
    "breakthrough": 0.90, "positive": 0.70, "benefit": 0.75, "beneficial": 0.75, "effective": 0.75,
    "innovative": 0.80, "innovation": 0.80, "robust": 0.75, "stable": 0.70, "stability": 0.75,
    "solution": 0.65, "improve": 0.75, "improved": 0.75, "improvement": 0.75, "excel": 0.85,
    "excellent": 0.85, "advantage": 0.75, "profit": 0.80, "profitable": 0.80, "reliable": 0.75,
    "reliability": 0.80, "secure": 0.70, "security": 0.70, "high-performance": 0.85, "scalable": 0.75,
    "scalability": 0.75, "strength": 0.70, "superior": 0.80, "win": 0.80, "complete": 0.60,
    "completed": 0.65, "accelerate": 0.70, "gain": 0.65, "promising": 0.70, "thrive": 0.80
}

NEGATIVE_LEXICON = {
    "failure": -0.85, "failed": -0.85, "failing": -0.85, "fail": -0.80, "risk": -0.70, "risks": -0.70,
    "risky": -0.75, "vulnerability": -0.85, "vulnerabilities": -0.85, "vulnerable": -0.85,
    "bottleneck": -0.75, "bottlenecks": -0.75, "decline": -0.75, "declining": -0.75, "error": -0.70,
    "errors": -0.70, "bug": -0.65, "bugs": -0.65, "critical": -0.65, "delay": -0.65, "delayed": -0.65,
    "loss": -0.80, "losses": -0.80, "lost": -0.75, "downtime": -0.85, "outage": -0.85,
    "decrease": -0.60, "decreased": -0.60, "threat": -0.80, "threats": -0.80, "bad": -0.70,
    "flaw": -0.75, "flaws": -0.75, "defect": -0.80, "defects": -0.80, "severe": -0.75,
    "severity": -0.70, "warning": -0.60, "warn": -0.60, "problem": -0.65, "problems": -0.65,
    "issue": -0.55, "issues": -0.55, "damage": -0.80, "damaged": -0.80, "breach": -0.90,
    "compromised": -0.85, "decay": -0.75, "stagnant": -0.65, "poor": -0.70, "slow": -0.50
}

NEGATIONS = {"not", "never", "no", "hardly", "barely", "scarcely", "without", "neither", "nor"}
INTENSIFIERS = {"very": 1.4, "extremely": 1.6, "highly": 1.5, "significantly": 1.4, "substantially": 1.3}


class SentimentAnalysisService:
    """
    Analyzes sentiment polarity, confidence, and trends in retrieved document search results.
    """

    def analyze_chunk_sentiment(self, text: str) -> Dict[str, Any]:
        """Calculates sentiment polarity score (-1.0 to +1.0) and confidence for a text chunk."""
        words = re.findall(r'\b[a-zA-Z\-]+\b', text.lower())
        if not words:
            return {"score": 0.0, "label": "neutral", "confidence": 0.5, "keywords": []}

        score = 0.0
        detected_keywords = []
        weight_sum = 0.0

        for i, w in enumerate(words):
            val = 0.0
            kw_type = None

            if w in POSITIVE_LEXICON:
                val = POSITIVE_LEXICON[w]
                kw_type = f"+{w}"
            elif w in NEGATIVE_LEXICON:
                val = NEGATIVE_LEXICON[w]
                kw_type = f"-{w}"

            if val != 0.0:
                # Check preceding 1-2 words for negation or intensifiers
                prev_1 = words[i - 1] if i > 0 else ""
                prev_2 = words[i - 2] if i > 1 else ""

                if prev_1 in NEGATIONS or prev_2 in NEGATIONS:
                    val = -val * 0.8
                    kw_type = f"not_{w}"
                elif prev_1 in INTENSIFIERS:
                    val = val * INTENSIFIERS[prev_1]

                score += val
                weight_sum += abs(val)
                detected_keywords.append(kw_type)

        # Normalize score into [-1.0, 1.0] using hyperbolic tangent scaling
        normalized_score = math.tanh(score * 1.2) if weight_sum > 0 else 0.0

        if normalized_score >= 0.15:
            label = "positive"
        elif normalized_score <= -0.15:
            label = "negative"
        else:
            label = "neutral"

        confidence = min(0.99, max(0.40, 0.45 + (weight_sum * 0.12)))

        return {
            "score": round(normalized_score, 3),
            "label": label,
            "confidence": round(confidence, 3),
            "keywords": detected_keywords[:6]
        }

    def analyze_search_results(
        self,
        query: str,
        citations: List[RetrievedChunkCitation]
    ) -> RAGAnalyticsResponse:
        """
        Analyzes a set of retrieved citations:
        - Sentiment per chunk
        - Sentiment per document
        - Sequential/temporal trend curve
        - Overall summary distribution
        """
        if not citations:
            return RAGAnalyticsResponse(
                query=query,
                total_chunks_analyzed=0,
                sentiment_distribution={"positive": 0, "neutral": 0, "negative": 0},
                average_sentiment_score=0.0,
                overall_sentiment_label="neutral",
                document_summaries=[],
                trend_points=[],
                chunk_sentiments=[],
                visualization_url="/api/v1/rag/analytics/visualize"
            )

        chunk_sentiments: List[ChunkSentiment] = []
        doc_stats: Dict[str, Dict[str, Any]] = {}
        total_score = 0.0
        dist = {"positive": 0, "neutral": 0, "negative": 0}
        trend_points: List[SentimentTrendPoint] = []

        for idx, cit in enumerate(citations, start=1):
            sent = self.analyze_chunk_sentiment(cit.excerpt)
            score = sent["score"]
            label = sent["label"]
            conf = sent["confidence"]

            total_score += score
            dist[label] += 1

            chunk_obj = ChunkSentiment(
                chunk_index=cit.chunk_index,
                document_id=cit.document_id,
                filename=cit.filename,
                section_title=cit.section_title,
                sentiment_label=label,
                sentiment_score=score,
                confidence=conf,
                relevance_score=cit.similarity_score,
                keywords=sent["keywords"],
                excerpt=cit.excerpt
            )
            chunk_sentiments.append(chunk_obj)

            # Trend Point
            trend_label = f"P{idx}: {cit.filename[:10]}"
            trend_points.append(
                SentimentTrendPoint(
                    point_index=idx,
                    label=trend_label,
                    sentiment_score=score,
                    relevance_score=cit.similarity_score,
                    sentiment_label=label,
                    filename=cit.filename
                )
            )

            # Document aggregation
            d_id = cit.document_id
            if d_id not in doc_stats:
                doc_stats[d_id] = {
                    "document_id": d_id,
                    "filename": cit.filename,
                    "total_chunks": 0,
                    "positive_count": 0,
                    "neutral_count": 0,
                    "negative_count": 0,
                    "score_sum": 0.0
                }
            doc_stats[d_id]["total_chunks"] += 1
            doc_stats[d_id][f"{label}_count"] += 1
            doc_stats[d_id]["score_sum"] += score

        doc_summaries = []
        for d_id, stats in doc_stats.items():
            tot = stats["total_chunks"]
            avg = stats["score_sum"] / tot if tot > 0 else 0.0
            pos = stats["positive_count"]
            neg = stats["negative_count"]
            neu = stats["neutral_count"]

            if pos > neg and pos >= neu:
                pred = "positive"
            elif neg > pos and neg >= neu:
                pred = "negative"
            else:
                pred = "neutral"

            doc_summaries.append(
                DocumentSentimentSummary(
                    document_id=d_id,
                    filename=stats["filename"],
                    total_chunks=tot,
                    positive_count=pos,
                    neutral_count=neu,
                    negative_count=neg,
                    average_sentiment=round(avg, 3),
                    predominant_sentiment=pred
                )
            )

        avg_overall = total_score / len(citations) if citations else 0.0
        if avg_overall >= 0.15:
            overall_label = "positive"
        elif avg_overall <= -0.15:
            overall_label = "negative"
        else:
            overall_label = "neutral"

        return RAGAnalyticsResponse(
            query=query,
            total_chunks_analyzed=len(citations),
            sentiment_distribution=dist,
            average_sentiment_score=round(avg_overall, 3),
            overall_sentiment_label=overall_label,
            document_summaries=doc_summaries,
            trend_points=trend_points,
            chunk_sentiments=chunk_sentiments,
            visualization_url="/api/v1/rag/analytics/visualize"
        )

    def render_recharts_dashboard_html(self, analytics: RAGAnalyticsResponse) -> str:
        """
        Renders a self-contained, responsive React + Recharts interactive HTML application.
        Embeds clean JSON analytics data directly for instant rendering in WebViews and browsers.
        """
        data_json = json.dumps({
            "query": analytics.query,
            "total_chunks": analytics.total_chunks_analyzed,
            "distribution": analytics.sentiment_distribution,
            "avg_sentiment": analytics.average_sentiment_score,
            "overall_label": analytics.overall_sentiment_label,
            "documents": [d.dict() for d in analytics.document_summaries],
            "trend_points": [t.dict() for t in analytics.trend_points],
            "chunks": [c.dict() for c in analytics.chunk_sentiments]
        })

        return f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <title>RAG Search Sentiment & Trend Analytics</title>
  <!-- Tailwind CSS CDN for modern responsive styling -->
  <script src="https://cdn.tailwindcss.com"></script>
  <!-- React 18, ReactDOM, and Recharts CDNs -->
  <script src="https://unpkg.com/react@18/umd/react.production.min.js" crossorigin></script>
  <script src="https://unpkg.com/react-dom@18/umd/react-dom.production.min.js" crossorigin></script>
  <script src="https://unpkg.com/prop-types@15.8.1/prop-types.min.js"></script>
  <script src="https://unpkg.com/recharts@2.12.7/umd/Recharts.js" crossorigin></script>
  <style>
    body {{
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
      background-color: #0b0f19;
      color: #f1f5f9;
      margin: 0;
      padding: 0;
      -webkit-font-smoothing: antialiased;
    }}
    .recharts-default-tooltip {{
      background-color: rgba(15, 23, 42, 0.95) !important;
      border: 1px solid #334155 !important;
      border-radius: 8px !important;
      box-shadow: 0 10px 25px rgba(0,0,0,0.5) !important;
      color: #f8fafc !important;
      font-size: 12px !important;
    }}
    /* Custom Scrollbar */
    ::-webkit-scrollbar {{
      width: 6px;
      height: 6px;
    }}
    ::-webkit-scrollbar-track {{
      background: #0f172a;
    }}
    ::-webkit-scrollbar-thumb {{
      background: #334155;
      border-radius: 3px;
    }}
  </style>
</head>
<body class="p-3 sm:p-6 min-h-screen">
  <div id="root"></div>

  <script>
    const INITIAL_DATA = {data_json};

    const {{
      ResponsiveContainer, AreaChart, Area, LineChart, Line, BarChart, Bar,
      PieChart, Pie, Cell, ComposedChart, XAxis, YAxis, CartesianGrid,
      Tooltip, Legend, ReferenceLine
    }} = window.Recharts;

    const COLORS = {{
      positive: '#10b981', // emerald
      neutral: '#64748b',  // slate
      negative: '#ef4444', // rose/red
      relevance: '#6366f1', // indigo
      accent: '#38bdf8'     // sky
    }};

    function AnalyticsDashboard() {{
      const [activeTab, setActiveTab] = React.useState('trends');
      const data = INITIAL_DATA;

      // Prepare Trend Data for Recharts
      const trendData = data.trend_points.map((pt, i) => ({{
        name: `P${{pt.point_index}}`,
        fullLabel: pt.label,
        filename: pt.filename,
        sentimentScore: Math.round(pt.sentiment_score * 100),
        relevanceScore: Math.round(pt.relevance_score * 100),
        rawSentiment: pt.sentiment_score,
        label: pt.sentiment_label
      }}));

      // Prepare Document Bar Data
      const docData = data.documents.map(d => ({{
        name: d.filename.length > 14 ? d.filename.substring(0, 12) + '..' : d.filename,
        fullName: d.filename,
        Positive: d.positive_count,
        Neutral: d.neutral_count,
        Negative: d.negative_count,
        total: d.total_chunks,
        avgSentiment: Math.round(d.average_sentiment * 100)
      }}));

      // Prepare Pie Data
      const pieData = [
        {{ name: 'Positive', value: data.distribution.positive, color: COLORS.positive }},
        {{ name: 'Neutral', value: data.distribution.neutral, color: COLORS.neutral }},
        {{ name: 'Negative', value: data.distribution.negative, color: COLORS.negative }}
      ].filter(d => d.value > 0);

      const getSentimentBadge = (label) => {{
        if (label === 'positive') {{
          return React.createElement('span', {{ className: 'px-2.5 py-1 text-xs font-semibold rounded-full bg-emerald-950 text-emerald-300 border border-emerald-800' }}, '● Positive');
        }} else if (label === 'negative') {{
          return React.createElement('span', {{ className: 'px-2.5 py-1 text-xs font-semibold rounded-full bg-rose-950 text-rose-300 border border-rose-800' }}, '● Negative');
        }}
        return React.createElement('span', {{ className: 'px-2.5 py-1 text-xs font-semibold rounded-full bg-slate-800 text-slate-300 border border-slate-700' }}, '● Neutral');
      }};

      return React.createElement('div', {{ className: 'max-w-6xl mx-auto space-y-5' }},
        // Header
        React.createElement('div', {{ className: 'flex flex-col md:flex-row md:items-center justify-between pb-4 border-b border-slate-800 gap-3' }},
          React.createElement('div', null,
            React.createElement('div', {{ className: 'flex items-center gap-2' }},
              React.createElement('span', {{ className: 'p-1.5 bg-indigo-900/60 rounded-lg text-indigo-400 font-bold text-xs' }}, 'RECHARTS'),
              React.createElement('h1', {{ className: 'text-xl font-bold tracking-tight text-white' }}, 'RAG Result Trends & Sentiment')
            ),
            React.createElement('p', {{ className: 'text-xs text-slate-400 mt-1' }},
              'Query: ',
              React.createElement('span', {{ className: 'text-indigo-300 font-medium italic' }}, `"${{data.query}}"`)
            )
          ),
          React.createElement('div', {{ className: 'flex items-center gap-2' }},
            getSentimentBadge(data.overall_label),
            React.createElement('div', {{ className: 'text-right' }},
              React.createElement('div', {{ className: 'text-xs text-slate-400' }}, 'Avg Polarity'),
              React.createElement('div', {{ className: 'text-sm font-bold text-white font-mono' }}, `${{data.avg_sentiment > 0 ? '+' : ''}}${{(data.avg_sentiment * 100).toFixed(1)}}%`)
            )
          )
        ),

        // KPI Summary Cards
        React.createElement('div', {{ className: 'grid grid-cols-2 sm:grid-cols-4 gap-3' }},
          React.createElement('div', {{ className: 'bg-slate-900/80 p-3.5 rounded-xl border border-slate-800 shadow-sm' }},
            React.createElement('div', {{ className: 'text-xs text-slate-400' }}, 'Analyzed Chunks'),
            React.createElement('div', {{ className: 'text-2xl font-bold text-white mt-1' }}, data.total_chunks)
          ),
          React.createElement('div', {{ className: 'bg-slate-900/80 p-3.5 rounded-xl border border-slate-800 shadow-sm' }},
            React.createElement('div', {{ className: 'text-xs text-emerald-400 flex items-center gap-1' }}, 'Positive Chunks'),
            React.createElement('div', {{ className: 'text-2xl font-bold text-emerald-400 mt-1' }}, data.distribution.positive)
          ),
          React.createElement('div', {{ className: 'bg-slate-900/80 p-3.5 rounded-xl border border-slate-800 shadow-sm' }},
            React.createElement('div', {{ className: 'text-xs text-slate-400 flex items-center gap-1' }}, 'Neutral Chunks'),
            React.createElement('div', {{ className: 'text-2xl font-bold text-slate-300 mt-1' }}, data.distribution.neutral)
          ),
          React.createElement('div', {{ className: 'bg-slate-900/80 p-3.5 rounded-xl border border-slate-800 shadow-sm' }},
            React.createElement('div', {{ className: 'text-xs text-rose-400 flex items-center gap-1' }}, 'Negative / Risk'),
            React.createElement('div', {{ className: 'text-2xl font-bold text-rose-400 mt-1' }}, data.distribution.negative)
          )
        ),

        // Navigation Tabs
        React.createElement('div', {{ className: 'flex space-x-2 border-b border-slate-800 pb-2 overflow-x-auto text-sm' }},
          [
            {{ id: 'trends', label: '📈 Sentiment & Relevance Trend' }},
            {{ id: 'docs', label: '📊 Document Breakdown' }},
            {{ id: 'donut', label: '🍩 Sentiment Composition' }},
            {{ id: 'chunks', label: '📑 Chunk Provenance' }}
          ].map(tab => 
            React.createElement('button', {{
              key: tab.id,
              onClick: () => setActiveTab(tab.id),
              className: `px-3.5 py-1.5 rounded-lg font-medium transition text-xs sm:text-sm whitespace-nowrap ${{
                activeTab === tab.id
                  ? 'bg-indigo-600 text-white shadow-md'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800'
              }}`
            }}, tab.label)
          )
        ),

        // Chart 1: Area / Line Trend Chart
        activeTab === 'trends' && React.createElement('div', {{ className: 'bg-slate-900/80 p-4 sm:p-5 rounded-2xl border border-slate-800' }},
          React.createElement('div', {{ className: 'flex justify-between items-center mb-4' }},
            React.createElement('div', null,
              React.createElement('h3', {{ className: 'font-semibold text-white text-sm' }}, 'Passage Trajectory: Polarity vs Search Relevance'),
              React.createElement('p', {{ className: 'text-xs text-slate-400' }}, 'Normalized percentage score (-100% to +100% sentiment, 0% to 100% relevance)')
            )
          ),
          React.createElement('div', {{ style: {{ width: '100%', height: 320 }} }},
            React.createElement(ResponsiveContainer, null,
              React.createElement(ComposedChart, {{ data: trendData, margin: {{ top: 10, right: 20, left: -20, bottom: 0 }} }},
                React.createElement('defs', null,
                  React.createElement('linearGradient', {{ id: 'colorSent', x1: '0', y1: '0', x2: '0', y2: '1' }},
                    React.createElement('stop', {{ offset: '5%', stopColor: COLORS.positive, stopOpacity: 0.8 }}),
                    React.createElement('stop', {{ offset: '95%', stopColor: COLORS.positive, stopOpacity: 0.05 }})
                  ),
                  React.createElement('linearGradient', {{ id: 'colorRel', x1: '0', y1: '0', x2: '0', y2: '1' }},
                    React.createElement('stop', {{ offset: '5%', stopColor: COLORS.relevance, stopOpacity: 0.6 }}),
                    React.createElement('stop', {{ offset: '95%', stopColor: COLORS.relevance, stopOpacity: 0.0 }})
                  )
                ),
                React.createElement(CartesianGrid, {{ strokeDasharray: '3 3', stroke: '#1e293b' }}),
                React.createElement(XAxis, {{ dataKey: 'name', stroke: '#64748b', fontSize: 11 }}),
                React.createElement(YAxis, {{ stroke: '#64748b', fontSize: 11, domain: [-100, 100] }}),
                React.createElement(ReferenceLine, {{ y: 0, stroke: '#475569', strokeDasharray: '2 2' }}),
                React.createElement(Tooltip, {{
                  content: ({{ active, payload }}) => {{
                    if (active && payload && payload.length) {{
                      const p = payload[0].payload;
                      return React.createElement('div', {{ className: 'bg-slate-900 border border-slate-700 p-2.5 rounded-lg shadow-lg text-xs' }},
                        React.createElement('div', {{ className: 'font-bold text-white mb-1' }}, `${{p.fullLabel}}`),
                        React.createElement('div', {{ className: 'text-slate-400 mb-1' }}, `Source: ${{p.filename}}`),
                        React.createElement('div', {{ className: 'text-emerald-400' }}, `Sentiment: ${{p.sentimentScore}}% (${{p.label}})`),
                        React.createElement('div', {{ className: 'text-indigo-400' }}, `Relevance: ${{p.relevanceScore}}%`)
                      );
                    }}
                    return null;
                  }}
                }}),
                React.createElement(Legend, {{ wrapperStyle: {{ fontSize: '11px', paddingTop: '10px' }} }}),
                React.createElement(Area, {{ type: 'monotone', dataKey: 'sentimentScore', name: 'Sentiment Score (%)', stroke: COLORS.positive, fillOpacity: 1, fill: 'url(#colorSent)' }}),
                React.createElement(Line, {{ type: 'monotone', dataKey: 'relevanceScore', name: 'Relevance Score (%)', stroke: COLORS.relevance, strokeWidth: 2, dot: {{ r: 3 }} }})
              )
            )
          )
        ),

        // Chart 2: Document Breakdown BarChart
        activeTab === 'docs' && React.createElement('div', {{ className: 'bg-slate-900/80 p-4 sm:p-5 rounded-2xl border border-slate-800' }},
          React.createElement('div', {{ className: 'mb-4' }},
            React.createElement('h3', {{ className: 'font-semibold text-white text-sm' }}, 'Sentiment Distribution by Document Source'),
            React.createElement('p', {{ className: 'text-xs text-slate-400' }}, 'Chunk count categorized into positive, neutral, and negative tones per file')
          ),
          React.createElement('div', {{ style: {{ width: '100%', height: 320 }} }},
            React.createElement(ResponsiveContainer, null,
              React.createElement(BarChart, {{ data: docData, margin: {{ top: 10, right: 20, left: -20, bottom: 20 }} }},
                React.createElement(CartesianGrid, {{ strokeDasharray: '3 3', stroke: '#1e293b' }}),
                React.createElement(XAxis, {{ dataKey: 'name', stroke: '#64748b', fontSize: 11 }}),
                React.createElement(YAxis, {{ stroke: '#64748b', fontSize: 11, allowDecimals: false }}),
                React.createElement(Tooltip, {{
                  content: ({{ active, payload }}) => {{
                    if (active && payload && payload.length) {{
                      const p = payload[0].payload;
                      return React.createElement('div', {{ className: 'bg-slate-900 border border-slate-700 p-2.5 rounded-lg shadow-lg text-xs' }},
                        React.createElement('div', {{ className: 'font-bold text-white mb-1' }}, p.fullName),
                        React.createElement('div', {{ className: 'text-emerald-400' }}, `Positive: ${{p.Positive}}`),
                        React.createElement('div', {{ className: 'text-slate-400' }}, `Neutral: ${{p.Neutral}}`),
                        React.createElement('div', {{ className: 'text-rose-400' }}, `Negative: ${{p.Negative}}`),
                        React.createElement('div', {{ className: 'text-indigo-300 mt-1 border-t border-slate-800 pt-1' }}, `Avg Polarity: ${{p.avgSentiment}}%`)
                      );
                    }}
                    return null;
                  }}
                }}),
                React.createElement(Legend, {{ wrapperStyle: {{ fontSize: '11px', paddingTop: '10px' }} }}),
                React.createElement(Bar, {{ dataKey: 'Positive', fill: COLORS.positive, radius: [4, 4, 0, 0] }}),
                React.createElement(Bar, {{ dataKey: 'Neutral', fill: COLORS.neutral, radius: [4, 4, 0, 0] }}),
                React.createElement(Bar, {{ dataKey: 'Negative', fill: COLORS.negative, radius: [4, 4, 0, 0] }})
              )
            )
          )
        ),

        // Chart 3: Pie / Donut Chart
        activeTab === 'donut' && React.createElement('div', {{ className: 'bg-slate-900/80 p-4 sm:p-5 rounded-2xl border border-slate-800' }},
          React.createElement('div', {{ className: 'mb-4' }},
            React.createElement('h3', {{ className: 'font-semibold text-white text-sm' }}, 'Overall Sentiment Composition'),
            React.createElement('p', {{ className: 'text-xs text-slate-400' }}, 'Relative proportion of positive, neutral, and negative passages')
          ),
          React.createElement('div', {{ style: {{ width: '100%', height: 320 }} }},
            React.createElement(ResponsiveContainer, null,
              React.createElement(PieChart, null,
                React.createElement(Pie, {{
                  data: pieData,
                  cx: '50%',
                  cy: '50%',
                  innerRadius: 65,
                  outerRadius: 100,
                  paddingAngle: 4,
                  dataKey: 'value',
                  label: ({{ name, percent }}) => `${{name}} (${{(percent * 100).toFixed(0)}}%)`
                }},
                  pieData.map((entry, index) => 
                    React.createElement(Cell, {{ key: `cell-${{index}}`, fill: entry.color }})
                  )
                ),
                React.createElement(Tooltip, null),
                React.createElement(Legend, {{ wrapperStyle: {{ fontSize: '11px' }} }})
              )
            )
          )
        ),

        // Tab 4: Detailed Chunks Table
        activeTab === 'chunks' && React.createElement('div', {{ className: 'bg-slate-900/80 p-4 rounded-2xl border border-slate-800 overflow-x-auto' }},
          React.createElement('table', {{ className: 'w-full text-left text-xs' }},
            React.createElement('thead', {{ className: 'bg-slate-950/60 text-slate-400 uppercase tracking-wider border-b border-slate-800' }},
              React.createElement('tr', null,
                React.createElement('th', {{ className: 'p-2.5' }}, 'Source File'),
                React.createElement('th', {{ className: 'p-2.5' }}, 'Section'),
                React.createElement('th', {{ className: 'p-2.5' }}, 'Tone'),
                React.createElement('th', {{ className: 'p-2.5' }}, 'Polarity'),
                React.createElement('th', {{ className: 'p-2.5' }}, 'Relevance'),
                React.createElement('th', {{ className: 'p-2.5' }}, 'Excerpt')
              )
            ),
            React.createElement('tbody', {{ className: 'divide-y divide-slate-800' }},
              data.chunks.map((chk, i) => React.createElement('tr', {{ key: i, className: 'hover:bg-slate-800/40 transition' }},
                React.createElement('td', {{ className: 'p-2.5 font-medium text-white max-w-[120px] truncate' }}, chk.filename),
                React.createElement('td', {{ className: 'p-2.5 text-slate-400' }}, chk.section_title || 'General'),
                React.createElement('td', {{ className: 'p-2.5' }}, getSentimentBadge(chk.sentiment_label)),
                React.createElement('td', {{ className: 'p-2.5 font-mono text-slate-300' }}, `${{chk.sentiment_score > 0 ? '+' : ''}}${{(chk.sentiment_score * 100).toFixed(0)}}%`),
                React.createElement('td', {{ className: 'p-2.5 font-mono text-indigo-400' }}, `${{(chk.relevance_score * 100).toFixed(0)}}%`),
                React.createElement('td', {{ className: 'p-2.5 text-slate-300 max-w-xs truncate' }}, chk.excerpt)
              ))
            )
          )
        )
      );
    }}

    ReactDOM.render(React.createElement(AnalyticsDashboard), document.getElementById('root'));
  </script>
</body>
</html>"""


# Global sentiment analysis service singleton
sentiment_analysis_service = SentimentAnalysisService()
