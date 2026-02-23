package com.neo.assistant.accessibility

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AppContextResolver — context-aware command resolution for 24 daily-use apps.
 *
 * When user is inside a trained app, commands resolve to that app's
 * actions FIRST. For example:
 * - "search" in WhatsApp → WhatsApp search
 * - "search" in Chrome → address bar
 * - "like" in Instagram → like post
 * - "send" in WhatsApp → send message
 */
@Singleton
class AppContextResolver @Inject constructor() {

    companion object {
        private const val TAG = "AppCtxResolver"
    }

    data class AppAction(
        val commandId: String,
        val findBy: String,    // id, text, description
        val findValue: String,
        val action: String     // click, type, scroll
    )

    // Package → (keyword → AppAction) for all 24 trained apps
    private val appContexts = mapOf(

        // ─── 1. WhatsApp ───
        "com.whatsapp" to mapOf(
            "search" to AppAction("WA_SEARCH", "description", "Search", "click"),
            "send" to AppAction("WA_SEND", "description", "Send", "click"),
            "call" to AppAction("WA_VOICE_CALL", "description", "Voice call", "click"),
            "video" to AppAction("WA_VIDEO_CALL", "description", "Video call", "click"),
            "attach" to AppAction("WA_ATTACH", "description", "Attach", "click"),
            "voice" to AppAction("WA_VOICE_NOTE", "description", "Voice Message", "click"),
            "back" to AppAction("WA_BACK", "description", "Back", "click"),
            "type" to AppAction("WA_TYPE", "class", "EditText", "type"),
            "camera" to AppAction("WA_CAMERA", "description", "Camera", "click"),
            "emoji" to AppAction("WA_EMOJI", "description", "Emoji", "click"),
            "new" to AppAction("WA_NEW_CHAT", "description", "New chat", "click"),
            "status" to AppAction("WA_STATUS", "text", "Status", "click"),
            "calls" to AppAction("WA_CALLS_TAB", "text", "Calls", "click")
        ),

        // ─── 2. WhatsApp Business ───
        "com.whatsapp.w4b" to mapOf(
            "search" to AppAction("WA_SEARCH", "description", "Search", "click"),
            "send" to AppAction("WA_SEND", "description", "Send", "click"),
            "call" to AppAction("WA_VOICE_CALL", "description", "Voice call", "click"),
            "video" to AppAction("WA_VIDEO_CALL", "description", "Video call", "click"),
            "attach" to AppAction("WA_ATTACH", "description", "Attach", "click"),
            "voice" to AppAction("WA_VOICE_NOTE", "description", "Voice Message", "click"),
            "type" to AppAction("WA_TYPE", "class", "EditText", "type"),
            "labels" to AppAction("WA_LABELS", "description", "Labels", "click"),
            "quick" to AppAction("WA_QUICK_REPLIES", "text", "Quick replies", "click")
        ),

        // ─── 3. Telegram ───
        "org.telegram.messenger" to mapOf(
            "search" to AppAction("TG_SEARCH", "description", "Search", "click"),
            "send" to AppAction("TG_SEND", "description", "Send", "click"),
            "call" to AppAction("TG_CALL", "description", "Call", "click"),
            "video" to AppAction("TG_VIDEO_CALL", "description", "Video call", "click"),
            "attach" to AppAction("TG_ATTACH", "description", "Attach", "click"),
            "type" to AppAction("TG_TYPE", "class", "EditText", "type"),
            "menu" to AppAction("TG_MENU", "description", "Open navigation menu", "click"),
            "back" to AppAction("TG_BACK", "description", "Back", "click"),
            "channel" to AppAction("TG_CHANNEL", "text", "Channels", "click"),
            "new" to AppAction("TG_NEW_MSG", "description", "New Message", "click")
        ),

        // ─── 4. Messages/SMS ───
        "com.google.android.apps.messaging" to mapOf(
            "compose" to AppAction("SMS_COMPOSE", "description", "Start chat", "click"),
            "new" to AppAction("SMS_COMPOSE", "description", "Start chat", "click"),
            "send" to AppAction("SMS_SEND", "description", "Send", "click"),
            "search" to AppAction("SMS_SEARCH", "description", "Search", "click"),
            "type" to AppAction("SMS_TYPE", "id", "compose_message_text", "type")
        ),

        // ─── 5. Instagram ───
        "com.instagram.android" to mapOf(
            "like" to AppAction("IG_LIKE", "description", "Like", "click"),
            "comment" to AppAction("IG_COMMENT", "description", "Comment", "click"),
            "share" to AppAction("IG_SHARE", "description", "Share", "click"),
            "follow" to AppAction("IG_FOLLOW", "text", "Follow", "click"),
            "search" to AppAction("IG_SEARCH", "description", "Search and Explore", "click"),
            "home" to AppAction("IG_HOME", "description", "Home", "click"),
            "reels" to AppAction("IG_REELS", "description", "Reels", "click"),
            "profile" to AppAction("IG_PROFILE", "description", "Profile", "click"),
            "dm" to AppAction("IG_DM", "description", "Direct", "click"),
            "save" to AppAction("IG_SAVE", "description", "Save", "click"),
            "camera" to AppAction("IG_CAMERA", "description", "Camera", "click"),
            "create" to AppAction("IG_CREATE", "description", "Create", "click"),
            "story" to AppAction("IG_STORY", "description", "story", "click")
        ),

        // ─── 6. Facebook ───
        "com.facebook.katana" to mapOf(
            "like" to AppAction("FB_LIKE", "description", "Like", "click"),
            "comment" to AppAction("FB_COMMENT", "description", "Comment", "click"),
            "share" to AppAction("FB_SHARE", "description", "Share", "click"),
            "search" to AppAction("FB_SEARCH", "description", "Search", "click"),
            "status" to AppAction("FB_STATUS", "text", "What's on your mind", "click"),
            "notification" to AppAction("FB_NOTIFICATIONS", "description", "Notifications", "click"),
            "messenger" to AppAction("FB_MESSENGER", "description", "Messenger", "click"),
            "menu" to AppAction("FB_MENU", "description", "Menu", "click"),
            "marketplace" to AppAction("FB_MARKETPLACE", "description", "Marketplace", "click"),
            "story" to AppAction("FB_STORY", "text", "Create story", "click")
        ),

        // ─── 7. Twitter/X ───
        "com.twitter.android" to mapOf(
            "like" to AppAction("TW_LIKE", "description", "Like", "click"),
            "retweet" to AppAction("TW_RETWEET", "description", "Repost", "click"),
            "reply" to AppAction("TW_REPLY", "class", "EditText", "type"),
            "search" to AppAction("TW_SEARCH", "description", "Search", "click"),
            "compose" to AppAction("TW_COMPOSE", "description", "Compose", "click"),
            "tweet" to AppAction("TW_COMPOSE", "description", "Compose", "click"),
            "dm" to AppAction("TW_DM", "description", "Messages", "click"),
            "home" to AppAction("TW_HOME", "description", "Home", "click"),
            "trending" to AppAction("TW_TRENDING", "description", "Search", "click"),
            "post" to AppAction("TW_POST", "description", "Post", "click")
        ),

        // ─── 8. Snapchat ───
        "com.snapchat.android" to mapOf(
            "camera" to AppAction("SC_CAMERA", "description", "Camera", "click"),
            "snap" to AppAction("SC_SNAP", "description", "Snap", "click"),
            "chat" to AppAction("SC_CHAT", "description", "Chat", "click"),
            "stories" to AppAction("SC_STORIES", "description", "Stories", "click"),
            "discover" to AppAction("SC_DISCOVER", "description", "Discover", "click"),
            "send" to AppAction("SC_SEND", "description", "Send", "click"),
            "search" to AppAction("SC_SEARCH", "description", "Search", "click")
        ),

        // ─── 9. Chrome ───
        "com.android.chrome" to mapOf(
            "search" to AppAction("CR_URL_BAR", "id", "url_bar", "click"),
            "url" to AppAction("CR_URL_BAR", "id", "url_bar", "click"),
            "tab" to AppAction("CR_TAB", "description", "tab", "click"),
            "menu" to AppAction("CR_MENU", "description", "More options", "click"),
            "back" to AppAction("CR_BACK", "description", "Back", "click"),
            "forward" to AppAction("CR_FORWARD", "description", "Forward", "click"),
            "bookmark" to AppAction("CR_BOOKMARK", "description", "Bookmark", "click"),
            "new" to AppAction("CR_NEW_TAB", "description", "New tab", "click"),
            "close" to AppAction("CR_CLOSE_TAB", "description", "Close", "click"),
            "type" to AppAction("CR_TYPE", "id", "search_box_text", "type"),
            "download" to AppAction("CR_DOWNLOADS", "text", "Downloads", "click")
        ),

        // ─── 10. YouTube ───
        "com.google.android.youtube" to mapOf(
            "search" to AppAction("YT_SEARCH", "description", "Search", "click"),
            "play" to AppAction("YT_PLAY", "description", "Play", "click"),
            "pause" to AppAction("YT_PAUSE", "description", "Pause", "click"),
            "like" to AppAction("YT_LIKE", "description", "like", "click"),
            "dislike" to AppAction("YT_DISLIKE", "description", "dislike", "click"),
            "subscribe" to AppAction("YT_SUBSCRIBE", "text", "Subscribe", "click"),
            "skip" to AppAction("YT_SKIP_AD", "text", "Skip", "click"),
            "fullscreen" to AppAction("YT_FULLSCREEN", "description", "full screen", "click"),
            "share" to AppAction("YT_SHARE", "description", "Share", "click"),
            "captions" to AppAction("YT_CAPTIONS", "description", "Captions", "click"),
            "subtitle" to AppAction("YT_CAPTIONS", "description", "Captions", "click"),
            "home" to AppAction("YT_HOME", "description", "Home", "click"),
            "shorts" to AppAction("YT_SHORTS", "description", "Shorts", "click"),
            "subscriptions" to AppAction("YT_SUBSCRIPTIONS", "description", "Subscriptions", "click"),
            "library" to AppAction("YT_LIBRARY", "description", "You", "click"),
            "type" to AppAction("YT_TYPE", "id", "search_edit_text", "type")
        ),

        // ─── 11. MX Player ───
        "com.mxtech.videoplayer.ad" to mapOf(
            "play" to AppAction("MX_PLAY", "description", "Play", "click"),
            "pause" to AppAction("MX_PAUSE", "description", "Pause", "click"),
            "fullscreen" to AppAction("MX_FULLSCREEN", "description", "Full screen", "click"),
            "subtitle" to AppAction("MX_SUBTITLE", "description", "Subtitle", "click"),
            "lock" to AppAction("MX_LOCK", "description", "Lock", "click"),
            "next" to AppAction("MX_NEXT", "description", "Next", "click"),
            "audio" to AppAction("MX_AUDIO", "description", "Audio track", "click"),
            "resize" to AppAction("MX_RESIZE", "description", "Resize", "click")
        ),

        // ─── 12. VLC ───
        "org.videolan.vlc" to mapOf(
            "play" to AppAction("VLC_PLAY", "description", "Play", "click"),
            "pause" to AppAction("VLC_PAUSE", "description", "Pause", "click"),
            "fullscreen" to AppAction("VLC_FULLSCREEN", "description", "Full screen", "click"),
            "subtitle" to AppAction("VLC_SUBTITLE", "description", "Subtitle", "click"),
            "audio" to AppAction("VLC_AUDIO", "description", "Audio track", "click"),
            "speed" to AppAction("VLC_SPEED", "description", "Playback speed", "click"),
            "equalizer" to AppAction("VLC_EQUALIZER", "description", "Equalizer", "click"),
            "lock" to AppAction("VLC_LOCK", "description", "Lock", "click")
        ),

        // ─── 13. Phone/Dialer ───
        "com.google.android.dialer" to mapOf(
            "dial" to AppAction("DIALER_DIAL", "description", "key pad", "click"),
            "call" to AppAction("DIALER_CALL", "description", "dial", "click"),
            "contacts" to AppAction("DIALER_CONTACTS", "text", "Contacts", "click"),
            "recent" to AppAction("DIALER_RECENTS", "text", "Recents", "click"),
            "search" to AppAction("DIALER_SEARCH", "description", "Search", "click"),
            "voicemail" to AppAction("DIALER_VOICEMAIL", "text", "Voicemail", "click"),
            "favorites" to AppAction("DIALER_FAVORITES", "text", "Favorites", "click"),
            "speaker" to AppAction("DIALER_SPEAKER", "description", "Speaker", "click"),
            "mute" to AppAction("DIALER_MUTE", "description", "Mute", "click"),
            "end" to AppAction("DIALER_END", "description", "End call", "click")
        ),

        // ─── 14. Camera ───
        "com.sec.android.app.camera" to mapOf(
            "photo" to AppAction("CAM_SHUTTER", "description", "Shutter", "click"),
            "shutter" to AppAction("CAM_SHUTTER", "description", "Shutter", "click"),
            "selfie" to AppAction("CAM_SWITCH", "description", "Switch camera", "click"),
            "switch" to AppAction("CAM_SWITCH", "description", "Switch camera", "click"),
            "flash" to AppAction("CAM_FLASH", "description", "Flash", "click"),
            "video" to AppAction("CAM_VIDEO", "text", "VIDEO", "click"),
            "timer" to AppAction("CAM_TIMER", "description", "Timer", "click"),
            "gallery" to AppAction("CAM_GALLERY", "description", "Gallery", "click"),
            "settings" to AppAction("CAM_SETTINGS", "description", "Settings", "click")
        ),

        // ─── 15. Google Photos ───
        "com.google.android.apps.photos" to mapOf(
            "search" to AppAction("GP_SEARCH", "description", "Search", "click"),
            "share" to AppAction("GP_SHARE", "description", "Share", "click"),
            "delete" to AppAction("GP_DELETE", "description", "Delete", "click"),
            "edit" to AppAction("GP_EDIT", "description", "Edit", "click"),
            "photos" to AppAction("GP_PHOTOS", "text", "Photos", "click"),
            "library" to AppAction("GP_LIBRARY", "text", "Library", "click"),
            "albums" to AppAction("GP_ALBUMS", "text", "Albums", "click"),
            "trash" to AppAction("GP_TRASH", "description", "Move to trash", "click"),
            "info" to AppAction("GP_INFO", "description", "Details", "click")
        ),

        // ─── 16. Settings ───
        "com.android.settings" to mapOf(
            "search" to AppAction("SET_SEARCH", "description", "Search settings", "click"),
            "wifi" to AppAction("SET_WIFI", "text", "Wi-Fi", "click"),
            "bluetooth" to AppAction("SET_BT", "text", "Bluetooth", "click"),
            "display" to AppAction("SET_DISPLAY", "text", "Display", "click"),
            "sound" to AppAction("SET_SOUND", "text", "Sound", "click"),
            "battery" to AppAction("SET_BATTERY", "text", "Battery", "click"),
            "apps" to AppAction("SET_APPS", "text", "Apps", "click"),
            "accessibility" to AppAction("SET_ACCESSIBILITY", "text", "Accessibility", "click"),
            "storage" to AppAction("SET_STORAGE", "text", "Storage", "click"),
            "about" to AppAction("SET_ABOUT", "text", "About phone", "click"),
            "back" to AppAction("SET_BACK", "description", "Navigate up", "click")
        ),

        // ─── 17. Clock ───
        "com.google.android.deskclock" to mapOf(
            "alarm" to AppAction("CLOCK_ALARM", "description", "Alarm", "click"),
            "timer" to AppAction("CLOCK_TIMER", "description", "Timer", "click"),
            "stopwatch" to AppAction("CLOCK_STOPWATCH", "description", "Stopwatch", "click"),
            "add" to AppAction("CLOCK_ADD_ALARM", "description", "Add alarm", "click"),
            "start" to AppAction("CLOCK_START", "description", "Start", "click"),
            "stop" to AppAction("CLOCK_STOP", "description", "Stop", "click"),
            "reset" to AppAction("CLOCK_RESET", "description", "Reset", "click"),
            "lap" to AppAction("CLOCK_LAP", "description", "Lap", "click")
        ),

        // ─── 18. Flipkart ───
        "com.flipkart.android" to mapOf(
            "search" to AppAction("FK_SEARCH", "description", "Search", "click"),
            "cart" to AppAction("FK_CART", "description", "Cart", "click"),
            "buy" to AppAction("FK_BUY", "text", "Buy Now", "click"),
            "add" to AppAction("FK_ADD_CART", "text", "Add to Cart", "click"),
            "wishlist" to AppAction("FK_WISHLIST", "description", "Wishlist", "click"),
            "filter" to AppAction("FK_FILTER", "text", "Filters", "click"),
            "sort" to AppAction("FK_SORT", "text", "Sort", "click"),
            "type" to AppAction("FK_TYPE", "class", "EditText", "type")
        ),

        // ─── 19. Zomato ───
        "com.application.zomato" to mapOf(
            "search" to AppAction("ZM_SEARCH", "description", "Search", "click"),
            "cart" to AppAction("ZM_CART", "description", "Cart", "click"),
            "order" to AppAction("ZM_ORDER", "text", "Place Order", "click"),
            "add" to AppAction("ZM_ADD", "text", "ADD", "click"),
            "promo" to AppAction("ZM_PROMO", "text", "Apply Coupon", "click"),
            "coupon" to AppAction("ZM_PROMO", "text", "Apply Coupon", "click"),
            "dining" to AppAction("ZM_DINING", "text", "Dining", "click"),
            "delivery" to AppAction("ZM_DELIVERY", "text", "Delivery", "click"),
            "type" to AppAction("ZM_TYPE", "class", "EditText", "type")
        ),

        // ─── 20. Swiggy ───
        "in.swiggy.android" to mapOf(
            "search" to AppAction("SW_SEARCH", "description", "Search", "click"),
            "cart" to AppAction("SW_CART", "description", "Cart", "click"),
            "add" to AppAction("SW_ADD", "text", "ADD", "click"),
            "checkout" to AppAction("SW_CHECKOUT", "text", "Checkout", "click"),
            "coupon" to AppAction("SW_COUPON", "text", "Apply Coupon", "click"),
            "instamart" to AppAction("SW_INSTAMART", "text", "Instamart", "click"),
            "food" to AppAction("SW_FOOD", "text", "Food", "click"),
            "type" to AppAction("SW_TYPE", "class", "EditText", "type")
        ),

        // ─── 21. Rapido ───
        "com.rapido.passenger" to mapOf(
            "book" to AppAction("RP_BOOK", "text", "Book", "click"),
            "cancel" to AppAction("RP_CANCEL", "text", "Cancel", "click"),
            "auto" to AppAction("RP_AUTO", "text", "Auto", "click"),
            "bike" to AppAction("RP_BIKE", "text", "Bike", "click"),
            "pickup" to AppAction("RP_PICKUP", "text", "Enter pickup", "click"),
            "drop" to AppAction("RP_DROP", "text", "Enter drop", "click"),
            "rate" to AppAction("RP_RATE", "text", "Rate", "click"),
            "type" to AppAction("RP_TYPE", "class", "EditText", "type")
        ),

        // ─── 22. Uber ───
        "com.ubercab" to mapOf(
            "book" to AppAction("UB_BOOK", "text", "Confirm", "click"),
            "cancel" to AppAction("UB_CANCEL", "text", "Cancel", "click"),
            "destination" to AppAction("UB_DESTINATION", "text", "Where to", "click"),
            "schedule" to AppAction("UB_SCHEDULE", "text", "Schedule", "click"),
            "options" to AppAction("UB_OPTIONS", "description", "ride options", "click"),
            "rate" to AppAction("UB_RATE", "text", "Rate", "click"),
            "type" to AppAction("UB_TYPE", "class", "EditText", "type")
        ),

        // ─── 23. Where Is My Train ───
        "com.whereismytrain.android" to mapOf(
            "search" to AppAction("WIMT_SEARCH", "class", "EditText", "type"),
            "live" to AppAction("WIMT_LIVE", "text", "Live Status", "click"),
            "pnr" to AppAction("WIMT_PNR", "text", "PNR", "click"),
            "station" to AppAction("WIMT_STATION", "text", "Station", "click"),
            "schedule" to AppAction("WIMT_SCHEDULE", "text", "Schedule", "click"),
            "type" to AppAction("WIMT_TYPE", "class", "EditText", "type")
        ),

        // ─── 24. Gmail ───
        "com.google.android.gm" to mapOf(
            "compose" to AppAction("GM_COMPOSE", "description", "Compose", "click"),
            "new" to AppAction("GM_COMPOSE", "description", "Compose", "click"),
            "search" to AppAction("GM_SEARCH", "description", "Search", "click"),
            "send" to AppAction("GM_SEND", "description", "Send", "click"),
            "reply" to AppAction("GM_REPLY", "description", "Reply", "click"),
            "delete" to AppAction("GM_DELETE", "description", "Delete", "click"),
            "inbox" to AppAction("GM_INBOX", "text", "Inbox", "click"),
            "menu" to AppAction("GM_MENU", "description", "Open navigation drawer", "click"),
            "to" to AppAction("GM_TO", "description", "To", "type"),
            "subject" to AppAction("GM_SUBJECT", "description", "Subject", "type"),
            "body" to AppAction("GM_BODY", "description", "Compose email", "type")
        )
    )

    /**
     * Resolve a keyword in the context of the foreground app.
     * Returns AppAction if the keyword has an app-specific meaning.
     */
    fun resolve(foregroundPackage: String, keyword: String): AppAction? {
        val appCtx = appContexts[foregroundPackage] ?: return null
        val action = appCtx[keyword.lowercase().trim()]

        if (action != null) {
            Log.d(TAG, "Context resolved: '$keyword' in $foregroundPackage → ${action.commandId}")
        }
        return action
    }

    /**
     * Check if we have context mappings for this app.
     */
    fun isTrainedApp(packageName: String): Boolean = packageName in appContexts

    /**
     * Get all trained app package names.
     */
    fun getTrainedApps(): Set<String> = appContexts.keys

    /**
     * Get count of trained apps.
     */
    fun getTrainedAppCount(): Int = appContexts.size

    /**
     * Get all keywords for a trained app.
     */
    fun getKeywords(packageName: String): Set<String> = appContexts[packageName]?.keys ?: emptySet()
}
