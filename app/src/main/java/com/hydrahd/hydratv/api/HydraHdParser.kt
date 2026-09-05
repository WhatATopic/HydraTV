package com.hydrahd.hydratv.api

import com.hydrahd.hydratv.model.Episode
import com.hydrahd.hydratv.model.HomeMediaRow
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.model.Movie
import com.hydrahd.hydratv.model.Show
import org.jsoup.Jsoup

class HydraHdParser {

    fun parseMediaCards(html: String): List<Media> {
        val document = Jsoup.parse(html)

        return document.select(
            "figure.figured, .swiper-slide.swiper-slide-featured"
        ).mapNotNull { card ->
            parseMediaCard(card)
        }
    }

    private fun parseMediaCard(
        card: org.jsoup.nodes.Element
    ): Media? {

        val link = card.selectFirst("a.hthis")
            ?: return null

        val image = card.selectFirst("img[data-src]")
            ?: return null

        val title = card.selectFirst(".title.detz")
            ?: return null

        val url = link.attr("href")
            .takeIf { it.isNotBlank() }
            ?: return null

        val rating = card
            .selectFirst("span:has(i.fa-star)")
            ?.text()
            ?.trim()
            ?.removePrefix("★")
            ?.toDoubleOrNull()

        val year = card
            .select("span")
            .map { it.text().trim() }
            .firstOrNull { it.matches(Regex("\\d{4}")) }
            ?.toIntOrNull()

        return when {
            url.startsWith("/movie/") -> {
                Movie(
                    title = title.text(),
                    posterUrl = image.attr("data-src"),
                    url = url,
                    year = year,
                    rating = rating
                )
            }

            url.startsWith("/watchseries/") -> {
                Show(
                    title = title.text(),
                    posterUrl = image.attr("data-src"),
                    url = url,
                    year = year,
                    rating = rating
                )
            }

            else -> null
        }
    }
    fun parseEpisodes(
        html: String,
        show: Show
    ): List<Episode> {
        val document = Jsoup.parse(html)
        val episodes = mutableListOf<Episode>()

        val episodeLinks = document.select("#seasonContainer .dynamic-ep-link")

        for (element in episodeLinks) {
            val season = element.attr("data-season").toIntOrNull() ?: continue
            val episode = element.attr("data-episode").toIntOrNull() ?: continue
            val slug = element.attr("data-slug")

            val episodeName = element
                .selectFirst(".tv_episode_name")
                ?.text()
                ?.trim()
                ?: ""

            val name = episodeName
                .substringAfter(" - ", episodeName)
                .trim()

            val url =
                "/watchseries/$slug-online-free/season/$season/episode/$episode"

            episodes.add(
                Episode(
                    season = season,
                    episode = episode,
                    episodeName = name,
                    episodeUrl = url,
                    title = show.title,
                    url = show.url,
                    posterUrl = show.posterUrl
                )
            )
        }

        return episodes
    }

    fun parseHomePage(html: String): List<HomeMediaRow> {
        val document = Jsoup.parse(html)

        return listOf(
            HomeMediaRow(
                title = "Trending Series",
                media = parseRow(
                    document,
                    ".trendingshowz"
                )
            ),
            HomeMediaRow(
                title = "Trending Movies",
                media = parseRow(
                    document,
                    ".trendingmovz"
                )
            ),
            HomeMediaRow(
                title = "Latest Series",
                media = parseRow(
                    document,
                    ".latestshowz"
                )
            ),
            HomeMediaRow(
                title = "Latest Movies",
                media = parseRow(
                    document,
                    ".latestmovz"
                )
            ),
            HomeMediaRow(
                title = "Top Rated Series",
                media = parseRow(
                    document,
                    ".ratedshowz"
                )
            ),
            HomeMediaRow(
                title = "Top Rated Movies",
                media = parseRow(
                    document,
                    ".ratedmovz"
                )
            )
        ).filter {
            it.media.isNotEmpty()
        }
    }
    private fun parseRow(
        document: org.jsoup.nodes.Document,
        selector: String
    ): List<Media> {

        return document
            .select("$selector .swiper-slide-featured")
            .mapNotNull { card ->
                parseMediaCard(card)
            }
    }
}