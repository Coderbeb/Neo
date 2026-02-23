package com.neo.assistant.core

import android.content.Context
import android.database.Cursor
import android.provider.ContactsContract
import android.util.Log
import com.neo.assistant.data.repository.ContactRepository
import com.neo.assistant.utils.LevenshteinDistance
import com.neo.assistant.utils.SoundexAlgorithm
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ContactLoader — loads and indexes all device contacts.
 *
 * Builds in-memory HashMap for fast lookup.
 * Supports partial name matching (first/last name).
 */
@Singleton
class ContactLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contactRepository: ContactRepository
) {
    companion object {
        private const val TAG = "ContactLoader"
    }

    data class ContactInfo(
        val displayName: String,
        val phoneNumbers: List<String>,
        val normalizedName: String,
        val soundex: String
    )

    // Main contact index: normalized name → ContactInfo
    private val contactIndex = mutableMapOf<String, ContactInfo>()

    // Partial name index: partial → full name
    private val partialIndex = mutableMapOf<String, String>()

    val contactCount: Int get() = contactIndex.size

    /**
     * Load all contacts from device.
     */
    fun loadContacts() {
        contactIndex.clear()
        partialIndex.clear()

        try {
            val cursor: Cursor? = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            )

            cursor?.use {
                val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                val tempMap = mutableMapOf<String, MutableList<String>>()

                while (it.moveToNext()) {
                    val name = it.getString(nameIdx) ?: continue
                    val number = it.getString(numIdx)?.replace("[^+0-9]".toRegex(), "") ?: continue

                    tempMap.getOrPut(name) { mutableListOf() }.add(number)
                }

                // Build index
                for ((name, numbers) in tempMap) {
                    val normalized = name.lowercase().trim()
                    val uniqueNumbers = numbers.distinct()
                    val soundex = SoundexAlgorithm.soundex(normalized)

                    val info = ContactInfo(
                        displayName = name,
                        phoneNumbers = uniqueNumbers,
                        normalizedName = normalized,
                        soundex = soundex
                    )

                    contactIndex[normalized] = info

                    // Build partial name index
                    val parts = normalized.split(" ")
                    for (part in parts) {
                        if (part.length >= 2) {
                            partialIndex[part] = normalized
                        }
                    }
                }
            }

            Log.i(TAG, "Loaded ${contactIndex.size} contacts")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to load contacts: ${e.message}")
        }
    }

    /**
     * Find contact by name — 5-strategy matching.
     *
     * 1. Alias table (from ContactRepository)
     * 2. Exact match
     * 3. Contains match
     * 4. Phonetic match (Soundex)
     * 5. Fuzzy match (Levenshtein)
     */
    suspend fun findContact(query: String): ContactMatch {
        val q = query.lowercase().trim()

        // Strategy 1: Check alias table
        val alias = contactRepository.lookupAlias(q)
        if (alias != null) {
            val info = contactIndex[alias.actualName.lowercase()]
            if (info != null) {
                return ContactMatch.Found(info, "alias")
            }
        }

        // Strategy 2: Exact match
        val exact = contactIndex[q]
        if (exact != null) return ContactMatch.Found(exact, "exact")

        // Strategy 3: Contains match
        val containsMatches = contactIndex.filter { it.key.contains(q) || q.contains(it.key) }
        if (containsMatches.size == 1) {
            return ContactMatch.Found(containsMatches.values.first(), "contains")
        }

        // Strategy 3b: Partial name index
        val partial = partialIndex[q]
        if (partial != null) {
            val info = contactIndex[partial]
            if (info != null) return ContactMatch.Found(info, "partial")
        }

        // Strategy 4: Phonetic match (Soundex)
        val querySoundex = SoundexAlgorithm.soundex(q)
        val phoneticMatches = contactIndex.filter { it.value.soundex == querySoundex }
        if (phoneticMatches.size == 1) {
            return ContactMatch.Found(phoneticMatches.values.first(), "phonetic")
        }

        // Strategy 5: Fuzzy match (Levenshtein)
        var bestMatch: ContactInfo? = null
        var bestScore = 0f
        for ((_, info) in contactIndex) {
            val sim = LevenshteinDistance.similarity(q, info.normalizedName)
            if (sim > bestScore && sim >= 0.7f) {
                bestScore = sim
                bestMatch = info
            }
        }
        if (bestMatch != null) {
            return ContactMatch.Found(bestMatch, "fuzzy (${(bestScore * 100).toInt()}%)")
        }

        // Multiple matches — disambiguate
        if (containsMatches.size > 1 || phoneticMatches.size > 1) {
            val matches = (containsMatches + phoneticMatches).values.distinctBy { it.displayName }
            return ContactMatch.Multiple(matches)
        }

        return ContactMatch.NotFound
    }

    sealed class ContactMatch {
        data class Found(val contact: ContactInfo, val strategy: String) : ContactMatch()
        data class Multiple(val contacts: List<ContactInfo>) : ContactMatch()
        data object NotFound : ContactMatch()
    }
}
