package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSetting(
    @PrimaryKey
    @ColumnInfo(name = "setting_key")
    val key: String,               // e.g., "language_preference", "pin_hash", "first_setup_complete"

    @ColumnInfo(name = "setting_value")
    val value: String              // stored as string, parsed by caller
) {
    companion object {
        // Setting keys
        const val KEY_LANGUAGE_PREFERENCE = "language_preference"
        const val KEY_SPEECH_RATE = "speech_rate"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_PIN_SALT = "pin_salt"
        const val KEY_FIRST_SETUP_COMPLETE = "first_setup_complete"
        const val KEY_HOME_ADDRESS = "home_address"
        const val KEY_EMERGENCY_CONTACT = "emergency_contact"
        const val KEY_EMERGENCY_NUMBER = "emergency_number"
        const val KEY_VOICE_CALIBRATION_RMS = "voice_calibration_rms"
        const val KEY_FAILED_PIN_COUNT = "failed_pin_count"
        const val KEY_PIN_LOCKOUT_UNTIL = "pin_lockout_until"
    }
}
