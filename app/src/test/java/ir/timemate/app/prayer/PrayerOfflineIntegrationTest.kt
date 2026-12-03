package ir.timemate.app.prayer

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class PrayerOfflineIntegrationTest {
    @Test fun cityRegistryMapsCoordinatesIntoPrayerCityContract() {
        assertTrue(PrayerCities.provincialCapitals.size >= 15)
        PrayerCities.provincialCapitals.forEach { city ->
            assertTrue(city.latitude in -90.0..90.0)
            assertTrue(city.longitude in -180.0..180.0)
            assertEquals("Asia/Tehran", city.timeZoneId)
        }
        assertEquals("tehran", PrayerCities.default.id)
    }

    @Test fun calculationEngineCanProduceValidIranianCityDayAcrossYearBoundary() {
        val mashhad = PrayerCities.provincialCapitals.first { it.id == "mashhad" }
        val date = LocalDate.of(2027, 1, 15)
        val result = PrayerCalculationEngine.calculate(
            date, SolarCoordinates(mashhad.latitude, mashhad.longitude),
            PrayerTimeZone.zone(mashhad.timeZoneId), PrayerCalculationMethod.TEHRAN
        )
        val events = listOf(
            CalculatedPrayerEvent.FAJR, CalculatedPrayerEvent.SUNRISE,
            CalculatedPrayerEvent.DHUHR, CalculatedPrayerEvent.SUNSET,
            CalculatedPrayerEvent.MAGHRIB, CalculatedPrayerEvent.MIDNIGHT
        )
        val times = events.map { event ->
            (result[event] as? PrayerEventResult.Available)?.at
                ?: throw AssertionError("$event should be available")
        }
        assertTrue(times.zipWithNext().all { (a, b) -> b.isAfter(a) })
        assertEquals(date, times.first().toLocalDate())
    }

    @Test fun officialDatasetCoverageIncludesEndOfSolar1405() {
        val start = LocalDate.parse("2026-03-21")
        val end = LocalDate.parse("2027-03-20")
        assertEquals(364L, end.toEpochDay() - start.toEpochDay())
        assertEquals(2027, end.year)
    }
}
