package com.neo.assistant.utils

/**
 * Central constants file for the entire Neo application.
 * Contains all 86+ command identifiers, API keys, filler words, number maps, etc.
 */
object Constants {

    // ─── Gemini API ─────────────────────────────────────────────────────────
    const val GEMINI_API_KEY = "AIzaSyCRgcNT7JLqL98OylOT0cq7mygksJSkfiE"
    const val GEMINI_MODEL = "gemini-2.5-flash"
    const val GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/"
    const val GEMINI_TIMEOUT_SECONDS = 5L

    // ─── State Machine ──────────────────────────────────────────────────────
    const val IDLE_TIMEOUT_MS = 60_000L          // 60 seconds
    const val IDLE_WARNING_MS = 45_000L          // 45 seconds — "Kya aap kuch kehna chahte hain?"
    const val WAITING_RESPONSE_TIMEOUT_MS = 10_000L  // 10 seconds
    const val WAKE_WORD = "neo"

    // ─── Voice Engine ───────────────────────────────────────────────────────
    const val SPEECH_LANGUAGE = "hi-IN"
    const val SILENCE_LENGTH_MS = 3000L
    const val SPEECH_RATE = 0.9f
    const val SPEECH_PITCH = 1.0f

    // ─── Latency Targets ────────────────────────────────────────────────────
    const val LOCAL_COMMAND_LATENCY_MS = 300L
    const val HARDWARE_TOGGLE_LATENCY_MS = 200L
    const val IN_APP_ACTION_LATENCY_MS = 200L

    // ─── Security ───────────────────────────────────────────────────────────
    const val MAX_PIN_ATTEMPTS = 3
    const val PIN_LOCKOUT_DURATION_MS = 300_000L  // 5 minutes

    // ─── Database Limits ────────────────────────────────────────────────────
    const val MAX_COMMAND_HISTORY = 200
    const val MAX_LOG_ENTRIES = 500
    const val GEMINI_BATCH_SIZE = 10

    // ─── Confidence Thresholds ──────────────────────────────────────────────
    const val FUZZY_AUTO_EXECUTE_THRESHOLD = 0.85f
    const val FUZZY_ASK_USER_THRESHOLD = 0.70f
    const val LEARNED_AUTO_EXECUTE_THRESHOLD = 0.80f
    const val LEARNED_ASK_USER_THRESHOLD = 0.60f
    const val GEMINI_AUTO_SAVE_THRESHOLD = 0.85f
    const val GEMINI_VERIFY_THRESHOLD = 0.60f

    // ─── Command Identifiers (86+ commands) ─────────────────────────────────

    // Navigation (12)
    const val CMD_GO_HOME = "GO_HOME"
    const val CMD_GO_BACK = "GO_BACK"
    const val CMD_RECENT_APPS = "RECENT_APPS"
    const val CMD_OPEN_NOTIFICATIONS = "OPEN_NOTIFICATIONS"
    const val CMD_OPEN_QUICK_SETTINGS = "OPEN_QUICK_SETTINGS"
    const val CMD_SCROLL_DOWN = "SCROLL_DOWN"
    const val CMD_SCROLL_UP = "SCROLL_UP"
    const val CMD_SWIPE_LEFT = "SWIPE_LEFT"
    const val CMD_SWIPE_RIGHT = "SWIPE_RIGHT"
    const val CMD_SCROLL_TO_TOP = "SCROLL_TO_TOP"
    const val CMD_SCROLL_TO_BOTTOM = "SCROLL_TO_BOTTOM"
    const val CMD_LOCK_SCREEN = "LOCK_SCREEN"

    // App Control (6)
    const val CMD_OPEN_APP = "OPEN_APP"
    const val CMD_CLOSE_APP = "CLOSE_APP"
    const val CMD_LIST_APPS = "LIST_APPS"
    const val CMD_SWITCH_APP = "SWITCH_APP"
    const val CMD_CLEAR_NOTIFICATIONS = "CLEAR_NOTIFICATIONS"
    const val CMD_LOCK_APP = "LOCK_APP"

    // Screen Interaction (8)
    const val CMD_READ_SCREEN = "READ_SCREEN"
    const val CMD_LIST_CLICKABLES = "LIST_CLICKABLES"
    const val CMD_CLICK_ITEM = "CLICK_ITEM"
    const val CMD_TAP_TEXT = "TAP_TEXT"
    const val CMD_LONG_PRESS = "LONG_PRESS"
    const val CMD_TYPE_TEXT = "TYPE_TEXT"
    const val CMD_CLEAR_TEXT = "CLEAR_TEXT"
    const val CMD_FOCUS_NEXT = "FOCUS_NEXT"
    const val CMD_FOCUS_PREVIOUS = "FOCUS_PREVIOUS"

