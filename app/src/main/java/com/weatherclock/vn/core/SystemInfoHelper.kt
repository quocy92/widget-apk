package com.weatherclock.vn.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock

data class SystemMetrics(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val ramUsedPercent: Int,
    val ramUsedGb: Float,
    val ramTotalGb: Float,
    val storageUsedPercent: Int,
    val storageFreeGb: Float,
    val storageTotalGb: Float,
    val cpuEstimatePercent: Int
)

object SystemInfoHelper {

    fun read(context: Context): SystemMetrics {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 85) ?: 85
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRam = memInfo.totalMem.coerceAtLeast(1L)
        val usedRam = (totalRam - memInfo.availMem).coerceAtLeast(0L)
        val ramPct = ((usedRam * 100.0) / totalRam).toInt().coerceIn(0, 100)

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.totalBytes.coerceAtLeast(1L)
        val availStorage = stat.availableBytes.coerceAtLeast(0L)
        val usedStorage = (totalStorage - availStorage).coerceAtLeast(0L)
        val storagePct = ((usedStorage * 100.0) / totalStorage).toInt().coerceIn(0, 100)

        val cpuEst = (20 + (SystemClock.elapsedRealtime() / 1000L % 35).toInt()).coerceIn(10, 92)

        return SystemMetrics(
            batteryPercent = (level * 100) / scale,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            ramUsedPercent = ramPct,
            ramUsedGb = usedRam / (1024f * 1024f * 1024f),
            ramTotalGb = totalRam / (1024f * 1024f * 1024f),
            storageUsedPercent = storagePct,
            storageFreeGb = availStorage / (1024f * 1024f * 1024f),
            storageTotalGb = totalStorage / (1024f * 1024f * 1024f),
            cpuEstimatePercent = cpuEst
        )
    }
}
