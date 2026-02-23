package com.neo.assistant.utils

/**
 * Detects whether the user spoke in Hindi, English, or Hinglish.
 * Used for Language Mirroring — Neo responds in the same language the user speaks.
 */
object LanguageDetector {

    enum class Language(val code: String, val displayName: String) {
        HINDI("hi", "Hindi"),
        ENGLISH("en", "English"),
        HINGLISH("hinglish", "Hinglish")
    }

    /**
     * Detects language by counting Hindi vs English words.
     * If >60% Hindi words → Hindi
     * If <20% Hindi words → English
     * Otherwise → Hinglish (mixed)
     */
    fun detect(text: String): Language {
        val words = text.lowercase().split("\\s+".toRegex())
        if (words.isEmpty()) return Language.ENGLISH

        var hindiCount = 0
        var totalMeaningful = 0

        for (word in words) {
            val cleaned = word.replace(Regex("[^a-zA-Z]"), "")
            if (cleaned.length < 2) continue  // skip single chars

            totalMeaningful++
            if (cleaned in Constants.HINDI_WORDS) {
                hindiCount++
            }
        }

        if (totalMeaningful == 0) return Language.ENGLISH

        val hindiPercentage = hindiCount.toFloat() / totalMeaningful.toFloat()

        return when {
            hindiPercentage > 0.60f -> Language.HINDI
            hindiPercentage < 0.20f -> Language.ENGLISH
            else -> Language.HINGLISH
        }
    }

    /**
     * Checks if text contains Devanagari characters (real Hindi script).
     * If yes → always Hindi.
     */
    fun containsDevanagari(text: String): Boolean {
        return text.any { it.code in 0x0900..0x097F }
    }

    /**
     * Smart detection that also considers Devanagari script.
     */
    fun detectSmart(text: String): Language {
        if (containsDevanagari(text)) return Language.HINDI
        return detect(text)
    }
}
