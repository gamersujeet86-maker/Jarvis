package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.ChatMessageEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatMessageItem(
    message: ChatMessageEntity,
    onSpeak: (String) -> Unit,
    onActionClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isUser = message.isUser
    val timeFormatted = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(message.timestamp))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        // Sender Header Tag
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 3.dp)
        ) {
            if (!isUser) {
                val tagColor = when (message.messageType) {
                    "CODE" -> GoldStark
                    "AI_ONLINE" -> CyanNeon
                    "DIAGNOSTIC" -> MatrixGreen
                    "PROTOCOL" -> AlertRed
                    else -> CyanBright
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(tagColor.copy(alpha = 0.2f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "JARVIS // ${message.messageType}",
                        color = tagColor,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "OPERATOR",
                    color = GoldStark,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = timeFormatted,
                color = TextTertiary,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // Message Card
        Box(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (isUser) 12.dp else 2.dp,
                        bottomEnd = if (isUser) 2.dp else 12.dp
                    )
                )
                .background(
                    if (isUser) JarvisSurfaceVariant else JarvisCardBg
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) Color(0x4438BDF8) else Color(0x3300F0FF),
                    shape = RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (isUser) 12.dp else 2.dp,
                        bottomEnd = if (isUser) 2.dp else 12.dp
                    )
                )
                .padding(12.dp)
        ) {
            Column {
                // Parse and render formatted segments (Text + Code Blocks)
                MessageContentRenderer(
                    text = message.text,
                    isUser = isUser,
                    context = context
                )

                // Optional Payload (e.g. Generated Code, Hashes)
                message.payload?.let { payload ->
                    Spacer(modifier = Modifier.height(8.dp))
                    CodeSnippetCard(
                        code = payload,
                        language = "OUTPUT",
                        context = context
                    )
                }

                // Interactive Action Bar (Copy & TTS Play)
                if (!isUser) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("JARVIS Output", message.payload ?: message.text)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("copy_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy Output",
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        IconButton(
                            onClick = { onSpeak(message.text) },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("speak_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak Output",
                                tint = CyanNeon,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageContentRenderer(
    text: String,
    isUser: Boolean,
    context: Context
) {
    if (!text.contains("```")) {
        Text(
            text = text,
            color = if (isUser) TextPrimary else TextCyan,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontFamily = if (isUser) FontFamily.SansSerif else FontFamily.SansSerif
        )
        return
    }

    // Split markdown code blocks: ```lang ... ```
    val parts = text.split("```")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in parts.indices) {
            val part = parts[i]
            if (part.isBlank()) continue

            if (i % 2 == 1) {
                // Code block
                val firstLineEnd = part.indexOf('\n')
                val language = if (firstLineEnd != -1) part.substring(0, firstLineEnd).trim() else "CODE"
                val code = if (firstLineEnd != -1) part.substring(firstLineEnd + 1).trim() else part.trim()
                CodeSnippetCard(
                    code = code,
                    language = if (language.isNotBlank()) language.uppercase() else "CODE",
                    context = context
                )
            } else {
                // Normal text
                Text(
                    text = part.trim(),
                    color = if (isUser) TextPrimary else TextCyan,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun CodeSnippetCard(
    code: String,
    language: String,
    context: Context
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(JarvisBackground)
            .border(1.dp, CyanBorder.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
    ) {
        Column {
            // Code header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF09121D))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = GoldStark,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = language,
                        color = GoldStark,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("JARVIS Code", code)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy Code",
                        tint = TextCyan,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Code content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = code,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
