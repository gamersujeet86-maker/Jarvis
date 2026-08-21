package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.JarvisTab
import com.example.ui.components.JarvisTopBar
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.JarvisTerminalScreen
import com.example.ui.screens.MemoryVaultScreen
import com.example.ui.screens.ProtocolsScreen
import com.example.ui.screens.StarkToolsScreen
import com.example.ui.theme.JarvisBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.JarvisViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: JarvisViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                JarvisApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun JarvisApp(viewModel: JarvisViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceService.isSpeaking.collectAsStateWithLifecycle()
    val voiceEnabled by viewModel.voiceService.voiceEnabled.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val inputQuery by viewModel.inputQuery.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()
    val isOnlineMode by viewModel.isOnlineMode.collectAsStateWithLifecycle()
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val timerSeconds by viewModel.timerSeconds.collectAsStateWithLifecycle()
    val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisBackground),
        containerColor = JarvisBackground,
        topBar = {
            JarvisTopBar(
                telemetry = telemetry,
                voiceEnabled = voiceEnabled,
                isSpeaking = isSpeaking,
                isOnlineMode = isOnlineMode,
                selectedModel = selectedModel,
                currentTab = currentTab,
                onTabSelected = { viewModel.setTab(it) },
                onToggleVoice = { viewModel.toggleVoice() },
                onToggleOnlineMode = { viewModel.toggleOnlineMode() },
                onSelectModel = { viewModel.setModel(it) },
                onClearChat = { viewModel.clearChat() }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(JarvisBackground)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content_transition"
            ) { tab ->
                when (tab) {
                    JarvisTab.TERMINAL -> {
                        JarvisTerminalScreen(
                            messages = messages,
                            inputQuery = inputQuery,
                            isProcessing = isProcessing,
                            isSpeaking = isSpeaking,
                            isOnlineMode = isOnlineMode,
                            selectedModel = selectedModel,
                            onQueryChange = { viewModel.updateInputQuery(it) },
                            onSubmit = { viewModel.submitQuery(it) },
                            onSpeakMessage = { viewModel.speakText(it) }
                        )
                    }
                    JarvisTab.DIAGNOSTICS -> {
                        DiagnosticsScreen(
                            telemetry = telemetry,
                            isSpeaking = isSpeaking,
                            onRunScan = { viewModel.runDiagnosticsScan() }
                        )
                    }
                    JarvisTab.MEMORY -> {
                        MemoryVaultScreen(
                            memories = memories,
                            onAddMemory = { k, v, c -> viewModel.addMemory(k, v, c) },
                            onDeleteMemory = { viewModel.deleteMemory(it) },
                            onRecallToTerminal = {
                                viewModel.setTab(JarvisTab.TERMINAL)
                                viewModel.submitQuery(it)
                            }
                        )
                    }
                    JarvisTab.TOOLS -> {
                        StarkToolsScreen(
                            timerSeconds = timerSeconds,
                            isTimerRunning = isTimerRunning,
                            onStartTimer = { viewModel.startTimer() },
                            onPauseTimer = { viewModel.pauseTimer() },
                            onResetTimer = { viewModel.resetTimer() },
                            onSendToTerminal = {
                                viewModel.setTab(JarvisTab.TERMINAL)
                                viewModel.submitQuery(it)
                            }
                        )
                    }
                    JarvisTab.PROTOCOLS -> {
                        ProtocolsScreen(
                            tasks = tasks,
                            voiceService = viewModel.voiceService,
                            onAddTask = { viewModel.addTask(it) },
                            onToggleTask = { viewModel.toggleTask(it) },
                            onDeleteTask = { viewModel.deleteTask(it) },
                            onExecuteProtocol = {
                                viewModel.setTab(JarvisTab.TERMINAL)
                                viewModel.submitQuery(it)
                            }
                        )
                    }
                }
            }
        }
    }
}
