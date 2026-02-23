package com.neo.assistant.core

import android.util.Log
import com.neo.assistant.data.repository.SettingsRepository
import com.neo.assistant.voice.TTSManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SetupFlowManager — voice-guided first-time setup wizard.
 *
 * Steps:
 * 1. Welcome message in Hindi
 * 2. Language selection
 * 3. Wake word test ("Neo" 3 times)
 * 4. Security PIN setup
 * 5. Emergency contact (optional)
 * 6. Quick tutorial (5 guided commands)
 * 7. Mark setup complete
 */
@Singleton
class SetupFlowManager @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val ttsManager: TTSManager,
    private val pinManager: PinManager
) {
    companion object {
        private const val TAG = "Setup"
        private const val KEY_SETUP_COMPLETE = "first_setup_complete"
        private const val KEY_LANGUAGE = "language_preference"
        private const val KEY_EMERGENCY_CONTACT = "emergency_contact"
    }

    enum class SetupStep {
        WELCOME,
        LANGUAGE_SELECT,
        WAKE_WORD_TEST,
        PIN_SETUP,
        EMERGENCY_CONTACT,
        TUTORIAL,
        COMPLETE
    }

    var currentStep = SetupStep.WELCOME
        private set

    var wakeWordCount = 0
        private set

    /**
     * Check if first-time setup is needed.
     */
    suspend fun isSetupNeeded(): Boolean {
        val complete = settingsRepository.get(KEY_SETUP_COMPLETE)
        return complete != "true"
    }

    /**
     * Start the setup flow — speaks welcome message.
     */
    fun startSetup() {
        currentStep = SetupStep.WELCOME
        wakeWordCount = 0
        Log.i(TAG, "Starting first-time setup")

        ttsManager.speak(
            "Namaste! Main Neo hun, aapka voice assistant. " +
            "Main aapka phone control karne mein madad karunga. " +
            "Pehle setup karte hain. Kya aap Hindi mein baat karna chahte hain ya English mein?",
            "hi"
        )
        currentStep = SetupStep.LANGUAGE_SELECT
    }

    /**
     * Process user's response during setup.
     */
    suspend fun processResponse(text: String): SetupStep {
        val input = text.lowercase().trim()

        when (currentStep) {
            SetupStep.LANGUAGE_SELECT -> {
                val language = when {
                    input.contains("english") -> "en"
                    input.contains("hindi") || input.contains("hi") -> "hi"
                    else -> "hi" // Default Hindi
                }
                settingsRepository.set(KEY_LANGUAGE, language)
                Log.i(TAG, "Language set: $language")

                ttsManager.speak(
                    "Bahut accha! Ab wake word test karte hain. " +
                    "Mujhe 3 baar 'Neo' boliye. Pehli baar boliye 'Neo'.",
                    language
                )
                currentStep = SetupStep.WAKE_WORD_TEST
            }

            SetupStep.WAKE_WORD_TEST -> {
                if (input.contains("neo")) {
                    wakeWordCount++
                    when (wakeWordCount) {
                        1 -> ttsManager.speak("Sahi! Ab doosri baar boliye 'Neo'.", "hi")
                        2 -> ttsManager.speak("Bahut accha! Ek aur baar boliye 'Neo'.", "hi")
                        3 -> {
                            ttsManager.speak(
                                "Perfect! Wake word kaam kar raha hai. " +
                                "Ab security PIN set karte hain. 4 digit ka PIN boliye.",
                                "hi"
                            )
                            currentStep = SetupStep.PIN_SETUP
                        }
                    }
                } else {
                    ttsManager.speak("'Neo' boliye. Fir se try karein.", "hi")
                }
            }

            SetupStep.PIN_SETUP -> {
                val pin = input.replace(" ", "").filter { it.isDigit() }
                if (pin.length >= 4) {
                    pinManager.setPin(pin.take(4))
                    ttsManager.speak(
                        "PIN set ho gaya! Ab agar chahein toh emergency contact batayein. " +
                        "Contact ka naam boliye ya 'skip' boliye.",
                        "hi"
                    )
                    currentStep = SetupStep.EMERGENCY_CONTACT
                } else {
                    ttsManager.speak("4 digit ka PIN boliye. Jaise: 1 2 3 4.", "hi")
                }
            }

            SetupStep.EMERGENCY_CONTACT -> {
                if (input.contains("skip") || input.contains("nahi")) {
                    startTutorial()
                } else {
                    settingsRepository.set(KEY_EMERGENCY_CONTACT, text)
                    Log.i(TAG, "Emergency contact: $text")
                    ttsManager.speak("$text ko emergency contact set kar diya.", "hi")
                    startTutorial()
                }
            }

            SetupStep.TUTORIAL -> {
                // Tutorial is passive — just instructions
                completeSetup()
            }

            else -> { }
        }

        return currentStep
    }

    private fun startTutorial() {
        currentStep = SetupStep.TUTORIAL
        ttsManager.speak(
            "Setup almost complete! Kuch quick commands try karein: " +
            "'Neo time batao' se time milega. " +
            "'Neo flashlight on karo' se torch jalegi. " +
            "'Neo volume up karo' se volume badhega. " +
            "'Neo battery status' se battery pata chalegi. " +
            "'Neo so ja' se main so jaunga. " +
            "Ab koi bhi command boliye!",
            "hi"
        )
    }

    private suspend fun completeSetup() {
        settingsRepository.set(KEY_SETUP_COMPLETE, "true")
        currentStep = SetupStep.COMPLETE
        Log.i(TAG, "Setup complete ✓")

        ttsManager.speak(
            "Setup ho gaya! Main tayyar hun. " +
            "Jab bhi zaroorat ho, 'Neo' boliye aur apna command dein. " +
            "'Neo madad karo' boliye agar help chahiye.",
            "hi"
        )
    }
}
