package com.neo.assistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SpeechRecognizerManager — continuous listening wrapper.
 *
 * Runs on MAIN THREAD (Android requirement).
 * Automatically restarts recognition after each result.
 * Discards results while TTS is speaking (isSpeaking flag).
 * Handles all error codes with appropriate retry strategies.
 */
@Singleton
class SpeechRecognizerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val TAG = "SpeechMgr"
        private const val LANGUAGE = "hi-IN" // Handles Hindi + English + Hinglish
        private const val SILENCE_LENGTH_MS = 3000L
        private const val MAX_RESULTS = 5
    }

    private var recognizer: SpeechRecognizer? = null
    private var isListening = false
    private var isDestroyed = false
    var isSpeaking = false // Set by TTSManager during speech

    // Callbacks
    var onResult: ((String) -> Unit)? = null
    var onPartialResult: ((String) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    /**
     * Initializes the speech recognizer. Must be called on main thread.
     */
    fun initialize() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.e(TAG, "Speech recognition not available on this device")
            onError?.invoke("Speech recognition not available")
            return
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(listener)
        }
        Log.i(TAG, "SpeechRecognizer initialized")
    }

    /**
     * Starts continuous listening.
     */
    fun startListening() {
        if (isDestroyed) return
        if (isListening) return

        recognizer?.let { rec ->
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, LANGUAGE)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_RESULTS)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
                    SILENCE_LENGTH_MS)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                    SILENCE_LENGTH_MS)
            }

            try {
                rec.startListening(intent)
                isListening = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start listening: ${e.message}")
                isListening = false
                // Retry after a delay
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    startListening()
                }, 1000)
            }
        }
    }

    /**
     * Stops listening temporarily.
     */
    fun stopListening() {
        isListening = false
        try {
            recognizer?.stopListening()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping: ${e.message}")
        }
    }

    /**
     * Destroys the recognizer. Call in service onDestroy.
     */
    fun destroy() {
        isDestroyed = true
        isListening = false
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying: ${e.message}")
        }
        recognizer = null
    }

    /**
     * Restarts listening after TTS finishes or after error.
     */
    fun restartListening() {
        if (isDestroyed || isSpeaking) return
        isListening = false
        // Small delay before restarting to avoid recognizer busy errors
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            startListening()
        }, 300)
    }

    // ─── Recognition Listener ───────────────────────────────────────────────

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            Log.d(TAG, "Ready for speech")
        }

        override fun onBeginningOfSpeech() {
            Log.d(TAG, "User started speaking")
        }

        override fun onRmsChanged(rmsdB: Float) {
            // Can be used for audio level visualization
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            Log.d(TAG, "User stopped speaking")
            isListening = false
        }

        override fun onError(error: Int) {
            isListening = false
            val errorMsg = getErrorMessage(error)
            Log.w(TAG, "Speech error: $errorMsg ($error)")

            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                    // Normal — no speech detected, restart immediately
                    restartListening()
                }
                SpeechRecognizer.ERROR_AUDIO -> {
                    // Audio recording error — retry after 1s
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        restartListening()
                    }, 1000)
                }
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                    // Busy — retry after 500ms
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        restartListening()
                    }, 500)
                }
                SpeechRecognizer.ERROR_CLIENT -> {
                    // Client error — reinitialize
                    destroy()
                    isDestroyed = false
                    initialize()
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        startListening()
                    }, 1000)
                }
                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                SpeechRecognizer.ERROR_SERVER -> {
                    // Network error — still restart (offline words may work)
                    onError?.invoke("Network error — using offline mode")
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        restartListening()
                    }, 2000)
                }
                else -> {
                    // Unknown error — restart
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        restartListening()
                    }, 1000)
                }
            }
        }

        override fun onResults(results: Bundle?) {
            isListening = false

            // Discard results while TTS is speaking
            if (isSpeaking) {
                restartListening()
                return
            }

            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val bestMatch = matches?.firstOrNull()?.trim()

            if (!bestMatch.isNullOrBlank()) {
                Log.i(TAG, "Recognized: \"$bestMatch\"")
                onResult?.invoke(bestMatch)
            }

            // Restart continuous listening
            restartListening()
        }

        override fun onPartialResults(partialResults: Bundle?) {
            if (isSpeaking) return

            val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()?.trim()

            if (!partial.isNullOrBlank()) {
                onPartialResult?.invoke(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun getErrorMessage(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
        SpeechRecognizer.ERROR_CLIENT -> "Client error"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
        SpeechRecognizer.ERROR_NETWORK -> "Network error"
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
        SpeechRecognizer.ERROR_NO_MATCH -> "No match"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
        SpeechRecognizer.ERROR_SERVER -> "Server error"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
        else -> "Unknown error ($error)"
    }
}
