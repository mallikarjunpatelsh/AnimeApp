package com.seekho.ott.data.repository

import com.seekho.ott.data.model.Anime
import com.seekho.ott.util.Resource
import kotlinx.coroutines.flow.Flow

interface AnimeRepository {
    fun getTopAnime(page: Int = 1, forceRefresh: Boolean = false): Flow<Resource<List<Anime>>>
    fun getAnimeDetails(animeId: Int, forceRefresh: Boolean = false): Flow<Resource<Anime>>
    fun searchAnime(query: String, page: Int = 1): Flow<Resource<List<Anime>>>
    fun getFavoriteAnime(): Flow<List<Anime>>
    suspend fun toggleFavorite(animeId: Int)
    suspend fun syncData()
}
