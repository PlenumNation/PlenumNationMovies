package com.nh.plenumnationmovies.model

import org.json.JSONObject

data class AppPreferences(
    val themeMode: Int = 0,
    val accentIndex: Int = 0,
    val sortOption: Int = 0,
    val compactCards: Boolean = false,
    val showRatings: Boolean = true
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put(KEY_THEME_MODE, themeMode)
        put(KEY_ACCENT_INDEX, accentIndex)
        put(KEY_SORT_OPTION, sortOption)
        put(KEY_COMPACT_CARDS, compactCards)
        put(KEY_SHOW_RATINGS, showRatings)
    }

    companion object {
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2

        const val KEY_THEME_MODE = "themeMode"
        const val KEY_ACCENT_INDEX = "accentIndex"
        const val KEY_SORT_OPTION = "sortOption"
        const val KEY_COMPACT_CARDS = "compactCards"
        const val KEY_SHOW_RATINGS = "showRatings"

        fun fromJson(json: JSONObject): AppPreferences = AppPreferences(
            themeMode = json.optInt(KEY_THEME_MODE, 0).coerceIn(0, 2),
            accentIndex = json.optInt(KEY_ACCENT_INDEX, 0).coerceIn(0, 4),
            sortOption = json.optInt(KEY_SORT_OPTION, 0).coerceIn(0, 4),
            compactCards = json.optBoolean(KEY_COMPACT_CARDS, false),
            showRatings = json.optBoolean(KEY_SHOW_RATINGS, true)
        )
    }
}
