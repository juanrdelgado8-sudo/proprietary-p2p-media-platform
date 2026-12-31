
package com.proprietary.p2pmedia.data

data class Movie(
    val id: String,
    val title: String,
    val overview: String?,
    val releaseYear: Int?,
    val posterUrl: String?,
    val genres: List<String>,
    val providerId: String,
    val attributionText: String? = null,
    val attributionUrl: String? = null,
    val platformAddedAt: Long = 0L
)

data class MovieSearchRequest(
    val query: String = "",
    val genre: String? = null,
    val page: Int = 1
)

data class MovieSearchPage(
    val results: List<Movie>,
    val page: Int,
    val totalPages: Int
)

sealed class CatalogResult {
    data class Success(val page: MovieSearchPage) : CatalogResult()
    data class Failure(val reason: CatalogFailure) : CatalogResult()
}

enum class CatalogFailure {
    NETWORK,
    UNAUTHORIZED,
    RATE_LIMITED,
    PROVIDER_UNAVAILABLE,
    INVALID_RESPONSE,
    UNKNOWN
}

interface MovieMetadataProvider {
    suspend fun search(request: MovieSearchRequest): CatalogResult
    suspend fun getMovie(movieId: String): Result<Movie>
}

interface MovieCatalogRepository {
    suspend fun search(request: MovieSearchRequest): CatalogResult
    suspend fun getMovie(movieId: String): Result<Movie>
}
