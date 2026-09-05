package com.hydrahd.hydratv.ui.player

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.session.MediaSession
import com.hydrahd.hydratv.data.WatchProgressStore
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Movie
import com.hydrahd.hydratv.resolver.MediaSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class HydraPlayer(
    context: Context,
    private val watchProgressStore: WatchProgressStore
) {

    private val player = ExoPlayer.Builder(context)
        .build()

    private val mediaSession = MediaSession.Builder(context, player)
        .setId("HydraTV")
        .build()
    val exoPlayer: ExoPlayer
        get() = player

    private var currentMedia: Media? = null

    var isReady by mutableStateOf(false)
        private set

    var onEpisodeEnded: (() -> Unit)? = null

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    init {
        player.addListener(
            object : Player.Listener {

                override fun onPlaybackStateChanged(
                    playbackState: Int
                ) {
                    if (playbackState == Player.STATE_ENDED) {
                        isReady = false
                        onEpisodeEnded?.invoke()
                    }
                }
                override fun onTracksChanged(tracks: Tracks) {
                    val videoGroup = tracks.groups
                        .firstOrNull { it.type == C.TRACK_TYPE_VIDEO }
                        ?: return

                    var highestWidth = 0
                    var highestHeight = 0

                    for (i in 0 until videoGroup.length) {
                        val format = videoGroup.getTrackFormat(i)

                        if (format.width * format.height > highestWidth * highestHeight) {
                            highestWidth = format.width
                            highestHeight = format.height
                        }
                    }

                    if (highestWidth > 0 && highestHeight > 0) {
                        android.util.Log.d(
                            "PLAYER_DEBUG",
                            "Highest video resolution: ${highestWidth}x${highestHeight}"
                        )

                        player.trackSelectionParameters =
                            player.trackSelectionParameters
                                .buildUpon()
                                .setMinVideoSize(highestWidth, highestHeight)
                                .setMaxVideoSize(highestWidth, highestHeight)
                                .build()
                    }
                }
            }
        )
    }

    @OptIn(UnstableApi::class)
    fun play(
        source: MediaSource,
        media: Media
    ) {
        currentMedia = media

        when (source.mimeType) {

            "application/vnd.apple.mpegurl" -> {

                val dataSourceFactory =
                    DefaultHttpDataSource.Factory()

                val mediaSource =
                    HlsMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(
                            MediaItem.fromUri(source.url)
                        )

                player.setMediaSource(mediaSource)
            }

            else -> {

                player.setMediaItem(
                    MediaItem.fromUri(source.url)
                )
            }
        }
        player.prepare()
        player.pause()
        isReady = true
    }

    fun release() {
        scope.cancel()
        mediaSession.release()
        player.release()
    }

    private fun saveProgress() {
        val media = currentMedia ?: return

        val position = player.currentPosition
        val duration = player.duration

        if (position <= 0 || duration <= 0) {
            return
        }

        scope.launch {
            val progressPercent = position.toDouble() / duration

            if (progressPercent !in 0.05..<0.95) {
                watchProgressStore.removeProgress(media)
            } else {
                val updatedMedia = when (media) {
                    is Movie -> media.copy(
                        positionMs = position,
                        durationMs = duration,
                        lastWatched = System.currentTimeMillis()
                    )

                    is Episode -> media.copy(
                        positionMs = position,
                        durationMs = duration,
                        lastWatched = System.currentTimeMillis()
                    )

                    else -> return@launch
                }

                watchProgressStore.saveProgress(updatedMedia)
            }
        }
    }

    fun stop() {
        saveProgress()
        player.stop()
        player.clearMediaItems()
        currentMedia = null
        isReady = false
    }
}