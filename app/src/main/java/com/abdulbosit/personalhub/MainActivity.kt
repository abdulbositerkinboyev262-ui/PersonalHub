package com.abdulbosit.personalhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class HubRoute(
    val title: String,
    val subtitle: String,
    val badge: String,
    val accent: Color,
    val icon: ImageVector
) {
    HOME(
        title = "PersonalHub",
        subtitle = "Asosiy menyu",
        badge = "",
        accent = Color(0xFF1565C0),
        icon = Icons.Filled.Shield
    ),
    CONVERTER(
        title = "Konverter",
        subtitle = "$ Valyuta (online/kesh) va g ↔ kg",
        badge = "Gibrid",
        accent = Color(0xFF00897B),
        icon = Icons.Filled.CurrencyExchange
    ),
    CALCULATOR(
        title = "Kalkulyator",
        subtitle = "Oddiy hisob va foiz / chegirma",
        badge = "Tezkor",
        accent = Color(0xFF5E35B1),
        icon = Icons.Filled.Calculate
    ),
    DATA_LAB(
        title = "Data Lab",
        subtitle = "Byudjet tahlili, ulush, outlier va test",
        badge = "Analiz",
        accent = Color(0xFF1E88E5),
        icon = Icons.Filled.Analytics
    ),
    ARCHIVE(
        title = "Arxiv",
        subtitle = "30 kunlik kutish va tiklash",
        badge = "30 kun",
        accent = Color(0xFFD84315),
        icon = Icons.Filled.Archive
    )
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
                title = {
                    Text(
                        text = currentRoute.title,
                        fontWeight = FontWeight.Bold
                    )
                },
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
                            }
                            isUnlocked = false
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRoute) {
                HubRoute.HOME -> HomeMenu(
                    isPinActive = SecurityHelper.isPinSet(context),
                    onSelect = { currentRoute = it }
                )
                HubRoute.CONVERTER -> ConverterScreen()
                HubRoute.CALCULATOR -> CalculatorScreen()
                HubRoute.DATA_LAB -> DataLabScreen()
                HubRoute.ARCHIVE -> ArchiveScreen()
            }
        }
    }
}

@Composable
private fun HomeMenu(
    isPinActive: Boolean,
    onSelect: (HubRoute) -> Unit
) {
    val cards = listOf(
        HubRoute.CONVERTER,
        HubRoute.CALCULATOR,
        HubRoute.DATA_LAB,
        HubRoute.ARCHIVE
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useTwoColumns = maxWidth >= 600.dp
        val rows = if (useTwoColumns) cards.chunked(2) else cards.map { listOf(it) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HeroBanner(isPinActive = isPinActive)
            }

            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { route ->
                        ModuleCard(
                            route = route,
                            onClick = { onSelect(route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (useTwoColumns && rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(isPinActive: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF0F2942),
                        Color(0xFF1E5B8A),
                        Color(0xFF00897B)
                    )
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isPinActive) "PIN himoya faol" else "Offline-first markaz",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Text(
                text = "Shaxsiy ish maydoni",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Valyuta, hisob-kitob, tahlil va arxiv bitta joyda.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ModuleCard(
    route: HubRoute,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(route.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = route.icon,
                    contentDescription = null,
                    tint = route.accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = route.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (route.badge.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = route.accent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = route.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = route.accent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = route.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
