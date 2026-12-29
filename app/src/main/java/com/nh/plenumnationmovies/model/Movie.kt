package com.nh.plenumnationmovies.model

import org.json.JSONArray
import org.json.JSONObject

data class Movie(
    val id: Long,
    val title: String,
    val year: Int,
    val genres: List<String>,
    val runtime: Int,
    val rating: Double,
    val director: String,
    val cast: List<String>,
    val synopsis: String,
    val tagline: String,
    val accentArgb: Long,
    val country: String = "United States",
    val language: String = "English",
    val featured: Boolean = false,
    val isCustom: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("year", year)
        put("runtime", runtime)
        put("rating", rating)
        put("director", director)
        put("synopsis", synopsis)
        put("tagline", tagline)
        put("accentArgb", accentArgb)
        put("country", country)
        put("language", language)
        put("featured", featured)
        put("isCustom", isCustom)
        put("genres", JSONArray(genres))
        put("cast", JSONArray(cast))
    }

    companion object {
        val GENRES: List<String> = listOf(
            "Drama", "Thriller", "Sci-Fi", "Comedy", "Animation",
            "Mystery", "Romance", "Action", "Adventure", "Horror", "Crime", "Fantasy"
        )

        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_YEAR = "year"
        const val KEY_RUNTIME = "runtime"
        const val KEY_RATING = "rating"
        const val KEY_DIRECTOR = "director"
        const val KEY_SYNOPSIS = "synopsis"
        const val KEY_TAGLINE = "tagline"
        const val KEY_ACCENT = "accentArgb"
        const val KEY_COUNTRY = "country"
        const val KEY_LANGUAGE = "language"
        const val KEY_FEATURED = "featured"
        const val KEY_IS_CUSTOM = "isCustom"
        const val KEY_GENRES = "genres"
        const val KEY_CAST = "cast"

        fun fromJson(json: JSONObject): Movie? {
            val id = json.optLong(KEY_ID, 0L)
            val title = json.optString(KEY_TITLE, "")
            if (id <= 0L || title.isBlank()) return null
            return Movie(
                id = id,
                title = title,
                year = json.optInt(KEY_YEAR, 2000),
                genres = json.optJSONArray(KEY_GENRES)?.toStringList() ?: emptyList(),
                runtime = json.optInt(KEY_RUNTIME, 100),
                rating = json.optDouble(KEY_RATING, 7.0),
                director = json.optString(KEY_DIRECTOR, "Unknown"),
                cast = json.optJSONArray(KEY_CAST)?.toStringList() ?: emptyList(),
                synopsis = json.optString(KEY_SYNOPSIS, ""),
                tagline = json.optString(KEY_TAGLINE, ""),
                accentArgb = json.optLong(KEY_ACCENT, 0xFF9C4A2FL),
                country = json.optString(KEY_COUNTRY, "United States"),
                language = json.optString(KEY_LANGUAGE, "English"),
                featured = json.optBoolean(KEY_FEATURED, false),
                isCustom = json.optBoolean(KEY_IS_CUSTOM, true)
            )
        }

        private fun JSONArray.toStringList(): List<String> {
            val result = mutableListOf<String>()
            for (i in 0 until length()) {
                optString(i, "").takeIf { it.isNotBlank() }?.let(result::add)
            }
            return result
        }
    }
}
