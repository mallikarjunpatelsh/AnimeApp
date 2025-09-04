package com.seekho.ott.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seekho.ott.data.model.Anime
import com.seekho.ott.data.repository.AnimeRepository
import com.seekho.ott.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnimeDetailViewModel @Inject constructor(
    private val repository: AnimeRepository
) : ViewModel() {

    private val _animeDetail = MutableStateFlow<Resource<Anime>>(Resource.Loading())
    val animeDetail: StateFlow<Resource<Anime>> = _animeDetail.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun loadAnimeDetails(animeId: Int, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                _isRefreshing.value = true
            }
            
            repository.getAnimeDetails(animeId, forceRefresh)
                .collect { resource ->
                    _animeDetail.value = resource
                    _isRefreshing.value = false
                    
                    // Update favorite status based on loaded data
                    if (resource is Resource.Success) {
                        updateFavoriteStatus(animeId)
                    }
                }
        }
    }

    fun toggleFavorite(animeId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(animeId)
            _isFavorite.value = !_isFavorite.value
        }
    }

    private fun updateFavoriteStatus(animeId: Int) {
        viewModelScope.launch {
            repository.getFavoriteAnime()
                .collect { favorites ->
                    _isFavorite.value = favorites.any { it.malId == animeId }
                }
        }
    }
}
