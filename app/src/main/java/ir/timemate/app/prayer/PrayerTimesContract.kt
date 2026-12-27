package ir.timemate.app.prayer

object PrayerTimesSource {
    const val DISPLAY_NAME = "محاسبه آفلاین TimeMate؛ مرجع تهران: دانشگاه تهران"
    const val OFFICIAL_PAGE = "https://calendar.ut.ac.ir/اوقات-شرعی-مراکز-استانها"
    const val APPROVED_LANDING_PAGE = "https://calendar.ut.ac.ir/"
    const val SOURCE_VERIFIED_FOR_CURRENT_YEAR = true
}

data class PrayerCity(
    val id: String,
    val title: String,
    val timeZoneId: String = "Asia/Tehran",
    val latitude: Double = 35.6892,
    val longitude: Double = 51.3890
)

object PrayerCities {
    val provincialCapitals = IranianCities.all.map { city ->
        PrayerCity(city.id, city.nameFa, city.timeZoneId, city.latitude, city.longitude)
    }
    val default: PrayerCity = provincialCapitals.first { it.id == "tehran" }
}

sealed interface PrayerTimesState {
    data object Loading : PrayerTimesState
    data class Available(val day: PrayerTimesDay, val fetchedAtMillis: Long) : PrayerTimesState
    data class Unavailable(val reason: String) : PrayerTimesState
}

data class PrayerTimesDay(
    val city: PrayerCity,
    val dateIso: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val sunset: String,
    val maghrib: String,
    val midnight: String,
    val sourceUrl: String = PrayerTimesSource.OFFICIAL_PAGE,
    val dataOrigin: PrayerTimesDataOrigin = PrayerTimesDataOrigin.LIVE_CALCULATION,
    val datasetId: String? = null,
    val datasetVersion: Int? = null
) {
    fun hasValidTimes(): Boolean {
        val values = listOf(fajr, sunrise, dhuhr, sunset, maghrib, midnight)
        if (values.any { !it.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$")) }) return false
        val minutes = values.map { value ->
            val parts = value.split(":")
            parts[0].toInt() * 60 + parts[1].toInt()
        }
        return minutes.zipWithNext().all { (earlier, later) -> later > earlier }
    }

    fun hasOfficialSource(): Boolean = runCatching {
        val uri = java.net.URI(sourceUrl)
        uri.scheme == "https" && uri.host == "calendar.ut.ac.ir"
    }.getOrDefault(false)
}
