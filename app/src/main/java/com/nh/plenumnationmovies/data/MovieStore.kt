package com.nh.plenumnationmovies.data

import android.content.Context
import com.nh.plenumnationmovies.model.AppPreferences
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.model.WatchEntry
import org.json.JSONArray
import org.json.JSONObject

class MovieStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(KEY_PREF_NAME, Context.MODE_PRIVATE)

    fun loadEntries(): Map<Long, WatchEntry> {
        val raw = prefs.getString(KEY_ENTRIES, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        return try {
            val array = JSONArray(raw)
            val map = LinkedHashMap<Long, WatchEntry>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val entry = WatchEntry.fromJson(item) ?: continue
                map[entry.movieId] = entry
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveEntries(entries: Map<Long, WatchEntry>) {
        val array = JSONArray()
        entries.values.sortedBy { it.movieId }.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    fun loadPreferences(): AppPreferences {
        val raw = prefs.getString(KEY_PREFERENCES, "") ?: ""
        if (raw.isBlank()) return AppPreferences()
        return try {
            AppPreferences.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            AppPreferences()
        }
    }

    fun savePreferences(preferences: AppPreferences) {
        prefs.edit().putString(KEY_PREFERENCES, preferences.toJson().toString()).apply()
    }

    fun loadCustomMovies(): List<Movie> {
        val raw = prefs.getString(KEY_CUSTOM_MOVIES, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            val list = mutableListOf<Movie>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val movie = Movie.fromJson(item) ?: continue
                if (movie.isCustom) list.add(movie)
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomMovies(movies: List<Movie>) {
        val array = JSONArray()
        movies.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_CUSTOM_MOVIES, array.toString()).apply()
    }

    fun exportData(): String {
        val root = JSONObject().apply {
            put(KEY_EXPORT_VERSION, 1)
            put(KEY_EXPORT_APP, "Plenum Nation Movies")
            put(KEY_EXPORT_DATE, System.currentTimeMillis())
            put(KEY_EXPORT_PREFS, loadPreferences().toJson())
            val entries = JSONArray()
            loadEntries().values.forEach { entries.put(it.toJson()) }
            put(KEY_EXPORT_ENTRIES, entries)
            val custom = JSONArray()
            loadCustomMovies().forEach { custom.put(it.toJson()) }
            put(KEY_EXPORT_CUSTOM, custom)
        }
        return root.toString(2)
    }

    fun importData(raw: String): String? {
        if (raw.isBlank()) return "Paste a Plenum Nation Movies backup first."
        return try {
            val root = JSONObject(raw)
            val entriesArray = root.optJSONArray(KEY_EXPORT_ENTRIES)
                ?: return "Backup is missing the watch entries section."
            val importedEntries = LinkedHashMap<Long, WatchEntry>()
            for (i in 0 until entriesArray.length()) {
                val item = entriesArray.optJSONObject(i) ?: continue
                val entry = WatchEntry.fromJson(item) ?: continue
                importedEntries[entry.movieId] = entry
            }
            val customArray = root.optJSONArray(KEY_EXPORT_CUSTOM)
            val importedCustom = mutableListOf<Movie>()
            if (customArray != null) {
                for (i in 0 until customArray.length()) {
                    val item = customArray.optJSONObject(i) ?: continue
                    val movie = Movie.fromJson(item) ?: continue
                    if (movie.isCustom) importedCustom.add(movie)
                }
            }
            root.optJSONObject(KEY_EXPORT_PREFS)?.let { prefsJson ->
                savePreferences(AppPreferences.fromJson(prefsJson))
            }
            saveEntries(importedEntries)
            saveCustomMovies(importedCustom)
            null
        } catch (_: Exception) {
            "That file is not valid JSON. Check the backup and try again."
        }
    }

    fun clearAllUserData() {
        prefs.edit()
            .remove(KEY_ENTRIES)
            .remove(KEY_CUSTOM_MOVIES)
            .remove(KEY_PREFERENCES)
            .apply()
    }

    companion object {
        const val KEY_PREF_NAME = "plenum_nation_movies_prefs"
        const val KEY_ENTRIES = "user_entries"
        const val KEY_PREFERENCES = "app_preferences"
        const val KEY_CUSTOM_MOVIES = "custom_movies"
        const val KEY_EXPORT_VERSION = "version"
        const val KEY_EXPORT_APP = "app"
        const val KEY_EXPORT_DATE = "exportedAt"
        const val KEY_EXPORT_ENTRIES = "entries"
        const val KEY_EXPORT_CUSTOM = "customMovies"
        const val KEY_EXPORT_PREFS = "preferences"
    }
}
