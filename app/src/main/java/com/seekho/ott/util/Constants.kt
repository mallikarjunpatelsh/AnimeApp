package com.seekho.ott.util

object Constants {
    // Logging Tags
    const val TAG_ANIME_REPOSITORY = "AnimeRepository"
    const val TAG_NETWORK_MODULE = "NetworkModule"
    const val TAG_MAIN_ACTIVITY = "MainActivity"
    const val TAG_ANIME_LIST_SCREEN = "AnimeListScreen"
    const val TAG_ANIME_DETAIL_SCREEN = "AnimeDetailScreen"
    const val TAG_DATABASE = "Database"
    const val TAG_API_SERVICE = "ApiService"
    
    // API Constants
    const val BASE_URL = "https://api.jikan.moe/v4/"
    const val DEFAULT_PAGE_SIZE = 25
    const val MAX_RETRY_ATTEMPTS = 3
    const val INITIAL_DELAY_MS = 1000L
    const val RETRY_DELAY_MULTIPLIER = 2L
    
    // Database Constants
    const val DATABASE_NAME = "seekho_database"
    const val DATABASE_VERSION = 1
    
    // Preferences Constants
    const val PREFS_NAME = "seekho_prefs"
    const val PREF_LAST_SYNC_TIME = "last_sync_time"
    const val PREF_THEME_MODE = "theme_mode"
    
    // Network Constants
    const val CONNECT_TIMEOUT_SECONDS = 60L
    const val READ_TIMEOUT_SECONDS = 60L
    const val WRITE_TIMEOUT_SECONDS = 60L
    
    // UI Constants
    const val ANIMATION_DURATION_MS = 300
    const val DEBOUNCE_DELAY_MS = 500L
}
