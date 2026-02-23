package com.neo.assistant.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.PowerManager
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import com.neo.assistant.MainActivity
import com.neo.assistant.R
import com.neo.assistant.core.CommandBrain
import com.neo.assistant.core.NeoState
import com.neo.assistant.core.StateMachine
import com.neo.assistant.data.repository.CommandRepository
import com.neo.assistant.data.repository.ContactRepository
import com.neo.assistant.data.repository.SettingsRepository
import com.neo.assistant.data.repository.SynonymRepository
import com.neo.assistant.executor.ActionExecutor
import com.neo.assistant.utils.LogManager
import com.neo.assistant.voice.SpeechRecognizerManager
import com.neo.assistant.voice.TTSManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * NeoForegroundService — the orchestrator.
 *
 * Full pipeline: Listen → StateMachine → CommandBrain → ActionExecutor → TTS → Listen
 */
@AndroidEntryPoint
class NeoForegroundService : Service() {

    companion object {
        private const val TAG = "NeoService"
        private const val CHANNEL_ID = "neo_service_channel"
        private const val NOTIFICATION_ID = 1
    }

    // ─── Injected Dependencies ──────────────────────────────────────────────
    @Inject lateinit var logManager: LogManager
    @Inject lateinit var synonymRepository: SynonymRepository
    @Inject lateinit var commandRepository: CommandRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var contactRepository: ContactRepository
    @Inject lateinit var commandBrain: CommandBrain
    @Inject lateinit var actionExecutor: ActionExecutor
    @Inject lateinit var speechRecognizer: SpeechRecognizerManager
    @Inject lateinit var ttsManager: TTSManager
    @Inject lateinit var databaseSeeder: com.neo.assistant.data.DatabaseSeeder

    // ─── Runtime Components ─────────────────────────────────────────────────
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var wakeLock: PowerManager.WakeLock? = null
    private var stateMachine: StateMachine? = null

