# Prayer Calculation Methods

This document describes the local calculation API introduced in Issue #30.

## Event model

`PrayerCalculationEngine.calculate(date, coordinates, zone, method)` returns a
`CalculatedPrayerTimes` object. Events are keyed by `CalculatedPrayerEvent`.
Each event is either `PrayerEventResult.Available(ZonedDateTime)` or
`PrayerEventResult.Unavailable(reason)`. A missing astronomical event is never
silently clamped to a boundary or converted into a fabricated time.

The calculator is pure Kotlin and performs no network, file, Android-context,
or system-clock access. The caller supplies the civil date, validated
latitude/longitude, and Java `ZoneId`.

## Presets adapted from PrayerChime

| Preset | Fajr | Isha | Maghrib | Midnight |
|---|---:|---:|---|---|
| Tehran / Institute of Geophysics | 17.7° | 14° | Sun 4.5° below horizon | Jafari |
| Jafari | 16° | 14° | Sun 4° below horizon | Jafari |
| ISNA | 15° | 15° | Sunset | Standard |
| MWL | 18° | 17° | Sunset | Standard |
| Umm al-Qura angle approximation | 18.5° | 18.5° | Sunset | Standard |

Angles are degrees below the horizon. These are source-code preset mappings,
not a claim that the Tehran preset has been validated against the University
of Tehran's published annual tables. Issue #31 owns that independent validation.
The Umm al-Qura entry is explicitly an angle approximation, not the
fixed-interval Umm al-Qura convention.

## Configurable parameters

- Fajr and Isha twilight angles: 0° to 30°.
- Maghrib: sunset or an explicit solar depression angle.
- Asr shadow factor: 1 (standard) or 2 (Hanafi).
- Sunrise/sunset apparent altitude: defaults to -0.833°.
- Midnight: Standard (sunset to following sunrise) or Jafari (sunset to following Fajr).

## Calculation conventions

- Apparent geocentric solar longitude, true obliquity, declination and equation of time use the compact Meeus/NOAA solar terms.
- Solar noon iterates the equation of time to a millisecond-level fixed point using east-positive longitude.
- Sunrise, sunset, Fajr, Isha and angle-based Maghrib solve the solar hour-angle equation iteratively, re-evaluating declination at each candidate event instant.
- Asr altitude is derived from the supplied shadow factor and the absolute latitude/declination difference.
- Midnight is the temporal midpoint of the selected night interval, using the following civil day's calculated endpoint.
- Event timestamps are returned in the supplied `ZoneId`; formatting and Persian digit localization remain outside this domain layer.

## Limits and follow-up

This is a compact analytic solar approximation, not a full numerical ephemeris.
The event solver re-evaluates the apparent solar declination at the candidate
event time rather than holding the solar-noon declination constant. Polar-day/night
and other unreachable or non-convergent events are returned as unavailable; the last unconverged estimate is never exposed as a real prayer time. No high-latitude fallback
policy is applied here. Full-year comparison against the checksum-pinned University
of Tehran 1405 fixtures is tracked in Issues #38 and #50.
