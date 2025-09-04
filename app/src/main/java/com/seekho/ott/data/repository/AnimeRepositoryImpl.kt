package com.seekho.ott.data.repository

import android.content.Context
import android.util.Log
import com.seekho.ott.data.local.dao.AnimeDao
import com.seekho.ott.data.mapper.toDomain
import com.seekho.ott.data.mapper.toEntity
import com.seekho.ott.data.model.Anime
import com.seekho.ott.data.remote.api.JikanApiService
import com.seekho.ott.util.Constants.TAG_ANIME_REPOSITORY
import com.seekho.ott.util.NetworkUtils
import com.seekho.ott.util.Resource
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnimeRepositoryImpl @Inject constructor(
    private val apiService: JikanApiService,
    private val animeDao: AnimeDao,
    @ApplicationContext private val context: Context
) : AnimeRepository {

    override fun getTopAnime(page: Int, forceRefresh: Boolean): Flow<Resource<List<Anime>>> = flow {
        emit(Resource.Loading())

        // First, emit cached data if available
        val cachedAnime = animeDao.getRecentlyUpdatedAnime(50).map { it.toDomain() }
        if (cachedAnime.isNotEmpty() && !forceRefresh) {
            emit(Resource.Success(cachedAnime))
        }

        // Then try to fetch from network
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                val response = apiService.getTopAnime(page = page, limit = 25)
                if (response.isSuccessful) {
                    response.body()?.let { animeListResponse ->
                        val animeList = animeListResponse.data
                        
                        // Save to database
                        animeDao.insertAllAnime(animeList.map { it.toEntity() })
                        
                        emit(Resource.Success(animeList))
                    } ?: emit(Resource.Error("No data available"))
                } else {
                    emit(Resource.Error("Failed to fetch anime: ${response.message()}", cachedAnime))
                }
            } catch (e: SerializationException) {
                Log.e(TAG_ANIME_REPOSITORY, "JSON parsing error: ${e.message}", e)
                emit(Resource.Error("Failed to parse server response. The API might be returning invalid data.", cachedAnime))
            } catch (e: HttpException) {
                Log.e(TAG_ANIME_REPOSITORY, "HTTP error: ${e.code()} - ${e.message()}", e)
                emit(Resource.Error("Server error: ${e.code()} - ${e.message()}", cachedAnime))
            } catch (e: IOException) {
                Log.e(TAG_ANIME_REPOSITORY, "Network error: ${e.message}", e)
                emit(Resource.Error("Network connection error: ${e.localizedMessage}", cachedAnime))
            } catch (e: Exception) {
                Log.e(TAG_ANIME_REPOSITORY, "Unexpected error: ${e.message}", e)
                emit(Resource.Error("Unexpected error: ${e.localizedMessage}", cachedAnime))
            }
        } else {
            if (cachedAnime.isEmpty()) {
                emit(Resource.Error("No internet connection and no cached data available"))
            }
        }
    }

    override fun getAnimeDetails(animeId: Int, forceRefresh: Boolean): Flow<Resource<Anime>> = flow {
        emit(Resource.Loading())

        // First, emit cached data if available
        val cachedAnime = animeDao.getAnimeById(animeId)?.toDomain()
        if (cachedAnime != null && !forceRefresh) {
            emit(Resource.Success(cachedAnime))
        }

        // Then try to fetch from network
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                val response = apiService.getAnimeFullDetails(animeId)
                if (response.isSuccessful) {
                    response.body()?.let { animeDetailResponse ->
                        val anime = animeDetailResponse.data
                        
                        // Save to database
                        animeDao.insertAnime(anime.toEntity())
                        
                        emit(Resource.Success(anime))
                    } ?: emit(Resource.Error("No data available"))
                } else {
                    emit(Resource.Error("Failed to fetch anime details: ${response.message()}", cachedAnime))
                }
            } catch (e: SerializationException) {
                Log.e(TAG_ANIME_REPOSITORY, "JSON parsing error in details: ${e.message}", e)
                emit(Resource.Error("Failed to parse anime details. The API might be returning invalid data.", cachedAnime))
            } catch (e: HttpException) {
                Log.e(TAG_ANIME_REPOSITORY, "HTTP error in details: ${e.code()} - ${e.message()}", e)
                emit(Resource.Error("Server error: ${e.code()} - ${e.message()}", cachedAnime))
            } catch (e: IOException) {
                Log.e(TAG_ANIME_REPOSITORY, "Network error in details: ${e.message}", e)
                emit(Resource.Error("Network connection error: ${e.localizedMessage}", cachedAnime))
            } catch (e: Exception) {
                Log.e(TAG_ANIME_REPOSITORY, "Unexpected error in details: ${e.message}", e)
                emit(Resource.Error("Unexpected error: ${e.localizedMessage}", cachedAnime))
            }
        } else {
            if (cachedAnime == null) {
                emit(Resource.Error("No internet connection and no cached data available"))
            }
        }
    }

    override fun searchAnime(query: String, page: Int): Flow<Resource<List<Anime>>> = flow {
        emit(Resource.Loading())

        // First, search in local database
        val localResults = animeDao.searchAnime(query)
        localResults.collect { cachedAnime ->
            if (cachedAnime.isNotEmpty()) {
                emit(Resource.Success(cachedAnime.map { it.toDomain() }))
            }
        }

        // Then search from network if available
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                val response = apiService.searchAnime(query = query, page = page, limit = 25)
                if (response.isSuccessful) {
                    response.body()?.let { animeListResponse ->
                        val animeList = animeListResponse.data
                        
                        // Save to database
                        animeDao.insertAllAnime(animeList.map { it.toEntity() })
                        
                        emit(Resource.Success(animeList))
                    } ?: emit(Resource.Error("No search results found"))
                } else {
                    emit(Resource.Error("Search failed: ${response.message()}"))
                }
            } catch (e: SerializationException) {
                Log.e(TAG_ANIME_REPOSITORY, "JSON parsing error in search: ${e.message}", e)
                emit(Resource.Error("Failed to parse search results. The API might be returning invalid data."))
            } catch (e: HttpException) {
                Log.e(TAG_ANIME_REPOSITORY, "HTTP error in search: ${e.code()} - ${e.message()}", e)
                emit(Resource.Error("Server error: ${e.code()} - ${e.message()}"))
            } catch (e: IOException) {
                Log.e(TAG_ANIME_REPOSITORY, "Network error in search: ${e.message}", e)
                emit(Resource.Error("Network connection error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                Log.e(TAG_ANIME_REPOSITORY, "Unexpected error in search: ${e.message}", e)
                emit(Resource.Error("Unexpected error: ${e.localizedMessage}"))
            }
        }
    }

    override fun getFavoriteAnime(): Flow<List<Anime>> {
        return animeDao.getFavoriteAnime().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(animeId: Int) {
        val anime = animeDao.getAnimeById(animeId)
        anime?.let {
            animeDao.updateFavoriteStatus(animeId, !it.isFavorite)
        }
    }

    override suspend fun syncData() {
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                // Fetch latest top anime and update database
                val response = apiService.getTopAnime(page = 1, limit = 50)
                if (response.isSuccessful) {
                    response.body()?.let { animeListResponse ->
                        animeDao.insertAllAnime(animeListResponse.data.map { it.toEntity() })
                    }
                }
            } catch (e: Exception) {
                // Handle sync error silently or log it
            }
        }
    }
}
