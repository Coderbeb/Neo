package com.neo.assistant.accessibility

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AppSpecificSynonyms — per-app synonym overlay.
 *
 * When a trained app is in the foreground, these extra synonyms
 * become active ON TOP of the global synonyms. This lets the same
 * phrase resolve to different commands depending on context.
 *
 * For example:
 * - "search" globally → SEARCH_GOOGLE
 * - "search" in WhatsApp → WA_SEARCH (find a chat)
 * - "search" in YouTube → YT_SEARCH (search videos)
 */
@Singleton
class AppSpecificSynonyms @Inject constructor() {

    companion object {
        private const val TAG = "AppSynonyms"
    }

    data class AppSynonym(
        val phrase: String,
        val commandId: String
    )

    /**
     * Package → list of app-specific synonyms that override globals
     * when the app is in the foreground.
     */
    private val appSynonyms: Map<String, List<AppSynonym>> = mapOf(

        // ─── WhatsApp ───
        "com.whatsapp" to listOf(
            AppSynonym("message bhej", "SEND_WHATSAPP"),
            AppSynonym("chat padho", "READ_LAST_CHAT"),
            AppSynonym("status dekhao", "WA_STATUS"),
            AppSynonym("voice note bhej", "WA_VOICE_NOTE"),
            AppSynonym("search karo", "WA_SEARCH"),
            AppSynonym("call karo", "WA_VOICE_CALL"),
            AppSynonym("video call karo", "WA_VIDEO_CALL"),
            AppSynonym("attach karo", "WA_ATTACH"),
            AppSynonym("bhej do", "WA_SEND"),
            AppSynonym("type karo", "WA_TYPE"),
            AppSynonym("likho", "WA_TYPE"),
            AppSynonym("naya chat", "WA_NEW_CHAT"),
            AppSynonym("camera kholo", "WA_CAMERA"),
            AppSynonym("reply karo", "WA_TYPE"),
            AppSynonym("group mein bhejo", "SEND_WHATSAPP"),
            AppSynonym("wapas jao", "WA_BACK"),
            AppSynonym("peeche jao", "WA_BACK"),
            AppSynonym("emoji lagao", "WA_EMOJI"),
            AppSynonym("calls dekhao", "WA_CALLS_TAB"),
            AppSynonym("forward karo", "WA_FORWARD")
        ),

        // ─── WhatsApp Business ───
        "com.whatsapp.w4b" to listOf(
            AppSynonym("message bhej", "SEND_WHATSAPP"),
            AppSynonym("chat padho", "READ_LAST_CHAT"),
            AppSynonym("search karo", "WA_SEARCH"),
            AppSynonym("call karo", "WA_VOICE_CALL"),
            AppSynonym("label lagao", "WA_LABELS"),
            AppSynonym("quick reply", "WA_QUICK_REPLIES"),
            AppSynonym("bhej do", "WA_SEND"),
            AppSynonym("type karo", "WA_TYPE"),
            AppSynonym("attach karo", "WA_ATTACH")
        ),

        // ─── Telegram ───
        "org.telegram.messenger" to listOf(
            AppSynonym("message bhej", "TG_SEND"),
            AppSynonym("search karo", "TG_SEARCH"),
            AppSynonym("call karo", "TG_CALL"),
            AppSynonym("video call karo", "TG_VIDEO_CALL"),
            AppSynonym("channel padho", "TG_CHANNEL"),
            AppSynonym("group mein bhej", "TG_SEND"),
            AppSynonym("attach karo", "TG_ATTACH"),
            AppSynonym("type karo", "TG_TYPE"),
            AppSynonym("likho", "TG_TYPE"),
            AppSynonym("naya message", "TG_NEW_MSG"),
            AppSynonym("menu kholo", "TG_MENU")
        ),

        // ─── Messages/SMS ───
        "com.google.android.apps.messaging" to listOf(
            AppSynonym("naya SMS", "SMS_COMPOSE"),
            AppSynonym("SMS bhej", "SEND_SMS"),
            AppSynonym("message padho", "READ_SMS"),
            AppSynonym("message bhej", "SEND_SMS"),
            AppSynonym("search karo", "SMS_SEARCH"),
            AppSynonym("OTP padho", "READ_SMS"),
            AppSynonym("type karo", "SMS_TYPE"),
            AppSynonym("bhej do", "SMS_SEND")
        ),

        // ─── Instagram ───
        "com.instagram.android" to listOf(
            AppSynonym("like karo", "IG_LIKE"),
            AppSynonym("comment karo", "IG_COMMENT"),
            AppSynonym("comment likho", "IG_COMMENT"),
            AppSynonym("story dekhao", "IG_STORY"),
            AppSynonym("reel dekhao", "IG_REELS"),
            AppSynonym("DM bhej", "IG_DM"),
            AppSynonym("search karo", "IG_SEARCH"),
            AppSynonym("follow karo", "IG_FOLLOW"),
            AppSynonym("share karo", "IG_SHARE"),
            AppSynonym("save karo", "IG_SAVE"),
            AppSynonym("profile dekhao", "IG_PROFILE"),
            AppSynonym("home jao", "IG_HOME"),
            AppSynonym("naya post", "IG_CREATE"),
            AppSynonym("camera kholo", "IG_CAMERA"),
            AppSynonym("dil lagao", "IG_LIKE"),
            AppSynonym("double tap karo", "IG_LIKE"),
            AppSynonym("aage scroll karo", "SCROLL_DOWN"),
            AppSynonym("next reel", "NEXT_REEL")
        ),

        // ─── Facebook ───
        "com.facebook.katana" to listOf(
            AppSynonym("like karo", "FB_LIKE"),
            AppSynonym("comment karo", "FB_COMMENT"),
            AppSynonym("share karo", "FB_SHARE"),
            AppSynonym("search karo", "FB_SEARCH"),
            AppSynonym("status dalo", "FB_STATUS"),
            AppSynonym("post padho", "READ_SCREEN"),
            AppSynonym("notification dekhao", "FB_NOTIFICATIONS"),
            AppSynonym("messenger kholo", "FB_MESSENGER"),
            AppSynonym("story dekhao", "FB_STORY"),
            AppSynonym("marketplace dekhao", "FB_MARKETPLACE"),
            AppSynonym("menu kholo", "FB_MENU")
        ),

        // ─── Twitter/X ───
        "com.twitter.android" to listOf(
            AppSynonym("tweet karo", "TW_COMPOSE"),
            AppSynonym("like karo", "TW_LIKE"),
            AppSynonym("retweet karo", "TW_RETWEET"),
            AppSynonym("reply karo", "TW_REPLY"),
            AppSynonym("search karo", "TW_SEARCH"),
            AppSynonym("trending dekhao", "TW_TRENDING"),
            AppSynonym("DM bhej", "TW_DM"),
            AppSynonym("post karo", "TW_POST"),
            AppSynonym("home jao", "TW_HOME")
        ),

        // ─── Snapchat ───
        "com.snapchat.android" to listOf(
            AppSynonym("snap lo", "SC_SNAP"),
            AppSynonym("photo khicho", "SC_SNAP"),
            AppSynonym("chat dekhao", "SC_CHAT"),
            AppSynonym("story dekhao", "SC_STORIES"),
            AppSynonym("discover dekhao", "SC_DISCOVER"),
            AppSynonym("bhej do", "SC_SEND"),
            AppSynonym("search karo", "SC_SEARCH")
        ),

        // ─── Chrome ───
        "com.android.chrome" to listOf(
            AppSynonym("website kholo", "CR_URL_BAR"),
            AppSynonym("search karo", "CR_URL_BAR"),
            AppSynonym("URL type karo", "CR_URL_BAR"),
            AppSynonym("tab band karo", "CR_CLOSE_TAB"),
            AppSynonym("naya tab", "CR_NEW_TAB"),
            AppSynonym("page padho", "READ_SCREEN"),
            AppSynonym("peeche jao", "CR_BACK"),
            AppSynonym("aage jao", "CR_FORWARD"),
            AppSynonym("bookmark karo", "CR_BOOKMARK"),
            AppSynonym("menu kholo", "CR_MENU"),
            AppSynonym("download dekhao", "CR_DOWNLOADS")
        ),

        // ─── YouTube ───
        "com.google.android.youtube" to listOf(
            AppSynonym("video chalao", "YT_PLAY"),
            AppSynonym("gaana lagao", "YT_SEARCH"),
            AppSynonym("ad skip karo", "YT_SKIP_AD"),
            AppSynonym("subscribe karo", "YT_SUBSCRIBE"),
            AppSynonym("like karo", "YT_LIKE"),
            AppSynonym("share karo", "YT_SHARE"),
            AppSynonym("search karo", "YT_SEARCH"),
            AppSynonym("fullscreen karo", "YT_FULLSCREEN"),
            AppSynonym("subtitle on karo", "YT_CAPTIONS"),
            AppSynonym("pause karo", "YT_PAUSE"),
            AppSynonym("play karo", "YT_PLAY"),
            AppSynonym("comment padho", "YT_COMMENTS"),
            AppSynonym("home jao", "YT_HOME"),
            AppSynonym("shorts dekhao", "YT_SHORTS"),
            AppSynonym("subscriptions dekhao", "YT_SUBSCRIPTIONS"),
            AppSynonym("library dekhao", "YT_LIBRARY")
        ),

        // ─── MX Player ───
        "com.mxtech.videoplayer.ad" to listOf(
            AppSynonym("video chalao", "MX_PLAY"),
            AppSynonym("pause karo", "MX_PAUSE"),
            AppSynonym("subtitle on karo", "MX_SUBTITLE"),
            AppSynonym("fullscreen karo", "MX_FULLSCREEN"),
            AppSynonym("next video", "MX_NEXT"),
            AppSynonym("lock karo", "MX_LOCK"),
            AppSynonym("audio track badlo", "MX_AUDIO"),
            AppSynonym("aage jao", "MX_SEEK_FWD"),
            AppSynonym("peeche jao", "MX_SEEK_BACK"),
            AppSynonym("resize karo", "MX_RESIZE")
        ),

        // ─── VLC ───
        "org.videolan.vlc" to listOf(
            AppSynonym("video chalao", "VLC_PLAY"),
            AppSynonym("pause karo", "VLC_PAUSE"),
            AppSynonym("subtitle on karo", "VLC_SUBTITLE"),
            AppSynonym("fullscreen karo", "VLC_FULLSCREEN"),
            AppSynonym("speed badha do", "VLC_SPEED"),
            AppSynonym("equalizer kholo", "VLC_EQUALIZER"),
            AppSynonym("audio track badlo", "VLC_AUDIO"),
            AppSynonym("lock karo", "VLC_LOCK")
        ),

        // ─── Phone/Dialer ───
        "com.google.android.dialer" to listOf(
            AppSynonym("call karo", "CALL_CONTACT"),
            AppSynonym("number dial karo", "DIAL_NUMBER"),
            AppSynonym("contacts dekhao", "DIALER_CONTACTS"),
            AppSynonym("recent calls", "DIALER_RECENTS"),
            AppSynonym("search karo", "DIALER_SEARCH"),
            AppSynonym("voicemail dekhao", "DIALER_VOICEMAIL"),
            AppSynonym("favorites dekhao", "DIALER_FAVORITES"),
            AppSynonym("speaker on karo", "SPEAKER_ON"),
            AppSynonym("mute karo", "MUTE_MIC"),
            AppSynonym("call end karo", "END_CALL")
        ),

        // ─── Camera ───
        "com.sec.android.app.camera" to listOf(
            AppSynonym("photo khicho", "CAM_SHUTTER"),
            AppSynonym("selfie lo", "CAM_SWITCH"),
            AppSynonym("flash on karo", "CAM_FLASH"),
            AppSynonym("video mode", "CAM_VIDEO"),
            AppSynonym("photo mode", "CAM_PHOTO"),
            AppSynonym("timer lagao", "CAM_TIMER"),
            AppSynonym("gallery dekhao", "CAM_GALLERY"),
            AppSynonym("setting kholo", "CAM_SETTINGS")
        ),

        // ─── Google Photos ───
        "com.google.android.apps.photos" to listOf(
            AppSynonym("photo dhundho", "GP_SEARCH"),
            AppSynonym("share karo", "GP_SHARE"),
            AppSynonym("delete karo", "GP_DELETE"),
            AppSynonym("edit karo", "GP_EDIT"),
            AppSynonym("album dekhao", "GP_ALBUMS"),
            AppSynonym("trash dekhao", "GP_TRASH"),
            AppSynonym("details dekhao", "GP_INFO"),
            AppSynonym("library dekhao", "GP_LIBRARY")
        ),

        // ─── Settings ───
        "com.android.settings" to listOf(
            AppSynonym("WiFi setting", "SET_WIFI"),
            AppSynonym("Bluetooth setting", "SET_BT"),
            AppSynonym("display setting", "SET_DISPLAY"),
            AppSynonym("sound setting", "SET_SOUND"),
            AppSynonym("battery dekhao", "SET_BATTERY"),
            AppSynonym("apps dekhao", "SET_APPS"),
            AppSynonym("accessibility", "SET_ACCESSIBILITY"),
            AppSynonym("storage dekhao", "SET_STORAGE"),
            AppSynonym("about phone", "SET_ABOUT"),
            AppSynonym("search karo", "SET_SEARCH"),
            AppSynonym("peeche jao", "SET_BACK")
        ),

        // ─── Clock ───
        "com.google.android.deskclock" to listOf(
            AppSynonym("alarm lagao", "CLOCK_ALARM"),
            AppSynonym("timer lagao", "CLOCK_TIMER"),
            AppSynonym("stopwatch shuru karo", "CLOCK_STOPWATCH"),
            AppSynonym("naya alarm", "CLOCK_ADD_ALARM"),
            AppSynonym("start karo", "CLOCK_START"),
            AppSynonym("stop karo", "CLOCK_STOP"),
            AppSynonym("reset karo", "CLOCK_RESET"),
            AppSynonym("lap karo", "CLOCK_LAP")
        ),

        // ─── Flipkart ───
        "com.flipkart.android" to listOf(
            AppSynonym("product dhundho", "FK_SEARCH"),
            AppSynonym("search karo", "FK_SEARCH"),
            AppSynonym("cart mein dalo", "FK_ADD_CART"),
            AppSynonym("abhi kharido", "FK_BUY"),
            AppSynonym("cart dekhao", "FK_CART"),
            AppSynonym("wishlist dekhao", "FK_WISHLIST"),
            AppSynonym("filter lagao", "FK_FILTER"),
            AppSynonym("sort karo", "FK_SORT"),
            AppSynonym("price batao", "READ_SCREEN"),
            AppSynonym("order track karo", "FK_TRACK")
        ),

        // ─── Zomato ───
        "com.application.zomato" to listOf(
            AppSynonym("khaana mangao", "ZM_ORDER"),
            AppSynonym("menu dekhao", "READ_SCREEN"),
            AppSynonym("search karo", "ZM_SEARCH"),
            AppSynonym("cart dekhao", "ZM_CART"),
            AppSynonym("order karo", "ZM_ORDER"),
            AppSynonym("coupon lagao", "ZM_PROMO"),
            AppSynonym("add karo", "ZM_ADD"),
            AppSynonym("delivery time batao", "READ_SCREEN"),
            AppSynonym("dining dekhao", "ZM_DINING"),
            AppSynonym("delivery dekhao", "ZM_DELIVERY")
        ),

        // ─── Swiggy ───
        "in.swiggy.android" to listOf(
            AppSynonym("khaana order karo", "SW_ORDER"),
            AppSynonym("search karo", "SW_SEARCH"),
            AppSynonym("cart dekhao", "SW_CART"),
            AppSynonym("checkout karo", "SW_CHECKOUT"),
            AppSynonym("coupon lagao", "SW_COUPON"),
            AppSynonym("add karo", "SW_ADD"),
            AppSynonym("instamart dekhao", "SW_INSTAMART"),
            AppSynonym("Swiggy se mangao", "SW_ORDER")
        ),

        // ─── Rapido ───
        "com.rapido.passenger" to listOf(
            AppSynonym("auto bulao", "RP_AUTO"),
            AppSynonym("bike bulao", "RP_BIKE"),
            AppSynonym("book karo", "RP_BOOK"),
            AppSynonym("cancel karo", "RP_CANCEL"),
            AppSynonym("driver details", "READ_SCREEN"),
            AppSynonym("ride track karo", "READ_SCREEN"),
            AppSynonym("rate karo", "RP_RATE"),
            AppSynonym("pickup dalo", "RP_PICKUP"),
            AppSynonym("drop dalo", "RP_DROP")
        ),

        // ─── Uber ───
        "com.ubercab" to listOf(
            AppSynonym("cab bulao", "UB_BOOK"),
            AppSynonym("gaadi bulao", "UB_BOOK"),
            AppSynonym("book karo", "UB_BOOK"),
            AppSynonym("cancel karo", "UB_CANCEL"),
            AppSynonym("kahan jana hai", "UB_DESTINATION"),
            AppSynonym("schedule karo", "UB_SCHEDULE"),
            AppSynonym("rate karo", "UB_RATE"),
            AppSynonym("ride options", "UB_OPTIONS")
        ),

        // ─── Where Is My Train ───
        "com.whereismytrain.android" to listOf(
            AppSynonym("train status", "WIMT_LIVE"),
            AppSynonym("platform batao", "READ_SCREEN"),
            AppSynonym("PNR check karo", "WIMT_PNR"),
            AppSynonym("train kab aayegi", "WIMT_LIVE"),
            AppSynonym("station search", "WIMT_STATION"),
            AppSynonym("schedule dekhao", "WIMT_SCHEDULE"),
            AppSynonym("train dhundho", "WIMT_SEARCH")
        ),

        // ─── Gmail ───
        "com.google.android.gm" to listOf(
            AppSynonym("email likho", "GM_COMPOSE"),
            AppSynonym("naya email", "GM_COMPOSE"),
            AppSynonym("email bhej", "GM_SEND"),
            AppSynonym("search karo", "GM_SEARCH"),
            AppSynonym("inbox dekhao", "GM_INBOX"),
            AppSynonym("reply karo", "GM_REPLY"),
            AppSynonym("delete karo", "GM_DELETE"),
            AppSynonym("menu kholo", "GM_MENU"),
            AppSynonym("mail padho", "READ_SCREEN")
        )
    )

