package com.neo.assistant.core

import com.neo.assistant.utils.Constants
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PreProcessor — Phase 1 of the Command Brain Intelligence Engine.
 *
 * Pipeline:
 * 1. Lowercase
 * 2. Strip wake word ("neo")
 * 3. Remove filler words (umm, uh, hmm, please, kindly, can you, etc.)
 * 4. Normalize Hindi numbers (ek→1, do→2, teen→3, etc.)
 * 5. Normalize English numbers (one→1, two→2, etc.)
 * 6. Apply common substitutions (karr→kar, kardo→kar do, etc.)
 * 7. Apply accent corrections (vatsapp→whatsapp, etc.)
 * 8. Trim extra spaces
 */
@Singleton
class PreProcessor @Inject constructor() {

    companion object {
        private val FILLER_WORDS = setOf(
            "umm", "uh", "uhh", "hmm", "hmmm", "um", "err",
            "please", "kindly", "bhai", "yaar", "bro", "dude",
            "can you", "kya aap", "could you", "would you",
            "mujhe", "zara", "thoda", "ek kaam karo",
            "mere liye", "abhi", "jaldi se", "turant",
            "like", "you know", "basically", "actually",
            "so", "well", "okay so", "right"
        )

        private val ACCENT_CORRECTIONS = mapOf(
            "vatsapp" to "whatsapp",
            "watsapp" to "whatsapp",
            "whatsap" to "whatsapp",
            "watsap" to "whatsapp",
            "wattsapp" to "whatsapp",
            "yuutube" to "youtube",
            "yutube" to "youtube",
            "youtub" to "youtube",
            "googal" to "google",
            "googel" to "google",
            "krome" to "chrome",
            "chrom" to "chrome",
            "instagramm" to "instagram",
            "instagaram" to "instagram",
            "callender" to "calendar",
            "calender" to "calendar",
            "camra" to "camera",
            "camara" to "camera",
            "galery" to "gallery",
            "gallary" to "gallery",
            "setings" to "settings",
            "seting" to "settings",
            "blutooth" to "bluetooth",
            "bloothooth" to "bluetooth",
            "wifai" to "wifi",
            "vaifi" to "wifi",
            "hotspot" to "hotspot",
            "haatspot" to "hotspot",
            "flaash" to "flash",
            "toarch" to "torch"
        )

        private val COMMON_SUBSTITUTIONS = mapOf(
            "karr" to "kar",
            "kardo" to "kar do",
            "kar do" to "karo",
            "krdo" to "karo",
            "kro" to "karo",
            "krna" to "karna",
            "krega" to "karega",
            "bata do" to "batao",
            "btao" to "batao",
            "chalu" to "on",
            "chalu kar" to "on karo",
            "band kar" to "off karo",
            "bnd" to "band",
            "khol" to "open",
            "kholna" to "open",
            "khol do" to "open karo",
            "dikha" to "show",
            "dikhao" to "show karo",
            "bolna" to "speak",
            "bol do" to "bolo",
            "sun" to "listen",
            "padh" to "read",
            "likh" to "write",
            "bhej" to "send",
            "bhej do" to "send karo"
        )

        private val ENGLISH_NUMBERS = mapOf(
            "one" to "1", "two" to "2", "three" to "3", "four" to "4",
            "five" to "5", "six" to "6", "seven" to "7", "eight" to "8",
            "nine" to "9", "ten" to "10", "eleven" to "11", "twelve" to "12",
            "thirteen" to "13", "fourteen" to "14", "fifteen" to "15",
            "twenty" to "20", "thirty" to "30", "forty" to "40",
            "fifty" to "50", "sixty" to "60", "seventy" to "70",
            "eighty" to "80", "ninety" to "90", "hundred" to "100",
            "zero" to "0"
        )
    }

    /**
     * Full preprocessing pipeline.
     */
    fun process(rawInput: String): String {
        var text = rawInput.lowercase().trim()

        // 1. Strip wake word
        text = stripWakeWord(text)

        // 2. Remove filler words
        text = removeFillerWords(text)

        // 3. Accent corrections
        text = applyAccentCorrections(text)

        // 4. Hindi number normalization
        text = normalizeHindiNumbers(text)

        // 5. English number normalization
        text = normalizeEnglishNumbers(text)

        // 6. Common substitutions
        text = applySubstitutions(text)

        // 7. Final cleanup
        text = text.replace(Regex("\\s+"), " ").trim()

        return text
    }

    private fun stripWakeWord(text: String): String {
        return text
            .replace(Regex("^neo\\b"), "")
            .replace(Regex(",\\s*"), " ")
            .trim()
    }

    private fun removeFillerWords(text: String): String {
        var result = text

        // Remove multi-word fillers first
        for (filler in FILLER_WORDS.sortedByDescending { it.length }) {
            result = result.replace(Regex("\\b${Regex.escape(filler)}\\b"), " ")
        }

        return result.replace(Regex("\\s+"), " ").trim()
    }

    private fun applyAccentCorrections(text: String): String {
        var result = text
        for ((wrong, correct) in ACCENT_CORRECTIONS) {
            result = result.replace(Regex("\\b${Regex.escape(wrong)}\\b"), correct)
        }
        return result
    }

    private fun normalizeHindiNumbers(text: String): String {
        var result = text
        for ((word, number) in Constants.HINDI_NUMBER_MAP) {
            result = result.replace(Regex("\\b${Regex.escape(word)}\\b"), number)
        }
        return result
    }

    private fun normalizeEnglishNumbers(text: String): String {
        var result = text
        for ((word, number) in ENGLISH_NUMBERS) {
            result = result.replace(Regex("\\b${Regex.escape(word)}\\b"), number)
        }
        return result
    }

    private fun applySubstitutions(text: String): String {
        var result = text
        for ((from, to) in COMMON_SUBSTITUTIONS) {
            result = result.replace(Regex("\\b${Regex.escape(from)}\\b"), to)
        }
        return result
    }
}
