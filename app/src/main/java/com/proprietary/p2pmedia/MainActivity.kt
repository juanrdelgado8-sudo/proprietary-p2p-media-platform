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

    when (screen) {
        "Discover Movies" -> DiscoverMoviesScreen {
            screen = "Home"
        }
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
fun DiscoverMoviesScreen(onBack: () -> Unit) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All Movies") }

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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(
            "Discover Movies",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            "Find movies available through the platform's catalog.",
            style = MaterialTheme.typography.bodyLarge
        )

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search movies") },
            placeholder = { Text("Enter a movie title") },
            singleLine = true
        )

        Text("Browse Categories", style = MaterialTheme.typography.titleMedium)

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

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Catalog connection required",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "The discovery screen is ready. " +
                    "The next development step is connecting a movie metadata " +
                    "provider so searches, movie details, posters, and catalog " +
                    "results can load."
                )

                Text(
                    "Selected category: $selectedCategory",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (searchText.isNotBlank()) {
                    Text("Search: $searchText")
                }
            }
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
