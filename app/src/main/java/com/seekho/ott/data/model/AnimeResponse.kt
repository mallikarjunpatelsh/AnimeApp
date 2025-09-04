package com.seekho.ott.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnimeListResponse(
    val pagination: Pagination,
    val data: List<Anime>
)

@Serializable
data class AnimeDetailResponse(
    val data: Anime
)

@Serializable
data class Pagination(
    @SerialName("last_visible_page")
    val lastVisiblePage: Int,
    @SerialName("has_next_page")
    val hasNextPage: Boolean,
    @SerialName("current_page")
    val currentPage: Int,
    val items: PaginationItems
)

@Serializable
data class PaginationItems(
    val count: Int,
    val total: Int,
    @SerialName("per_page")
    val perPage: Int
)

@Serializable
data class Anime(
    @SerialName("mal_id")
    val malId: Int,
    val url: String,
    val images: Images,
    val trailer: Trailer? = null,
    val approved: Boolean,
    val titles: List<Title>,
    val title: String,
    @SerialName("title_english")
    val titleEnglish: String? = null,
    @SerialName("title_japanese")
    val titleJapanese: String? = null,
    @SerialName("title_synonyms")
    val titleSynonyms: List<String> = emptyList(),
    val type: String? = null,
    val source: String? = null,
    val episodes: Int? = null,
    val status: String? = null,
    val airing: Boolean? = null,
    val aired: Aired? = null,
    val duration: String? = null,
    val rating: String? = null,
    val score: Double? = null,
    @SerialName("scored_by")
    val scoredBy: Int? = null,
    val rank: Int? = null,
    val popularity: Int? = null,
    val members: Int? = null,
    val favorites: Int? = null,
    val synopsis: String? = null,
    val background: String? = null,
    val season: String? = null,
    val year: Int? = null,
    val broadcast: Broadcast? = null,
    val producers: List<Producer> = emptyList(),
    val licensors: List<Producer> = emptyList(),
    val studios: List<Producer> = emptyList(),
    val genres: List<Genre> = emptyList(),
    @SerialName("explicit_genres")
    val explicitGenres: List<Genre> = emptyList(),
    val themes: List<Genre> = emptyList(),
    val demographics: List<Genre> = emptyList()
)

@Serializable
data class Images(
    val jpg: ImageFormat,
    val webp: ImageFormat
)

@Serializable
data class ImageFormat(
    @SerialName("image_url")
    val imageUrl: String,
    @SerialName("small_image_url")
    val smallImageUrl: String,
    @SerialName("large_image_url")
    val largeImageUrl: String
)

@Serializable
data class Trailer(
    @SerialName("youtube_id")
    val youtubeId: String? = null,
    val url: String? = null,
    @SerialName("embed_url")
    val embedUrl: String? = null,
    val images: TrailerImages? = null
)

@Serializable
data class TrailerImages(
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("small_image_url")
    val smallImageUrl: String? = null,
    @SerialName("medium_image_url")
    val mediumImageUrl: String? = null,
    @SerialName("large_image_url")
    val largeImageUrl: String? = null,
    @SerialName("maximum_image_url")
    val maximumImageUrl: String? = null
)

@Serializable
data class Title(
    val type: String,
    val title: String
)

@Serializable
data class Aired(
    val from: String? = null,
    val to: String? = null,
    val prop: AiredProp? = null,
    val string: String? = null
)

@Serializable
data class AiredProp(
    val from: DateProp? = null,
    val to: DateProp? = null
)

@Serializable
data class DateProp(
    val day: Int? = null,
    val month: Int? = null,
    val year: Int? = null
)

@Serializable
data class Broadcast(
    val day: String? = null,
    val time: String? = null,
    val timezone: String? = null,
    val string: String? = null
)

@Serializable
data class Producer(
    @SerialName("mal_id")
    val malId: Int,
    val type: String,
    val name: String,
    val url: String
)

@Serializable
data class Genre(
    @SerialName("mal_id")
    val malId: Int,
    val type: String,
    val name: String,
    val url: String
)
