package com.hydrahd.hydratv.ui.home

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydrahd.hydratv.api.HydraHdApi
import com.hydrahd.hydratv.data.WatchProgressStore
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

    private val watchProgressStore = WatchProgressStore(application)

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

    init {
        loadHomePage()
    }

    fun loadHomePage() {
        viewModelScope.launch {
            try {
                val rows = withContext(Dispatchers.IO) {
                    api.getHomePage()
                }

                val progress = withContext(Dispatchers.IO) {
                    watchProgressStore.getAllProgress()
                        .sortedByDescending { it.lastWatched }
                }

                homeRows = if (progress.isNotEmpty()) {
                    listOf(
                        HomeMediaRow(
                            title = "Continue Watching",
                            media = progress
                                .groupBy { it.url }
                                .map { (_, media) ->
                                    media.maxBy { it.lastWatched }
                                }
                        )
                    ) + rows
                } else {
                    rows
                }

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
        selectedMedia = item
        playbackUrl = null
        selectedEpisode = null
        episodes = emptyList()

        when (item) {
            is Show -> {
                loadEpisodes(item)
            }

            is Movie -> {
                playbackUrl = api.getMediaUrl(item)
            }

            is Episode -> {
                loadEpisodes(item)
                selectEpisode(item)
            }
        }
    }

    private fun loadEpisodes(show: Show) {
        viewModelScope.launch {
            try {
                val newEpisodes = withContext(Dispatchers.IO) {
                    api.getEpisodes(show)
                }

                episodes = newEpisodes
            } catch (e: Exception) {
            }
        }
    }

    private fun loadEpisodes(episode: Episode) {
        viewModelScope.launch {
            try {
                val show = Show(
                    title = episode.title,
                    posterUrl = episode.posterUrl,
                    url = episode.url,
                    year = episode.year,
                    rating = episode.rating
                )

                episodes = withContext(Dispatchers.IO) {
                    api.getEpisodes(show)
                }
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

    fun hasNextEpisode(): Boolean {
        val current = selectedEpisode ?: return false

        val index = episodes.indexOfFirst {
            it.season == current.season &&
                    it.episode == current.episode
        }

        return index >= 0 && index < episodes.lastIndex
    }

    fun hasPreviousEpisode(): Boolean {
        val current = selectedEpisode ?: return false

        val index = episodes.indexOfFirst {
            it.season == current.season &&
                    it.episode == current.episode
        }

        return index > 0
    }

    fun playNextEpisode(): Boolean {
        val current = selectedEpisode ?: return false

        val index = episodes.indexOfFirst {
            it.season == current.season &&
                    it.episode == current.episode
        }

        if (index == -1 || index >= episodes.lastIndex) {
            return false
        }

        selectEpisode(episodes[index + 1])
        return true
    }

    fun playPreviousEpisode(): Boolean {
        val current = selectedEpisode ?: return false

        val index = episodes.indexOfFirst {
            it.season == current.season &&
                    it.episode == current.episode
        }

        if (index <= 0) {
            return false
        }

        selectEpisode(episodes[index - 1])
        return true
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