    /**
     * Look up app-specific synonym for the current foreground app.
     * Returns commandId if found, null otherwise.
     */
    fun resolve(foregroundPackage: String, phrase: String): String? {
        val synonyms = appSynonyms[foregroundPackage] ?: return null
        val normalized = phrase.lowercase().trim()

        // Exact match first
        val exact = synonyms.find { it.phrase == normalized }
        if (exact != null) {
            Log.d(TAG, "App synonym: '$phrase' in $foregroundPackage → ${exact.commandId}")
            return exact.commandId
        }

        // Contains match
        val contains = synonyms.find { normalized.contains(it.phrase) || it.phrase.contains(normalized) }
        if (contains != null) {
            Log.d(TAG, "App synonym (contains): '$phrase' in $foregroundPackage → ${contains.commandId}")
            return contains.commandId
        }

        return null
    }

    /**
     * Check if we have synonyms for this app.
     */
    fun hasApp(packageName: String): Boolean = packageName in appSynonyms

    /**
     * Get all trained app packages.
     */
    fun getTrainedApps(): Set<String> = appSynonyms.keys

    /**
     * Get count of synonyms for an app.
     */
    fun getSynonymCount(packageName: String): Int = appSynonyms[packageName]?.size ?: 0

    /**
     * Get total synonym count across all apps.
     */
    fun getTotalCount(): Int = appSynonyms.values.sumOf { it.size }
}
