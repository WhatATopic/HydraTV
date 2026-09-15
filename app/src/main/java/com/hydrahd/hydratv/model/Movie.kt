package com.hydrahd.hydratv.model

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    override val title: String,
    override val posterUrl: String,
    override val url: String,
    override val year: Int?,
    override val rating: Double?,
    override val positionMs: Long = 0L,
    override val durationMs: Long = 0L,
    override val lastWatched: Long = 0L,
    override val watched: Boolean = false
) : Media()