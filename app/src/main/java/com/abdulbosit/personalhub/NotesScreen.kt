package com.abdulbosit.personalhub

import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.unit.dp

private const val PREFS_NAME = "personalhub_prefs"
private const val NOTES_KEY = "notes_list"
private const val SEP = "\u001E"

private fun loadNotes(context: Context): List<String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val raw = prefs.getString(NOTES_KEY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(SEP).filter { it.isNotBlank() }
}

private fun saveNotes(context: Context, notes: List<String>) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(NOTES_KEY, notes.joinToString(SEP)).apply()
}

@Composable
fun NotesScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val notes = remember { mutableStateListOf<String>() }
    var isLoaded by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        notes.addAll(HubBackgroundTasks.runIo(context, ::loadNotes))
        isLoaded = true
    }

    val filteredNotes by remember {
        derivedStateOf {
            val q = query.trim().lowercase()
            if (q.isEmpty()) notes.toList()
            else notes.filter { it.lowercase().contains(q) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Qaydlar", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Qidirish...") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Yangi qayd...") },
                singleLine = true
            )
            Button(
                onClick = {
                    val text = draft.trim()
                    if (isLoaded && text.isNotEmpty()) {
                        notes.add(0, text)
                        val snapshot = notes.toList()
                        HubBackgroundTasks.persist(context) { saveNotes(it, snapshot) }
                        draft = ""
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
            items(filteredNotes, key = { it }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(item))
                                Toast.makeText(context, "Nusxalandi", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Nusxalash")
                        }
                        IconButton(
                            onClick = {
                                val realIndex = notes.indexOf(item)
                                if (realIndex >= 0) {
                                    notes.removeAt(realIndex)
                                    val snapshot = notes.toList()
                                    HubBackgroundTasks.persist(context) { saveNotes(it, snapshot) }
                                }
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
