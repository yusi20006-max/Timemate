package ir.timemate.app.prayer

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Golden samples transcribed from the University of Tehran Calendar Center's
 * official Tehran 1405 monthly prayer-time PDFs.
 *
 * The official tables publish Fajr, sunrise, Dhuhr, sunset, Maghrib and
 * religious midnight. They do not publish Asr or Isha; those events are
 * intentionally excluded from this reference comparison.
 */
class UniversityOfTehranReferenceValidationTest {
    private data class OfficialDay(
        val date: LocalDate,
        val fajr: String,
        val sunrise: String,
        val dhuhr: String,
        val sunset: String,
        val maghrib: String,
        val midnight: String
    )

    private val officialSamples = listOf(
        // Spring equinox / start of Solar Hijri year
        OfficialDay(LocalDate.parse("2026-03-21"), "04:43", "06:07", "12:12", "18:17", "18:35", "23:29"),
        // Summer solstice season
        OfficialDay(LocalDate.parse("2026-06-22"), "03:02", "04:49", "12:06", "19:24", "19:45", "23:13"),
        // Autumn equinox
        OfficialDay(LocalDate.parse("2026-09-23"), "04:29", "05:53", "11:57", "18:00", "18:18", "23:15"),
        // Winter solstice season
        OfficialDay(LocalDate.parse("2026-12-22"), "05:41", "07:11", "12:03", "16:55", "17:15", "23:18")
    )

    @Test
    fun tehranPresetMatchesOfficialUniversityOfTehranSamplesAcrossFourSeasons() {
        val coordinates = SolarCoordinates(35.70, 51.42)
        val zone = ZoneId.of("Asia/Tehran")

        officialSamples.forEach { official ->
            val calculated = PrayerCalculationEngine.calculate(
                official.date,
                coordinates,
                zone,
                PrayerCalculationMethod.TEHRAN
            )

            val comparisons = listOf(
                "fajr" to (official.fajr to CalculatedPrayerEvent.FAJR),
                "sunrise" to (official.sunrise to CalculatedPrayerEvent.SUNRISE),
                "dhuhr" to (official.dhuhr to CalculatedPrayerEvent.DHUHR),
                "sunset" to (official.sunset to CalculatedPrayerEvent.SUNSET),
                "maghrib" to (official.maghrib to CalculatedPrayerEvent.MAGHRIB),
                "midnight" to (official.midnight to CalculatedPrayerEvent.MIDNIGHT)
            )

            comparisons.forEach { (name, pair) ->
                val expected = LocalTime.parse(pair.first)
                val result = calculated[pair.second] as? PrayerEventResult.Available
                    ?: throw AssertionError("${official.date} $name must be available")
                val actual = result.at.withZoneSameInstant(zone).toLocalTime().truncatedTo(ChronoUnit.MINUTES)
                val differenceMinutes = abs(ChronoUnit.MINUTES.between(expected, actual))
                println("UT1405 date=${official.date} event=$name expected=$expected actual=$actual diffMinutes=$differenceMinutes")
                assertTrue(
                    "${official.date} $name differs by $differenceMinutes minute(s): expected=$expected actual=$actual",
                    differenceMinutes <= 1
                )
            }
        }
    }
}
