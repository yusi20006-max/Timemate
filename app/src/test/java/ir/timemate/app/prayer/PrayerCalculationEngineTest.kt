package ir.timemate.app.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

class PrayerCalculationEngineTest {
    private val date = LocalDate.of(2026, 6, 21)
    private val tehran = SolarCoordinates(35.6892, 51.3890)
    private val zone = ZoneId.of("Asia/Tehran")

    private fun available(
        result: CalculatedPrayerTimes,
        event: CalculatedPrayerEvent
    ) = (result[event] as? PrayerEventResult.Available)?.at
        ?: throw AssertionError("$event should be available: ${result[event]}")

    @Test
    fun tehranPresetCalculatesAllEightEventsInChronologicalOrder() {
        val result = PrayerCalculationEngine.calculate(
            date, tehran, zone, PrayerCalculationMethod.TEHRAN
        )
        val ordered = CalculatedPrayerEvent.entries.map { available(result, it) }
        assertTrue(ordered.zipWithNext().all { (a, b) -> b.isAfter(a) })
        assertEquals(date, result.date)
        assertEquals(zone, result.zone)
        assertEquals(PrayerCalculationMethod.TEHRAN, result.method)
    }

    @Test
    fun presetsExposeReviewedAnglesAndMidnightConventions() {
        assertEquals(17.7, PrayerCalculationMethod.TEHRAN.parameters.fajrAngle, 0.0)
        assertEquals(14.0, PrayerCalculationMethod.TEHRAN.parameters.ishaAngle, 0.0)
        assertEquals(4.5,
            (PrayerCalculationMethod.TEHRAN.parameters.maghrib as MaghribConvention.SolarAngle).degrees,
            0.0
        )
        assertEquals(MidnightConvention.JAFARI,
            PrayerCalculationMethod.JAFARI.parameters.midnightConvention)
        assertEquals(MidnightConvention.STANDARD,
            PrayerCalculationMethod.ISNA.parameters.midnightConvention)
        assertTrue(PrayerCalculationMethod.UMM_AL_QURA_ANGLE_APPROXIMATION.isApproximation)
    }

    @Test
    fun customParametersAreAcceptedAndRetained() {
        val parameters = PrayerCalculationParameters(
            fajrAngle = 16.5,
            ishaAngle = 13.5,
            maghrib = MaghribConvention.SolarAngle(3.0),
            asrShadowFactor = 2.0,
            midnightConvention = MidnightConvention.JAFARI
        )
        val result = PrayerCalculationEngine.calculate(date, tehran, zone, parameters)
        assertEquals(parameters, result.parameters)
        assertTrue(available(result, CalculatedPrayerEvent.ASR).isAfter(
            available(
                PrayerCalculationEngine.calculate(
                    date, tehran, zone,
                    parameters.copy(asrShadowFactor = 1.0)
                ),
                CalculatedPrayerEvent.ASR
            )
        ))
    }

    @Test
    fun angleBasedMaghribOccursAfterSunset() {
        val result = PrayerCalculationEngine.calculate(
            date, tehran, zone, PrayerCalculationMethod.TEHRAN
        )
        assertTrue(
            available(result, CalculatedPrayerEvent.MAGHRIB).isAfter(
                available(result, CalculatedPrayerEvent.SUNSET)
            )
        )
    }

    @Test
    fun sunsetMaghribMatchesSunsetConvention() {
        val result = PrayerCalculationEngine.calculate(
            date, tehran, zone, PrayerCalculationMethod.ISNA
        )
        val sunset = available(result, CalculatedPrayerEvent.SUNSET)
        val maghrib = available(result, CalculatedPrayerEvent.MAGHRIB)
        assertEquals(sunset.toInstant(), maghrib.toInstant())
    }

    @Test
    fun standardAndJafariMidnightUseDifferentNightEndpoints() {
        val standard = PrayerCalculationEngine.calculate(
            date, tehran, zone, PrayerCalculationMethod.ISNA
        )
        val jafari = PrayerCalculationEngine.calculate(
            date, tehran, zone, PrayerCalculationMethod.JAFARI
        )
        assertTrue(
            available(jafari, CalculatedPrayerEvent.MIDNIGHT).isBefore(
                available(standard, CalculatedPrayerEvent.MIDNIGHT)
            )
        )
    }

    @Test
    fun nonConvergentNearPolarSunriseIsExplicitlyUnavailable() {
        val result = PrayerCalculationEngine.calculate(
            LocalDate.of(2026, 3, 18),
            SolarCoordinates(89.9, 0.0),
            ZoneId.of("UTC"),
            PrayerCalculationMethod.TEHRAN
        )
        val sunrise = result[CalculatedPrayerEvent.SUNRISE] as? PrayerEventResult.Unavailable
            ?: throw AssertionError("A non-convergent near-polar sunrise must not be reported as available")
        assertTrue(sunrise.reason.contains("did not converge"))
    }

    @Test
    fun impossibleHighLatitudeTwilightIsExplicitlyUnavailable() {
        val result = PrayerCalculationEngine.calculate(
            LocalDate.of(2026, 6, 21),
            SolarCoordinates(80.0, 0.0),
            ZoneId.of("UTC"),
            PrayerCalculationMethod.MWL
        )
        assertTrue(result[CalculatedPrayerEvent.FAJR] is PrayerEventResult.Unavailable)
        assertTrue(result[CalculatedPrayerEvent.ISHA] is PrayerEventResult.Unavailable)
        assertFalse(result.events.values.any {
            it is PrayerEventResult.Available &&
                it.at.toLocalTime().toString() == "00:00"
        })
    }

    @Test
    fun midnightIsExactlyHalfTheSelectedNightInterval() {
        val result = PrayerCalculationEngine.calculate(
            date, tehran, zone, PrayerCalculationMethod.ISNA
        )
        val sunset = available(result, CalculatedPrayerEvent.SUNSET)
        val midnight = available(result, CalculatedPrayerEvent.MIDNIGHT)
        val tomorrow = PrayerCalculationEngine.calculate(
            date.plusDays(1), tehran, zone, PrayerCalculationMethod.ISNA
        )
        val sunriseTomorrow = available(tomorrow, CalculatedPrayerEvent.SUNRISE)
        assertEquals(
            Duration.between(sunset, sunriseTomorrow).seconds / 2,
            Duration.between(sunset, midnight).seconds
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidFajrAngle() {
        PrayerCalculationParameters(
            fajrAngle = Double.NaN,
            ishaAngle = 14.0,
            maghrib = MaghribConvention.Sunset
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedAsrShadowFactor() {
        PrayerCalculationParameters(
            fajrAngle = 16.0,
            ishaAngle = 14.0,
            maghrib = MaghribConvention.Sunset,
            asrShadowFactor = 3.0
        )
    }
}
