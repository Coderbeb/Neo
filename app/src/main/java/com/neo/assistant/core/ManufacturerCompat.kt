package com.neo.assistant.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ManufacturerCompat — handles manufacturer-specific quirks.
 *
 * Many Chinese OEMs (Xiaomi, Oppo, Vivo, OnePlus, Realme, Huawei, Samsung)
 * aggressively kill background services. This manager:
 *
 * 1. Detects manufacturer
 * 2. Opens the correct autostart/battery settings page
 * 3. Requests battery optimization exemption
 * 4. Provides manufacturer-specific guidance via TTS
 */
@Singleton
class ManufacturerCompat @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "ManufacturerCompat"
    }

    private val manufacturer = Build.MANUFACTURER.lowercase()
    private val brand = Build.BRAND.lowercase()

    /**
     * Get manufacturer-specific autostart intent if applicable.
     */
    fun getAutoStartIntent(): Intent? {
        val intents = when {
            manufacturer.contains("xiaomi") || brand.contains("xiaomi") -> listOf(
                Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
                Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT)
            )
            manufacturer.contains("oppo") || brand.contains("oppo") -> listOf(
                Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")),
                Intent().setComponent(ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"))
            )
            manufacturer.contains("vivo") || brand.contains("vivo") -> listOf(
                Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
                Intent().setComponent(ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"))
            )
            manufacturer.contains("huawei") || brand.contains("huawei") || brand.contains("honor") -> listOf(
                Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
                Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"))
            )
            manufacturer.contains("samsung") || brand.contains("samsung") -> listOf(
                Intent().setComponent(ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")),
                Intent().setComponent(ComponentName("com.samsung.android.sm", "com.samsung.android.sm.ui.battery.BatteryActivity"))
            )
            manufacturer.contains("oneplus") || brand.contains("oneplus") -> listOf(
                Intent().setComponent(ComponentName("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"))
            )
            manufacturer.contains("realme") || brand.contains("realme") -> listOf(
                Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"))
            )
            manufacturer.contains("asus") -> listOf(
                Intent().setComponent(ComponentName("com.asus.mobilemanager", "com.asus.mobilemanager.autostart.AutoStartActivity"))
            )
            manufacturer.contains("letv") || manufacturer.contains("leeco") -> listOf(
                Intent().setComponent(ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity"))
            )
            else -> null
        }

        // Return first resolvable intent
        return intents?.firstOrNull { intent ->
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
        }
    }

    /**
     * Open autostart settings if available.
     * Returns true if opened successfully.
     */
    fun openAutoStartSettings(): Boolean {
        val intent = getAutoStartIntent()
        return if (intent != null) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                Log.i(TAG, "Opened autostart settings for $manufacturer")
                true
            } catch (e: Exception) {
                Log.w(TAG, "Failed to open autostart: ${e.message}")
                false
            }
        } else {
            Log.i(TAG, "No autostart settings needed for $manufacturer")
            false
        }
    }

    /**
     * Request battery optimization exemption (all manufacturers).
     */
    fun requestBatteryExemption(): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(context.packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                Log.i(TAG, "Requested battery exemption")
                true
            } else {
                Log.i(TAG, "Already exempted from battery optimization")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Battery exemption request failed: ${e.message}")
            false
        }
    }

    /**
     * Check if battery optimization exemption is granted.
     */
    fun isBatteryExempted(): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Get manufacturer-specific guidance for TTS.
     */
    fun getSetupGuidance(): String {
        return when {
            manufacturer.contains("xiaomi") ->
                "Xiaomi phone hai. Settings, Apps, Manage apps mein jaake Neo ko Autostart on karein aur Battery saver mein 'No restrictions' set karein."
            manufacturer.contains("samsung") ->
                "Samsung phone hai. Settings, Battery mein jaake Neo ko 'Unrestricted' set karein taaki background mein chalta rahe."
            manufacturer.contains("oppo") || manufacturer.contains("realme") ->
                "Phone mein jaake Settings, Battery, Background App Management mein Neo ko allow karein."
            manufacturer.contains("vivo") ->
                "Vivo phone hai. i Manager mein jaake Neo ka Autostart on karein aur background mein allow karein."
            manufacturer.contains("huawei") || brand.contains("honor") ->
                "Huawei phone hai. Phone Manager mein jaake Neo ko Protected Apps mein add karein."
            manufacturer.contains("oneplus") ->
                "OnePlus hai. Settings, Battery Optimization mein Neo ko 'Don't Optimize' rakho."
            else ->
                "Settings mein jaake Battery Optimization mein Neo ko 'Don't Optimize' set karo taaki background mein chalta rahe."
        }
    }

    /**
     * Does this manufacturer need special autostart handling?
     */
    fun needsAutoStart(): Boolean = getAutoStartIntent() != null

    /**
     * Get device info string for diagnostics.
     */
    fun getDeviceInfo(): String {
        return "Manufacturer: ${Build.MANUFACTURER}, Brand: ${Build.BRAND}, " +
               "Model: ${Build.MODEL}, SDK: ${Build.VERSION.SDK_INT}, " +
               "Battery Exempted: ${isBatteryExempted()}"
    }
}
