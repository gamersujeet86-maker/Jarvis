package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.GeminiApiClient
import com.example.data.local.ChatMessageEntity
import com.example.ui.components.ArcReactorView
import com.example.ui.components.ChatMessageItem
import com.example.ui.components.QuickCommandChips
import com.example.ui.theme.*

@Composable
fun JarvisTerminalScreen(
    messages: List<ChatMessageEntity>,
    inputQuery: String,
    isProcessing: Boolean,
    isSpeaking: Boolean,
    isOnlineMode: Boolean,
    selectedModel: String,
    onQueryChange: (String) -> Unit,
    onSubmit: (String) -> Unit,
    onSpeakMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Scroll to latest message when messages list changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisBackground)
    ) {
        // Upper HUD Hero Header: Mini Arc Reactor & Status
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(JarvisSurfaceVariant.copy(alpha = 0.6f))
                    .border(1.dp, Color(0x2200F0FF), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                ArcReactorView(
                    size = 42.dp,
                    isSpeaking = isSpeaking
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isSpeaking) "SYNTHESIZING SPEECH..." else if (isProcessing) "SYNTHESIZING NEURAL REASONING..." else if (isOnlineMode) "LIVE GEMINI AI CORE ONLINE" else "OFFLINE LOCAL MATRIX ACTIVE",
                        color = if (isSpeaking) GoldStark else if (isProcessing) CyanNeon else if (isOnlineMode) MatrixGreen else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (isOnlineMode) {
                            if (selectedModel == GeminiApiClient.MODEL_PRO) "Gemini 3.1 Pro Reasoning • Master Coding & STEM" else "Gemini 3.5 Flash • High-Speed Live Internet & Code"
                        } else "Zero Network Dependency • On-Device Heuristics",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Quick Suggestions Horizontal Chips
        QuickCommandChips(
            onCommandClick = { cmd -> onSubmit(cmd) }
        )

        // Conversation Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatMessageItem(
                    message = msg,
                    onSpeak = onSpeakMessage
                )
            }
        }

        // Bottom Command Input Bar
        Surface(
            color = JarvisSurface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sci-Fi Text Field
                    OutlinedTextField(
                        value = inputQuery,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("terminal_input_field"),
                        placeholder = {
                            Text(
                                text = "Ask JARVIS to code, calculate, or analyze...",
                                color = TextTertiary,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = Color(0x3300E5FF),
                            focusedContainerColor = JarvisSurfaceVariant,
                            unfocusedContainerColor = JarvisSurfaceVariant,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = CyanNeon
                        ),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputQuery.isNotBlank()) {
                                    onSubmit(inputQuery)
                                }
                            }
                        ),
                        trailingIcon = {
                            if (isSpeaking) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = "Speaking",
                                    tint = GoldStark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )

                    // Execute / Send FAB
                    IconButton(
                        onClick = {
                            if (inputQuery.isNotBlank()) {
                                onSubmit(inputQuery)
                            }
                        },
                        enabled = inputQuery.isNotBlank() && !isProcessing,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputQuery.isNotBlank()) CyanNeon else JarvisSurfaceVariant
                            )
                            .testTag("send_command_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Execute Command",
                            tint = if (inputQuery.isNotBlank()) JarvisBackground else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
