package com.neo.assistant.core

import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.util.Log
import com.neo.assistant.utils.LogManager
import com.neo.assistant.voice.ResponseTemplates
import com.neo.assistant.voice.TTSManager

/**
 * StateMachine — manages Neo's lifecycle state transitions.
 *
 * Handles:
 * - Wake word detection ("Neo") and command extraction
 * - Idle timeout (60s → sleep, 45s → prompt)
 * - Answer timeout (10s for WAITING_RESPONSE)
 * - Activation beep/vibration
 */
class StateMachine(
    private val ttsManager: TTSManager,
    private val logManager: LogManager,
    private val vibrator: Vibrator?
) {
    companion object {
        private const val TAG = "StateMachine"
        private const val IDLE_TIMEOUT_MS = 60_000L
        private const val IDLE_PROMPT_MS = 45_000L
        private const val ANSWER_TIMEOUT_MS = 10_000L
        private const val WAKE_WORD = "neo"
    }

    private var currentState: NeoState = NeoState.Sleeping
    private val handler = Handler(Looper.getMainLooper())
    private var idleRunnable: Runnable? = null
    private var promptRunnable: Runnable? = null
    private var answerTimeoutRunnable: Runnable? = null

    // Callback: called when state changes
    var onStateChanged: ((NeoState) -> Unit)? = null

    // Callback: called when a command needs to be processed
    var onCommandReceived: ((String) -> Unit)? = null

    // Callback: called when answer to Neo's question is received
    var onAnswerReceived: ((String) -> Unit)? = null

    val state: NeoState get() = currentState

    /**
     * Processes raw speech input from SpeechRecognizerManager.
     * Returns true if the input was handled.
     */
    fun processSpeechInput(text: String): Boolean {
        val lowerText = text.lowercase().trim()

        return when (currentState) {
            is NeoState.Sleeping -> {
                // Check for wake word
                if (containsWakeWord(lowerText)) {
                    val command = extractCommandAfterWakeWord(lowerText)
                    activate()

                    if (command.isNotBlank()) {
                        // Wake word + command together: "Neo WiFi on karo"
                        Log.i(TAG, "Wake + command: \"$command\"")
                        transitionTo(NeoState.Executing)
                        onCommandReceived?.invoke(command)
                    }
                    true
                } else {
                    false // Ignore non-wake word input while sleeping
                }
            }

            is NeoState.Active -> {
                // Check for sleep command
                if (isSleepCommand(lowerText)) {
                    sleep()
                    true
                } else if (lowerText.isNotBlank()) {
                    // Process as a command
                    resetIdleTimer()
                    transitionTo(NeoState.Executing)
                    onCommandReceived?.invoke(lowerText)
                    true
                } else {
                    false
                }
            }

            is NeoState.Executing -> {
                // Ignore input while executing (TTS might still be speaking)
                false
            }

            is NeoState.WaitingResponse -> {
                // User is answering a question
                cancelAnswerTimeout()
                onAnswerReceived?.invoke(lowerText)
                transitionTo(NeoState.Executing)
                true
            }
        }
    }

    /**
     * Activates Neo (wake word detected).
     */
    fun activate() {
        if (currentState is NeoState.Sleeping) {
            transitionTo(NeoState.Active)

            // Haptic feedback
            vibrator?.vibrate(android.os.VibrationEffect.createOneShot(100, 150))

            // Speak wake confirmation
            ttsManager.speak(ResponseTemplates.WAKE_CONFIRM_HI, "hi")

            startIdleTimer()
        }
    }

    /**
     * Puts Neo to sleep.
     */
    fun sleep() {
        cancelAllTimers()
        ttsManager.speak(ResponseTemplates.GOING_TO_SLEEP_HI, "hi")
        transitionTo(NeoState.Sleeping)
    }

    /**
     * Called after a command is executed and TTS response is done.
     */
    fun commandCompleted() {
        transitionTo(NeoState.Active)
        startIdleTimer()
    }

    /**
     * Called when Neo asks a follow-up question.
     */
    fun waitForResponse() {
        transitionTo(NeoState.WaitingResponse)
        startAnswerTimeout()
    }

    // ─── Private Methods ────────────────────────────────────────────────────

    private fun transitionTo(newState: NeoState) {
        val oldState = currentState
        if (oldState == newState) return

        currentState = newState
        logManager.logStateChange(oldState.name, newState.name)
        onStateChanged?.invoke(newState)
        Log.i(TAG, "State: ${oldState.name} → ${newState.name}")
    }

    private fun containsWakeWord(text: String): Boolean {
        return text.startsWith(WAKE_WORD) ||
               text.contains(" $WAKE_WORD ") ||
               text.contains(" $WAKE_WORD,") ||
               text == WAKE_WORD
    }

    private fun extractCommandAfterWakeWord(text: String): String {
        // "neo wifi on karo" → "wifi on karo"
        val idx = text.indexOf(WAKE_WORD)
        if (idx < 0) return text
        return text.substring(idx + WAKE_WORD.length).trim()
            .trimStart(',', ' ')
    }

    private fun isSleepCommand(text: String): Boolean {
        val sleepCommands = listOf(
            "so ja", "soja", "sone ja", "sleep", "go to sleep",
            "good night", "bye", "bye bye", "stop", "band karo",
            "ruk ja", "rehne de"
        )
        return sleepCommands.any { text.contains(it) }
    }

    private fun startIdleTimer() {
        cancelAllTimers()

        // 45s: prompt
        promptRunnable = Runnable {
            if (currentState is NeoState.Active) {
                ttsManager.speak(ResponseTemplates.IDLE_PROMPT_HI, "hi")
            }
        }
        handler.postDelayed(promptRunnable!!, IDLE_PROMPT_MS)

        // 60s: sleep
        idleRunnable = Runnable {
            if (currentState is NeoState.Active) {
                sleep()
            }
        }
        handler.postDelayed(idleRunnable!!, IDLE_TIMEOUT_MS)
    }

    private fun resetIdleTimer() {
        cancelAllTimers()
        startIdleTimer()
    }

    private fun startAnswerTimeout() {
        answerTimeoutRunnable = Runnable {
            if (currentState is NeoState.WaitingResponse) {
                ttsManager.speak("Koi jawab nahi mila", "hi")
                transitionTo(NeoState.Active)
                startIdleTimer()
            }
        }
        handler.postDelayed(answerTimeoutRunnable!!, ANSWER_TIMEOUT_MS)
    }

    private fun cancelAnswerTimeout() {
        answerTimeoutRunnable?.let { handler.removeCallbacks(it) }
        answerTimeoutRunnable = null
    }

    private fun cancelAllTimers() {
        idleRunnable?.let { handler.removeCallbacks(it) }
        promptRunnable?.let { handler.removeCallbacks(it) }
        answerTimeoutRunnable?.let { handler.removeCallbacks(it) }
        idleRunnable = null
        promptRunnable = null
        answerTimeoutRunnable = null
    }

    fun destroy() {
        cancelAllTimers()
    }
}
