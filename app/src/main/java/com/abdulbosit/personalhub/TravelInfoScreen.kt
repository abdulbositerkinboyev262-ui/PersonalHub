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
import androidx.compose.foundation.lazy.itemsIndexed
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

private const val TR_PREFS = "personalhub_travel_info"
private const val TR_KEY = "travel_entries"
private const val TR_ROW_SEP = "\u001E"
private const val TR_COL_SEP = "\u001F"

data class TravelInfoItem(val label: String, val value: String)

private fun loadTravelInfo(context: Context): List<TravelInfoItem> {
    val prefs = context.getSharedPreferences(TR_PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(TR_KEY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(TR_ROW_SEP).mapNotNull { row ->
        val parts = row.split(TR_COL_SEP)
        if (parts.size >= 2 && parts[1].isNotBlank()) {
            TravelInfoItem(parts[0].ifBlank { "Ma’lumot" }, parts[1])
        } else null
    }
}

private fun saveTravelInfo(context: Context, list: List<TravelInfoItem>) {
    val prefs = context.getSharedPreferences(TR_PREFS, Context.MODE_PRIVATE)
    val encoded = list.joinToString(TR_ROW_SEP) { "${it.label}$TR_COL_SEP${it.value}" }
    prefs.edit().putString(TR_KEY, encoded).apply()
}

@Composable
fun TravelInfoScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val items = remember { mutableStateListOf<TravelInfoItem>() }
    var isLoaded by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        items.addAll(HubBackgroundTasks.runIo(context, ::loadTravelInfo))
        isLoaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Safar va hujjatlar", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Manzil, raqam, reys yoki eslatmalarni saqlab tez nusxalang",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Nomi (masalan: Yotoqxona manzili, Reys)") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Qiymat / raqam / manzil") },
                singleLine = true
            )
            Button(
                onClick = {
                    val cleanVal = value.trim()
                    if (isLoaded && cleanVal.isNotEmpty()) {
                        val cleanLabel = label.trim().ifEmpty { "Ma’lumot" }
                        items.add(0, TravelInfoItem(cleanLabel, cleanVal))
                        val snapshot = items.toList()
                        HubBackgroundTasks.persist(context) { saveTravelInfo(it, snapshot) }
                        label = ""
                        value = ""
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
            itemsIndexed(items) { index, item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.label, style = MaterialTheme.typography.titleMedium)
                            Text(item.value, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(item.value))
                                Toast.makeText(context, "Nusxalandi", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Nusxalash")
                        }
                        IconButton(
                            onClick = {
                                items.removeAt(index)
                                val snapshot = items.toList()
                                HubBackgroundTasks.persist(context) { saveTravelInfo(it, snapshot) }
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
