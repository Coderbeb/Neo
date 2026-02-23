package com.neo.assistant.service

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * AccessibilityBridge — thread-safe communication hub between
 * NeoForegroundService and NeoAccessibilityService.
 *
 * The foreground service requests actions (click, type, read screen),
 * and the accessibility service executes them.
 */
object AccessibilityBridge {

    // ─── Current State ──────────────────────────────────────────────────────
    @Volatile var currentPackageName: String = ""
    @Volatile var currentActivityName: String = ""
    @Volatile var currentScreenContent: String = ""
    @Volatile var lastNotificationText: String = ""
    @Volatile var lastNotificationApp: String = ""

    // Accessibility service reference (set by NeoAccessibilityService)
    @Volatile var accessibilityService: AccessibilityService? = null
    val isServiceConnected: Boolean get() = accessibilityService != null

    // ─── Action Request Queue ───────────────────────────────────────────────
    private val actionQueue = ConcurrentLinkedQueue<ActionRequest>()
    private val mutex = Mutex()

    data class ActionRequest(
        val type: ActionType,
        val criteria: String = "",    // findBy value (text, description, id)
        val inputText: String = "",   // text to type (for TYPE actions)
        val globalAction: Int = 0,    // AccessibilityService.GLOBAL_ACTION_*
        val result: CompletableDeferred<ActionResult> = CompletableDeferred()
    )

    data class ActionResult(
        val success: Boolean,
        val data: String = "",
        val error: String = ""
    )

    enum class ActionType {
        READ_SCREEN,
        CLICK_BY_TEXT,
        CLICK_BY_DESCRIPTION,
        CLICK_BY_ID,
        TYPE_TEXT,
        GLOBAL_ACTION,
        SCROLL_DOWN,
        SCROLL_UP,
        FIND_AND_CLICK,
        LIST_CLICKABLES,
        GET_FOCUSED_TEXT
    }

    // ─── Request Methods (called by NeoForegroundService) ───────────────────

