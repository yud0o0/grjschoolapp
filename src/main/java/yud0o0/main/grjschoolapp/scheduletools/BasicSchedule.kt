package yud0o0.main.grjschoolapp.scheduletools

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.util.Calendar

data class LessonModel(
    val number: Int,
    val name: String,
    val timeSlot: String
)

class ScheduleCalculator(private val context: Context) {

    private fun loadJson(fileName: String? = null): JSONObject {
        return try {
            val jsonString = if (!fileName.isNullOrEmpty()) {
                val file = File(context.filesDir, fileName)
                if (file.exists()) file.readText(Charsets.UTF_8) else ScheduleManager(context).getLatestLocalSchedule()
            } else {
                ScheduleManager(context).getLatestLocalSchedule()
            }
            JSONObject(jsonString)
        } catch (e: Exception) {
            JSONObject()
        }
    }

    fun calculateSchedule(
        schoolClass: String,
        isTomorrow: Boolean = false,
        cdata: String? = null,
        selectedFileName: String? = null,
        isCustom: Boolean = false,
        lessonCutMinutes: Int = 0,
        breakCutMinutes: Int = 0
    ): List<LessonModel> {

        val fullData: JSONObject = try {
            if (!cdata.isNullOrEmpty()) {
                JSONObject(cdata)
            } else {
                loadJson(selectedFileName)
            }
        } catch (e: Exception) {
            JSONObject()
        }

        if (!fullData.has(schoolClass)) return emptyList()

        val calendar = Calendar.getInstance()
        if (isTomorrow) calendar.add(Calendar.DAY_OF_YEAR, 1)

        val dayIndex = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            else -> 0
        }

        val classData = fullData.optJSONObject(schoolClass) ?: return emptyList()
        val lessonsArray = classData.optJSONArray(dayIndex.toString()) ?: return emptyList()

        val result = mutableListOf<LessonModel>()

        var currentTime = 8 * 60 + 45
        val lessonDuration = 45 - if (isCustom) lessonCutMinutes else 0
        val baseBreak = 10 - if (isCustom) breakCutMinutes else 0

        for (i in 0 until lessonsArray.length()) {
            val lessonName = lessonsArray.optString(i, "")

            if (i > 0) {
                val currentBreak = if (isCustom && (i == 1 || i == 3)) {
                    baseBreak + 5
                } else if (!isCustom && i == 3) {
                    baseBreak + 5
                } else {
                    baseBreak
                }
                currentTime += currentBreak
            }

            val startTs = currentTime
            currentTime += lessonDuration
            val endTs = currentTime

            val startStr = String.format("%02d:%02d", startTs / 60, startTs % 60)
            val endStr = String.format("%02d:%02d", endTs / 60, endTs % 60)

            result.add(
                LessonModel(
                    number = i + 1,
                    name = lessonName.ifEmpty { "Вікно / Немає уроку" },
                    timeSlot = "$startStr / $endStr"
                )
            )
        }

        return result
    }
}