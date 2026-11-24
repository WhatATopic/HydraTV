package com.hydrahd.hydratv.api

import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.HomeMediaRow
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Show
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class HydraHdApi(
    private val baseUrlProvider: () -> String
) {
    private val client = OkHttpClient()
    private val parser = HydraHdParser()

    private fun baseUrl(): String {
        return baseUrlProvider().trimEnd('/')
    }

    suspend fun search(query: String): List<Media> =
        withContext(Dispatchers.IO) {

            val url =
                baseUrl() + "/index.php?menu=search&query=${query.replace(" ", "+")}"

            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:154.0) Gecko/20100101 Firefox/154.0"
                )
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}")
                }

                val html = response.body.string()

                parser.parseMediaCards(html)
            }
        }

    suspend fun getHomePage(): List<HomeMediaRow> =
        withContext(Dispatchers.IO) {

            val request = Request.Builder()
                .url(baseUrl())
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv=154.0) Gecko/20100101 Firefox/154.0"
                )
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}")
                }

                val html = response.body.string()

                parser.parseHomePage(html)
            }
        }

    suspend fun getShowPage(show: Show): String =
        withContext(Dispatchers.IO) {

            val url = absoluteUrl(show.url)

            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv=154) Gecko/20100101 Firefox/154.0"
                )
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}")
                }

                response.body.string()
            }
        }

    suspend fun getEpisodes(show: Show): List<Episode> {
        val html = getShowPage(show)
        return parser.parseEpisodes(html, show)
    }

    fun absoluteUrl(path: String): String {
        return if (path.startsWith("http")) {
            path
        } else {
            "${baseUrl()}$path"
        }
    }

    fun getMediaUrl(media: Media): String {
        return absoluteUrl(media.mediaUrl)
    }
}