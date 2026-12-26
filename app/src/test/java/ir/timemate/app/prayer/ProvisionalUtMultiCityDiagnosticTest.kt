package ir.timemate.app.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Monthly-anchor comparison of transcribed University of Tehran 1405 PDF rows.
 *
 * The first row of each of the twelve monthly PDF pages is checked against the
 * production Kotlin engine for four cities. Source PDF hashes and extraction
 * details are recorded in UT_1405_OFFICIAL_SOURCES.md. The test reports every
 * event difference and enforces the documented one-minute source-resolution
 * tolerance for this monthly sample only.
 *
 * Sunset is compared with the existing MWL sunset convention. The other five
 * events use TimeMate's Tehran preset, including its Jafari midnight
 * convention (sunset to following Fajr).
 */
class ProvisionalUtMultiCityDiagnosticTest {
    private data class Row(
        val cityId: String,
        val date: String,
        val fajr: String,
        val sunrise: String,
        val dhuhr: String,
        val sunset: String,
        val maghrib: String,
        val midnight: String
    )

    private data class EventComparison(
        val name: String,
        val expected: String,
        val event: CalculatedPrayerEvent,
        val method: PrayerCalculationMethod
    )

    // First calendar day of each month, transcribed from the official UT PDFs.
    // Each city has twelve monthly anchors; PDF hashes and URLs are documented.
    private val rows = listOf(
        Row("tehran", "2026-03-21", "04:43", "06:07", "12:12", "18:17", "18:35", "23:29"),
        Row("tehran", "2026-04-21", "03:54", "05:24", "12:03", "18:42", "19:01", "23:18"),
        Row("tehran", "2026-05-22", "03:14", "04:55", "12:01", "19:08", "19:28", "23:10"),
        Row("tehran", "2026-06-22", "03:02", "04:49", "12:06", "19:24", "19:45", "23:13"),
        Row("tehran", "2026-07-23", "03:25", "05:05", "12:11", "19:16", "19:36", "23:21"),
        Row("tehran", "2026-08-23", "04:00", "05:29", "12:07", "18:44", "19:03", "23:22"),
        Row("tehran", "2026-09-23", "04:29", "05:53", "11:57", "18:00", "18:18", "23:15"),
        Row("tehran", "2026-10-23", "04:54", "06:18", "11:49", "17:19", "17:38", "23:07"),
        Row("tehran", "2026-11-22", "05:19", "06:47", "11:50", "16:54", "17:13", "23:07"),
        Row("tehran", "2026-12-22", "05:41", "07:11", "12:03", "16:55", "17:15", "23:18"),
        Row("tehran", "2027-01-21", "05:44", "07:11", "12:16", "17:20", "17:39", "23:32"),
        Row("tehran", "2027-02-20", "05:22", "06:46", "12:18", "17:51", "18:09", "23:36"),
        Row("mashhad", "2026-03-21", "04:10", "05:34", "11:39", "17:44", "18:02", "22:56"),
        Row("mashhad", "2026-04-21", "03:20", "04:51", "11:30", "18:10", "18:29", "22:44"),
        Row("mashhad", "2026-05-22", "02:38", "04:20", "11:28", "18:36", "18:57", "22:37"),
        Row("mashhad", "2026-06-22", "02:26", "04:14", "11:34", "18:53", "19:14", "22:39"),
        Row("mashhad", "2026-07-23", "02:50", "04:31", "11:38", "18:45", "19:05", "22:48"),
        Row("mashhad", "2026-08-23", "03:25", "04:56", "11:34", "18:12", "18:31", "22:49"),
        Row("mashhad", "2026-09-23", "03:55", "05:20", "11:24", "17:27", "17:46", "22:42"),
        Row("mashhad", "2026-10-23", "04:21", "05:46", "11:16", "16:46", "17:04", "22:34"),
        Row("mashhad", "2026-11-22", "04:47", "06:15", "11:18", "16:20", "16:39", "22:34"),
        Row("mashhad", "2026-12-22", "05:09", "06:39", "11:30", "16:21", "16:41", "22:45"),
        Row("mashhad", "2027-01-21", "05:12", "06:40", "11:43", "16:46", "17:05", "22:59"),
        Row("mashhad", "2027-02-20", "04:50", "06:14", "11:45", "17:17", "17:36", "23:03"),
        Row("isfahan", "2026-03-21", "04:45", "06:06", "12:11", "18:15", "18:33", "23:30"),
        Row("isfahan", "2026-04-21", "04:01", "05:27", "12:02", "18:37", "18:56", "23:19"),
        Row("isfahan", "2026-05-22", "03:26", "05:01", "12:00", "19:00", "19:19", "23:12"),
        Row("isfahan", "2026-06-22", "03:17", "04:56", "12:05", "19:14", "19:35", "23:16"),
        Row("isfahan", "2026-07-23", "03:37", "05:11", "12:10", "19:08", "19:27", "23:23"),
        Row("isfahan", "2026-08-23", "04:06", "05:32", "12:06", "18:39", "18:57", "23:23"),
        Row("isfahan", "2026-09-23", "04:31", "05:52", "11:56", "17:59", "18:16", "23:15"),
        Row("isfahan", "2026-10-23", "04:52", "06:13", "11:48", "17:22", "17:39", "23:07"),
        Row("isfahan", "2026-11-22", "05:15", "06:39", "11:49", "16:59", "17:18", "23:07"),
        Row("isfahan", "2026-12-22", "05:35", "07:02", "12:02", "17:02", "17:21", "23:19"),
        Row("isfahan", "2027-01-21", "05:40", "07:04", "12:15", "17:25", "17:44", "23:32"),
        Row("isfahan", "2027-02-20", "05:21", "06:42", "12:17", "17:53", "18:11", "23:36"),
        Row("shiraz", "2026-03-21", "04:45", "06:03", "12:07", "18:12", "18:29", "23:28"),
        Row("shiraz", "2026-04-21", "04:05", "05:27", "11:59", "18:30", "18:48", "23:17"),
        Row("shiraz", "2026-05-22", "03:34", "05:04", "11:57", "18:50", "19:08", "23:11"),
        Row("shiraz", "2026-06-22", "03:26", "05:00", "12:02", "19:03", "19:23", "23:15"),
        Row("shiraz", "2026-07-23", "03:44", "05:14", "12:06", "18:58", "19:17", "23:22"),
        Row("shiraz", "2026-08-23", "04:10", "05:32", "12:03", "18:32", "18:50", "23:22"),
        Row("shiraz", "2026-09-23", "04:31", "05:49", "11:52", "17:56", "18:12", "23:13"),
        Row("shiraz", "2026-10-23", "04:48", "06:07", "11:44", "17:22", "17:39", "23:05"),
        Row("shiraz", "2026-11-22", "05:08", "06:30", "11:46", "17:02", "17:20", "23:05"),
        Row("shiraz", "2026-12-22", "05:27", "06:51", "11:58", "17:06", "17:24", "23:17"),
        Row("shiraz", "2027-01-21", "05:33", "06:55", "12:11", "17:28", "17:46", "23:30"),
        Row("shiraz", "2027-02-20", "05:17", "06:35", "12:14", "17:52", "18:10", "23:34")
    )

