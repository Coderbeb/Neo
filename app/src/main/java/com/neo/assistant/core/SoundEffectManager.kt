package com.neo.assistant.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SoundEffectManager — plays audio feedback sounds.
 *
 * Uses Android's built-in tones (ToneGenerator) so no external
 * .mp3 files are needed. Can optionally load custom sounds
 * from res/raw/ if they exist.
 *
 * Sound events:
 * - ACTIVATION: beep when Neo wakes up
 * - SUCCESS: pleasant tone after successful command
 * - ERROR: low tone for errors
 * - SLEEP: descending tone when going to sleep
 * - NOTIFICATION: alert tone for notifications
 * - SECURITY: warning tone for PIN prompts
 * - LISTENING: subtle tick when listening starts
 * - EMERGENCY: loud rapid beeps for Pi emergency alerts
 */
@Singleton
class SoundEffectManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "SoundEffects"
        private const val TONE_DURATION_SHORT = 100    // ms
        private const val TONE_DURATION_MEDIUM = 200
        private const val TONE_DURATION_LONG = 400

        // Volume levels (0-100)
        private const val VOL_LOW = 40
        private const val VOL_MEDIUM = 60
        private const val VOL_HIGH = 80
        private const val VOL_MAX = 100
    }

    enum class SoundEvent {
        ACTIVATION,     // Neo wakes up
        SUCCESS,        // Command completed
        ERROR,          // Something went wrong
        SLEEP,          // Going to sleep
        NOTIFICATION,   // Notification received
        SECURITY,       // PIN prompt / security alert
        LISTENING,      // Started listening
        EMERGENCY       // Emergency alert (Pi obstacle)
    }

    private var enabled = true

    // SoundPool for custom sounds (if loaded from res/raw)
    private var soundPool: SoundPool? = null
    private val loadedSounds = mutableMapOf<SoundEvent, Int>()

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        try {
            soundPool = SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()

            // Try loading custom sounds from raw resources
            loadCustomSound(SoundEvent.ACTIVATION, "activation_beep")
            loadCustomSound(SoundEvent.SUCCESS, "success_tone")
            loadCustomSound(SoundEvent.ERROR, "error_tone")
            loadCustomSound(SoundEvent.SLEEP, "sleep_sound")

            Log.i(TAG, "SoundPool initialized, ${loadedSounds.size} custom sounds loaded")
        } catch (e: Exception) {
            Log.w(TAG, "SoundPool init failed, using ToneGenerator fallback: ${e.message}")
        }
    }

    private fun loadCustomSound(event: SoundEvent, resName: String) {
        try {
            val resId = context.resources.getIdentifier(resName, "raw", context.packageName)
            if (resId != 0) {
                val soundId = soundPool?.load(context, resId, 1)
                if (soundId != null && soundId > 0) {
                    loadedSounds[event] = soundId
                }
            }
        } catch (_: Exception) {
            // No custom sound found — will use ToneGenerator fallback
        }
    }

    /**
     * Play a sound for the given event.
     */
    fun play(event: SoundEvent) {
        if (!enabled) return

        // Try custom sound first
        val customSoundId = loadedSounds[event]
        if (customSoundId != null && soundPool != null) {
            val vol = getVolume(event)
            soundPool?.play(customSoundId, vol, vol, 1, 0, 1.0f)
            return
        }

        // Fallback to ToneGenerator
        playTone(event)
    }

    /**
     * Play using built-in Android tones (no .mp3 files needed).
     */
    private fun playTone(event: SoundEvent) {
        Thread {
            try {
                val tone = getToneType(event)
                val volume = getToneVolume(event)
                val duration = getToneDuration(event)

                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, volume)

                when (event) {
                    SoundEvent.ACTIVATION -> {
                        // Rising double beep
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, TONE_DURATION_SHORT)
                        Thread.sleep(150)
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, TONE_DURATION_SHORT)
                    }
                    SoundEvent.SUCCESS -> {
                        // Pleasant ascending 3-tone
                        toneGen.startTone(ToneGenerator.TONE_DTMF_A, 80)
                        Thread.sleep(100)
                        toneGen.startTone(ToneGenerator.TONE_DTMF_B, 80)
                        Thread.sleep(100)
                        toneGen.startTone(ToneGenerator.TONE_DTMF_D, 120)
                    }
                    SoundEvent.ERROR -> {
                        // Low descending tone
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, TONE_DURATION_MEDIUM)
                    }
                    SoundEvent.SLEEP -> {
                        // Soft descending tone
                        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, TONE_DURATION_MEDIUM)
                    }
                    SoundEvent.NOTIFICATION -> {
                        toneGen.startTone(ToneGenerator.TONE_PROP_PROMPT, TONE_DURATION_MEDIUM)
                    }
                    SoundEvent.SECURITY -> {
                        // Warning double tone
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, TONE_DURATION_MEDIUM)
                        Thread.sleep(250)
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, TONE_DURATION_MEDIUM)
                    }
                    SoundEvent.LISTENING -> {
                        // Subtle single tick
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
                    }
                    SoundEvent.EMERGENCY -> {
                        // Loud rapid 5-beep alarm
                        repeat(5) {
                            toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 150)
                            Thread.sleep(200)
                        }
                    }
                }

                Thread.sleep(duration.toLong() + 100)
                toneGen.release()

            } catch (e: Exception) {
                Log.w(TAG, "Tone playback failed: ${e.message}")
            }
        }.start()
    }

    private fun getToneType(event: SoundEvent): Int = when (event) {
        SoundEvent.ACTIVATION -> ToneGenerator.TONE_PROP_BEEP2
        SoundEvent.SUCCESS -> ToneGenerator.TONE_PROP_ACK
        SoundEvent.ERROR -> ToneGenerator.TONE_CDMA_ABBR_ALERT
        SoundEvent.SLEEP -> ToneGenerator.TONE_PROP_ACK
        SoundEvent.NOTIFICATION -> ToneGenerator.TONE_PROP_PROMPT
        SoundEvent.SECURITY -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
        SoundEvent.LISTENING -> ToneGenerator.TONE_PROP_BEEP
        SoundEvent.EMERGENCY -> ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK
    }

    private fun getToneVolume(event: SoundEvent): Int = when (event) {
        SoundEvent.ACTIVATION -> VOL_MEDIUM
        SoundEvent.SUCCESS -> VOL_LOW
        SoundEvent.ERROR -> VOL_HIGH
        SoundEvent.SLEEP -> VOL_LOW
        SoundEvent.NOTIFICATION -> VOL_MEDIUM
        SoundEvent.SECURITY -> VOL_HIGH
        SoundEvent.LISTENING -> VOL_LOW
        SoundEvent.EMERGENCY -> VOL_MAX
    }

    private fun getToneDuration(event: SoundEvent): Int = when (event) {
        SoundEvent.ACTIVATION -> TONE_DURATION_MEDIUM
        SoundEvent.SUCCESS -> TONE_DURATION_MEDIUM
        SoundEvent.ERROR -> TONE_DURATION_LONG
        SoundEvent.SLEEP -> TONE_DURATION_SHORT
        SoundEvent.NOTIFICATION -> TONE_DURATION_MEDIUM
        SoundEvent.SECURITY -> TONE_DURATION_LONG
        SoundEvent.LISTENING -> TONE_DURATION_SHORT
        SoundEvent.EMERGENCY -> TONE_DURATION_LONG
    }

    private fun getVolume(event: SoundEvent): Float = when (event) {
        SoundEvent.ACTIVATION -> 0.6f
        SoundEvent.SUCCESS -> 0.4f
        SoundEvent.ERROR -> 0.8f
        SoundEvent.SLEEP -> 0.3f
        SoundEvent.NOTIFICATION -> 0.6f
        SoundEvent.SECURITY -> 0.8f
        SoundEvent.LISTENING -> 0.3f
        SoundEvent.EMERGENCY -> 1.0f
    }

    /**
     * Enable/disable sound effects.
     */
    fun setEnabled(enable: Boolean) {
        enabled = enable
        Log.i(TAG, "Sound effects ${if (enable) "enabled" else "disabled"}")
    }

    fun isEnabled(): Boolean = enabled

    /**
     * Release resources.
     */
    fun release() {
        soundPool?.release()
        soundPool = null
        loadedSounds.clear()
    }
}
