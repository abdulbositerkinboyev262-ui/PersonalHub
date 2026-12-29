package com.abdulbosit.personalhub

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

private enum class AppRoute(val title: String, val icon: ImageVector) {
    HOME("PersonalHub", Icons.Filled.Home),
    NOTES("Qaydlar", Icons.Filled.Edit),
    BUDGET("Byudjet", Icons.Filled.List),
    CHECKLIST("Ro‘yxat", Icons.Filled.CheckBox),
    CONVERTER("Konverter", Icons.Filled.SwapHoriz),
    BOOKMARKS("Havolalar", Icons.Filled.Bookmark),
    TRAVEL("Safar", Icons.Filled.FlightTakeoff),
    BACKUP("Zaxira", Icons.Filled.CloudUpload),
    CAMERAS("Kameralar", Icons.Filled.Videocam)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot() {
    var current by remember { mutableStateOf(AppRoute.HOME) }
    val bottomTabs = listOf(AppRoute.HOME, AppRoute.NOTES, AppRoute.BUDGET)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(current.title) },
                navigationIcon = {
                    if (current != AppRoute.HOME) {
                        IconButton(onClick = { current = AppRoute.HOME }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Asosiyga qaytish")
                        }
                    }
                },
                actions = {
                    if (current != AppRoute.CAMERAS) {
                        IconButton(onClick = { current = AppRoute.CAMERAS }) {
                            Icon(Icons.Filled.Videocam, contentDescription = "Kameralar")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                bottomTabs.forEach { tab ->
                    val selected = current == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { current = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (current) {
                AppRoute.HOME -> HomeDashboard(onOpen = { current = it })
                AppRoute.NOTES -> NotesScreen()
                AppRoute.BUDGET -> BudgetScreen()
                AppRoute.CHECKLIST -> ChecklistScreen()
                AppRoute.CONVERTER -> ConverterScreen()
                AppRoute.BOOKMARKS -> BookmarksScreen()
                AppRoute.TRAVEL -> TravelInfoScreen()
                AppRoute.BACKUP -> BackupScreen()
                AppRoute.CAMERAS -> CamerasScreen()
            }
        }
    }
}

@Composable
private fun HomeDashboard(onOpen: (AppRoute) -> Unit) {
    val context = LocalContext.current

    val notesCount = remember(context) {
        val raw = context.getSharedPreferences("personalhub_prefs", Context.MODE_PRIVATE)
            .getString("notes_list", "") ?: ""
        if (raw.isBlank()) 0 else raw.split("\u001E").count { it.isNotBlank() }
    }

    val budgetTotal = remember(context) {
        val raw = context.getSharedPreferences("personalhub_budget", Context.MODE_PRIVATE)
            .getString("expenses_list", "") ?: ""
        if (raw.isBlank()) 0L else raw.split("\u001E").sumOf { row ->
            row.split("\u001F").getOrNull(1)?.toLongOrNull() ?: 0L
        }
    }

    val (doneTasks, totalTasks) = remember(context) {
        val raw = context.getSharedPreferences("personalhub_checklist", Context.MODE_PRIVATE)
            .getString("tasks_list", "") ?: ""
        if (raw.isBlank()) 0 to 0
        else {
            val rows = raw.split("\u001E").filter { it.isNotBlank() }
            val done = rows.count { it.split("\u001F").getOrNull(1) == "1" }
            done to rows.size
        }
    }

    val bookmarksCount = remember(context) {
        val raw = context.getSharedPreferences("personalhub_bookmarks", Context.MODE_PRIVATE)
            .getString("bookmarks_list", "") ?: ""
        if (raw.isBlank()) 0 else raw.split("\u001E").count { it.isNotBlank() }
    }

    val travelCount = remember(context) {
        val raw = context.getSharedPreferences("personalhub_travel_info", Context.MODE_PRIVATE)
            .getString("travel_entries", "") ?: ""
        if (raw.isBlank()) 0 else raw.split("\u001E").count { it.isNotBlank() }
    }

    val camerasCount = remember(context) {
        val raw = context.getSharedPreferences("personalhub_cameras", Context.MODE_PRIVATE)
            .getString("cameras_list", "") ?: ""
        if (raw.isBlank()) 0 else raw.split("\u001E").count { it.isNotBlank() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Kundalik",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubCard(
                    title = "Qaydlar",
                    value = "$notesCount ta",
                    icon = Icons.Filled.Edit,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.NOTES) }
                )
                HubCard(
                    title = "Byudjet",
                    value = "$budgetTotal",
                    icon = Icons.Filled.List,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.BUDGET) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubCard(
                    title = "Ro‘yxat",
                    value = "$doneTasks / $totalTasks",
                    icon = Icons.Filled.CheckBox,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.CHECKLIST) }
                )
                HubCard(
                    title = "Konverter",
                    value = "Kurs • g/kg",
                    icon = Icons.Filled.SwapHoriz,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.CONVERTER) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Safar va vositalar",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubCard(
                    title = "Havolalar",
                    value = "$bookmarksCount ta",
                    icon = Icons.Filled.Bookmark,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.BOOKMARKS) }
                )
                HubCard(
                    title = "Safar",
                    value = "$travelCount ta",
                    icon = Icons.Filled.FlightTakeoff,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.TRAVEL) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubCard(
                    title = "Kameralar",
                    value = "$camerasCount ta",
                    icon = Icons.Filled.Videocam,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.CAMERAS) }
                )
                HubCard(
                    title = "Zaxira",
                    value = "Export",
                    icon = Icons.Filled.CloudUpload,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpen(AppRoute.BACKUP) }
                )
            }
        }
    }
}

@Composable
private fun HubCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
