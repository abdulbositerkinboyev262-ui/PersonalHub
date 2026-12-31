package com.abdulbosit.personalhub

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private const val CAM_PREFS = "personalhub_cameras"
private const val CAM_KEY = "cameras_list"
private const val CAM_SEP = "\u001E"
private const val FIELD_SEP = "\u001F"

data class CameraEntry(val name: String, val url: String)

private fun loadCameras(context: Context): List<CameraEntry> {
    val prefs = context.getSharedPreferences(CAM_PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(CAM_KEY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(CAM_SEP).mapNotNull { row ->
        val parts = row.split(FIELD_SEP)
        if (parts.size >= 2 && parts[1].isNotBlank()) {
            CameraEntry(parts[0].ifBlank { "Kamera" }, parts[1])
        } else null
    }
}

private fun saveCameras(context: Context, list: List<CameraEntry>) {
    val prefs = context.getSharedPreferences(CAM_PREFS, Context.MODE_PRIVATE)
    val encoded = list.joinToString(CAM_SEP) { "${it.name}$FIELD_SEP${it.url}" }
    prefs.edit().putString(CAM_KEY, encoded).apply()
}

private fun openCameraUrl(context: Context, rawUrl: String) {
    val normalized = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
        rawUrl
    } else {
        "https://$rawUrl"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
    context.startActivity(intent)
}

@Composable
fun CamerasScreen() {
    val context = LocalContext.current
    val cameras = remember { mutableStateListOf<CameraEntry>() }
    var isLoaded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        cameras.addAll(HubBackgroundTasks.runIo(context, ::loadCameras))
        isLoaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Ochiq kameralar", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Kamera nomi (masalan: Markaz)") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("https://... havola") },
                singleLine = true
            )
            Button(
                onClick = {
                    val cleanUrl = url.trim()
                    if (isLoaded && cleanUrl.isNotEmpty()) {
                        val cleanName = name.trim().ifEmpty { "Kamera ${cameras.size + 1}" }
                        cameras.add(0, CameraEntry(cleanName, cleanUrl))
                        val snapshot = cameras.toList()
                        HubBackgroundTasks.persist(context) { saveCameras(it, snapshot) }
                        name = ""
                        url = ""
                    }
                },
                enabled = isLoaded
            ) {
                Text("Qo‘shish")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(cameras) { index, cam ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cam.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = cam.url,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(onClick = { openCameraUrl(context, cam.url) }) {
                            Text("Ochish")
                        }
                        IconButton(
                            onClick = {
                                cameras.removeAt(index)
                                val snapshot = cameras.toList()
                                HubBackgroundTasks.persist(context) { saveCameras(it, snapshot) }
                            }
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "O‘chirish")
                        }
                    }
                }
            }
        }
    }
}
