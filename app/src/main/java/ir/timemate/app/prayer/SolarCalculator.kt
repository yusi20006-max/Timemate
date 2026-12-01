package ir.timemate.app.prayer

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Geographic position used by the pure solar calculation layer.
 *
 * Latitude is positive north; longitude is positive east. Values are decimal degrees.
 */
data class SolarCoordinates(val latitude: Double, val longitude: Double) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be finite and between -90 and 90 degrees"
        }
        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be finite and between -180 and 180 degrees"
        }
    }
}

/**
 * Approximate geocentric solar position for an instant.
 *
 * Angles are in degrees. Equation of time is in minutes, positive when apparent
 * solar time is ahead of mean solar time. This is the compact solar model adapted
 * from PrayerChime's MIT-licensed calculation approach; see THIRD_PARTY_NOTICES.md.
 */
data class SolarPosition(
    val julianDay: Double,
    val dayOfYear: Int,
    val meanAnomalyDegrees: Double,
    val eclipticLongitudeDegrees: Double,
    val declinationDegrees: Double,
    val equationOfTimeMinutes: Double
)

/** Pure, deterministic solar mathematics. No Android, I/O, network, or mutable state. */
object SolarCalculator {
    private const val UNIX_EPOCH_JULIAN_DAY = 2_440_587.5
    private const val MILLIS_PER_DAY = 86_400_000.0
    private const val J2000 = 2_451_545.0
    private const val OBLIQUITY_J2000 = 23.439 - 0.00000036

    fun julianDay(instant: Instant): Double {
        val value = UNIX_EPOCH_JULIAN_DAY +
            instant.toEpochMilli().toDouble() / MILLIS_PER_DAY
        require(value.isFinite()) { "Instant is outside supported Julian-day range" }
        return value
    }

    fun dayOfYear(date: LocalDate): Int = date.dayOfYear

    fun solarPosition(instant: Instant): SolarPosition {
        val jd = julianDay(instant)
        val days = jd - J2000
        val meanAnomaly = normalizeDegrees(357.529 + 0.98560028 * days)
        val meanLongitude = normalizeDegrees(280.459 + 0.98564736 * days)
        val anomalyRadians = degreesToRadians(meanAnomaly)
        val eclipticLongitude = normalizeDegrees(
            meanLongitude +
                1.915 * sin(anomalyRadians) +
                0.020 * sin(2.0 * anomalyRadians)
        )
        val obliquity = OBLIQUITY_J2000 - 0.00000036 * days
        val longitudeRadians = degreesToRadians(eclipticLongitude)
        val obliquityRadians = degreesToRadians(obliquity)

        val rightAscension = normalizeDegrees(
            radiansToDegrees(
                atan2(
                    cos(obliquityRadians) * sin(longitudeRadians),
                    cos(longitudeRadians)
                )
            )
        )
        val equationHours = signedDegrees(meanLongitude - rightAscension) / 15.0
        val equationMinutes = equationHours * 60.0
        val declination = radiansToDegrees(
            asin(sin(obliquityRadians) * sin(longitudeRadians))
        )

        val result = SolarPosition(
            julianDay = jd,
            dayOfYear = instant.atZone(ZoneId.of("UTC")).dayOfYear,
            meanAnomalyDegrees = meanAnomaly,
            eclipticLongitudeDegrees = eclipticLongitude,
            declinationDegrees = declination,
            equationOfTimeMinutes = equationMinutes
        )
        require(
            result.meanAnomalyDegrees.isFinite() &&
                result.eclipticLongitudeDegrees.isFinite() &&
                result.declinationDegrees.isFinite() &&
                result.equationOfTimeMinutes.isFinite()
        ) { "Solar calculation produced a non-finite value" }
        return result
    }

    /**
     * Returns the local apparent solar-noon time for a civil date and time zone.
     * Longitude is east-positive. The date's actual zone offset is applied by
     * converting the resulting instant through [zone].
     */
    fun solarNoon(
        date: LocalDate,
        coordinates: SolarCoordinates,
        zone: ZoneId
    ): ZonedDateTime {
        val localStart = date.atStartOfDay(zone).toInstant()
        val estimate = date.atTime(12, 0).atZone(zone).toInstant()
        val equationMinutes = solarPosition(estimate).equationOfTimeMinutes
        val minutesFromUtcMidnight =
            720.0 - 4.0 * coordinates.longitude - equationMinutes
        require(minutesFromUtcMidnight.isFinite()) {
            "Solar-noon calculation produced a non-finite value"
        }
        return localStart.plusMillis((minutesFromUtcMidnight * 60_000.0).toLong())
            .atZone(zone)
    }

    /**
     * Solar hour angle for a target solar altitude. Returns null when the
     * requested altitude is geometrically unreachable for the supplied
     * latitude/declination pair. The returned magnitude is in [0, 180] degrees.
     */
    fun hourAngleDegrees(
        latitudeDegrees: Double,
        declinationDegrees: Double,
        altitudeDegrees: Double
    ): Double? {
        require(latitudeDegrees.isFinite() && latitudeDegrees in -90.0..90.0)
        require(declinationDegrees.isFinite() && declinationDegrees in -90.0..90.0)
        require(altitudeDegrees.isFinite() && altitudeDegrees in -90.0..90.0)

        val latitude = degreesToRadians(latitudeDegrees)
        val declination = degreesToRadians(declinationDegrees)
        val altitude = degreesToRadians(altitudeDegrees)
        val denominator = cos(latitude) * cos(declination)
        if (!denominator.isFinite() || kotlin.math.abs(denominator) < 1e-12) {
            return null
        }
        val cosine = (sin(altitude) - sin(latitude) * sin(declination)) / denominator
        if (!cosine.isFinite() || cosine !in -1.0..1.0) return null
        return radiansToDegrees(kotlin.math.acos(cosine))
    }

    fun normalizeDegrees(angle: Double): Double {
        require(angle.isFinite()) { "Angle must be finite" }
        val normalized = angle % 360.0
        return if (normalized < 0.0) normalized + 360.0 else normalized
    }

    /** Normalize an angle to the half-open interval [-180, 180). */
    fun signedDegrees(angle: Double): Double {
        val normalized = normalizeDegrees(angle + 180.0) - 180.0
        return if (normalized == 180.0) -180.0 else normalized
    }

    private fun degreesToRadians(value: Double): Double = value * PI / 180.0
    private fun radiansToDegrees(value: Double): Double = value * 180.0 / PI
}
