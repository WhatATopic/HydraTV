package com.hydrahd.hydratv.ui.player

import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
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

    var mediaWebView: MediaDiscoveryWebView? = null

    var mediaSourceFound by remember(media) {
        mutableStateOf(false)
    }

    var resumePromptHandled by remember {
        mutableStateOf(false)
    }

    val hasResumableProgress =
        media.positionMs > 0L &&
                media.progressPercent < 99.0

    val shouldShowResumePrompt =
        hasResumableProgress && !resumePromptHandled && hydraPlayer.isReady

    LaunchedEffect(hydraPlayer.isReady) {
        if (!hydraPlayer.isReady) return@LaunchedEffect

        if (!hasResumableProgress) {
            hydraPlayer.exoPlayer.play()
        }
    }

    DisposableEffect(hydraPlayer, onNextEpisode) {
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
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->

                    MediaDiscoveryWebView(
                        context = context,
                        onMediaSourceFound = { source ->
                            mediaSourceFound = true
                            hydraPlayer.play(
                                source = source,
                                media = media,
                                nextEpisode = nextEpisode
                            )
                        }
                    ).apply {
                        mediaWebView = this
                        loadMedia(media)
                    }
                }
            )
            DisposableEffect(media) {
                onDispose {
                    mediaWebView?.shutdown()
                }
            }
        }

        if (shouldShowResumePrompt) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = {
                    resumePromptHandled = true
                    hydraPlayer.exoPlayer.play()
                }
            ) {
                Surface(
                    modifier = Modifier.width(600.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp)
                    ) {

                        Text(
                            text = "Continue ${media.title}",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontSize = 25.sp,
                        )

                        Text(
                            text = "from ${
                                formatTime(media.positionMs)
                            }?",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontSize = 25.sp
                        )

                        Spacer(
                            modifier = Modifier.height(32.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = {
                                    resumePromptHandled = true

                                    hydraPlayer.exoPlayer.seekTo(
                                        media.positionMs
                                    )

                                    hydraPlayer.exoPlayer.play()
                                },
                                modifier = Modifier.width(140.dp)
                            ) {
                                Text(
                                    text = "Yes",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 20.sp
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(16.dp)
                            )

                            Button(
                                onClick = {
                                    resumePromptHandled = true
                                    hydraPlayer.exoPlayer.play()
                                },
                                modifier = Modifier.width(140.dp)
                            ) {
                                Text(
                                    text = "No",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }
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
fun formatTime(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}