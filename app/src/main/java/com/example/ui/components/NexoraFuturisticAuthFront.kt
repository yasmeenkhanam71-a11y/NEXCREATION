package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary

/**
 * Monochrome flat geometric "N" brand mark (zero gradients).
 */
@Composable
fun NexoraFoldedNMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val leftPillar = Path().apply {
            moveTo(w * 0.14f, h * 0.12f)
            lineTo(w * 0.34f, h * 0.12f)
            lineTo(w * 0.34f, h * 0.88f)
            lineTo(w * 0.14f, h * 0.88f)
            close()
        }
        drawPath(path = leftPillar, color = SwissPrimaryBlue, style = Fill)

        val rightPillar = Path().apply {
            moveTo(w * 0.66f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.88f)
            lineTo(w * 0.66f, h * 0.88f)
            close()
        }
        drawPath(path = rightPillar, color = SwissTextSecondary, style = Fill)

        val diagonal = Path().apply {
            moveTo(w * 0.14f, h * 0.12f)
            lineTo(w * 0.38f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.88f)
            lineTo(w * 0.62f, h * 0.88f)
            close()
        }
        drawPath(path = diagonal, color = SwissPrimaryBlue, style = Fill)
    }
}

/**
 * Neutral precision Auth Header: flat monochrome mark, typography, credit notice, and segmented tab bar.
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
        NexoraFoldedNMark(size = 40.dp)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "NEXORA AI",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = SwissTextPrimary,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Created by S.K Nexteam",
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SwissPrimaryBlue,
            letterSpacing = 0.6.sp,
            modifier = Modifier.testTag("nexora_creator_credit_auth")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (selectedTab == 1) "Create your account" else "Welcome back",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = SwissTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (selectedTab == 1) "Set up your workspace" else "Sign in to your workspace",
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            color = SwissTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Clean single-surface welcome credit notice (no vanity badges)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SwissSurface,
            border = BorderStroke(1.dp, SwissBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SwissBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        tint = SwissPrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "150 credits included",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SwissTextPrimary
                    )
                    Text(
                        text = "Added automatically when you create an account",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SwissTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Segmented control: outer 12.dp, padding 4.dp -> inner 8.dp
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = SwissSurface,
            border = BorderStroke(1.dp, SwissBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val signUpSelected = selectedTab == 1
                val signInSelected = selectedTab == 0

                val signUpBg by animateColorAsState(
                    targetValue = if (signUpSelected) SwissPrimaryBlue else Color.Transparent,
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    label = "signup_tab_bg"
                )
                val signInBg by animateColorAsState(
                    targetValue = if (signInSelected) SwissPrimaryBlue else Color.Transparent,
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    label = "signin_tab_bg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(signUpBg)
                        .clickable { onSelectTab(1) }
                        .testTag("hero_tab_signup"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign Up",
                        fontFamily = InterFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (signUpSelected) Color.White else SwissTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(signInBg)
                        .clickable { onSelectTab(0) }
                        .testTag("hero_tab_login"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log In",
                        fontFamily = InterFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (signInSelected) Color.White else SwissTextSecondary
                    )
                }
            }
        }
    }
}

/**
 * Single-surface Credits & Account card for the Dashboard.
 * Zero gradients, zero vanity badges, outer 16.dp with 8.dp nested buttons, 1.dp divider for guest actions.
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
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SwissBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = "Credits",
                            tint = SwissPrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isUnlimited) "Unlimited credits" else "$credits credits",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isUnlimited) "All tools unlocked" else "Available balance",
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = SwissTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SwissPrimaryBlue)
                        .clickable(onClick = onNavigateToUpgrade)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("dashboard_auth_upgrade_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUnlimited) "Manage plan" else "Upgrade",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            if (!isSignedIn) {
                HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SwissBackground)
                            .clickable(onClick = onNavigateToAuthLogin)
                            .padding(vertical = 10.dp)
                            .testTag("dashboard_auth_login_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Log in",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SwissPrimaryBlue)
                            .clickable(onClick = onNavigateToAuthSignUp)
                            .padding(vertical = 10.dp)
                            .testTag("dashboard_auth_signup_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign up",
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
