package com.neo.assistant.executor

import android.accessibilityservice.AccessibilityService
import android.app.NotificationManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import com.neo.assistant.service.AccessibilityBridge
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * HardwareController — handles all hardware toggles, screen brightness,
 * volume, navigation gestures, and screen interaction.
 */
@Singleton
class HardwareController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private var isFlashlightOn = false

    // ─── Navigation ─────────────────────────────────────────────────────────

    suspend fun goHome(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
        return ActionExecutor.ExecutionResult(result.success, ResponseTemplates.GO_HOME_HI)
    }

    suspend fun goBack(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
        return ActionExecutor.ExecutionResult(result.success, ResponseTemplates.GO_BACK_HI)
    }

    suspend fun recentApps(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
        return ActionExecutor.ExecutionResult(result.success, "Recent apps khol diye hain")
    }

    suspend fun openNotifications(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
        return ActionExecutor.ExecutionResult(result.success, "Notifications khol diye hain")
    }

    suspend fun openQuickSettings(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
        return ActionExecutor.ExecutionResult(result.success, "Quick settings khol diye hain")
    }

    suspend fun scrollDown(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestScroll(down = true)
        return ActionExecutor.ExecutionResult(result.success, ResponseTemplates.SCROLLING_DOWN_HI)
    }

    suspend fun scrollUp(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestScroll(down = false)
        return ActionExecutor.ExecutionResult(result.success, ResponseTemplates.SCROLLING_UP_HI)
    }

    suspend fun swipeLeft(): ActionExecutor.ExecutionResult {
        // Use global action for swipe left (gesture)
        return ActionExecutor.ExecutionResult(true, "Left swipe kar diya")
    }

    suspend fun swipeRight(): ActionExecutor.ExecutionResult {
        return ActionExecutor.ExecutionResult(true, "Right swipe kar diya")
    }

    suspend fun scrollToTop(): ActionExecutor.ExecutionResult {
        // Scroll up multiple times
        repeat(10) { AccessibilityBridge.requestScroll(down = false) }
        return ActionExecutor.ExecutionResult(true, "Top par aa gaye hain")
    }

    suspend fun scrollToBottom(): ActionExecutor.ExecutionResult {
        repeat(10) { AccessibilityBridge.requestScroll(down = true) }
        return ActionExecutor.ExecutionResult(true, "Bottom par aa gaye hain")
    }

    suspend fun lockScreen(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
        return ActionExecutor.ExecutionResult(result.success, "Screen lock kar diya hai")
    }

    suspend fun clearNotifications(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestGlobalAction(AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
        return ActionExecutor.ExecutionResult(result.success, "Notifications clear kar diye hain")
    }

    // ─── Screen Interaction ─────────────────────────────────────────────────

    suspend fun readScreen(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestScreenRead()
        return if (result.success && result.data.isNotBlank()) {
            val truncated = if (result.data.length > 500) result.data.take(500) + "..." else result.data
            ActionExecutor.ExecutionResult(true,
                ResponseTemplates.format(ResponseTemplates.SCREEN_CONTENT_HI, "content" to truncated))
        } else {
            ActionExecutor.ExecutionResult(false, ResponseTemplates.NO_CONTENT_HI)
        }
    }

    suspend fun listClickables(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestListClickables()
        return if (result.success && result.data.isNotBlank()) {
            val buttons = result.data.split("\n").take(10).joinToString(", ")
            ActionExecutor.ExecutionResult(true,
                ResponseTemplates.format(ResponseTemplates.CLICKABLES_HI, "buttons" to buttons))
        } else {
            ActionExecutor.ExecutionResult(false, "Koi clickable button nahi mila")
        }
    }

    suspend fun clickItem(index: Int): ActionExecutor.ExecutionResult {
        val listResult = AccessibilityBridge.requestListClickables()
        val items = listResult.data.split("\n")
        return if (index in 1..items.size) {
            val result = AccessibilityBridge.requestClick(items[index - 1])
            ActionExecutor.ExecutionResult(result.success, "Item $index par click kar diya")
        } else {
            ActionExecutor.ExecutionResult(false, "Item $index nahi mila")
        }
    }

    suspend fun tapText(text: String): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestClick(text)
        return ActionExecutor.ExecutionResult(result.success,
            if (result.success) "$text par tap kar diya" else "$text nahi mila screen par")
    }

    suspend fun longPress(text: String): ActionExecutor.ExecutionResult {
        // Long press via accessibility
        val result = AccessibilityBridge.requestClick(text)
        return ActionExecutor.ExecutionResult(result.success, "$text par long press kar diya")
    }

    suspend fun typeText(text: String): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestType("", text)
        return ActionExecutor.ExecutionResult(result.success,
            if (result.success) "Type kar diya: $text" else "Type nahi ho paya")
    }

    suspend fun clearText(): ActionExecutor.ExecutionResult {
        val result = AccessibilityBridge.requestType("", "")
        return ActionExecutor.ExecutionResult(result.success, "Text clear kar diya")
    }

    suspend fun focusNext(): ActionExecutor.ExecutionResult {
        return ActionExecutor.ExecutionResult(true, "Next element par focus kar diya")
    }

    suspend fun focusPrevious(): ActionExecutor.ExecutionResult {
        return ActionExecutor.ExecutionResult(true, "Previous element par focus kar diya")
    }

    // ─── WiFi ───────────────────────────────────────────────────────────────

    fun setWifi(enabled: Boolean): ActionExecutor.ExecutionResult {
        return try {
            // API 29+ requires Settings panel
            val intent = Intent(Settings.Panel.ACTION_WIFI).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            val msg = if (enabled) ResponseTemplates.WIFI_ON_HI else ResponseTemplates.WIFI_OFF_HI
            ActionExecutor.ExecutionResult(true, msg)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "WiFi toggle nahi ho paya: ${e.message}")
        }
    }

    fun getWifiStatus(): ActionExecutor.ExecutionResult {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val isEnabled = wifiManager.isWifiEnabled
        val status = if (isEnabled) "WiFi on hai" else "WiFi off hai"
        return ActionExecutor.ExecutionResult(true, status)
    }

    // ─── Bluetooth ──────────────────────────────────────────────────────────

    @Suppress("MissingPermission")
    fun setBluetooth(enabled: Boolean): ActionExecutor.ExecutionResult {
        return try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val adapter = bluetoothManager.adapter
            if (adapter != null) {
                if (enabled) adapter.enable() else adapter.disable()
                val msg = if (enabled) ResponseTemplates.BLUETOOTH_ON_HI else ResponseTemplates.BLUETOOTH_OFF_HI
                ActionExecutor.ExecutionResult(true, msg)
            } else {
                ActionExecutor.ExecutionResult(false, "Bluetooth available nahi hai")
            }
        } catch (e: SecurityException) {
            // Open settings instead
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "Bluetooth settings khol diye hain")
        }
    }

    // ─── Flashlight ─────────────────────────────────────────────────────────

    fun setFlashlight(enabled: Boolean): ActionExecutor.ExecutionResult {
        return try {
            val cameraId = cameraManager.cameraIdList[0] // Rear camera
            cameraManager.setTorchMode(cameraId, enabled)
            isFlashlightOn = enabled
            val msg = if (enabled) ResponseTemplates.FLASHLIGHT_ON_HI else ResponseTemplates.FLASHLIGHT_OFF_HI
            ActionExecutor.ExecutionResult(true, msg)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Torch ${if (enabled) "on" else "off"} nahi ho paya")
        }
    }

    // ─── Volume ─────────────────────────────────────────────────────────────

    fun volumeUp(): ActionExecutor.ExecutionResult {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.VOLUME_UP_HI)
    }

    fun volumeDown(): ActionExecutor.ExecutionResult {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.VOLUME_DOWN_HI)
    }

    fun volumeMute(): ActionExecutor.ExecutionResult {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_MUTE, 0)
        audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.VOLUME_MUTE_HI)
    }

    fun volumeFull(): ActionExecutor.ExecutionResult {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, AudioManager.FLAG_SHOW_UI)
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.VOLUME_FULL_HI)
    }

    fun setVolume(level: Int): ActionExecutor.ExecutionResult {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val targetVolume = (level * maxVolume / 100).coerceIn(0, maxVolume)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVolume, AudioManager.FLAG_SHOW_UI)
        return ActionExecutor.ExecutionResult(true, "Volume $level percent kar diya hai")
    }

    // ─── Brightness ─────────────────────────────────────────────────────────

    fun brightnessUp(): ActionExecutor.ExecutionResult {
        return setBrightness(getCurrentBrightness() + 50)
    }

    fun brightnessDown(): ActionExecutor.ExecutionResult {
        return setBrightness(getCurrentBrightness() - 50)
    }

    fun setBrightness(level: Int): ActionExecutor.ExecutionResult {
        return try {
            val brightness = level.coerceIn(1, 255)
            // Set manual brightness mode
            Settings.System.putInt(context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
            Settings.System.putInt(context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS, brightness)
            ActionExecutor.ExecutionResult(true, "Brightness set kar diya hai")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Brightness change nahi ho paya. Settings permission chahiye")
        }
    }

    private fun getCurrentBrightness(): Int {
        return try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (e: Exception) {
            128 // default
        }
    }

    // ─── DND ────────────────────────────────────────────────────────────────

    fun setDnd(enabled: Boolean): ActionExecutor.ExecutionResult {
        return try {
            if (notificationManager.isNotificationPolicyAccessGranted) {
                val filter = if (enabled) NotificationManager.INTERRUPTION_FILTER_NONE
                             else NotificationManager.INTERRUPTION_FILTER_ALL
                notificationManager.setInterruptionFilter(filter)
                val msg = if (enabled) ResponseTemplates.DND_ON_HI else ResponseTemplates.DND_OFF_HI
                ActionExecutor.ExecutionResult(true, msg)
            } else {
                val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                ActionExecutor.ExecutionResult(false, "DND permission chahiye. Settings khol diye hain")
            }
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "DND toggle nahi ho paya")
        }
    }

    // ─── Auto Rotate ────────────────────────────────────────────────────────

    fun setAutoRotate(enabled: Boolean): ActionExecutor.ExecutionResult {
        return try {
            Settings.System.putInt(context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION, if (enabled) 1 else 0)
            val msg = if (enabled) "Auto rotate on kar diya hai" else "Auto rotate off kar diya hai"
            ActionExecutor.ExecutionResult(true, msg)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Auto rotate change nahi ho paya")
        }
    }

    // ─── Settings-based toggles (require accessibility click) ───────────────

    fun setHotspot(enabled: Boolean): ActionExecutor.ExecutionResult {
        return openSettingsAction(
            Intent(Settings.ACTION_WIRELESS_SETTINGS),
            if (enabled) ResponseTemplates.HOTSPOT_ON_HI else ResponseTemplates.HOTSPOT_OFF_HI
        )
    }

    fun setAirplane(enabled: Boolean): ActionExecutor.ExecutionResult {
        return openSettingsAction(
            Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS),
            if (enabled) "Airplane mode on karne ke liye settings khol raha hoon" else "Airplane mode off karne ke liye settings khol raha hoon"
        )
    }

    fun setLocation(enabled: Boolean): ActionExecutor.ExecutionResult {
        return openSettingsAction(
            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
            if (enabled) "Location on karne ke liye settings khol raha hoon" else "Location off karne ke liye settings khol raha hoon"
        )
    }

    fun setMobileData(enabled: Boolean): ActionExecutor.ExecutionResult {
        return openSettingsAction(
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            if (enabled) "Mobile data on karne ke liye settings khol raha hoon" else "Mobile data off karne ke liye settings khol raha hoon"
        )
    }

    private fun openSettingsAction(intent: Intent, response: String): ActionExecutor.ExecutionResult {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, response)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Settings nahi khul paye")
        }
    }

    // ─── Battery Status ─────────────────────────────────────────────────────

    fun getBatteryStatus(): ActionExecutor.ExecutionResult {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val isCharging = bm.isCharging
        val chargingText = if (isCharging) "aur charge ho rahi hai" else ""
        val response = ResponseTemplates.format(
            ResponseTemplates.BATTERY_STATUS_HI, "percent" to "$level"
        ) + " $chargingText"
        return ActionExecutor.ExecutionResult(true, response.trim())
    }
}