    // ─── Binder for MainActivity ────────────────────────────────────────────
    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): NeoForegroundService = this@NeoForegroundService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    // ─── Lifecycle ──────────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "NeoForegroundService created")

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        acquireWakeLock()

        serviceScope.launch {
            initializeService()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i(TAG, "NeoForegroundService onStartCommand")

        when (intent?.action) {
            "ACTION_ACTIVATE" -> {
                stateMachine?.activate()
                logManager.logInfo(TAG, "Voice activated from notification")
            }
            "ACTION_STOP" -> {
                stopSelf()
            }
            "DEBUG_COMMAND" -> {
                val command = intent.getStringExtra("command") ?: return START_STICKY
                Log.i(TAG, "⚡ Debug command received: \"$command\"")
                logManager.logInfo(TAG, "Debug command: \"$command\"")
                handleCommand(command)
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        Log.i(TAG, "NeoForegroundService destroyed")

        speechRecognizer.destroy()
        ttsManager.destroy()
        stateMachine?.destroy()

        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    // ─── Initialization ─────────────────────────────────────────────────────

    private suspend fun initializeService() {
        try {
            logManager.logSystem("Neo service starting...")

            // Step 1: Seed DB from assets on first launch
            logManager.logData("Checking database seed...")
            val seeded = databaseSeeder.seedIfNeeded()
            if (seeded > 0) {
                logManager.logData("Seeded $seeded synonyms from JSON")
            }

            // Step 2: Load data into memory
            logManager.logData("Loading synonym database...")
            synonymRepository.loadAll()
            val synonymCount = synonymRepository.getCount()
            logManager.logData("Loaded $synonymCount synonyms")

            logManager.logData("Loading learned commands...")
            commandRepository.loadLearnedCommands()

            logManager.logData("Loading settings...")
            settingsRepository.loadAll()

            logManager.logData("Loading contact aliases...")
            contactRepository.loadAll()

            // Step 2: Initialize TTS
            logManager.logSystem("Initializing TTS...")
            ttsManager.initialize()

            // Step 3: Wire TTS ↔ SpeechRecognizer coordination
            ttsManager.speechRecognizerManager = speechRecognizer

            // Step 4: Initialize Speech Recognizer
            logManager.logSystem("Initializing speech recognizer...")
            speechRecognizer.initialize()
            speechRecognizer.onResult = { text -> handleSpeechResult(text) }
            speechRecognizer.onPartialResult = { text ->
                logManager.logInfo(TAG, "Partial: $text")
            }

            // Step 5: Initialize State Machine
            logManager.logSystem("Initializing state machine...")
            val vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator
            stateMachine = StateMachine(ttsManager, logManager, vibrator).apply {
                onStateChanged = { state -> handleStateChange(state) }
                onCommandReceived = { command -> handleCommand(command) }
                onAnswerReceived = { answer -> handleAnswer(answer) }
            }

            // Step 6: Wire TTS completion → StateMachine
            ttsManager.onSpeechDone = {
                if (stateMachine?.state is NeoState.Executing) {
                    stateMachine?.commandCompleted()
                }
            }

            // Step 7: Start continuous listening
            logManager.logSystem("Starting continuous voice recognition...")
            speechRecognizer.startListening()

            // Done!
            logManager.logSuccess(TAG, "Neo service started successfully ✓")
            logManager.logInfo(TAG, "Say \"Neo\" to activate")

        } catch (e: Exception) {
            logManager.logError(TAG, "Service init failed: ${e.message}")
            Log.e(TAG, "Init failed", e)
        }
    }

    // ─── Pipeline Handlers ──────────────────────────────────────────────────

    private fun handleSpeechResult(text: String) {
        logManager.logInfo(TAG, "Heard: \"$text\"")
        stateMachine?.processSpeechInput(text)
    }

    private fun handleCommand(command: String) {
        serviceScope.launch {
            try {
                logManager.logInfo(TAG, "Processing: \"$command\"")

                val action = commandBrain.process(command)
                logManager.logInfo(TAG, "Action: ${action::class.simpleName}")

                val result = actionExecutor.execute(action)
                ttsManager.speak(result.responseText, result.language)

                logManager.logSuccess(TAG, "Done: ${result.responseText.take(60)}")

            } catch (e: Exception) {
                logManager.logError(TAG, "Command failed: ${e.message}")
                ttsManager.speak("Kuch error aa gaya hai", "hi")
                stateMachine?.commandCompleted()
            }
        }
    }

    private fun handleAnswer(answer: String) {
        logManager.logInfo(TAG, "Answer received: \"$answer\"")
        handleCommand(answer)
    }

    private fun handleStateChange(state: NeoState) {
        logManager.logInfo(TAG, "State → ${state.name}")
        when (state) {
            is NeoState.Active -> speechRecognizer.startListening()
            is NeoState.Sleeping -> { /* Still listening for wake word */ }
            is NeoState.Executing -> { /* Waiting for command */ }
            is NeoState.WaitingResponse -> { /* Waiting for answer */ }
        }
    }

    // ─── Notification ───────────────────────────────────────────────────────

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val activateIntent = Intent(this, NeoForegroundService::class.java).apply {
            action = "ACTION_ACTIVATE"
        }
        val activatePending = PendingIntent.getService(
            this, 1, activateIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, NeoForegroundService::class.java).apply {
            action = "ACTION_STOP"
        }
        val stopPending = PendingIntent.getService(
            this, 2, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(openPending)
            .setOngoing(true)
            .addAction(0, getString(R.string.notification_action_activate), activatePending)
            .addAction(0, getString(R.string.notification_action_stop), stopPending)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    // ─── WakeLock ───────────────────────────────────────────────────────────

    private fun acquireWakeLock() {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "neo:service_wakelock"
        ).apply {
            acquire(10 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
        wakeLock = null
    }

    // ─── Public API ─────────────────────────────────────────────────────────

    fun isRunning(): Boolean = true
    fun getSynonymCount(): Int = synonymRepository.getAllPhrases().size
    fun getCurrentState(): String = stateMachine?.state?.name ?: "UNKNOWN"
}
