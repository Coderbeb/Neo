package com.neo.assistant.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AudioFocusManager — handles audio focus for Neo's speech pipeline.
 *
 * 5-Layer Audio Intelligence:
 * 1. Echo cancellation — handled by SpeechRecognizer's AcousticEchoCanceler
 * 2. Self-sound awareness — isSpeaking flag in TTSManager
 * 3. Voice Activity Detection — SpeechRecognizer's built-in VAD
 * 4. Proximity/RMS — SpeechRecognizer's onRmsChanged
 * 5. Audio focus management — this class
 */
@Singleton
class AudioFocusManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "AudioFocus"
    }

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var hasFocus = false

    /**
     * Request audio focus for TTS speaking.
     * Ducks other audio (music, videos) by 75%.
     */
    fun requestFocusForSpeaking(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()

                focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .setOnAudioFocusChangeListener { change ->
                        when (change) {
                            AudioManager.AUDIOFOCUS_LOSS -> {
                                Log.d(TAG, "Focus lost")
                                hasFocus = false
                            }
                            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                                Log.d(TAG, "Focus lost temporarily")
                            }
                            AudioManager.AUDIOFOCUS_GAIN -> {
                                Log.d(TAG, "Focus gained")
                                hasFocus = true
                            }
                        }
                    }
                    .build()

                val result = audioManager.requestAudioFocus(focusRequest!!)
                hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else {
                @Suppress("DEPRECATION")
                val result = audioManager.requestAudioFocus(
                    { },
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
                hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }

            Log.d(TAG, "Focus request: $hasFocus")
            hasFocus
        } catch (e: Exception) {
            Log.w(TAG, "Focus request failed: ${e.message}")
            false
        }
    }

    /**
     * Abandon audio focus after TTS done.
     */
    fun abandonFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(null)
            }
            hasFocus = false
            Log.d(TAG, "Focus abandoned")
        } catch (e: Exception) {
            Log.w(TAG, "Focus abandon failed: ${e.message}")
        }
    }

    /**
     * Check if Neo currently has audio focus.
     */
    fun hasFocus(): Boolean = hasFocus
}
