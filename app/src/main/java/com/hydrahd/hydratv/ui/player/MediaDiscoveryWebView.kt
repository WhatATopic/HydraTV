package com.hydrahd.hydratv.ui.player

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.hydrahd.hydratv.api.HydraHdApi
import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.resolver.DefaultMediaResolver
import com.hydrahd.hydratv.resolver.MediaRequestObserver
import com.hydrahd.hydratv.resolver.MediaSource
import com.hydrahd.hydratv.resolver.toMediaRequest

@SuppressLint("ViewConstructor")
class MediaDiscoveryWebView(
    context: Context,
    onMediaSourceFound: (MediaSource) -> Unit
) : WebView(context) {

    private val api = HydraHdApi()

    private val mediaResolver =
        DefaultMediaResolver()

    private val requestObserver =
        MediaRequestObserver(
            mediaResolver,
            onMediaSourceFound
        )

    init {

        isFocusable = false
        isFocusableInTouchMode = false

        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false

        webViewClient = object : WebViewClient() {

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {

                if (request != null) {
                    requestObserver.onRequest(
                        request.toMediaRequest()
                    )
                }

                return super.shouldInterceptRequest(
                    view,
                    request
                )
            }

            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                super.onPageFinished(view, url)

                view?.evaluateJavascript(
                    """
            (function() {
                const movieButton = document.querySelector('.ajaxlink_mov0');
                const tvButton = document.querySelector('.ajaxlink_tv0');

                if (movieButton) {
                    movieButton.click();
                    return "movie";
                }

                if (tvButton) {
                    tvButton.click();
                    return "tv";
                }

                return "none";
            })();
            """.trimIndent()
                ) { result ->
                    android.util.Log.d(
                        "MEDIA_DISCOVERY",
                        "Playback click result: $result"
                    )
                }
            }
        }
    }

    fun loadMedia(media: Media) {
        loadUrl(api.getMediaUrl(media))
    }

    fun shutdown() {
        requestObserver.shutdown()
        stopLoading()
        loadUrl("about:blank")
        destroy()
    }
}