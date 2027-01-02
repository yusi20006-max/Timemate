package ir.timemate.app.prayer

import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.tan
import kotlin.math.roundToLong

/** Convention used to define the midpoint of the Islamic night. */
enum class MidnightConvention {
    STANDARD,
    JAFARI
}

/** How Maghrib is defined for a calculation method. */
sealed interface MaghribConvention {
    data object Sunset : MaghribConvention
    data class SolarAngle(val degrees: Double) : MaghribConvention {
        init {
            require(degrees.isFinite() && degrees in 0.0..30.0) {
                "Maghrib angle must be finite and between 0 and 30 degrees"
            }
        }
    }
}

/** Explicit, configurable prayer calculation parameters. */
data class PrayerCalculationParameters(
    val fajrAngle: Double,
    val ishaAngle: Double,
    val maghrib: MaghribConvention,
    val asrShadowFactor: Double = 1.0,
    val midnightConvention: MidnightConvention = MidnightConvention.STANDARD,
    val sunriseSunsetAltitude: Double = -0.833
) {
    init {
        require(fajrAngle.isFinite() && fajrAngle in 0.0..30.0)
        require(ishaAngle.isFinite() && ishaAngle in 0.0..30.0)
        require(asrShadowFactor.isFinite() && asrShadowFactor in 1.0..2.0)
        require(sunriseSunsetAltitude.isFinite() && sunriseSunsetAltitude in -2.0..0.0)
    }
}

/** Presets reviewed from PrayerChime. */
enum class PrayerCalculationMethod(
    val displayName: String,
    val parameters: PrayerCalculationParameters,
    val isApproximation: Boolean = false
) {
    TEHRAN(
        "Tehran / Institute of Geophysics",
        PrayerCalculationParameters(17.7, 14.0, MaghribConvention.SolarAngle(4.5),
            midnightConvention = MidnightConvention.JAFARI)
    ),
    JAFARI(
        "Jafari",
        PrayerCalculationParameters(16.0, 14.0, MaghribConvention.SolarAngle(4.0),
            midnightConvention = MidnightConvention.JAFARI)
    ),
    ISNA(
        "ISNA",
        PrayerCalculationParameters(15.0, 15.0, MaghribConvention.Sunset)
    ),
    MWL(
        "Muslim World League",
        PrayerCalculationParameters(18.0, 17.0, MaghribConvention.Sunset)
    ),
    UMM_AL_QURA_ANGLE_APPROXIMATION(
        "Umm al-Qura (angle approximation)",
        PrayerCalculationParameters(18.5, 18.5, MaghribConvention.Sunset),
        isApproximation = true
    )
}

enum class CalculatedPrayerEvent {
    FAJR, SUNRISE, DHUHR, ASR, SUNSET, MAGHRIB, ISHA, MIDNIGHT
}

sealed interface PrayerEventResult {
    data class Available(val at: ZonedDateTime) : PrayerEventResult
    data class Unavailable(val reason: String) : PrayerEventResult
}

data class CalculatedPrayerTimes(
    val date: LocalDate,
    val zone: ZoneId,
    val coordinates: SolarCoordinates,
    val method: PrayerCalculationMethod?,
    val parameters: PrayerCalculationParameters,
    val events: Map<CalculatedPrayerEvent, PrayerEventResult>
) {
    operator fun get(event: CalculatedPrayerEvent): PrayerEventResult =
        events[event] ?: PrayerEventResult.Unavailable("Event was not calculated")
}

object PrayerCalculationEngine {
    private const val MINUTES_PER_DEGREE = 4.0
    private const val SECONDS_PER_DEGREE = MINUTES_PER_DEGREE * 60.0
    private const val NANOS_PER_SECOND = 1_000_000_000.0
    private const val MAX_EVENT_ITERATIONS = 8
    private const val RADIANS_TO_DEGREES = 180.0 / PI

    fun calculate(
        date: LocalDate,
        coordinates: SolarCoordinates,
        zone: ZoneId,
        method: PrayerCalculationMethod
    ): CalculatedPrayerTimes = calculate(date, coordinates, zone, method.parameters, method)

    fun calculate(
        date: LocalDate,
        coordinates: SolarCoordinates,
        zone: ZoneId,
        parameters: PrayerCalculationParameters
    ): CalculatedPrayerTimes = calculate(date, coordinates, zone, parameters, null)

    private fun calculate(
        date: LocalDate,
        coordinates: SolarCoordinates,
        zone: ZoneId,
        parameters: PrayerCalculationParameters,
        method: PrayerCalculationMethod?
    ): CalculatedPrayerTimes {
        val today = calculateDayEvents(date, coordinates, zone, parameters)
        val tomorrow = calculateDayEvents(date.plusDays(1), coordinates, zone, parameters)
        val sunset = today[CalculatedPrayerEvent.SUNSET]
            ?: PrayerEventResult.Unavailable("Sunset event was not produced")
        val nightEnd = when (parameters.midnightConvention) {
            MidnightConvention.STANDARD -> tomorrow[CalculatedPrayerEvent.SUNRISE]
            MidnightConvention.JAFARI -> tomorrow[CalculatedPrayerEvent.FAJR]
        } ?: PrayerEventResult.Unavailable("Night-end event was not produced")
        val midnight = midpoint(sunset, nightEnd)
        val events = today.toMutableMap()
        events[CalculatedPrayerEvent.MIDNIGHT] = midnight
        return CalculatedPrayerTimes(date, zone, coordinates, method, parameters, events.toMap())
    }

