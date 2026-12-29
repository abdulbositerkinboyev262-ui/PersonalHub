package com.abdulbosit.personalhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

sealed class AppTab(val title: String, val icon: ImageVector) {
    object Notes : AppTab("Qaydlar", Icons.Filled.Edit)
    object DataAnalytics : AppTab("Analytics", Icons.Filled.List)
    object Cameras : AppTab("Kameralar", Icons.Filled.Info)
}

@Composable
fun AppRoot() {
    val tabs = listOf(AppTab.Notes, AppTab.DataAnalytics, AppTab.Cameras)
    var selected by remember { mutableStateOf<AppTab>(AppTab.Notes) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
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
            when (selected) {
                AppTab.Notes -> NotesScreen()
                AppTab.DataAnalytics -> ComingSoonScreen("Data Analytics")
                AppTab.Cameras -> ComingSoonScreen("Ochiq kameralar")
            }
        }
    }
}

@Composable
fun ComingSoonScreen(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$name — tez orada")
    }
}
