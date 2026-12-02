package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBlueWashBorder
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCreditsBannerGradient
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissPrimaryBlueDark
import com.example.ui.theme.SwissPrimaryBlueLight
import com.example.ui.theme.SwissSkyAccent
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary

/**
 * Signature Neo-Swiss Futurism folded 3D blue ribbon "N" logo mark.
 */
@Composable
fun NexoraFoldedNMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Left vertical pillar (Sky Blue -> Royal Blue)
        val leftPillar = Path().apply {
            moveTo(w * 0.14f, h * 0.12f)
            lineTo(w * 0.34f, h * 0.12f)
            lineTo(w * 0.34f, h * 0.88f)
            lineTo(w * 0.14f, h * 0.88f)
            close()
        }
        drawPath(
            path = leftPillar,
            brush = Brush.verticalGradient(listOf(SwissSkyAccent, SwissPrimaryBlue)),
            style = Fill
        )

        // Right vertical pillar (Royal Blue -> Deep Indigo)
        val rightPillar = Path().apply {
            moveTo(w * 0.66f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.88f)
            lineTo(w * 0.66f, h * 0.88f)
            close()
        }
        drawPath(
            path = rightPillar,
            brush = Brush.verticalGradient(listOf(SwissPrimaryBlueLight, SwissPrimaryBlueDark)),
            style = Fill
        )

        // Diagonal folded ribbon
        val diagonal = Path().apply {
            moveTo(w * 0.14f, h * 0.12f)
            lineTo(w * 0.38f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.88f)
            lineTo(w * 0.62f, h * 0.88f)
            close()
        }
        drawPath(
            path = diagonal,
            brush = Brush.linearGradient(
                colors = listOf(SwissSkyAccent, SwissPrimaryBlue, SwissPrimaryBlueDark),
                start = Offset(w * 0.14f, h * 0.12f),
                end = Offset(w * 0.86f, h * 0.88f)
            ),
            style = Fill
        )
    }
}

/**
 * Neo-Swiss Futurism Auth Header:
 * Folded blue N logo, NEXORA wordmark, QUANTUM ACCESS PORTAL subtitle,
 * heading, 150 Free AI Credits welcome banner, and pill Sign Up / Log In toggle.
 */
@Composable
fun NexoraFuturisticAuthFrontHero(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_auth_front_hero"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NexoraFoldedNMark(size = 44.dp)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "NEXORA",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = SwissTextPrimary,
            letterSpacing = 2.6.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "QUANTUM ACCESS PORTAL",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = SwissTextSecondary,
            letterSpacing = 1.6.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (selectedTab == 1) "Create your account" else "Welcome back",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = SwissTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (selectedTab == 1) {
                "Join the next generation of AI"
            } else {
                "Sign in to your AI workspace"
            },
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            color = SwissTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 150 Free AI Credits Welcome Bonus Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SwissBlueWash,
            border = BorderStroke(1.dp, SwissBlueWashBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SwissPrimaryBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = SwissPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "150 Free AI Credits",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SwissTextPrimary
                        )
                        Text(
                            text = "Welcome Bonus",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = SwissTextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SwissPrimaryBlue
                ) {
                    Text(
                        text = "LIMITED TIME",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Clean White Pill Segmented Control (Sign Up on left, Log In on right per mockup)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(999.dp),
            color = SwissSurface,
            border = BorderStroke(1.dp, SwissBorder),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val signUpSelected = selectedTab == 1
                val signInSelected = selectedTab == 0

                val signUpBg by animateColorAsState(
                    targetValue = if (signUpSelected) SwissPrimaryBlue else Color.Transparent,
                    animationSpec = tween(200),
                    label = "signup_tab_bg"
                )
                val signInBg by animateColorAsState(
                    targetValue = if (signInSelected) SwissPrimaryBlue else Color.Transparent,
                    animationSpec = tween(200),
                    label = "signin_tab_bg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(999.dp))
                        .background(signUpBg)
                        .clickable { onSelectTab(1) }
                        .testTag("hero_tab_signup"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign Up",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (signUpSelected) Color.White else SwissTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(999.dp))
                        .background(signInBg)
                        .clickable { onSelectTab(0) }
                        .testTag("hero_tab_login"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log In",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (signInSelected) Color.White else SwissTextSecondary
                    )
                }
            }
        }
    }
}

/**
 * Neo-Swiss Futurism Credits & Account Card for the Dashboard.
 * Preserves exact call-site parameters and testTags while matching the mockup's
 * clean blue-tinted "150 CR / Available Credits / Upgrade" card.
 */
@Composable
fun NexoraFuturisticAuthDashboardCard(
    userName: String?,
    userEmail: String?,
    isUnlimited: Boolean,
    onNavigateToAuthLogin: () -> Unit,
    onNavigateToAuthSignUp: () -> Unit,
    onNavigateToUpgrade: () -> Unit,
    modifier: Modifier = Modifier,
    credits: Int = 150
) {
    val isSignedIn = !userName.isNullOrBlank() && !userEmail.isNullOrBlank()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_auth_dashboard_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, SwissBlueWashBorder),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SwissCreditsBannerGradient)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isUnlimited) SwissEmerald.copy(alpha = 0.14f)
                                    else SwissPrimaryBlue.copy(alpha = 0.12f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "AI Credits",
                                tint = if (isUnlimited) SwissEmerald else SwissPrimaryBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isUnlimited) "∞ CR · VIP" else "$credits CR",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SwissTextPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isUnlimited) SwissEmerald.copy(alpha = 0.14f) else SwissPrimaryBlue.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isUnlimited) "LIFETIME" else "AI ACTIVE",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.6.sp,
                                        color = if (isUnlimited) SwissEmerald else SwissPrimaryBlue,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isUnlimited) "Unlimited Infinity Credits · Lifetime VIP" else "Available Credits",
                                fontFamily = InterFontFamily,
                                fontSize = 12.5.sp,
                                color = SwissTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isUnlimited) SwissEmerald else SwissPrimaryBlue,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onNavigateToUpgrade)
                            .testTag("dashboard_auth_upgrade_btn")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isUnlimited) "VIP ∞" else "Upgrade",
                                fontFamily = InterFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                if (!isSignedIn) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SwissSurface,
                            border = BorderStroke(1.dp, SwissBorder),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onNavigateToAuthLogin)
                                .testTag("dashboard_auth_login_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(
                                    text = "Log In",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SwissTextPrimary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SwissPrimaryBlue,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onNavigateToAuthSignUp)
                                .testTag("dashboard_auth_signup_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(
                                    text = "Sign Up",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
