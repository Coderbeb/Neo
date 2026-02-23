package com.neo.assistant.accessibility

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import javax.inject.Inject
import javax.inject.Singleton

/**
 * NodeTraverser — recursive UI tree walker.
 *
 * Traverses the accessibility tree from root, extracting meaningful nodes.
 * Filters out empty/decorative/layout-only nodes.
 */
@Singleton
class NodeTraverser @Inject constructor() {

    companion object {
        private const val TAG = "NodeTraverser"
        private const val MAX_DEPTH = 30
    }

    data class UINode(
        val text: String,
        val contentDescription: String,
        val className: String,
        val viewId: String,
        val isClickable: Boolean,
        val isEditable: Boolean,
        val isScrollable: Boolean,
        val isCheckable: Boolean,
        val isChecked: Boolean,
        val bounds: android.graphics.Rect,
        val depth: Int,
        val index: Int,
        val node: AccessibilityNodeInfo
    )

    /**
     * Traverses the entire UI tree from root, returns flat list of meaningful nodes.
     */
    fun traverse(root: AccessibilityNodeInfo?): List<UINode> {
        if (root == null) return emptyList()
        val nodes = mutableListOf<UINode>()
        var index = 0
        traverseRecursive(root, 0, nodes) { index++ }
        Log.d(TAG, "Traversed ${nodes.size} meaningful nodes")
        return nodes
    }

    /**
     * Get all clickable elements with numbered labels.
     */
    fun getClickables(root: AccessibilityNodeInfo?): List<UINode> {
        return traverse(root).filter { it.isClickable }
    }

    /**
     * Get all text content from screen.
     */
    fun getAllText(root: AccessibilityNodeInfo?): String {
        val texts = traverse(root)
            .mapNotNull { node ->
                val text = node.text.ifBlank { node.contentDescription }
                text.ifBlank { null }
            }
        return texts.joinToString(". ")
    }

    /**
     * Find editable fields.
     */
    fun getEditableFields(root: AccessibilityNodeInfo?): List<UINode> {
        return traverse(root).filter { it.isEditable }
    }

    private fun traverseRecursive(
        node: AccessibilityNodeInfo,
        depth: Int,
        result: MutableList<UINode>,
        indexCounter: () -> Int
    ) {
        if (depth > MAX_DEPTH) return

        // Extract info
        val text = node.text?.toString()?.trim() ?: ""
        val desc = node.contentDescription?.toString()?.trim() ?: ""
        val className = node.className?.toString() ?: ""
        val viewId = node.viewIdResourceName ?: ""
        val isClickable = node.isClickable
        val isEditable = node.isEditable
        val isScrollable = node.isScrollable
        val isCheckable = node.isCheckable
        val isChecked = node.isChecked

        val bounds = android.graphics.Rect()
        node.getBoundsInScreen(bounds)

        // Filter: keep only meaningful nodes
        val isMeaningful = text.isNotBlank() ||
                desc.isNotBlank() ||
                isClickable ||
                isEditable ||
                isScrollable

        // Skip known layout containers
        val isLayout = className.contains("Layout") ||
                className.contains("ViewGroup") ||
                className.contains("RecyclerView") ||
                className.contains("ScrollView")

        if (isMeaningful && (!isLayout || isClickable || isScrollable)) {
            result.add(
                UINode(
                    text = text,
                    contentDescription = desc,
                    className = className,
                    viewId = viewId,
                    isClickable = isClickable,
                    isEditable = isEditable,
                    isScrollable = isScrollable,
                    isCheckable = isCheckable,
                    isChecked = isChecked,
                    bounds = bounds,
                    depth = depth,
                    index = indexCounter(),
                    node = node
                )
            )
        }

        // Recurse children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverseRecursive(child, depth + 1, result, indexCounter)
        }
    }
}
