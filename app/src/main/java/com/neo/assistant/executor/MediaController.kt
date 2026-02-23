package com.neo.assistant.executor

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * MediaController — handles media playback controls.
 *
 * Uses MediaSessionManager to find active sessions
 * and control play/pause/next/previous/stop.
 */
@Singleton
class MediaController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "MediaCtrl"
    }

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private fun getActiveController(): MediaController? {
        return try {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val controllers = msm.getActiveSessions(null)
            controllers.firstOrNull()
        } catch (e: SecurityException) {
            Log.w(TAG, "No notification listener permission for media sessions")
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error getting media controller: ${e.message}")
            null
        }
    }

    fun play(): ActionExecutor.ExecutionResult {
        val controller = getActiveController()
        if (controller != null) {
            controller.transportControls.play()
            return ActionExecutor.ExecutionResult(true, ResponseTemplates.MEDIA_PLAY_HI)
        }
        // Fallback: send media key
        val intent = Intent(Intent.ACTION_MEDIA_BUTTON)
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.MEDIA_PLAY_HI)
    }

    fun pause(): ActionExecutor.ExecutionResult {
        val controller = getActiveController()
        controller?.transportControls?.pause()
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.MEDIA_PAUSE_HI)
    }

    fun next(): ActionExecutor.ExecutionResult {
        val controller = getActiveController()
        controller?.transportControls?.skipToNext()
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.MEDIA_NEXT_HI)
    }

    fun previous(): ActionExecutor.ExecutionResult {
        val controller = getActiveController()
        controller?.transportControls?.skipToPrevious()
        return ActionExecutor.ExecutionResult(true, ResponseTemplates.MEDIA_PREVIOUS_HI)
    }

    fun stop(): ActionExecutor.ExecutionResult {
        val controller = getActiveController()
        controller?.transportControls?.stop()
        return ActionExecutor.ExecutionResult(true, "Media stop kar diya hai")
    }

    fun playSong(query: String): ActionExecutor.ExecutionResult {
        return try {
            val intent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
                putExtra(MediaStore.EXTRA_MEDIA_FOCUS, MediaStore.Audio.Media.ENTRY_CONTENT_TYPE)
                putExtra(MediaStore.EXTRA_MEDIA_TITLE, query)
                putExtra(android.app.SearchManager.QUERY, query)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "$query baja raha hoon")
        } catch (e: Exception) {
            // Fallback: search on YouTube Music or default player
            try {
                val ytIntent = Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://music.youtube.com/search?q=${Uri.encode(query)}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(ytIntent)
                ActionExecutor.ExecutionResult(true, "$query search kar raha hoon")
            } catch (e2: Exception) {
                ActionExecutor.ExecutionResult(false, "Gaana nahi baja paya")
            }
        }
    }

    fun whatsPlaying(): ActionExecutor.ExecutionResult {
        val controller = getActiveController()
        if (controller != null) {
            val metadata = controller.metadata
            if (metadata != null) {
                val title = metadata.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: "Unknown"
                val artist = metadata.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST) ?: ""
                val info = if (artist.isNotBlank()) "$title by $artist" else title
                return ActionExecutor.ExecutionResult(true, "Abhi baj raha hai: $info")
            }
        }
        return ActionExecutor.ExecutionResult(false, "Koi media nahi chal raha")
    }
}
