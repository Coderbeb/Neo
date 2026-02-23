package com.neo.assistant.network

import android.util.Log
import com.neo.assistant.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GeminiClient — talks to Gemini API for command intent analysis.
 *
 * ONLY called when all 6 local phases fail to match a command.
 * Sends the unrecognized text and gets back:
 * - commandId (if Gemini identifies the intent)
 * - confidence (0-100)
 * - response (explanation)
 *
 * Results are cached in learned_commands for future offline use.
 */
@Singleton
class GeminiClient @Inject constructor() {

    companion object {
        private const val TAG = "Gemini"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    data class GeminiResult(
        val commandId: String?,
        val confidence: Int,
        val response: String,
        val success: Boolean
    )

    /**
     * Analyzes an unrecognized command using Gemini.
     * Returns the matched commandId + confidence + response.
     */
    suspend fun analyzeCommand(userText: String): GeminiResult = withContext(Dispatchers.IO) {
        try {
            val prompt = buildPrompt(userText)
            val response = callGemini(prompt)
            parseResponse(response)
        } catch (e: Exception) {
            Log.e(TAG, "Gemini call failed: ${e.message}")
            GeminiResult(null, 0, "Gemini se baat nahi ho payi", false)
        }
    }

    private fun buildPrompt(userText: String): String {
        return """
You are Neo, a Hindi voice assistant for blind users.
The user said: "$userText"

Match this to one of these command IDs:
GO_HOME, GO_BACK, RECENT_APPS, OPEN_NOTIFICATIONS, OPEN_QUICK_SETTINGS,
SCROLL_DOWN, SCROLL_UP, SWIPE_LEFT, SWIPE_RIGHT, LOCK_SCREEN,
OPEN_APP, CLOSE_APP, LIST_APPS, READ_SCREEN, LIST_CLICKABLES,
WIFI_ON, WIFI_OFF, BLUETOOTH_ON, BLUETOOTH_OFF, FLASHLIGHT_ON, FLASHLIGHT_OFF,
HOTSPOT_ON, HOTSPOT_OFF, LOCATION_ON, LOCATION_OFF, DND_ON, DND_OFF,
AIRPLANE_ON, AIRPLANE_OFF, MOBILE_DATA_ON, MOBILE_DATA_OFF, AUTO_ROTATE_ON, AUTO_ROTATE_OFF,
VOLUME_UP, VOLUME_DOWN, VOLUME_MUTE, VOLUME_FULL, BRIGHTNESS_UP, BRIGHTNESS_DOWN,
BATTERY_STATUS, MAKE_CALL, DIAL_NUMBER, ANSWER_CALL, END_CALL, REJECT_CALL,
SPEAKER_ON, SPEAKER_OFF, MUTE_CALL, UNMUTE_CALL, REDIAL,
SEND_SMS, READ_SMS, MEDIA_PLAY, MEDIA_PAUSE, MEDIA_NEXT, MEDIA_PREVIOUS, MEDIA_STOP,
PLAY_SONG, WHATS_PLAYING, TELL_TIME, TELL_DATE, SET_ALARM, SET_TIMER, CANCEL_ALARM,
TAKE_PHOTO, SEARCH_GOOGLE, SEARCH_YOUTUBE, TAKE_NOTE, READ_NOTES,
STOPWATCH_START, STOPWATCH_STOP, STOPWATCH_RESET, CALCULATOR,
NAVIGATE_TO, WHERE_AM_I, HELP, STOP_CANCEL, OPEN_SETTINGS, UNKNOWN

Reply ONLY in this JSON format:
{"commandId": "COMMAND", "confidence": 85, "params": {}, "phrase": "original trigger phrase"}

If you can't determine, use commandId "UNKNOWN" with confidence 0.
""".trimIndent()
    }

    private fun callGemini(prompt: String): String {
        val url = "$BASE_URL/${Constants.GEMINI_MODEL}:generateContent?key=${Constants.GEMINI_API_KEY}"

        val jsonBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.1)
                put("maxOutputTokens", 200)
            })
        }

        val request = Request.Builder()
            .url(url)
            .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            throw Exception("Gemini HTTP ${response.code}")
        }

        return response.body?.string() ?: throw Exception("Empty response")
    }

    private fun parseResponse(rawResponse: String): GeminiResult {
        return try {
            val json = JSONObject(rawResponse)
            val candidates = json.getJSONArray("candidates")
            val content = candidates.getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            // Extract JSON from response (might have markdown code fences)
            val jsonStr = content.replace(Regex("```json\\s*"), "")
                .replace(Regex("```\\s*"), "")
                .trim()

            val result = JSONObject(jsonStr)
            val commandId = result.getString("commandId")
            val confidence = result.optInt("confidence", 0)

            Log.i(TAG, "Gemini matched: $commandId (confidence: $confidence%)")

            GeminiResult(
                commandId = if (commandId == "UNKNOWN") null else commandId,
                confidence = confidence,
                response = "Gemini ne samjha: $commandId",
                success = commandId != "UNKNOWN" && confidence >= 60
            )
        } catch (e: Exception) {
            Log.e(TAG, "Parse failed: ${e.message}")
            GeminiResult(null, 0, "Gemini response parse nahi ho paya", false)
        }
    }
}
