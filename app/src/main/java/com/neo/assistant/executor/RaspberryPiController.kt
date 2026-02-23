package com.neo.assistant.executor

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * RaspberryPiController — communication bridge to Raspberry Pi.
 *
 * Supports two modes:
 * 1. WebSocket (Wi-Fi): ws://raspberrypi.local:8765
 * 2. HTTP fallback: http://raspberrypi.local:5000
 *
 * Pi Commands:
 * - SCENE_DESCRIBE: front camera → AI scene description → TTS
 * - DISTANCE_READ: ultrasonic sensor → distance in cm → TTS
 * - OCR_READ: camera → text recognition → TTS
 * - MONITOR_START: continuous ultrasonic → alert if <50cm
 * - MONITOR_STOP: stop continuous monitoring
 *
 * Emergency priority system:
 * - EMERGENCY (<50cm): stop everything, alarm, vibrate
 * - HIGH (obstacle detected): interrupt current speech
 * - NORMAL (descriptions): queue after current speech
 */
@Singleton
class RaspberryPiController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "RaspberryPi"

        // Connection settings
        private const val WS_URL = "ws://raspberrypi.local:8765"
        private const val HTTP_URL = "http://raspberrypi.local:5000"
        private const val CONNECT_TIMEOUT = 5L  // seconds
        private const val READ_TIMEOUT = 10L

        // Alert thresholds (cm)
        private const val EMERGENCY_DISTANCE = 50
        private const val WARNING_DISTANCE = 100
        private const val SAFE_DISTANCE = 200
    }

    enum class Priority { NORMAL, HIGH, EMERGENCY }

    data class PiResponse(
        val success: Boolean,
        val command: String,
        val data: String,
        val priority: Priority = Priority.NORMAL
    )

    // Callbacks
    var onResponse: ((PiResponse) -> Unit)? = null
    var onEmergency: ((String) -> Unit)? = null
    var onConnectionChange: ((Boolean) -> Unit)? = null

    private val client = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var isConnected = false
    private var isMonitoring = false
    private val handler = Handler(Looper.getMainLooper())

    /**
     * Connect to Raspberry Pi via WebSocket.
     */
    fun connect() {
        try {
            val request = Request.Builder()
                .url(WS_URL)
                .build()

            webSocket = client.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    isConnected = true
                    onConnectionChange?.invoke(true)
                    Log.i(TAG, "Connected to Raspberry Pi")
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    handleMessage(text)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    isConnected = false
                    onConnectionChange?.invoke(false)
                    Log.w(TAG, "WebSocket failed: ${t.message}")
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    isConnected = false
                    onConnectionChange?.invoke(false)
                    Log.i(TAG, "WebSocket closed: $reason")
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Connect failed: ${e.message}")
        }
    }

    /**
     * Disconnect from Raspberry Pi.
     */
    fun disconnect() {
        isMonitoring = false
        webSocket?.close(1000, "Neo disconnected")
        webSocket = null
        isConnected = false
        onConnectionChange?.invoke(false)
        Log.i(TAG, "Disconnected from Pi")
    }

    // ─── Commands ───

    /**
     * "Saamne kya hai" → camera capture → AI scene description
     */
    fun describeScene() {
        sendCommand("SCENE_DESCRIBE")
    }

    /**
     * "Kitni door hai" → ultrasonic distance reading
     */
    fun readDistance() {
        sendCommand("DISTANCE_READ")
    }

    /**
     * "Yeh kya likha hai" → OCR text recognition
     */
    fun readText() {
        sendCommand("OCR_READ")
    }

    /**
     * "Monitoring shuru karo" → continuous ultrasonic alerts
     */
    fun startMonitoring() {
        isMonitoring = true
        sendCommand("MONITOR_START")
        Log.i(TAG, "Monitoring started")
    }

    /**
     * "Monitoring band karo" → stop continuous alerts
     */
    fun stopMonitoring() {
        isMonitoring = false
        sendCommand("MONITOR_STOP")
        Log.i(TAG, "Monitoring stopped")
    }

    // ─── Internal ───

    /**
     * Send command to Pi — tries WebSocket first, falls back to HTTP.
     */
    private fun sendCommand(command: String, params: Map<String, String> = emptyMap()) {
        if (isConnected && webSocket != null) {
            sendViaWebSocket(command, params)
        } else {
            sendViaHttp(command, params)
        }
    }

    private fun sendViaWebSocket(command: String, params: Map<String, String>) {
        try {
            val json = JSONObject().apply {
                put("command", command)
                params.forEach { (k, v) -> put(k, v) }
            }
            webSocket?.send(json.toString())
            Log.d(TAG, "WS sent: $command")
        } catch (e: Exception) {
            Log.e(TAG, "WS send failed: ${e.message}")
            // Fallback to HTTP
            sendViaHttp(command, params)
        }
    }

    private fun sendViaHttp(command: String, params: Map<String, String>) {
        Thread {
            try {
                val json = JSONObject().apply {
                    put("command", command)
                    params.forEach { (k, v) -> put(k, v) }
                }

                val body = json.toString()
                    .toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$HTTP_URL/command")
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string() ?: ""

                if (response.isSuccessful) {
                    handleMessage(responseBody)
                } else {
                    val error = PiResponse(false, command, "Pi not responding", Priority.NORMAL)
                    handler.post { onResponse?.invoke(error) }
                }

                response.close()
            } catch (e: Exception) {
                Log.e(TAG, "HTTP failed: ${e.message}")
                val error = PiResponse(false, command, "Cannot reach Raspberry Pi", Priority.NORMAL)
                handler.post { onResponse?.invoke(error) }
            }
        }.start()
    }

    /**
     * Parse incoming message from Pi and determine priority.
     */
    private fun handleMessage(text: String) {
        try {
            val json = JSONObject(text)
            val command = json.optString("command", "UNKNOWN")
            val data = json.optString("data", "")
            val distance = json.optInt("distance", -1)

            // Determine priority based on content
            val priority = when {
                distance in 1 until EMERGENCY_DISTANCE -> Priority.EMERGENCY
                distance in EMERGENCY_DISTANCE until WARNING_DISTANCE -> Priority.HIGH
                else -> Priority.NORMAL
            }

            val response = PiResponse(true, command, data, priority)

            handler.post {
                when (priority) {
                    Priority.EMERGENCY -> {
                        Log.w(TAG, "⚠️ EMERGENCY: Object at ${distance}cm!")
                        onEmergency?.invoke("Khatarnak! ${distance} centimeter door cheez hai! Ruk jaiye!")
                    }
                    Priority.HIGH -> {
                        Log.w(TAG, "⚡ HIGH: Object at ${distance}cm")
                        onResponse?.invoke(response)
                    }
                    Priority.NORMAL -> {
                        onResponse?.invoke(response)
                    }
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Parse error: ${e.message}")
        }
    }

    /**
     * Format Pi response for TTS.
     */
    fun formatForTTS(response: PiResponse): String {
        return when (response.command) {
            "SCENE_DESCRIBE" -> "Saamne ${response.data}"
            "DISTANCE_READ" -> {
                val dist = response.data.toIntOrNull()
                if (dist != null) {
                    when {
                        dist < EMERGENCY_DISTANCE -> "Khatarnak! Sirf $dist centimeter door cheez hai!"
                        dist < WARNING_DISTANCE -> "Savdhaan. $dist centimeter door kuch hai."
                        else -> "$dist centimeter door hai."
                    }
                } else response.data
            }
            "OCR_READ" -> if (response.data.isNotEmpty()) "Likha hai: ${response.data}" else "Kuch nahi padh paya"
            "MONITOR_START" -> "Monitoring shuru. Main aapko batata rahunga agar kuch aaye."
            "MONITOR_STOP" -> "Monitoring band."
            else -> response.data
        }
    }

    fun isConnected(): Boolean = isConnected
    fun isMonitoring(): Boolean = isMonitoring
}
