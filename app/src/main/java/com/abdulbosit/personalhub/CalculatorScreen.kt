package com.abdulbosit.personalhub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun CalculatorScreen() {
    var tab by remember { mutableIntStateOf(0) } // 0: Oddiy, 1: Foiz / Chegirma

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Vizual banner (rasm o‘rnida toza Compose karta)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tab == 0) Icons.Filled.Calculate else Icons.Filled.Percent,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column {
                    Text(
                        text = "Aqlli Kalkulyator",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (tab == 0) "Tez hisob-kitob" else "Chegirma va foiz hisobi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                label = { Text("Oddiy") }
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                label = { Text("Foiz / Chegirma") }
            )
        }

        if (tab == 0) {
            BasicCalculatorCard()
        } else {
            DiscountCalculatorCard()
        }
    }
}

@Composable
private fun BasicCalculatorCard() {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun inputDigit(d: String) {
        if (resetNext || display == "0") {
            display = if (d == ".") "0." else d
            resetNext = false
        } else if (d == "." && display.contains(".")) {
            return
        } else {
            display += d
        }
    }

    fun applyOp(op: String) {
        val current = display.toDoubleOrNull() ?: 0.0
        if (firstOperand != null && pendingOp != null && !resetNext) {
            val result = calculate(firstOperand!!, current, pendingOp!!)
            display = formatCalc(result)
            firstOperand = result
        } else {
            firstOperand = current
        }
        pendingOp = op
        resetNext = true
    }

    fun equals() {
        val first = firstOperand ?: return
        val op = pendingOp ?: return
        val second = display.toDoubleOrNull() ?: 0.0
        val result = calculate(first, second, op)
        display = formatCalc(result)
        firstOperand = null
        pendingOp = null
        resetNext = true
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    if (pendingOp != null && firstOperand != null) {
                        Text(
                            text = "${formatCalc(firstOperand!!)} $pendingOp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = display,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val rows = listOf(
                listOf("7", "8", "9", "÷"),
                listOf("4", "5", "6", "×"),
                listOf("1", "2", "3", "-"),
                listOf("C", "0", "=", "+")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isAction = key in listOf("÷", "×", "-", "+", "=", "C")
                        val modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                        if (key == "=") {
                            Button(onClick = { equals() }, modifier = modifier) {
                                Text(key, fontWeight = FontWeight.Bold)
                            }
                        } else if (isAction) {
                            OutlinedButton(
                                onClick = {
                                    if (key == "C") {
                                        display = "0"
                                        firstOperand = null
                                        pendingOp = null
                                        resetNext = false
                                    } else {
                                        applyOp(key)
                                    }
                                },
                                modifier = modifier
                            ) {
                                Text(key, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { inputDigit(key) },
                                modifier = modifier
                            ) {
                                Text(key)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(onClick = { inputDigit(".") }) {
                    Text(".")
                }
            }
        }
    }
}

@Composable
private fun DiscountCalculatorCard() {
    var priceText by remember { mutableStateOf("100") }
    var percentText by remember { mutableStateOf("15") }

    val price = priceText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val percent = percentText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val discountAmount = price * (percent / 100.0)
    val finalPrice = (price - discountAmount).coerceAtLeast(0.0)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Boshlang‘ich summa") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = percentText,
                onValueChange = { percentText = it },
                label = { Text("Foiz / Chegirma (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Chegirma miqdori: ${formatCalc(discountAmount)}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yakuniy summa: ${formatCalc(finalPrice)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun calculate(a: Double, b: Double, op: String): Double {
    return when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) 0.0 else a / b
        else -> b
    }
}

private fun formatCalc(value: Double): String {
    return if (value % 1.0 == 0.0) {
        String.format(Locale.US, "%.0f", value)
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}
