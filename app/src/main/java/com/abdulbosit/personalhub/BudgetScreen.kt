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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private const val BUDGET_PREFS = "personalhub_budget"
private const val BUDGET_KEY = "expenses_list"
private const val ROW_SEP = "\u001E"
private const val COL_SEP = "\u001F"

data class ExpenseItem(val label: String, val amount: Long)

private fun loadExpenses(context: Context): List<ExpenseItem> {
    val prefs = context.getSharedPreferences(BUDGET_PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(BUDGET_KEY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(ROW_SEP).mapNotNull { row ->
        val parts = row.split(COL_SEP)
        val amt = parts.getOrNull(1)?.toLongOrNull()
        if (parts.isNotEmpty() && amt != null) {
            ExpenseItem(parts[0].ifBlank { "Xarajat" }, amt)
        } else null
    }
}

private fun saveExpenses(context: Context, list: List<ExpenseItem>) {
    val prefs = context.getSharedPreferences(BUDGET_PREFS, Context.MODE_PRIVATE)
    val encoded = list.joinToString(ROW_SEP) { "${it.label}$COL_SEP${it.amount}" }
    prefs.edit().putString(BUDGET_KEY, encoded).apply()
}

@Composable
fun BudgetScreen() {
    val context = LocalContext.current
    val items = remember { mutableStateListOf<ExpenseItem>() }
    var isLoaded by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        items.addAll(HubBackgroundTasks.runIo(context, ::loadExpenses))
        isLoaded = true
    }

    val total by remember { derivedStateOf { items.sumOf { it.amount } } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Byudjet", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(6.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Jami xarajat:", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Nima uchun (masalan: Tushlik, SIM)") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Summa (raqam)") },
                singleLine = true
            )
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull()
                    if (isLoaded && amt != null && amt > 0) {
                        val cleanLabel = label.trim().ifEmpty { "Xarajat" }
                        items.add(0, ExpenseItem(cleanLabel, amt))
                        val snapshot = items.toList()
                        HubBackgroundTasks.persist(context) { saveExpenses(it, snapshot) }
                        label = ""
                        amountText = ""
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
                            Text("${item.amount}", style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(
                            onClick = {
                                items.removeAt(index)
                                val snapshot = items.toList()
                                HubBackgroundTasks.persist(context) { saveExpenses(it, snapshot) }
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
