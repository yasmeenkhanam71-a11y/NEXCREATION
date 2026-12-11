package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan

/**
 * NEXORA Signature Payment Scanner Housing.
 * Preserves the exact same split cyan-top / deep-navy-bottom merchant scanner geometry
 * and pure black-on-white scannable QR code inside, elevated with NEXORA's dark-blue 3D
 * aesthetic, cyber corner reticles, animated low-opacity scan beam, and verified branding.
 */
@Composable
fun NexoraStyleScannerFrame(
    qrBitmap: Bitmap?,
    isLoading: Boolean,
    amountInr: Int,
    isCustomUploaded: Boolean,
    imageTestTag: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nexora_scanner_beam")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_progress"
    )

    // Outer NEXORA 3D futuristic scanner shell
    Surface(
        modifier = modifier
            .width(292.dp)
            .testTag("nexora_style_scanner_frame"),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF0A1224),
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.verticalGradient(
                listOf(
                    SecondaryCyan,
                    PrimaryIndigo,
                    Color(0xFF002970)
                )
            )
        ),
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF10203F),
                            Color(0xFF091122),
                            Color(0xFF080E1C)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top NEXORA PAY header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NexoraLogoBadge(size = 22.dp, showGlow = false)
                    Spacer(modifier = Modifier.width(7.dp))
                    Column {
                        Text(
                            text = "NEXORA SCANNER",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.9.sp
                        )
                        Text(
                            text = if (isCustomUploaded) "MERCHANT QR ACTIVE" else "VERIFIED UPI • ₹$amountInr",
                            color = SecondaryCyan,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF00D6A0).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color(0xFF00D6A0).copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Nexora Merchant",
                            tint = Color(0xFF00D6A0),
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "LIVE",
                            color = Color(0xFF00D6A0),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Same Split Two-Tone Cyan/Navy Rounded Scanner Border + Cyber Corner Brackets
            Box(
                modifier = Modifier
                    .size(256.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF28C5F5),
                            0.495f to Color(0xFF4778FF),
                            0.505f to Color(0xFF002970),
                            1.0f to Color(0xFF0B1736)
                        )
                    )
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Crisp pure-white inner QR container (keeps QR 100% identical & scannable)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading && qrBitmap == null) {
                        CircularProgressIndicator(
                            color = SecondaryCyan,
                            modifier = Modifier.size(36.dp)
                        )
                    } else if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Nexora Style Scannable UPI QR Code for ₹$amountInr",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag(imageTestTag)
                        )
                    }

                    // Non-obstructive cyber corner brackets + soft animated scanner beam
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val inset = 8.dp.toPx()
                        val cornerLen = 18.dp.toPx()
                        val stroke = 2.6.dp.toPx()
                        val topColor = Color(0xFF28C5F5)
                        val bottomColor = Color(0xFF4778FF)

                        // Top-left bracket
                        drawLine(topColor, Offset(inset, inset), Offset(inset + cornerLen, inset), stroke, StrokeCap.Round)
                        drawLine(topColor, Offset(inset, inset), Offset(inset, inset + cornerLen), stroke, StrokeCap.Round)
                        // Top-right bracket
                        drawLine(topColor, Offset(w - inset - cornerLen, inset), Offset(w - inset, inset), stroke, StrokeCap.Round)
                        drawLine(topColor, Offset(w - inset, inset), Offset(w - inset, inset + cornerLen), stroke, StrokeCap.Round)
                        // Bottom-left bracket
                        drawLine(bottomColor, Offset(inset, h - inset), Offset(inset + cornerLen, h - inset), stroke, StrokeCap.Round)
                        drawLine(bottomColor, Offset(inset, h - inset - cornerLen), Offset(inset, h - inset), stroke, StrokeCap.Round)
                        // Bottom-right bracket
                        drawLine(bottomColor, Offset(w - inset - cornerLen, h - inset), Offset(w - inset, h - inset), stroke, StrokeCap.Round)
                        drawLine(bottomColor, Offset(w - inset, h - inset - cornerLen), Offset(w - inset, h - inset), stroke, StrokeCap.Round)

                        // Translucent laser sweep (low alpha so it never interferes with QR camera scanning)
                        val beamY = h * scanProgress
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF28C5F5).copy(alpha = 0.55f),
                                    Color(0xFF4778FF).copy(alpha = 0.70f),
                                    Color(0xFF28C5F5).copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(inset * 1.5f, beamY),
                            end = Offset(w - inset * 1.5f, beamY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom verified rail inside the Nexora scanner housing (no raw UPI ID displayed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0E1A33))
                    .border(1.dp, SecondaryCyan.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SecondaryCyan)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NEXORA PAY • VERIFIED",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = "ANY UPI APP",
                    color = SecondaryCyan,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}
