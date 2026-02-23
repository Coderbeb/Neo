package com.neo.assistant.network

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.work.*
import com.neo.assistant.data.NeoDatabase
import com.neo.assistant.data.entities.LearnedCommand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * GeminiWorker — WorkManager periodic worker for background learning.
 *
 * Runs when internet available AND unresolved failed commands exist.
 * Sends failed commands to Gemini, saves results as learned commands.
 */
class GeminiWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "GeminiWorker"
        private const val WORK_NAME = "gemini_learning"
        private const val BATCH_SIZE = 10

        /**
         * Schedule periodic learning work.
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<GeminiWorker>(
                30, TimeUnit.MINUTES,
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )

            Log.i(TAG, "Gemini learning scheduled")
        }
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val db = Room.databaseBuilder(
                applicationContext,
                NeoDatabase::class.java,
                "neo_database"
            ).build()

            val failedDao = db.failedCommandDao()
            val learnedDao = db.learnedCommandDao()

            val unresolved = failedDao.getUnresolved()
            if (unresolved.isEmpty()) {
                Log.d(TAG, "No unresolved commands")
                db.close()
                return@withContext Result.success()
            }

            Log.i(TAG, "Processing ${unresolved.size} failed commands")
            val gemini = GeminiClient()
            val batch = unresolved.take(BATCH_SIZE)
            val unique = batch.distinctBy { it.inputText.lowercase().trim() }

            for (failed in unique) {
                try {
                    val result = gemini.analyzeCommand(failed.inputText)

                    if (result.success && result.commandId != null) {
                        val confFloat = result.confidence / 100f
                        val highConfidence = confFloat >= 0.85f
                        val learned = LearnedCommand(
                            inputText = failed.inputText.lowercase().trim(),
                            commandId = result.commandId,
                            confidence = confFloat,
                            usageCount = 1,
                            needsVerification = !highConfidence,
                            createdAt = System.currentTimeMillis(),
                            lastUsedAt = System.currentTimeMillis()
                        )
                        learnedDao.insert(learned)
                        Log.i(TAG, "Learned: '${failed.inputText}' → ${result.commandId}")
                    }

                    failedDao.markResolved(failed.id, result.commandId ?: "UNKNOWN")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed: ${failed.inputText} — ${e.message}")
                }
            }

            db.close()
            Log.i(TAG, "Batch complete: ${unique.size} processed")
            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Worker failed: ${e.message}")
            Result.retry()
        }
    }
}
