package com.nh.plenumnationmovies.navigation

object Routes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val WATCHLIST = "watchlist"
    const val JOURNAL = "journal"
    const val SETTINGS = "settings"
    const val DETAIL_ROUTE = "movie/{movieId}"
    const val ARG_MOVIE_ID = "movieId"

    fun detail(movieId: Long): String = "movie/$movieId"
}
