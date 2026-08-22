package yud0o0.main.grjschoolapp.tabs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import yud0o0.main.grjschoolapp.AppPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTab(
    onTopicChanged: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    var selectedTopic by remember { mutableStateOf(prefs.savedTopic) }
    var topicMenuExpanded by remember { mutableStateOf(false) }

    val topicsMap = mapOf(
        0 to "Системна",
        -1 to "Темна",
        1 to "Світла"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Налаштування",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        ExposedDropdownMenuBox(
            expanded = topicMenuExpanded,
            onExpandedChange = { topicMenuExpanded = !topicMenuExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = topicsMap[selectedTopic] ?: "Системна",
                onValueChange = {},
                readOnly = true,
                label = { Text("Тема оформлення") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = topicMenuExpanded,
                onDismissRequest = { topicMenuExpanded = false }
            ) {
                topicsMap.forEach { (code, title) ->
                    DropdownMenuItem(
                        text = { Text(title) },
                        onClick = {
                            selectedTopic = code
                            prefs.savedTopic = code
                            onTopicChanged(code)
                            topicMenuExpanded = false
                        }
                    )
                }
            }
        }
    }
}