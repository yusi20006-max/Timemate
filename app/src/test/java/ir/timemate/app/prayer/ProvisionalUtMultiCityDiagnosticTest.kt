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
 * Diagnostic-only comparison with values transcribed from the University of Tehran's official 1405 city PDFs. The original PDF SHA-256 values for three city files are still pending, so these rows are not yet promoted to checksum-pinned golden fixtures.
 *
 * Values are transcribed from direct official University of Tehran 1405 PDFs. The four dates are corrected Gregorian equivalents of Farvardin 1, Khordad 1, Shahrivar 1 and Azar 1. This remains diagnostic-only until original PDF bytes and SHA-256 hashes are pinned for all four cities. No accuracy threshold is asserted.
 *
 * Sunset is compared with the MWL sunset convention, matching the upstream
 * RTLY-Kit test. Fajr, sunrise, Dhuhr and Maghrib use TimeMate's Tehran preset.
 */
class ProvisionalUtMultiCityDiagnosticTest {
    private data class Row(
        val cityId: String,
        val date: String,
        val fajr: String,
        val sunrise: String,
        val dhuhr: String,
        val sunset: String,
        val maghrib: String
    )

    private data class EventComparison(
        val name: String,
        val expected: String,
        val event: CalculatedPrayerEvent,
        val method: PrayerCalculationMethod
    )

    // Transcribed from the official UT PDFs linked in docs/prayer-engine/UT_1405_OFFICIAL_SOURCES.md.
    // Values follow PDF column order; source-file checksums are still pending.
    private val rows = listOf(
        Row("tehran", "2026-03-21", "04:43", "06:07", "12:12", "18:17", "18:35"),
        Row("tehran", "2026-05-22", "03:02", "04:49", "12:06", "19:24", "19:45"),
        Row("tehran", "2026-08-23", "04:29", "05:53", "11:57", "18:00", "18:18"),
        Row("tehran", "2026-11-22", "05:41", "07:11", "12:03", "16:55", "17:15"),
        Row("mashhad", "2026-03-21", "04:10", "05:34", "11:39", "17:44", "18:02"),
        Row("mashhad", "2026-05-22", "02:26", "04:14", "11:34", "18:53", "19:14"),
        Row("mashhad", "2026-08-23", "03:55", "05:20", "11:24", "17:27", "17:46"),
        Row("mashhad", "2026-11-22", "05:09", "06:39", "11:30", "16:21", "16:41"),
        Row("isfahan", "2026-03-21", "04:45", "06:06", "12:11", "18:15", "18:33"),
        Row("isfahan", "2026-05-22", "03:17", "04:56", "12:05", "19:14", "19:35"),
        Row("isfahan", "2026-08-23", "04:31", "05:52", "11:56", "17:59", "18:16"),
        Row("isfahan", "2026-11-22", "05:35", "07:02", "12:02", "17:02", "17:21"),
        Row("shiraz", "2026-03-21", "04:45", "06:03", "12:07", "18:12", "18:29"),
        Row("shiraz", "2026-05-22", "03:26", "05:00", "12:02", "19:03", "19:23"),
        Row("shiraz", "2026-08-23", "04:31", "05:49", "11:52", "17:56", "18:12"),
        Row("shiraz", "2026-11-22", "05:27", "06:51", "11:58", "17:06", "17:24")
    )

    @Test
    fun reportsProvisionalThirdPartyRowsAgainstProductionKotlinEngine() {
        assertEquals("Expected four cities × four seasonal dates", 16, rows.size)
        assertEquals(16, rows.map { "${it.cityId}/${it.date}" }.toSet().size)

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
                EventComparison("maghrib", row.maghrib, CalculatedPrayerEvent.MAGHRIB, PrayerCalculationMethod.TEHRAN)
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
                    "UT1405_OFFICIAL_PDF_CANDIDATE|city=${row.cityId}|date=${row.date}" +
                        "|event=${comparison.name}|source=${comparison.expected}" +
                        "|calculated=${actual}|signedDiffMinutes=${signedDifference}" +
                        "|absDiffMinutes=${absoluteDifference}|status=OFFICIAL_PDF_HASH_PENDING"
                )
                reportLines += listOf(row.cityId, row.date, comparison.name, comparison.expected, actual.toString(), signedDifference.toString(), absoluteDifference.toString(), "OFFICIAL_PDF_HASH_PENDING").joinToString(",")
                citySummaries.getOrPut(row.cityId) { mutableListOf() }.add(absoluteDifference)
                comparisonsCount++
            }
        }

        assertEquals("Five events per each of sixteen rows", 80, comparisonsCount)
        citySummaries.toSortedMap().forEach { (city, differences) ->
            println(
                "UT1405_OFFICIAL_PDF_CANDIDATE_SUMMARY|city=$city|comparisons=${differences.size}" +
                    "|maxAbsDiffMinutes=${differences.maxOrNull()}" +
                    "|meanAbsDiffMinutes=${"%.2f".format(java.util.Locale.ROOT, differences.average())}" +
                    "|status=OFFICIAL_PDF_HASH_PENDING"
            )
        }
        reportLines += ""
        reportLines += "city_summary,comparisons,max_absolute_difference_minutes,mean_absolute_difference_minutes,verification_status"
        citySummaries.toSortedMap().forEach { (city, differences) ->
            reportLines += listOf(city, differences.size.toString(), differences.maxOrNull().toString(), "%.2f".format(java.util.Locale.ROOT, differences.average()), "OFFICIAL_PDF_HASH_PENDING").joinToString(",")
        }
        reportLines += ""
        reportLines += "overall,city_count,row_count,comparison_count,accuracy_verdict"
        reportLines += "overall,${citySummaries.size},${rows.size},$comparisonsCount,NOT_ESTABLISHED"
        val reportFile = java.io.File("build/reports/prayer-times/provisional-multicity-80-comparisons.csv")
        reportFile.parentFile?.mkdirs()
        reportFile.writeText(reportLines.joinToString("\n") + "\n", Charsets.UTF_8)
        assertTrue("Diagnostic CSV report was not created", reportFile.isFile && reportFile.length() > 0)
        println("UT1405_OFFICIAL_PDF_CANDIDATE_REPORT=${reportFile.path}")
        println(
            "UT1405_OFFICIAL_PDF_CANDIDATE_FINAL|cities=${citySummaries.size}|rows=${rows.size}" +
                "|comparisons=$comparisonsCount|accuracyVerdict=NOT_ESTABLISHED_HASH_PENDING"
        )

        // This is a diagnostic harness only. No source-backed tolerance is
        // asserted until the four official PDFs and their checksums are obtained.
        assertTrue(citySummaries.keys.containsAll(listOf("tehran", "mashhad", "isfahan", "shiraz")))
    }
}
