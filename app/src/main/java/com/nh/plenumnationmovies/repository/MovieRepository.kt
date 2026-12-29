package com.nh.plenumnationmovies.repository

import android.content.Context
import com.nh.plenumnationmovies.data.CatalogData
import com.nh.plenumnationmovies.data.MovieStore
import com.nh.plenumnationmovies.model.AppPreferences
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.model.WatchEntry

class MovieRepository(context: Context) {

    private val store = MovieStore(context)

    fun loadMovies(): List<Movie> = CatalogData.movies + store.loadCustomMovies()

    fun loadCustomMovies(): List<Movie> = store.loadCustomMovies()

    fun loadEntries(): Map<Long, WatchEntry> = store.loadEntries()

    fun saveEntries(entries: Map<Long, WatchEntry>) = store.saveEntries(entries)

    fun loadPreferences(): AppPreferences = store.loadPreferences()

    fun savePreferences(preferences: AppPreferences) = store.savePreferences(preferences)

    fun nextCustomMovieId(): Long {
        val maxId = (CatalogData.movies.map { it.id } + store.loadCustomMovies().map { it.id })
            .maxOrNull() ?: 0L
        return maxId + 1L
    }

    fun addCustomMovie(movie: Movie) {
        store.saveCustomMovies(store.loadCustomMovies() + movie)
    }

    fun deleteCustomMovie(movieId: Long) {
        store.saveCustomMovies(store.loadCustomMovies().filterNot { it.id == movieId })
        val remaining = store.loadEntries().filterNot { it.key == movieId }
        store.saveEntries(remaining)
    }

    fun exportData(): String = store.exportData()

    fun importData(raw: String): String? = store.importData(raw)

    fun clearUserData() = store.clearAllUserData()
}
