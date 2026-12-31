package com.abdulbosit.personalhub

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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

private enum class CameraFilter(val label: String, val flag: String? = null) {
    ALL("Barchasi"),
    PIN("Pin", "pin"),
    FAVORITES("Sevimlilar", "fav"),
    BOOKMARKS("Bukmarklar", "bookmark")
}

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
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
}

private fun openCameraMap(context: Context, camera: PublicCamera) {
    val coordinates = "${camera.lat},${camera.lng}"
    val query = Uri.encode("${camera.title}, ${camera.city}")
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$coordinates?q=$coordinates($query)"))
    context.startActivity(intent)
}

@Composable
fun CamerasScreen() {
    val context = LocalContext.current
    val manualCameras = remember { mutableStateListOf<CameraEntry>() }
    val catalog = remember { mutableStateListOf<PublicCamera>() }
    var cameraPrefs by remember { mutableStateOf(CameraPrefs()) }
    var isLoaded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(CameraFilter.ALL) }

    LaunchedEffect(context) {
        val initialState = HubBackgroundTasks.runIo(context) { appContext ->
            Triple(
                loadCameras(appContext),
                CameraCatalogRepository.loadCatalog(appContext),
                CameraCatalogRepository.loadPrefs(appContext)
            )
        }
        manualCameras.addAll(initialState.first)
        catalog.addAll(initialState.second)
        cameraPrefs = initialState.third
        isLoaded = true
    }

    val filteredCameras = CameraCatalogRepository.searchCameras(catalog, searchQuery)
        .filter { camera ->
            val flag = selectedFilter.flag
            flag == null || when (flag) {
                "pin" -> camera.id in cameraPrefs.pin
                "fav" -> camera.id in cameraPrefs.fav
                else -> camera.id in cameraPrefs.bookmark
            }
        }
        .sortedByDescending { it.id in cameraPrefs.pin }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Ochiq kameralar", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Shahar, nom yoki manzil bo‘yicha qidirish") },
            singleLine = true
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CameraFilter.entries.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label) }
                )
            }
        }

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
                        val cleanName = name.trim().ifEmpty { "Kamera ${manualCameras.size + 1}" }
                        manualCameras.add(0, CameraEntry(cleanName, cleanUrl))
                        val snapshot = manualCameras.toList()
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

        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(filteredCameras, key = { _, camera -> camera.id }) { _, camera ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(camera.title, style = MaterialTheme.typography.titleMedium)
                        Text(camera.city, style = MaterialTheme.typography.bodyMedium)
                        Text(camera.address, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${camera.lat},${camera.lng}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(text = camera.streamUrl, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                Triple("pin", "Pin", camera.id in cameraPrefs.pin),
                                Triple("fav", "Sevimli", camera.id in cameraPrefs.fav),
                                Triple("bookmark", "Bukmark", camera.id in cameraPrefs.bookmark)
                            ).forEach { (flag, label, active) ->
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        cameraPrefs = CameraCatalogRepository.toggleFlag(
                                            context,
                                            camera.id,
                                            flag
                                        )
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { openCameraUrl(context, camera.streamUrl) }) {
                                Text("Ochish")
                            }
                            OutlinedButton(onClick = { openCameraMap(context, camera) }) {
                                Text("Xarita")
                            }
                        }
                    }
                }
            }
            itemsIndexed(manualCameras, key = { index, camera -> "${camera.url}-$index" }) { index, camera ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(camera.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = camera.url,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(onClick = { openCameraUrl(context, camera.url) }) {
                            Text("Ochish")
                        }
                        IconButton(
                            onClick = {
                                manualCameras.removeAt(index)
                                val snapshot = manualCameras.toList()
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
