package com.neo.assistant.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent

/**
 * NeoAccessibilityService — the core accessibility engine.
 *
 * Tracks the current foreground app, receives all UI events,
 * and bridges with AccessibilityBridge for action execution.
 *
 * Must be enabled manually by the user in Settings → Accessibility.
 */
class NeoAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "NeoA11y"
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        AccessibilityBridge.accessibilityService = this
        Log.i(TAG, "NeoAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        when (event.eventType) {
            // Track foreground app changes
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                event.packageName?.toString()?.let { pkg ->
                    if (pkg != AccessibilityBridge.currentPackageName) {
                        AccessibilityBridge.currentPackageName = pkg
                        AccessibilityBridge.currentActivityName =
                            event.className?.toString() ?: ""
                    }
                }
            }

            // Track content changes on screen
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                // Lightweight — only update package name
                event.packageName?.toString()?.let { pkg ->
                    AccessibilityBridge.currentPackageName = pkg
                }
            }

            // Notification events
            AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED -> {
                event.text?.joinToString(" ")?.let { text ->
                    AccessibilityBridge.lastNotificationText = text
                    AccessibilityBridge.lastNotificationApp =
                        event.packageName?.toString() ?: ""
                }
            }
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "NeoAccessibilityService interrupted")
    }

    override fun onDestroy() {
        AccessibilityBridge.onServiceDisconnected()
        Log.i(TAG, "NeoAccessibilityService destroyed")
        super.onDestroy()
    }
}
