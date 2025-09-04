package com.seekho.ott.presentation.navigation

sealed class Screen(val route: String) {
    object AnimeList : Screen("anime_list")
    object AnimeDetail : Screen("anime_detail/{animeId}") {
        fun createRoute(animeId: Int) = "anime_detail/$animeId"
    }
    object Favorites : Screen("favorites")
    object Search : Screen("search")
}
