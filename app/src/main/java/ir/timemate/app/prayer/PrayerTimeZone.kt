package ir.timemate.app.prayer

import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Resolves prayer calculation instants into a city's civil time.
 * Never stores a fixed UTC offset: IANA rules are applied by ZoneId.
 */
object PrayerTimeZone {
    const val IRAN_DEFAULT_ID: String = "Asia/Tehran"

    fun zone(zoneId: String): ZoneId = ZoneId.of(zoneId)

    fun iranDefault(): ZoneId = zone(IRAN_DEFAULT_ID)

    fun localDateTime(instant: java.time.Instant, zoneId: String): ZonedDateTime =
        instant.atZone(zone(zoneId))

    fun startOfLocalDay(date: java.time.LocalDate, zoneId: String): java.time.Instant =
        date.atStartOfDay(zone(zoneId)).toInstant()

    fun nextLocalDay(date: java.time.LocalDate, zoneId: String): java.time.Instant =
        date.plusDays(1).atStartOfDay(zone(zoneId)).toInstant()
}
