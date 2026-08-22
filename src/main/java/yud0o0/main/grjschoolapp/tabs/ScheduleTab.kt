package yud0o0.main.grjschoolapp.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import yud0o0.main.grjschoolapp.AppPreferences
import yud0o0.main.grjschoolapp.scheduletools.ScheduleCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleTab() {
    val context = LocalContext.current
    val calculator = remember { ScheduleCalculator(context) }
    val prefs = remember { AppPreferences(context) }

    var selectedClass by remember { mutableStateOf(prefs.savedClass) }
    var isTomorrow by remember { mutableStateOf(prefs.savedIsTomorrow) }

    var classMenuExpanded by remember { mutableStateOf(false) }
    var dayMenuExpanded by remember { mutableStateOf(false) }

    val classesList = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9")

    val lessons = remember(selectedClass, isTomorrow) {
        calculator.calculateSchedule(schoolClass = selectedClass, isTomorrow = isTomorrow, cdata = null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExposedDropdownMenuBox(
                expanded = classMenuExpanded,
                onExpandedChange = { classMenuExpanded = !classMenuExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = "$selectedClass клас",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Клас") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classMenuExpanded) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = classMenuExpanded,
                    onDismissRequest = { classMenuExpanded = false }
                ) {
                    classesList.forEach { item ->
                        DropdownMenuItem(
                            text = { Text("$item клас") },
                            onClick = {
                                selectedClass = item
                                prefs.savedClass = item
                                classMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            ExposedDropdownMenuBox(
                expanded = dayMenuExpanded,
                onExpandedChange = { dayMenuExpanded = !dayMenuExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = if (isTomorrow) "Завтра" else "Сьогодні",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("День") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayMenuExpanded) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = dayMenuExpanded,
                    onDismissRequest = { dayMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Сьогодні") },
                        onClick = {
                            isTomorrow = false
                            prefs.savedIsTomorrow = false
                            dayMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Завтра") },
                        onClick = {
                            isTomorrow = true
                            prefs.savedIsTomorrow = true
                            dayMenuExpanded = false
                        }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(lessons) { lesson ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${lesson.number}) ${lesson.name}", style = MaterialTheme.typography.titleMedium)
                        Text(lesson.timeSlot, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Розклад уроків",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}