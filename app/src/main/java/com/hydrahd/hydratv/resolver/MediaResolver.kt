package com.hydrahd.hydratv.resolver

interface MediaResolver {

    suspend fun resolve(
        request: MediaRequest
    ): Result<MediaSource>

    fun detectMediaType(
        url: String,
        contentType: String?
    ): MediaType?
}