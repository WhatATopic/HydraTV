package com.hydrahd.hydratv.resolver

data class MediaSource(
    val url: String,
    val mimeType: String,
    val headers: Map<String, String> = emptyMap(),
    val requestConfig: MediaRequestConfig = MediaRequestConfig()
)

data class MediaRequestConfig(
    val headers: Map<String, String> = emptyMap(),
    val queryParameters: Map<String, String> = emptyMap()
)