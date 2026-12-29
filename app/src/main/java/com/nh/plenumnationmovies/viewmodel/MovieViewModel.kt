package com.nh.plenumnationmovies.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nh.plenumnationmovies.model.AppPreferences
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.model.SortOption
import com.nh.plenumnationmovies.model.StatusFilter
import com.nh.plenumnationmovies.model.WatchEntry
import com.nh.plenumnationmovies.repository.MovieRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository(application)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _message = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val message: SharedFlow<String> = _message.asSharedFlow()

    fun notify(text: String) {
        viewModelScope.launch { _message.emit(text) }
    }

    private fun loadInitialState(): AppState {
        val prefs = repository.loadPreferences()
        return AppState(
            movies = repository.loadMovies(),
            customMovies = repository.loadCustomMovies(),
            entries = repository.loadEntries(),
            prefs = prefs,
            sortOption = SortOption.fromIndex(prefs.sortOption)
        )
    }

    private fun mutateEntries(transform: (MutableMap<Long, WatchEntry>) -> Unit) {
        val current = _state.value.entries.toMutableMap()
        transform(current)
        repository.saveEntries(current)
        _state.value = _state.value.copy(entries = current)
    }

    private fun mutatePrefs(transform: (AppPreferences) -> AppPreferences) {
        val updated = transform(_state.value.prefs)
        repository.savePreferences(updated)
        _state.value = _state.value.copy(prefs = updated)
    }

    fun getMovie(movieId: Long): Movie? =
        _state.value.movies.firstOrNull { it.id == movieId }

    // --- Filters & sorting ---

    fun setSearchQuery(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun setGenreFilter(genre: String) {
        _state.value = _state.value.copy(selectedGenre = genre)
    }

    fun setStatusFilter(filter: StatusFilter) {
        _state.value = _state.value.copy(statusFilter = filter)
    }

    fun setDecadeFilter(decade: Int) {
        _state.value = _state.value.copy(selectedDecade = decade)
    }

    fun setSortOption(option: SortOption) {
        mutatePrefs { it.copy(sortOption = option.ordinal) }
        _state.value = _state.value.copy(sortOption = option)
    }

    fun setJournalFilter(index: Int) {
        _state.value = _state.value.copy(journalFilter = index.coerceIn(0, 2))
    }

    fun setWatchlistFilter(index: Int) {
        _state.value = _state.value.copy(watchlistFilter = index.coerceIn(0, 2))
    }

    fun clearFilters() {
        _state.value = _state.value.copy(
            searchQuery = "",
            selectedGenre = "All",
            statusFilter = StatusFilter.ALL,
            selectedDecade = 0
        )
        notify("Filters cleared")
    }

    // --- Watch state actions ---

    fun toggleWatchlist(movieId: Long) {
        val movie = getMovie(movieId) ?: return
        val existing = _state.value.entries[movieId]
        if (existing?.watchlist == true) {
            mutateEntries { map ->
                if (existing.watched || existing.review.isNotBlank() || existing.note.isNotBlank() || existing.personalRating > 0) {
                    map[movieId] = existing.copy(watchlist = false)
                } else {
                    map.remove(movieId)
                }
            }
            notify("Removed \"${movie.title}\" from your watchlist")
        } else {
            mutateEntries { map ->
                map[movieId] = (existing ?: WatchEntry(movieId = movieId)).copy(
                    watchlist = true,
                    addedDate = if ((existing?.addedDate ?: 0L) > 0L) existing!!.addedDate else System.currentTimeMillis()
                )
            }
            notify("Added \"${movie.title}\" to your watchlist")
        }
    }

    fun toggleWatched(movieId: Long) {
        val movie = getMovie(movieId) ?: return
        val existing = _state.value.entries[movieId]
        val nowWatched = existing?.watched != true
        mutateEntries { map ->
            val base = existing ?: WatchEntry(movieId = movieId)
            map[movieId] = base.copy(
                watched = nowWatched,
                watchlist = false,
                watchedDate = if (nowWatched) System.currentTimeMillis() else 0L
            )
        }
        notify(
            if (nowWatched) "Marked \"${movie.title}\" as watched"
            else "Moved \"${movie.title}\" back to unwatched"
        )
    }

    fun saveReview(movieId: Long, rating: Int, review: String) {
        val movie = getMovie(movieId) ?: return
        val cleanReview = review.trim().take(1200)
        mutateEntries { map ->
            val base = map[movieId] ?: WatchEntry(movieId = movieId)
            map[movieId] = base.copy(
                watched = true,
                watchlist = false,
                personalRating = rating.coerceIn(0, 5),
                review = cleanReview,
                watchedDate = if (base.watchedDate > 0L) base.watchedDate else System.currentTimeMillis()
            )
        }
        notify("Saved your review for \"${movie.title}\"")
    }

    fun saveNote(movieId: Long, note: String) {
        val cleanNote = note.trim().take(500)
        mutateEntries { map ->
            val base = map[movieId] ?: WatchEntry(movieId = movieId)
            map[movieId] = base.copy(note = cleanNote)
        }
        notify("Personal note updated")
    }

    fun cyclePriority(movieId: Long) {
        val entry = _state.value.entries[movieId] ?: return
        val next = (entry.priority + 1) % 3
        mutateEntries { map ->
            map[movieId] = entry.copy(priority = next)
        }
        notify("Priority: ${priorityLabel(next)}")
    }

    fun setPriority(movieId: Long, priority: Int) {
        mutateEntries { map ->
            val base = map[movieId] ?: WatchEntry(movieId = movieId)
            map[movieId] = base.copy(priority = priority.coerceIn(0, 2))
        }
    }

    fun removeEntry(movieId: Long) {
        val movie = getMovie(movieId) ?: return
        mutateEntries { it.remove(movieId) }
        notify("Removed \"${movie.title}\" from your library")
    }

    // --- Preferences ---

    fun setThemeMode(mode: Int) = mutatePrefs { it.copy(themeMode = mode.coerceIn(0, 2)) }

    fun setAccentIndex(index: Int) = mutatePrefs { it.copy(accentIndex = index.coerceIn(0, 4)) }

    fun setCompactCards(enabled: Boolean) = mutatePrefs { it.copy(compactCards = enabled) }

    fun setShowRatings(enabled: Boolean) = mutatePrefs { it.copy(showRatings = enabled) }

    // --- Custom catalog ---

    fun addCustomMovie(
        title: String,
        yearText: String,
        runtimeText: String,
        director: String,
        genre: String,
        tagline: String,
        synopsis: String
    ): String? {
        val cleanTitle = title.trim()
        val cleanDirector = director.trim()
        val cleanGenre = genre.trim()
        val cleanSynopsis = synopsis.trim()
        if (cleanTitle.length < 2) return "Give the movie a title of at least 2 characters."
        val year = yearText.trim().toIntOrNull()
            ?: return "Enter a valid release year (1888–2035)."
        if (year !in 1888..2035) return "Release year must be between 1888 and 2035."
        val runtime = runtimeText.trim().toIntOrNull()
            ?: return "Enter a valid runtime in minutes (1–600)."
        if (runtime !in 1..600) return "Runtime must be between 1 and 600 minutes."
        if (cleanDirector.length < 2) return "Enter the director's name."
        if (cleanGenre.isBlank()) return "Choose at least one genre."
        if (cleanSynopsis.length < 12) return "Write a short synopsis (at least 12 characters)."

        val palette = longArrayOf(
            0xFF9C4A2FL, 0xFF2F5D62L, 0xFF6E4B7AL, 0xFFA8762EL, 0xFF3A4A6BL, 0xFF8C3F4AL
        )
        val id = repository.nextCustomMovieId()
        val movie = Movie(
            id = id,
            title = cleanTitle,
            year = year,
            genres = cleanGenre.split(",").map { it.trim() }.filter { it.isNotBlank() },
            runtime = runtime,
            rating = 0.0,
            director = cleanDirector,
            cast = emptyList(),
            synopsis = cleanSynopsis,
            tagline = tagline.trim().ifBlank { "A Plenum Nation selection." },
            accentArgb = palette[(id % palette.size).toInt()],
            country = "User catalog",
            language = "English",
            isCustom = true
        )
        repository.addCustomMovie(movie)
        _state.value = _state.value.copy(
            movies = repository.loadMovies(),
            customMovies = repository.loadCustomMovies()
        )
        notify("Added \"${movie.title}\" to your catalog")
        return null
    }

    fun deleteCustomMovie(movieId: Long) {
        val movie = getMovie(movieId) ?: return
        repository.deleteCustomMovie(movieId)
        _state.value = _state.value.copy(
            movies = repository.loadMovies(),
            customMovies = repository.loadCustomMovies(),
            entries = repository.loadEntries()
        )
        notify("Deleted \"${movie.title}\"")
    }

    // --- Data management ---

    fun exportBackup(): String = repository.exportData()

    fun importBackup(raw: String): String? {
        val error = repository.importData(raw)
        if (error == null) {
            _state.value = loadInitialState()
            notify("Backup imported successfully")
        }
        return error
    }

    fun clearAllData() {
        repository.clearUserData()
        _state.value = loadInitialState()
        notify("All personal data cleared")
    }

    fun seedDemoData() {
        val now = System.currentTimeMillis()
        val demo = mapOf(
            1L to WatchEntry(1L, watched = true, personalRating = 5,
                review = "Impeccable symmetry, razor-sharp wit, and a melancholy heart. Wes Anderson at his most precise.",
                watchedDate = now - 3L * 86_400_000L),
            2L to WatchEntry(2L, watched = true, personalRating = 5,
                review = "Every staircase means something. A masterclass in tension that refuses to sit in one genre.",
                watchedDate = now - 7L * 86_400_000L),
            4L to WatchEntry(4L, watched = true, personalRating = 4,
                review = "Hand-drawn wonder with a quiet courage at its center.",
                watchedDate = now - 12L * 86_400_000L),
            7L to WatchEntry(7L, watched = true, personalRating = 5,
                review = "The final drum solo is almost unbearable in the best possible way.",
                watchedDate = now - 18L * 86_400_000L),
            12L to WatchEntry(12L, watched = true, personalRating = 5,
                review = "A story about hope that earns every single minute of its runtime.",
                watchedDate = now - 30L * 86_400_000L),
            29L to WatchEntry(29L, watched = true, personalRating = 4,
                review = "A beautiful, aching puzzle about memory and the parts of ourselves we choose to keep.",
                watchedDate = now - 41L * 86_400_000L),
            11L to WatchEntry(11L, watchlist = true, priority = WatchEntry.PRIORITY_MUST,
                addedDate = now - 2L * 86_400_000L),
            18L to WatchEntry(18L, watchlist = true, priority = WatchEntry.PRIORITY_MUST,
                addedDate = now - 4L * 86_400_000L),
            20L to WatchEntry(20L, watchlist = true, priority = WatchEntry.PRIORITY_NEXT,
                addedDate = now - 6L * 86_400_000L),
            32L to WatchEntry(32L, watchlist = true, priority = WatchEntry.PRIORITY_NEXT,
                addedDate = now - 9L * 86_400_000L),
            9L to WatchEntry(9L, watchlist = true, priority = WatchEntry.PRIORITY_NORMAL,
                addedDate = now - 11L * 86_400_000L)
        )
        mutateEntries { map ->
            demo.forEach { (id, entry) ->
                if (!map.containsKey(id)) map[id] = entry
            }
        }
        notify("Sample watch history and watchlist loaded")
    }

    companion object {
        fun priorityLabel(priority: Int): String = when (priority) {
            WatchEntry.PRIORITY_MUST -> "Must watch"
            WatchEntry.PRIORITY_NEXT -> "Up next"
            else -> "Someday"
        }
    }
}
