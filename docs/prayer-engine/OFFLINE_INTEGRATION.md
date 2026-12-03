# Offline prayer engine integration

## Runtime source policy

All prayer-time consumers should use `OfflinePrayerTimesRepository`.
- Tehran, 2026-03-21 through 2027-03-20: use the bundled, checksum-validated University of Tehran 1405 dataset.
- Other supported Iranian cities and dates: calculate locally with `PrayerCalculationEngine`, WGS84 city coordinates, and each city's IANA zone.
- No runtime network request, PDF download, or PDF parsing is used by this repository.
- If solar geometry cannot produce a required event, the repository returns unavailable rather than fabricating a time.

## Connected consumers

- Prayer-times Compose screen: reads today and tomorrow through `OfflinePrayerTimesRepository`.
- All five prayer widgets: use the same repository and next-prayer engine.
- City registry: the prayer contract now maps the 20-city registry, including coordinates and timezone IDs.

## Notifications and alarm scope

The current app has general user-created alarms, reminders, and hourly chime scheduling. It does not contain a prayer-specific notification/alarm feature or prayer-event preference model. This integration does not silently convert general alarms into adhan notifications or create unsolicited audible alerts. A prayer notification feature requires explicit product decisions (which events, sound/vibration, per-event enablement, quiet mode, exact-alarm fallback, and reboot/time-zone rescheduling) and remains a follow-up rather than being represented as completed.

## Validation caveat

The UT Tehran annual asset is checksum-validated and preserved as the authoritative source for its covered dates. The astronomical engine is integrated as offline fallback and city calculation, but multi-city/multi-season comparison against official UT tables remains a required accuracy validation task. Do not describe calculated city outputs as UT-published values.
