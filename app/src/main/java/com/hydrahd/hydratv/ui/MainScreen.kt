package com.hydrahd.hydratv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hydrahd.hydratv.ui.home.HomeScreen
import com.hydrahd.hydratv.ui.home.HomeViewModel
import com.hydrahd.hydratv.ui.player.PlayerScreen

@Composable
fun MainScreen(
    viewModel: HomeViewModel = viewModel()
) {
    if (viewModel.playbackUrl != null) {

        BackHandler {
            viewModel.clearEpisode()
        }

        val playingMedia =
            viewModel.selectedEpisode ?: viewModel.selectedMedia

        playingMedia?.let { media ->
            PlayerScreen(
                media = media,
                viewModel.episodes,
                onNextEpisode = {
                    viewModel.playNextEpisode()
                },
                onPreviousEpisode = {
                    viewModel.playPreviousEpisode()
                },
                hasNextEpisode = viewModel.hasNextEpisode(),
                hasPreviousEpisode = viewModel.hasPreviousEpisode()
            )
        }

    } else {
        HomeScreen(
            viewModel = viewModel
        )
    }
}