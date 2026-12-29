package com.nh.plenumnationmovies.viewmodel

import com.nh.plenumnationmovies.model.AppPreferences
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.model.SortOption
import com.nh.plenumnationmovies.model.StatusFilter
import com.nh.plenumnationmovies.model.WatchEntry

data class AppState(
    val movies: List<Movie> = emptyList(),
    val customMovies: List<Movie> = emptyList(),
    val entries: Map<Long, WatchEntry> = emptyMap(),
    val prefs: AppPreferences = AppPreferences(),
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val statusFilter: StatusFilter = StatusFilter.ALL,
    val sortOption: SortOption = SortOption.RATING,
    val selectedDecade: Int = 0,
    val journalFilter: Int = 0,
    val watchlistFilter: Int = 0
)

data class LibraryStats(
    val watched: Int = 0,
    val watchlist: Int = 0,
    val totalMinutes: Long = 0L,
    val avgPersonalRating: Double = 0.0,
    val reviews: Int = 0,
    val avgCatalogRating: Double = 0.0
)

fun computeStats(state: AppState): LibraryStats {
    val entries = state.entries.values
    val watchedEntries = entries.filter { it.watched }
    val watchedIds = watchedEntries.map { it.movieId }.toSet()
    val watchlistCount = entries.count { it.watchlist && !it.watched }
    val minutes = state.movies
        .filter { it.id in watchedIds }
        .sumOf { it.runtime.toLong() }
    val rated = watchedEntries.filter { it.personalRating > 0 }
    val avgPersonal = if (rated.isEmpty()) 0.0
    else rated.sumOf { it.personalRating.toDouble() } / rated.size
    val reviews = watchedEntries.count { it.review.isNotBlank() }
    val avgCatalog = if (state.movies.isEmpty()) 0.0
    else state.movies.sumOf { it.rating } / state.movies.size
    return LibraryStats(
        watched = watchedEntries.size,
        watchlist = watchlistCount,
        totalMinutes = minutes,
        avgPersonalRating = avgPersonal,
        reviews = reviews,
        avgCatalogRating = avgCatalog
    )
}

fun filteredMovies(state: AppState): List<Movie> {
    val query = state.searchQuery.trim().lowercase()
    val result = state.movies.filter { movie ->
        val entry = state.entries[movie.id]
        val matchesQuery = query.isBlank() ||
            movie.title.lowercase().contains(query) ||
            movie.director.lowercase().contains(query) ||
            movie.cast.any { it.lowercase().contains(query) } ||
            movie.genres.any { it.lowercase().contains(query) } ||
            movie.year.toString().contains(query)
        val matchesGenre = state.selectedGenre == "All" || movie.genres.contains(state.selectedGenre)
        val matchesDecade = state.selectedDecade == 0 ||
            (movie.year / 10 * 10 == state.selectedDecade)
        val matchesStatus = when (state.statusFilter) {
            StatusFilter.ALL -> true
            StatusFilter.WATCHLIST -> entry?.watchlist == true && entry.watched.not()
            StatusFilter.WATCHED -> entry?.watched == true
            StatusFilter.UNWATCHED -> entry?.watched != true
        }
        matchesQuery && matchesGenre && matchesDecade && matchesStatus
    }
    return when (state.sortOption) {
        SortOption.RATING -> result.sortedWith(
            compareByDescending<Movie> { it.rating }.thenBy { it.title }
        )
        SortOption.YEAR -> result.sortedWith(
            compareByDescending<Movie> { it.year }.thenByDescending { it.rating }
        )
        SortOption.TITLE -> result.sortedBy { it.title }
        SortOption.RUNTIME -> result.sortedWith(
            compareBy<Movie> { it.runtime }.thenByDescending { it.rating }
        )
        SortOption.RELEASE_OLDEST -> result.sortedWith(
            compareBy<Movie> { it.year }.thenByDescending { it.rating }
        )
    }
}

fun watchlistMovies(state: AppState): List<Movie> {
    val base = state.movies.filter { state.entries[it.id]?.watchlist == true && state.entries[it.id]?.watched != true }
    val filtered = when (state.watchlistFilter) {
        1 -> base.filter { state.entries[it.id]?.priority == WatchEntry.PRIORITY_MUST }
        2 -> base.filter { state.entries[it.id]?.priority == WatchEntry.PRIORITY_NEXT }
        else -> base
    }
    return filtered.sortedWith(
        compareByDescending<Movie> { state.entries[it.id]?.priority ?: 0 }
            .thenByDescending { it.rating }
    )
}

fun journalMovies(state: AppState): List<Movie> {
    val base = state.movies.filter { state.entries[it.id]?.watched == true }
    val filtered = when (state.journalFilter) {
        1 -> base.filter { state.entries[it.id]?.review?.isNotBlank() == true }
        2 -> base.filter { (state.entries[it.id]?.personalRating ?: 0) >= 4 }
        else -> base
    }
    return filtered.sortedByDescending { state.entries[it.id]?.watchedDate ?: 0L }
}

fun formatRuntime(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return if (hours == 0) "${rest}m" else if (rest == 0) "${hours}h" else "${hours}h ${rest}m"
}

fun formatTotalRuntime(totalMinutes: Long): String {
    val hours = totalMinutes / 60L
    val rest = totalMinutes % 60L
    return if (hours == 0L) "${rest} min" else "${hours}h ${rest}m"
}
