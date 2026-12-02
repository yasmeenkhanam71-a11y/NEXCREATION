package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary

data class DrawerNavItem(
    val id: String,
    val label: String,
    val route: String,
    val icon: ImageVector,
    val badge: String? = null,
    val isPro: Boolean = false
)

data class DrawerNavSection(
    val title: String,
    val items: List<DrawerNavItem>
)

val NEXORA_DRAWER_SECTIONS = listOf(
    DrawerNavSection(
        title = "NEXORA DIVISIONS",
        items = listOf(
            DrawerNavItem("nexora_prism", "NEXORA Prism", "nexora_prism", Icons.Default.ShowChart, badge = "Crypto"),
            DrawerNavItem("nexora_tools", "NEXORA Tools", "nexora_tools", Icons.Default.Build, badge = "Local"),
            DrawerNavItem("nexora_solutions", "NEXORA Solutions", "nexora_solutions", Icons.Default.Engineering, badge = "Builds"),
            DrawerNavItem("nexora_labs", "NEXORA Labs", "nexora_labs", Icons.Default.Science, badge = "Research"),
            DrawerNavItem("nexora_academy", "NEXORA Academy", "nexora_academy", Icons.Default.School, badge = "Free Books")
        )
    ),
    DrawerNavSection(
        title = "MAIN WORKSPACE",
        items = listOf(
            DrawerNavItem("home", "Home Dashboard", "dashboard", Icons.Default.Home),
            DrawerNavItem("chat", "AI Chat & Reasoning", "chat", Icons.Default.Chat, badge = "Smart"),
            DrawerNavItem("flashcards", "Flashcard Decks", "flashcards", Icons.Default.Style, badge = "3D Recall"),
            DrawerNavItem("study", "Study Hub", "study_mode", Icons.Default.Description, badge = "Degrees"),
            DrawerNavItem("upgrade", "VIP Upgrade & Plans", "upgrade", Icons.Default.WorkspacePremium, badge = "Pro"),
            DrawerNavItem("payment", "UPI Scan & Pay", "payment", Icons.Default.QrCodeScanner, badge = "Pay"),
            DrawerNavItem("create", "Create Studio Center", "create_center", Icons.Default.AutoAwesome, badge = "Hub"),
            DrawerNavItem("projects", "Project Workspace", "project_workspace", Icons.Default.Folder)
        )
    ),
    DrawerNavSection(
        title = "GENERATIVE MEDIA",
        items = listOf(
            DrawerNavItem("images", "Image Studio", "image_studio", Icons.Default.Image, badge = "Images"),
            DrawerNavItem("video", "Video Studio", "video_studio", Icons.Default.Movie, badge = "Video"),
            DrawerNavItem("music", "Music Studio", "music_studio", Icons.Default.MusicNote, badge = "Music"),
            DrawerNavItem("voice", "Voice & Transcribe", "voice_conversation", Icons.Default.Mic, badge = "Audio")
        )
    ),
    DrawerNavSection(
        title = "BUILD & CODE",
        items = listOf(
            DrawerNavItem("python", "Python Function & System", "python_system", Icons.Default.Code, badge = "Python"),
            DrawerNavItem("code", "Code Studio IDE", "code_studio", Icons.Default.Code, badge = "Sandbox"),
            DrawerNavItem("app_web", "App & Website Builder", "app_web_studio", Icons.Default.Language, badge = "Preview")
        )
    ),
    DrawerNavSection(
        title = "DEVICE & AUTOMATION",
        items = listOf(
            DrawerNavItem("device_control", "Device Controller", "device_control", Icons.Default.Tune, badge = "Device"),
            DrawerNavItem("automation_studio", "Automation Work Studio", "automation_studio", Icons.Default.AltRoute, badge = "Flows")
        )
    ),
    DrawerNavSection(
        title = "INTELLIGENCE & PLUGINS",
        items = listOf(
            DrawerNavItem("agents", "AI Agent Platform", "agent_mode", Icons.Default.SmartToy, badge = "8 Agents"),
            DrawerNavItem("plugins", "Plugin Hub & Router", "plugin_hub", Icons.Default.Extension, badge = "15 APIs"),
            DrawerNavItem("files", "File Analysis Studio", "file_analysis", Icons.Default.Description, badge = "Docs"),
            DrawerNavItem("vision", "Camera & Vision OCR", "camera_vision", Icons.Default.PhotoCamera, badge = "Spatial")
        )
    ),
    DrawerNavSection(
        title = "SYSTEM & PREFERENCES",
        items = listOf(
            DrawerNavItem("profile", "Settings & Profile", "profile", Icons.Default.Settings),
            DrawerNavItem("admin", "Admin Console", "admin", Icons.Default.Security, badge = "Monitor")
        )
    )
)

@Composable
fun NexoraDrawerSheetContent(
    currentRoute: String,
    userName: String? = null,
    userEmail: String? = null,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalDrawerSheet(
        modifier = modifier
            .width(316.dp)
            .fillMaxHeight(),
        drawerContainerColor = SwissSurface,
        drawerContentColor = SwissTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Neo-Swiss Brand Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SwissBackground)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NexoraFoldedNMark(size = 32.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "NEXORA",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = SwissTextPrimary,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = "MULTI-PRODUCT PLATFORM",
                                fontFamily = JetBrainsMonoFontFamily,
                                color = SwissPrimaryBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("close_drawer_button")
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close Slidebar",
                            tint = SwissTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // User Status Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SwissSurface)
                        .border(1.dp, SwissBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SwissEmerald)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = userName?.takeIf { it.isNotBlank() } ?: userEmail ?: "NEXORA Member",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = SwissTextPrimary,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SwissPrimaryBlue)
                            .clickable {
                                onClose()
                                onNavigate("upgrade")
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PRO",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            HorizontalDivider(color = SwissBorder, thickness = 1.dp)

            // Scrollable Sections (All 5 NEXORA Divisions at top + Core Workspace & Studios)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                NEXORA_DRAWER_SECTIONS.forEachIndexed { sIdx, section ->
                    Text(
                        text = section.title,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwissTextMuted,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(start = 12.dp, top = if (sIdx == 0) 4.dp else 16.dp, bottom = 6.dp)
                    )

                    section.items.forEach { item ->
                        val isSelected = currentRoute == item.route

                        NavigationDrawerItem(
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) SwissPrimaryBlue else SwissTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) SwissPrimaryBlue else SwissTextPrimary
                                )
                            },
                            badge = {
                                item.badge?.let { b ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (isSelected) SwissPrimaryBlue else SwissSurfaceSubtle)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = b,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) Color.White else SwissTextSecondary
                                        )
                                    }
                                }
                            },
                            selected = isSelected,
                            onClick = {
                                onClose()
                                onNavigate(item.route)
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SwissBlueWash,
                                unselectedContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("drawer_item_${item.id}")
                        )
                    }
                }
            }

            HorizontalDivider(color = SwissBorder, thickness = 1.dp)

            // Footer Status Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SwissBackground)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "NEXORA Intelligence",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwissTextPrimary
                    )
                    Text(
                        text = "5 Divisions · Local + Cloud Ready",
                        fontFamily = InterFontFamily,
                        fontSize = 10.5.sp,
                        color = SwissTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SwissEmeraldWash)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "AI ACTIVE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwissEmerald
                    )
                }
            }
        }
    }
}
