package com.abdulbosit.personalhub

import android.content.Context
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

private enum class HubSection(
    val title: String,
    val badge: String,
    val accent: Color,
    val icon: ImageVector
) {
    HOME("PersonalHub", "", Color(0xFF1565C0), Icons.Filled.Shield),
    NOTES("Qaydlar", "Kundalik", Color(0xFF3949AB), Icons.Filled.Description),
    BUDGET("Byudjet", "Moliya", Color(0xFF2E7D32), Icons.Filled.AccountBalanceWallet),
    CHECKLIST("Ro‘yxat", "Vazifa", Color(0xFF00838F), Icons.Filled.CheckBox),
    CONVERTER("Konverter", "Gibrid", Color(0xFF00897B), Icons.Filled.CurrencyExchange),
    LINKS("Havolalar", "Saqlangan", Color(0xFF6D4C41), Icons.Filled.Bookmark),
    TRAVEL("Safar", "Reja", Color(0xFF0277BD), Icons.Filled.FlightTakeoff),
    CAMERAS("Kameralar", "Live", Color(0xFFC62828), Icons.Filled.Videocam),
    BACKUP("Zaxira", "Export", Color(0xFF455A64), Icons.Filled.CloudUpload),
    CALCULATOR("Kalkulyator", "Tezkor", Color(0xFF5E35B1), Icons.Filled.Calculate),
    DATA_LAB("Data Lab", "Analiz", Color(0xFF1E88E5), Icons.Filled.Analytics),
    ARCHIVE("Arxiv", "30 kun", Color(0xFFD84315), Icons.Filled.Archive),
    CS_STUDY("CS Darslik", "Informatika", Color(0xFF1A237E), Icons.Filled.School)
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
    var isUnlocked by remember { mutableStateOf<Boolean?>(null) }
    var isPinActive by remember { mutableStateOf(false) }
    var currentSection by remember { mutableStateOf(HubSection.HOME) }

    LaunchedEffect(context) {
        val securityState = HubBackgroundTasks.runIo(context) { appContext ->
            SecurityHelper.isLockEnabled(appContext) to SecurityHelper.isPinSet(appContext)
        }
        isUnlocked = !securityState.first
        isPinActive = securityState.second
    }

    if (isUnlocked == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (isUnlocked == false) {
        LockScreen(
            isPinSet = isPinActive,
            onUnlocked = {
                isPinActive = true
                isUnlocked = true
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = currentSection.title,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (currentSection != HubSection.HOME) {
                        IconButton(onClick = { currentSection = HubSection.HOME }) {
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
                            if (isPinActive) {
                                HubBackgroundTasks.persist(context) {
                                    SecurityHelper.setLockEnabled(it, true)
                                }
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
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentSection == HubSection.HOME,
                    onClick = { currentSection = HubSection.HOME },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("PersonalHub") }
                )
                NavigationBarItem(
                    selected = currentSection == HubSection.NOTES,
                    onClick = { currentSection = HubSection.NOTES },
                    icon = { Icon(Icons.Filled.Description, contentDescription = null) },
                    label = { Text("Qaydlar") }
                )
                NavigationBarItem(
                    selected = currentSection == HubSection.BUDGET,
                    onClick = { currentSection = HubSection.BUDGET },
                    icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) },
                    label = { Text("Byudjet") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentSection) {
                HubSection.HOME -> RichHomeScreen(
                    context = context,
                    isPinActive = isPinActive,
                    onSelect = { currentSection = it }
                )
                HubSection.NOTES -> NotesScreen()
                HubSection.BUDGET -> BudgetScreen()
                HubSection.CHECKLIST -> ChecklistScreen()
                HubSection.CONVERTER -> ConverterScreen()
                HubSection.LINKS -> BookmarksScreen()
                HubSection.TRAVEL -> TravelInfoScreen()
                HubSection.CAMERAS -> CamerasScreen()
                HubSection.BACKUP -> BackupScreen()
                HubSection.CALCULATOR -> CalculatorScreen()
                HubSection.DATA_LAB -> DataLabScreen()
                HubSection.ARCHIVE -> ArchiveScreen()
                HubSection.CS_STUDY -> CsStudyScreen()
            }
        }
    }
}

@Composable
private fun RichHomeScreen(
    context: Context,
    isPinActive: Boolean,
    onSelect: (HubSection) -> Unit
) {
    var notesCount by remember { mutableStateOf("...") }
    var budgetCount by remember { mutableStateOf("...") }

    LaunchedEffect(context) {
        val counts = HubBackgroundTasks.runIo(context) { appContext ->
            val notesRaw = appContext.getSharedPreferences("personalhub_prefs", Context.MODE_PRIVATE)
                .getString("notes_list", "") ?: ""
            val budgetRaw = appContext.getSharedPreferences("personalhub_budget", Context.MODE_PRIVATE)
                .getString("expenses_list", "") ?: ""
            val noteCount = notesRaw.split("\u001E").count { it.isNotBlank() }
            val expenseCount = budgetRaw.split("\u001E").count { it.isNotBlank() }
            noteCount to expenseCount
        }
        notesCount = "${counts.first} ta"
        budgetCount = "${counts.second}"
    }

    val kundalikItems = listOf(
        HomeTile(HubSection.NOTES, notesCount),
        HomeTile(HubSection.BUDGET, budgetCount),
        HomeTile(HubSection.CHECKLIST, "0 / 1"),
        HomeTile(HubSection.CONVERTER, "Kurs • g/kg")
    )

    val safarItems = listOf(
        HomeTile(HubSection.LINKS, "0 ta"),
        HomeTile(HubSection.TRAVEL, "0 ta"),
        HomeTile(HubSection.CAMERAS, "0 ta"),
        HomeTile(HubSection.BACKUP, "Export")
    )

    val tahlilItems = listOf(
        HomeTile(HubSection.CS_STUDY, "8+ dars"),
        HomeTile(HubSection.DATA_LAB, "Ulush & Outlier"),
        HomeTile(HubSection.CALCULATOR, "Foiz & Chegirma"),
        HomeTile(HubSection.ARCHIVE, "30 kun")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val twoCols = maxWidth >= 360.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HeroBanner(isPinActive = isPinActive) }
            item { SectionLabel("Kundalik") }
            item { TileGrid(items = kundalikItems, twoCols = twoCols, onSelect = onSelect) }
            item { SectionLabel("Safar va vositalar") }
            item { TileGrid(items = safarItems, twoCols = twoCols, onSelect = onSelect) }
            item { SectionLabel("Tahlil va xavfsizlik") }
            item { TileGrid(items = tahlilItems, twoCols = twoCols, onSelect = onSelect) }
        }
    }
}

private data class HomeTile(val section: HubSection, val metric: String)

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun HeroBanner(isPinActive: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF0F2942), Color(0xFF1E5B8A), Color(0xFF00897B))
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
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
                text = "Kundalik, safar va tahlil modullari bitta joyda.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun TileGrid(
    items: List<HomeTile>,
    twoCols: Boolean,
    onSelect: (HubSection) -> Unit
) {
    val rows = if (twoCols) items.chunked(2) else items.map { listOf(it) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { tile ->
                    StyledTileCard(
                        tile = tile,
                        onClick = { onSelect(tile.section) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (twoCols && row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StyledTileCard(
    tile: HomeTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val section = tile.section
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(section.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = null,
                        tint = section.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (section.badge.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = section.accent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = section.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = section.accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tile.metric,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = section.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
