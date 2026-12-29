package com.example.launcher.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.example.launcher.model.DeviceTelemetryState

class DeviceTelemetry(private val context: Context) {

    private var torchCameraId: String? = findTorchCameraId()
    private var torchOn = false

    private fun findTorchCameraId(): String? {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
            cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) {
            null
        }
    }

    fun readTelemetry(brightnessPreview: Float): DeviceTelemetryState {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 86
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val (usedGb, totalGb) = readStorage()
        val (ramUsed, ramTotal) = readMemory()
        val volume = readMediaVolume()
        val isDefault = isDefaultLauncher()

        return DeviceTelemetryState(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            storageUsedGb = usedGb,
            storageTotalGb = totalGb,
            ramUsedGb = ramUsed,
            ramTotalGb = ramTotal,
            volumeFraction = volume,
            brightnessPreview = brightnessPreview,
            flashlightOn = torchOn,
            flashlightAvailable = torchCameraId != null,
            isDefaultHome = isDefault,
        )
    }

    private fun readStorage(): Pair<Float, Float> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.blockCountLong * stat.blockSizeLong
            val avail = stat.availableBlocksLong * stat.blockSizeLong
            val totalGb = (total / (1024f * 1024f * 1024f)).coerceAtLeast(1f)
            val usedGb = ((total - avail) / (1024f * 1024f * 1024f)).coerceIn(0f, totalGb)
            usedGb to totalGb
        } catch (_: Exception) {
            42f to 128f
        }
    }

    private fun readMemory(): Pair<Float, Float> {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return 3.6f to 8f
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val totalGb = (info.totalMem / (1024f * 1024f * 1024f)).coerceAtLeast(1f)
            val usedGb = ((info.totalMem - info.availMem) / (1024f * 1024f * 1024f)).coerceIn(0f, totalGb)
            usedGb to totalGb
        } catch (_: Exception) {
            3.6f to 8f
        }
    }

    private fun readMediaVolume(): Float {
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.6f
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            (cur.toFloat() / max).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0.6f
        }
    }

    fun setMediaVolume(fraction: Float): Float {
        val clamped = fraction.coerceIn(0f, 1f)
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return clamped
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (clamped * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            target.toFloat() / max
        } catch (_: Exception) {
            clamped
        }
    }

    fun toggleFlashlight(): Boolean {
        val id = torchCameraId ?: findTorchCameraId().also { torchCameraId = it }
        if (id == null) {
            torchOn = !torchOn
            return torchOn
        }
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val next = !torchOn
            cm.setTorchMode(id, next)
            torchOn = next
            next
        } catch (_: Exception) {
            torchOn = !torchOn
            torchOn
        }
    }

    fun isDefaultLauncher(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolveInfo?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }
}
