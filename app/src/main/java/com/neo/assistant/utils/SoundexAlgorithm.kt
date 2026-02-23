package com.neo.assistant.utils

/**
 * Soundex algorithm for phonetic string matching.
 * Used for contact and app name matching when exact/fuzzy fails.
 * Two names that sound similar will produce the same Soundex code.
 */
object SoundexAlgorithm {

    /**
     * Computes the Soundex code for a given string.
     * Returns a 4-character code (letter + 3 digits).
     */
    fun soundex(input: String): String {
        if (input.isBlank()) return ""

        val cleaned = input.uppercase().filter { it.isLetter() }
        if (cleaned.isEmpty()) return ""

        val result = StringBuilder()
        result.append(cleaned[0])

        val codeMap = mapOf(
            'B' to '1', 'F' to '1', 'P' to '1', 'V' to '1',
            'C' to '2', 'G' to '2', 'J' to '2', 'K' to '2',
            'Q' to '2', 'S' to '2', 'X' to '2', 'Z' to '2',
            'D' to '3', 'T' to '3',
            'L' to '4',
            'M' to '5', 'N' to '5',
            'R' to '6'
        )

        var lastCode = codeMap[cleaned[0]] ?: '0'

        for (i in 1 until cleaned.length) {
            if (result.length >= 4) break

            val code = codeMap[cleaned[i]] ?: continue
            if (code != lastCode) {
                result.append(code)
                lastCode = code
            }
        }

        // Pad with zeros to ensure 4-character code
        while (result.length < 4) result.append('0')

        return result.toString().take(4)
    }

    /**
     * Checks if two strings sound similar (same Soundex code).
     */
    fun soundsLike(s1: String, s2: String): Boolean {
        return soundex(s1) == soundex(s2)
    }

    /**
     * Finds all candidates from a list that sound like the input.
     */
    fun findPhoneticMatches(input: String, candidates: Collection<String>): List<String> {
        val inputCode = soundex(input)
        if (inputCode.isEmpty()) return emptyList()

        return candidates.filter { soundex(it) == inputCode }
    }
}
