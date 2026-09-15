package com.hydrahd.hydratv.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hydrahd.hydratv.data.WatchHistoryStore
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PlayerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val watchHistoryStore = WatchHistoryStore(application)

    val player = HydraPlayer(application)

    override fun onCleared() {
        player.release()
        super.onCleared()
    }

    private suspend fun saveProgress(
        media: Media,
        position: Long,
        duration: Long,
        nextEpisode: Episode?
    ): Media? {
        if (position < 0 || duration <= 0) {
            return null
        }

        val progressPercent = position.toDouble() / duration

        val updatedMedia = when (media) {
            is Movie -> media.copy(
                positionMs = position,
                durationMs = duration,
                lastWatched = System.currentTimeMillis(),
                watched = progressPercent >= 0.95
            )

            is Episode -> media.copy(
                positionMs = position,
                durationMs = duration,
                lastWatched = System.currentTimeMillis(),
                watched = progressPercent >= 0.95
            )

            else -> return null
        }

        watchHistoryStore.saveProgress(updatedMedia)

        if (media is Episode && progressPercent >= 0.95) {
            nextEpisode?.let {
                watchHistoryStore.saveProgress(
                    it.copy(
                        positionMs = 0L,
                        durationMs = 0L,
                        lastWatched = System.currentTimeMillis(),
                        watched = false
                    )
                )
            }
        }

        return updatedMedia
    }


    private suspend fun saveCurrentPlayback() {
        val media = player.currentMedia ?: return

        val position = player.exoPlayer.currentPosition
        val duration = player.exoPlayer.duration
        val nextEpisode = player.nextEpisode

        withContext(Dispatchers.IO) {
            saveProgress(
                media = media,
                position = position,
                duration = duration,
                nextEpisode = nextEpisode
            )
        }
    }

    fun stopPlayback(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            saveCurrentPlayback()
            player.stop()
            onComplete()
        }
    }

    fun handleEpisodeEnded(onComplete: () -> Unit) {
        viewModelScope.launch {
            saveCurrentPlayback()
            onComplete()
        }
    }
}