package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.SystemTelemetry
import com.example.ui.components.ArcReactorView
import com.example.ui.theme.*

@Composable
fun DiagnosticsScreen(
    telemetry: SystemTelemetry?,
    isSpeaking: Boolean,
    onRunScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large Central Holographic Arc Reactor
        ArcReactorView(
            size = 140.dp,
            isSpeaking = isSpeaking
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "STARK HARDWARE TELEMETRY",
            color = CyanNeon,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp
        )

        Text(
            text = "Real-time local hardware bus diagnostics",
            color = TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3 Key Meters: Battery, RAM, Storage
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            telemetry?.let {
                MetricGaugeCard(
                    title = "BATTERY",
                    value = "${it.batteryPercent}%",
                    subValue = "${it.batteryTemperature}°C",
                    percent = it.batteryPercent / 100f,
                    icon = if (it.isCharging) Icons.Filled.Bolt else Icons.Filled.BatteryStd,
                    accentColor = if (it.batteryPercent > 20) CyanBright else AlertRed,
                    modifier = Modifier.weight(1f)
                )

                MetricGaugeCard(
                    title = "RAM LOAD",
                    value = "${it.ramUsagePercent}%",
                    subValue = "${it.ramUsedMb}M / ${it.ramTotalMb}M",
                    percent = it.ramUsagePercent / 100f,
                    icon = Icons.Filled.Memory,
                    accentColor = BlueElectric,
                    modifier = Modifier.weight(1f)
                )

                MetricGaugeCard(
                    title = "STORAGE",
                    value = "${it.storageUsagePercent}%",
                    subValue = "${it.storageUsedGb}G / ${it.storageTotalGb}G",
                    percent = it.storageUsagePercent / 100f,
                    icon = Icons.Filled.Storage,
                    accentColor = GoldStark,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Detailed Hardware Specs Matrix
        telemetry?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = JarvisSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeveloperBoard,
                            contentDescription = "Specs",
                            tint = CyanNeon,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "ARCHITECTURE & CORE MATRIX",
                            color = CyanNeon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    HorizontalDivider(color = Color(0x2200E5FF))

                    SpecRow(label = "SYSTEM ARCHITECT", value = "SUJEET KUMAR")
                    SpecRow(label = "DEVICE MODEL", value = "${it.manufacturer} ${it.deviceModel}")
                    SpecRow(label = "CPU PROCESSORS", value = "${it.cpuCores} Physical/Logical Cores")
                    SpecRow(label = "ANDROID VERSION", value = it.androidVersion)
                    SpecRow(label = "BATTERY VOLTAGE", value = "${it.batteryVoltage} V (${it.batteryHealth})")
                    SpecRow(label = "SYSTEM UPTIME", value = it.uptimeFormatted)
                    SpecRow(label = "SECURITY LEVEL", value = it.securityPatch)
                    SpecRow(label = "AI ARCHITECTURE", value = "GEMINI LIVE + LOCAL MATRIX")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Diagnostic Scan Button
        Button(
            onClick = onRunScan,
            colors = ButtonDefaults.buttonColors(
                containerColor = CyanNeon,
                contentColor = JarvisBackground
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_diagnostics_scan_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Sensors,
                contentDescription = "Scan",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "INITIATE HARDWARE SCAN & HAPTICS",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MetricGaugeCard(
    title: String,
    value: String,
    subValue: String,
    percent: Float,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, Color(0x2200E5FF), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = TextSecondary,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = TextPrimary,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { percent.coerceIn(0f, 1f) },
                color = accentColor,
                trackColor = JarvisSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subValue,
                color = TextTertiary,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = if (label.contains("NETWORK")) MatrixGreen else TextCyan,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
    }
}
