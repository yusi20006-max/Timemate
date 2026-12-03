package ir.timemate.app.prayer

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.Instant

class PrayerTimeZoneAndCitiesTest {
    @Test fun iranCitiesHaveValidCoordinatesAndKnownZones() {
        assertTrue(IranianCities.all.size >= 15)
        IranianCities.all.forEach { city ->
            assertTrue(city.latitude in -90.0..90.0)
            assertTrue(city.longitude in -180.0..180.0)
            assertEquals(PrayerTimeZone.IRAN_DEFAULT_ID, city.timeZoneId)
            assertNotNull(PrayerTimeZone.zone(city.timeZoneId))
        }
        assertEquals(IranianCities.all.size, IranianCities.all.map { it.id }.distinct().size)
    }

    @Test fun localDayBoundariesUseZoneRules() {
        val date = LocalDate.of(2026, 12, 1)
        val start = PrayerTimeZone.startOfLocalDay(date, "Asia/Tehran")
        val end = PrayerTimeZone.nextLocalDay(date, "Asia/Tehran")
        assertEquals(24 * 60 * 60, end.epochSecond - start.epochSecond)
        assertEquals(date, PrayerTimeZone.localDateTime(start, "Asia/Tehran").toLocalDate())
        assertEquals(date.plusDays(1), PrayerTimeZone.localDateTime(end, "Asia/Tehran").toLocalDate())
    }

    @Test fun invalidZoneIdFailsFast() {
        try {
            PrayerTimeZone.zone("Not/A_Real_Zone")
            fail("Expected invalid timezone to throw")
        } catch (_: java.time.zone.ZoneRulesException) { }
    }

    @Test fun instantConversionWorksAcrossZones() {
        val instant = Instant.parse("2026-12-01T12:00:00Z")
        assertEquals(15, PrayerTimeZone.localDateTime(instant, "Asia/Tehran").hour)
        assertEquals(12, PrayerTimeZone.localDateTime(instant, "UTC").hour)
    }
}
