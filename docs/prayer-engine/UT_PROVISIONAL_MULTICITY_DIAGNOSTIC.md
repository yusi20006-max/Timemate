# Provisional multi-city diagnostic: University of Tehran 1405

## Status

**UNVERIFIED / DIAGNOSTIC ONLY.** This is not an official reference dataset and does not complete Issue #38.

The 16 rows below are transcribed from a third-party RTLY-Kit test fixture. Its documentation attributes them to the University of Tehran Calendar Center's 1405 provincial-centre tables and says there is one official PDF per city. However, the pinned upstream fixture does not record the direct PDF URL for each city, PDF bytes or SHA-256, page numbers, or a row-level extraction trail. The TimeMate test therefore treats the values as provisional observations only.

## Pinned upstream transcription

- Repository: https://github.com/ehsanenaloo/RTLY-Kit
- Commit: `04d0018873faf600857f09380fa7a7670d9fc30d`
- File: `tests/Unit/Prayer/PrayerTimesPublishedTablesTest.php`
- File blob SHA: `e56ff28541c4d1663560533d666801e28447905c`
- Source file URL: https://github.com/ehsanenaloo/RTLY-Kit/blob/04d0018873faf600857f09380fa7a7670d9fc30d/tests/Unit/Prayer/PrayerTimesPublishedTablesTest.php
- Upstream retrieval date for its claimed source review: 2026-10-08, as stated in RTLY-Kit's test/docblocks.
- Claimed authority: University of Tehran, Institute of Geophysics, Calendar Center, `Awqat-e Shar'i of provincial centres, Solar Hijri year 1405`.
- Official portal cited upstream: https://calendar.ut.ac.ir/

## Included sample coverage

16 rows: Tehran, Mashhad, Isfahan and Shiraz, each at 2026-03-21, 2026-06-21, 2026-09-23 and 2026-12-21.

Each row has five values: Fajr, sunrise, Dhuhr, sunset and Maghrib. The upstream test computes the sunset column with its MWL sunset convention and the other four events with the Tehran preset. The diagnostic intentionally mirrors that split so the comparison is like-for-like with the upstream test.

The upstream test declares a two-minute tolerance and says its observed maximum was one minute. TimeMate does **not** adopt that tolerance as an official accuracy criterion because the underlying city PDFs have not been independently retrieved and inspected.

## TimeMate diagnostic

Run the focused test:

```sh
gradle :app:testDebugUnitTest --tests ir.timemate.app.prayer.ProvisionalUtMultiCityDiagnosticTest
```

The test calls the production Kotlin `PrayerCalculationEngine` with the current `IranianCities` registry coordinates and each city's IANA time zone. It reports signed and absolute differences for all 80 event comparisons, plus per-city maximum and mean absolute differences.

The test only asserts that all 16 rows and 80 event calculations are structurally available. It deliberately has no minute-accuracy assertion. A passing test means the diagnostic ran, **not** that the engine has passed official multi-city validation.

## Important provenance and interpretation limits

1. The source values are third-party transcriptions, not PDF bytes verified by TimeMate.
2. RTLY-Kit points to the official portal generally but does not pin one direct official PDF URL per city in this fixture.
3. No city PDF SHA-256, page number, table image, or extraction log is available in the upstream fixture.
4. City coordinates in this diagnostic come from TimeMate's existing city registry, attributed there to GeoNames; they are not asserted to be the coordinates printed in the official PDFs.
5. This fixture does not include official midnight values. It does not compare Asr or Isha.
6. The 2-minute tolerance in RTLY-Kit is not imported as a TimeMate acceptance threshold.
7. No production calculation parameters, bundled Tehran asset, runtime repository behavior, or UI are changed by this diagnostic.

## Required evidence to promote a city to VERIFIED

For each city, obtain and preserve:
- direct official PDF URL from the University of Tehran portal;
- exact PDF bytes and SHA-256;
- retrieval date;
- city name and printed coordinates;
- page/month and exact source row for every selected date;
- event-column mapping and the official local-time/time-zone convention;
- independent transcription review.

Only then move that city's rows into a separately named verified fixture, add a source-backed tolerance, and treat the comparison as official evidence. Until then every diagnostic line remains `UNVERIFIED`.

## Issue #38 status

This work advances test instrumentation and surfaces candidate multi-city discrepancies. It does not meet the issue's acceptance criteria for official multi-city seasonal validation. The checksum-pinned Tehran 1405 asset and existing direct Kotlin Tehran golden test remain unchanged.
