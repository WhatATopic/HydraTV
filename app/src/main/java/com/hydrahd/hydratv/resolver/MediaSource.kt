package com.hydrahd.hydratv.resolver

data class MediaSource(
    val url: String,
    val mimeType: String? = null,
    val headers: Map<String, String> = emptyMap()
)