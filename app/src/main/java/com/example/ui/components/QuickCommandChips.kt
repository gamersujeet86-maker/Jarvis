package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class QuickCommand(val label: String, val prompt: String)

val DefaultQuickCommands = listOf(
    QuickCommand("💻 Kotlin Coroutines Flow", "Write an advanced Kotlin Flow architecture example for asynchronous state management"),
    QuickCommand("🐍 Python FastAPI Backend", "Write a complete Python FastAPI backend with JWT authentication and Pydantic models"),
    QuickCommand("🦀 Rust Memory Safety", "Explain Rust ownership, borrowing, and write a thread-safe mutex example in Rust"),
    QuickCommand("⚡ Stark System Telemetry", "System status"),
    QuickCommand("🌐 Quantum Computing", "Explain the principles of quantum superposition and entanglement with real world applications"),
    QuickCommand("🧮 Math: (50*12)+sqrt(256)", "Calculate (50 * 12) + sqrt(256)"),
    QuickCommand("📐 100 km to miles", "Convert 100 km to miles"),
    QuickCommand("🔑 Generate Password", "Generate password 16"),
    QuickCommand("🔒 SHA256 Hash", "sha256 stark_industries_neural_core"),
    QuickCommand("🧠 Save WiFi Note", "Remember that Office WiFi is Quantum-4096"),
    QuickCommand("🛡️ Clean Slate Protocol", "Protocol Clean Slate"),
    QuickCommand("🚀 House Party Protocol", "House party protocol")
)

@Composable
fun QuickCommandChips(
    onCommandClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DefaultQuickCommands.forEachIndexed { index, cmd ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(JarvisSurfaceVariant)
                    .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(16.dp))
                    .clickable { onCommandClick(cmd.prompt) }
                    .testTag("quick_command_chip_$index")
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = cmd.label,
                    color = CyanBright,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
