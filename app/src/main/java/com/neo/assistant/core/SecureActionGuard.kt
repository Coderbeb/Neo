package com.neo.assistant.core

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SecureActionGuard — checks if actions need PIN verification.
 *
 * Protected actions require PIN before execution.
 * Integrates with StateMachine's WAITING_RESPONSE state.
 */
@Singleton
class SecureActionGuard @Inject constructor(
    private val pinManager: PinManager
) {
    companion object {
        private const val TAG = "SecureGuard"

        // Actions requiring PIN
        private val PROTECTED_ACTIONS = setOf(
            "UNLOCK_PHONE",
            "CHANGE_PIN",
            "LOCK_APP",
            "UNLOCK_APP",
            "EMERGENCY_CALL",
            "SEND_UPI_PAYMENT",
            "READ_SMS",
            "READ_SMS_FROM",
            "OPEN_SETTINGS"
        )

        // High-risk actions (double confirm)
        private val HIGH_RISK_ACTIONS = setOf(
            "SEND_UPI_PAYMENT",
            "CHANGE_PIN"
        )
    }

    /**
     * Check if action requires PIN.
     */
    suspend fun requiresPin(commandId: String): Boolean {
        if (!pinManager.isPinSet()) return false
        return commandId.uppercase() in PROTECTED_ACTIONS
    }

    /**
     * Check if action needs double confirmation.
     */
    fun requiresDoubleConfirm(commandId: String): Boolean {
        return commandId.uppercase() in HIGH_RISK_ACTIONS
    }

    /**
     * Verify PIN for protected action.
     */
    suspend fun verifyForAction(pin: String, commandId: String): GuardResult {
        if (!requiresPin(commandId)) {
            return GuardResult.Allowed
        }

        return when (val result = pinManager.verifyPin(pin)) {
            is PinManager.PinResult.Success -> {
                Log.i(TAG, "Action $commandId authorized ✓")
                GuardResult.Allowed
            }
            is PinManager.PinResult.Wrong -> GuardResult.Denied(result.message)
            is PinManager.PinResult.LockedOut -> GuardResult.Denied(result.message)
            is PinManager.PinResult.IntruderDetected -> GuardResult.Denied(result.message)
            is PinManager.PinResult.NoPinSet -> GuardResult.Allowed
        }
    }

    sealed class GuardResult {
        data object Allowed : GuardResult()
        data class Denied(val message: String) : GuardResult()
        data class NeedPin(val prompt: String) : GuardResult()
    }
}
