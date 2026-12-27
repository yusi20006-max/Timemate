package ir.timemate.app.prayer

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Single offline entry point for prayer-time consumers.
 * Tehran's signed University of Tehran 1405 table remains the authoritative
 * source for that covered period. Other dates/cities use the local Kotlin engine.
 */
class OfflinePrayerTimesRepository(context: android.content.Context) {
    private val official = OfficialPrayerTimesRepository(context.applicationContext)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

    fun load(city: PrayerCity, date: LocalDate): PrayerTimesDay? {
        when (val resolution = PrayerDatasetRegistry.resolver.resolve(city.id, date)) {
            is PrayerDatasetResolution.Selected -> {
                // Dataset-specific adapters can be added without changing year selection.
                if (resolution.dataset.id == "ut-tehran-1405-v1") {
                    official.loadBundledYearBlocking(city)
                    official.day(city, date.toString())?.let { return it }
                }
            }
            PrayerDatasetResolution.NoDatasetForDate,
            is PrayerDatasetResolution.CityNotCovered -> Unit
        }
        return calculate(city, date)
    }

    fun loadBlocking(city: PrayerCity, date: LocalDate): PrayerTimesDay? = load(city, date)

    private fun calculate(city: PrayerCity, date: LocalDate): PrayerTimesDay? = runCatching {
        val zone = ZoneId.of(city.timeZoneId)
        val result = PrayerCalculationEngine.calculate(
            date = date,
            coordinates = SolarCoordinates(city.latitude, city.longitude),
            zone = zone,
            method = PrayerCalculationMethod.TEHRAN
        )
        fun time(event: CalculatedPrayerEvent): String? =
            (result[event] as? PrayerEventResult.Available)?.at?.format(timeFormatter)

        val values = listOf(
            time(CalculatedPrayerEvent.FAJR),
            time(CalculatedPrayerEvent.SUNRISE),
            time(CalculatedPrayerEvent.DHUHR),
            time(CalculatedPrayerEvent.SUNSET),
            time(CalculatedPrayerEvent.MAGHRIB),
            time(CalculatedPrayerEvent.MIDNIGHT)
        )
        if (values.any { it == null }) return null
        PrayerTimesDay(
            city = city,
            dateIso = date.toString(),
            fajr = values[0]!!,
            sunrise = values[1]!!,
            dhuhr = values[2]!!,
            sunset = values[3]!!,
            maghrib = values[4]!!,
            midnight = values[5]!!,
            sourceUrl = "offline://timemate/prayer-calculation",
            dataOrigin = PrayerTimesDataOrigin.LIVE_CALCULATION
        ).takeIf { it.hasValidTimes() }
    }.getOrNull()
}
