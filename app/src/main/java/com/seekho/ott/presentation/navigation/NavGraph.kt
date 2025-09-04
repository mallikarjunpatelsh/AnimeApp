package com.seekho.ott.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.seekho.ott.presentation.screen.AnimeDetailScreen
import com.seekho.ott.presentation.screen.AnimeListScreen
import com.seekho.ott.presentation.screen.FavoritesScreen
import com.seekho.ott.presentation.screen.SearchScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    onPlayTrailer: (String?) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = Screen.AnimeList.route
    ) {
        composable(Screen.AnimeList.route) {
            AnimeListScreen(
                onAnimeClick = { animeId ->
                    navController.navigate(Screen.AnimeDetail.createRoute(animeId))
                },
                onSearchClick = {
                    navController.navigate(Screen.Search.route)
                },
                onFavoritesClick = {
                    navController.navigate(Screen.Favorites.route)
                }
            )
        }
        
        composable(
            route = Screen.AnimeDetail.route,
            arguments = listOf(
                navArgument("animeId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val animeId = backStackEntry.arguments?.getInt("animeId") ?: 0
            AnimeDetailScreen(
                animeId = animeId,
                onBackClick = {
                    navController.popBackStack()
                },
                onPlayTrailer = onPlayTrailer
            )
        }
        
        composable(Screen.Search.route) {
            SearchScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAnimeClick = { animeId ->
                    navController.navigate(Screen.AnimeDetail.createRoute(animeId))
                }
            )
        }
        
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAnimeClick = { animeId ->
                    navController.navigate(Screen.AnimeDetail.createRoute(animeId))
                }
            )
        }
    }
}
