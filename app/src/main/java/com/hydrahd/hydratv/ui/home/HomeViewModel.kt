package com.hydrahd.hydratv.ui.home

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hydrahd.hydratv.api.HydraHdApi
import com.hydrahd.hydratv.data.WatchHistoryStore
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.HomeMediaRow
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Movie
import com.hydrahd.hydratv.model.Show
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val api = HydraHdApi()

    private val watchHistoryStore = WatchHistoryStore(application)

    var homeRows by mutableStateOf<List<HomeMediaRow>>(emptyList())
        private set

    var media by mutableStateOf<List<Media>>(emptyList())
        private set

    var episodes by mutableStateOf<List<Episode>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var selectedMedia by mutableStateOf<Media?>(null)
        private set

    var selectedEpisode by mutableStateOf<Episode?>(null)
        private set

    var playbackUrl by mutableStateOf<String?>(null)
        private set

    var hasSearched by mutableStateOf(false)
        private set

    private var watchHistory: Map<String, Media> = emptyMap()

    init {
        loadHomePage()
    }

    fun loadHomePage() {
        viewModelScope.launch {
            try {
                val rows = withContext(Dispatchers.IO) {
                    api.getHomePage()
                }

                watchHistory = withContext(Dispatchers.IO) {
                    watchHistoryStore
                        .getAllProgress()
                        .associateBy { it.mediaUrl }
                }

                homeRows = getContinueWatchingRow()?.let {
                    listOf(it) + rows
                } ?: rows

            } catch (e: Exception) {
                Log.e(
                    "HYDRA_TEST",
                    "HOME PAGE FAILED: ${e.message}",
                    e
                )
            }
        }
    }

    fun selectMedia(item: Media) {
        playbackUrl = null
        selectedEpisode = null
        episodes = emptyList()

        val mediaWithHistory = applyWatchHistory(item)
        selectedMedia = mediaWithHistory

        when (mediaWithHistory) {
            is Show -> {
                loadEpisodes(mediaWithHistory)
            }

            is Movie -> {
                playbackUrl = api.getMediaUrl(mediaWithHistory)
            }

            is Episode -> {
                loadEpisodes(mediaWithHistory) {
                    selectEpisode(mediaWithHistory)
                }
            }
        }
    }

    private fun loadEpisodes(
        media: Media,
        onLoaded: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val show = when (media) {
                    is Show -> media
                    is Episode -> Show(
                        title = media.title,
                        posterUrl = media.posterUrl,
                        url = media.url,
                        year = media.year,
                        rating = media.rating
                    )
                    else -> return@launch
                }

                episodes = withContext(Dispatchers.IO) {
                    api.getEpisodes(show)
                }.map { episode ->
                    applyWatchHistory(episode) as Episode
                }

                onLoaded()

            } catch (e: Exception) {
                Log.e(
                    "HYDRA_TEST",
                    "EPISODE LIST FAILED: ${e.message}",
                    e
                )
            }
        }
    }

    fun search(query: String) {
        loading = true
        hasSearched = true

        viewModelScope.launch {
            try {
                val results = withContext(Dispatchers.IO) {
                    api.search(query)
                }

                media = results
            } catch (e: Exception) {
                Log.e(
                    "HYDRA_TEST",
                    "SEARCH FAILED: ${e.message}",
                    e
                )
            } finally {
                loading = false
            }
        }
    }

    private fun applyWatchHistory(media: Media): Media {
        if (media is Show) {
            return media
        }

        val saved = watchHistory[media.mediaUrl] ?: return media

        return when (media) {
            is Movie -> media.copy(
                positionMs = saved.positionMs,
                durationMs = saved.durationMs,
                lastWatched = saved.lastWatched,
                watched = saved.watched
            )

            is Episode -> media.copy(
                positionMs = saved.positionMs,
                durationMs = saved.durationMs,
                lastWatched = saved.lastWatched,
                watched = saved.watched
            )
        }
    }

    fun refreshWatchHistory() {
        viewModelScope.launch {
            watchHistory = withContext(Dispatchers.IO) {
                watchHistoryStore
                    .getAllProgress()
                    .associateBy { it.mediaUrl }
            }

            episodes = episodes.map { episode ->
                applyWatchHistory(episode) as Episode
            }

            val continueWatching = getContinueWatchingRow()

            homeRows = homeRows
                .filter { it.title != "Continue Watching" }
                .let { rows ->
                    if (continueWatching != null) {
                        listOf(continueWatching) + rows
                    } else {
                        rows
                    }
                }
        }
    }

    private fun getContinueWatchingRow(): HomeMediaRow? {
        val progress = watchHistory.values
            .filter { !it.watched }
            .sortedByDescending { it.lastWatched }

        if (progress.isEmpty()) {
            return null
        }

        return HomeMediaRow(
            title = "Continue Watching",
            media = progress
                .groupBy { it.url }
                .map { (_, media) ->
                    media.maxBy { it.lastWatched }
                }
        )
    }

    fun getNextEpisode(): Episode? {
        val index = currentEpisodeIndex()

        if (index == -1 || index >= episodes.lastIndex) {
            return null
        }

        return episodes[index + 1]
    }

    fun playNextEpisode(): Boolean {
        val index = currentEpisodeIndex()

        if (index == -1 || index >= episodes.lastIndex) {
            return false
        }

        selectEpisode(episodes[index + 1])
        return true
    }

    private fun currentEpisodeIndex(): Int {
        val current = selectedEpisode ?: return -1

        return episodes.indexOfFirst {
            it.season == current.season &&
                    it.episode == current.episode
        }
    }

    fun selectEpisode(episode: Episode) {
        selectedEpisode = episode
        playbackUrl = api.getMediaUrl(episode)
    }

    fun clearEpisode() {
        playbackUrl = null
    }

    fun closeEpisodeSidebar() {
        episodes = emptyList()
        selectedEpisode = null
        playbackUrl = null
    }

    fun clearSearch() {
        hasSearched = false
        media = emptyList()
    }
}
