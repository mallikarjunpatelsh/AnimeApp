package com.seekho.ott.data.mapper

import com.seekho.ott.data.local.entity.AnimeEntity
import com.seekho.ott.data.model.Anime

fun Anime.toEntity(): AnimeEntity {
    return AnimeEntity(
        malId = malId,
        url = url,
        imageUrl = images.jpg.imageUrl,
        smallImageUrl = images.jpg.smallImageUrl,
        largeImageUrl = images.jpg.largeImageUrl,
        trailerYoutubeId = trailer?.youtubeId,
        trailerUrl = trailer?.url,
        trailerEmbedUrl = trailer?.embedUrl,
        title = title,
        titleEnglish = titleEnglish,
        titleJapanese = titleJapanese,
        titleSynonyms = titleSynonyms,
        type = type,
        source = source,
        episodes = episodes,
        status = status,
        airing = airing,
        airedFrom = aired?.from,
        airedTo = aired?.to,
        airedString = aired?.string,
        duration = duration,
        rating = rating,
        score = score,
        scoredBy = scoredBy,
        rank = rank,
        popularity = popularity,
        members = members,
        favorites = favorites,
        synopsis = synopsis,
        background = background,
        season = season,
        year = year,
        broadcastDay = broadcast?.day,
        broadcastTime = broadcast?.time,
        broadcastString = broadcast?.string,
        producers = producers.map { it.name },
        studios = studios.map { it.name },
        genres = genres.map { it.name },
        demographics = demographics.map { it.name }
    )
}

fun AnimeEntity.toDomain(): Anime {
    return Anime(
        malId = malId,
        url = url,
        images = com.seekho.ott.data.model.Images(
            jpg = com.seekho.ott.data.model.ImageFormat(
                imageUrl = imageUrl,
                smallImageUrl = smallImageUrl,
                largeImageUrl = largeImageUrl
            ),
            webp = com.seekho.ott.data.model.ImageFormat(
                imageUrl = imageUrl,
                smallImageUrl = smallImageUrl,
                largeImageUrl = largeImageUrl
            )
        ),
        trailer = if (trailerYoutubeId != null || trailerUrl != null) {
            com.seekho.ott.data.model.Trailer(
                youtubeId = trailerYoutubeId,
                url = trailerUrl,
                embedUrl = trailerEmbedUrl
            )
        } else null,
        approved = true,
        titles = listOfNotNull(
            com.seekho.ott.data.model.Title("Default", title),
            titleEnglish?.let { com.seekho.ott.data.model.Title("English", it) },
            titleJapanese?.let { com.seekho.ott.data.model.Title("Japanese", it) }
        ),
        title = title,
        titleEnglish = titleEnglish,
        titleJapanese = titleJapanese,
        titleSynonyms = titleSynonyms,
        type = type,
        source = source,
        episodes = episodes,
        status = status,
        airing = airing,
        aired = if (airedFrom != null || airedTo != null) {
            com.seekho.ott.data.model.Aired(
                from = airedFrom,
                to = airedTo,
                string = airedString
            )
        } else null,
        duration = duration,
        rating = rating,
        score = score,
        scoredBy = scoredBy,
        rank = rank,
        popularity = popularity,
        members = members,
        favorites = favorites,
        synopsis = synopsis,
        background = background,
        season = season,
        year = year,
        broadcast = if (broadcastDay != null || broadcastTime != null) {
            com.seekho.ott.data.model.Broadcast(
                day = broadcastDay,
                time = broadcastTime,
                string = broadcastString
            )
        } else null,
        producers = producers.mapIndexed { index, name ->
            com.seekho.ott.data.model.Producer(
                malId = index,
                type = "anime",
                name = name,
                url = ""
            )
        },
        studios = studios.mapIndexed { index, name ->
            com.seekho.ott.data.model.Producer(
                malId = index,
                type = "anime",
                name = name,
                url = ""
            )
        },
        genres = genres.mapIndexed { index, name ->
            com.seekho.ott.data.model.Genre(
                malId = index,
                type = "anime",
                name = name,
                url = ""
            )
        },
        demographics = demographics.mapIndexed { index, name ->
            com.seekho.ott.data.model.Genre(
                malId = index,
                type = "anime",
                name = name,
                url = ""
            )
        }
    )
}
