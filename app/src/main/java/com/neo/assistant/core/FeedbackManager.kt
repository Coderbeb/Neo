package com.neo.assistant.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FeedbackManager — sound effects + haptic vibration patterns.
 *
 * Patterns:
 * - Short buzz = acknowledged
 * - Double buzz = confirmation needed
 * - Long buzz = error
 * - Triple buzz = security alert
 * - Success tone + vibrate
 */
@Singleton
class FeedbackManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "Feedback"
    }

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    // ─── Vibration Patterns ─────────────────────────────────────────────────

    /** Short buzz — command acknowledged */
    fun buzzAcknowledge() {
        vibrate(longArrayOf(0, 50), -1)
    }

    /** Double buzz — confirmation needed */
    fun buzzConfirmation() {
        vibrate(longArrayOf(0, 80, 100, 80), -1)
    }

    /** Long buzz — error occurred */
    fun buzzError() {
        vibrate(longArrayOf(0, 300), -1)
    }

    /** Triple buzz — security alert */
    fun buzzSecurityAlert() {
        vibrate(longArrayOf(0, 100, 80, 100, 80, 100), -1)
    }

    /** Continuous vibration — emergency (2 seconds) */
    fun buzzEmergency() {
        vibrate(longArrayOf(0, 2000), -1)
    }

    /** Wake word detection feedback */
    fun buzzWakeWord() {
        vibrate(longArrayOf(0, 30, 50, 30), -1)
    }

    /** Success feedback */
    fun buzzSuccess() {
        vibrate(longArrayOf(0, 40, 60, 40), -1)
    }

    /** Sleep mode entered */
    fun buzzSleep() {
        vibrate(longArrayOf(0, 200), -1)
    }

    // ─── Combined Feedback ──────────────────────────────────────────────────

    /** Full success sequence: vibrate + log */
    fun onCommandSuccess(commandName: String) {
        buzzSuccess()
        Log.d(TAG, "✓ $commandName completed")
    }

    /** Full error sequence: vibrate + log */
    fun onCommandError(commandName: String, error: String) {
        buzzError()
        Log.d(TAG, "✗ $commandName failed: $error")
    }

    /** Security challenge issued */
    fun onSecurityChallenge() {
        buzzConfirmation()
        Log.d(TAG, "🔒 Security PIN requested")
    }

    /** Intruder detected (3 failed PINs) */
    fun onIntruderDetected() {
        buzzSecurityAlert()
        Log.d(TAG, "🚨 Intruder detected!")
    }

    // ─── Private Helpers ────────────────────────────────────────────────────

    private fun vibrate(pattern: LongArray, repeat: Int) {
        try {
            vibrator?.let { v ->
                if (!v.hasVibrator()) return

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createWaveform(pattern, repeat)
                    v.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(pattern, repeat)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Vibrate failed: ${e.message}")
        }
    }
}
