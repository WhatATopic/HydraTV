package com.hydrahd.hydratv.model

import kotlinx.serialization.Serializable

@Serializable
data class Episode(
    val season: Int,
    val episode: Int,
    val episodeName: String = "",
    val episodeUrl: String = "",
    override val title: String,
    override val url: String,
    override val posterUrl: String,
    override val year: Int? = null,
    override val rating: Double? = null,
    override val positionMs: Long = 0L,
    override val durationMs: Long = 0L,
    override val lastWatched: Long = 0L,
    override val watched: Boolean = false
) : Media()