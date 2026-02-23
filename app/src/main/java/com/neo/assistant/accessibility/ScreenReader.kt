package com.neo.assistant.accessibility

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ScreenReader — smart screen reading with per-app intelligence.
 *
 * Reads the current screen by traversing the UI tree, extracting meaningful text,
 * and formatting it for TTS output. Includes app-specific reading formats.
 */
@Singleton
class ScreenReader @Inject constructor(
    private val nodeTraverser: NodeTraverser
) {
    companion object {
        private const val TAG = "ScreenReader"
    }

    /**
     * Read the entire screen — returns text suitable for TTS.
     */
    fun readScreen(root: AccessibilityNodeInfo?, foregroundApp: String = ""): String {
        if (root == null) return "Screen padh nahi paya"

        // Try app-specific reading first
        val appReading = readAppSpecific(root, foregroundApp)
        if (appReading.isNotBlank()) return appReading

        // Fall back to generic reading
        return readGeneric(root)
    }

    /**
     * List all clickable elements with numbers.
     */
    fun listClickables(root: AccessibilityNodeInfo?): String {
        if (root == null) return "Koi button nahi mila"

        val clickables = nodeTraverser.getClickables(root)
        if (clickables.isEmpty()) return "Koi clickable element nahi hai"

        val sb = StringBuilder("${clickables.size} buttons hain:\n")
        clickables.forEachIndexed { index, node ->
            val label = node.text.ifBlank { node.contentDescription }.ifBlank { "Button" }
            sb.append("${index + 1}. $label\n")
        }
        return sb.toString().trim()
    }

    /**
     * Generic screen reading — collects all meaningful text.
     */
    private fun readGeneric(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        if (nodes.isEmpty()) return "Screen khali hai"

        val texts = mutableListOf<String>()
        val seen = mutableSetOf<String>()

        for (node in nodes) {
            val text = node.text.ifBlank { node.contentDescription }
            if (text.isBlank()) continue
            if (text.length < 2) continue

            // Skip duplicates
            val normalized = text.lowercase().trim()
            if (normalized in seen) continue
            seen.add(normalized)

            // Add type hints
            val hint = when {
                node.isEditable -> "Field: $text"
                node.isCheckable -> "${text} (${if (node.isChecked) "ON" else "OFF"})"
                node.isClickable && node.text.isBlank() -> "Button: ${node.contentDescription}"
                else -> text
            }
            texts.add(hint)
        }

        return if (texts.isEmpty()) "Screen par kuch readable nahi hai"
        else texts.joinToString(". ")
    }

    /**
     * App-specific reading — returns formatted text for known apps.
     */
    private fun readAppSpecific(root: AccessibilityNodeInfo, packageName: String): String {
        return when {
            packageName.contains("whatsapp") -> readWhatsApp(root)
            packageName.contains("instagram") -> readInstagram(root)
            packageName.contains("youtube") -> readYouTube(root)
            packageName.contains("chrome") -> readChrome(root)
            packageName.contains("messaging") || packageName.contains("sms") -> readMessages(root)
            packageName.contains("dialer") || packageName.contains("telecom") -> readDialer(root)
            else -> ""
        }
    }

    private fun readWhatsApp(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        val texts = mutableListOf<String>()

        // Look for chat messages
        val messages = nodes.filter {
            it.className.contains("TextView") && it.text.isNotBlank() && it.text.length > 1
        }

        if (messages.isEmpty()) return ""

        // Check if chat list or conversation
        val hasInput = nodes.any { it.isEditable }
        if (hasInput) {
            // Inside a conversation
            val lastMessages = messages.takeLast(5)
            texts.add("WhatsApp chat:")
            lastMessages.forEach { texts.add(it.text) }
        } else {
            // Chat list
            texts.add("WhatsApp chats:")
            messages.take(8).forEach { texts.add(it.text) }
        }
        return texts.joinToString(". ")
    }

    private fun readInstagram(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        val texts = mutableListOf<String>()

        val likes = nodes.firstOrNull { it.contentDescription.contains("like", ignoreCase = true) }
        val caption = nodes.filter { it.className.contains("TextView") && it.text.length > 10 }

        if (likes != null) texts.add(likes.contentDescription)
        caption.take(3).forEach { texts.add(it.text) }

        return if (texts.isNotEmpty()) "Instagram: ${texts.joinToString(". ")}" else ""
    }

    private fun readYouTube(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        val title = nodes.firstOrNull {
            it.viewId.contains("title") || (it.className.contains("TextView") && it.text.length > 15)
        }
        val channel = nodes.firstOrNull {
            it.viewId.contains("channel") || it.viewId.contains("owner")
        }
        val views = nodes.firstOrNull {
            it.text.contains("views", ignoreCase = true) || it.text.contains("watching", ignoreCase = true)
        }

        val parts = mutableListOf<String>()
        if (title != null) parts.add("Video: ${title.text}")
        if (channel != null) parts.add("Channel: ${channel.text}")
        if (views != null) parts.add(views.text)

        return if (parts.isNotEmpty()) "YouTube: ${parts.joinToString(". ")}" else ""
    }

    private fun readChrome(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        val urlBar = nodes.firstOrNull { it.viewId.contains("url_bar") || it.isEditable }
        val pageText = nodes.filter {
            it.className.contains("TextView") && it.text.length > 20
        }

        val parts = mutableListOf<String>()
        if (urlBar != null) parts.add("Page: ${urlBar.text}")
        pageText.take(5).forEach { parts.add(it.text) }

        return if (parts.isNotEmpty()) "Chrome: ${parts.joinToString(". ")}" else ""
    }

    private fun readMessages(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        val messages = nodes.filter {
            it.className.contains("TextView") && it.text.isNotBlank() && it.text.length > 2
        }
        return if (messages.isNotEmpty()) {
            "Messages: ${messages.takeLast(5).joinToString(". ") { it.text }}"
        } else ""
    }

    private fun readDialer(root: AccessibilityNodeInfo): String {
        val nodes = nodeTraverser.traverse(root)
        val callInfo = nodes.filter { it.text.isNotBlank() }.take(5)
        return if (callInfo.isNotEmpty()) {
            "Phone: ${callInfo.joinToString(". ") { it.text }}"
        } else ""
    }
}
