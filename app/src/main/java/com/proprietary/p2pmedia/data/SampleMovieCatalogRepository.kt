
package com.proprietary.p2pmedia.data

class SampleMovieCatalogRepository : MovieCatalogRepository {

    private val movies = listOf(
        Movie(
            id = "sample-001",
            title = "The Last Horizon",
            overview = "A deep-space exploration crew discovers an unexpected signal beyond the solar system.",
            releaseYear = 2026,
            posterUrl = null,
            genres = listOf("Science Fiction", "Adventure"),
            providerId = "local-sample",
            platformAddedAt = 1767139200000L
        ),
        Movie(
            id = "sample-002",
            title = "Midnight Protocol",
            overview = "An independent investigator uncovers a mysterious digital conspiracy.",
            releaseYear = 2025,
            posterUrl = null,
            genres = listOf("Action", "Thriller"),
            providerId = "local-sample",
            platformAddedAt = 1767225600000L
        ),
        Movie(
            id = "sample-003",
            title = "Summer at Willow Creek",
            overview = "A small-town family discovers the importance of friendship and belonging.",
            releaseYear = 2024,
            posterUrl = null,
            genres = listOf("Drama", "Family"),
            providerId = "local-sample",
            platformAddedAt = 1767312000000L
        ),
        Movie(
            id = "sample-004",
            title = "The Accidental Inventor",
            overview = "An unusual invention turns an ordinary weekend into a comedy of errors.",
            releaseYear = 2026,
            posterUrl = null,
            genres = listOf("Comedy", "Adventure"),
            providerId = "local-sample",
            platformAddedAt = 1767398400000L
        ),
        Movie(
            id = "sample-005",
            title = "Beyond the Deep",
            overview = "A marine research team investigates an unexplored ocean environment.",
            releaseYear = 2025,
            posterUrl = null,
            genres = listOf("Documentary", "Adventure"),
            providerId = "local-sample",
            platformAddedAt = 1767484800000L
        ),
        Movie(
            id = "sample-006",
            title = "Echoes of Tomorrow",
            overview = "A scientist confronts an unexpected discovery that challenges everything known about time.",
            releaseYear = 2026,
            posterUrl = null,
            genres = listOf("Science Fiction", "Drama"),
            providerId = "local-sample",
            platformAddedAt = 1767571200000L
        )
    )

    override suspend fun search(
        request: MovieSearchRequest
    ): CatalogResult {
        val query = request.query.trim()

        val filtered = movies.filter { movie ->
            val matchesQuery = query.isBlank() ||
                movie.title.contains(query, ignoreCase = true) ||
                movie.overview.orEmpty().contains(query, ignoreCase = true) ||
                movie.genres.any {
                    it.contains(query, ignoreCase = true)
                }

            val matchesGenre = request.genre.isNullOrBlank() ||
                movie.genres.any {
                    it.equals(request.genre, ignoreCase = true)
                }

            matchesQuery && matchesGenre
        }

        val pageSize = 10
        val totalPages = maxOf(
            1,
            (filtered.size + pageSize - 1) / pageSize
        )
        val page = request.page.coerceIn(1, totalPages)
        val results = filtered
            .drop((page - 1) * pageSize)
            .take(pageSize)

        return CatalogResult.Success(
            MovieSearchPage(
                results = results,
                page = page,
                totalPages = totalPages
            )
        )
    }

    override suspend fun getMovie(
        movieId: String
    ): Result<Movie> {
        val movie = movies.find { it.id == movieId }

        return if (movie != null) {
            Result.success(movie)
        } else {
            Result.failure(
                NoSuchElementException("Movie not found: $movieId")
            )
        }
    }
}

