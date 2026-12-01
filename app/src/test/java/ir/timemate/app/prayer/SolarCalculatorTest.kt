package ir.timemate.app.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class SolarCalculatorTest {
    @Test
    fun julianDayMatchesJ2000Epoch() {
        assertEquals(
            2_451_545.0,
            SolarCalculator.julianDay(Instant.parse("2000-01-01T12:00:00Z")),
            1e-9
        )
    }

    @Test
    fun dayOfYearRespectsLeapYears() {
        assertEquals(60, SolarCalculator.dayOfYear(LocalDate.of(2024, 2, 29)))
        assertEquals(59, SolarCalculator.dayOfYear(LocalDate.of(2025, 2, 28)))
    }

    @Test
    fun solarPositionProducesFiniteNormalizedAngles() {
        val position = SolarCalculator.solarPosition(
            Instant.parse("2024-06-21T12:00:00Z")
        )
        assertTrue(position.meanAnomalyDegrees in 0.0..<360.0)
        assertTrue(position.eclipticLongitudeDegrees in 0.0..<360.0)
        assertTrue(position.declinationDegrees in 22.0..24.0)
        assertTrue(position.equationOfTimeMinutes.isFinite())
        assertEquals(173, position.dayOfYear)
    }

    @Test
    fun solarPositionIsDeterministic() {
        val instant = Instant.parse("2026-12-01T08:30:00Z")
        assertEquals(
            SolarCalculator.solarPosition(instant),
            SolarCalculator.solarPosition(instant)
        )
    }

    @Test
    fun normalizesPositiveAndNegativeAngles() {
        assertEquals(0.0, SolarCalculator.normalizeDegrees(720.0), 0.0)
        assertEquals(359.0, SolarCalculator.normalizeDegrees(-1.0), 0.0)
        assertEquals(-180.0, SolarCalculator.signedDegrees(180.0), 0.0)
        assertEquals(-179.0, SolarCalculator.signedDegrees(181.0), 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteAngle() {
        SolarCalculator.normalizeDegrees(Double.NaN)
    }

    @Test
    fun computesReachableHourAngle() {
        assertEquals(
            90.0,
            SolarCalculator.hourAngleDegrees(0.0, 0.0, 0.0)!!,
            1e-9
        )
    }

    @Test
    fun reportsUnreachableHourAngleInsteadOfClamping() {
        assertNull(SolarCalculator.hourAngleDegrees(80.0, 0.0, -18.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidLatitude() {
        SolarCoordinates(Double.POSITIVE_INFINITY, 51.4)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOutOfRangeLongitude() {
        SolarCoordinates(35.7, 181.0)
    }

    @Test
    fun solarNoonUsesTheRequestedTimeZone() {
        val noon = SolarCalculator.solarNoon(
            LocalDate.of(2024, 6, 21),
            SolarCoordinates(35.6892, 51.3890),
            ZoneId.of("Asia/Tehran")
        )
        assertEquals("Asia/Tehran", noon.zone.id)
        assertTrue(noon.hour in 11..12)
        assertNotNull(noon)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteHourAngleInput() {
        SolarCalculator.hourAngleDegrees(Double.NaN, 0.0, 0.0)
    }
}
