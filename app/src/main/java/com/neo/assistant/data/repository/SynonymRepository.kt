package com.neo.assistant.data.repository

import com.neo.assistant.data.dao.SynonymDao
import com.neo.assistant.data.entities.Synonym
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SynonymRepository — loads all synonyms into an in-memory HashMap at startup
 * for O(1) phrase → commandId lookups. This is the fastest phase in the Command Brain.
 */
@Singleton
class SynonymRepository @Inject constructor(
    private val synonymDao: SynonymDao
) {
    // In-memory map: phrase → commandId (loaded once at startup)
    private val phraseMap = HashMap<String, String>(4000)

    // Reverse map: commandId → list of phrases
    private val commandPhraseMap = HashMap<String, MutableList<String>>()

    val isLoaded: Boolean get() = phraseMap.isNotEmpty()

    /**
     * Loads all synonyms from database into memory.
     * Called once during NeoForegroundService startup.
     */
    suspend fun loadAll() {
        val synonyms = synonymDao.getAll()
        phraseMap.clear()
        commandPhraseMap.clear()

        for (synonym in synonyms) {
            val phrase = synonym.phrase.lowercase().trim()
            phraseMap[phrase] = synonym.commandId

            commandPhraseMap.getOrPut(synonym.commandId) { mutableListOf() }
                .add(phrase)
        }
    }

    /**
     * O(1) lookup: returns commandId for exact phrase match.
     */
    fun lookup(phrase: String): String? {
        return phraseMap[phrase.lowercase().trim()]
    }

    /**
     * Returns all known phrases (for fuzzy matching candidates).
     */
    fun getAllPhrases(): Set<String> = phraseMap.keys

    /**
     * Returns all phrases for a given command (for context/help).
     */
    fun getPhrasesForCommand(commandId: String): List<String> {
        return commandPhraseMap[commandId] ?: emptyList()
    }

    /**
     * Adds a new synonym at runtime (e.g., from Gemini learning).
     */
    suspend fun addSynonym(phrase: String, commandId: String, language: String = "en") {
        val synonym = Synonym(
            phrase = phrase.lowercase().trim(),
            commandId = commandId,
            language = language
        )
        synonymDao.insert(synonym)
        phraseMap[synonym.phrase] = commandId
        commandPhraseMap.getOrPut(commandId) { mutableListOf() }.add(synonym.phrase)
    }

    /**
     * Returns total synonym count.
     */
    suspend fun getCount(): Int = synonymDao.getCount()
}
