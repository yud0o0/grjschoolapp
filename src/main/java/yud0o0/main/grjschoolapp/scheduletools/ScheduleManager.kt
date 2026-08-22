package yud0o0.main.grjschoolapp.scheduletools

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScheduleManager(private val context: Context) {

    private val client = OkHttpClient()
    private val prefs = context.getSharedPreferences("schedule_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val API_URL = "https://api.jsonstorage.net/v1/json/90a80998-d01f-47b0-98e2-421ae073a0af/0f250edf-cbfb-4ace-acad-63f170bd9898"
        private const val KEY_LAST_HASH = "last_schedule_hash"
        private const val KEY_LAST_FILE = "last_schedule_filename"
    }

    suspend fun checkAndUpdateSchedule(): String? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(API_URL).build()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) return@withContext getLatestLocalSchedule()

            val newJson = response.body?.string() ?: return@withContext getLatestLocalSchedule()
            val newHash = newJson.hashCode().toString()
            val lastHash = prefs.getString(KEY_LAST_HASH, null)

            if (newHash != lastHash) {
                val timeStamp =
                    SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
                val fileName = "schedule_$timeStamp.json"

                val file = File(context.filesDir, fileName)
                file.writeText(newJson, Charsets.UTF_8)

                prefs.edit()
                    .putString(KEY_LAST_HASH, newHash)
                    .putString(KEY_LAST_FILE, fileName)
                    .apply()

                return@withContext newJson
            } else {
                return@withContext getLatestLocalSchedule()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext getLatestLocalSchedule()
        }
    }

    fun getLatestLocalSchedule(): String? {
        val lastFileName = prefs.getString(KEY_LAST_FILE, null) ?: return null
        val file = File(context.filesDir, lastFileName)
        return if (file.exists()) file.readText(Charsets.UTF_8) else null
    }

    fun getAllSavedFiles(): List<File> {
        return context.filesDir.listFiles { _, name -> name.startsWith("schedule_") }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
}