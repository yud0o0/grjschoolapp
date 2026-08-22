package yud0o0.main.grjschoolapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import yud0o0.main.grjschoolapp.scheduletools.ScheduleManager
import yud0o0.main.grjschoolapp.ui.theme.GrjSchoolAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val prefs = remember { AppPreferences(context) }
            val scheduleManager = remember { ScheduleManager(context) }

            var currentTopic by remember { mutableStateOf(prefs.savedTopic) }
            var jsonContent by remember { mutableStateOf<String?>(null) }
            var isLoading by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                jsonContent = scheduleManager.checkAndUpdateSchedule()
                isLoading = false
            }

            GrjSchoolAppTheme(topicMode = currentTopic) {
                MainScreen(
                    onTopicChanged = { newTopic -> currentTopic = newTopic }
                )
            }
        }
    }
}