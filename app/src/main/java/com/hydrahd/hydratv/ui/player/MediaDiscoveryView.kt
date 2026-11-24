package com.hydrahd.hydratv.ui.player

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.hydrahd.hydratv.resolver.MediaSource

@Composable
fun MediaDiscoveryView(
    url: String,
    onMediaSourceFound: (MediaSource) -> Unit
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            MediaDiscoveryWebView(
                context = context,
                onMediaSourceFound = onMediaSourceFound
            ).apply {
                loadMedia(url)
            }
        },
        onRelease = { webView ->
            android.util.Log.d(
                "MEDIA_DISCOVERY",
                "WEBVIEW SHUTTING DOWN"
            )
            webView.shutdown()
        }
    )
}