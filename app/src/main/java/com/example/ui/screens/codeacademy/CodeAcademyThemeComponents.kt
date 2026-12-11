package com.example.ui.screens.codeacademy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.KeyboardTab
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codeacademy.CodeDiagnostic
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Dedicated futuristic dark-mode neon-blue & neon-purple palette for NEXORA CODE ACADEMY.
 */
object AcademyColors {
    val BgCanvas = Color(0xFF070B16)
    val BgSurface = Color(0xFF0F1629)
    val BgElevated = Color(0xFF17223B)
    val BgEditor = Color(0xFF0B1120)
    val BorderSubtle = Color(0xFF233252)
    val BorderHighlight = Color(0xFF38BDF8)

    val NeonBlue = Color(0xFF38BDF8)
    val ElectricBlue = Color(0xFF3B82F6)
    val NeonPurple = Color(0xFF8B5CF6)
    val NeonViolet = Color(0xFFA855F7)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    val Success = Color(0xFF10B981)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFF43F5E)

    val SyntaxKeyword = Color(0xFFC084FC)
    val SyntaxBuiltin = Color(0xFF38BDF8)
    val SyntaxString = Color(0xFF34D399)
    val SyntaxNumber = Color(0xFFFBBF24)
    val SyntaxComment = Color(0xFF64748B)
}

/**
 * 3D-inspired futuristic dark bevel card with subtle neon-blue to neon-purple rim gradient.
 */
@Composable
fun Academy3DCard(
    modifier: Modifier = Modifier,
    accentColor: Color = AcademyColors.NeonBlue,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.52f),
            AcademyColors.BorderSubtle.copy(alpha = 0.7f),
            AcademyColors.NeonPurple.copy(alpha = 0.36f)
        )
    )
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            AcademyColors.BgElevated.copy(alpha = 0.94f),
            AcademyColors.BgSurface
        )
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
            .padding(16.dp),
        content = content
    )
}

@Composable
fun AcademySectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = AcademyColors.TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = AcademyColors.TextSecondary
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun AcademyNeonPill(
    text: String,
    selected: Boolean,
    accent: Color = AcademyColors.NeonBlue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val shape = RoundedCornerShape(999.dp)
    val bg = if (selected) accent.copy(alpha = 0.22f) else AcademyColors.BgSurface
    val border = if (selected) accent else AcademyColors.BorderSubtle
    val textColor = if (selected) AcademyColors.TextPrimary else AcademyColors.TextSecondary

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (selected) accent else AcademyColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = text,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AcademyStatTile(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Academy3DCard(modifier = modifier, accentColor = accent) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = AcademyColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = value,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = AcademyColors.TextPrimary
        )
    }
}

/**
 * Lightweight syntax highlighter for Python and multi-language code blocks inside NEXORA CODE ACADEMY.
 */
object CodeSyntaxHighlighter {
    private val keywords = setOf(
        "def", "return", "if", "elif", "else", "for", "in", "while", "break", "continue",
        "import", "from", "as", "class", "pass", "assert", "and", "or", "not", "True",
        "False", "None", "val", "var", "fun", "const", "let", "function", "async", "await",
        "SELECT", "FROM", "WHERE", "ORDER", "BY", "GROUP", "JOIN", "CREATE", "INDEX", "public", "static", "void", "fn", "struct"
    )
    private val builtins = setOf(
        "print", "len", "range", "sum", "max", "min", "round", "abs", "int", "float",
        "str", "list", "dict", "sorted", "type", "println", "console", "echo", "math", "hashlib"
    )

    fun highlight(code: String): AnnotatedString = buildAnnotatedString {
        append(code)
        // Comments (# ... or // ...)
        Regex("(#|//)[^\\n]*").findAll(code).forEach { m ->
            addStyle(SpanStyle(color = AcademyColors.SyntaxComment), m.range.first, m.range.last + 1)
        }
        // Strings ("..." or '...')
        Regex("(\"([^\"\\\\]|\\\\.)*\"|'([^'\\\\]|\\\\.)*')").findAll(code).forEach { m ->
            addStyle(SpanStyle(color = AcademyColors.SyntaxString), m.range.first, m.range.last + 1)
        }
        // Numbers
        Regex("\\b\\d+(\\.\\d+)?\\b").findAll(code).forEach { m ->
            addStyle(SpanStyle(color = AcademyColors.SyntaxNumber), m.range.first, m.range.last + 1)
        }
        // Words (keywords & builtins)
        Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b").findAll(code).forEach { m ->
            when (m.value) {
                in keywords -> addStyle(
                    SpanStyle(color = AcademyColors.SyntaxKeyword, fontWeight = FontWeight.SemiBold),
                    m.range.first,
                    m.range.last + 1
                )
                in builtins -> addStyle(
                    SpanStyle(color = AcademyColors.SyntaxBuiltin),
                    m.range.first,
                    m.range.last + 1
                )
            }
        }
    }
}

