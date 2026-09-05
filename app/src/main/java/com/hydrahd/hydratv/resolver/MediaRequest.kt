package com.hydrahd.hydratv.resolver

import android.webkit.WebResourceRequest

data class MediaRequest(
    val url: String,
    val method: String,
    val contentType: String? = null,
    val headers: Map<String, String> = emptyMap()
)
fun WebResourceRequest.toMediaRequest(): MediaRequest {
    return MediaRequest(
        url = url.toString(),
        method = method,
        headers = requestHeaders
    )
}