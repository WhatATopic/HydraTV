package com.hydrahd.hydratv.resolver

class DefaultMediaResolver : MediaResolver {

    override suspend fun resolve(
        request: MediaRequest
    ): Result<MediaSource> {

        val mediaType = detectMediaType(
            request.url,
            request.contentType
        )

        if (mediaType == null) {
            return Result.failure(
                IllegalArgumentException("Unsupported media: ${request.url}")
            )
        }

        return Result.success(
            MediaSource(
                url = request.url,
                mimeType = when (mediaType) {
                    MediaType.HLS -> "application/vnd.apple.mpegurl"
                    MediaType.DASH -> "application/dash+xml"
                    MediaType.MP4 -> "video/mp4"
                },
                headers = request.headers
            )
        )
    }

    override fun detectMediaType(
        url: String,
        contentType: String?
    ): MediaType? {

        val lowerUrl = url.lowercase()
        val lowerContentType = contentType?.lowercase()

        return when {
            lowerUrl.contains(".m3u8") ||
                    lowerContentType?.contains("application/vnd.apple.mpegurl") == true ||
                    lowerContentType?.contains("application/x-mpegurl") == true ->
                MediaType.HLS

            lowerUrl.contains(".mpd") ||
                    lowerContentType?.contains("application/dash+xml") == true ->
                MediaType.DASH

            lowerUrl.contains(".mp4") ||
                    lowerContentType?.contains("video/mp4") == true ->
                MediaType.MP4

            else -> null
        }
    }
}