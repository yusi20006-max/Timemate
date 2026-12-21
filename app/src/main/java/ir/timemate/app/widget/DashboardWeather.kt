package ir.timemate.app.widget

import android.content.Context
import ir.timemate.app.prayer.PrayerCity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/** Weather is optional. Never use network on the widget receiver's main thread. */
object DashboardWeather {
    private const val MAX_AGE = 3 * 60 * 60 * 1000L
    private fun prefs(context: Context) = context.getSharedPreferences("dashboard_weather", Context.MODE_PRIVATE)

    fun display(context: Context, city: PrayerCity): String {
        val p = prefs(context)
        val temp = p.getString("${city.id}.temp", null) ?: return "آب‌وهوا: ناموجود"
        val code = p.getInt("${city.id}.code", -1)
        val age = System.currentTimeMillis() - p.getLong("${city.id}.at", 0)
        val stale = if (age < 0 || age > MAX_AGE) " • قدیمی" else ""
        return "هوا: $temp° ${condition(code)}$stale"
    }

    fun condition(code: Int): String = when (code) {
        0 -> "صاف"
        1, 2 -> "نیمه‌ابری"
        3 -> "ابری"
        45, 48 -> "مه"
        in 51..57 -> "نم‌نم باران"
        in 61..67, in 80..82 -> "بارانی"
        in 71..77, 85, 86 -> "برفی"
        95, 96, 99 -> "رعدوبرق"
        else -> "نامشخص"
    }

    fun fetch(context: Context, city: PrayerCity) {
        val url = String.format(Locale.ROOT,
            "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code&timezone=auto",
            city.latitude, city.longitude)
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.requestMethod = "GET"
            if (connection.responseCode != 200) throw java.io.IOException("Weather unavailable")
            val current = connection.inputStream.bufferedReader().use { JSONObject(it.readText()).getJSONObject("current") }
            val temp = current.getDouble("temperature_2m")
            require(temp.isFinite() && temp in -100.0..70.0)
            val code = current.getInt("weather_code")
            prefs(context).edit().putString("${city.id}.temp", kotlin.math.round(temp).toInt().toString())
                .putInt("${city.id}.code", code).putLong("${city.id}.at", System.currentTimeMillis()).apply()
        } finally {
            connection.disconnect()
        }
    }
}
