package com.framelog.app.data

import com.framelog.app.data.local.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class TmdbSearchResult(
    val id: Int,
    val title: String,
    val originalTitle: String,
    val mediaType: MediaType,
    val posterUrl: String,
    val releaseYear: Int?
)

@Serializable
private data class TmdbMultiResponse(
    val results: List<TmdbMultiItem> = emptyList()
)

@Serializable
private data class TmdbMultiItem(
    val id: Int = 0,
    @SerialName("media_type") val mediaType: String = "",
    val title: String? = null,
    val name: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("original_name") val originalName: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null
)

@Serializable
private data class TmdbTvDetailResponse(
    val seasons: List<TmdbSeasonItem> = emptyList()
)

@Serializable
private data class TmdbSeasonItem(
    @SerialName("season_number") val seasonNumber: Int = 0,
    @SerialName("episode_count") val episodeCount: Int = 0
)

object TmdbClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun searchMulti(apiKey: String, query: String): List<TmdbSearchResult> =
        withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/search/multi".toHttpUrl().newBuilder()
                .addQueryParameter("api_key", apiKey.trim())
                .addQueryParameter("query", query.trim())
                .addQueryParameter("language", "zh-CN")
                .addQueryParameter("include_adult", "false")
                .build()

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("TMDB 请求失败 (${response.code})")
                }
                val body = response.body?.string().orEmpty()
                val parsed = json.decodeFromString<TmdbMultiResponse>(body)
                parsed.results
                    .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                    .take(12)
                    .map { item ->
                        val type = if (item.mediaType == "tv") MediaType.TV_SHOW else MediaType.MOVIE
                        val displayTitle = item.name ?: item.title ?: "未命名"
                        val origTitle = item.originalName ?: item.originalTitle ?: ""
                        val dateStr = item.firstAirDate ?: item.releaseDate
                        val year = dateStr?.take(4)?.toIntOrNull()
                        val poster = item.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
                        TmdbSearchResult(
                            id = item.id,
                            title = displayTitle,
                            originalTitle = if (origTitle == displayTitle) "" else origTitle,
                            mediaType = type,
                            posterUrl = poster,
                            releaseYear = year
                        )
                    }
            }
        }

    suspend fun fetchTvSeasonEpisodeCounts(apiKey: String, tmdbId: Int): List<Int> =
        withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/tv/$tmdbId".toHttpUrl().newBuilder()
                .addQueryParameter("api_key", apiKey.trim())
                .addQueryParameter("language", "zh-CN")
                .build()

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string().orEmpty()
                val parsed = json.decodeFromString<TmdbTvDetailResponse>(body)
                parsed.seasons
                    .filter { it.seasonNumber > 0 && it.episodeCount > 0 }
                    .sortedBy { it.seasonNumber }
                    .map { it.episodeCount }
            }
        }
}
