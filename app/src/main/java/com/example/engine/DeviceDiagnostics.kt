package com.example.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.text.DecimalFormat
import java.util.concurrent.TimeUnit

data class SystemTelemetry(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTemperature: Float, // Celsius
    val batteryVoltage: Float, // Volts
    val batteryHealth: String,
    val ramUsedMb: Long,
    val ramTotalMb: Long,
    val ramUsagePercent: Int,
    val storageUsedGb: Double,
    val storageTotalGb: Double,
    val storageUsagePercent: Int,
    val cpuCores: Int,
    val deviceModel: String,
    val manufacturer: String,
    val androidVersion: String,
    val uptimeFormatted: String,
    val securityPatch: String
)

object DeviceDiagnostics {

    fun getTelemetry(context: Context): SystemTelemetry {
        // Battery
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 50
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else 50

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        val tempRaw = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val batteryTemp = tempRaw / 10.0f

        val voltRaw = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val batteryVoltage = voltRaw / 1000.0f

        val healthRaw = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val batteryHealth = when (healthRaw) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Optimal"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Thermal Alert"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Critical"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            else -> "Nominal"
        }

        // RAM Info
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager?.getMemoryInfo(memInfo)
        val ramTotalMb = memInfo.totalMem / (1024 * 1024)
        val ramAvailMb = memInfo.availMem / (1024 * 1024)
        val ramUsedMb = ramTotalMb - ramAvailMb
        val ramPercent = if (ramTotalMb > 0) ((ramUsedMb * 100) / ramTotalMb).toInt() else 0

        // Storage Info
        val stat = StatFs(Environment.getDataDirectory().path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availBlocks = stat.availableBlocksLong
        val totalBytes = totalBlocks * blockSize
        val availBytes = availBlocks * blockSize
        val usedBytes = totalBytes - availBytes

        val bytesInGb = 1024.0 * 1024.0 * 1024.0
        val storageTotalGb = totalBytes / bytesInGb
        val storageUsedGb = usedBytes / bytesInGb
        val storagePercent = if (storageTotalGb > 0) ((storageUsedGb * 100) / storageTotalGb).toInt() else 0

        // Uptime
        val uptimeMillis = SystemClock.uptimeMillis()
        val hours = TimeUnit.MILLISECONDS.toHours(uptimeMillis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(uptimeMillis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(uptimeMillis) % 60
        val uptimeFormatted = String.format("%02dh %02dm %02ds", hours, minutes, seconds)

        val secPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH
        } else {
            "Standard"
        }

        return SystemTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            batteryTemperature = batteryTemp,
            batteryVoltage = batteryVoltage,
            batteryHealth = batteryHealth,
            ramUsedMb = ramUsedMb,
            ramTotalMb = ramTotalMb,
            ramUsagePercent = ramPercent,
            storageUsedGb = (storageUsedGb * 10).toInt() / 10.0,
            storageTotalGb = (storageTotalGb * 10).toInt() / 10.0,
            storageUsagePercent = storagePercent,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            deviceModel = Build.MODEL,
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            uptimeFormatted = uptimeFormatted,
            securityPatch = secPatch
        )
    }

    fun triggerHapticPulse(context: Context, intensity: Int = 1) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            vibrator?.let {
                if (it.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val effect = when (intensity) {
                            2 -> VibrationEffect.createWaveform(longArrayOf(0, 30, 40, 60), -1)
                            3 -> VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 100, 50, 150), -1)
                            else -> VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE)
                        }
                        it.vibrate(effect)
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(40)
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore if vibration unavailable
        }
    }
}
