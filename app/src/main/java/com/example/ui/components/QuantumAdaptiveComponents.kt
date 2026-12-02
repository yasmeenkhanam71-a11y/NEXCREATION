package com.example.ui.components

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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Style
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary

enum class QuantumWindowSize {
    COMPACT,
    MEDIUM,
    EXPANDED
}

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
    QuantumNavDestination(
        route = "dashboard",
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    QuantumNavDestination(
        route = "chat",
        label = "Chat",
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline
    ),
    QuantumNavDestination(
        route = "flashcards",
        label = "Cards",
        selectedIcon = Icons.Filled.Style,
        unselectedIcon = Icons.Outlined.Style
    ),
    QuantumNavDestination(
        route = "nexora_tools",
        label = "Tools",
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build
    ),
    QuantumNavDestination(
        route = "profile",
        label = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.PersonOutline
    )
)

val NEXORA_DIVISION_DESTINATIONS = listOf(
    QuantumNavDestination(
        route = "nexora_prism",
        label = "Prism",
        selectedIcon = Icons.Filled.ShowChart,
        unselectedIcon = Icons.Outlined.ShowChart
    ),
    QuantumNavDestination(
        route = "nexora_tools",
        label = "Tools",
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build
    ),
    QuantumNavDestination(
        route = "nexora_solutions",
        label = "Solutions",
        selectedIcon = Icons.Filled.Engineering,
        unselectedIcon = Icons.Outlined.Engineering
    ),
    QuantumNavDestination(
        route = "nexora_labs",
        label = "Labs",
        selectedIcon = Icons.Filled.Science,
        unselectedIcon = Icons.Outlined.Science
    ),
    QuantumNavDestination(
        route = "nexora_academy",
        label = "Academy",
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School
    )
)

/**
 * Neo-Swiss Futurism white mobile bottom navigation bar with crisp hairline top rule
 * and royal blue active indicator.
 */
@Composable
fun QuantumBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SwissSurface)
            .testTag("quantum_bottom_nav")
    ) {
        HorizontalDivider(thickness = 1.dp, color = SwissBorder)
        NavigationBar(
            containerColor = SwissSurface,
            contentColor = SwissTextPrimary,
            tonalElevation = 0.dp,
            windowInsets = NavigationBarDefaults.windowInsets
        ) {
            QUANTUM_PRIMARY_DESTINATIONS.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        if (!selected) onNavigate(dest.route)
                    },
                    modifier = Modifier.testTag("quantum_bottom_nav_${dest.route}"),
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SwissPrimaryBlue,
                        selectedTextColor = SwissPrimaryBlue,
                        indicatorColor = SwissBlueWash,
                        unselectedIconColor = SwissTextMuted,
                        unselectedTextColor = SwissTextMuted
                    )
                )
            }
        }
    }
}

/**
 * Persistent Neo-Swiss white navigation rail for tablet, foldable, and landscape screens (>= 600.dp)
 * featuring Core Workspace + all five NEXORA Divisions (Prism, Tools, Solutions, Labs, Academy).
 */
@Composable
fun QuantumNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onOpenAllTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coreItems = listOf(
        QuantumNavDestination("dashboard", "Home", Icons.Filled.Home, Icons.Outlined.Home),
        QuantumNavDestination("chat", "Chat", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
        QuantumNavDestination("flashcards", "Cards", Icons.Filled.Style, Icons.Outlined.Style)
    )
    val profileItem = QuantumNavDestination("profile", "Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)

    Row(
        modifier = modifier
            .fillMaxHeight()
            .background(SwissSurface)
            .testTag("quantum_nav_rail")
    ) {
        NavigationRail(
            containerColor = SwissSurface,
            contentColor = SwissTextPrimary,
            windowInsets = NavigationRailDefaults.windowInsets,
            header = {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SwissBackground)
                        .border(1.dp, SwissBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAllTools)
                        .testTag("quantum_rail_all_tools"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "All Modules Slidebar",
                        tint = SwissPrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                coreItems.forEach { dest ->
                    RailNavItem(dest = dest, currentRoute = currentRoute, onNavigate = onNavigate)
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = SwissBorder,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )

                Text(
                    text = "NEXORA",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwissTextMuted,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                NEXORA_DIVISION_DESTINATIONS.forEach { dest ->
                    RailNavItem(dest = dest, currentRoute = currentRoute, onNavigate = onNavigate)
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = SwissBorder,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )

                RailNavItem(dest = profileItem, currentRoute = currentRoute, onNavigate = onNavigate)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        VerticalDivider(thickness = 1.dp, color = SwissBorder)
    }
}

@Composable
private fun RailNavItem(
    dest: QuantumNavDestination,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val selected = currentRoute == dest.route
    NavigationRailItem(
        selected = selected,
        onClick = { if (!selected) onNavigate(dest.route) },
        modifier = Modifier.testTag("quantum_nav_rail_${dest.route}"),
        icon = {
            Icon(
                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                contentDescription = dest.label,
                modifier = Modifier.size(21.dp)
            )
        },
        label = {
            Text(
                text = dest.label,
                fontFamily = InterFontFamily,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        },
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = SwissPrimaryBlue,
            selectedTextColor = SwissPrimaryBlue,
            indicatorColor = SwissBlueWash,
            unselectedIconColor = SwissTextMuted,
            unselectedTextColor = SwissTextMuted
        )
    )
}

/**
 * Reusable Neo-Swiss section header with clean Space Grotesk title and optional trailing action/tag.
 */
@Composable
fun QuantumSectionHeader(
    index: String,
    title: String,
    trailing: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = SwissTextPrimary
        )
        Text(
            text = trailing,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = SwissPrimaryBlue,
            letterSpacing = 0.4.sp
        )
    }
}

/**
 * Reusable Neo-Swiss badge pill with JetBrains Mono typography.
 */
@Composable
fun QuantumTagPill(
    text: String,
    accentColor: Color = SwissPrimaryBlue,
    backgroundColor: Color = SwissBlueWash,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f))
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = accentColor,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
