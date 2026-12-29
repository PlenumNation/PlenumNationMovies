package com.nh.plenumnationmovies.model

enum class SortOption(val label: String) {
    RATING("Top rated"),
    YEAR("Newest first"),
    TITLE("Title A–Z"),
    RUNTIME("Shortest first"),
    RELEASE_OLDEST("Oldest first");

    companion object {
        fun fromIndex(index: Int): SortOption =
            entries.getOrNull(index) ?: RATING
    }
}

enum class StatusFilter(val label: String) {
    ALL("All films"),
    WATCHLIST("In watchlist"),
    WATCHED("Watched"),
    UNWATCHED("Not watched");

    companion object {
        fun fromIndex(index: Int): StatusFilter =
            entries.getOrNull(index) ?: ALL
    }
}
