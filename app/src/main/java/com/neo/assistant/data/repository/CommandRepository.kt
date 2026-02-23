package com.neo.assistant.data.repository

import com.neo.assistant.data.dao.CommandHistoryDao
import com.neo.assistant.data.dao.FailedCommandDao
import com.neo.assistant.data.dao.LearnedCommandDao
import com.neo.assistant.data.entities.CommandHistory
import com.neo.assistant.data.entities.FailedCommand
import com.neo.assistant.data.entities.LearnedCommand
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CommandRepository — manages learned commands, failed command queue, and command history.
 * Learned commands are loaded into memory for O(1) lookup.
 */
@Singleton
class CommandRepository @Inject constructor(
    private val learnedCommandDao: LearnedCommandDao,
    private val failedCommandDao: FailedCommandDao,
    private val commandHistoryDao: CommandHistoryDao
) {
    // In-memory map: inputText → LearnedCommand
    private val learnedMap = HashMap<String, LearnedCommand>(500)

    val isLoaded: Boolean get() = true // always available

    /**
     * Loads all learned commands into memory.
     */
    suspend fun loadLearnedCommands() {
        val commands = learnedCommandDao.getAll()
        learnedMap.clear()
        for (cmd in commands) {
            learnedMap[cmd.inputText.lowercase().trim()] = cmd
        }
    }

    /**
     * O(1) lookup for learned command by input text.
     */
    fun lookupLearned(inputText: String): LearnedCommand? {
        return learnedMap[inputText.lowercase().trim()]
    }

    /**
     * Saves a newly learned command (from Gemini or user confirmation).
     */
    suspend fun saveLearnedCommand(inputText: String, commandId: String, confidence: Float, needsVerification: Boolean = false) {
        val command = LearnedCommand(
            inputText = inputText.lowercase().trim(),
            commandId = commandId,
            confidence = confidence,
            needsVerification = needsVerification,
            usageCount = 1
        )
        learnedCommandDao.insert(command)
        learnedMap[command.inputText] = command
    }

    /**
     * Increments usage count for a learned command.
     */
    suspend fun incrementUsage(inputText: String) {
        learnedCommandDao.updateUsageCount(inputText.lowercase().trim())
    }

    // ─── Failed Commands (for Gemini learning) ──────────────────────────────

    suspend fun addFailedCommand(inputText: String, context: String, foregroundApp: String) {
        failedCommandDao.insert(
            FailedCommand(
                inputText = inputText,
                context = context,
                foregroundApp = foregroundApp
            )
        )
    }

    suspend fun getUnresolvedFailedCommands(): List<FailedCommand> {
        return failedCommandDao.getUnresolved()
    }

    suspend fun markFailedCommandResolved(id: Long, resolution: String) {
        failedCommandDao.markResolved(id, resolution)
    }

    // ─── Command History ────────────────────────────────────────────────────

    suspend fun addToHistory(inputText: String, resolvedCommand: String, wasSuccessful: Boolean, responseText: String) {
        commandHistoryDao.insert(
            CommandHistory(
                inputText = inputText,
                resolvedCommand = resolvedCommand,
                wasSuccessful = wasSuccessful,
                responseText = responseText
            )
        )
        commandHistoryDao.deleteOldEntries(200)
    }

    suspend fun getRecentHistory(limit: Int = 5): List<CommandHistory> {
        return commandHistoryDao.getLast5()
    }

    /**
     * Returns context string (last 3 commands) for failed command resolution.
     */
    suspend fun getContextString(): String {
        val recent = commandHistoryDao.getLast5().take(3)
        return recent.joinToString("; ") { "${it.inputText}→${it.resolvedCommand}" }
    }
}
