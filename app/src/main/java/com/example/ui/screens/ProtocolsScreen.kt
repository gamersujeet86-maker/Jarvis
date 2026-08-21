package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TaskEntity
import com.example.engine.JarvisVoiceService
import com.example.ui.theme.*

@Composable
fun ProtocolsScreen(
    tasks: List<TaskEntity>,
    voiceService: JarvisVoiceService,
    onAddTask: (String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onExecuteProtocol: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newTaskTitle by remember { mutableStateOf("") }
    val speechRate by voiceService.speechRate.collectAsState()
    val pitch by voiceService.pitch.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "DIRECTIVES & STARK PROTOCOLS",
            color = CyanNeon,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )

        // 1. Directives / Tasks Section
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Checklist, contentDescription = "Tasks", tint = CyanNeon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVE DIRECTIVES (${tasks.count { !it.isCompleted }} PENDING)",
                        color = CyanNeon,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Add directive input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        placeholder = { Text("Log new operational directive...", fontSize = 11.sp, color = TextTertiary) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = Color(0x2200E5FF),
                            focusedContainerColor = JarvisSurfaceVariant,
                            unfocusedContainerColor = JarvisSurfaceVariant,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = {
                            if (newTaskTitle.isNotBlank()) {
                                onAddTask(newTaskTitle)
                                newTaskTitle = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = JarvisBackground),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("ADD", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }

                // Task list items
                if (tasks.isEmpty()) {
                    Text(
                        text = "No active directives. Add one or tell Jarvis: 'Add task [title]'.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    tasks.forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(JarvisSurfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { onToggleTask(task) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CyanNeon,
                                        uncheckedColor = TextSecondary,
                                        checkmarkColor = JarvisBackground
                                    )
                                )
                                Text(
                                    text = task.title,
                                    color = if (task.isCompleted) TextTertiary else TextPrimary,
                                    fontSize = 13.sp,
                                    textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                )
                            }

                            IconButton(
                                onClick = { onDeleteTask(task.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Close, contentDescription = "Delete", tint = TextSecondary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // 2. Stark Tactical Protocols Matrix
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Shield, contentDescription = "Protocols", tint = GoldStark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TACTICAL STARK PROTOCOLS (TAP TO EXECUTE)",
                        color = GoldStark,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                ProtocolActionRow(
                    title = "PROTOCOL CLEAN SLATE",
                    desc = "Recalibrate autonomous sub-routines & purge transient state",
                    icon = Icons.Filled.CleaningServices,
                    onClick = { onExecuteProtocol("Protocol Clean Slate") }
                )

                ProtocolActionRow(
                    title = "HOUSE PARTY PROTOCOL",
                    desc = "Activate all auxiliary combat and utility subroutines",
                    icon = Icons.Filled.RocketLaunch,
                    onClick = { onExecuteProtocol("House party protocol") }
                )

                ProtocolActionRow(
                    title = "VERONICA / HULKBUSTER STATUS",
                    desc = "Query orbital satellite telemetry and heavy armor readiness",
                    icon = Icons.Filled.PrecisionManufacturing,
                    onClick = { onExecuteProtocol("Veronica Hulkbuster telemetry") }
                )

                ProtocolActionRow(
                    title = "MINIATURIZED ARC REACTOR SPECS",
                    desc = "3 Gigajoules/sec palladium core plasma containment specs",
                    icon = Icons.Filled.ElectricBolt,
                    onClick = { onExecuteProtocol("Arc reactor specs") }
                )
            }
        }

        // 3. Voice Cadence & Pitch Tuner
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.RecordVoiceOver, contentDescription = "Voice", tint = CyanNeon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OFFLINE TTS CADENCE & PITCH MATRIX",
                        color = CyanNeon,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Speech Rate
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Speech Cadence: ${String.format("%.2f", speechRate)}x", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Slider(
                        value = speechRate,
                        onValueChange = { voiceService.setSpeechRate(it) },
                        valueRange = 0.7f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = CyanNeon, activeTrackColor = CyanNeon)
                    )
                }

                // Pitch
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Vocal Resonance / Pitch: ${String.format("%.2f", pitch)}x", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Slider(
                        value = pitch,
                        onValueChange = { voiceService.setPitch(it) },
                        valueRange = 0.6f..1.4f,
                        colors = SliderDefaults.colors(thumbColor = GoldStark, activeTrackColor = GoldStark)
                    )
                }

                Button(
                    onClick = { voiceService.speak("Voice parameters calibrated, sir. Acoustic synthesis nominal.") },
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisSurfaceVariant, contentColor = CyanNeon),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Test")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AUDITION VOICE SETTINGS", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
            }
        }

        // 4. System Architect & Creator Info
        Card(
            colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldStark.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "SYSTEM ARCHITECT",
                        color = GoldStark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Engineered & Created by Sujeet Kumar",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "JARVIS Neural Operating Matrix v3.5",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Architect Verified",
                    tint = GoldStark,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ProtocolActionRow(
    title: String,
    desc: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(JarvisSurfaceVariant)
            .border(1.dp, Color(0x2200E5FF), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = CyanNeon, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Text(text = desc, color = TextSecondary, fontSize = 10.sp)
        }
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = "Execute", tint = TextTertiary, modifier = Modifier.size(12.dp))
    }
}
