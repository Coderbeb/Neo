package com.neo.assistant.accessibility

import android.content.Context
import android.content.Intent
import android.util.Log
import com.neo.assistant.service.AccessibilityBridge
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * TaskEngine — multi-step autonomous task executor.
 *
 * Executes a sequence of Steps using AccessibilityBridge requests.
 * Each step has configurable timeout, retry, and failure handling.
 * Used for deep app automation (WhatsApp send, YouTube play, etc.).
 */
@Singleton
class TaskEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "TaskEngine"
        private const val MAX_RETRIES = 2
    }

    enum class StepAction {
        CLICK_TEXT,     // Click element by visible text
        CLICK_DESC,     // Click element by content description
        CLICK_ID,       // Click element by resource ID
        TYPE,           // Type text into a field
        SCROLL_DOWN,    // Scroll down
        SCROLL_UP,      // Scroll up
        GLOBAL_ACTION,  // Home, back, recents, notifications
        LAUNCH_APP,     // Launch app by package name
        DELAY           // Simple time delay
    }

    enum class FailureAction {
        RETRY, SKIP, ABORT
    }

    data class Step(
        val action: StepAction,
        val target: String = "",
        val value: String = "",
        val timeout: Long = 3000L,
        val onFailure: FailureAction = FailureAction.ABORT,
        val description: String = ""
    )

    data class TaskResult(
        val success: Boolean,
        val stepsCompleted: Int,
        val totalSteps: Int,
        val failedStep: String? = null,
        val message: String = ""
    )

    /**
     * Execute a list of steps sequentially.
     */
    suspend fun execute(steps: List<Step>): TaskResult {
        Log.i(TAG, "Starting task with ${steps.size} steps")
        var completed = 0

        for ((index, step) in steps.withIndex()) {
            Log.d(TAG, "Step ${index + 1}/${steps.size}: ${step.action} - ${step.description}")

            var success = false
            var retries = 0

            while (!success && retries <= MAX_RETRIES) {
                success = executeStep(step)

                if (!success) {
                    when (step.onFailure) {
                        FailureAction.RETRY -> {
                            retries++
                            if (retries <= MAX_RETRIES) {
                                Log.w(TAG, "Retrying step ${index + 1}")
                                delay(500)
                            }
                        }
                        FailureAction.SKIP -> {
                            Log.w(TAG, "Skipping step ${index + 1}")
                            success = true
                        }
                        FailureAction.ABORT -> {
                            Log.e(TAG, "Aborting at step ${index + 1}")
                            return TaskResult(false, completed, steps.size,
                                step.description, "Failed: ${step.description}")
                        }
                    }
                }
            }
            if (success) completed++
        }

        return TaskResult(true, completed, steps.size,
            message = "All $completed steps completed")
    }

    private suspend fun executeStep(step: Step): Boolean {
        return try {
            when (step.action) {
                StepAction.CLICK_TEXT -> {
                    val result = AccessibilityBridge.requestClick(step.target)
                    delay(300)
                    result.success
                }
                StepAction.CLICK_DESC -> {
                    val result = AccessibilityBridge.requestClickByDescription(step.target)
                    delay(300)
                    result.success
                }
                StepAction.CLICK_ID -> {
                    val result = AccessibilityBridge.requestClickById(step.target)
                    delay(300)
                    result.success
                }
                StepAction.TYPE -> {
                    val result = AccessibilityBridge.requestType(step.target, step.value)
                    delay(200)
                    result.success
                }
                StepAction.SCROLL_DOWN -> {
                    val result = AccessibilityBridge.requestScroll(down = true)
                    delay(500)
                    result.success
                }
                StepAction.SCROLL_UP -> {
                    val result = AccessibilityBridge.requestScroll(down = false)
                    delay(500)
                    result.success
                }
                StepAction.GLOBAL_ACTION -> {
                    val actionId = when (step.target.lowercase()) {
                        "home" -> android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
                        "back" -> android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK
                        "recents" -> android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_RECENTS
                        "notifications" -> android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
                        "quick_settings" -> android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS
                        else -> return false
                    }
                    val result = AccessibilityBridge.requestGlobalAction(actionId)
                    delay(500)
                    result.success
                }
                StepAction.LAUNCH_APP -> {
                    val pm = context.packageManager
                    val intent = pm.getLaunchIntentForPackage(step.target)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                        delay(1500)
                        true
                    } else false
                }
                StepAction.DELAY -> {
                    val ms = step.value.toLongOrNull() ?: 1000L
                    delay(ms)
                    true
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Step failed: ${e.message}")
            false
        }
    }
}
