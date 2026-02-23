package com.neo.assistant.core

/**
 * NeoState — represents the voice assistant's current operational state.
 *
 * State transitions:
 * SLEEPING → ACTIVE (wake word detected)
 * ACTIVE → EXECUTING (command received)
 * ACTIVE → SLEEPING (idle timeout 60s)
 * EXECUTING → ACTIVE (action done + TTS response)
 * EXECUTING → WAITING_RESPONSE (Neo asks a question)
 * WAITING_RESPONSE → EXECUTING (answer received)
 * WAITING_RESPONSE → ACTIVE (10s answer timeout)
 */
sealed class NeoState {
    data object Sleeping : NeoState()
    data object Active : NeoState()
    data object Executing : NeoState()
    data object WaitingResponse : NeoState()

    val name: String get() = when (this) {
        is Sleeping -> "SLEEPING"
        is Active -> "ACTIVE"
        is Executing -> "EXECUTING"
        is WaitingResponse -> "WAITING_RESPONSE"
    }
}
