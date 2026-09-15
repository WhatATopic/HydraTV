package com.hydrahd.hydratv.model

import kotlinx.serialization.Serializable

@Serializable
sealed class Media {
    abstract val title: String
    abstract val posterUrl: String
    abstract val url: String
    abstract val year: Int?
    abstract val rating: Double?
    abstract val positionMs: Long
    abstract val durationMs: Long
    abstract val lastWatched: Long
    abstract val watched: Boolean

    val mediaUrl: String
        get() = when (this) {
            is Episode -> episodeUrl
            else -> url
        }
    val progressPercent: Double
        get() {
            if (durationMs <= 0L) return 0.0
            return (positionMs.toDouble() / durationMs.toDouble()) * 100.0
        }
}