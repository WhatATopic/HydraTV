package com.hydrahd.hydratv.data

import android.content.Context
import com.hydrahd.hydratv.api.HydraHdApi
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.HomeMediaRow
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Movie
import com.hydrahd.hydratv.model.Show
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class HydraRepository(
    context: Context
) {
    private val settingsStore = SettingsStore(context)
    private val watchHistoryStore = WatchHistoryStore(context)
    private val initializationMutex = Mutex()

    @Volatile
    private var initialized = false

    @Volatile
    private var currentBaseUrl = SettingsStore.DEFAULT_BASE_URL

    private val api = HydraHdApi(
        baseUrlProvider = { currentBaseUrl }
    )

    suspend fun initialize() {
        if (initialized) return

        initializationMutex.withLock {
            if (!initialized) {
                currentBaseUrl = settingsStore.getBaseUrl()
                initialized = true
            }
        }
    }

    fun getBaseUrl(): String = currentBaseUrl

    suspend fun setBaseUrl(url: String) {
        settingsStore.setBaseUrl(url)
        currentBaseUrl = settingsStore.getBaseUrl()
    }

    suspend fun getHomeRows(): List<HomeMediaRow> {
        initialize()
        val rows = api.getHomePage()
        val watchHistory = getWatchHistory()

        val progress = watchHistory.values
            .filter { !it.watched }
            .sortedByDescending { it.lastWatched }

        if (progress.isEmpty()) {
            return rows
        }

        val continueWatching = HomeMediaRow(
            title = "Continue Watching",
            media = progress
                .groupBy { it.url }
                .map { (_, media) ->
                    media.maxBy { it.lastWatched }
                }
        )

        return listOf(continueWatching) + rows
    }

    suspend fun search(query: String): List<Media> {
        return api.search(query)
    }

    suspend fun getEpisodes(media: Media): List<Episode> {
        val show = when (media) {
            is Show -> media

            is Episode -> Show(
                title = media.title,
                posterUrl = media.posterUrl,
                url = media.url,
                year = media.year,
                rating = media.rating
            )

            else -> return emptyList()
        }

        val watchHistory = getWatchHistory()

        return api.getEpisodes(show).map { episode ->
            applyWatchHistory(
                media = episode,
                watchHistory = watchHistory
            ) as Episode
        }
    }

    suspend fun getMediaWithHistory(media: Media): Media {
        val watchHistory = getWatchHistory()

        return applyWatchHistory(
            media = media,
            watchHistory = watchHistory
        )
    }


    suspend fun getWatchHistory(): Map<String, Media> {
        return watchHistoryStore
            .getAllProgress()
            .associateBy { it.mediaUrl }
    }

    fun applyWatchHistory(
        media: Media,
        watchHistory: Map<String, Media>
    ): Media {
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

    suspend fun refreshWatchHistory(
        episodes: List<Episode>
    ): Pair<List<Episode>, List<HomeMediaRow>> {
        val watchHistory = getWatchHistory()

        val updatedEpisodes = episodes.map { episode ->
            applyWatchHistory(
                media = episode,
                watchHistory = watchHistory
            ) as Episode
        }

        val homeRows = getHomeRows()

        return Pair(
            updatedEpisodes,
            homeRows
        )
    }

    suspend fun savePlaybackProgress(
        media: Media,
        position: Long,
        duration: Long,
        nextEpisode: Episode?
    ): Media? {
        if (position < 0 || duration <= 0) {
            return null
        }

        val progressPercent = position.toDouble() / duration

        val updatedMedia = when (media) {
            is Movie -> media.copy(
                positionMs = position,
                durationMs = duration,
                lastWatched = System.currentTimeMillis(),
                watched = progressPercent >= 0.95
            )

            is Episode -> media.copy(
                positionMs = position,
                durationMs = duration,
                lastWatched = System.currentTimeMillis(),
                watched = progressPercent >= 0.95
            )

            else -> return null
        }

        saveProgress(updatedMedia)

        if (media is Episode && progressPercent >= 0.95) {
            nextEpisode?.let {
                saveProgress(
                    it.copy(
                        positionMs = 0L,
                        durationMs = 0L,
                        lastWatched = System.currentTimeMillis(),
                        watched = false
                    )
                )
            }
        }

        return updatedMedia
    }

    suspend fun saveProgress(media: Media) {
        watchHistoryStore.saveProgress(media)
    }

    suspend fun clearWatchHistory() {
        watchHistoryStore.clearAllProgress()
    }

    suspend fun getAutoResume(): Boolean {
        return settingsStore.getAutoResume()
    }

    suspend fun setAutoResume(enabled: Boolean) {
        settingsStore.setAutoResume(enabled)
    }

    fun getMediaUrl(media: Media): String = api.getMediaUrl(media)
}
