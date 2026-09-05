package com.hydrahd.hydratv.resolver

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MediaRequestObserver(
    private val mediaResolver: MediaResolver,
    private val onMediaSourceFound: (MediaSource) -> Unit
) : RequestObserver {

    private val scope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onRequest(request: MediaRequest) {

        scope.launch {

            val result = mediaResolver.resolve(request)

            result.onSuccess { source ->

                withContext(Dispatchers.Main) {
                    onMediaSourceFound(source)
                }
            }
        }
    }

    fun shutdown() {
        scope.cancel()
    }
}