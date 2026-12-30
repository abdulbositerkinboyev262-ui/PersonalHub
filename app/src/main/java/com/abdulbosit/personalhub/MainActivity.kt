package com.abdulbosit.personalhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class HubRoute(val title: String, val subtitle: String) {
    HOME("PersonalHub", "Asosiy menyu"),
    CONVERTER("Konverter", "$ Valyuta (online/kesh) va g ↔ kg"),
    CALCULATOR("Kalkulyator", "Oddiy hisob va foiz / chegirma"),
    DATA_LAB("Data Lab", "Byudjet tahlili, ulush, outlier va test"),
    ARCHIVE("Arxiv", "30 kunlik kutish va tiklash")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PersonalHubApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalHubApp() {
    val context = LocalContext.current
    var isUnlocked by remember { mutableStateOf(!SecurityHelper.isLockEnabled(context)) }
    var currentRoute by remember { mutableStateOf(HubRoute.HOME) }

    if (!isUnlocked) {
        LockScreen(onUnlocked = { isUnlocked = true })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentRoute.title) },
                navigationIcon = {
                    if (currentRoute != HubRoute.HOME) {
                        IconButton(onClick = { currentRoute = HubRoute.HOME }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Orqaga"
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (SecurityHelper.isPinSet(context)) {
                                SecurityHelper.setLockEnabled(context, true)
                                isUnlocked = false
                            } else {
                                isUnlocked = false
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Qulflash"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRoute) {
                HubRoute.HOME -> HomeMenu(onSelect = { currentRoute = it })
                HubRoute.CONVERTER -> ConverterScreen()
                HubRoute.CALCULATOR -> CalculatorScreen()
                HubRoute.DATA_LAB -> DataLabScreen()
                HubRoute.ARCHIVE -> ArchiveScreen()
            }
        }
    }
}

@Composable
private fun HomeMenu(onSelect: (HubRoute) -> Unit) {
    val cards = listOf(
        HubRoute.CONVERTER,
        HubRoute.CALCULATOR,
        HubRoute.DATA_LAB,
        HubRoute.ARCHIVE
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cards) { route ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(route) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = route.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = route.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