    // Telephony (10)
    const val CMD_MAKE_CALL = "MAKE_CALL"
    const val CMD_DIAL_NUMBER = "DIAL_NUMBER"
    const val CMD_ANSWER_CALL = "ANSWER_CALL"
    const val CMD_END_CALL = "END_CALL"
    const val CMD_REJECT_CALL = "REJECT_CALL"
    const val CMD_SPEAKER_ON = "SPEAKER_ON"
    const val CMD_SPEAKER_OFF = "SPEAKER_OFF"
    const val CMD_MUTE_CALL = "MUTE_CALL"
    const val CMD_UNMUTE_CALL = "UNMUTE_CALL"
    const val CMD_REDIAL = "REDIAL"

    // SMS (3)
    const val CMD_SEND_SMS = "SEND_SMS"
    const val CMD_READ_SMS = "READ_SMS"
    const val CMD_READ_SMS_FROM = "READ_SMS_FROM"

    // Hardware Toggles (30)
    const val CMD_WIFI_ON = "WIFI_ON"
    const val CMD_WIFI_OFF = "WIFI_OFF"
    const val CMD_WIFI_STATUS = "WIFI_STATUS"
    const val CMD_BLUETOOTH_ON = "BLUETOOTH_ON"
    const val CMD_BLUETOOTH_OFF = "BLUETOOTH_OFF"
    const val CMD_HOTSPOT_ON = "HOTSPOT_ON"
    const val CMD_HOTSPOT_OFF = "HOTSPOT_OFF"
    const val CMD_LOCATION_ON = "LOCATION_ON"
    const val CMD_LOCATION_OFF = "LOCATION_OFF"
    const val CMD_FLASHLIGHT_ON = "FLASHLIGHT_ON"
    const val CMD_FLASHLIGHT_OFF = "FLASHLIGHT_OFF"
    const val CMD_AUTO_ROTATE_ON = "AUTO_ROTATE_ON"
    const val CMD_AUTO_ROTATE_OFF = "AUTO_ROTATE_OFF"
    const val CMD_DND_ON = "DND_ON"
    const val CMD_DND_OFF = "DND_OFF"
    const val CMD_AIRPLANE_ON = "AIRPLANE_ON"
    const val CMD_AIRPLANE_OFF = "AIRPLANE_OFF"
    const val CMD_MOBILE_DATA_ON = "MOBILE_DATA_ON"
    const val CMD_MOBILE_DATA_OFF = "MOBILE_DATA_OFF"
    const val CMD_VOLUME_UP = "VOLUME_UP"
    const val CMD_VOLUME_DOWN = "VOLUME_DOWN"
    const val CMD_VOLUME_MUTE = "VOLUME_MUTE"
    const val CMD_VOLUME_FULL = "VOLUME_FULL"
    const val CMD_SET_VOLUME = "SET_VOLUME"
    const val CMD_BRIGHTNESS_UP = "BRIGHTNESS_UP"
    const val CMD_BRIGHTNESS_DOWN = "BRIGHTNESS_DOWN"
    const val CMD_BRIGHTNESS_FULL = "BRIGHTNESS_FULL"
    const val CMD_BRIGHTNESS_LOW = "BRIGHTNESS_LOW"
    const val CMD_SET_BRIGHTNESS = "SET_BRIGHTNESS"
    const val CMD_BATTERY_STATUS = "BATTERY_STATUS"

    // Media (7)
    const val CMD_MEDIA_PLAY = "MEDIA_PLAY"
    const val CMD_MEDIA_PAUSE = "MEDIA_PAUSE"
    const val CMD_MEDIA_NEXT = "MEDIA_NEXT"
    const val CMD_MEDIA_PREVIOUS = "MEDIA_PREVIOUS"
    const val CMD_MEDIA_STOP = "MEDIA_STOP"
    const val CMD_PLAY_SONG = "PLAY_SONG"
    const val CMD_WHATS_PLAYING = "WHATS_PLAYING"

    // Utilities (15)
    const val CMD_TELL_TIME = "TELL_TIME"
    const val CMD_TELL_DATE = "TELL_DATE"
    const val CMD_SET_ALARM = "SET_ALARM"
    const val CMD_SET_TIMER = "SET_TIMER"
    const val CMD_CANCEL_ALARM = "CANCEL_ALARM"
    const val CMD_TAKE_PHOTO = "TAKE_PHOTO"
    const val CMD_TAKE_SELFIE = "TAKE_SELFIE"
    const val CMD_START_VIDEO = "START_VIDEO"
    const val CMD_STOP_VIDEO = "STOP_VIDEO"
    const val CMD_SEARCH_GOOGLE = "SEARCH_GOOGLE"
    const val CMD_SEARCH_YOUTUBE = "SEARCH_YOUTUBE"
    const val CMD_TAKE_NOTE = "TAKE_NOTE"
    const val CMD_READ_NOTES = "READ_NOTES"
    const val CMD_SET_REMINDER = "SET_REMINDER"
    const val CMD_CALCULATOR = "CALCULATOR"

