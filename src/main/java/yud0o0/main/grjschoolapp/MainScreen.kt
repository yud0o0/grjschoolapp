package yud0o0.main.grjschoolapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import yud0o0.main.grjschoolapp.tabs.GeneratorTab
import yud0o0.main.grjschoolapp.tabs.ScheduleTab
import yud0o0.main.grjschoolapp.tabs.SettingsTab
import yud0o0.main.grjschoolapp.tabs.note.NotesTab

sealed class Screen(val route: String, val title: String, val icon: ImageVector ) {
    object Schedule : Screen("schedule", "Розклад", Icons.Default.DateRange)
    object Generator : Screen("generator", "Генератор", Icons.Default.Build)
    object Notes : Screen("notes", "Нотатки", Icons.Default.Edit)
    object Settings : Screen("settings", "Налаштування", Icons.Default.Settings)
}

@Composable
fun MainScreen(onTopicChanged: (Int) -> Unit = {}) {
    var selectedTab by remember { mutableStateOf(0) }
    val items = listOf(
        Screen.Schedule,
        Screen.Generator,
        Screen.Notes,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> ScheduleTab()
                1 -> GeneratorTab()
                2 -> NotesTab()
                3 -> SettingsTab(onTopicChanged = onTopicChanged)
            }
        }
    }
}