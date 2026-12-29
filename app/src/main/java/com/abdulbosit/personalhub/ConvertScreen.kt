package com.abdulbosit.personalhub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

private enum class ConvertMode(val label: String, val unitA: String, val unitB: String) {
    RATE("Kurs", "A", "B"),
    WEIGHT("Og‘irlik", "kg", "g"),
    DISTANCE("Masofa", "km", "m"),
    TEMP("Harorat", "°C", "°F")
}

@Composable
fun ConverterScreen() {
    var mode by remember { mutableStateOf(ConvertMode.RATE) }
    var inputText by remember { mutableStateOf("100") }
    var rateText by remember { mutableStateOf("12800") }
    var reverse by remember { mutableStateOf(false) }

    val value = inputText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val rate = rateText.replace(',', '.').toDoubleOrNull() ?: 0.0

    val (fromLabel, toLabel, result) = when (mode) {
        ConvertMode.RATE -> {
            if (!reverse) {
                Triple("A (valyuta)", "B (kurs ×)", value * rate)
            } else {
                val res = if (rate != 0.0) value / rate else 0.0
                Triple("B (summa)", "A (÷ kurs)", res)
            }
        }
        ConvertMode.WEIGHT -> {
            if (!reverse) Triple("kg", "g", value * 1000.0)
            else Triple("g", "kg", value / 1000.0)
        }
        ConvertMode.DISTANCE -> {
            if (!reverse) Triple("km", "m", value * 1000.0)
            else Triple("m", "km", value / 1000.0)
        }
        ConvertMode.TEMP -> {
            if (!reverse) Triple("°C", "°F", value * 9.0 / 5.0 + 32.0)
            else Triple("°F", "°C", (value - 32.0) * 5.0 / 9.0)
        }
    }

    val formatted = String.format(Locale.US, "%.2f", result)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Konverter", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ConvertMode.entries.forEach { item ->
                FilterChip(
                    selected = mode == item,
                    onClick = {
                        mode = item
                        reverse = false
                    },
                    label = { Text(item.label, maxLines = 1) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Qiymat ($fromLabel)") },
            singleLine = true
        )

        if (mode == ConvertMode.RATE) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = rateText,
                onValueChange = { rateText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kurs (masalan: USD/UZS yoki MYR/UZS)") },
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        FilterChip(
            selected = reverse,
            onClick = { reverse = !reverse },
            label = { Text("Yo‘nalishni almashtirish ($fromLabel ↔ $toLabel)") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Natija ($toLabel)", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
