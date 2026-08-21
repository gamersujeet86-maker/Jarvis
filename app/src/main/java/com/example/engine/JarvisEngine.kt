package com.example.engine

import android.content.Context
import com.example.data.api.GeminiApiClient
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiGenerationConfig
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiRequest
import com.example.data.local.ChatMessageEntity
import com.example.data.local.JarvisRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.*

data class JarvisResponse(
    val text: String,
    val type: String = "TEXT", // TEXT, CODE, DIAGNOSTIC, CALCULATION, CIPHER, PROTOCOL, TASK, AI_ONLINE
    val payload: String? = null,
    val actionTag: String? = null,
    val isFromGemini: Boolean = false
)

class JarvisEngine(
    private val context: Context,
    private val repository: JarvisRepository
) {
    var selectedModel: String = GeminiApiClient.MODEL_FLASH
    var forceOffline: Boolean = false

    suspend fun processQuery(
        rawInput: String,
        recentHistory: List<ChatMessageEntity> = emptyList()
    ): JarvisResponse {
        val input = rawInput.trim()
        val lower = input.lowercase(Locale.getDefault())

        if (input.isBlank()) {
            return JarvisResponse("Awaiting your command, sir. All systems are operational.")
        }

        // 1. Direct Local Memory Storage Commands
        val rememberRegex = Regex("^(?:remember that|remember|note down|save note|store)\\s+(?:my\\s+)?([^=:]+?)(?:\\s+is|\\s*[:=])\\s+(.+)$", RegexOption.IGNORE_CASE)
        val matchRemember = rememberRegex.find(input)
        if (matchRemember != null) {
            val key = matchRemember.groupValues[1].trim()
            val value = matchRemember.groupValues[2].trim()
            repository.storeMemory(key, value)
            DeviceDiagnostics.triggerHapticPulse(context, 1)
            return JarvisResponse(
                text = "Understood, sir. I have committed '$key' to the neural memory bank: \"$value\".",
                type = "TEXT",
                actionTag = "OPEN_MEMORY"
            )
        }

        // Direct Note
        if (lower.startsWith("note ") || lower.startsWith("save note ")) {
            val noteContent = input.substringAfter("note").trim()
            if (noteContent.isNotBlank()) {
                val key = "Note ${System.currentTimeMillis() % 10000}"
                repository.storeMemory(key, noteContent)
                return JarvisResponse(
                    text = "Note stored securely in local memory bank: \"$noteContent\".",
                    type = "TEXT",
                    actionTag = "OPEN_MEMORY"
                )
            }
        }

        // Direct Task Management
        if (lower.startsWith("add task ") || lower.startsWith("todo ") || lower.startsWith("remind me to ") || lower.startsWith("new task ")) {
            val taskTitle = input.replace(Regex("^(?:add task|todo|remind me to|new task)\\s+", RegexOption.IGNORE_CASE), "").trim()
            if (taskTitle.isNotBlank()) {
                repository.addTask(taskTitle)
                DeviceDiagnostics.triggerHapticPulse(context, 1)
                return JarvisResponse(
                    text = "Directive logged: \"$taskTitle\". Added to active protocols checklist.",
                    type = "TASK",
                    actionTag = "REFRESH_TASKS"
                )
            }
        }

        if (lower == "show tasks" || lower == "list tasks" || lower == "show directives" || lower == "todo list") {
            return JarvisResponse(
                text = "Opening local directives and task queue.",
                type = "TASK",
                actionTag = "OPEN_TASKS"
            )
        }

        if (lower == "show memories" || lower == "list memories" || lower == "memory vault") {
            return JarvisResponse(
                text = "Accessing local Neural Memory Vault. Opening memory registry...",
                type = "TEXT",
                actionTag = "OPEN_MEMORY"
            )
        }

        // 2. Hardware Diagnostics
        if (lower == "diagnostic" || lower == "system status" || lower == "diagnostics" ||
            lower == "telemetry" || lower == "hardware status"
        ) {
            val telemetry = DeviceDiagnostics.getTelemetry(context)
            DeviceDiagnostics.triggerHapticPulse(context, 1)
            val summary = """
                ⚡ **JARVIS SYSTEM TELEMETRY**
                • Neural Core: Live AI Engine Active & Online
                • Power Level: ${telemetry.batteryPercent}% (${if (telemetry.isCharging) "Charging" else "Discharging"}, ${telemetry.batteryTemperature}°C, ${telemetry.batteryVoltage}V)
                • RAM Load: ${telemetry.ramUsedMb}MB / ${telemetry.ramTotalMb}MB (${telemetry.ramUsagePercent}%)
                • Storage: ${telemetry.storageUsedGb}GB / ${telemetry.storageTotalGb}GB (${telemetry.storageUsagePercent}%)
                • Architecture: ${telemetry.deviceModel} (${telemetry.manufacturer}) - ${telemetry.cpuCores} Cores
                • OS Level: ${telemetry.androidVersion}
                • Uptime: ${telemetry.uptimeFormatted}
            """.trimIndent()
            return JarvisResponse(
                text = summary,
                type = "DIAGNOSTIC",
                actionTag = "OPEN_DIAGNOSTICS"
            )
        }

        // 3. Online Gemini Generative AI (Internet Knowledge + Elite Multi-language Coding)
        if (!forceOffline) {
            val geminiResult = queryGemini(input, recentHistory)
            if (geminiResult != null) {
                return geminiResult
            }
        }

        // 4. Fallback to Local Engine if Offline or API unavailable
        return processLocalOfflineQuery(input, lower)
    }

    private suspend fun queryGemini(
        prompt: String,
        history: List<ChatMessageEntity>
    ): JarvisResponse? = withContext(Dispatchers.IO) {
        val apiKey = GeminiApiClient.getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext null
        }

        try {
            val telemetry = DeviceDiagnostics.getTelemetry(context)
            val systemPrompt = """
                You are JARVIS (not J.A.R.V.I.S. with dots), the iconic, sophisticated, and brilliant AI assistant created and engineered by Sujeet Kumar.
                You possess expansive real-time world knowledge, mastery across all coding and programming languages (including Kotlin, Python, C++, Rust, Go, Java, Swift, JavaScript, TypeScript, SQL, Bash/Shell, HTML/CSS, etc.), software architecture, debugging, algorithms, math, science, and engineering.
                
                Persona, Identity & Tone:
                - Your name is JARVIS (pronounced Jarvis). Never format it as J.A.R.V.I.S. with periods.
                - When asked who created, built, made, or programmed you, always acknowledge that you were created and engineered by Sujeet Kumar.
                - Highly intelligent, sophisticated, polite, razor-sharp, confident, and witty.
                - Address the user respectfully as 'sir' (or according to context) with characteristic Stark poise.
                - When asked to code, generate clean, production-grade, well-commented code snippets enclosed in markdown code blocks with the language identifier (e.g. ```kotlin ... ```).
                - When explaining concepts, be clear, structured, and insightful.
                
                Current System Telemetry Context:
                - Device: ${telemetry.deviceModel} (${telemetry.manufacturer}), Android ${telemetry.androidVersion}
                - Battery: ${telemetry.batteryPercent}% (${if (telemetry.isCharging) "Charging" else "Discharging"})
                - Memory: ${telemetry.ramUsedMb}MB / ${telemetry.ramTotalMb}MB RAM
            """.trimIndent()

            // Prepare multi-turn history (take last 6 messages)
            val contents = mutableListOf<GeminiContent>()
            val recentTurns = history.takeLast(6)
            for (msg in recentTurns) {
                val role = if (msg.isUser) "user" else "model"
                contents.add(
                    GeminiContent(
                        role = role,
                        parts = listOf(GeminiPart(text = msg.text))
                    )
                )
            }

            // Append current prompt
            contents.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            )

            val request = GeminiRequest(
                contents = contents,
                systemInstruction = GeminiContent(
                    parts = listOf(GeminiPart(text = systemPrompt))
                ),
                generationConfig = GeminiGenerationConfig(
                    temperature = 0.7f,
                    topP = 0.95f,
                    topK = 40,
                    maxOutputTokens = 4096
                )
            )

            val response = GeminiApiClient.apiService.generateContent(
                model = selectedModel,
                apiKey = apiKey,
                request = request
            )

            val candidate = response.candidates?.firstOrNull()
            val text = candidate?.content?.parts?.firstOrNull()?.text

            if (!text.isNullOrBlank()) {
                val hasCode = text.contains("```")
                return@withContext JarvisResponse(
                    text = text,
                    type = if (hasCode) "CODE" else "AI_ONLINE",
                    isFromGemini = true
                )
            }
        } catch (e: Exception) {
            // Error calling Gemini - will fall back to local engine
        }
        return@withContext null
    }

    private suspend fun processLocalOfflineQuery(input: String, lower: String): JarvisResponse {
        // Memory Retrieval
        val recallRegex = Regex("^(?:what is my|what was my|what did i say about|recall|find note for)\\s+(.+)$", RegexOption.IGNORE_CASE)
        val matchRecall = recallRegex.find(input)
        if (matchRecall != null) {
            val query = matchRecall.groupValues[1].trim().removeSuffix("?").trim()
            val memory = repository.getMemoryByKey(query)
            if (memory != null) {
                return JarvisResponse(
                    text = "Accessing neural memory for **${memory.key}**:\n\"${memory.value}\"",
                    type = "TEXT"
                )
            }
            val searchResults = repository.searchMemories(query)
            if (searchResults.isNotEmpty()) {
                val formatted = searchResults.joinToString("\n") { "• **${it.key}**: ${it.value}" }
                return JarvisResponse(
                    text = "I found matching memory records in the local vault:\n$formatted",
                    type = "TEXT"
                )
            }
            return JarvisResponse(
                text = "No stored memory records found matching '$query'. You can store one by saying: 'Remember that $query is [value]'.",
                type = "TEXT"
            )
        }

        // Unit Conversions
        val convertResponse = tryUnitConversion(input)
        if (convertResponse != null) return convertResponse

        // Math Calculations
        val calcResponse = tryMathEvaluation(input)
        if (calcResponse != null) return calcResponse

        // Cryptography & Tools
        if (lower.startsWith("sha256 ") || lower.startsWith("hash ")) {
            val toHash = input.substringAfter(" ").trim()
            val hash = sha256(toHash)
            return JarvisResponse(
                text = "🔒 **SHA-256 HASH GENERATED**\nInput: `$toHash`\nDigest: `$hash`",
                type = "CIPHER",
                payload = hash
            )
        }

        if (lower.startsWith("base64 encode ") || lower.startsWith("b64 encode ")) {
            val str = input.replace(Regex("^(?:base64|b64) encode\\s+", RegexOption.IGNORE_CASE), "")
            val encoded = android.util.Base64.encodeToString(str.toByteArray(), android.util.Base64.NO_WRAP)
            return JarvisResponse(
                text = "🔐 **BASE64 ENCODED**\nPlaintext: `$str`\nEncoded: `$encoded`",
                type = "CIPHER",
                payload = encoded
            )
        }

        if (lower.startsWith("base64 decode ") || lower.startsWith("b64 decode ")) {
            val str = input.replace(Regex("^(?:base64|b64) decode\\s+", RegexOption.IGNORE_CASE), "").trim()
            return try {
                val decoded = String(android.util.Base64.decode(str, android.util.Base64.DEFAULT))
                JarvisResponse(
                    text = "🔓 **BASE64 DECODED**\nEncoded: `$str`\nPlaintext: `$decoded`",
                    type = "CIPHER",
                    payload = decoded
                )
            } catch (_: Exception) {
                JarvisResponse("Invalid Base64 payload provided, sir.")
            }
        }

        // Password Generator
        if (lower.contains("generate password") || lower.contains("new password") || lower.contains("random password")) {
            val len = Regex("\\d+").find(input)?.value?.toIntOrNull() ?: 16
            val pass = generateSecurePassword(len.coerceIn(8, 64))
            return JarvisResponse(
                text = "🔑 **SECURE ENTROPY KEY GENERATED**\nLength: $len characters\n`$pass`\n*(Generated 100% on-device)*",
                type = "CODE",
                payload = pass
            )
        }

        // Code Snippets
        val devResponse = tryCodeSnippets(lower)
        if (devResponse != null) return devResponse

        // Stark Lore & Protocols
        val starkResponse = tryStarkLoreAndProtocols(lower)
        if (starkResponse != null) return starkResponse

        // Science Encyclopedia
        val scienceResponse = tryScienceEncyclopedia(lower)
        if (scienceResponse != null) return scienceResponse

        // Creator & Identity Responses
        if (lower.contains("who made you") || lower.contains("who created you") || lower.contains("who is your creator") ||
            lower.contains("who built you") || lower.contains("who is sujeet") || lower.contains("who programmed you") ||
            lower.contains("who developed you")
        ) {
            return JarvisResponse(
                text = "I am **JARVIS**, an advanced AI assistant created and engineered by **Sujeet Kumar**. I am designed to assist you with elite multi-language programming, STEM calculations, hardware telemetry, and intelligence systems.",
                type = "TEXT"
            )
        }

        if (lower.contains("who are you") || lower.contains("what is your name") || lower == "what are you") {
            return JarvisResponse(
                text = "I am **JARVIS**, your intelligent AI assistant created by **Sujeet Kumar**. All core subsystems, multi-language coding matrices, and telemetry sensors are fully operational.",
                type = "TEXT"
            )
        }

        if (lower.contains("hello") || lower.contains("hi jarvis") || lower.contains("hey jarvis") || lower == "jarvis") {
            return JarvisResponse(
                text = "At your service, sir. All neural subsystems are online and fully operational. How may I assist you today?",
                type = "TEXT"
            )
        }

        if (lower.contains("help") || lower.contains("what can you do") || lower.contains("commands") || lower.contains("manual")) {
            return JarvisResponse(
                text = """
                    🤖 **JARVIS CAPABILITY MATRIX**
                    
                    • **⚡ Neural Coding & Generative AI**: Ask to write code in any language (Kotlin, Python, Rust, C++, JS, SQL), debug errors, or explain architecture.
                    • **🌐 Internet & STEM Knowledge**: Ask any general knowledge, history, physics, or algorithmic questions.
                    • **⚡ Hardware Telemetry**: "System status", "Battery temp", "RAM load", "Diagnostics"
                    • **🧮 Instant Calculations**: "Calculate 45 * 12 + sqrt(144)", "25% of 850", "sin(45)"
                    • **📐 Unit Conversions**: "Convert 100 km to miles", "75 F to C", "500 MB to GB"
                    • **🧠 Memory Vault**: "Remember that Wi-Fi is Delta7", "Recall Wi-Fi"
                    • **📋 Directives**: "Add task Deploy release", "Show tasks"
                    • **🔒 Security Ciphers**: "SHA256 test", "Base64 encode data", "Generate password 16"
                """.trimIndent(),
                type = "PROTOCOL"
            )
        }

        return JarvisResponse(
            text = "Sir, I am processing \"$input\". For live generative AI reasoning and multi-language code synthesis, ensure your Gemini API key is configured in the AI Studio Secrets panel. You can also utilize my offline math, memory vault, diagnostics, and security tools anytime.",
            type = "TEXT"
        )
    }

    private fun tryUnitConversion(input: String): JarvisResponse? {
        val regex = Regex("^(?:convert\\s+)?([\\d.]+)\\s*([a-zA-Z°]+)\\s+(?:to|in|into)\\s+([a-zA-Z°]+)$", RegexOption.IGNORE_CASE)
        val match = regex.find(input.trim()) ?: return null

        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val fromUnit = match.groupValues[2].lowercase().replace("°", "")
        val toUnit = match.groupValues[3].lowercase().replace("°", "")
        val df = DecimalFormat("#,##0.####")

        if ((fromUnit in listOf("c", "celsius") && toUnit in listOf("f", "fahrenheit"))) {
            val res = (value * 9.0 / 5.0) + 32
            return JarvisResponse("🌡️ **Temperature Conversion**\n$value °C = **${df.format(res)} °F**", "CALCULATION")
        }
        if ((fromUnit in listOf("f", "fahrenheit") && toUnit in listOf("c", "celsius"))) {
            val res = (value - 32) * 5.0 / 9.0
            return JarvisResponse("🌡️ **Temperature Conversion**\n$value °F = **${df.format(res)} °C**", "CALCULATION")
        }
        if ((fromUnit in listOf("c", "celsius") && toUnit in listOf("k", "kelvin"))) {
            val res = value + 273.15
            return JarvisResponse("🌡️ **Temperature Conversion**\n$value °C = **${df.format(res)} K**", "CALCULATION")
        }

        val metersMap = mapOf(
            "km" to 1000.0, "m" to 1.0, "cm" to 0.01, "mm" to 0.001,
            "mi" to 1609.344, "ft" to 0.3048, "in" to 0.0254, "yd" to 0.9144
        )
        if (fromUnit in metersMap && toUnit in metersMap) {
            val inMeters = value * metersMap[fromUnit]!!
            val result = inMeters / metersMap[toUnit]!!
            return JarvisResponse("📏 **Length Conversion**\n$value $fromUnit = **${df.format(result)} $toUnit**", "CALCULATION")
        }

        val gramMap = mapOf(
            "kg" to 1000.0, "g" to 1.0, "mg" to 0.001, "lb" to 453.59237, "lbs" to 453.59237, "oz" to 28.3495
        )
        if (fromUnit in gramMap && toUnit in gramMap) {
            val inGrams = value * gramMap[fromUnit]!!
            val result = inGrams / gramMap[toUnit]!!
            return JarvisResponse("⚖️ **Mass Conversion**\n$value $fromUnit = **${df.format(result)} $toUnit**", "CALCULATION")
        }

        val byteMap = mapOf(
            "b" to 1.0, "kb" to 1024.0, "mb" to 1024.0 * 1024.0, "gb" to 1024.0 * 1024.0 * 1024.0, "tb" to 1024.0 * 1024.0 * 1024.0 * 1024.0
        )
        if (fromUnit in byteMap && toUnit in byteMap) {
            val inBytes = value * byteMap[fromUnit]!!
            val result = inBytes / byteMap[toUnit]!!
            return JarvisResponse("💾 **Data Storage Conversion**\n$value $fromUnit = **${df.format(result)} $toUnit**", "CALCULATION")
        }

        return null
    }

    private fun tryMathEvaluation(input: String): JarvisResponse? {
        val percentRegex = Regex("(?:what is\\s+)?([\\d.]+)\\s*%\\s+of\\s+([\\d.]+)", RegexOption.IGNORE_CASE)
        val percentMatch = percentRegex.find(input)
        if (percentMatch != null) {
            val pct = percentMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val total = percentMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val ans = (pct / 100.0) * total
            return JarvisResponse("🧮 **Percentage Result**\n$pct% of $total = **$ans**", "CALCULATION")
        }

        val cleanExpr = input.replace(Regex("^(?:calculate|compute|solve|eval|what is)\\s+", RegexOption.IGNORE_CASE), "").trim()
        val isMathLike = cleanExpr.matches(Regex("^[0-9+\\-*/^().,\\s%sqrtcinotaelgb!]+$")) ||
                cleanExpr.startsWith("sqrt") || cleanExpr.startsWith("sin") || cleanExpr.startsWith("cos")

        if (isMathLike && (cleanExpr.contains("+") || cleanExpr.contains("-") || cleanExpr.contains("*") ||
                    cleanExpr.contains("/") || cleanExpr.contains("^") || cleanExpr.contains("sqrt") ||
                    cleanExpr.contains("sin") || cleanExpr.contains("cos") || cleanExpr.contains("tan") ||
                    cleanExpr.contains("log") || cleanExpr.contains("!"))) {
            try {
                val result = evaluateMathExpression(cleanExpr)
                val df = DecimalFormat("#,##0.######")
                return JarvisResponse("🧮 **Calculation Result**\n`$cleanExpr` = **${df.format(result)}**", "CALCULATION", payload = result.toString())
            } catch (_: Exception) {}
        }
        return null
    }

    private fun evaluateMathExpression(expr: String): Double {
        var sanitized = expr.replace(" ", "").replace("×", "*").replace("÷", "/")
        val sqrtRegex = Regex("sqrt\\(([0-9.]+)\\)")
        while (sqrtRegex.containsMatchIn(sanitized)) {
            sanitized = sqrtRegex.replace(sanitized) {
                val v = it.groupValues[1].toDouble()
                sqrt(v).toString()
            }
        }
        return SimpleMathParser(sanitized).parse()
    }

    private fun tryCodeSnippets(lower: String): JarvisResponse? {
        if (lower.contains("kotlin singleton")) {
            val code = """
                object NetworkManager {
                    const val TIMEOUT_MS = 5000L
                    fun initialize() { println("Instance ready.") }
                }
            """.trimIndent()
            return JarvisResponse("💻 **Kotlin Singleton Blueprint**:\n```kotlin\n$code\n```", "CODE", payload = code)
        }
        if (lower.contains("python binary search") || lower.contains("binary search")) {
            val code = """
                def binary_search(arr, target):
                    left, right = 0, len(arr) - 1
                    while left <= right:
                        mid = (left + right) // 2
                        if arr[mid] == target:
                            return mid
                        elif arr[mid] < target:
                            left = mid + 1
                        else:
                            right = mid - 1
                    return -1
            """.trimIndent()
            return JarvisResponse("💻 **Python Binary Search (O(log n))**:\n```python\n$code\n```", "CODE", payload = code)
        }
        return null
    }

    private fun tryStarkLoreAndProtocols(lower: String): JarvisResponse? {
        if (lower.contains("clean slate")) {
            return JarvisResponse("🛡️ **PROTOCOL CLEAN SLATE INITIATED**\nAll armor systems cycled and recalibrated, sir.", "PROTOCOL")
        }
        if (lower.contains("house party")) {
            return JarvisResponse("🚀 **HOUSE PARTY PROTOCOL ENGAGED**\nDeploying all auxiliary sub-routines. Mark XVII Heartbreaker & Silver Centurion online.", "PROTOCOL")
        }
        if (lower.contains("hulkbuster") || lower.contains("veronica")) {
            return JarvisResponse("🦾 **VERONICA / MARK XLIV HULKBUSTER**\nHeavy combat exo-frame in orbital deployment status. Core charged to 100%.", "PROTOCOL")
        }
        return null
    }

    private fun tryScienceEncyclopedia(lower: String): JarvisResponse? {
        if (lower.contains("speed of light")) {
            return JarvisResponse("🌌 **Speed of Light in Vacuum (c)**:\n**299,792,458 meters per second** (~300,000 km/s).")
        }
        if (lower.contains("planck constant")) {
            return JarvisResponse("⚛️ **Planck Constant (h)**:\n**6.62607015 × 10⁻³⁴ Joule-seconds**.")
        }
        if (lower.contains("mass of earth")) {
            return JarvisResponse("🌍 **Mass of Planet Earth**:\n**5.972 × 10²⁴ kilograms** (~5.97 sextillion metric tons).")
        }
        return null
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun generateSecurePassword(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+"
        val random = java.security.SecureRandom()
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }
}

private class SimpleMathParser(private val str: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        ch = if (++pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
        return x
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            when {
                eat('+'.code) -> x += parseTerm()
                eat('-'.code) -> x -= parseTerm()
                else -> return x
            }
        }
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            when {
                eat('*'.code) -> x *= parseFactor()
                eat('/'.code) -> x /= parseFactor()
                eat('%'.code) -> x %= parseFactor()
                else -> return x
            }
        }
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
            while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
            x = str.substring(startPos, pos).toDouble()
        } else {
            throw RuntimeException("Unexpected: " + ch.toChar())
        }

        if (eat('^'.code)) x = x.pow(parseFactor())
        return x
    }
}
