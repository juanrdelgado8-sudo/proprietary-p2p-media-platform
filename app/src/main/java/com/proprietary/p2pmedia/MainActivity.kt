package com.proprietary.p2pmedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
                    MediaPlatformHome()
                }
            }
        }
    }
}

@Composable
fun MediaPlatformHome() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "P2P Media",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Discover, organize, and share authorized media.",
            style = MaterialTheme.typography.bodyLarge
        )

        FeatureCard(
            title = "Discover Movies",
            description = "Explore the platform's movie catalog."
        )

        FeatureCard(
            title = "Newly Added",
            description = "See movies newly available from platform peers."
        )

        FeatureCard(
            title = "My Media",
            description = "Manage files you choose to share."
        )

        FeatureCard(
            title = "Transfers",
            description = "View your incoming and outgoing transfers."
        )

        FeatureCard(
            title = "Connected Devices",
            description = "Prepare for nearby and internet peer connections."
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
