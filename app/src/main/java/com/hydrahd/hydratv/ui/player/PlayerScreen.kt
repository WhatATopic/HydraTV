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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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

    val lifecycleOwner = LocalLifecycleOwner.current
    val window = (context as android.app.Activity).window

    DisposableEffect(lifecycleOwner, window) {
        var playbackStopped = false

        fun stopPlayback() {
            if (playbackStopped) return

            playbackStopped = true
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            playerViewModel.stopPlayback {
                onWatchHistoryUpdated()
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }

                Lifecycle.Event.ON_STOP -> {
                    stopPlayback()
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopPlayback()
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

    val autoResume = playerViewModel.autoResume

    val shouldShowResumePrompt =
        hasResumableProgress &&
                autoResume == false &&
                !resumePromptHandled &&
                hydraPlayer.isReady

    LaunchedEffect(media) {
        playerViewModel.refreshAutoResume()
    }

    LaunchedEffect(hydraPlayer.isReady) {
        if (!hydraPlayer.isReady) return@LaunchedEffect

        if (hasResumableProgress) {
            if (autoResume == true) {
                resumePromptHandled = true

                hydraPlayer.exoPlayer.seekTo(media.positionMs)
                hydraPlayer.exoPlayer.play()
            }
        } else {
            resumePromptHandled = true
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
                    android.util.Log.d(
                        "MEDIA_DISCOVERY",
                        "MEDIA SOURCE FOUND"
                    )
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
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                PlayerView(context).apply {
                    player = hydraPlayer.exoPlayer

                    isFocusable = true
                    isFocusableInTouchMode = true

                    setControllerVisibilityListener(
                        PlayerView.ControllerVisibilityListener { visibility ->
                            if (visibility != android.view.View.VISIBLE) {
                                post {
                                    requestFocus()
                                }
                            }
                        }
                    )
                    requestFocus()
                }
            }
        )
    }
}