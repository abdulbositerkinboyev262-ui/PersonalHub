package com.abdulbosit.personalhub

import android.content.Context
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
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

private const val CHECK_PREFS = "personalhub_checklist"
private const val CHECK_KEY = "tasks_list"
private const val TASK_ROW_SEP = "\u001E"
private const val TASK_COL_SEP = "\u001F"

data class TaskItem(val title: String, val done: Boolean)

private fun loadTasks(context: Context): List<TaskItem> {
    val prefs = context.getSharedPreferences(CHECK_PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(CHECK_KEY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(TASK_ROW_SEP).mapNotNull { row ->
        val parts = row.split(TASK_COL_SEP)
        if (parts.isNotEmpty() && parts[0].isNotBlank()) {
            TaskItem(parts[0], parts.getOrNull(1) == "1")
        } else null
    }
}

private fun saveTasks(context: Context, list: List<TaskItem>) {
    val prefs = context.getSharedPreferences(CHECK_PREFS, Context.MODE_PRIVATE)
    val encoded = list.joinToString(TASK_ROW_SEP) { "${it.title}$TASK_COL_SEP${if (it.done) "1" else "0"}" }
    prefs.edit().putString(CHECK_KEY, encoded).apply()
}

@Composable
fun ChecklistScreen() {
    val context = LocalContext.current
    val tasks = remember { mutableStateListOf<TaskItem>() }
    var isLoaded by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        tasks.addAll(HubBackgroundTasks.runIo(context, ::loadTasks))
        isLoaded = true
    }

    val doneCount by remember { derivedStateOf { tasks.count { it.done } } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Checklist", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Bajarilgan: $doneCount / ${tasks.size}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Yangi vazifa...") },
                singleLine = true
            )
            Button(
                onClick = {
                    val text = draft.trim()
                    if (isLoaded && text.isNotEmpty()) {
                        tasks.add(0, TaskItem(text, false))
                        val snapshot = tasks.toList()
                        HubBackgroundTasks.persist(context) { saveTasks(it, snapshot) }
                        draft = ""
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
            itemsIndexed(tasks) { index, item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.done,
                            onCheckedChange = { checked ->
                                tasks[index] = item.copy(done = checked)
                                val snapshot = tasks.toList()
                                HubBackgroundTasks.persist(context) { saveTasks(it, snapshot) }
                            }
                        )
                        Text(
                            text = item.title,
                            modifier = Modifier.weight(1f),
                            textDecoration = if (item.done) TextDecoration.LineThrough else null
                        )
                        IconButton(
                            onClick = {
                                tasks.removeAt(index)
                                val snapshot = tasks.toList()
                                HubBackgroundTasks.persist(context) { saveTasks(it, snapshot) }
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
