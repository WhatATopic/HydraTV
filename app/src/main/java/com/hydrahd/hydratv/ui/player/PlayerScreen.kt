package com.hydrahd.hydratv.ui.player

import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.tv.material3.ExperimentalTvMaterial3Api
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.Media

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PlayerScreen(
    media: Media,
    nextEpisode: Episode?,
    onNextEpisode: () -> Unit,
    playerViewModel: PlayerViewModel,
    onWatchHistoryUpdated: () -> Unit,
) {

    val context = LocalContext.current

    DisposableEffect(Unit) {
        val window = (context as android.app.Activity).window

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val hydraPlayer = playerViewModel.player

    var mediaSourceFound by remember(media) {
        mutableStateOf(false)
    }

    var resumePromptHandled by remember {
        mutableStateOf(false)
    }

    val hasResumableProgress =
        playerViewModel.hasResumableProgress(media)

    val shouldShowResumePrompt =
        hasResumableProgress && !resumePromptHandled && hydraPlayer.isReady

    LaunchedEffect(hydraPlayer.isReady) {
        if (!hydraPlayer.isReady) return@LaunchedEffect

        if (!hasResumableProgress) {
            hydraPlayer.exoPlayer.play()
        }
    }

    DisposableEffect(Unit) {
        hydraPlayer.onEpisodeEnded = {
            playerViewModel.handleEpisodeEnded {
                onWatchHistoryUpdated()
                onNextEpisode()
            }
        }

        onDispose {
            hydraPlayer.onEpisodeEnded = null
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        if (!mediaSourceFound) {
            MediaDiscoveryView(
                url = playerViewModel.getMediaUrl(media),
                onMediaSourceFound = { source ->
                    mediaSourceFound = true

                    hydraPlayer.play(
                        source = source,
                        media = media,
                        nextEpisode = nextEpisode
                    )
                }
            )
        }

        if (shouldShowResumePrompt) {
            ResumeDialog(
                media = media,
                onResume = {
                    resumePromptHandled = true

                    hydraPlayer.exoPlayer.seekTo(
                        media.positionMs
                    )

                    hydraPlayer.exoPlayer.play()
                },
                onStartOver = {
                    resumePromptHandled = true
                    hydraPlayer.exoPlayer.play()
                }
            )
        }

        //Media player
        AndroidView(
            modifier = Modifier
                .fillMaxSize(),
            factory = { context ->

                PlayerView(context).apply {

                    player = hydraPlayer.exoPlayer

                }
            }
        )
        DisposableEffect(Unit) {
            onDispose {
                playerViewModel.stopPlayback {
                    onWatchHistoryUpdated()
                }
            }
        }
    }
}