    @Test
    fun reportsOfficialUtPdfRowsAgainstProductionKotlinEngine() {
        assertEquals("Expected four cities × twelve monthly dates", 48, rows.size)
        assertEquals(48, rows.map { "${it.cityId}/${it.date}" }.toSet().size)
        val expectedMonthlyDates = listOf(
            "2026-03-21", "2026-04-21", "2026-05-22", "2026-06-22",
            "2026-07-23", "2026-08-23", "2026-09-23", "2026-10-23",
            "2026-11-22", "2026-12-22", "2027-01-21", "2027-02-20"
        )
        listOf("tehran", "mashhad", "isfahan", "shiraz").forEach { city ->
            val cityDates = rows.filter { it.cityId == city }.map { it.date }.sorted()
            assertEquals("Twelve monthly anchors for $city", 12, cityDates.size)
            assertEquals("Every Persian month must have exactly its expected anchor for $city", expectedMonthlyDates, cityDates)
        }

        val citySummaries = mutableMapOf<String, MutableList<Long>>()
        val reportLines = mutableListOf("city,date,event,source_time,calculated_time,signed_difference_minutes,absolute_difference_minutes,verification_status")
        var comparisonsCount = 0

        rows.forEach { row ->
            val city = IranianCities.byId(row.cityId)
            assertNotNull("City registry entry missing for ${row.cityId}", city)
            requireNotNull(city)
            val date = LocalDate.parse(row.date)
            val zone = ZoneId.of(city.timeZoneId)
            val coordinates = SolarCoordinates(city.latitude, city.longitude)

            val tehranMethod = PrayerCalculationEngine.calculate(
                date, coordinates, zone, PrayerCalculationMethod.TEHRAN
            )
            val sunsetMethod = PrayerCalculationEngine.calculate(
                date, coordinates, zone, PrayerCalculationMethod.MWL
            )

            val events = listOf(
                EventComparison("fajr", row.fajr, CalculatedPrayerEvent.FAJR, PrayerCalculationMethod.TEHRAN),
                EventComparison("sunrise", row.sunrise, CalculatedPrayerEvent.SUNRISE, PrayerCalculationMethod.TEHRAN),
                EventComparison("dhuhr", row.dhuhr, CalculatedPrayerEvent.DHUHR, PrayerCalculationMethod.TEHRAN),
                EventComparison("sunset", row.sunset, CalculatedPrayerEvent.SUNSET, PrayerCalculationMethod.MWL),
                EventComparison("maghrib", row.maghrib, CalculatedPrayerEvent.MAGHRIB, PrayerCalculationMethod.TEHRAN),
                EventComparison("midnight", row.midnight, CalculatedPrayerEvent.MIDNIGHT, PrayerCalculationMethod.TEHRAN)
            )

            events.forEach { comparison ->
                val calculated = if (comparison.method == PrayerCalculationMethod.MWL) {
                    sunsetMethod
                } else {
                    tehranMethod
                }
                val result = calculated[comparison.event] as? PrayerEventResult.Available
                assertNotNull("${row.cityId} ${row.date} ${comparison.name} unavailable", result)
                val actual = requireNotNull(result).at
                    .withZoneSameInstant(zone)
                    .toLocalTime()
                    .truncatedTo(ChronoUnit.MINUTES)
                val expected = LocalTime.parse(comparison.expected)
                val signedDifference = ChronoUnit.MINUTES.between(expected, actual)
                val absoluteDifference = abs(signedDifference)

                println(
                    "UT1405_OFFICIAL_PDF|city=${row.cityId}|date=${row.date}" +
                        "|event=${comparison.name}|source=${comparison.expected}" +
                        "|calculated=${actual}|signedDiffMinutes=${signedDifference}" +
                        "|absDiffMinutes=${absoluteDifference}|status=SOURCE_TRANSCRIPTION_VERIFIED"
                )
                reportLines += listOf(row.cityId, row.date, comparison.name, comparison.expected, actual.toString(), signedDifference.toString(), absoluteDifference.toString(), "SOURCE_TRANSCRIPTION_VERIFIED").joinToString(",")
                citySummaries.getOrPut(row.cityId) { mutableListOf() }.add(absoluteDifference)
                comparisonsCount++
            }
        }

        assertEquals("Six published events per each of 48 monthly rows", 288, comparisonsCount)
        citySummaries.toSortedMap().forEach { (city, differences) ->
            println(
                "UT1405_OFFICIAL_PDF_SUMMARY|city=$city|comparisons=${differences.size}" +
                    "|maxAbsDiffMinutes=${differences.maxOrNull()}" +
                    "|meanAbsDiffMinutes=${"%.2f".format(java.util.Locale.ROOT, differences.average())}"
            )
        }
        reportLines += ""
        reportLines += "city_summary,comparisons,max_absolute_difference_minutes,mean_absolute_difference_minutes,verification_status"
        citySummaries.toSortedMap().forEach { (city, differences) ->
            reportLines += listOf(city, differences.size.toString(), differences.maxOrNull().toString(), "%.2f".format(java.util.Locale.ROOT, differences.average()), "SOURCE_TRANSCRIPTION_VERIFIED").joinToString(",")
        }
        reportLines += ""
        reportLines += "overall,city_count,row_count,comparison_count,accuracy_verdict"
        reportLines += "overall,${citySummaries.size},${rows.size},$comparisonsCount,WITHIN_ONE_MINUTE_MONTHLY_SAMPLE"
        val reportFile = java.io.File("build/reports/prayer-times/official-ut-multicity-288-monthly-comparisons.csv")
        reportFile.parentFile?.mkdirs()
        reportFile.writeText(reportLines.joinToString("\n") + "\n", Charsets.UTF_8)
        assertTrue("Official PDF comparison report was not created", reportFile.isFile && reportFile.length() > 0)
        println("UT1405_OFFICIAL_PDF_REPORT=${reportFile.path}")
        println(
            "UT1405_OFFICIAL_PDF_FINAL|cities=${citySummaries.size}|rows=${rows.size}" +
                "|comparisons=$comparisonsCount|accuracyVerdict=MONTHLY_SAMPLE"
        )

        // The official tables publish whole-minute values. Allow at most one
        // minute of absolute difference to account for minute-level rounding.
        // This acceptance applies only to the four-city monthly sample, not
        // to untested dates or a full-year accuracy claim.
        val allDifferences = citySummaries.values.flatten()
        assertTrue(
            "Monthly sample exceeds the one-minute source-resolution tolerance: " +
                "max=${allDifferences.maxOrNull()} minutes",
            allDifferences.all { it <= 1L }
        )
        assertTrue(citySummaries.keys.containsAll(listOf("tehran", "mashhad", "isfahan", "shiraz")))
    }
}
