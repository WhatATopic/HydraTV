package com.hydrahd.hydratv.resolver

import android.webkit.WebResourceRequest

data class MediaRequest(
    val url: String,
    val method: String = "GET",
    val headers: Map<String, String> = emptyMap(),
    val pageUrl: String? = null
)

fun WebResourceRequest.toMediaRequest(pageUrl: String? = null): MediaRequest {
    return MediaRequest(
        url = url.toString(),
        method = method,
        headers = requestHeaders,
        pageUrl = pageUrl
    )
}
