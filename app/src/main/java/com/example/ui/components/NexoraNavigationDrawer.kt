package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkspacePremium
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
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissEmerald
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
        title = "Platform divisions",
        items = listOf(
            DrawerNavItem("nexora_prism", "NEXORA Prism", "nexora_prism", Icons.Outlined.ShowChart),
            DrawerNavItem("nexora_tools", "NEXORA Tools", "nexora_tools", Icons.Outlined.Build),
            DrawerNavItem("nexora_solutions", "NEXORA Solutions", "nexora_solutions", Icons.Outlined.Engineering),
            DrawerNavItem("nexora_labs", "NEXORA Labs", "nexora_labs", Icons.Outlined.Science),
            DrawerNavItem("nexora_academy", "NEXORA Academy", "nexora_academy", Icons.Outlined.School)
        )
    ),
    DrawerNavSection(
        title = "Workspace",
        items = listOf(
            DrawerNavItem("home", "Home Dashboard", "dashboard", Icons.Outlined.Home),
            DrawerNavItem("nexarvis", "NEXARVIS Command Centre", "nexarvis", Icons.Outlined.Sensors),
            DrawerNavItem("chat", "AI Chat & Reasoning", "chat", Icons.Outlined.ChatBubbleOutline),
            DrawerNavItem("date_planner", "Date Planner", "date_planner", Icons.Outlined.CalendarMonth),
            DrawerNavItem("flashcards", "Flashcard Decks", "flashcards", Icons.Outlined.Style),
            DrawerNavItem("kids_learning", "Kids Rhymes & Discipline", "kids_learning", Icons.Outlined.MusicNote, badge = "KIDS"),
            DrawerNavItem("study", "Study Hub", "study_mode", Icons.Outlined.Description),
            DrawerNavItem("upgrade", "Plans & Credits", "upgrade", Icons.Outlined.WorkspacePremium),
            DrawerNavItem("payment", "UPI Scan & Pay", "payment", Icons.Outlined.QrCodeScanner),
            DrawerNavItem("create", "Create Studio Center", "create_center", Icons.Outlined.AutoAwesome),
            DrawerNavItem("projects", "Project Workspace", "project_workspace", Icons.Outlined.Folder)
        )
    ),
    DrawerNavSection(
        title = "Prompts & Voice",
        items = listOf(
            DrawerNavItem("prompt_generator", "Prompt Generator", "prompt_generator", Icons.Outlined.AutoAwesome, badge = "PRO"),
            DrawerNavItem("voice", "NexLive Voice", "voice_conversation", Icons.Outlined.Mic, badge = "LIVE")
        )
    ),
    DrawerNavSection(
        title = "Build & code",
        items = listOf(
            DrawerNavItem("code_academy", "NEXORA Code Academy", "code_academy", Icons.Outlined.School, badge = "NEW"),
            DrawerNavItem("python", "Python Function & System", "python_system", Icons.Outlined.Code),
            DrawerNavItem("code", "Code Studio IDE", "code_studio", Icons.Outlined.Code),
            DrawerNavItem("app_web", "App & Website Builder", "app_web_studio", Icons.Outlined.Language)
        )
    ),
    DrawerNavSection(
        title = "Device & automation",
        items = listOf(
            DrawerNavItem("device_control", "Device Controller", "device_control", Icons.Outlined.Tune),
            DrawerNavItem("automation_studio", "Automation Work Studio", "automation_studio", Icons.Outlined.AltRoute)
        )
    ),
    DrawerNavSection(
        title = "Intelligence & plugins",
        items = listOf(
            DrawerNavItem("agents", "AI Agent Platform", "agent_mode", Icons.Outlined.SmartToy),
            DrawerNavItem("plugins", "Plugin Hub & Router", "plugin_hub", Icons.Outlined.Extension),
            DrawerNavItem("files", "File Analysis Studio", "file_analysis", Icons.Outlined.Description),
            DrawerNavItem("vision", "Camera & Vision OCR", "camera_vision", Icons.Outlined.PhotoCamera)
        )
    ),
    DrawerNavSection(
        title = "System",
        items = listOf(
            DrawerNavItem("profile", "Settings & Profile", "profile", Icons.Outlined.Settings),
            DrawerNavItem("admin", "Admin Console", "admin", Icons.Outlined.Security)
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
            .width(304.dp)
            .fillMaxHeight(),
        drawerContainerColor = com.example.ui.theme.NexoraStudioSurfaceLow,
        drawerContentColor = SwissTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Studio Sidebar Brand Header (matching nexora_ai_multimodal_workspace.html)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NexoraFourPointStarMark(size = 32.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Nexora AI",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = SwissTextPrimary,
                            letterSpacing = (-0.2).sp
                        )
                        Text(
                            text = "AI Studio",
                            fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                            fontSize = 11.sp,
                            color = SwissTextMuted,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close Menu",
                        tint = SwissTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Full-width Rounded-Full Burgundy "+ New thread" CTA Button
            androidx.compose.material3.Button(
                onClick = {
                    onClose()
                    onNavigate("chat")
                },
                shape = RoundedCornerShape(50),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = com.example.ui.theme.NexoraBurgundy,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(44.dp)
                    .testTag("drawer_new_thread_cta")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New thread",
                    fontFamily = com.example.ui.theme.GeistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = SwissBorder, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                NEXORA_DRAWER_SECTIONS.forEachIndexed { sIdx, section ->
                    if (sIdx > 0) {
                        HorizontalDivider(
                            color = SwissBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                        )
                    }
                    Text(
                        text = section.title.uppercase(),
                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp,
                        color = SwissTextMuted,
                        modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
                    )

                    section.items.forEach { item ->
                        val isSelected = currentRoute == item.route

                        NavigationDrawerItem(
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) com.example.ui.theme.NexoraBurgundy else SwissTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontFamily = com.example.ui.theme.GeistFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) SwissTextPrimary else SwissTextSecondary
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                onClose()
                                onNavigate(item.route)
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = com.example.ui.theme.NexoraStudioSurfaceContainer,
                                unselectedContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(vertical = 1.dp)
                                .testTag("drawer_item_${item.id}")
                        )
                    }
                }
            }

            HorizontalDivider(color = SwissBorder, thickness = 1.dp)

            // Bottom User Profile Footer (matching Sidebar footer)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(com.example.ui.theme.NexoraStudioSurfaceLow)
                    .clickable {
                        onClose()
                        onNavigate("profile")
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(com.example.ui.theme.NexoraStudioSurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (userName?.trim()?.take(2)?.uppercase() ?: "NX"),
                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwissTextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userName?.takeIf { it.isNotBlank() } ?: "Workspace User",
                        fontFamily = com.example.ui.theme.GeistFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwissTextPrimary,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(com.example.ui.theme.NexoraEmerald)
                        )
                        Text(
                            text = "Local & cloud ready",
                            fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                            fontSize = 10.sp,
                            color = SwissTextMuted
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = SwissTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
