package com.proprietary.p2pmedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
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

        "Newly Added" -> NewlyAddedScreen(
            onBack = { screen = "Home" },
            onMovieSelected = {
                selectedMovie = it
                screen = "Movie Details"
            }
        )

        "Movie Details" -> selectedMovie?.let { movie ->
            MovieDetailsScreen(movie) {
                screen = "Discover Movies"
            }
        } ?: HomeScreen { screen = it }

        else -> HomeScreen { screen = it }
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
        Text(
            "P2P Media",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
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

    LaunchedEffect(searchText, selectedCategory) {
        loading = true
        val genre = selectedCategory.takeUnless { it == "All Movies" }

        when (
            val result = repository.search(
                MovieSearchRequest(
                    query = searchText,
                    genre = genre
                )
            )
        ) {
            is CatalogResult.Success -> movies = result.page.results
            is CatalogResult.Failure -> movies = emptyList()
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(
            "Discover Movies",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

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

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) }
                )
            }
        }

        HorizontalDivider()

        Text(
            "Movie Catalog",
            style = MaterialTheme.typography.titleLarge
        )

        when {
            loading -> CircularProgressIndicator()
            movies.isEmpty() -> Text("No matching movies found.")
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
            "Fictional sample records for development and testing.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun NewlyAddedScreen(
    onBack: () -> Unit,
    onMovieSelected: (Movie) -> Unit
) {
    val repository = remember { SampleMovieCatalogRepository() }
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }

    LaunchedEffect(Unit) {
        val result = repository.search(MovieSearchRequest())
        if (result is CatalogResult.Success) {
            movies = result.page.results.reversed()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(
            "Newly Added",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text("Recently added sample entries in this development catalog.")

        movies.forEach { movie ->
            MovieCard(movie) {
                onMovieSelected(movie)
            }
        }

        Text(
            "Platform addition timestamps and live catalog updates will be connected in a later development phase.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun MovieCard(movie: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MovieArtwork(
                movie = movie,
                modifier = Modifier
                    .width(108.dp)
                    .height(150.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    movie.releaseYear?.toString() ?: "Year unavailable",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    movie.overview ?: "No description available.",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 4
                )

                Text(
                    movie.genres.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    "View Details →",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun MovieArtwork(
    movie: Movie,
    modifier: Modifier = Modifier
) {
    val palettes = listOf(
        listOf(Color(0xFF071B38), Color(0xFF167C9B)),
        listOf(Color(0xFF210D36), Color(0xFF9B315D)),
        listOf(Color(0xFF254A37), Color(0xFFB18A54)),
        listOf(Color(0xFF49301D), Color(0xFFE49B43)),
        listOf(Color(0xFF063C50), Color(0xFF26A5A1)),
        listOf(Color(0xFF211D50), Color(0xFF7168BC))
    )

    val palette = palettes[
        movie.id.filter { it.isDigit() }.toIntOrNull()?.minus(1)
            ?.mod(palettes.size) ?: 0
    ]

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(palette)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height * 0.42f

            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.width * 0.31f,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = 2.dp.toPx())
            )

            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = size.width * 0.20f,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY)
            )

            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = androidx.compose.ui.geometry.Offset(
                    size.width * 0.12f,
                    size.height * 0.76f
                ),
                end = androidx.compose.ui.geometry.Offset(
                    size.width * 0.88f,
                    size.height * 0.76f
                ),
                strokeWidth = 1.dp.toPx()
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.38f))
                .padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                movie.title.uppercase(),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 3
            )
            Text(
                "ORIGINAL SAMPLE ART",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall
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
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back to Movies")
        }

        MovieArtwork(
            movie = movie,
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
        )

        Text(
            movie.title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            movie.releaseYear?.toString() ?: "Release year unavailable",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            movie.genres.joinToString("  •  "),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge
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

        HorizontalDivider()

        Text(
            "Catalog Information",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Catalog provider: ${movie.providerId}")
        Text("Catalog ID: ${movie.id}")
        Text("Artwork: Original locally generated sample design")

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Availability",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Catalog entry: Available")
                Text("Peer sources: Not connected yet")
                Text("Streaming: Not connected yet")
                Text("Downloads: Not connected yet")
            }
        }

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
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
