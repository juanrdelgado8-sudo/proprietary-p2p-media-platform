package com.proprietary.p2pmedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.proprietary.p2pmedia.data.CatalogResult
import com.proprietary.p2pmedia.data.Movie
import com.proprietary.p2pmedia.data.MovieSearchRequest
import com.proprietary.p2pmedia.data.SampleMovieCatalogRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MediaPlatformApp()
                }
            }
        }
    }
}

@Composable
fun MediaPlatformApp() {
    var screen by remember { mutableStateOf("Home") }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) }

    when (screen) {
        "Discover Movies" -> DiscoverMoviesScreen(
            onBack = { screen = "Home" },
            onMovieSelected = {
                selectedMovie = it
                screen = "Movie Details"
            }
        )

        "Movie Details" -> selectedMovie?.let { movie ->
            MovieDetailsScreen(
                movie = movie,
                onBack = { screen = "Discover Movies" }
            )
        } ?: HomeScreen { screen = it }

        else -> HomeScreen { selected ->
            screen = selected
        }
    }
}

@Composable
fun HomeScreen(onSelect: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("P2P Media", style = MaterialTheme.typography.headlineLarge)
        Text("Discover, organize, and share authorized media.")

        FeatureCard("Discover Movies", "Explore the movie catalog.") {
            onSelect("Discover Movies")
        }
        FeatureCard("Newly Added", "See movies recently added to the platform.") {
            onSelect("Newly Added")
        }
        FeatureCard("My Media", "Manage files you choose to share.") {
            onSelect("My Media")
        }
        FeatureCard("Transfers", "View incoming and outgoing transfers.") {
            onSelect("Transfers")
        }
        FeatureCard("Connected Devices", "Manage nearby and internet peers.") {
            onSelect("Connected Devices")
        }
    }
}

@Composable
fun DiscoverMoviesScreen(
    onBack: () -> Unit,
    onMovieSelected: (Movie) -> Unit
) {
    val repository = remember { SampleMovieCatalogRepository() }

    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All Movies") }
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(searchText, selectedCategory) {
        loading = true
        errorMessage = null

        try {
            val genre = selectedCategory.takeUnless {
                it == "All Movies"
            }

            when (
                val result = repository.search(
                    MovieSearchRequest(
                        query = searchText,
                        genre = genre
                    )
                )
            ) {
                is CatalogResult.Success -> {
                    movies = result.page.results
                }
                is CatalogResult.Failure -> {
                    movies = emptyList()
                    errorMessage = "The movie catalog could not be loaded."
                }
            }
        } catch (exception: Exception) {
            movies = emptyList()
            errorMessage = "Unable to load sample movies."
        }

        loading = false
    }

    val categories = listOf(
        "All Movies",
        "Action",
        "Comedy",
        "Drama",
        "Science Fiction",
        "Documentary"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(
            "Discover Movies",
            style = MaterialTheme.typography.headlineLarge
        )

        Text("Browse the platform's local sample catalog.")

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search movies") },
            placeholder = { Text("Enter a title or genre") },
            singleLine = true
        )

        Text(
            "Browse Categories",
            style = MaterialTheme.typography.titleMedium
        )

        categories.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { selectedCategory = category },
                label = { Text(category) }
            )
        }

        HorizontalDivider()

        Text(
            "Movie Catalog",
            style = MaterialTheme.typography.titleLarge
        )

        when {
            loading -> {
                CircularProgressIndicator()
                Text("Loading movies...")
            }

            errorMessage != null -> {
                Text(
                    errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }

            movies.isEmpty() -> {
                Text("No matching movies found.")
            }

            else -> {
                Text("${movies.size} movies found.")

                movies.forEach { movie ->
                    MovieCard(movie) {
                        onMovieSelected(movie)
                    }
                }
            }
        }

        Text(
            "These fictional sample records are for development and testing.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun MovieCard(movie: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                movie.title,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                movie.releaseYear?.toString() ?: "Year unavailable",
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                movie.overview ?: "No description available.",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                movie.genres.joinToString(" • "),
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                "Tap to view movie details →",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun MovieDetailsScreen(
    movie: Movie,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back to Movie Catalog")
        }

        Text(
            movie.title,
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            movie.releaseYear?.toString() ?: "Release year unavailable",
            style = MaterialTheme.typography.titleMedium
        )

        HorizontalDivider()

        Text(
            "Movie Description",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            movie.overview ?: "No description available.",
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            "Genres",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            movie.genres.joinToString(" • ").ifBlank {
                "Genres not available"
            },
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider()

        Text(
            "Catalog Information",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Catalog provider: ${movie.providerId}")

        Text(
            "This is a development sample record. Streaming and peer availability are not connected yet.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Return to Movies")
        }
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
