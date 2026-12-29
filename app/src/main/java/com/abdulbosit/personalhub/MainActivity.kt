package com.abdulbosit.personalhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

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

private enum class AppSection(val label: String, val icon: ImageVector) {
    NOTES("Qayd", Icons.Filled.Edit),
    BUDGET("Byudjet", Icons.Filled.List),
    CHECKLIST("Ro‘yxat", Icons.Filled.CheckBox),
    CONVERTER("Kurs", Icons.Filled.SwapHoriz),
    CAMERAS("Kamera", Icons.Filled.Videocam)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot() {
    val bottomSections = listOf(
        AppSection.NOTES,
        AppSection.BUDGET,
        AppSection.CHECKLIST,
        AppSection.CONVERTER
    )
    var current by remember { mutableStateOf(AppSection.NOTES) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PersonalHub") },
                actions = {
                    IconButton(onClick = { current = AppSection.CAMERAS }) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "Kameralar"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                bottomSections.forEach { section ->
                    NavigationBarItem(
                        selected = current == section,
                        onClick = { current = section },
                        icon = { Icon(section.icon, contentDescription = section.label) },
                        label = { Text(section.label, maxLines = 1) }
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
                AppSection.NOTES -> NotesScreen()
                AppSection.BUDGET -> BudgetScreen()
                AppSection.CHECKLIST -> ChecklistScreen()
                AppSection.CONVERTER -> ConverterScreen()
                AppSection.CAMERAS -> CamerasScreen()
            }
        }
    }
}

