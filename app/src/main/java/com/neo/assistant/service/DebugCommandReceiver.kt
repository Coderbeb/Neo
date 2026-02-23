package com.neo.assistant.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * DebugCommandReceiver — accepts text commands from ADB for testing.
 *
 * Usage from ADB:
 *   adb shell am broadcast -a com.neo.assistant.DEBUG_COMMAND --es command "wifi on"
 *
 * This feeds the command through Neo's real pipeline:
 *   CommandBrain.process() → ActionExecutor.execute() → TTS response
 */
class DebugCommandReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "DebugCmdRx"
        const val ACTION = "com.neo.assistant.DEBUG_COMMAND"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val command = intent.getStringExtra("command")
        if (command.isNullOrBlank()) {
            Log.w(TAG, "No command provided")
            return
        }

        Log.i(TAG, "⚡ Debug command received: \"$command\"")

        // Forward to NeoForegroundService via internal intent
        val serviceIntent = Intent(context, NeoForegroundService::class.java).apply {
            action = "DEBUG_COMMAND"
            putExtra("command", command)
        }

        try {
            context.startService(serviceIntent)
            Log.i(TAG, "Command forwarded to NeoForegroundService")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to forward command: ${e.message}")
        }
    }
}
