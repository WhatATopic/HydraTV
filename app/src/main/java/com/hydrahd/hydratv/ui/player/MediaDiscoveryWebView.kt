package com.hydrahd.hydratv.ui.player

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.hydrahd.hydratv.resolver.DefaultMediaResolver
import com.hydrahd.hydratv.resolver.MediaRequest
import com.hydrahd.hydratv.resolver.MediaResolver
import com.hydrahd.hydratv.resolver.MediaSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean


@SuppressLint("ViewConstructor", "SetJavaScriptEnabled")
class MediaDiscoveryWebView(
    context: Context,
    onMediaSourceFound: (MediaSource) -> Unit
) : WebView(context) {



    private val mediaResolver = DefaultMediaResolver()

    private val mediaBridge = MediaDiscoveryBridge(
        mediaResolver,
        onMediaSourceFound
    )

    init {
        addJavascriptInterface(
            mediaBridge,
            "HydraMediaBridge"
        )

        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(
                this,
                """
                (function() {
                    if (window.__hydraMediaObserverInstalled) return;
                    window.__hydraMediaObserverInstalled = true;

                    console.log("Hydra media observer installed");

                    const originalOpen = XMLHttpRequest.prototype.open;
                    const originalSend = XMLHttpRequest.prototype.send;

                    XMLHttpRequest.prototype.open = function(method, url) {
                        this.__hydraUrl = new URL(
                            url,
                            window.location.href
                        ).href;

                        return originalOpen.apply(this, arguments);
                    };

                    XMLHttpRequest.prototype.send = function() {
                        this.addEventListener('load', function() {
                            try {
                                if (
                                    this.responseType !== '' &&
                                    this.responseType !== 'text'
                                ) return;

                                const body = this.responseText.trimStart();

                                if (
                                    body.startsWith('#EXTM3U') &&
                                    (
                                        body.includes('#EXTINF:') ||
                                        body.includes('#EXT-X-STREAM-INF:')
                                    )
                                ) {
                                    HydraMediaBridge.onPlaylistFound(
                                        this.responseURL || this.__hydraUrl,
                                        window.location.href
                                    );
                                }
                            } catch (e) {
                                console.error(
                                    'Hydra media observer:',
                                    e
                                );
                            }
                        });

                        return originalSend.apply(this, arguments);
                    };
                })();
                """.trimIndent(),
                setOf("*")
            )
        } else {
            Log.e(
                "MEDIA_DISCOVERY",
                "Document start scripts are not supported by this WebView"
            )
        }

        isFocusable = false
        isFocusableInTouchMode = false

        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false

        webViewClient = @SuppressLint("MissingOnRenderProcessGone")
        object : WebViewClient() {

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
                    Log.d(
                        "MEDIA_DISCOVERY",
                        "Playback click result: $result"
                    )
                }
            }
        }
    }

    fun loadMedia(url: String) {
        loadUrl(url)
    }

    fun shutdown() {
        mediaBridge.shutdown()

        stopLoading()
        removeJavascriptInterface("HydraMediaBridge")
        loadUrl("about:blank")
        destroy()
    }
}


private class MediaDiscoveryBridge(
    private val mediaResolver: MediaResolver,
    private val onMediaSourceFound: (MediaSource) -> Unit
) {
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main
    )

    @JavascriptInterface
    fun onPlaylistFound(url: String, pageUrl: String) {
        val sourceDelivered = AtomicBoolean(false)

        Log.d("MEDIA_DISCOVERY", "HLS CANDIDATE FOUND: $url")

        scope.launch {
            val request = MediaRequest(
                url = url,
                method = "GET",
                pageUrl = pageUrl
            )

            mediaResolver.resolve(request)
                .onSuccess { source ->
                    if (sourceDelivered.compareAndSet(false, true)) {
                        Log.d(
                            "MEDIA_DISCOVERY",
                            "HLS SOURCE RESOLVED: ${source.url}"
                        )
                        onMediaSourceFound(source)
                    }
                }
                .onFailure { error ->
                    Log.d(
                        "MEDIA_DISCOVERY",
                        "Candidate rejected: ${error.message}"
                    )
                }
        }
    }

    fun shutdown() {
        scope.cancel()
    }
}