    suspend fun requestScreenRead(): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.READ_SCREEN)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestClick(text: String): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.CLICK_BY_TEXT, criteria = text)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestClickByDescription(description: String): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.CLICK_BY_DESCRIPTION, criteria = description)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestClickById(viewId: String): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.CLICK_BY_ID, criteria = viewId)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestType(criteria: String, text: String): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.TYPE_TEXT, criteria = criteria, inputText = text)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestGlobalAction(action: Int): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.GLOBAL_ACTION, globalAction = action)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestScroll(down: Boolean): ActionResult = mutex.withLock {
        val type = if (down) ActionType.SCROLL_DOWN else ActionType.SCROLL_UP
        val request = ActionRequest(type = type)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    suspend fun requestListClickables(): ActionResult = mutex.withLock {
        val request = ActionRequest(type = ActionType.LIST_CLICKABLES)
        actionQueue.add(request)
        processQueue()
        request.result.await()
    }

    // ─── Queue Processing (called internally) ───────────────────────────────

    private fun processQueue() {
        val service = accessibilityService ?: run {
            // Service not connected — fail all pending requests
            while (actionQueue.isNotEmpty()) {
                val req = actionQueue.poll()
                req?.result?.complete(ActionResult(false, error = "Accessibility service not connected"))
            }
            return
        }

        while (actionQueue.isNotEmpty()) {
            val request = actionQueue.poll() ?: continue
            try {
                val result = executeAction(service, request)
                request.result.complete(result)
            } catch (e: Exception) {
                request.result.complete(ActionResult(false, error = e.message ?: "Unknown error"))
            }
        }
    }

    private fun executeAction(service: AccessibilityService, request: ActionRequest): ActionResult {
        val rootNode = service.rootInActiveWindow
            ?: return ActionResult(false, error = "No active window")

        return when (request.type) {
            ActionType.READ_SCREEN -> readScreen(rootNode)
            ActionType.CLICK_BY_TEXT -> clickByText(rootNode, request.criteria)
            ActionType.CLICK_BY_DESCRIPTION -> clickByDescription(rootNode, request.criteria)
            ActionType.CLICK_BY_ID -> clickById(rootNode, request.criteria)
            ActionType.TYPE_TEXT -> typeText(rootNode, request.criteria, request.inputText)
            ActionType.GLOBAL_ACTION -> {
                val success = service.performGlobalAction(request.globalAction)
                ActionResult(success)
            }
            ActionType.SCROLL_DOWN -> scrollScreen(rootNode, true)
            ActionType.SCROLL_UP -> scrollScreen(rootNode, false)
            ActionType.LIST_CLICKABLES -> listClickables(rootNode)
            ActionType.FIND_AND_CLICK -> clickByText(rootNode, request.criteria)
            ActionType.GET_FOCUSED_TEXT -> getFocusedText(rootNode)
        }
    }

    // ─── Node Operations ────────────────────────────────────────────────────

    private fun readScreen(root: AccessibilityNodeInfo): ActionResult {
        val content = StringBuilder()
        traverseForText(root, content)
        val text = content.toString().trim()
        currentScreenContent = text
        return ActionResult(true, data = text)
    }

    private fun traverseForText(node: AccessibilityNodeInfo, sb: StringBuilder) {
        node.text?.let { text ->
            if (text.isNotBlank()) sb.append(text).append(". ")
        }
        node.contentDescription?.let { desc ->
            if (desc.isNotBlank() && node.text.isNullOrBlank()) {
                sb.append(desc).append(". ")
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverseForText(child, sb)
        }
    }

    private fun clickByText(root: AccessibilityNodeInfo, text: String): ActionResult {
        val nodes = root.findAccessibilityNodeInfosByText(text)
        if (nodes.isNullOrEmpty()) {
            return ActionResult(false, error = "No element with text: $text")
        }
        for (node in nodes) {
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                return ActionResult(true)
            }
            // Try parent if node itself isn't clickable
            var parent = node.parent
            while (parent != null) {
                if (parent.isClickable) {
                    parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return ActionResult(true)
                }
                parent = parent.parent
            }
        }
        return ActionResult(false, error = "Element found but not clickable: $text")
    }

    private fun clickByDescription(root: AccessibilityNodeInfo, description: String): ActionResult {
        return findNodeByDescription(root, description)?.let { node ->
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                ActionResult(true)
            } else {
                var parent = node.parent
                while (parent != null) {
                    if (parent.isClickable) {
                        parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        return ActionResult(true)
                    }
                    parent = parent.parent
                }
                ActionResult(false, error = "Element found but not clickable: $description")
            }
        } ?: ActionResult(false, error = "No element with description: $description")
    }

    private fun clickById(root: AccessibilityNodeInfo, viewId: String): ActionResult {
        val nodes = root.findAccessibilityNodeInfosByViewId(viewId)
        if (nodes.isNullOrEmpty()) {
            return ActionResult(false, error = "No element with id: $viewId")
        }
        val node = nodes[0]
        if (node.isClickable) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return ActionResult(true)
        }
        var parent = node.parent
        while (parent != null) {
            if (parent.isClickable) {
                parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                return ActionResult(true)
            }
            parent = parent.parent
        }
        return ActionResult(false, error = "Element found but not clickable: $viewId")
    }

    private fun typeText(root: AccessibilityNodeInfo, criteria: String, text: String): ActionResult {
        // Find the input field
        val target = if (criteria.isNotBlank()) {
            val nodes = root.findAccessibilityNodeInfosByViewId(criteria)
            if (nodes.isNullOrEmpty()) {
                findNodeByDescription(root, criteria) ?: findFocusedInput(root)
            } else {
                nodes[0]
            }
        } else {
            findFocusedInput(root)
        }

        if (target == null) {
            return ActionResult(false, error = "No input field found")
        }

        // Focus the field
        target.performAction(AccessibilityNodeInfo.ACTION_FOCUS)

        // Set the text
        val args = Bundle()
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        val success = target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        return ActionResult(success)
    }

    private fun scrollScreen(root: AccessibilityNodeInfo, down: Boolean): ActionResult {
        val action = if (down) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                     else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD

        return findScrollableNode(root)?.let { node ->
            node.performAction(action)
            ActionResult(true)
        } ?: ActionResult(false, error = "No scrollable element found")
    }

    private fun listClickables(root: AccessibilityNodeInfo): ActionResult {
        val clickables = mutableListOf<String>()
        findClickableNodes(root, clickables)
        val result = clickables.joinToString("\n")
        return ActionResult(true, data = result)
    }

    private fun getFocusedText(root: AccessibilityNodeInfo): ActionResult {
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        return if (focused != null) {
            ActionResult(true, data = focused.text?.toString() ?: "")
        } else {
            ActionResult(false, error = "No focused element")
        }
    }

    // ─── Helper Methods ─────────────────────────────────────────────────────

    private fun findNodeByDescription(node: AccessibilityNodeInfo, description: String): AccessibilityNodeInfo? {
        if (node.contentDescription?.toString()?.contains(description, ignoreCase = true) == true) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findNodeByDescription(child, description)
            if (found != null) return found
        }
        return null
    }

    private fun findFocusedInput(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        return root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
    }

    private fun findScrollableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isScrollable) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findScrollableNode(child)
            if (found != null) return found
        }
        return null
    }

    private fun findClickableNodes(node: AccessibilityNodeInfo, list: MutableList<String>) {
        if (node.isClickable) {
            val label = node.text?.toString()
                ?: node.contentDescription?.toString()
                ?: node.viewIdResourceName?.substringAfterLast("/")
                ?: "unknown"
            list.add(label)
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findClickableNodes(child, list)
        }
    }

    /**
     * Called by NeoAccessibilityService when it's destroyed.
     */
    fun onServiceDisconnected() {
        accessibilityService = null
        currentPackageName = ""
        currentActivityName = ""
        currentScreenContent = ""
    }
}