private class SyntaxVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = CodeSyntaxHighlighter.highlight(text.text),
            offsetMapping = OffsetMapping.Identity
        )
    }
}

/**
 * Interactive line-numbered syntax-highlighted code editor with optional auto-indent,
 * autocomplete chips, and inline static diagnostics.
 */
@Composable
fun AcademyCodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "CODE EDITOR",
    testTag: String = "academy_code_editor",
    diagnostics: List<CodeDiagnostic> = emptyList(),
    completions: List<String> = emptyList(),
    onApplyCompletion: ((String) -> Unit)? = null,
    onAutoIndent: (() -> Unit)? = null,
    minLines: Int = 8
) {
    val visualTransformation = remember { SyntaxVisualTransformation() }
    val lines = remember(code) { code.split("\n") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AcademyColors.BgEditor)
            .border(1.dp, AcademyColors.BorderSubtle, RoundedCornerShape(14.dp))
    ) {
        // Editor Header Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AcademyColors.BgSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(AcademyColors.Error))
                Box(Modifier.size(8.dp).clip(CircleShape).background(AcademyColors.Warning))
                Box(Modifier.size(8.dp).clip(CircleShape).background(AcademyColors.Success))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AcademyColors.NeonBlue
                )
            }
            if (onAutoIndent != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AcademyColors.BgElevated,
                    border = BorderStroke(1.dp, AcademyColors.BorderSubtle),
                    modifier = Modifier.clickable(onClick = onAutoIndent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.KeyboardTab,
                            contentDescription = "Auto-indent",
                            tint = AcademyColors.NeonBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Indent",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AcademyColors.TextPrimary
                        )
                    }
                }
            }
        }

        // Code area with line-number gutter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(28.dp)
                    .padding(end = 6.dp),
                horizontalAlignment = Alignment.End
            ) {
                val count = maxOf(lines.size, minLines)
                for (ln in 1..count) {
                    Text(
                        text = ln.toString(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = AcademyColors.TextMuted
                    )
                }
            }
            BasicTextField(
                value = code,
                onValueChange = onCodeChange,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = AcademyColors.TextPrimary
                ),
                cursorBrush = SolidColor(AcademyColors.NeonBlue),
                visualTransformation = visualTransformation,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = (minLines * 19).dp)
                    .testTag(testTag)
            )
        }

        // Autocomplete Suggestion Chips
        if (completions.isNotEmpty() && onApplyCompletion != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AcademyColors.BgSurface.copy(alpha = 0.7f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                completions.forEach { snippet ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AcademyColors.BgElevated,
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple.copy(alpha = 0.45f)),
                        modifier = Modifier.clickable { onApplyCompletion(snippet) }
                    ) {
                        Text(
                            text = snippet,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = AcademyColors.NeonBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Live Diagnostics Banner
        if (diagnostics.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AcademyColors.Error.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                diagnostics.take(3).forEach { diag ->
                    val isErr = diag.severity == "ERROR"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isErr) Icons.Default.ErrorOutline else Icons.Default.WarningAmber,
                            contentDescription = diag.severity,
                            tint = if (isErr) AcademyColors.Error else AcademyColors.Warning,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Line ${diag.line}: ${diag.message}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (isErr) AcademyColors.Error else AcademyColors.Warning
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReadOnlySyntaxCodeBox(
    code: String,
    modifier: Modifier = Modifier
) {
    val highlighted = remember(code) { CodeSyntaxHighlighter.highlight(code) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AcademyColors.BgEditor)
            .border(1.dp, AcademyColors.BorderSubtle, RoundedCornerShape(12.dp))
            .horizontalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = highlighted,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = AcademyColors.TextPrimary
        )
    }
}
