package com.hydrahd.hydratv.api

import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.HomeMediaRow
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Show

interface StreamingApi {

    suspend fun getHomePage(): List<HomeMediaRow>

    suspend fun search(query: String): List<Media>

    suspend fun getEpisodes(show: Show): List<Episode>

    fun getMediaUrl(media: Media): String
}