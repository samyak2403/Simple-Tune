package com.samyak.simpletube.playback

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

class SleepTimer(
    private val scope: CoroutineScope,
    val player: Player,
) : Player.Listener {
    private var sleepTimerJob: Job? = null
    var triggerTime by mutableLongStateOf(-1L)
        private set
    var pauseWhenSongEnd by mutableStateOf(false)
        private set
    val isActive: Boolean
        get() = triggerTime != -1L || pauseWhenSongEnd

    fun start(minute: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minute == -1) {
            triggerTime = -1L
            pauseWhenSongEnd = true
        } else if (minute > 0) {
            pauseWhenSongEnd = false
            val durationMs = minute.minutes.inWholeMilliseconds
            val endElapsed = SystemClock.elapsedRealtime() + durationMs
            triggerTime = System.currentTimeMillis() + durationMs
            sleepTimerJob = scope.launch {
                while (true) {
                    val remaining = endElapsed - SystemClock.elapsedRealtime()
                    if (remaining <= 0L) break
                    triggerTime = System.currentTimeMillis() + remaining
                    delay(minOf(remaining, 1000L))
                }
                player.pause()
                triggerTime = -1L
            }
        } else {
            clear()
        }
    }

    fun remainingTimeMillis(): Long =
        when {
            pauseWhenSongEnd -> {
                val duration = player.duration
                if (duration == C.TIME_UNSET || duration < 0L) 0L
                else (duration - player.currentPosition).coerceAtLeast(0L)
            }
            triggerTime != -1L -> (triggerTime - System.currentTimeMillis()).coerceAtLeast(0L)
            else -> 0L
        }

    fun clear() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        pauseWhenSongEnd = false
        triggerTime = -1L
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        if (pauseWhenSongEnd) {
            pauseWhenSongEnd = false
            player.pause()
        }
    }

    override fun onPlaybackStateChanged(@Player.State playbackState: Int) {
        if (playbackState == Player.STATE_ENDED && pauseWhenSongEnd) {
            pauseWhenSongEnd = false
            player.pause()
        }
    }
}
