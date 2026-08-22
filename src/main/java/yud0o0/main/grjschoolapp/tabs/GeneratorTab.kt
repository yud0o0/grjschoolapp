package yud0o0.main.grjschoolapp.tabs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import yud0o0.main.grjschoolapp.AppPreferences
import yud0o0.main.grjschoolapp.scheduletools.ScheduleCalculator
import yud0o0.main.grjschoolapp.scheduletools.ScheduleManager
import java.io.File

data class CalculatedLesson(
    val number: Int,
    val name: String,
    val timeSlot: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorTab() {
    val context = LocalContext.current
    val calculator = remember { ScheduleCalculator(context) }
    val prefs = remember { AppPreferences(context) }

    var selectedClass by remember { mutableStateOf(prefs.savedClass) }
    var isTomorrow by remember { mutableStateOf(prefs.savedIsTomorrow) }

    var shortenLessonBy by remember { mutableStateOf("0") }
    var shortenBreakBy by remember { mutableStateOf("0") }

    var classMenuExpanded by remember { mutableStateOf(false) }
    var dayMenuExpanded by remember { mutableStateOf(false) }
    var versionMenuExpanded by remember { mutableStateOf(false) }

    val versionsList = remember { ScheduleManager(context).getAllSavedFiles() }

    var selectedFile by remember { mutableStateOf<File?>(versionsList.firstOrNull()) }

    val classesList = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9")

    fun formatFileName(file: File?): String {
        if (file == null) return "Не знайдено"
        return file.name
            .removePrefix("schedule_")
            .removeSuffix(".json")
            .replace("_", " ")
    }

    val calculatedLessons = remember(selectedClass, isTomorrow, shortenLessonBy, shortenBreakBy, selectedFile) {
        val rawSchedule = calculator.calculateSchedule(
            schoolClass = selectedClass,
            isTomorrow = isTomorrow,
            selectedFileName = selectedFile?.name
        )

        val lessonCut = shortenLessonBy.toIntOrNull() ?: 0
        val breakCut = shortenBreakBy.toIntOrNull() ?: 0

        val lessonDuration = (45 - lessonCut).coerceAtLeast(1)
        val unBreak = (10 - breakCut).coerceAtLeast(1)

        var currentTime = 8 * 60 + 45

        rawSchedule.mapIndexed { index, lesson ->
            val i = index + 1
            if (i != 1) {
                val extraBreak = if (lessonCut > 0 || breakCut > 0) 5 else 0
                currentTime += if (i == 2 || i == 4) (unBreak + extraBreak) else unBreak
            }

            val startTs = currentTime
            currentTime += lessonDuration
            val endTs = currentTime

            val sH = startTs / 60
            val sM = startTs % 60
            val eH = endTs / 60
            val eM = endTs % 60

            val timeSlot = String.format("%02d:%02d - %02d:%02d", sH, sM, eH, eM)

            CalculatedLesson(
                number = lesson.number,
                name = lesson.name,
                timeSlot = timeSlot
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ExposedDropdownMenuBox(
            expanded = versionMenuExpanded,
            onExpandedChange = { versionMenuExpanded = !versionMenuExpanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            OutlinedTextField(
                value = formatFileName(selectedFile),
                onValueChange = {},
                readOnly = true,
                label = { Text("Версія розкладу") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = versionMenuExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = versionMenuExpanded,
                onDismissRequest = { versionMenuExpanded = false }
            ) {
                versionsList.forEach { file ->
                    DropdownMenuItem(
                        text = { Text(formatFileName(file)) },
                        onClick = {
                            selectedFile = file
                            versionMenuExpanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = shortenLessonBy,
                onValueChange = { shortenLessonBy = it.filter { char -> char.isDigit() } },
                label = { Text("Урок (-хвл)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            OutlinedTextField(
                value = shortenBreakBy,
                onValueChange = { shortenBreakBy = it.filter { char -> char.isDigit() } },
                label = { Text("Перерва (-хвл)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(calculatedLessons) { lesson ->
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
    }
}