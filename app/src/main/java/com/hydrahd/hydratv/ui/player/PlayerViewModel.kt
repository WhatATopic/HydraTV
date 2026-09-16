package com.hydrahd.hydratv.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hydrahd.hydratv.data.HydraRepository
import com.hydrahd.hydratv.model.Media
import kotlinx.coroutines.launch

class PlayerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = HydraRepository(application)

    val player = HydraPlayer(application)

    override fun onCleared() {
        player.release()
        super.onCleared()
    }

    private suspend fun saveCurrentPlayback() {
        val media = player.currentMedia ?: return

        repository.savePlaybackProgress(
            media = media,
            position = player.exoPlayer.currentPosition,
            duration = player.exoPlayer.duration,
            nextEpisode = player.nextEpisode
        )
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

    fun hasResumableProgress(media: Media): Boolean {
        return media.positionMs > 0L &&
                media.progressPercent < 99.0
    }

    fun getMediaUrl(media: Media): String {
        return repository.getMediaUrl(media)
    }
}