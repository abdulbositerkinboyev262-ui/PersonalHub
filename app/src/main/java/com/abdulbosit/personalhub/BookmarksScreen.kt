package com.abdulbosit.personalhub

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private const val BM_PREFS = "personalhub_bookmarks"
private const val BM_KEY = "bookmarks_list"
private const val BM_ROW_SEP = "\u001E"
private const val BM_COL_SEP = "\u001F"

data class BookmarkItem(val title: String, val url: String)

private fun loadBookmarks(context: Context): List<BookmarkItem> {
    val prefs = context.getSharedPreferences(BM_PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(BM_KEY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(BM_ROW_SEP).mapNotNull { row ->
        val parts = row.split(BM_COL_SEP)
        if (parts.size >= 2 && parts[1].isNotBlank()) {
            BookmarkItem(parts[0].ifBlank { "Havola" }, parts[1])
        } else null
    }
}

private fun saveBookmarks(context: Context, list: List<BookmarkItem>) {
    val prefs = context.getSharedPreferences(BM_PREFS, Context.MODE_PRIVATE)
    val encoded = list.joinToString(BM_ROW_SEP) { "${it.title}$BM_COL_SEP${it.url}" }
    prefs.edit().putString(BM_KEY, encoded).apply()
}

private fun openBookmark(context: Context, rawUrl: String) {
    val normalized = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
        rawUrl
    } else {
        "https://$rawUrl"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    } catch (_: Exception) {
        Toast.makeText(context, "Havolani ochib bo‘lmadi", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun BookmarksScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val bookmarks = remember { mutableStateListOf<BookmarkItem>() }
    var isLoaded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        bookmarks.addAll(HubBackgroundTasks.runIo(context, ::loadBookmarks))
        isLoaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Tezkor havolalar", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Nomi (masalan: Tarjimon, Hujjat)") },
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
                placeholder = { Text("https://...") },
                singleLine = true
            )
            Button(
                onClick = {
                    val cleanUrl = url.trim()
                    if (isLoaded && cleanUrl.isNotEmpty()) {
                        val cleanTitle = title.trim().ifEmpty { "Havola ${bookmarks.size + 1}" }
                        bookmarks.add(0, BookmarkItem(cleanTitle, cleanUrl))
                        val snapshot = bookmarks.toList()
                        HubBackgroundTasks.persist(context) { saveBookmarks(it, snapshot) }
                        title = ""
                        url = ""
                    }
                },
                enabled = isLoaded
            ) {
                Text("Saqlash")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(bookmarks) { index, item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = item.url,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(onClick = { openBookmark(context, item.url) }) {
                            Text("Ochish")
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(item.url))
                                Toast.makeText(context, "Havola nusxalandi", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Nusxalash")
                        }
                        IconButton(
                            onClick = {
                                bookmarks.removeAt(index)
                                val snapshot = bookmarks.toList()
                                HubBackgroundTasks.persist(context) { saveBookmarks(it, snapshot) }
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
