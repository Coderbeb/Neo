package com.neo.assistant.accessibility

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import com.neo.assistant.utils.LevenshteinDistance
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ElementFinder — finds UI elements by multiple strategies.
 *
 * Priority order:
 * 1. By Resource ID (most reliable)
 * 2. By Content Description (accessibility label)
 * 3. By Text (visible text)
 * 4. By Class Type (Button, EditText, etc.)
 * 5. By Position index (numbered clickable list)
 * 6. Fuzzy text match (Levenshtein for typos/partial)
 */
@Singleton
class ElementFinder @Inject constructor(
    private val nodeTraverser: NodeTraverser
) {
    companion object {
        private const val TAG = "ElementFinder"
        private const val FUZZY_THRESHOLD = 0.65f
    }

    /**
     * Find element by resource ID.
     */
    fun findByResourceId(root: AccessibilityNodeInfo?, resourceId: String): NodeTraverser.UINode? {
        return nodeTraverser.traverse(root).firstOrNull {
            it.viewId.endsWith(resourceId) || it.viewId == resourceId
        }
    }

    /**
     * Find element by content description (exact or contains).
     */
    fun findByDescription(root: AccessibilityNodeInfo?, description: String): NodeTraverser.UINode? {
        val query = description.lowercase()
        return nodeTraverser.traverse(root).firstOrNull {
            it.contentDescription.lowercase().contains(query)
        }
    }

    /**
     * Find element by visible text (exact or contains).
     */
    fun findByText(root: AccessibilityNodeInfo?, text: String): NodeTraverser.UINode? {
        val query = text.lowercase()
        return nodeTraverser.traverse(root).firstOrNull {
            it.text.lowercase().contains(query)
        }
    }

    /**
     * Find element by class type (e.g., "Button", "EditText").
     */
    fun findByClassName(root: AccessibilityNodeInfo?, className: String): NodeTraverser.UINode? {
        return nodeTraverser.traverse(root).firstOrNull {
            it.className.contains(className, ignoreCase = true)
        }
    }

    /**
     * Find clickable element by 1-based index in clickable list.
     */
    fun findClickableByIndex(root: AccessibilityNodeInfo?, index: Int): NodeTraverser.UINode? {
        val clickables = nodeTraverser.getClickables(root)
        val adjustedIndex = index - 1 // Convert 1-based to 0-based
        return if (adjustedIndex in clickables.indices) clickables[adjustedIndex] else null
    }

    /**
     * Find element by fuzzy text match (Levenshtein distance).
     */
    fun findByFuzzyText(root: AccessibilityNodeInfo?, query: String): NodeTraverser.UINode? {
        val q = query.lowercase()
        var bestNode: NodeTraverser.UINode? = null
        var bestSim = 0f

        for (node in nodeTraverser.traverse(root)) {
            val nodeText = (node.text + " " + node.contentDescription).lowercase().trim()
            if (nodeText.isBlank()) continue

            val sim = LevenshteinDistance.similarity(q, nodeText)
            if (sim > bestSim && sim >= FUZZY_THRESHOLD) {
                bestSim = sim
                bestNode = node
            }
        }

        if (bestNode != null) {
            Log.d(TAG, "Fuzzy found: '${bestNode.text}' (${bestSim * 100}%)")
        }
        return bestNode
    }

    /**
     * Smart find — tries all strategies in priority order.
     */
    fun smartFind(
        root: AccessibilityNodeInfo?,
        target: String,
        strategy: String = "auto"
    ): NodeTraverser.UINode? {
        if (root == null) return null

        return when (strategy) {
            "id" -> findByResourceId(root, target)
            "description" -> findByDescription(root, target)
            "text" -> findByText(root, target)
            "class" -> findByClassName(root, target)
            "auto" -> {
                // Try all strategies in priority order
                findByResourceId(root, target)
                    ?: findByDescription(root, target)
                    ?: findByText(root, target)
                    ?: findByFuzzyText(root, target)
            }
            else -> findByText(root, target)
        }.also {
            if (it != null) {
                Log.d(TAG, "Found: '${it.text}' via $strategy")
            } else {
                Log.w(TAG, "Not found: '$target'")
            }
        }
    }
}