    // Stopwatch (3)
    const val CMD_STOPWATCH_START = "STOPWATCH_START"
    const val CMD_STOPWATCH_STOP = "STOPWATCH_STOP"
    const val CMD_STOPWATCH_RESET = "STOPWATCH_RESET"

    // Security (5)
    const val CMD_UNLOCK_PHONE = "UNLOCK_PHONE"
    const val CMD_LOCK_PHONE = "LOCK_PHONE"
    const val CMD_CHANGE_PIN = "CHANGE_PIN"
    const val CMD_EMERGENCY_CALL = "EMERGENCY_CALL"

    // Autonomous Tasks (4)
    const val CMD_SEND_WHATSAPP = "SEND_WHATSAPP"
    const val CMD_PLAY_YOUTUBE = "PLAY_YOUTUBE"
    const val CMD_READ_LAST_CHAT = "READ_LAST_CHAT"
    const val CMD_WHATSAPP_CALL = "WHATSAPP_CALL"

    // Navigation/Maps (2)
    const val CMD_NAVIGATE_TO = "NAVIGATE_TO"
    const val CMD_WHERE_AM_I = "WHERE_AM_I"

    // UPI (1)
    const val CMD_SEND_UPI_PAYMENT = "SEND_UPI_PAYMENT"

    // Meta (5)
    const val CMD_HELP = "HELP"
    const val CMD_STOP_CANCEL = "STOP_CANCEL"
    const val CMD_REPEAT_LAST = "REPEAT_LAST"
    const val CMD_SPEAK_SLOWER = "SPEAK_SLOWER"
    const val CMD_SPEAK_FASTER = "SPEAK_FASTER"
    const val CMD_OPEN_SETTINGS = "OPEN_SETTINGS"

    // Raspberry Pi (5)
    const val CMD_PI_WHATS_IN_FRONT = "PI_WHATS_IN_FRONT"
    const val CMD_PI_HOW_FAR = "PI_HOW_FAR"
    const val CMD_PI_READ_TEXT = "PI_READ_TEXT"
    const val CMD_PI_START_MONITORING = "PI_START_MONITORING"
    const val CMD_PI_STOP_MONITORING = "PI_STOP_MONITORING"

    // Unknown
    const val CMD_UNKNOWN = "UNKNOWN"

    // ─── Filler Words to Remove ─────────────────────────────────────────────
    val FILLER_WORDS = setOf(
        // English fillers
        "umm", "uh", "um", "hmm", "please", "kindly", "can you",
        "could you", "will you", "would you", "just", "actually",
        // Hindi fillers
        "mujhe", "zara", "thoda", "kya aap", "kya tum",
        "please", "kripya", "meherbani se",
        // Common padding
        "ok", "okay", "so", "well", "like", "you know"
    )

    // ─── Hindi Number Map ───────────────────────────────────────────────────
    val HINDI_NUMBER_MAP = mapOf(
        "ek" to "1", "do" to "2", "teen" to "3", "char" to "4",
        "panch" to "5", "chhah" to "6", "saat" to "7", "aath" to "8",
        "nau" to "9", "das" to "10", "gyarah" to "11", "barah" to "12",
        "terah" to "13", "chaudah" to "14", "pandrah" to "15",
        "solah" to "16", "satrah" to "17", "atharah" to "18",
        "unnis" to "19", "bees" to "20", "pachees" to "25",
        "tees" to "30", "pachas" to "50", "sau" to "100",
        "dedh" to "1.5", "dhai" to "2.5", "paune" to "0.75",
        "sawa" to "1.25", "aadha" to "0.5",
        // Time-specific
        "pone" to "0.75", "sava" to "1.25",
        "zero" to "0", "shunya" to "0"
    )

    // ─── Common Substitutions (accent corrections) ──────────────────────────
    val COMMON_SUBSTITUTIONS = mapOf(
        "karr" to "kar", "kardo" to "kar do", "bata do" to "batao",
        "vatsapp" to "whatsapp", "watsapp" to "whatsapp",
        "whatsaap" to "whatsapp", "wattsapp" to "whatsapp",
        "insta" to "instagram", "fb" to "facebook",
        "yt" to "youtube", "wp" to "whatsapp",
        "chrome" to "chrome", "krom" to "chrome",
        "flashlight" to "flashlight", "torch" to "flashlight",
        "bluetooth" to "bluetooth", "blutooth" to "bluetooth",
        "wifi" to "wifi", "waifi" to "wifi", "vaifi" to "wifi",
        "hotspot" to "hotspot", "hotspat" to "hotspot",
        "gallery" to "gallery", "galeri" to "gallery",
        "camera" to "camera", "kamera" to "camera",
        "setting" to "settings", "settings" to "settings",
        "foto" to "photo", "photo" to "photo",
        "selfie" to "selfie", "selfi" to "selfie"
    )

