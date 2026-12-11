package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisSurfaceHigh
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily

enum class QuantumWindowSize { COMPACT, MEDIUM, EXPANDED }

fun quantumWindowSizeForWidth(width: Dp): QuantumWindowSize = when {
    width < 600.dp -> QuantumWindowSize.COMPACT
    width < 840.dp -> QuantumWindowSize.MEDIUM
    else -> QuantumWindowSize.EXPANDED
}

@Immutable
data class QuantumNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val QUANTUM_PRIMARY_DESTINATIONS = listOf(
    QuantumNavDestination("dashboard", "Home", Icons.Rounded.Home, Icons.Rounded.Home),
    QuantumNavDestination("voice_conversation", "NexLive Voice", Icons.Rounded.GraphicEq, Icons.Rounded.GraphicEq),
    QuantumNavDestination("chat", "Chat", Icons.Rounded.Forum, Icons.Rounded.Forum),
    QuantumNavDestination("nexora_academy", "Academy", Icons.Rounded.School, Icons.Rounded.School),
    QuantumNavDestination("profile", "Profile", Icons.Rounded.Person, Icons.Rounded.Person)
)

val NEXORA_DIVISION_DESTINATIONS = listOf(
    QuantumNavDestination("nexora_prism", "Prism", Icons.Rounded.ShowChart, Icons.Rounded.ShowChart),
    QuantumNavDestination("nexora_tools", "Tools", Icons.Rounded.Build, Icons.Rounded.Build),
    QuantumNavDestination("nexora_solutions", "Solutions", Icons.Rounded.Engineering, Icons.Rounded.Engineering),
    QuantumNavDestination("nexora_labs", "Labs", Icons.Rounded.Science, Icons.Rounded.Science),
    QuantumNavDestination("nexora_academy", "Academy", Icons.Rounded.School, Icons.Rounded.School)
)

@Composable
fun QuantumBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(NexarvisSurface).testTag("quantum_bottom_nav")) {
        HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
        NavigationBar(
            containerColor = NexarvisSurface,
            contentColor = NexarvisWhiteText,
            tonalElevation = 0.dp,
            windowInsets = NavigationBarDefaults.windowInsets
        ) {
            QUANTUM_PRIMARY_DESTINATIONS.forEach { dest ->
                val selected = currentRoute == dest.route
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "bottom_nav_scale_${dest.route}"
                )
                NavigationBarItem(
                    selected = selected,
                    onClick = { if (!selected) onNavigate(dest.route) },
                    modifier = Modifier.testTag("quantum_bottom_nav_${dest.route}"),
                    icon = {
                        Icon(
                            if (selected) dest.selectedIcon else dest.unselectedIcon,
                            dest.label,
                            modifier = Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            fontFamily = InterFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NexarvisCyan,
                        selectedTextColor = NexarvisWhiteText,
                        indicatorColor = NexarvisSurfaceHigh,
                        unselectedIconColor = NexarvisMutedText,
                        unselectedTextColor = NexarvisMutedText
                    )
                )
            }
        }
    }
}

@Composable
fun QuantumNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onOpenAllTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coreItems = listOf(
        QuantumNavDestination("dashboard", "Home", Icons.Rounded.Home, Icons.Rounded.Home),
        QuantumNavDestination("voice_conversation", "NexLive", Icons.Rounded.GraphicEq, Icons.Rounded.GraphicEq),
        QuantumNavDestination("nexarvis", "NEXARVIS", Icons.Rounded.Sensors, Icons.Rounded.Sensors),
        QuantumNavDestination("chat", "Chat", Icons.Rounded.Forum, Icons.Rounded.Forum),
        QuantumNavDestination("flashcards", "Cards", Icons.Rounded.Style, Icons.Rounded.Style)
    )
    val profileItem = QuantumNavDestination("profile", "Profile", Icons.Rounded.Person, Icons.Rounded.Person)

    Row(modifier = modifier.fillMaxHeight().background(NexarvisSurface).testTag("quantum_nav_rail")) {
        NavigationRail(
            containerColor = NexarvisSurface,
            contentColor = NexarvisWhiteText,
            windowInsets = NavigationRailDefaults.windowInsets,
            header = {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = NexarvisPrimaryBlue)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Nexarvis3DPrimaryGradient)
                        .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAllTools)
                        .testTag("quantum_rail_all_tools"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "All Modules Slidebar", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                coreItems.forEach { RailNavItem(it, currentRoute, onNavigate) }
                HorizontalDivider(thickness = 1.dp, color = NexarvisBorder, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                NEXORA_DIVISION_DESTINATIONS.forEach { RailNavItem(it, currentRoute, onNavigate) }
                HorizontalDivider(thickness = 1.dp, color = NexarvisBorder, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                RailNavItem(profileItem, currentRoute, onNavigate)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        VerticalDivider(thickness = 1.dp, color = NexarvisBorder)
    }
}

@Composable
private fun RailNavItem(dest: QuantumNavDestination, currentRoute: String, onNavigate: (String) -> Unit) {
    val selected = currentRoute == dest.route
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "rail_nav_scale_${dest.route}"
    )
    NavigationRailItem(
        selected = selected,
        onClick = { if (!selected) onNavigate(dest.route) },
        modifier = Modifier.testTag("quantum_nav_rail_${dest.route}"),
        icon = {
            Icon(
                if (selected) dest.selectedIcon else dest.unselectedIcon,
                dest.label,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        },
        label = { Text(dest.label, fontFamily = InterFontFamily, fontSize = 10.5.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1) },
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = NexarvisCyan,
            selectedTextColor = NexarvisWhiteText,
            indicatorColor = NexarvisSurfaceElevated,
            unselectedIconColor = NexarvisMutedText,
            unselectedTextColor = NexarvisMutedText
        )
    )
}

@Composable
fun QuantumSectionHeader(index: String, title: String, trailing: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (index.isNotBlank()) {
                Text(index, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
            }
            Text(title, fontFamily = SpaceGroteskFontFamily, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
        }
        if (trailing.isNotBlank()) {
            Text(trailing, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = NexarvisSecondaryText)
        }
    }
}

@Composable
fun QuantumTagPill(text: String, accentColor: Color = NexarvisCyan, backgroundColor: Color = NexarvisSurfaceElevated, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = backgroundColor, border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f))) {
        Text(text, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = accentColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}
