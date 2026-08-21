package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApiClient
import com.example.data.local.ChatMessageEntity
import com.example.data.local.JarvisDatabase
import com.example.data.local.JarvisRepository
import com.example.data.local.MemoryEntity
import com.example.data.local.TaskEntity
import com.example.engine.DeviceDiagnostics
import com.example.engine.JarvisEngine
import com.example.engine.JarvisVoiceService
import com.example.engine.SystemTelemetry
import com.example.ui.components.JarvisTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JarvisRepository = JarvisRepository(JarvisDatabase.getDatabase(application))
    val voiceService: JarvisVoiceService = JarvisVoiceService(application)
    private val engine: JarvisEngine = JarvisEngine(application, repository)

    // Current Navigation Tab
    private val _currentTab = MutableStateFlow(JarvisTab.TERMINAL)
    val currentTab: StateFlow<JarvisTab> = _currentTab.asStateFlow()

    // Chat Messages
    val messages: StateFlow<List<ChatMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Memories
    val memories: StateFlow<List<MemoryEntity>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tasks
    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Real-Time System Telemetry
    private val _telemetry = MutableStateFlow<SystemTelemetry?>(null)
    val telemetry: StateFlow<SystemTelemetry?> = _telemetry.asStateFlow()

    // Processing state
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    // User Input Query
    private val _inputQuery = MutableStateFlow("")
    val inputQuery: StateFlow<String> = _inputQuery.asStateFlow()

    // AI Core Settings
    private val _selectedModel = MutableStateFlow(GeminiApiClient.MODEL_FLASH)
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    private val _isOnlineMode = MutableStateFlow(true)
    val isOnlineMode: StateFlow<Boolean> = _isOnlineMode.asStateFlow()

    // Timer & Stopwatch State
    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    init {
        // Poll system telemetry periodically
        viewModelScope.launch {
            while (isActive) {
                _telemetry.value = DeviceDiagnostics.getTelemetry(getApplication())
                delay(2000)
            }
        }

        // Initialize welcome message if chat history is empty
        viewModelScope.launch {
            delay(300)
            val existing = repository.allMessages.firstOrNull() ?: emptyList()
            if (existing.isEmpty()) {
                val hasApiKey = GeminiApiClient.isApiKeyConfigured()
                val welcome = if (hasApiKey) {
                    "Greetings, sir. I am JARVIS, created by Sujeet Kumar and powered by the live Gemini neural matrix with multi-language code generation and extensive internet knowledge. All core systems are nominal. What shall we build or solve today?"
                } else {
                    "Greetings, sir. I am JARVIS, created by Sujeet Kumar. For live generative coding and global internet data, add your GEMINI_API_KEY to AI Studio Secrets. All local diagnostics, math engines, and memory vaults are online."
                }
                repository.saveMessage(welcome, isUser = false, type = "PROTOCOL")
                voiceService.speak("Greetings, sir. I am Jarvis, created by Sujeet Kumar. Neural systems are online.")
            }
        }

        // Stopwatch / Timer loop
        viewModelScope.launch {
            while (isActive) {
                if (_isTimerRunning.value) {
                    _timerSeconds.value += 1
                }
                delay(1000)
            }
        }
    }

    fun setTab(tab: JarvisTab) {
        _currentTab.value = tab
    }

    fun updateInputQuery(query: String) {
        _inputQuery.value = query
    }

    fun setModel(model: String) {
        _selectedModel.value = model
        engine.selectedModel = model
    }

    fun toggleOnlineMode() {
        val newMode = !_isOnlineMode.value
        _isOnlineMode.value = newMode
        engine.forceOffline = !newMode
    }

    fun submitQuery(queryText: String = _inputQuery.value) {
        val query = queryText.trim()
        if (query.isBlank() || _isProcessing.value) return

        _inputQuery.value = ""
        _isProcessing.value = true

        viewModelScope.launch {
            // Save user message
            repository.saveMessage(query, isUser = true)

            // Process query through Jarvis Engine with multi-turn history
            val history = messages.value
            val response = engine.processQuery(query, history)

            // Save Jarvis response
            repository.saveMessage(
                text = response.text,
                isUser = false,
                type = response.type,
                payload = response.payload
            )

            // Speak brief summary or start of response
            val speechSummary = if (response.text.length > 200) {
                response.text.substringBefore("\n\n").take(180) + "..."
            } else {
                response.text
            }
            voiceService.speak(speechSummary.replace(Regex("[*`#_]"), ""))

            // Handle actions if needed
            if (response.actionTag == "OPEN_DIAGNOSTICS") {
                _currentTab.value = JarvisTab.DIAGNOSTICS
            } else if (response.actionTag == "OPEN_MEMORY") {
                _currentTab.value = JarvisTab.MEMORY
            } else if (response.actionTag == "OPEN_TASKS") {
                _currentTab.value = JarvisTab.PROTOCOLS
            }

            _isProcessing.value = false
        }
    }

    fun speakText(text: String) {
        voiceService.speak(text.replace(Regex("[*`#_]"), ""))
    }

    fun toggleVoice() {
        voiceService.toggleVoice()
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
            val resetMsg = "Terminal log cleared, sir. Neural matrix standing by."
            repository.saveMessage(resetMsg, isUser = false, type = "PROTOCOL")
        }
    }

    // Memory operations
    fun addMemory(key: String, value: String, category: String = "GENERAL") {
        viewModelScope.launch {
            repository.storeMemory(key, value, category)
            voiceService.speak("Stored $key in neural memory bank.")
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    // Task operations
    fun addTask(title: String, priority: String = "MEDIUM") {
        viewModelScope.launch {
            repository.addTask(title, priority)
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTask(task)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    // Timer Controls
    fun startTimer() {
        _isTimerRunning.value = true
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
    }

    fun resetTimer() {
        _isTimerRunning.value = false
        _timerSeconds.value = 0
    }

    // Run Diagnostics Haptic Scan
    fun runDiagnosticsScan() {
        DeviceDiagnostics.triggerHapticPulse(getApplication(), 3)
        _telemetry.value = DeviceDiagnostics.getTelemetry(getApplication())
        voiceService.speak("Running full on-device hardware telemetry scan. All components nominal.")
    }

    override fun onCleared() {
        super.onCleared()
        voiceService.shutdown()
    }
}
