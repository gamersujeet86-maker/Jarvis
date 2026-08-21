package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.security.MessageDigest

@Composable
fun StarkToolsScreen(
    timerSeconds: Int,
    isTimerRunning: Boolean,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSendToTerminal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Tool selection tab
    var selectedToolIndex by remember { mutableIntStateOf(0) }
    val toolNames = listOf("Crypto & Ciphers", "Key Generator", "Timer & Stopwatch")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "STARK OFFLINE UTILITIES",
            color = CyanNeon,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
        Text(
            text = "Local cryptographic hashes, ciphers & operational tools",
            color = TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Tool Tabs
        TabRow(
            selectedTabIndex = selectedToolIndex,
            containerColor = JarvisSurfaceVariant,
            contentColor = CyanNeon,
            indicator = {},
            divider = {}
        ) {
            toolNames.forEachIndexed { index, name ->
                val isSelected = selectedToolIndex == index
                Tab(
                    selected = isSelected,
                    onClick = { selectedToolIndex = index },
                    modifier = Modifier.testTag("tool_tab_$index"),
                    text = {
                        Text(
                            text = name,
                            color = if (isSelected) CyanNeon else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedToolIndex) {
                0 -> CryptoAndCipherTool(context = context, onSendToTerminal = onSendToTerminal)
                1 -> PasswordAndEntropyTool(context = context)
                2 -> TimerAndStopwatchTool(
                    timerSeconds = timerSeconds,
                    isTimerRunning = isTimerRunning,
                    onStart = onStartTimer,
                    onPause = onPauseTimer,
                    onReset = onResetTimer
                )
            }
        }
    }
}

@Composable
private fun CryptoAndCipherTool(
    context: Context,
    onSendToTerminal: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("Stark Protocol Delta") }
    var sha256Output by remember { mutableStateOf("") }
    var base64Output by remember { mutableStateOf("") }
    var caesarShift by remember { mutableFloatStateOf(3f) }
    var caesarOutput by remember { mutableStateOf("") }

    LaunchedEffect(rawText, caesarShift) {
        // SHA 256
        val digest = MessageDigest.getInstance("SHA-256").digest(rawText.toByteArray())
        sha256Output = digest.joinToString("") { "%02x".format(it) }

        // Base 64
        base64Output = android.util.Base64.encodeToString(rawText.toByteArray(), android.util.Base64.NO_WRAP)

        // Caesar
        val shift = caesarShift.toInt()
        val sb = StringBuilder()
        val s = (shift % 26 + 26) % 26
        for (c in rawText) {
            when {
                c.isUpperCase() -> sb.append(((c - 'A' + s) % 26 + 'A'.code).toChar())
                c.isLowerCase() -> sb.append(((c - 'a' + s) % 26 + 'a'.code).toChar())
                else -> sb.append(c)
            }
        }
        caesarOutput = sb.toString()
    }

    OutlinedTextField(
        value = rawText,
        onValueChange = { rawText = it },
        label = { Text("Input String Payload") },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanNeon,
            focusedLabelColor = CyanNeon,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        ),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    // SHA-256 Card
    ResultCopyCard(
        title = "SHA-256 HASH (ONE-WAY CRYPTO DIGEST)",
        content = sha256Output,
        context = context
    )

    // Base64 Card
    ResultCopyCard(
        title = "BASE-64 ENCODING",
        content = base64Output,
        context = context
    )

    // Caesar Cipher Card
    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x2200E5FF), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CAESAR CIPHER [SHIFT: ${caesarShift.toInt()}]",
                    color = CyanBright,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Caesar", caesarOutput))
                        Toast.makeText(context, "Copied Caesar text", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Copy", tint = CyanNeon, modifier = Modifier.size(14.dp))
                }
            }

            Slider(
                value = caesarShift,
                onValueChange = { caesarShift = it },
                valueRange = 1f..25f,
                steps = 23,
                colors = SliderDefaults.colors(
                    thumbColor = CyanNeon,
                    activeTrackColor = CyanNeon,
                    inactiveTrackColor = JarvisSurfaceVariant
                )
            )

            Text(
                text = caesarOutput,
                color = GoldAmber,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun PasswordAndEntropyTool(context: Context) {
    var length by remember { mutableFloatStateOf(16f) }
    var password by remember { mutableStateOf("") }

    fun generate() {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+"
        val random = java.security.SecureRandom()
        password = (1..length.toInt())
            .map { chars[random.nextInt(chars.length)] }
            .joinToString("")
    }

    LaunchedEffect(length) {
        generate()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "HIGH-ENTROPY KEY GENERATOR",
                color = CyanNeon,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Key Length: ${length.toInt()} characters",
                color = TextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )

            Slider(
                value = length,
                onValueChange = { length = it },
                valueRange = 8f..32f,
                steps = 23,
                colors = SliderDefaults.colors(
                    thumbColor = CyanNeon,
                    activeTrackColor = CyanNeon
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(JarvisBackground)
                    .border(1.dp, CyanBorder.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = password,
                    color = GoldStark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { generate() },
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisSurfaceVariant, contentColor = CyanNeon),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Regenerate")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("REGENERATE", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Secure Key", password))
                        Toast.makeText(context, "Password copied securely", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = JarvisBackground),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Copy")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("COPY KEY", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun TimerAndStopwatchTool(
    timerSeconds: Int,
    isTimerRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit
) {
    val hours = timerSeconds / 3600
    val minutes = (timerSeconds % 3600) / 60
    val seconds = timerSeconds % 60
    val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "OPERATIONAL CHRONOMETER",
                color = CyanNeon,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            // Large Digital Display
            Text(
                text = formattedTime,
                color = if (isTimerRunning) GoldStark else TextPrimary,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = if (isTimerRunning) onPause else onStart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTimerRunning) AlertRed else CyanNeon,
                        contentColor = JarvisBackground
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (isTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isTimerRunning) "Pause" else "Start"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTimerRunning) "PAUSE" else "START",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onReset,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Stop, contentDescription = "Reset")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RESET", fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
private fun ResultCopyCard(
    title: String,
    content: String,
    context: Context
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x2200E5FF), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = CyanBright,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText(title, content))
                        Toast.makeText(context, "Copied $title", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Copy", tint = CyanNeon, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = content,
                color = TextCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
