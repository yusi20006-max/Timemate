package ir.timemate.app.prayer

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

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
 * Apparent geocentric solar position for an instant.
 *
 * Angles are in degrees. Equation of time is in minutes, positive when apparent
 * solar time is ahead of mean solar time. The position uses the Meeus/NOAA
 * apparent-longitude, obliquity and equation-of-time terms rather than the
 * earlier low-order mean-longitude approximation.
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
    private const val DAYS_PER_JULIAN_CENTURY = 36_525.0
    private val UTC: ZoneId = ZoneId.of("UTC")

    fun julianDay(instant: Instant): Double {
        val value = UNIX_EPOCH_JULIAN_DAY +
            instant.toEpochMilli().toDouble() / MILLIS_PER_DAY
        require(value.isFinite()) { "Instant is outside supported Julian-day range" }
        return value
    }

    fun dayOfYear(date: LocalDate): Int = date.dayOfYear

    fun solarPosition(instant: Instant): SolarPosition {
        val jd = julianDay(instant)
        val centuries = (jd - J2000) / DAYS_PER_JULIAN_CENTURY

        val meanLongitude = normalizeDegrees(
            280.46646 + centuries * (36_000.76983 + centuries * 0.0003032)
        )
        val meanAnomaly = normalizeDegrees(
            357.52911 + centuries * (35_999.05029 - 0.0001537 * centuries)
        )
        val meanAnomalyRadians = degreesToRadians(meanAnomaly)
        val eccentricity = 0.016708634 -
            centuries * (0.000042037 + 0.0000001267 * centuries)

        val equationOfCenter =
            sin(meanAnomalyRadians) *
                (1.914602 - centuries * (0.004817 + 0.000014 * centuries)) +
                sin(2.0 * meanAnomalyRadians) * (0.019993 - 0.000101 * centuries) +
                sin(3.0 * meanAnomalyRadians) * 0.000289

        val trueLongitude = meanLongitude + equationOfCenter
        val omega = 125.04 - 1_934.136 * centuries
        val apparentLongitude = normalizeDegrees(
            trueLongitude - 0.00569 -
                0.00478 * sin(degreesToRadians(omega))
        )

        val meanObliquityArcSeconds = 21.448 -
            centuries * (
                46.815 + centuries * (0.00059 - centuries * 0.001813)
            )
        val meanObliquity = 23.0 + (26.0 + meanObliquityArcSeconds / 60.0) / 60.0
        val trueObliquity = meanObliquity +
            0.00256 * cos(degreesToRadians(omega))
        val apparentLongitudeRadians = degreesToRadians(apparentLongitude)
        val trueObliquityRadians = degreesToRadians(trueObliquity)

        val declination = radiansToDegrees(
            asin(sin(trueObliquityRadians) * sin(apparentLongitudeRadians))
        )

        // NOAA's compact equation-of-time form, evaluated with apparent obliquity.
        val y = tan(trueObliquityRadians / 2.0).let { it * it }
        val meanLongitudeRadians = degreesToRadians(meanLongitude)
        val equationOfTimeRadians =
            y * sin(2.0 * meanLongitudeRadians) -
                2.0 * eccentricity * sin(meanAnomalyRadians) +
                4.0 * eccentricity * y * sin(meanAnomalyRadians) *
                cos(2.0 * meanLongitudeRadians) -
                0.5 * y * y * sin(4.0 * meanLongitudeRadians) -
                1.25 * eccentricity * eccentricity * sin(2.0 * meanAnomalyRadians)
        val equationOfTimeMinutes = 4.0 * radiansToDegrees(equationOfTimeRadians)

        val result = SolarPosition(
            julianDay = jd,
            dayOfYear = instant.atZone(UTC).dayOfYear,
            meanAnomalyDegrees = meanAnomaly,
            eclipticLongitudeDegrees = apparentLongitude,
            declinationDegrees = declination,
            equationOfTimeMinutes = equationOfTimeMinutes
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
     * Returns local apparent solar noon. Equation of time is re-evaluated at
     * the current noon estimate until the instant converges to millisecond precision.
     */
    fun solarNoon(
        date: LocalDate,
        coordinates: SolarCoordinates,
        zone: ZoneId
    ): ZonedDateTime {
        val estimate = date.atTime(12, 0).atZone(zone).toInstant()
        val utcMidnight = estimate.atZone(UTC).toLocalDate()
            .atStartOfDay(UTC).toInstant()

        var noon = utcMidnight.plusMillis(
            ((720.0 - 4.0 * coordinates.longitude -
                solarPosition(estimate).equationOfTimeMinutes) * 60_000.0).roundToLong()
        )
        repeat(4) {
            val next = utcMidnight.plusMillis(
                ((720.0 - 4.0 * coordinates.longitude -
                    solarPosition(noon).equationOfTimeMinutes) * 60_000.0).roundToLong()
            )
            val differenceMillis = kotlin.math.abs(next.toEpochMilli() - noon.toEpochMilli())
            noon = next
            if (differenceMillis <= 1L) return noon.atZone(zone)
        }
        return noon.atZone(zone)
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
