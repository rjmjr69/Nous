package com.aetherai.app.data

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.view.KeyEvent

enum class MediaControlAction(val label: String, val keyCode: Int) {
    PLAY_PAUSE("Play / Pause", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE),
    PLAY("Play", KeyEvent.KEYCODE_MEDIA_PLAY),
    PAUSE("Pause", KeyEvent.KEYCODE_MEDIA_PAUSE),
    NEXT("Next Track", KeyEvent.KEYCODE_MEDIA_NEXT),
    PREVIOUS("Previous Track", KeyEvent.KEYCODE_MEDIA_PREVIOUS),
    STOP("Stop Playback", KeyEvent.KEYCODE_MEDIA_STOP)
}

object NousMediaControlHelper {

    fun getNowPlayingSummary(context: Context): String {
        val policy = NousDeepControlGuard.loadPolicy(context)
        if (!policy.mediaControlEnabled) {
            return "Media control is currently locked OFF. Enable it in Tools -> Deep Phone Control."
        }
        val controllers = getActiveControllers(context)
        val active = controllers.firstOrNull()
        if (active == null) {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val playing = audio?.isMusicActive == true
            return if (playing) {
                "Audio is actively playing (grant Notification Access to inspect track title & player)."
            } else {
                "No active media session detected."
            }
        }
        val meta = active.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        val stateName = when (active.playbackState?.state) {
            PlaybackState.STATE_PLAYING -> "Playing"
            PlaybackState.STATE_PAUSED -> "Paused"
            PlaybackState.STATE_BUFFERING -> "Buffering"
            else -> "Idle"
        }
        val track = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" — ")
        return if (track.isNotBlank()) {
            "$stateName in ${active.packageName}: $track"
        } else {
            "$stateName in ${active.packageName}"
        }
    }

    fun dispatchMediaAction(context: Context, action: MediaControlAction): Result<String> {
        val policy = NousDeepControlGuard.loadPolicy(context)
        if (!policy.mediaControlEnabled) {
            return Result.failure(IllegalStateException("Media playback control is locked OFF. Enable it in Tools -> Deep Phone Control."))
        }
        val controllers = getActiveControllers(context)
        val target = controllers.firstOrNull()
        if (target != null) {
            val tc = target.transportControls
            when (action) {
                MediaControlAction.PLAY -> tc.play()
                MediaControlAction.PAUSE -> tc.pause()
                MediaControlAction.PLAY_PAUSE -> {
                    if (target.playbackState?.state == PlaybackState.STATE_PLAYING) tc.pause() else tc.play()
                }
                MediaControlAction.NEXT -> tc.skipToNext()
                MediaControlAction.PREVIOUS -> tc.skipToPrevious()
                MediaControlAction.STOP -> tc.stop()
            }
            NousDeepControlGuard.recordAudit(context, "MEDIA_CONTROL", "${action.label} (${target.packageName})", "EXECUTED")
            return Result.success("Sent ${action.label} to ${target.packageName}.")
        }

        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return Result.failure(IllegalStateException("AudioManager unavailable."))
        val now = SystemClock.uptimeMillis()
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, action.keyCode, 0))
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, action.keyCode, 0))
        NousDeepControlGuard.recordAudit(context, "MEDIA_KEY", action.label, "DISPATCHED")
        return Result.success("Dispatched media key: ${action.label}.")
    }

    private fun getActiveControllers(context: Context): List<MediaController> {
        if (!TextNotificationListenerService.isNotificationAccessEnabled(context)) return emptyList()
        return runCatching {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            val listener = ComponentName(context, TextNotificationListenerService::class.java)
            msm?.getActiveSessions(listener).orEmpty()
        }.getOrElse { emptyList() }
    }
}
