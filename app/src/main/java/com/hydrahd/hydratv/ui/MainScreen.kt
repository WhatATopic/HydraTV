package com.hydrahd.hydratv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hydrahd.hydratv.ui.home.HomeScreen
import com.hydrahd.hydratv.ui.home.HomeViewModel
import com.hydrahd.hydratv.ui.player.PlayerScreen
import com.hydrahd.hydratv.ui.player.PlayerViewModel

@Composable
fun MainScreen(
    viewModel: HomeViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel()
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
                nextEpisode = viewModel.getNextEpisode(),
                onNextEpisode = {
                    viewModel.playNextEpisode()
                },
                playerViewModel = playerViewModel,
                onWatchHistoryUpdated = {
                    viewModel.refreshWatchHistory()
                }
            )
        }

    } else {
        HomeScreen(
            viewModel = viewModel
        )
    }
}