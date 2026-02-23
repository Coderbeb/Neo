package com.neo.assistant.voice

/**
 * ResponseTemplates — all Neo response strings in Hindi, English, and Hinglish.
 * Uses {{variable}} substitution for dynamic content.
 */
object ResponseTemplates {

    // ─── System Responses ───────────────────────────────────────────────────

    const val GREETING_HI = "Neo ready hai, aap kya karna chahte hain?"
    const val GREETING_EN = "Neo is ready, what would you like to do?"
    const val GOING_TO_SLEEP_HI = "Theek hai, sone ja raha hoon. Neo bolo jab zarurat ho."
    const val GOING_TO_SLEEP_EN = "Okay, going to sleep. Say Neo when you need me."
    const val IDLE_PROMPT_HI = "Kya aap kuch kehna chahte hain?"
    const val IDLE_PROMPT_EN = "Would you like to say something?"
    const val WAKE_CONFIRM_HI = "Haan, bolo"
    const val WAKE_CONFIRM_EN = "Yes, go ahead"

    // ─── Hardware Responses ─────────────────────────────────────────────────

    const val WIFI_ON_HI = "WiFi on kar diya hai"
    const val WIFI_ON_EN = "WiFi has been turned on"
    const val WIFI_OFF_HI = "WiFi off kar diya hai"
    const val WIFI_OFF_EN = "WiFi has been turned off"
    const val BLUETOOTH_ON_HI = "Bluetooth on kar diya hai"
    const val BLUETOOTH_ON_EN = "Bluetooth has been turned on"
    const val BLUETOOTH_OFF_HI = "Bluetooth off kar diya hai"
    const val BLUETOOTH_OFF_EN = "Bluetooth has been turned off"
    const val FLASHLIGHT_ON_HI = "Torch on kar diya hai"
    const val FLASHLIGHT_ON_EN = "Flashlight is now on"
    const val FLASHLIGHT_OFF_HI = "Torch off kar diya hai"
    const val FLASHLIGHT_OFF_EN = "Flashlight is now off"
    const val VOLUME_UP_HI = "Volume badha diya hai"
    const val VOLUME_UP_EN = "Volume increased"
    const val VOLUME_DOWN_HI = "Volume kam kar diya hai"
    const val VOLUME_DOWN_EN = "Volume decreased"
    const val VOLUME_MUTE_HI = "Phone mute kar diya hai"
    const val VOLUME_MUTE_EN = "Phone is now muted"
    const val VOLUME_FULL_HI = "Volume full kar diya hai"
    const val VOLUME_FULL_EN = "Volume set to maximum"
    const val DND_ON_HI = "Do not disturb on kar diya hai"
    const val DND_ON_EN = "Do not disturb is now on"
    const val DND_OFF_HI = "Do not disturb off kar diya hai"
    const val DND_OFF_EN = "Do not disturb is now off"
    const val BRIGHTNESS_UP_HI = "Brightness badha di hai"
    const val BRIGHTNESS_UP_EN = "Brightness increased"
    const val BRIGHTNESS_DOWN_HI = "Brightness kam kar di hai"
    const val BRIGHTNESS_DOWN_EN = "Brightness decreased"
    const val BATTERY_STATUS_HI = "Battery {{percent}} percent hai"
    const val BATTERY_STATUS_EN = "Battery is at {{percent}} percent"
    const val HOTSPOT_ON_HI = "Hotspot on kar diya hai"
    const val HOTSPOT_ON_EN = "Hotspot is now on"
    const val HOTSPOT_OFF_HI = "Hotspot off kar diya hai"
    const val HOTSPOT_OFF_EN = "Hotspot is now off"

    // ─── Call Responses ─────────────────────────────────────────────────────

    const val CALLING_HI = "{{name}} ko call kar raha hoon"
    const val CALLING_EN = "Calling {{name}}"
    const val CALL_ANSWERED_HI = "Call answer kar diya hai"
    const val CALL_ANSWERED_EN = "Call has been answered"
    const val CALL_ENDED_HI = "Call khatam kar diya hai"
    const val CALL_ENDED_EN = "Call has been ended"
    const val CALL_REJECTED_HI = "Call reject kar diya hai"
    const val CALL_REJECTED_EN = "Call has been rejected"
    const val SPEAKER_ON_HI = "Speaker on kar diya hai"
    const val SPEAKER_ON_EN = "Speaker is now on"
    const val SPEAKER_OFF_HI = "Speaker off kar diya hai"
    const val SPEAKER_OFF_EN = "Speaker is now off"

    // ─── Navigation Responses ───────────────────────────────────────────────

    const val GO_HOME_HI = "Home screen par ja raha hoon"
    const val GO_HOME_EN = "Going to home screen"
    const val GO_BACK_HI = "Peeche ja raha hoon"
    const val GO_BACK_EN = "Going back"
    const val OPENING_APP_HI = "{{app}} khol raha hoon"
    const val OPENING_APP_EN = "Opening {{app}}"
    const val APP_OPENED_HI = "{{app}} khul gaya hai"
    const val APP_OPENED_EN = "{{app}} is now open"
    const val SCROLLING_DOWN_HI = "Neeche scroll kar raha hoon"
    const val SCROLLING_DOWN_EN = "Scrolling down"
    const val SCROLLING_UP_HI = "Upar scroll kar raha hoon"
    const val SCROLLING_UP_EN = "Scrolling up"

    // ─── Utility Responses ──────────────────────────────────────────────────

