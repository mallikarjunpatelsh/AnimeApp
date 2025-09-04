package com.seekho.ott.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.request.ImageRequest
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.seekho.ott.presentation.components.AnimeCard
import com.seekho.ott.presentation.components.ErrorMessage
import com.seekho.ott.presentation.components.LoadingIndicator
import com.seekho.ott.presentation.viewmodel.AnimeListViewModel
import com.seekho.ott.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeListScreen(
    onAnimeClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: AnimeListViewModel = hiltViewModel()
) {
    val animeListState by viewModel.animeList.collectAsStateWithLifecycle()
    val favoriteAnime by viewModel.favoriteAnime.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    
    val gridState = rememberLazyGridState()
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing)

    // Load more items when reaching the end
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                val totalItems = gridState.layoutInfo.totalItemsCount
                if (lastVisibleIndex != null && lastVisibleIndex >= totalItems - 3) {
                    viewModel.loadMoreAnime()
                }
            }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Seekho Anime",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                }
                IconButton(onClick = onFavoritesClick) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorites"
                    )
                }
            }
        )

        SwipeRefresh(
            state = swipeRefreshState,
            onRefresh = { viewModel.loadTopAnime(forceRefresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            when (animeListState) {
                is Resource.Loading -> {
                    if (animeListState.data.isNullOrEmpty()) {
                        LoadingIndicator(
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AnimeGrid(
                            animeList = animeListState.data ?: emptyList(),
                            favoriteAnime = favoriteAnime,
                            onAnimeClick = onAnimeClick,
                            onFavoriteClick = viewModel::toggleFavorite,
                            gridState = gridState
                        )
                    }
                }
                
                is Resource.Success -> {
                    if (animeListState.data?.isEmpty() == true) {
                        EmptyState(
                            message = "No anime found",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AnimeGrid(
                            animeList = animeListState.data ?: emptyList(),
                            favoriteAnime = favoriteAnime,
                            onAnimeClick = onAnimeClick,
                            onFavoriteClick = viewModel::toggleFavorite,
                            gridState = gridState
                        )
                    }
                }
                
                is Resource.Error -> {
                    if (animeListState.data.isNullOrEmpty()) {
                        ErrorMessage(
                            message = animeListState.message ?: "Unknown error occurred",
                            onRetry = { viewModel.loadTopAnime(forceRefresh = true) },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AnimeGrid(
                            animeList = animeListState.data ?: emptyList(),
                            favoriteAnime = favoriteAnime,
                            onAnimeClick = onAnimeClick,
                            onFavoriteClick = viewModel::toggleFavorite,
                            gridState = gridState
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeGrid(
    animeList: List<com.seekho.ott.data.model.Anime>,
    favoriteAnime: List<com.seekho.ott.data.model.Anime>,
    onAnimeClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState
) {
    val imageRequestBuilder = ImageRequest.Builder(LocalContext.current)
        .crossfade(true)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val modifier = Modifier
        itemsIndexed(
            items = animeList,
            key = { index, anime -> "anime_${anime.malId}_${index}" }
        ) { index, anime ->
            AnimeCard(
                anime = anime,
                isFavorite = favoriteAnime.any { it.malId == anime.malId },
                onAnimeClick = onAnimeClick,
                onFavoriteClick = onFavoriteClick,
                modifier = modifier,
                imageRequestBuilder = imageRequestBuilder
            )
        }
    }
}

@Composable
private fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
