package com.neo.assistant.service

import android.app.Notification
import android.service.notification.StatusBarNotification
import android.util.Log
import com.neo.assistant.voice.TTSManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * NotificationHandler — processes and announces incoming notifications.
 *
 * - Filters out system/ongoing notifications
 * - Formats notification text for TTS
 * - App-specific formatting (WhatsApp, Instagram, etc.)
 * - Respects Neo's state (only announce when Active)
 */
@Singleton
class NotificationHandler @Inject constructor() {

    companion object {
        private const val TAG = "NotifHandler"

        // Apps to skip — system notifications
        private val SKIP_PACKAGES = setOf(
            "com.android.systemui",
            "android",
            "com.android.providers.downloads",
            "com.neo.assistant" // Skip our own
        )

        // App display names
        private val APP_NAMES = mapOf(
            "com.whatsapp" to "WhatsApp",
            "com.whatsapp.w4b" to "WhatsApp Business",
            "org.telegram.messenger" to "Telegram",
            "com.instagram.android" to "Instagram",
            "com.facebook.katana" to "Facebook",
            "com.twitter.android" to "Twitter",
            "com.google.android.gm" to "Gmail",
            "com.google.android.apps.messaging" to "Messages",
            "com.snapchat.android" to "Snapchat",
            "com.application.zomato" to "Zomato",
            "in.swiggy.android" to "Swiggy",
            "com.rapido.passenger" to "Rapido",
            "com.ubercab" to "Uber",
            "com.flipkart.android" to "Flipkart",
            "com.amazon.mShop.android.shopping" to "Amazon"
        )
    }

    // Callback to announce notification
    var onNotification: ((String, String) -> Unit)? = null // (text, language)

    /**
     * Process an incoming notification.
     */
    fun processNotification(sbn: StatusBarNotification): NotificationInfo? {
        val pkg = sbn.packageName

        // Skip system/own notifications
        if (pkg in SKIP_PACKAGES) return null
        if (sbn.isOngoing) return null

        val notification = sbn.notification
        val extras = notification.extras

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString() ?: ""

        if (title.isBlank() && text.isBlank()) return null

        val appName = APP_NAMES[pkg] ?: getAppNameFromPackage(pkg)
        val formatted = formatNotification(pkg, appName, title, text, subText)

        Log.d(TAG, "Notification: $appName - $title: $text")

        return NotificationInfo(
            packageName = pkg,
            appName = appName,
            title = title,
            text = text,
            formatted = formatted,
            timestamp = sbn.postTime
        )
    }

    /**
     * Format notification for TTS announcement.
     */
    private fun formatNotification(
        pkg: String, appName: String,
        title: String, text: String, subText: String
    ): String {
        return when {
            // WhatsApp/Telegram: "sender ka message: text"
            pkg.contains("whatsapp") || pkg.contains("telegram") -> {
                if (text.isNotBlank()) "$title ka message: $text"
                else "$appName par notification: $title"
            }

            // Instagram: "user ne like/comment kiya"
            pkg.contains("instagram") -> {
                "$appName: $title. $text"
            }

            // Gmail: "sender se email: subject"
            pkg.contains("gmail") || pkg.contains("mail") -> {
                "$title se email: $text"
            }

            // Food delivery: "order update"
            pkg.contains("zomato") || pkg.contains("swiggy") -> {
                "$appName: $text"
            }

            // Ride apps: "driver detail / ride update"
            pkg.contains("uber") || pkg.contains("rapido") -> {
                "$appName: $text"
            }

            // Default format
            else -> {
                val parts = mutableListOf<String>()
                parts.add("$appName par notification")
                if (title.isNotBlank()) parts.add(title)
                if (text.isNotBlank()) parts.add(text)
                parts.joinToString(". ")
            }
        }
    }

    private fun getAppNameFromPackage(pkg: String): String {
        val parts = pkg.split(".")
        return parts.lastOrNull()?.replaceFirstChar { it.uppercase() } ?: "App"
    }

    data class NotificationInfo(
        val packageName: String,
        val appName: String,
        val title: String,
        val text: String,
        val formatted: String,
        val timestamp: Long
    )
}
