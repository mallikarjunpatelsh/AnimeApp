package com.seekho.ott.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.seekho.ott.data.model.Anime
import com.seekho.ott.presentation.components.ErrorMessage
import com.seekho.ott.presentation.components.LoadingIndicator
import com.seekho.ott.presentation.viewmodel.AnimeDetailViewModel
import com.seekho.ott.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeDetailScreen(
    animeId: Int,
    onBackClick: () -> Unit,
    onPlayTrailer: (String?) -> Unit = {},
    viewModel: AnimeDetailViewModel = hiltViewModel()
) {
    val animeDetailState by viewModel.animeDetail.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing)

    LaunchedEffect(animeId) {
        viewModel.loadAnimeDetails(animeId)
    }

    SwipeRefresh(
        state = swipeRefreshState,
        onRefresh = { viewModel.loadAnimeDetails(animeId, forceRefresh = true) }
    ) {
        when (animeDetailState) {
            is Resource.Loading -> {
                if (animeDetailState.data == null) {
                    LoadingIndicator(modifier = Modifier.fillMaxSize())
                } else {
                    AnimeDetailContent(
                        anime = animeDetailState.data!!,
                        isFavorite = isFavorite,
                        onBackClick = onBackClick,
                        onFavoriteClick = { viewModel.toggleFavorite(animeId) },
                        onPlayTrailer = onPlayTrailer
                    )
                }
            }
            
            is Resource.Success -> {
                animeDetailState.data?.let { anime ->
                    AnimeDetailContent(
                        anime = anime,
                        isFavorite = isFavorite,
                        onBackClick = onBackClick,
                        onFavoriteClick = { viewModel.toggleFavorite(animeId) },
                        onPlayTrailer = onPlayTrailer
                    )
                }
            }
            
            is Resource.Error -> {
                if (animeDetailState.data == null) {
                    ErrorMessage(
                        message = animeDetailState.message ?: "Failed to load anime details",
                        onRetry = { viewModel.loadAnimeDetails(animeId, forceRefresh = true) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AnimeDetailContent(
                        anime = animeDetailState.data!!,
                        isFavorite = isFavorite,
                        onBackClick = onBackClick,
                        onFavoriteClick = { viewModel.toggleFavorite(animeId) },
                        onPlayTrailer = onPlayTrailer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnimeDetailContent(
    anime: Anime,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onPlayTrailer: (String?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Image and Trailer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(anime.images.jpg.largeImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = anime.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Play trailer button
                anime.trailer?.let { trailer ->
                    if (!trailer.youtubeId.isNullOrEmpty()) {
                        FloatingActionButton(
                            onClick = { onPlayTrailer(trailer.embedUrl ?: trailer.url) },
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play Trailer"
                            )
                        }
                    }
                }
            }

            // Content
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Title
                Text(
                    text = anime.titleEnglish ?: anime.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                if (anime.titleEnglish != null && anime.title != anime.titleEnglish) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = anime.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Rating and Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    anime.score?.let { score ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format("%.1f", score),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        anime.episodes?.let { episodes ->
                            Text(
                                text = "$episodes episodes",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        anime.year?.let { year ->
                            Text(
                                text = year.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Genres
                if (anime.genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Genres",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        anime.genres.take(4).forEach { genre ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = genre.name,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                // Synopsis
                anime.synopsis?.let { synopsis ->
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Synopsis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Justify,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2
                    )
                }

                // Additional Info
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                InfoRow("Status", anime.status)
                InfoRow("Type", anime.type)
                InfoRow("Source", anime.source)
                anime.duration?.let { InfoRow("Duration", it) }
                anime.rating?.let { InfoRow("Rating", it) }
                
                if (anime.studios.isNotEmpty()) {
                    InfoRow("Studio", anime.studios.joinToString(", ") { it.name })
                }

                Spacer(modifier = Modifier.height(100.dp)) // Bottom padding
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String?
) {
    if (!value.isNullOrBlank()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(2f),
                textAlign = TextAlign.End
            )
        }
    }
}
