package com.nh.plenumnationmovies.model

import org.json.JSONObject

data class WatchEntry(
    val movieId: Long,
    val watchlist: Boolean = false,
    val watched: Boolean = false,
    val personalRating: Int = 0,
    val review: String = "",
    val note: String = "",
    val priority: Int = 0,
    val watchedDate: Long = 0L,
    val addedDate: Long = 0L
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put(KEY_MOVIE_ID, movieId)
        put(KEY_WATCHLIST, watchlist)
        put(KEY_WATCHED, watched)
        put(KEY_PERSONAL_RATING, personalRating)
        put(KEY_REVIEW, review)
        put(KEY_NOTE, note)
        put(KEY_PRIORITY, priority)
        put(KEY_WATCHED_DATE, watchedDate)
        put(KEY_ADDED_DATE, addedDate)
    }

    companion object {
        const val KEY_MOVIE_ID = "movieId"
        const val KEY_WATCHLIST = "watchlist"
        const val KEY_WATCHED = "watched"
        const val KEY_PERSONAL_RATING = "personalRating"
        const val KEY_REVIEW = "review"
        const val KEY_NOTE = "note"
        const val KEY_PRIORITY = "priority"
        const val KEY_WATCHED_DATE = "watchedDate"
        const val KEY_ADDED_DATE = "addedDate"

        const val PRIORITY_NORMAL = 0
        const val PRIORITY_NEXT = 1
        const val PRIORITY_MUST = 2

        fun fromJson(json: JSONObject): WatchEntry? {
            val movieId = json.optLong(KEY_MOVIE_ID, 0L)
            if (movieId <= 0L) return null
            return WatchEntry(
                movieId = movieId,
                watchlist = json.optBoolean(KEY_WATCHLIST, false),
                watched = json.optBoolean(KEY_WATCHED, false),
                personalRating = json.optInt(KEY_PERSONAL_RATING, 0).coerceIn(0, 5),
                review = json.optString(KEY_REVIEW, ""),
                note = json.optString(KEY_NOTE, ""),
                priority = json.optInt(KEY_PRIORITY, 0).coerceIn(0, 2),
                watchedDate = json.optLong(KEY_WATCHED_DATE, 0L),
                addedDate = json.optLong(KEY_ADDED_DATE, 0L)
            )
        }
    }
}