    const val TIME_HI = "Abhi {{time}} baj rahe hain"
    const val TIME_EN = "The current time is {{time}}"
    const val DATE_HI = "Aaj {{date}} hai"
    const val DATE_EN = "Today is {{date}}"
    const val TAKING_PHOTO_HI = "Photo le raha hoon"
    const val TAKING_PHOTO_EN = "Taking a photo"
    const val CALCULATOR_RESULT_HI = "Jawab hai {{result}}"
    const val CALCULATOR_RESULT_EN = "The answer is {{result}}"

    // ─── Media Responses ────────────────────────────────────────────────────

    const val MEDIA_PLAY_HI = "Play kar raha hoon"
    const val MEDIA_PLAY_EN = "Playing"
    const val MEDIA_PAUSE_HI = "Pause kar diya hai"
    const val MEDIA_PAUSE_EN = "Paused"
    const val MEDIA_NEXT_HI = "Agla gaana baja raha hoon"
    const val MEDIA_NEXT_EN = "Playing next track"
    const val MEDIA_PREVIOUS_HI = "Pichla gaana baja raha hoon"
    const val MEDIA_PREVIOUS_EN = "Playing previous track"

    // ─── SMS Responses ──────────────────────────────────────────────────────

    const val SMS_SENDING_HI = "{{name}} ko message bhej raha hoon"
    const val SMS_SENDING_EN = "Sending message to {{name}}"
    const val SMS_SENT_HI = "Message bhej diya hai"
    const val SMS_SENT_EN = "Message has been sent"

    // ─── WhatsApp Responses ─────────────────────────────────────────────────

    const val WHATSAPP_SENDING_HI = "{{name}} ko WhatsApp bhej raha hoon"
    const val WHATSAPP_SENDING_EN = "Sending WhatsApp to {{name}}"
    const val WHATSAPP_SENT_HI = "WhatsApp message bhej diya hai"
    const val WHATSAPP_SENT_EN = "WhatsApp message has been sent"

    // ─── Error Responses ────────────────────────────────────────────────────

    const val NOT_UNDERSTOOD_HI = "Samajh nahi aaya, phir se bolo"
    const val NOT_UNDERSTOOD_EN = "I didn't understand, please say again"
    const val APP_NOT_FOUND_HI = "{{app}} naam ki app nahi mili"
    const val APP_NOT_FOUND_EN = "Could not find app named {{app}}"
    const val CONTACT_NOT_FOUND_HI = "{{name}} naam ka contact nahi mila"
    const val CONTACT_NOT_FOUND_EN = "Could not find contact named {{name}}"
    const val ACTION_FAILED_HI = "Yeh action nahi ho paya: {{reason}}"
    const val ACTION_FAILED_EN = "This action failed: {{reason}}"
    const val PERMISSION_MISSING_HI = "Is kaam ke liye permission chahiye"
    const val PERMISSION_MISSING_EN = "Permission is needed for this action"
    const val ACCESSIBILITY_NEEDED_HI = "Accessibility service on karo pehle"
    const val ACCESSIBILITY_NEEDED_EN = "Please enable accessibility service first"
    const val LEARNING_HI = "Yeh command seekh raha hoon... ek minute"
    const val LEARNING_EN = "Learning this command... one moment"
    const val LEARNED_SUCCESS_HI = "Seekh liya! Ab se yeh command kaam karegi"
    const val LEARNED_SUCCESS_EN = "Learned! This command will work from now on"
    const val LEARNING_FAILED_HI = "Nahi samajh paaya. Aasaan command boliye"
    const val LEARNING_FAILED_EN = "Could not understand. Try a simpler command"

    // ─── Security ───────────────────────────────────────────────────────────

    const val PIN_REQUIRED_HI = "Security code boliye"
    const val PIN_REQUIRED_EN = "Please say the security code"
    const val PIN_CORRECT_HI = "Code sahi hai, phone unlock ho raha hai"
    const val PIN_CORRECT_EN = "Code correct, unlocking phone"
    const val PIN_WRONG_HI = "Galat code. {{remaining}} mauke bache hain"
    const val PIN_WRONG_EN = "Wrong code. {{remaining}} attempts remaining"
    const val PIN_LOCKED_HI = "Phone lock ho gaya hai. Manual unlock karo"
    const val PIN_LOCKED_EN = "Phone is locked. Please unlock manually"

    // ─── Screen Reading ─────────────────────────────────────────────────────

    const val SCREEN_CONTENT_HI = "Screen par yeh hai: {{content}}"
    const val SCREEN_CONTENT_EN = "On screen: {{content}}"
    const val NO_CONTENT_HI = "Screen par kuch nahi dikh raha"
    const val NO_CONTENT_EN = "Nothing visible on screen"
    const val CLICKABLES_HI = "Yeh buttons hain: {{buttons}}"
    const val CLICKABLES_EN = "Available buttons: {{buttons}}"

    // ─── Help ───────────────────────────────────────────────────────────────

    const val HELP_HI = "Main WiFi, Bluetooth, calls, messages, apps, camera, aur bahut kuch control kar sakta hoon. Kuch bhi bolo!"
    const val HELP_EN = "I can control WiFi, Bluetooth, calls, messages, apps, camera, and much more. Just say anything!"

    // ─── Template Substitution ──────────────────────────────────────────────

    /**
     * Replaces {{variable}} placeholders with actual values.
     */
    fun format(template: String, vararg pairs: Pair<String, String>): String {
        var result = template
        for ((key, value) in pairs) {
            result = result.replace("{{$key}}", value)
        }
        return result
    }

    /**
     * Gets the response in the appropriate language.
     */
    fun get(hiTemplate: String, enTemplate: String, language: String, vararg pairs: Pair<String, String>): String {
        val template = if (language == "hi" || language == "hinglish") hiTemplate else enTemplate
        return format(template, *pairs)
    }
}
