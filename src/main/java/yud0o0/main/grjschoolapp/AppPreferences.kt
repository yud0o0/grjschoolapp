package yud0o0.main.grjschoolapp

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    var savedClass: String
        get() = prefs.getString("selected_class", "9") ?: "9"
        set(value) = prefs.edit().putString("selected_class", value).apply()

    var savedIsTomorrow: Boolean
        get() = prefs.getBoolean("is_tomorrow", false)
        set(value) = prefs.edit().putBoolean("is_tomorrow", value).apply()

    var savedTopic: Int
        get() = prefs.getInt("selected_topic", 0)
        set(value) = prefs.edit().putInt("selected_topic", value).apply()
}