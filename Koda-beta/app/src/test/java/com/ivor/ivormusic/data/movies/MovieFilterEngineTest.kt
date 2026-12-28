package com.ivor.ivormusic.data.movies

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieFilterEngineTest {

    private val sampleCatalog = listOf(
        Movie(
            id = "m1",
            title = "Neon Frontier",
            tagline = "Beyond the rim",
            overview = "A pilot crosses a frozen colony.",
            genres = listOf("Sci-Fi", "Action"),
            releaseYear = 2024,
            runtimeMinutes = 128,
            rating = 8.4,
            language = "English",
            director = "Asha Thapa",
            cast = listOf("Bikram Rai", "Maya Shrestha"),
            isFeatured = true
        ),
        Movie(
            id = "m2",
            title = "Valley Echoes",
            overview = "Two siblings reunite in Kathmandu.",
            genres = listOf("Drama"),
            releaseYear = 2018,
            runtimeMinutes = 104,
            rating = 7.9,
            language = "Nepali",
            director = "Suman Gurung",
            cast = listOf("Niraj Lama")
        ),
        Movie(
            id = "m3",
            title = "Silent Harbor",
            overview = "A detective investigates a classic lighthouse mystery.",
            genres = listOf("Mystery", "Classic", "Drama"),
            releaseYear = 1961,
            runtimeMinutes = 92,
            rating = 8.8,
            language = "English",
            director = "Clara Reed",
            cast = listOf("Arthur Cole")
        )
    )

    @Test
    fun `search matches title, director, cast, and genre case-insensitively`() {
        assertEquals(
            listOf("m1"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(query = "neon")).map { it.id }
        )
        assertEquals(
            listOf("m2"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(query = "suman gurung")).map { it.id }
        )
        assertEquals(
            listOf("m1"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(query = "maya shrestha")).map { it.id }
        )
        assertEquals(
            listOf("m3"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(query = "mystery")).map { it.id }
        )
    }

    @Test
    fun `filters by genre, year bucket, minimum rating, and language`() {
        val dramaOnly = MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(genre = "Drama"))
        assertEquals(setOf("m2", "m3"), dramaOnly.map { it.id }.toSet())

        val classics = MovieFilterEngine.filterAndSort(
            sampleCatalog,
            MovieFilter(yearBucket = MovieYearBucket.CLASSICS)
        )
        assertEquals(listOf("m3"), classics.map { it.id })

        val highRatedEnglish = MovieFilterEngine.filterAndSort(
            sampleCatalog,
            MovieFilter(minRating = 8.5, language = "English")
        )
        assertEquals(listOf("m3"), highRatedEnglish.map { it.id })
    }

    @Test
    fun `sorts by featured, top rated, newest, title, and runtime`() {
        assertEquals(
            "m1",
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(sort = MovieSort.FEATURED)).first().id
        )
        assertEquals(
            listOf("m3", "m1", "m2"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(sort = MovieSort.TOP_RATED)).map { it.id }
        )
        assertEquals(
            listOf("m1", "m2", "m3"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(sort = MovieSort.NEWEST)).map { it.id }
        )
        assertEquals(
            listOf("m1", "m3", "m2"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(sort = MovieSort.TITLE)).map { it.id }
        )
        assertEquals(
            listOf("m3", "m2", "m1"),
            MovieFilterEngine.filterAndSort(sampleCatalog, MovieFilter(sort = MovieSort.RUNTIME)).map { it.id }
        )
    }

    @Test
    fun `related movies prioritize shared genres and exclude target`() {
        val related = MovieFilterEngine.relatedMovies(sampleCatalog[1], sampleCatalog)
        assertTrue(related.none { it.id == "m2" })
        assertEquals("m3", related.first().id)
    }

    @Test
    fun `formats runtime cleanly`() {
        assertEquals("2h 8m", Movie.formatRuntime(128))
        assertEquals("2h", Movie.formatRuntime(120))
        assertEquals("15m", Movie.formatRuntime(15))
        assertEquals("—", Movie.formatRuntime(0))
    }

    @Test
    fun `firestore parser handles published movie and extracts youtube id`() {
        val movie = MovieDocumentParser.fromMap(
            "doc-42",
            mapOf(
                "status" to "published",
                "type" to "movie",
                "title" to "Himalayan Dawn",
                "description" to "An ascent story.",
                "genres" to listOf("Adventure", "Drama"),
                "year" to 2025,
                "durationMinutes" to 112,
                "rating" to 8.6,
                "youtubeUrl" to "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                "isFeatured" to true
            )
        )
        assertNotNull(movie)
        assertEquals("Himalayan Dawn", movie!!.title)
        assertEquals(2025, movie.releaseYear)
        assertEquals(112, movie.runtimeMinutes)
        assertEquals("dQw4w9WgXcQ", movie.youtubeVideoId)
        assertEquals(MovieSource.FIRESTORE, movie.source)
        assertNotNull(movie.toVideoItem())

        // Unpublished documents are ignored
        assertNull(
            MovieDocumentParser.fromMap(
                "draft-1",
                mapOf("status" to "draft", "title" to "Secret")
            )
        )
    }

    @Test
    fun `curated catalog has unique ids and valid metadata`() {
        val catalog = MovieCatalog.curated
        assertTrue(catalog.size >= 15)
        assertEquals(catalog.size, catalog.map { it.id }.distinct().size)
        assertTrue(catalog.all { it.title.isNotBlank() && it.genres.isNotEmpty() && it.rating in 0.0..10.0 })
    }
}
