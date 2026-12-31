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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private fun buildBackupText(context: Context): String {
    val sb = StringBuilder()

    val notesRaw = context.getSharedPreferences("personalhub_prefs", Context.MODE_PRIVATE)
        .getString("notes_list", "") ?: ""
    val notes = if (notesRaw.isBlank()) emptyList() else notesRaw.split("\u001E").filter { it.isNotBlank() }
    sb.appendLine("=== QAYDLAR (${notes.size}) ===")
    notes.forEach { sb.appendLine("- $it") }
    sb.appendLine()

    val budgetRaw = context.getSharedPreferences("personalhub_budget", Context.MODE_PRIVATE)
        .getString("expenses_list", "") ?: ""
    val expenses = if (budgetRaw.isBlank()) emptyList() else budgetRaw.split("\u001E").filter { it.isNotBlank() }
    sb.appendLine("=== BYUDJET (${expenses.size}) ===")
    expenses.forEach { row ->
        val parts = row.split("\u001F")
        sb.appendLine("- ${parts.getOrNull(0) ?: ""}: ${parts.getOrNull(1) ?: "0"}")
    }
    sb.appendLine()

    val tasksRaw = context.getSharedPreferences("personalhub_checklist", Context.MODE_PRIVATE)
        .getString("tasks_list", "") ?: ""
    val tasks = if (tasksRaw.isBlank()) emptyList() else tasksRaw.split("\u001E").filter { it.isNotBlank() }
    sb.appendLine("=== RO'YXAT (${tasks.size}) ===")
    tasks.forEach { row ->
        val parts = row.split("\u001F")
        val mark = if (parts.getOrNull(1) == "1") "[x]" else "[ ]"
        sb.appendLine("$mark ${parts.getOrNull(0) ?: ""}")
    }
    sb.appendLine()

    val bmRaw = context.getSharedPreferences("personalhub_bookmarks", Context.MODE_PRIVATE)
        .getString("bookmarks_list", "") ?: ""
    val bms = if (bmRaw.isBlank()) emptyList() else bmRaw.split("\u001E").filter { it.isNotBlank() }
    sb.appendLine("=== HAVOLALAR (${bms.size}) ===")
    bms.forEach { row ->
        val parts = row.split("\u001F")
        sb.appendLine("- ${parts.getOrNull(0) ?: ""}: ${parts.getOrNull(1) ?: ""}")
    }
    sb.appendLine()

    val trRaw = context.getSharedPreferences("personalhub_travel_info", Context.MODE_PRIVATE)
        .getString("travel_entries", "") ?: ""
    val trs = if (trRaw.isBlank()) emptyList() else trRaw.split("\u001E").filter { it.isNotBlank() }
    sb.appendLine("=== SAFAR VA HUJJATLAR (${trs.size}) ===")
    trs.forEach { row ->
        val parts = row.split("\u001F")
        sb.appendLine("- ${parts.getOrNull(0) ?: ""}: ${parts.getOrNull(1) ?: ""}")
    }
    sb.appendLine()

    val camRaw = context.getSharedPreferences("personalhub_cameras", Context.MODE_PRIVATE)
        .getString("cameras_list", "") ?: ""
    val cams = if (camRaw.isBlank()) emptyList() else camRaw.split("\u001E").filter { it.isNotBlank() }
    sb.appendLine("=== KAMERALAR (${cams.size}) ===")
    cams.forEach { row ->
        val parts = row.split("\u001F")
        sb.appendLine("- ${parts.getOrNull(0) ?: ""}: ${parts.getOrNull(1) ?: ""}")
    }

    return sb.toString()
}

@Composable
fun BackupScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var preview by remember { mutableStateOf("Zaxira nusxasi tayyorlanmoqda...") }
    var isLoaded by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        preview = HubBackgroundTasks.runIo(context, ::buildBackupText)
        isLoaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Zaxira nusxa", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Barcha ma’lumotlarni bitta matn qilib nusxalang va saqlab qo‘ying",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (!isRefreshing) {
                        scope.launch {
                            isRefreshing = true
                            try {
                                preview = HubBackgroundTasks.runIo(context, ::buildBackupText)
                            } finally {
                                isRefreshing = false
                            }
                        }
                    }
                },
                enabled = isLoaded && !isRefreshing,
                modifier = Modifier.weight(1f)
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Yangilash")
                }
            }
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(preview))
                    Toast.makeText(context, "Zaxira nusxalandi", Toast.LENGTH_SHORT).show()
                },
                enabled = isLoaded,
                modifier = Modifier.weight(1f)
            ) {
                Text("Nusxalash")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
