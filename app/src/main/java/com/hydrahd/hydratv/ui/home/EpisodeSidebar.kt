package com.hydrahd.hydratv.ui.home

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.Show
import com.hydrahd.hydratv.ui.components.EpisodeCard

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun EpisodeSidebar(
    show: Show,
    episodes: List<Episode>,
    onEpisodeClick: (Episode) -> Unit,
    modifier: Modifier = Modifier,
    selectedEpisode: Episode?,
    selectedEpisodeFocusRequester: FocusRequester,
) {

    val listState = rememberLazyListState()

    val firstEpisodeFocusRequester = remember {
        FocusRequester()
    }

    val episodesBySeason = remember(episodes) {
        episodes.groupBy { it.season }
    }

    LaunchedEffect(Unit) {
        if (episodes.isEmpty()) {
            return@LaunchedEffect
        }

        if (selectedEpisode != null) {
            var itemIndex = 0

            for ((_, seasonEpisodes) in episodesBySeason) {
                itemIndex++

                val episodeIndex = seasonEpisodes.indexOfFirst {
                    it.season == selectedEpisode.season &&
                            it.episode == selectedEpisode.episode
                }

                if (episodeIndex != -1) {
                    itemIndex += episodeIndex

                    listState.scrollToItem(itemIndex)
                    selectedEpisodeFocusRequester.requestFocus()

                    return@LaunchedEffect
                }

                itemIndex += seasonEpisodes.size
            }
        } else {
            listState.scrollToItem(1)
            firstEpisodeFocusRequester.requestFocus()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(500.dp)
            .focusGroup()
            .onPreviewKeyEvent { event ->
                event.type == KeyEventType.KeyDown &&
                        event.key == Key.DirectionLeft
            },
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.95f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                text = show.title,
                fontSize = 32.sp,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.8f),
                        offset = Offset(3f, 3f),
                        blurRadius = 6f
                    )
                )
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                episodesBySeason
                    .forEach { (season, seasonEpisodes) ->

                        item {
                            Text(
                                text = "Season $season",
                                modifier = Modifier.padding(
                                    top = 12.dp,
                                    bottom = 4.dp
                                ),
                                fontSize = 25.sp
                            )
                        }

                        items(
                            items = seasonEpisodes,
                            key = { episode ->
                                "${episode.season}-${episode.episode}"
                            }
                        ) { episode ->

                            EpisodeCard(
                                episode = episode,
                                onClick = {
                                    onEpisodeClick(episode)
                                },
                                modifier = when (episode) {
                                    selectedEpisode -> {
                                        Modifier.focusRequester(
                                            selectedEpisodeFocusRequester
                                        )
                                    }

                                    episodes.first() -> {
                                        Modifier.focusRequester(
                                            firstEpisodeFocusRequester
                                        )
                                    }

                                    else -> {
                                        Modifier
                                    }
                                }
                            )
                        }
                    }
            }
        }
    }
}