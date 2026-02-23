package com.neo.assistant.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * TTSManager — Text-to-Speech wrapper with Language Mirroring.
 *
 * Features:
 * - Automatic language switching (Hindi/English)
 * - Coordinates with SpeechRecognizerManager via isSpeaking flag
 * - QUEUE_FLUSH mode — new speech interrupts previous
 * - Configurable speech rate and pitch
 */
@Singleton
class TTSManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val TAG = "TTS"
        private val LOCALE_HINDI = Locale("hi", "IN")
        private val LOCALE_ENGLISH = Locale("en", "IN")
    }

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var speechRate = 0.9f
    private var pitch = 1.0f

    // Callback for speech completion (used by StateMachine to resume listening)
    var onSpeechDone: (() -> Unit)? = null
    var speechRecognizerManager: SpeechRecognizerManager? = null

    /**
     * Initialize TTS engine.
     */
    fun initialize(callback: (() -> Unit)? = null) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                tts?.setSpeechRate(speechRate)
                tts?.setPitch(pitch)
                tts?.language = LOCALE_HINDI // default to Hindi

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        speechRecognizerManager?.isSpeaking = true
                        speechRecognizerManager?.stopListening()
                    }

                    override fun onDone(utteranceId: String?) {
                        speechRecognizerManager?.isSpeaking = false
                        onSpeechDone?.invoke()
                        // Resume listening after speech
                        speechRecognizerManager?.restartListening()
                    }

                    @Deprecated("Deprecated in API")
                    override fun onError(utteranceId: String?) {
                        speechRecognizerManager?.isSpeaking = false
                        onSpeechDone?.invoke()
                        speechRecognizerManager?.restartListening()
                    }
                })

                Log.i(TAG, "TTS initialized")
                callback?.invoke()
            } else {
                Log.e(TAG, "TTS init failed with status: $status")
            }
        }
    }

    /**
     * Speak text with auto language detection.
     * @param text The text to speak
     * @param language "hi" for Hindi, "en" for English, null for auto
     */
    fun speak(text: String, language: String? = null) {
        if (!isInitialized || tts == null) {
            Log.w(TAG, "TTS not initialized, skipping: $text")
            return
        }

        // Set language
        val locale = when (language) {
            "hi" -> LOCALE_HINDI
            "en" -> LOCALE_ENGLISH
            else -> LOCALE_HINDI // Default to Hindi
        }
        tts?.language = locale

        val utteranceId = UUID.randomUUID().toString()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        Log.i(TAG, "Speaking ($language): \"$text\"")
    }

    /**
     * Speak with callback when done.
     */
    fun speakWithCallback(text: String, language: String? = null, callback: () -> Unit) {
        val originalCallback = onSpeechDone
        onSpeechDone = {
            callback()
            onSpeechDone = originalCallback
        }
        speak(text, language)
    }

    /**
     * Stop current speech.
     */
    fun stop() {
        tts?.stop()
        speechRecognizerManager?.isSpeaking = false
    }

    /**
     * Check if currently speaking.
     */
    fun isSpeaking(): Boolean = tts?.isSpeaking == true

    /**
     * Update speech rate.
     */
    fun setSpeechRate(rate: Float) {
        speechRate = rate
        tts?.setSpeechRate(rate)
    }

    /**
     * Destroy the TTS engine.
     */
    fun destroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
