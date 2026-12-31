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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class CurrencyCode(val code: String, val symbol: String) {
    USD("USD", "$"),
    UZS("UZS", "so‘m"),
    MYR("MYR", "RM"),
    RUB("RUB", "₽")
}

private const val CONVERTER_PREFS = "personalhub_converter"
private const val RATES_API_URL = "https://open.er-api.com/v6/latest/USD"

@Composable
fun ConverterScreen() {
    var mode by remember { mutableIntStateOf(0) } // 0: Valyuta, 1: g / kg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Konverter",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("$ Valyuta") }
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("g ↔ kg") }
            )
        }

        if (mode == 0) {
            CurrencyConverterCard()
        } else {
            WeightConverterCard()
        }
    }
}

@Composable
private fun CurrencyConverterCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences(CONVERTER_PREFS, Context.MODE_PRIVATE)
    }

    var fromCurrency by remember { mutableStateOf(CurrencyCode.USD) }
    var toCurrency by remember { mutableStateOf(CurrencyCode.UZS) }
    var amountText by remember { mutableStateOf("100") }

    var perUsdRates by remember {
        mutableStateOf(
            mapOf(
                CurrencyCode.USD to 1.0,
                CurrencyCode.UZS to prefs.getFloat("rate_uzs_per_usd", 12800f).toDouble(),
                CurrencyCode.MYR to prefs.getFloat("rate_myr_per_usd", 4.45f).toDouble(),
                CurrencyCode.RUB to prefs.getFloat("rate_rub_per_usd", 100f).toDouble()
            )
        )
    }

    var lastUpdated by remember {
        mutableStateOf(prefs.getString("rates_updated_at", "Saqlangan kurs") ?: "Saqlangan kurs")
    }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }

    fun fetchOnlineRates(showFeedback: Boolean) {
        scope.launch {
            isLoading = true
            if (showFeedback) statusMessage = ""
            val result = withContext(Dispatchers.IO) {
                fetchUsdRatesFromNetwork()
            }
            isLoading = false
            if (result != null) {
                perUsdRates = result
                val now = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
                lastUpdated = "Online: $now"
                prefs.edit()
                    .putFloat("rate_uzs_per_usd", (result[CurrencyCode.UZS] ?: 12800.0).toFloat())
                    .putFloat("rate_myr_per_usd", (result[CurrencyCode.MYR] ?: 4.45).toFloat())
                    .putFloat("rate_rub_per_usd", (result[CurrencyCode.RUB] ?: 100.0).toFloat())
                    .putString("rates_updated_at", lastUpdated)
                    .apply()
                if (showFeedback) statusMessage = "Kurslar yangilandi"
            } else if (showFeedback) {
                statusMessage = "Internet yo‘q — oxirgi saqlangan kurs ishlayapti"
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchOnlineRates(showFeedback = false)
    }

    var rateInput by remember(fromCurrency, toCurrency, perUsdRates) {
        val rate = crossRate(fromCurrency, toCurrency, perUsdRates)
        mutableStateOf(formatNumber(rate))
    }

    val amount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val currentRate = rateInput.replace(",", ".").toDoubleOrNull()
        ?: crossRate(fromCurrency, toCurrency, perUsdRates)
    val converted = amount * currentRate

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Valyuta oynasi ($)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = lastUpdated,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { fetchOnlineRates(showFeedback = true) },
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 4.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.padding(2.dp))
                    Text("Yangila")
                }
            }

            Text("Qaysi valyutadan:", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyCode.entries.forEach { code ->
                    FilterChip(
                        selected = fromCurrency == code,
                        onClick = { fromCurrency = code },
                        label = { Text("${code.symbol} ${code.code}") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Qaysi valyutaga:", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(
                    onClick = {
                        val temp = fromCurrency
                        fromCurrency = toCurrency
                        toCurrency = temp
                    }
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null)
                    Spacer(modifier = Modifier.padding(2.dp))
                    Text("Almashtir")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyCode.entries.forEach { code ->
                    FilterChip(
                        selected = toCurrency == code,
                        onClick = { toCurrency = code },
                        label = { Text("${code.symbol} ${code.code}") }
                    )
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Miqdor (${fromCurrency.symbol})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = rateInput,
                onValueChange = {
                    rateInput = it
                    statusMessage = ""
                },
                label = { Text("Kurs: 1 ${fromCurrency.code} = ? ${toCurrency.code}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val newRate = rateInput.replace(",", ".").toDoubleOrNull()
                    if (newRate != null && newRate > 0.0) {
                        val updated = perUsdRates.toMutableMap()
                        if (fromCurrency == CurrencyCode.USD && toCurrency != CurrencyCode.USD) {
                            updated[toCurrency] = newRate
                            savePerUsd(prefs, toCurrency, newRate)
                        } else if (toCurrency == CurrencyCode.USD && fromCurrency != CurrencyCode.USD) {
                            val perUsd = 1.0 / newRate
                            updated[fromCurrency] = perUsd
                            savePerUsd(prefs, fromCurrency, perUsd)
                        } else {
                            val fromPerUsd = updated[fromCurrency] ?: 1.0
                            val toPerUsd = fromPerUsd * newRate
                            updated[toCurrency] = toPerUsd
                            savePerUsd(prefs, toCurrency, toPerUsd)
                        }
                        perUsdRates = updated
                        lastUpdated = "Qo‘lda saqlangan"
                        prefs.edit().putString("rates_updated_at", lastUpdated).apply()
                        statusMessage = "Kurs keshga saqlandi"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kursni qo‘lda saqlash")
            }

            if (statusMessage.isNotBlank()) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Natija",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrencyOutput(converted, toCurrency),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightConverterCard() {
    var gramsText by remember { mutableStateOf("1000") }
    var kgText by remember { mutableStateOf("1") }
    var lastEdited by remember { mutableIntStateOf(0) } // 0: g -> kg, 1: kg -> g

    val gramsValue = if (lastEdited == 0) {
        gramsText.replace(",", ".").toDoubleOrNull() ?: 0.0
    } else {
        (kgText.replace(",", ".").toDoubleOrNull() ?: 0.0) * 1000.0
    }

    val kgValue = if (lastEdited == 1) {
        kgText.replace(",", ".").toDoubleOrNull() ?: 0.0
    } else {
        (gramsText.replace(",", ".").toDoubleOrNull() ?: 0.0) / 1000.0
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Og‘irlik oynasi (g ↔ kg)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = if (lastEdited == 0) gramsText else formatNumber(gramsValue),
                onValueChange = {
                    gramsText = it
                    lastEdited = 0
                },
                label = { Text("Gramm (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = if (lastEdited == 1) kgText else formatNumber(kgValue),
                onValueChange = {
                    kgText = it
                    lastEdited = 1
                },
                label = { Text("Kilogramm (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(100, 250, 500, 1000).forEach { g ->
                    OutlinedButton(
                        onClick = {
                            gramsText = g.toString()
                            lastEdited = 0
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("${g}g")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${formatNumber(gramsValue)} g  =  ${formatNumber(kgValue)} kg",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun fetchUsdRatesFromNetwork(): Map<CurrencyCode, Double>? {
    return try {
        val conn = (URL(RATES_API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
        }
        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
            conn.disconnect()
            return null
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()

        val rates = JSONObject(body).optJSONObject("rates") ?: return null
        val uzs = rates.optDouble("UZS", -1.0)
        val myr = rates.optDouble("MYR", -1.0)
        val rub = rates.optDouble("RUB", -1.0)
        if (uzs <= 0.0 || myr <= 0.0 || rub <= 0.0) return null

        mapOf(
            CurrencyCode.USD to 1.0,
            CurrencyCode.UZS to uzs,
            CurrencyCode.MYR to myr,
            CurrencyCode.RUB to rub
        )
    } catch (_: Exception) {
        null
    }
}

private fun savePerUsd(prefs: android.content.SharedPreferences, code: CurrencyCode, perUsd: Double) {
    val key = when (code) {
        CurrencyCode.UZS -> "rate_uzs_per_usd"
        CurrencyCode.MYR -> "rate_myr_per_usd"
        CurrencyCode.RUB -> "rate_rub_per_usd"
        CurrencyCode.USD -> return
    }
    prefs.edit().putFloat(key, perUsd.toFloat()).apply()
}

private fun crossRate(
    from: CurrencyCode,
    to: CurrencyCode,
    perUsdRates: Map<CurrencyCode, Double>
): Double {
    if (from == to) return 1.0
    val fromPerUsd = perUsdRates[from] ?: 1.0
    val toPerUsd = perUsdRates[to] ?: 1.0
    return if (fromPerUsd == 0.0) 1.0 else toPerUsd / fromPerUsd
}

private fun formatCurrencyOutput(value: Double, code: CurrencyCode): String {
    val formatted = formatNumber(value)
    return when (code) {
        CurrencyCode.USD -> "$$formatted"
        CurrencyCode.UZS -> "$formatted so‘m"
        CurrencyCode.MYR -> "RM $formatted"
        CurrencyCode.RUB -> "$formatted ₽"
    }
}

private fun formatNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        String.format(Locale.US, "%.0f", value)
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}
