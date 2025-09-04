package com.seekho.ott.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.seekho.ott.data.local.converter.Converters

@Entity(tableName = "anime")
@TypeConverters(Converters::class)
data class AnimeEntity(
    @PrimaryKey
    val malId: Int,
    val url: String,
    val imageUrl: String,
    val smallImageUrl: String,
    val largeImageUrl: String,
    val trailerYoutubeId: String? = null,
    val trailerUrl: String? = null,
    val trailerEmbedUrl: String? = null,
    val title: String,
    val titleEnglish: String? = null,
    val titleJapanese: String? = null,
    val titleSynonyms: List<String> = emptyList(),
    val type: String? = null,
    val source: String? = null,
    val episodes: Int? = null,
    val status: String? = null,
    val airing: Boolean? = null,
    val airedFrom: String? = null,
    val airedTo: String? = null,
    val airedString: String? = null,
    val duration: String? = null,
    val rating: String? = null,
    val score: Double? = null,
    val scoredBy: Int? = null,
    val rank: Int? = null,
    val popularity: Int? = null,
    val members: Int? = null,
    val favorites: Int? = null,
    val synopsis: String? = null,
    val background: String? = null,
    val season: String? = null,
    val year: Int? = null,
    val broadcastDay: String? = null,
    val broadcastTime: String? = null,
    val broadcastString: String? = null,
    val producers: List<String> = emptyList(),
    val studios: List<String> = emptyList(),
    val genres: List<String> = emptyList(),
    val demographics: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