    // ─── Hindi Words List (for Language Detection) ──────────────────────────
    // 500+ common romanized Hindi words — if >30% of words are Hindi → respond in Hindi
    val HINDI_WORDS = setOf(
        // Verbs
        "karo", "kardo", "kar", "bolo", "bol", "batao", "bata", "suno", "sun",
        "dekho", "dekh", "padho", "padh", "kholo", "khol", "band", "chalu",
        "bhejo", "bhej", "lao", "la", "jao", "ja", "aao", "aa", "uthao", "utha",
        "lagao", "laga", "hatao", "hata", "dalo", "dal", "nikalo", "nikal",
        "dikhao", "dikha", "likho", "likh", "gino", "gin", "maro", "maar",
        "dabaao", "daba", "roko", "rok", "chodo", "chod", "pakdo", "pakad",
        "samjho", "samajh", "jano", "jan",
        // Pronouns & Articles
        "main", "mera", "meri", "mere", "tu", "tera", "teri", "tere",
        "aap", "aapka", "aapki", "yeh", "woh", "hum", "humara", "humari",
        "uska", "uski", "iska", "iski", "kiska", "kiski", "sabka",
        // Question Words
        "kya", "kaise", "kahan", "kab", "kaun", "kyun", "kitna", "kitni",
        "kitne", "kidhar", "konsa", "konsi",
        // Common Words
        "hai", "hain", "tha", "thi", "the", "hoga", "hogi", "nahi", "nhi",
        "mat", "aur", "ya", "se", "ko", "ka", "ki", "ke", "mein", "par",
        "pe", "tak", "bhi", "sirf", "bas", "abhi", "kal", "aaj",
        "pehle", "baad", "upar", "neeche", "andar", "bahar",
        "sab", "kuch", "bahut", "thoda", "zyada", "kam",
        // Time
        "baje", "minute", "ghanta", "subah", "sham", "raat", "dopahar",
        // Everyday
        "phone", "message", "call", "photo", "video", "song", "gaana",
        "alarm", "timer", "note", "battery", "volume", "brightness",
        "screen", "number", "naam", "contact", "paisa", "rupaye",
        // Affirmative/Negative
        "haan", "ji", "theek", "sahi", "galat", "nahi", "nahin", "na",
        // App related
        "kholo", "chalu", "band", "dekhao", "padho", "sunao",
        "bhejo", "likho", "search", "dhundho", "milo",
        // Directions
        "upar", "neeche", "left", "right", "aage", "peeche",
        "saamne", "yahan", "wahan", "paas", "door",
        // Food & Transport
        "khaana", "mangao", "order", "book", "bulao", "gaadi",
        "auto", "bike", "train", "raasta", "jagah"
    )

    // ─── Trained App Packages ───────────────────────────────────────────────
    val TRAINED_APP_PACKAGES = mapOf(
        "whatsapp" to "com.whatsapp",
        "whatsapp business" to "com.whatsapp.w4b",
        "telegram" to "org.telegram.messenger",
        "instagram" to "com.instagram.android",
        "facebook" to "com.facebook.katana",
        "twitter" to "com.twitter.android",
        "x" to "com.twitter.android",
        "snapchat" to "com.snapchat.android",
        "chrome" to "com.android.chrome",
        "youtube" to "com.google.android.youtube",
        "mx player" to "com.mxtech.videoplayer.ad",
        "vlc" to "org.videolan.vlc",
        "google photos" to "com.google.android.apps.photos",
        "flipkart" to "com.flipkart.android",
        "zomato" to "com.application.zomato",
        "swiggy" to "in.swiggy.android",
        "rapido" to "com.rapido.passenger",
        "uber" to "com.ubercab",
        "where is my train" to "com.whereismytrain.android",
        "clock" to "com.google.android.deskclock"
    )

    // ─── App Aliases (fuzzy matching shortcuts) ─────────────────────────────
    val APP_ALIASES = mapOf(
        "wp" to "com.whatsapp",
        "insta" to "com.instagram.android",
        "ig" to "com.instagram.android",
        "fb" to "com.facebook.katana",
        "yt" to "com.google.android.youtube",
        "snap" to "com.snapchat.android",
        "tg" to "org.telegram.messenger",
        "mx" to "com.mxtech.videoplayer.ad"
    )
}
