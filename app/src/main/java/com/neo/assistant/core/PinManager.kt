package com.neo.assistant.core

import android.util.Log
import com.neo.assistant.data.repository.SettingsRepository
import com.neo.assistant.executor.CameraController
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PinManager — security PIN system with SHA-256 hashing.
 *
 * - Set PIN: hash with random salt, store in UserSettings
 * - Verify PIN: hash input with stored salt, compare
 * - 3 attempts → 5-minute lockout + intruder selfie
 */
@Singleton
class PinManager @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val feedbackManager: FeedbackManager,
    private val cameraController: CameraController
) {
    companion object {
        private const val TAG = "PinManager"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_LOCKOUT_UNTIL = "lockout_until"
        private const val MAX_ATTEMPTS = 3
        private const val LOCKOUT_MS = 5 * 60 * 1000L // 5 minutes
    }

    private var failedAttempts = 0

    /**
     * Check if PIN is set.
     */
    suspend fun isPinSet(): Boolean {
        return settingsRepository.get(KEY_PIN_HASH) != null
    }

    /**
     * Set a new PIN.
     */
    suspend fun setPin(pin: String): Boolean {
        if (pin.length < 4) return false

        val salt = generateSalt()
        val hash = hashPin(pin, salt)

        settingsRepository.set(KEY_PIN_HASH, hash)
        settingsRepository.set(KEY_PIN_SALT, salt)
        failedAttempts = 0

        Log.i(TAG, "PIN set successfully")
        return true
    }

    /**
     * Verify PIN input.
     * Returns: true if match, false if wrong + handles lockout.
     */
    suspend fun verifyPin(input: String): PinResult {
        // Check lockout
        val lockoutUntil = settingsRepository.get(KEY_LOCKOUT_UNTIL)?.toLongOrNull() ?: 0
        if (System.currentTimeMillis() < lockoutUntil) {
            val remaining = (lockoutUntil - System.currentTimeMillis()) / 1000
            return PinResult.LockedOut("PIN locked. ${remaining} second baad try karein.")
        }

        val storedHash = settingsRepository.get(KEY_PIN_HASH) ?: return PinResult.NoPinSet
        val storedSalt = settingsRepository.get(KEY_PIN_SALT) ?: return PinResult.NoPinSet

        val inputHash = hashPin(input, storedSalt)

        return if (inputHash == storedHash) {
            failedAttempts = 0
            feedbackManager.buzzSuccess()
            Log.i(TAG, "PIN verified ✓")
            PinResult.Success
        } else {
            failedAttempts++
            Log.w(TAG, "PIN failed (attempt $failedAttempts/$MAX_ATTEMPTS)")

            if (failedAttempts >= MAX_ATTEMPTS) {
                // Lockout + intruder selfie
                val lockout = System.currentTimeMillis() + LOCKOUT_MS
                settingsRepository.set(KEY_LOCKOUT_UNTIL, lockout.toString())
                feedbackManager.onIntruderDetected()
                cameraController.captureIntruderSelfie()
                failedAttempts = 0

                PinResult.IntruderDetected(
                    "PIN $MAX_ATTEMPTS baar galat. 5 minute lockout. Intruder photo li gayi hai."
                )
            } else {
                feedbackManager.buzzError()
                PinResult.Wrong(
                    "Galat PIN. ${MAX_ATTEMPTS - failedAttempts} chance bache hain."
                )
            }
        }
    }

    /**
     * Change existing PIN (requires old PIN verification first).
     */
    suspend fun changePin(oldPin: String, newPin: String): PinResult {
        val verify = verifyPin(oldPin)
        if (verify != PinResult.Success) return verify

        return if (setPin(newPin)) {
            PinResult.Success
        } else {
            PinResult.Wrong("Naya PIN set nahi ho paya")
        }
    }

    // ─── PIN Results ────────────────────────────────────────────────────────

    sealed class PinResult {
        data object Success : PinResult()
        data object NoPinSet : PinResult()
        data class Wrong(val message: String) : PinResult()
        data class LockedOut(val message: String) : PinResult()
        data class IntruderDetected(val message: String) : PinResult()
    }

    // ─── Crypto ─────────────────────────────────────────────────────────────

    private fun generateSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }

    private fun hashPin(pin: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt.toByteArray())
        val hash = md.digest(pin.toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }
}
