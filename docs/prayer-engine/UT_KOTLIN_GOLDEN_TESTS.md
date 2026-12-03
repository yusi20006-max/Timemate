# Direct Kotlin validation against University of Tehran tables

## Tehran 1405 seasonal golden rows

The production Kotlin engine is tested directly against six events published in the official Tehran 1405 monthly tables, using the coordinates printed in the PDF footer and the city's IANA zone.

| Local date | Season | Fajr | Sunrise | Dhuhr | Sunset | Maghrib | Religious midnight |
|---|---|---:|---:|---:|---:|---:|---:|
| 2026-03-21 | Spring | 04:43 | 06:07 | 12:12 | 18:17 | 18:35 | 23:29 |
| 2026-06-22 | Summer | 03:02 | 04:49 | 12:06 | 19:24 | 19:45 | 23:13 |
| 2026-09-23 | Autumn | 04:29 | 05:53 | 11:57 | 18:00 | 18:18 | 23:15 |
| 2026-12-22 | Winter | 05:41 | 07:11 | 12:03 | 16:55 | 17:15 | 23:18 |

The test compares Fajr, sunrise, Dhuhr, sunset, Maghrib and religious midnight. The official six-column timetable does not publish Asr or Isha, so neither is synthesized or compared.

## Primary source and integrity

- Authority: University of Tehran, Institute of Geophysics, Calendar Center.
- Official index: https://calendar.ut.ac.ir/fa/اوقات-شرعي-مراکز-استانها
- Official Tehran PDF: https://calendar.ut.ac.ir/documents/2139738/7098005/Tehran1405.pdf/326ce4fc-cf06-a78d-9d40-e45af83612a4
- PDF SHA-256 recorded in the existing bundled dataset source manifest: 2035e940740b28f5f2722274c64b1fff6bcf9892de77fcd3f662a027effa3540
- PDF footer coordinates: 35.70° N, 51.42° E.
- Time zone: Asia/Tehran.
- The existing asset validation workflow checks the bundled source manifest and complete 365-day dataset before running these regression tests.

The direct official PDF endpoint was not retrievable by the current web/container environment during this pass. The source URL and checksum are therefore reused from the already-reviewed and CI-validated Tehran 1405 bundled asset, rather than claiming a new download in this change.

## Test policy

- Production Kotlin PrayerCalculationEngine is called directly.
- Values are compared at minute precision with a maximum one-minute tolerance because the printed source values are minute-rounded.
- Test logs show each expected value, calculated value and absolute difference.
- A failure must be investigated in the source coordinates, method parameters, event convention, timezone conversion or rounding. No blanket offset is applied.
- This is Tehran-only. It does not complete Issue #38's multi-city acceptance criteria.

## Remaining work for Issue #38

The official 1405 index contains separate PDFs for provincial centres. Before adding a city fixture, obtain the exact official PDF, record its direct URL and SHA-256, confirm its printed coordinates and table layout, then add real seasonal rows and direct Kotlin assertions. Do not copy times from aggregators or generate expected rows from the calculator.
