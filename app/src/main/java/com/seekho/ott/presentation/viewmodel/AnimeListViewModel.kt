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
class AnimeListViewModel @Inject constructor(
    private val repository: AnimeRepository
) : ViewModel() {

    private val _animeList = MutableStateFlow<Resource<List<Anime>>>(Resource.Loading())
    val animeList: StateFlow<Resource<List<Anime>>> = _animeList.asStateFlow()

    private val _searchResults = MutableStateFlow<Resource<List<Anime>>>(Resource.Loading())
    val searchResults: StateFlow<Resource<List<Anime>>> = _searchResults.asStateFlow()

    private val _favoriteAnime = MutableStateFlow<List<Anime>>(emptyList())
    val favoriteAnime: StateFlow<List<Anime>> = _favoriteAnime.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var currentPage = 1
    private var isLoadingMore = false

    init {
        loadTopAnime()
        loadFavoriteAnime()
    }

    fun loadTopAnime(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                _isRefreshing.value = true
                currentPage = 1
            }
            
            repository.getTopAnime(page = currentPage, forceRefresh = forceRefresh)
                .collect { resource ->
                    _animeList.value = resource
                    _isRefreshing.value = false
                }
        }
    }

    fun loadMoreAnime() {
        if (isLoadingMore) return
        
        viewModelScope.launch {
            isLoadingMore = true
            currentPage++
            
            repository.getTopAnime(page = currentPage)
                .collect { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            val currentList = (_animeList.value as? Resource.Success)?.data ?: emptyList()
                            val newList = currentList + (resource.data ?: emptyList())
                            _animeList.value = Resource.Success(newList)
                        }
                        is Resource.Error -> {
                            // Handle error, maybe show a toast
                            currentPage-- // Revert page increment
                        }
                        is Resource.Loading -> {
                            // Show loading indicator for pagination
                        }
                    }
                    isLoadingMore = false
                }
        }
    }

    fun searchAnime(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = Resource.Success(emptyList())
            return
        }

        viewModelScope.launch {
            repository.searchAnime(query)
                .collect { resource ->
                    _searchResults.value = resource
                }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = Resource.Success(emptyList())
    }

    fun toggleFavorite(animeId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(animeId)
            loadFavoriteAnime() // Refresh favorites
        }
    }

    private fun loadFavoriteAnime() {
        viewModelScope.launch {
            repository.getFavoriteAnime()
                .collect { favorites ->
                    _favoriteAnime.value = favorites
                }
        }
    }

    fun syncData() {
        viewModelScope.launch {
            repository.syncData()
        }
    }
}
