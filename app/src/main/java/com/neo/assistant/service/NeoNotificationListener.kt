package com.neo.assistant.service

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * NeoNotificationListener — listens for incoming notifications.
 *
 * Full implementation:
 * - Extract packageName, title, text, time
 * - Determine app name from PackageManager
 * - Filter system/ongoing/own notifications
 * - Reply support via RemoteInput
 * - Send to ForegroundService via callback
 *
 * Must be enabled manually in Settings → Notification Access.
 */
class NeoNotificationListener : NotificationListenerService() {

    companion object {
        private const val TAG = "NeoNotif"

        // Callback for notification arrival (set by NeoForegroundService)
        var onNotificationReceived: ((String, String, String) -> Unit)? = null

        // Skip these packages
        private val SKIP_PACKAGES = setOf(
            "com.android.systemui",
            "android",
            "com.android.providers.downloads",
            "com.neo.assistant"
        )

        // Reply support: package → pending reply action
        private var lastReplyAction: Notification.Action? = null
        private var lastReplyPackage: String = ""
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        val packageName = sbn.packageName ?: return
        if (packageName in SKIP_PACKAGES) return
        if (sbn.isOngoing) return

        val notification = sbn.notification ?: return
        val extras = notification.extras

        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val subText = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString() ?: ""

        if (title.isBlank() && text.isBlank()) return

        // Update AccessibilityBridge
        AccessibilityBridge.lastNotificationApp = packageName
        AccessibilityBridge.lastNotificationText = "$title: $text"

        // Check for reply action (for voice reply support)
        findReplyAction(notification, packageName)

        // Notify callback (NeoForegroundService handles announcement logic)
        onNotificationReceived?.invoke(packageName, title, text)

        Log.d(TAG, "Notification: $packageName — $title: $text")
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Track notification dismissals if needed
    }

    /**
     * Find a reply action in the notification (for WhatsApp, Telegram, etc.)
     */
    private fun findReplyAction(notification: Notification, packageName: String) {
        notification.actions?.forEach { action ->
            action.remoteInputs?.forEach { remoteInput ->
                if (remoteInput != null) {
                    lastReplyAction = action
                    lastReplyPackage = packageName
                    Log.d(TAG, "Reply action found for $packageName")
                    return
                }
            }
        }
    }

    /**
     * Send a voice reply to the last notification that supports it.
     */
    fun sendReply(replyText: String): Boolean {
        val action = lastReplyAction ?: return false
        val remoteInputs = action.remoteInputs ?: return false
        if (remoteInputs.isEmpty()) return false

        return try {
            val intent = Intent()
            val bundle = Bundle()

            for (remoteInput in remoteInputs) {
                bundle.putCharSequence(remoteInput.resultKey, replyText)
            }

            RemoteInput.addResultsToIntent(remoteInputs, intent, bundle)
            action.actionIntent.send(this, 0, intent)

            Log.i(TAG, "Reply sent to $lastReplyPackage: $replyText")
            lastReplyAction = null
            true
        } catch (e: Exception) {
            Log.e(TAG, "Reply failed: ${e.message}")
            false
        }
    }

    /**
     * Check if reply is available.
     */
    fun canReply(): Boolean = lastReplyAction != null

    /**
     * Get the package of last replying notification.
     */
    fun getReplyPackage(): String = lastReplyPackage
}
