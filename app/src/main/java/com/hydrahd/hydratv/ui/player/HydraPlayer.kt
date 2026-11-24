package com.hydrahd.hydratv.ui.player

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.session.MediaSession
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.resolver.MediaSource


class HydraPlayer(context: Context) {

    private val player = ExoPlayer.Builder(context).build()

    private val mediaSession = MediaSession.Builder(context, player)
        .setId("HydraTV")
        .build()

    val exoPlayer get() = player

    var currentMedia: Media? = null
        private set

    var nextEpisode: Episode? = null
        private set

    var isReady by mutableStateOf(false)
        private set

    var onEpisodeEnded: (() -> Unit)? = null

    init {
        player.addListener(object : Player.Listener {

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    isReady = false
                    onEpisodeEnded?.invoke()
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val videoGroup = tracks.groups.firstOrNull {
                    it.type == C.TRACK_TYPE_VIDEO
                } ?: return

                var highestWidth = 0
                var highestHeight = 0

                for (i in 0 until videoGroup.length) {
                    val format = videoGroup.getTrackFormat(i)

                    if (format.width * format.height >
                        highestWidth * highestHeight
                    ) {
                        highestWidth = format.width
                        highestHeight = format.height
                    }
                }

                if (highestWidth > 0 && highestHeight > 0) {
                    Log.d(
                        "PLAYER_DEBUG",
                        "Highest video resolution: ${highestWidth}x${highestHeight}"
                    )

                    player.trackSelectionParameters =
                        player.trackSelectionParameters.buildUpon()
                            .setMinVideoSize(highestWidth, highestHeight)
                            .setMaxVideoSize(highestWidth, highestHeight)
                            .build()
                }
            }
        })
    }

    @OptIn(UnstableApi::class)
    fun play(
        source: MediaSource,
        media: Media,
        nextEpisode: Episode? = null
    ) {
        currentMedia = media
        this.nextEpisode = nextEpisode

        when (source.mimeType) {
            "application/vnd.apple.mpegurl" -> {
                val sourceUri = source.url.toUri()

                val headers = source.requestConfig.headers +
                        source.headers

                val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                    .setDefaultRequestProperties(headers)

                val dataSourceFactory = ResolvingDataSource.Factory(
                    httpDataSourceFactory,
                    object : ResolvingDataSource.Resolver {

                        override fun resolveDataSpec(
                            dataSpec: DataSpec
                        ): DataSpec {
                            val requestUri = dataSpec.uri

                            if (requestUri.authority != sourceUri.authority) {
                                return dataSpec
                            }

                            val existingParameters = requestUri.queryParameterNames
                            val parameters = source.requestConfig.queryParameters

                            if (parameters.isEmpty()) {
                                return dataSpec
                            }

                            val updatedUri = requestUri.buildUpon()
                                .apply {
                                    parameters.forEach { (name, value) ->
                                        if (name !in existingParameters) {
                                            appendQueryParameter(name, value)
                                        }
                                    }
                                }
                                .build()

                            if (updatedUri == requestUri) {
                                return dataSpec
                            }

                            Log.d(
                                "PLAYER_DEBUG",
                                "Applying request parameters to: ${requestUri.lastPathSegment}"
                            )

                            return dataSpec.withUri(updatedUri)
                        }
                    }
                )

                val mediaSource = HlsMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(source.url))

                player.setMediaSource(mediaSource)
            }

            else -> {
                player.setMediaItem(MediaItem.fromUri(source.url))
            }
        }

        player.prepare()
        player.pause()
        isReady = true
    }

    fun release() {
        mediaSession.release()
        player.release()
    }

    fun stop() {
        player.stop()
        player.clearMediaItems()

        currentMedia = null
        nextEpisode = null
        isReady = false
    }
}
