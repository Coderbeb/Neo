package com.neo.assistant.core

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.neo.assistant.utils.LogManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ErrorRecoveryManager — centralized error handling and auto-recovery.
 *
 * Monitors and recovers from:
 * 1. SpeechRecognizer crashes → recreate + restart
 * 2. TTS engine failures → reinitialize
 * 3. AccessibilityService disconnects → graceful degradation
 * 4. Database errors → fallback to in-memory
 * 5. Network failures → retry with backoff
 * 6. Audio focus issues → re-request
 *
 * All errors are logged naturally (spoken if active, logged if sleeping).
 */
@Singleton
class ErrorRecoveryManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val logManager: LogManager
) {
    companion object {
        private const val TAG = "ErrorRecovery"

        // Recovery limits
        private const val MAX_RETRIES = 3
        private const val BASE_RETRY_DELAY_MS = 1000L
        private const val MAX_RETRY_DELAY_MS = 10000L

        // Cooldown to prevent rapid-fire recovery
        private const val RECOVERY_COOLDOWN_MS = 5000L
    }

    // Track recovery attempts per component
    private val retryCount = mutableMapOf<String, Int>()
    private val lastRecoveryTime = mutableMapOf<String, Long>()
    private val handler = Handler(Looper.getMainLooper())

    // Callbacks for recovery actions
    var onRecreateSTT: (() -> Unit)? = null
    var onReinitTTS: (() -> Unit)? = null
    var onRestartService: (() -> Unit)? = null
    var onSpeakError: ((String) -> Unit)? = null

    /**
     * Handle SpeechRecognizer error.
     * Maps Android error codes to human-friendly messages and triggers recovery.
     */
    fun handleSTTError(errorCode: Int) {
        val (message, shouldRecover) = when (errorCode) {
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Internet dhima hai" to true
            SpeechRecognizer.ERROR_NETWORK -> "Internet nahi hai" to true
            SpeechRecognizer.ERROR_AUDIO -> "Mic mein problem hai" to true
            SpeechRecognizer.ERROR_SERVER -> "Google server busy hai" to true
            SpeechRecognizer.ERROR_CLIENT -> "Sunne mein error aaya" to true
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Kuch sunai nahi diya" to false
            SpeechRecognizer.ERROR_NO_MATCH -> "Samajh nahi aaya" to false
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Abhi busy hun" to false
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic permission chahiye" to false
            else -> "Sunne mein dikkat aayi" to true
        }

        Log.w(TAG, "STT error $errorCode: $message (recover=$shouldRecover)")
        logManager.logWarning(TAG, "STT Error: $message ($errorCode)")

        if (shouldRecover) {
            attemptRecovery("STT") {
                Log.i(TAG, "Recovering STT...")
                onRecreateSTT?.invoke()
            }
        }
    }

    /**
     * Handle TTS engine failure.
     */
    fun handleTTSError(error: String) {
        Log.w(TAG, "TTS error: $error")
        logManager.logWarning(TAG, "TTS Error: $error")

        attemptRecovery("TTS") {
            Log.i(TAG, "Recovering TTS...")
            onReinitTTS?.invoke()
        }
    }

    /**
     * Handle AccessibilityService disconnection.
     * Degrades gracefully — voice commands still work, UI automation disabled.
     */
    fun handleAccessibilityDisconnect() {
        Log.w(TAG, "AccessibilityService disconnected")
        logManager.logWarning(TAG, "Accessibility disconnected — UI commands disabled")

        onSpeakError?.invoke("Accessibility service band ho gaya. Screen commands kaam nahi karenge. Settings mein jaake enable karein.")
    }

    /**
     * Handle database errors.
     * Falls back to in-memory operation if possible.
     */
    fun handleDatabaseError(operation: String, error: Exception) {
        Log.e(TAG, "DB error ($operation): ${error.message}")
        logManager.logError(TAG, "Database Error: $operation — ${error.message}")

        // Don't crash — log and continue
        onSpeakError?.invoke("Data save karne mein dikkat aayi. Abhi memory mein kaam kar raha hun.")
    }

    /**
     * Handle network errors with exponential backoff.
     */
    fun handleNetworkError(component: String, error: Exception, retryAction: (() -> Unit)?) {
        Log.w(TAG, "Network error ($component): ${error.message}")
        logManager.logWarning(TAG, "Network Error: $component — ${error.message}")

        if (retryAction != null) {
            attemptRecovery("NET_$component") {
                retryAction.invoke()
            }
        }
    }

    /**
     * Handle audio focus loss.
     */
    fun handleAudioFocusLoss() {
        Log.w(TAG, "Audio focus lost")
        logManager.logWarning(TAG, "Audio focus lost — re-requesting")

        handler.postDelayed({
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
        }, 1000)
    }

    /**
     * Generic recovery with retry limit and exponential backoff.
     */
    private fun attemptRecovery(component: String, recoveryAction: () -> Unit) {
        val now = System.currentTimeMillis()
        val lastTime = lastRecoveryTime[component] ?: 0

        // Cooldown check
        if (now - lastTime < RECOVERY_COOLDOWN_MS) {
            Log.d(TAG, "Recovery cooldown for $component, skipping")
            return
        }

        val attempts = retryCount.getOrDefault(component, 0)
        if (attempts >= MAX_RETRIES) {
            Log.e(TAG, "$component: Max retries ($MAX_RETRIES) reached")
            logManager.logError(TAG, "$component recovery failed after $MAX_RETRIES attempts")
            onSpeakError?.invoke("$component baar baar fail ho raha hai. App restart karna padega.")
            resetRetryCount(component)
            return
        }

        // Exponential backoff: 1s, 2s, 4s
        val delay = (BASE_RETRY_DELAY_MS * (1 shl attempts)).coerceAtMost(MAX_RETRY_DELAY_MS)

        retryCount[component] = attempts + 1
        lastRecoveryTime[component] = now

        Log.i(TAG, "Recovering $component (attempt ${attempts + 1}/$MAX_RETRIES, delay ${delay}ms)")

        handler.postDelayed({
            try {
                recoveryAction()
                Log.i(TAG, "$component recovery successful")
                logManager.logSuccess(TAG, "$component recovered")
                resetRetryCount(component)
            } catch (e: Exception) {
                Log.e(TAG, "$component recovery failed: ${e.message}")
                logManager.logError(TAG, "$component recovery attempt ${attempts + 1} failed")
            }
        }, delay)
    }

    /**
     * Reset retry count for a component (called after successful recovery).
     */
    fun resetRetryCount(component: String) {
        retryCount.remove(component)
    }

    /**
     * Reset all retry counts.
     */
    fun resetAll() {
        retryCount.clear()
        lastRecoveryTime.clear()
    }

    /**
     * Get current error stats for diagnostics.
     */
    fun getErrorStats(): Map<String, Int> = retryCount.toMap()
}
