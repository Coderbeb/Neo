package com.neo.assistant.executor

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import com.neo.assistant.utils.ExpressionEvaluator
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UtilityController — handles time, date, alarms, timers,
 * calculator, notes, web search, and stopwatch.
 */
@Singleton
class UtilityController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var stopwatchStart: Long = 0
    private var stopwatchRunning = false
    private var stopwatchElapsed: Long = 0

    fun tellTime(): ActionExecutor.ExecutionResult {
        val sdf = SimpleDateFormat("h:mm a", Locale("en", "IN"))
        val time = sdf.format(Date())
        return ActionExecutor.ExecutionResult(true,
            ResponseTemplates.format(ResponseTemplates.TIME_HI, "time" to time))
    }

    fun tellDate(): ActionExecutor.ExecutionResult {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("en", "IN"))
        val date = sdf.format(Date())
        return ActionExecutor.ExecutionResult(true,
            ResponseTemplates.format(ResponseTemplates.DATE_HI, "date" to date))
    }

    fun setAlarm(hour: Int, minute: Int): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "Alarm $hour:${minute.toString().padStart(2, '0')} par laga diya hai")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Alarm set nahi ho paya")
        }
    }

    fun setTimer(seconds: Int): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            val minutes = seconds / 60
            val secs = seconds % 60
            val timeStr = if (minutes > 0) "$minutes minute" else "$secs second"
            ActionExecutor.ExecutionResult(true, "Timer $timeStr ka laga diya hai")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Timer set nahi ho paya")
        }
    }

    fun cancelAlarm(): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(AlarmClock.ACTION_DISMISS_ALARM).apply {
                putExtra(AlarmClock.EXTRA_ALARM_SEARCH_MODE, AlarmClock.ALARM_SEARCH_MODE_ALL)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "Alarm cancel kar diya hai")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Alarm cancel nahi ho paya")
        }
    }

    fun takePhoto(): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, ResponseTemplates.TAKING_PHOTO_HI)
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Camera nahi khul paya")
        }
    }

    fun searchGoogle(query: String): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "$query search kar raha hoon Google par")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Google search nahi ho paya")
        }
    }

    fun searchYouTube(query: String): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "$query YouTube par search kar raha hoon")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "YouTube search nahi ho paya")
        }
    }

    fun takeNote(text: String): ActionExecutor.ExecutionResult {
        // Save to shared preferences for now (will use DB later)
        val prefs = context.getSharedPreferences("neo_notes", Context.MODE_PRIVATE)
        val notes = prefs.getStringSet("notes", mutableSetOf()) ?: mutableSetOf()
        val newNotes = notes.toMutableSet()
        val timestamp = SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()).format(Date())
        newNotes.add("[$timestamp] $text")
        prefs.edit().putStringSet("notes", newNotes).apply()
        return ActionExecutor.ExecutionResult(true, "Note save kar diya hai: $text")
    }

    fun readNotes(): ActionExecutor.ExecutionResult {
        val prefs = context.getSharedPreferences("neo_notes", Context.MODE_PRIVATE)
        val notes = prefs.getStringSet("notes", emptySet()) ?: emptySet()
        return if (notes.isNotEmpty()) {
            val latest = notes.toList().sortedDescending().take(3).joinToString(". ")
            ActionExecutor.ExecutionResult(true, "Aapke notes: $latest")
        } else {
            ActionExecutor.ExecutionResult(true, "Koi note save nahi hai")
        }
    }

    fun setReminder(time: Long, text: String): ActionExecutor.ExecutionResult {
        // For now, use AlarmClock intent
        return ActionExecutor.ExecutionResult(false, "Reminder feature Phase 8 mein aayega")
    }

    fun calculate(expression: String): ActionExecutor.ExecutionResult {
        return try {
            val result = ExpressionEvaluator.evaluate(expression)
            ActionExecutor.ExecutionResult(true,
                ResponseTemplates.format(ResponseTemplates.CALCULATOR_RESULT_HI, "result" to result.toString()))
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Calculate nahi ho paya: ${e.message}")
        }
    }

    // ─── Stopwatch ──────────────────────────────────────────────────────────

    fun stopwatchStart(): ActionExecutor.ExecutionResult {
        stopwatchStart = System.currentTimeMillis()
        stopwatchRunning = true
        return ActionExecutor.ExecutionResult(true, "Stopwatch shuru kar diya hai")
    }

    fun stopwatchStop(): ActionExecutor.ExecutionResult {
        if (!stopwatchRunning) {
            return ActionExecutor.ExecutionResult(false, "Stopwatch chal nahi raha")
        }
        stopwatchElapsed = System.currentTimeMillis() - stopwatchStart
        stopwatchRunning = false
        val seconds = stopwatchElapsed / 1000
        val minutes = seconds / 60
        val secs = seconds % 60
        return ActionExecutor.ExecutionResult(true, "Stopwatch ruka: $minutes minute $secs seconds")
    }

    fun stopwatchReset(): ActionExecutor.ExecutionResult {
        stopwatchStart = 0
        stopwatchElapsed = 0
        stopwatchRunning = false
        return ActionExecutor.ExecutionResult(true, "Stopwatch reset kar diya hai")
    }
}
