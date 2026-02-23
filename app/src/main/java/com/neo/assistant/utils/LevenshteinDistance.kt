package com.neo.assistant.utils

/**
 * Levenshtein Distance algorithm for fuzzy string matching.
 * Used by FuzzyMatcher in Phase 5 and contact/app name matching.
 */
object LevenshteinDistance {

    /**
     * Calculates the edit distance between two strings.
     * Lower = more similar. 0 = identical strings.
     */
    fun calculate(s1: String, s2: String): Int {
        val len1 = s1.length
        val len2 = s2.length
        val dp = Array(len1 + 1) { IntArray(len2 + 1) }

        for (i in 0..len1) dp[i][0] = i
        for (j in 0..len2) dp[0][j] = j

        for (i in 1..len1) {
            for (j in 1..len2) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        return dp[len1][len2]
    }

    /**
     * Calculates similarity as a percentage (0.0 to 1.0).
     * 1.0 = identical, 0.0 = completely different.
     */
    fun similarity(s1: String, s2: String): Float {
        val maxLen = maxOf(s1.length, s2.length)
        if (maxLen == 0) return 1.0f
        val distance = calculate(s1.lowercase(), s2.lowercase())
        return 1.0f - (distance.toFloat() / maxLen.toFloat())
    }

    /**
     * Checks if two strings are similar above a given threshold.
     */
    fun isSimilar(s1: String, s2: String, threshold: Float = 0.7f): Boolean {
        return similarity(s1, s2) >= threshold
    }

    /**
     * Finds the best match from a list of candidates.
     * Returns the candidate and its similarity score, or null if none exceed threshold.
     */
    fun findBestMatch(input: String, candidates: Collection<String>, threshold: Float = 0.7f): Pair<String, Float>? {
        var bestMatch: String? = null
        var bestScore = 0f

        for (candidate in candidates) {
            val score = similarity(input, candidate)
            if (score > bestScore) {
                bestScore = score
                bestMatch = candidate
            }
        }

        return if (bestMatch != null && bestScore >= threshold) {
            Pair(bestMatch, bestScore)
        } else null
    }
}