    private fun calculateDayEvents(
        date: LocalDate,
        coordinates: SolarCoordinates,
        zone: ZoneId,
        parameters: PrayerCalculationParameters
    ): Map<CalculatedPrayerEvent, PrayerEventResult> {
        val noon = runCatching { SolarCalculator.solarNoon(date, coordinates, zone) }
            .getOrElse { return unavailableDay("Solar noon unavailable: ${it.message}") }
        val declinationAtNoon = runCatching {
            SolarCalculator.solarPosition(noon.toInstant()).declinationDegrees
        }.getOrElse { return unavailableDay("Solar position unavailable: ${it.message}") }

        fun eventAtAltitude(altitude: Double, afterNoon: Boolean): PrayerEventResult {
            fun instantAtHourAngle(angleDegrees: Double): ZonedDateTime {
                val offsetNanos = (angleDegrees * SECONDS_PER_DEGREE * NANOS_PER_SECOND).roundToLong()
                return if (afterNoon) noon.plusNanos(offsetNanos) else noon.minusNanos(offsetNanos)
            }

            var angle = SolarCalculator.hourAngleDegrees(
                coordinates.latitude, declinationAtNoon, altitude
            ) ?: return PrayerEventResult.Unavailable(
                "Solar altitude ${altitude}° is unreachable at this latitude and date"
            )
            var candidate = instantAtHourAngle(angle)

            repeat(MAX_EVENT_ITERATIONS) {
                val eventDeclination = runCatching {
                    SolarCalculator.solarPosition(candidate.toInstant()).declinationDegrees
                }.getOrElse {
                    return PrayerEventResult.Unavailable("Solar position unavailable at event: ${it.message}")
                }
                angle = SolarCalculator.hourAngleDegrees(
                    coordinates.latitude, eventDeclination, altitude
                ) ?: return PrayerEventResult.Unavailable(
                    "Solar altitude ${altitude}° is unreachable at this latitude and date"
                )
                val updated = instantAtHourAngle(angle)
                val differenceMillis = abs(Duration.between(candidate, updated).toMillis())
                candidate = updated
                if (differenceMillis <= 1L) {
                    return PrayerEventResult.Available(candidate)
                }
            }
            return PrayerEventResult.Unavailable(
                "Solar event iteration did not converge after $MAX_EVENT_ITERATIONS iterations"
            )
        }

        val asrAltitude = asrAltitudeDegrees(
            coordinates.latitude, declinationAtNoon, parameters.asrShadowFactor
        ) ?: Double.NaN
        val maghrib = when (val convention = parameters.maghrib) {
            MaghribConvention.Sunset -> eventAtAltitude(parameters.sunriseSunsetAltitude, true)
            is MaghribConvention.SolarAngle -> eventAtAltitude(-convention.degrees, true)
        }

        return linkedMapOf(
            CalculatedPrayerEvent.FAJR to eventAtAltitude(-parameters.fajrAngle, false),
            CalculatedPrayerEvent.SUNRISE to eventAtAltitude(parameters.sunriseSunsetAltitude, false),
            CalculatedPrayerEvent.DHUHR to PrayerEventResult.Available(noon),
            CalculatedPrayerEvent.ASR to if (asrAltitude.isFinite()) {
                eventAtAltitude(asrAltitude, true)
            } else {
                PrayerEventResult.Unavailable("Asr altitude is undefined for this geometry")
            },
            CalculatedPrayerEvent.SUNSET to eventAtAltitude(parameters.sunriseSunsetAltitude, true),
            CalculatedPrayerEvent.MAGHRIB to maghrib,
            CalculatedPrayerEvent.ISHA to eventAtAltitude(-parameters.ishaAngle, true)
        )
    }

    private fun asrAltitudeDegrees(
        latitude: Double,
        declination: Double,
        shadowFactor: Double
    ): Double? {
        val tangent = tan(Math.toRadians(abs(latitude - declination)))
        val denominator = shadowFactor + tangent
        if (!denominator.isFinite() || denominator <= 0.0) return null
        val altitude = atan(1.0 / denominator) * RADIANS_TO_DEGREES
        return altitude.takeIf { it.isFinite() && it in 0.0..90.0 }
    }

    private fun midpoint(
        start: PrayerEventResult,
        end: PrayerEventResult
    ): PrayerEventResult {
        val startAt = (start as? PrayerEventResult.Available)?.at
            ?: return PrayerEventResult.Unavailable("Midnight start event is unavailable")
        val endAt = (end as? PrayerEventResult.Available)?.at
            ?: return PrayerEventResult.Unavailable("Midnight end event is unavailable")
        val duration = Duration.between(startAt, endAt)
        if (duration.isNegative || duration.isZero) {
            return PrayerEventResult.Unavailable("Night interval is not positive")
        }
        return PrayerEventResult.Available(startAt.plusNanos(duration.toNanos() / 2))
    }

    private fun unavailableDay(reason: String): Map<CalculatedPrayerEvent, PrayerEventResult> =
        CalculatedPrayerEvent.entries
            .filter { it != CalculatedPrayerEvent.MIDNIGHT }
            .associateWith { PrayerEventResult.Unavailable(reason) }
}
