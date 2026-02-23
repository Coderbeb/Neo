package com.neo.assistant.executor

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.AudioManager
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.neo.assistant.utils.LevenshteinDistance
import com.neo.assistant.utils.SoundexAlgorithm
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CallController — manages phone calls, SMS, and contact resolution.
 *
 * Loads contacts into memory at startup for fast fuzzy matching.
 * Handles:
 * - Make/answer/end/reject calls
 * - Speaker/mute toggle
 * - SMS send/read
 */
@Singleton
class CallController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "CallCtrl"
    }

    // Contact index: lowercase name → phone number
    private val contactIndex = mutableMapOf<String, String>()
    private var lastDialedNumber: String? = null

    init {
        loadContacts()
    }

    private fun loadContacts() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) return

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
            while (it.moveToNext()) {
                val name = it.getString(0)?.lowercase() ?: continue
                val number = it.getString(1) ?: continue
                contactIndex[name] = number.replace(Regex("[\\s\\-()]"), "")
            }
        }
        Log.i(TAG, "Loaded ${contactIndex.size} contacts")
    }

    fun makeCall(contactName: String): ActionExecutor.ExecutionResult {
        val number = resolveContact(contactName.lowercase())
            ?: return ActionExecutor.ExecutionResult(false,
                ResponseTemplates.format(ResponseTemplates.CONTACT_NOT_FOUND_HI, "name" to contactName))

        return try {
            lastDialedNumber = number
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true,
                ResponseTemplates.format(ResponseTemplates.CALLING_HI, "name" to contactName))
        } catch (e: SecurityException) {
            ActionExecutor.ExecutionResult(false, "Call permission nahi hai")
        }
    }

    fun dialNumber(number: String): ActionExecutor.ExecutionResult {
        return try {
            lastDialedNumber = number
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true,
                ResponseTemplates.format(ResponseTemplates.CALLING_HI, "name" to number))
        } catch (e: SecurityException) {
            ActionExecutor.ExecutionResult(false, "Call permission nahi hai")
        }
    }

    @Suppress("MissingPermission")
    fun answerCall(): ActionExecutor.ExecutionResult {
        return try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            telecom.acceptRingingCall()
            ActionExecutor.ExecutionResult(true, ResponseTemplates.CALL_ANSWERED_HI)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Call answer nahi ho paya")
        }
    }

    @Suppress("MissingPermission")
    fun endCall(): ActionExecutor.ExecutionResult {
        return try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            telecom.endCall()
            ActionExecutor.ExecutionResult(true, ResponseTemplates.CALL_ENDED_HI)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Call end nahi ho paya")
        }
    }

    fun rejectCall(): ActionExecutor.ExecutionResult {
        return endCall().copy(responseText = ResponseTemplates.CALL_REJECTED_HI)
    }

    fun setSpeaker(enabled: Boolean): ActionExecutor.ExecutionResult {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.isSpeakerphoneOn = enabled
        val msg = if (enabled) ResponseTemplates.SPEAKER_ON_HI else ResponseTemplates.SPEAKER_OFF_HI
        return ActionExecutor.ExecutionResult(true, msg)
    }

    fun setMute(enabled: Boolean): ActionExecutor.ExecutionResult {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.isMicrophoneMute = enabled
        val msg = if (enabled) "Call mute kar diya hai" else "Call unmute kar diya hai"
        return ActionExecutor.ExecutionResult(true, msg)
    }

    fun redial(): ActionExecutor.ExecutionResult {
        val number = lastDialedNumber ?: return ActionExecutor.ExecutionResult(false, "Koi last number nahi hai")
        return dialNumber(number)
    }

    // ─── SMS ────────────────────────────────────────────────────────────────

    @Suppress("MissingPermission")
    fun sendSms(contactName: String, message: String): ActionExecutor.ExecutionResult {
        val number = resolveContact(contactName.lowercase())
            ?: return ActionExecutor.ExecutionResult(false,
                ResponseTemplates.format(ResponseTemplates.CONTACT_NOT_FOUND_HI, "name" to contactName))

        return try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(number, null, message, null, null)
            ActionExecutor.ExecutionResult(true,
                ResponseTemplates.format(ResponseTemplates.SMS_SENT_HI))
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "SMS bhejne mein error aaya: ${e.message}")
        }
    }

    fun readSms(): ActionExecutor.ExecutionResult {
        return try {
            val cursor = context.contentResolver.query(
                Uri.parse("content://sms/inbox"),
                arrayOf("address", "body", "date"),
                null, null, "date DESC"
            )
            cursor?.use {
                val messages = mutableListOf<String>()
                var count = 0
                while (it.moveToNext() && count < 3) {
                    val address = it.getString(0) ?: "Unknown"
                    val body = it.getString(1) ?: ""
                    messages.add("$address se: $body")
                    count++
                }
                if (messages.isNotEmpty()) {
                    ActionExecutor.ExecutionResult(true,
                        "Last ${messages.size} messages: ${messages.joinToString(". ")}")
                } else {
                    ActionExecutor.ExecutionResult(true, "Koi naya message nahi hai")
                }
            } ?: ActionExecutor.ExecutionResult(false, "SMS padhne mein error aaya")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "SMS padhne ki permission nahi hai")
        }
    }

    fun readSmsFrom(contactName: String): ActionExecutor.ExecutionResult {
        val number = resolveContact(contactName.lowercase())
            ?: return ActionExecutor.ExecutionResult(false,
                ResponseTemplates.format(ResponseTemplates.CONTACT_NOT_FOUND_HI, "name" to contactName))

        return try {
            val cursor = context.contentResolver.query(
                Uri.parse("content://sms/inbox"),
                arrayOf("body", "date"),
                "address LIKE ?", arrayOf("%$number%"),
                "date DESC"
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val body = it.getString(0) ?: ""
                    ActionExecutor.ExecutionResult(true, "$contactName ka last message: $body")
                } else {
                    ActionExecutor.ExecutionResult(true, "$contactName se koi message nahi hai")
                }
            } ?: ActionExecutor.ExecutionResult(false, "SMS padhne mein error aaya")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "SMS padhne ki permission nahi hai")
        }
    }

    // ─── Contact Resolution ─────────────────────────────────────────────────

    private fun resolveContact(query: String): String? {
        // 1. Exact match
        contactIndex[query]?.let { return it }

        // 2. Contains match
        for ((name, number) in contactIndex) {
            if (name.contains(query) || query.contains(name)) return number
        }

        // 3. Fuzzy match
        var bestNumber: String? = null
        var bestSim = 0f
        for ((name, number) in contactIndex) {
            val sim = LevenshteinDistance.similarity(query, name)
            if (sim > bestSim && sim >= 0.65f) {
                bestSim = sim
                bestNumber = number
            }
        }
        if (bestNumber != null) return bestNumber

        // 4. Phonetic match
        val phoneticMatches = SoundexAlgorithm.findPhoneticMatches(query, contactIndex.keys)
        if (phoneticMatches.isNotEmpty()) {
            return contactIndex[phoneticMatches[0]]
        }

        // 5. Might be a direct number
        if (query.matches(Regex("[0-9+\\s]+"))) {
            return query.replace(Regex("[\\s]"), "")
        }

        return null
    }
}
