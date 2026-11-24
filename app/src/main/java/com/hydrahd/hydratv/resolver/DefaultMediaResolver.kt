package com.hydrahd.hydratv.resolver


import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class DefaultMediaResolver : MediaResolver {

    override suspend fun resolve(request: MediaRequest): Result<MediaSource> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(request.method.equals("GET", ignoreCase = true)) {
                    "Only GET requests are currently supported"
                }

                val contextHeaders = buildContextHeaders(request.pageUrl)
                val connection = URL(request.url)
                    .openConnection() as HttpURLConnection

                try {
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000
                    connection.instanceFollowRedirects = true
                    connection.useCaches = false

                    request.headers.forEach { (name, value) ->
                        connection.setRequestProperty(name, value)
                    }

                    // Add Referer and Origin if they weren't already supplied.
                    contextHeaders.forEach { (name, value) ->
                        if (request.headers.keys.none {
                                it.equals(name, ignoreCase = true)
                            }
                        ) {
                            connection.setRequestProperty(name, value)
                        }
                    }

                    // Avoid compressed playlist responses.
                    connection.setRequestProperty("Accept-Encoding", "identity")

                    val responseCode = connection.responseCode

                    if (responseCode !in 200..299) {
                        throw IOException("HTTP error: $responseCode")
                    }

                    val responseBody = connection.inputStream.use {
                        readResponse(it, 64 * 1024)
                    }

                    if (!isHlsPlaylist(responseBody)) {
                        throw IllegalArgumentException(
                            "Response is not a supported HLS playlist"
                        )
                    }

                    val resolvedUrl = connection.url.toString()
                    val token = resolvedUrl.toUri()
                        .getQueryParameter("token")

                    MediaSource(
                        url = resolvedUrl,
                        mimeType = "application/vnd.apple.mpegurl",
                        headers = request.headers,
                        requestConfig = MediaRequestConfig(
                            headers = contextHeaders,
                            queryParameters = token?.let {
                                mapOf("token" to it)
                            } ?: emptyMap()
                        )
                    )
                } finally {
                    connection.disconnect()
                }
            }
        }

    private fun buildContextHeaders(pageUrl: String?): Map<String, String> {
        if (pageUrl.isNullOrBlank()) return emptyMap()

        val headers = mutableMapOf(
            "Referer" to pageUrl
        )

        val origin = runCatching {
            val url = URL(pageUrl)
            buildString {
                append(url.protocol)
                append("://")
                append(url.host)

                if (url.port != -1) {
                    append(":")
                    append(url.port)
                }
            }
        }.getOrNull()

        if (origin != null) {
            headers["Origin"] = origin
        }

        return headers
    }

    private fun isHlsPlaylist(body: String): Boolean {
        val playlist = body.trimStart('\uFEFF', ' ', '\n', '\r', '\t')

        return playlist.startsWith("#EXTM3U") &&
                (
                        playlist.contains("#EXTINF:") ||
                                playlist.contains("#EXT-X-STREAM-INF:")
                        )
    }

    private fun readResponse(
        input: java.io.InputStream,
        maxBytes: Int
    ): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(4096)

        while (output.size() < maxBytes) {
            val bytesToRead = minOf(
                buffer.size,
                maxBytes - output.size()
            )

            val count = input.read(buffer, 0, bytesToRead)

            if (count == -1) break

            output.write(buffer, 0, count)
        }

        return output.toString(Charsets.UTF_8.name())
    }
}