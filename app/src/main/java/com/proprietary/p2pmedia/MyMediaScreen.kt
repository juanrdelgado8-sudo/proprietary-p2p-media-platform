package com.proprietary.p2pmedia

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private const val MEDIA_PREFS = "p2p_media_library"
private const val MEDIA_URIS = "selected_media_uris"

@Composable
fun MyMediaScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(MEDIA_PREFS, android.content.Context.MODE_PRIVATE)
    }
    val selectedUris = remember {
        mutableStateListOf<String>().apply {
            addAll(preferences.getStringSet(MEDIA_URIS, emptySet()) ?: emptySet())
        }
    }
    fun saveSelections() {
        preferences.edit().putStringSet(MEDIA_URIS, selectedUris.toSet()).apply()
    }
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) { }
            if (!selectedUris.contains(uri.toString())) selectedUris.add(uri.toString())
        }
        saveSelections()
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back") }
        Text("My Media", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Choose the photos, videos, and audio files you want this app to manage. Nothing is shared automatically.")
        Button(onClick = { picker.launch(arrayOf("image/*", "video/*", "audio/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text("＋ Add Media from Phone")
        }
        HorizontalDivider()
        Text("Selected Media (${selectedUris.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (selectedUris.isEmpty()) {
            Text("Your library is empty. Select Add Media from Phone to choose files.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(selectedUris.toList(), key = { it }) { uriString ->
                    val uri = Uri.parse(uriString)
                    val details = readMediaDetails(context.contentResolver, uri)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(details.first, fontWeight = FontWeight.Bold)
                                Text(details.second, style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = {
                                selectedUris.remove(uriString)
                                try { context.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { }
                                saveSelections()
                            }) { Text("Remove") }
                        }
                    }
                }
            }
        }
        Text("Your selections are stored privately on this device. Selecting a file does not upload or share it.", style = MaterialTheme.typography.bodySmall)
    }
}

private fun readMediaDetails(resolver: android.content.ContentResolver, uri: Uri): Pair<String, String> {
    var name = "Media file"
    var size = "File information unavailable"
    return try {
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = formatMediaSize(cursor.getLong(sizeIndex))
            }
        }
        Pair(name, size)
    } catch (_: Exception) { Pair(name, size) }
}

private fun formatMediaSize(bytes: Long): String {
    if (bytes < 0L) return "Size unavailable"
    val megabytes = bytes / (1024.0 * 1024.0)
    return if (megabytes >= 1024.0) String.format("%.2f GB", megabytes / 1024.0)
    else String.format("%.1f MB", megabytes)
}
