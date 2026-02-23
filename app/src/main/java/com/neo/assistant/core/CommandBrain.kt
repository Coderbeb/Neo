package com.neo.assistant.core

import com.neo.assistant.data.repository.CommandRepository
import com.neo.assistant.data.repository.SynonymRepository
import com.neo.assistant.utils.Constants
import com.neo.assistant.utils.LevenshteinDistance
import com.neo.assistant.utils.LogManager
import com.neo.assistant.utils.SoundexAlgorithm
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CommandBrain — the 6-phase intelligence engine.
 *
 * Phase 1: PreProcessor (done externally)
 * Phase 2: Exact Match (O(1) synonym lookup)
 * Phase 3: Learned Commands (from Gemini learning)
 * Phase 4: Fuzzy Match (Levenshtein + Soundex)
 * Phase 5: Pattern Match (regex-based for parameterized commands)
 * Phase 6: Gemini API Fallback (not implemented yet — Phase 8)
 *
 * Returns a CommandAction for the ActionExecutor.
 */
@Singleton
class CommandBrain @Inject constructor(
    private val preProcessor: PreProcessor,
    private val synonymRepository: SynonymRepository,
    private val commandRepository: CommandRepository,
    private val logManager: LogManager
) {
    companion object {
        private const val TAG = "CommandBrain"
        private const val FUZZY_THRESHOLD = 0.70 // 70% minimum similarity
    }

    /**
     * Processes raw user input through all phases.
     * Returns the resolved CommandAction.
     */
    suspend fun process(rawInput: String): CommandAction {
        // Phase 1: PreProcess
        val processed = preProcessor.process(rawInput)
        logManager.logInfo(TAG, "Preprocessed: \"$processed\"")

        if (processed.isBlank()) {
            return CommandAction.Unknown(rawInput)
        }

        // Phase 2: Exact Match (O(1) in synonym HashMap)
        val exactMatch = synonymRepository.lookup(processed)
        if (exactMatch != null) {
            logManager.logCommand(exactMatch, "Phase 2: Exact Match")
            return commandIdToAction(exactMatch, processed)
        }

        // Phase 3: Learned Commands
        val learned = commandRepository.lookupLearned(processed)
        if (learned != null) {
            commandRepository.incrementUsage(processed)
            logManager.logCommand(learned.commandId, "Phase 3: Learned (usage: ${learned.usageCount})")
            return commandIdToAction(learned.commandId, processed)
        }

        // Phase 4: Fuzzy Match
        val fuzzyResult = fuzzyMatch(processed)
        if (fuzzyResult != null) {
            logManager.logCommand(fuzzyResult.first, "Phase 4: Fuzzy Match (${String.format("%.0f%%", fuzzyResult.second * 100)})")
            return commandIdToAction(fuzzyResult.first, processed)
        }

        // Phase 5: Pattern Match (regex-based for parameterized commands)
        val patternResult = patternMatch(processed)
        if (patternResult != null) {
            logManager.logCommand("Pattern", "Phase 5: Pattern Match")
            return patternResult
        }

        // Phase 6: Gemini Fallback (to be implemented in Phase 8)
        logManager.logWarning(TAG, "No match found: \"$processed\"")

        // Save to failed commands for Gemini learning
        val context = commandRepository.getContextString()
        commandRepository.addFailedCommand(
            inputText = processed,
            context = context,
            foregroundApp = com.neo.assistant.service.AccessibilityBridge.currentPackageName
        )

        return CommandAction.Unknown(rawInput)
    }

    /**
     * Phase 4: Fuzzy Match using Levenshtein distance + Soundex.
     */
    private fun fuzzyMatch(text: String): Pair<String, Double>? {
        var bestMatch: String? = null
        var bestCommandId: String? = null
        var bestSimilarity = 0.0

        for (phrase in synonymRepository.getAllPhrases()) {
            // Levenshtein similarity
            val levSimilarity = LevenshteinDistance.similarity(text, phrase)

            // Soundex bonus: if phonetic codes match, boost similarity
            val soundexBonus = if (SoundexAlgorithm.soundsLike(text, phrase)) 0.10 else 0.0

            val totalSimilarity = levSimilarity + soundexBonus

            if (totalSimilarity > bestSimilarity) {
                bestSimilarity = totalSimilarity
                bestMatch = phrase
                bestCommandId = synonymRepository.lookup(phrase)
            }
        }

        return if (bestSimilarity >= FUZZY_THRESHOLD && bestCommandId != null) {
            Pair(bestCommandId, bestSimilarity)
        } else {
            null
        }
    }

    /**
     * Phase 5: Pattern Match — regex-based extraction for parameterized commands.
     */
    private fun patternMatch(text: String): CommandAction? {
        return when {
            // Open app: "open whatsapp", "whatsapp kholo"
            text.matches(Regex("(?:open|kholo|launch|start|chalo)\\s+(.+)")) -> {
                val app = text.replace(Regex("^(?:open|kholo|launch|start|chalo)\\s+"), "")
                CommandAction.OpenApp(app)
            }
            text.matches(Regex("(.+?)\\s+(?:kholo|open karo|chalu karo)")) -> {
                val app = text.replace(Regex("\\s+(?:kholo|open karo|chalu karo)$"), "")
                CommandAction.OpenApp(app)
            }

            // Call: "call mom", "mom ko call karo"
            text.matches(Regex("(?:call|phone)\\s+(.+)")) -> {
                val contact = text.replace(Regex("^(?:call|phone)\\s+"), "")
                CommandAction.MakeCall(contact)
            }
            text.matches(Regex("(.+?)\\s+ko\\s+(?:call|phone)\\s*(?:karo|kar|lagao)?")) -> {
                val contact = text.replace(Regex("\\s+ko\\s+(?:call|phone).*$"), "")
                CommandAction.MakeCall(contact)
            }

            // Dial number
            text.matches(Regex("dial\\s+([\\d\\s]+)")) -> {
                val number = text.replace(Regex("^dial\\s+"), "").replace(" ", "")
                CommandAction.DialNumber(number)
            }

            // Send SMS: "send message to mom hi how are you"
            text.matches(Regex("(?:send|bhej)\\s+(?:message|sms|text)\\s+(?:to|ko)\\s+(.+?)\\s+(?:message|likhna|bolo)?\\s*(.+)")) -> {
                val match = Regex("(?:send|bhej)\\s+(?:message|sms|text)\\s+(?:to|ko)\\s+(.+?)\\s+(.+)").find(text)
                if (match != null) {
                    CommandAction.SendSms(match.groupValues[1], match.groupValues[2])
                } else null
            }

            // WhatsApp message: "whatsapp mom hello"
            text.matches(Regex("(?:whatsapp|wa)\\s+(.+?)\\s+(.+)")) -> {
                val match = Regex("(?:whatsapp|wa)\\s+(.+?)\\s+(.+)").find(text)
                if (match != null) {
                    CommandAction.SendWhatsApp(match.groupValues[1], match.groupValues[2])
                } else null
            }

            // Type text: "type hello world"
            text.matches(Regex("(?:type|likho|likh)\\s+(.+)")) -> {
                val textToType = text.replace(Regex("^(?:type|likho|likh)\\s+"), "")
                CommandAction.TypeText(textToType)
            }

            // Tap text: "tap on submit button"
            text.matches(Regex("(?:tap|click|press|daba|dabao)\\s+(?:on\\s+)?(.+)")) -> {
                val target = text.replace(Regex("^(?:tap|click|press|daba|dabao)\\s+(?:on\\s+)?"), "")
                CommandAction.TapText(target)
            }

            // Search Google: "search google for weather"
            text.matches(Regex("(?:search|google)\\s+(?:for|pe|par|mein)?\\s*(.+)")) -> {
                val query = text.replace(Regex("^(?:search|google)\\s+(?:for|pe|par|mein)?\\s*"), "")
                CommandAction.SearchGoogle(query)
            }

            // Search YouTube: "youtube pe dance video"
            text.matches(Regex("(?:youtube|yt)\\s+(?:pe|par|mein|search|play)?\\s*(.+)")) -> {
                val query = text.replace(Regex("^(?:youtube|yt)\\s+(?:pe|par|mein|search|play)?\\s*"), "")
                CommandAction.PlayYouTube(query)
            }

            // Set volume: "volume 50 percent" or "volume set to 5"
            text.matches(Regex("volume\\s+(?:set\\s+(?:to\\s+)?)?(?:to\\s+)?(\\d+)\\s*(?:percent)?")) -> {
                val level = Regex("(\\d+)").find(text)?.value?.toIntOrNull() ?: 50
                CommandAction.SetVolume(level)
            }

            // Set brightness: "brightness 80"
            text.matches(Regex("brightness\\s+(?:set\\s+(?:to\\s+)?)?(?:to\\s+)?(\\d+)")) -> {
                val level = Regex("(\\d+)").find(text)?.value?.toIntOrNull() ?: 50
                CommandAction.SetBrightness(level)
            }

            // Calculator: "calculate 5 + 3"
            text.matches(Regex("(?:calculate|calculator|hisab|kya hota hai)\\s+(.+)")) -> {
                val expr = text.replace(Regex("^(?:calculate|calculator|hisab|kya hota hai)\\s+"), "")
                CommandAction.Calculator(expr)
            }

            // Navigate: "navigate to delhi"
            text.matches(Regex("(?:navigate|take me|le chalo|rasta batao)\\s+(?:to|ko)?\\s*(.+)")) -> {
                val place = text.replace(Regex("^(?:navigate|take me|le chalo|rasta batao)\\s+(?:to|ko)?\\s*"), "")
                CommandAction.NavigateTo(place)
            }

            // Note: "note this meeting at 3pm"
            text.matches(Regex("(?:note|take note|likho|yaad rakho)\\s+(?:this)?\\s*(.+)")) -> {
                val note = text.replace(Regex("^(?:note|take note|likho|yaad rakho)\\s+(?:this)?\\s*"), "")
                CommandAction.TakeNote(note)
            }

            else -> null
        }
    }

    /**
     * Maps a commandId string to the appropriate CommandAction.
     */
    private fun commandIdToAction(commandId: String, rawText: String): CommandAction {
        return when (commandId) {
            // Navigation
            Constants.CMD_GO_HOME -> CommandAction.GoHome
            Constants.CMD_GO_BACK -> CommandAction.GoBack
            Constants.CMD_RECENT_APPS -> CommandAction.RecentApps
            Constants.CMD_OPEN_NOTIFICATIONS -> CommandAction.OpenNotifications
            Constants.CMD_OPEN_QUICK_SETTINGS -> CommandAction.OpenQuickSettings
            Constants.CMD_SCROLL_DOWN -> CommandAction.ScrollDown
            Constants.CMD_SCROLL_UP -> CommandAction.ScrollUp
            Constants.CMD_SWIPE_LEFT -> CommandAction.SwipeLeft
            Constants.CMD_SWIPE_RIGHT -> CommandAction.SwipeRight
            Constants.CMD_LOCK_SCREEN -> CommandAction.LockScreen

            // App
            Constants.CMD_OPEN_APP -> CommandAction.OpenApp(extractParam(rawText, "open|kholo"))
            Constants.CMD_CLOSE_APP -> CommandAction.CloseApp(extractParam(rawText, "close|band karo"))
            Constants.CMD_LIST_APPS -> CommandAction.ListApps
            Constants.CMD_SWITCH_APP -> CommandAction.SwitchApp
            Constants.CMD_CLEAR_NOTIFICATIONS -> CommandAction.ClearNotifications

            // Screen
            Constants.CMD_READ_SCREEN -> CommandAction.ReadScreen
            Constants.CMD_LIST_CLICKABLES -> CommandAction.ListClickables
            Constants.CMD_CLEAR_TEXT -> CommandAction.ClearText
            Constants.CMD_FOCUS_NEXT -> CommandAction.FocusNext
            Constants.CMD_FOCUS_PREVIOUS -> CommandAction.FocusPrevious

            // Hardware
            Constants.CMD_WIFI_ON -> CommandAction.WifiOn
            Constants.CMD_WIFI_OFF -> CommandAction.WifiOff
            Constants.CMD_BLUETOOTH_ON -> CommandAction.BluetoothOn
            Constants.CMD_BLUETOOTH_OFF -> CommandAction.BluetoothOff
            Constants.CMD_FLASHLIGHT_ON -> CommandAction.FlashlightOn
            Constants.CMD_FLASHLIGHT_OFF -> CommandAction.FlashlightOff
            Constants.CMD_HOTSPOT_ON -> CommandAction.HotspotOn
            Constants.CMD_HOTSPOT_OFF -> CommandAction.HotspotOff
            Constants.CMD_VOLUME_UP -> CommandAction.VolumeUp
            Constants.CMD_VOLUME_DOWN -> CommandAction.VolumeDown
            Constants.CMD_VOLUME_MUTE -> CommandAction.VolumeMute
            Constants.CMD_VOLUME_FULL -> CommandAction.VolumeFull
            Constants.CMD_DND_ON -> CommandAction.DndOn
            Constants.CMD_DND_OFF -> CommandAction.DndOff
            Constants.CMD_BRIGHTNESS_UP -> CommandAction.BrightnessUp
            Constants.CMD_BRIGHTNESS_DOWN -> CommandAction.BrightnessDown
            Constants.CMD_BRIGHTNESS_FULL -> CommandAction.BrightnessFull
            Constants.CMD_BATTERY_STATUS -> CommandAction.BatteryStatus
            Constants.CMD_LOCATION_ON -> CommandAction.LocationOn
            Constants.CMD_LOCATION_OFF -> CommandAction.LocationOff
            Constants.CMD_AUTO_ROTATE_ON -> CommandAction.AutoRotateOn
            Constants.CMD_AUTO_ROTATE_OFF -> CommandAction.AutoRotateOff
            Constants.CMD_AIRPLANE_ON -> CommandAction.AirplaneOn
            Constants.CMD_AIRPLANE_OFF -> CommandAction.AirplaneOff
            Constants.CMD_MOBILE_DATA_ON -> CommandAction.MobileDataOn
            Constants.CMD_MOBILE_DATA_OFF -> CommandAction.MobileDataOff

            // Calls
            Constants.CMD_MAKE_CALL -> CommandAction.MakeCall(extractParam(rawText, "call"))
            Constants.CMD_ANSWER_CALL -> CommandAction.AnswerCall
            Constants.CMD_END_CALL -> CommandAction.EndCall
            Constants.CMD_REJECT_CALL -> CommandAction.RejectCall
            Constants.CMD_SPEAKER_ON -> CommandAction.SpeakerOn
            Constants.CMD_SPEAKER_OFF -> CommandAction.SpeakerOff
            Constants.CMD_MUTE_CALL -> CommandAction.MuteCall
            Constants.CMD_UNMUTE_CALL -> CommandAction.UnmuteCall
            Constants.CMD_REDIAL -> CommandAction.Redial

            // Media
            Constants.CMD_MEDIA_PLAY -> CommandAction.MediaPlay
            Constants.CMD_MEDIA_PAUSE -> CommandAction.MediaPause
            Constants.CMD_MEDIA_NEXT -> CommandAction.MediaNext
            Constants.CMD_MEDIA_PREVIOUS -> CommandAction.MediaPrevious
            Constants.CMD_MEDIA_STOP -> CommandAction.MediaStop

            // Utilities
            Constants.CMD_TELL_TIME -> CommandAction.TellTime
            Constants.CMD_TELL_DATE -> CommandAction.TellDate
            Constants.CMD_TAKE_PHOTO -> CommandAction.TakePhoto
            Constants.CMD_READ_NOTES -> CommandAction.ReadNotes

            // Security
            Constants.CMD_UNLOCK_PHONE -> CommandAction.UnlockPhone
            Constants.CMD_LOCK_PHONE -> CommandAction.LockPhone
            Constants.CMD_EMERGENCY_CALL -> CommandAction.EmergencyCall

            // Meta
            Constants.CMD_HELP -> CommandAction.Help
            Constants.CMD_STOP_CANCEL -> CommandAction.StopCancel
            Constants.CMD_REPEAT_LAST -> CommandAction.RepeatLast
            Constants.CMD_SPEAK_SLOWER -> CommandAction.SpeakSlower
            Constants.CMD_SPEAK_FASTER -> CommandAction.SpeakFaster
            Constants.CMD_OPEN_SETTINGS -> CommandAction.OpenSettings

            // Unknown
            else -> CommandAction.Unknown(rawText)
        }
    }

    /**
     * Extracts a parameter from raw text after removing known patterns.
     */
    private fun extractParam(text: String, patterns: String): String {
        return text.replace(Regex("(?:$patterns)\\s*", RegexOption.IGNORE_CASE), "").trim()
    }
}
