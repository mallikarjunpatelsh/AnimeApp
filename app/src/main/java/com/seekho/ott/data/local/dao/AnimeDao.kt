package com.seekho.ott.data.local.dao

import androidx.room.*
import com.seekho.ott.data.local.entity.AnimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeDao {
    
    @Query("SELECT * FROM anime ORDER BY rank ASC")
    fun getAllAnime(): Flow<List<AnimeEntity>>
    
    @Query("SELECT * FROM anime WHERE malId = :malId")
    suspend fun getAnimeById(malId: Int): AnimeEntity?
    
    @Query("SELECT * FROM anime WHERE malId = :malId")
    fun getAnimeByIdFlow(malId: Int): Flow<AnimeEntity?>
    
    @Query("SELECT * FROM anime WHERE isFavorite = 1 ORDER BY title ASC")
    fun getFavoriteAnime(): Flow<List<AnimeEntity>>
    
    @Query("SELECT * FROM anime WHERE title LIKE '%' || :query || '%' OR titleEnglish LIKE '%' || :query || '%' ORDER BY rank ASC")
    fun searchAnime(query: String): Flow<List<AnimeEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnime(anime: AnimeEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAnime(animeList: List<AnimeEntity>)
    
    @Update
    suspend fun updateAnime(anime: AnimeEntity)
    
    @Query("UPDATE anime SET isFavorite = :isFavorite WHERE malId = :malId")
    suspend fun updateFavoriteStatus(malId: Int, isFavorite: Boolean)
    
    @Delete
    suspend fun deleteAnime(anime: AnimeEntity)
    
    @Query("DELETE FROM anime")
    suspend fun deleteAllAnime()
    
    @Query("SELECT COUNT(*) FROM anime")
    suspend fun getAnimeCount(): Int
    
    @Query("SELECT * FROM anime ORDER BY lastUpdated DESC LIMIT :limit")
    suspend fun getRecentlyUpdatedAnime(limit: Int = 50): List<AnimeEntity>
}
