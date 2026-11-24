package com.hydrahd.hydratv.ui.home

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hydrahd.hydratv.HydraApplication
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

    private val repository =
        (application as HydraApplication).repository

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

    var isPlaying by mutableStateOf(false)

    var hasSearched by mutableStateOf(false)
        private set

    var baseUrl by mutableStateOf("")
        private set

    var autoResume by mutableStateOf(false)
        private set

    var settingsLoading by mutableStateOf(false)
        private set

    init {
        loadHomePage()
    }

    fun loadHomePage() {
        loading = true
        viewModelScope.launch {
            try {
                homeRows = withContext(Dispatchers.IO) {
                    repository.getHomeRows()
                }
            } catch (e: Exception) {
                Log.e(
                    "HYDRA_TEST",
                    "HOME PAGE FAILED: ${e.message}",
                    e
                )
            } finally {
                loading = false
            }
        }
    }

    fun loadSettings() {
        viewModelScope.launch {
            settingsLoading = true

            try {
                baseUrl = repository.getBaseUrl()
                autoResume = repository.getAutoResume()
            } catch (e: Exception) {
                Log.e("HYDRA_TEST", "SETTINGS LOAD FAILED", e)
            } finally {
                settingsLoading = false
            }
        }
    }

    fun saveBaseUrl(url: String) {
        viewModelScope.launch {
            try {
                val newBaseUrl = url.trim().trimEnd('/')

                if (newBaseUrl == repository.getBaseUrl()) {
                    return@launch
                }

                repository.setBaseUrl(newBaseUrl)
                baseUrl = repository.getBaseUrl()

                hasSearched = false
                media = emptyList()

                loadHomePage()

            } catch (e: Exception) {
                Log.e("HYDRA_TEST", "SETTINGS SAVE FAILED", e)
            }
        }
    }

    fun selectMedia(item: Media) {
        isPlaying = false
        selectedEpisode = null
        episodes = emptyList()

        viewModelScope.launch {
            try {
                val mediaWithHistory = withContext(Dispatchers.IO) {
                    repository.getMediaWithHistory(item)
                }

                selectedMedia = mediaWithHistory

                when (mediaWithHistory) {
                    is Show -> {
                        loadEpisodes(mediaWithHistory)
                    }

                    is Movie -> {
                        isPlaying = true
                    }

                    is Episode -> {
                        loadEpisodes(mediaWithHistory) {
                            selectEpisode(mediaWithHistory)
                        }
                    }
                }

            } catch (e: Exception) {
                Log.e(
                    "HYDRA_TEST",
                    "MEDIA SELECTION FAILED: ${e.message}",
                    e
                )
            }
        }
    }


    private fun loadEpisodes(
        media: Media,
        onLoaded: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                episodes = withContext(Dispatchers.IO) {
                    repository.getEpisodes(media)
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
                media = withContext(Dispatchers.IO) {
                    repository.search(query)
                }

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

    fun refreshWatchHistory() {
        viewModelScope.launch {
            try {
                val (updatedEpisodes, updatedHomeRows) =
                    withContext(Dispatchers.IO) {
                        repository.refreshWatchHistory(episodes)
                    }

                episodes = updatedEpisodes
                homeRows = updatedHomeRows

            } catch (e: Exception) {
                Log.e(
                    "HYDRA_TEST",
                    "WATCH HISTORY REFRESH FAILED: ${e.message}",
                    e
                )
            }
        }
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
        isPlaying = true
    }

    fun closeEpisodeSidebar() {
        episodes = emptyList()
        selectedEpisode = null
        isPlaying = false
    }

    fun clearSearch() {
        hasSearched = false
        media = emptyList()
    }

    fun saveAutoResume(enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.setAutoResume(enabled)
                autoResume = enabled
            } catch (e: Exception) {
                Log.e("HYDRA_TEST", "AUTO RESUME SAVE FAILED", e)
            }
        }
    }
    fun clearWatchHistory() {
        viewModelScope.launch {
            try {
                repository.clearWatchHistory()

                episodes = episodes.map { episode ->
                    episode.copy(
                        positionMs = 0L,
                        durationMs = 0L,
                        lastWatched = 0L,
                        watched = false
                    )
                }

                homeRows = withContext(Dispatchers.IO) {
                    repository.getHomeRows()
                }
            } catch (e: Exception) {
                Log.e("HYDRA_TEST", "CLEAR WATCH HISTORY FAILED", e)
            }
        }
    }
}