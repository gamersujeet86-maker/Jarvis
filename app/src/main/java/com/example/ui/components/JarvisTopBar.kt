package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.GeminiApiClient
import com.example.engine.SystemTelemetry
import com.example.ui.theme.*

enum class JarvisTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    TERMINAL("Terminal", Icons.Filled.Terminal),
    DIAGNOSTICS("Diagnostics", Icons.Filled.Speed),
    MEMORY("Memory", Icons.Filled.Psychology),
    TOOLS("Tools", Icons.Filled.Build),
    PROTOCOLS("Protocols", Icons.Filled.Security)
}

@Composable
fun JarvisTopBar(
    telemetry: SystemTelemetry?,
    voiceEnabled: Boolean,
    isSpeaking: Boolean,
    isOnlineMode: Boolean,
    selectedModel: String,
    currentTab: JarvisTab,
    onTabSelected: (JarvisTab) -> Unit,
    onToggleVoice: () -> Unit,
    onToggleOnlineMode: () -> Unit,
    onSelectModel: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    var showModelMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        JarvisBackground,
                        JarvisSurface
                    )
                )
            )
            .statusBarsPadding()
            .padding(top = 8.dp, bottom = 4.dp)
    ) {
        // Upper row: Branding, AI Engine Badge, Telemetry & Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Jarvis Core Identity & Model Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isSpeaking) GoldStark else if (isOnlineMode) CyanNeon.copy(alpha = pulseAlpha) else Color.Gray)
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "JARVIS",
                            color = CyanNeon,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(GoldStark.copy(alpha = 0.15f))
                                .border(1.dp, GoldStark.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "BY SUJEET KUMAR",
                                color = GoldStark,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Clickable AI Engine selector
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isOnlineMode) Color(0x2200E5FF) else Color(0x22888888))
                                .clickable { showModelMenu = true }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (isOnlineMode) {
                                    if (selectedModel == GeminiApiClient.MODEL_PRO) "PRO REASONING" else "GEMINI LIVE AI"
                                } else "OFFLINE LOCAL CORE",
                                color = if (isOnlineMode) CyanBright else TextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Model Selection",
                                tint = if (isOnlineMode) CyanBright else TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showModelMenu,
                            onDismissRequest = { showModelMenu = false },
                            modifier = Modifier.background(JarvisSurfaceVariant)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("Gemini 3.5 Flash (Fast + Coding)", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("High-speed internet knowledge & multi-language coding", color = TextSecondary, fontSize = 10.sp)
                                    }
                                },
                                onClick = {
                                    onSelectModel(GeminiApiClient.MODEL_FLASH)
                                    if (!isOnlineMode) onToggleOnlineMode()
                                    showModelMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("Gemini 3.1 Pro (Deep STEM & Architecture)", color = GoldStark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Maximum intelligence for complex reasoning", color = TextSecondary, fontSize = 10.sp)
                                    }
                                },
                                onClick = {
                                    onSelectModel(GeminiApiClient.MODEL_PRO)
                                    if (!isOnlineMode) onToggleOnlineMode()
                                    showModelMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("Offline Local Core Only", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Zero internet access, local regex & diagnostics", color = TextTertiary, fontSize = 10.sp)
                                    }
                                },
                                onClick = {
                                    if (isOnlineMode) onToggleOnlineMode()
                                    showModelMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Right: Telemetry mini-badges & Voice Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                telemetry?.let {
                    // Battery Chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(JarvisSurfaceVariant)
                            .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (it.isCharging) Icons.Filled.Bolt else Icons.Filled.BatteryStd,
                                contentDescription = "Battery",
                                tint = if (it.batteryPercent > 20) CyanBright else AlertRed,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${it.batteryPercent}%",
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // RAM Chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(JarvisSurfaceVariant)
                            .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "RAM ${it.ramUsagePercent}%",
                            color = TextCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Voice Toggle
                IconButton(
                    onClick = onToggleVoice,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("toggle_voice_button")
                ) {
                    Icon(
                        imageVector = if (voiceEnabled) {
                            if (isSpeaking) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeMute
                        } else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Toggle Voice",
                        tint = if (voiceEnabled) CyanNeon else TextSecondary
                    )
                }

                // Clear Chat History
                if (currentTab == JarvisTab.TERMINAL) {
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = "Clear History",
                            tint = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Navigation Tabs Row
        ScrollableTabRow(
            selectedTabIndex = currentTab.ordinal,
            containerColor = Color.Transparent,
            contentColor = CyanNeon,
            edgePadding = 12.dp,
            divider = {},
            indicator = {}
        ) {
            JarvisTab.entries.forEach { tab ->
                val selected = currentTab == tab
                Tab(
                    selected = selected,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier
                        .testTag("tab_${tab.name.lowercase()}")
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    text = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CyanNeon.copy(alpha = 0.18f) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) CyanNeon else Color(0x2200E5FF),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) CyanNeon else TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tab.label.uppercase(),
                                    color = if (selected) CyanNeon else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}
