package com.neo.assistant.utils

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Centralized permission utility. Defines all permissions needed by Neo
 * and provides methods to check and request them.
 */
object Permissions {

    // ─── Runtime Permissions (need user dialog) ─────────────────────────────
    val RUNTIME_BATCH_1_CORE = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ANSWER_PHONE_CALLS
    )

    val RUNTIME_BATCH_2_SMS_LOCATION = arrayOf(
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.READ_CALL_LOG
    )

    val RUNTIME_BATCH_3_MEDIA = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.CAMERA
        )
    } else {
        @Suppress("DEPRECATION")
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
        )
    }

    val RUNTIME_BATCH_4_CONNECTIVITY = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        emptyArray()
    }

    /**
     * Returns all runtime permissions as a single flat array.
     */
    fun getAllRuntimePermissions(): Array<String> {
        return RUNTIME_BATCH_1_CORE +
                RUNTIME_BATCH_2_SMS_LOCATION +
                RUNTIME_BATCH_3_MEDIA +
                RUNTIME_BATCH_4_CONNECTIVITY
    }

    /**
     * Returns the current batch that hasn't been fully granted yet.
     * Returns null if all batches are granted.
     */
    fun getNextPermissionBatch(context: Context): Array<String>? {
        val batches = listOf(
            RUNTIME_BATCH_1_CORE,
            RUNTIME_BATCH_2_SMS_LOCATION,
            RUNTIME_BATCH_3_MEDIA,
            RUNTIME_BATCH_4_CONNECTIVITY
        )

        for (batch in batches) {
            if (batch.isEmpty()) continue
            if (!areAllGranted(context, batch)) return batch
        }
        return null // All granted
    }

    /**
     * Checks if all permissions in an array are granted.
     */
    fun areAllGranted(context: Context, permissions: Array<String>): Boolean {
        return permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Counts total granted vs total needed.
     */
    fun getGrantedCount(context: Context): Pair<Int, Int> {
        val all = getAllRuntimePermissions()
        val granted = all.count {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        return Pair(granted, all.size)
    }

    // ─── Special Permissions (requires Settings navigation) ─────────────────

    /**
     * Opens Accessibility Settings for enabling NeoAccessibilityService.
     */
    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Opens Notification Listener Settings.
     */
    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Opens Write Settings permission screen.
     */
    fun openWriteSettings(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
        intent.data = Uri.parse("package:${context.packageName}")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Opens Overlay/Draw Over Other Apps permission screen.
     */
    fun openOverlaySettings(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
        intent.data = Uri.parse("package:${context.packageName}")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Opens DND access settings.
     */
    fun openDndSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Requests battery optimization exemption.
     */
    fun requestBatteryOptimizationExemption(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = Uri.parse("package:${context.packageName}")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    // ─── Special Permission Checks ──────────────────────────────────────────

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val service = "${context.packageName}/com.neo.assistant.service.NeoAccessibilityService"
        val settingValue = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return settingValue.contains(service, ignoreCase = true)
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val settingValue = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return settingValue.contains(context.packageName, ignoreCase = true)
    }

    fun canWriteSettings(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.System.canWrite(context)
        } else true
    }

    fun canDrawOverlays(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else true
    }
}
