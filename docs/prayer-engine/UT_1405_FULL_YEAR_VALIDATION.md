# University of Tehran 1405: four-city full-year validation

**Scope:** direct regression of TimeMate's Kotlin prayer calculation engine against every published daily row in the four supplied official University of Tehran PDFs.  
**Coverage:** 4 cities × 365 dates × 6 published events = 8,760 comparisons.

## Pinned source documents

All four documents identify the University of Tehran, Institute of Geophysics. Each is a 12-page PDF with one page per Persian month.

| City | Printed coordinates | Original PDF SHA-256 |
|---|---|---|
| Tehran | 35.70 N, 51.42 E | `2035e940740b28f5f2722274c64b1fff6bcf9892de77fcd3f662a027effa3540` |
| Mashhad | 36.29 N, 59.62 E | `a4710277f44178fa7d2f04763965dbc208e452d00baa08555ba33e423dd21456` |
| Isfahan | 32.65 N, 51.67 E | `050f5abbd6ae7a470c3379c83cd28ddca20a38564e0ed9523939631c8ef9c876` |
| Shiraz | 29.61 N, 52.53 E | `550e0e1c515abcde01cad3146ea07a8c0a58798f8cd803976d878d0f0958c9f2` |

Official index: https://calendar.ut.ac.ir/اوقات-شرعی-مراکز-استانها

## Coverage and extraction

The Persian-month page lengths are 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30 and 29 rows. The Gregorian month starts are:

| Persian month | Gregorian start |
|---|---|
| Farvardin | 2026-03-21 |
| Ordibehesht | 2026-04-21 |
| Khordad | 2026-05-22 |
| Tir | 2026-06-22 |
| Mordad | 2026-07-23 |
| Shahrivar | 2026-08-23 |
| Mehr | 2026-09-23 |
| Aban | 2026-10-23 |
| Azar | 2026-11-22 |
| Dey | 2026-12-22 |
| Bahman | 2027-01-21 |
| Esfand | 2027-02-20 |

The extraction utility uses Poppler `pdftotext -layout`, checks each original PDF SHA-256, requires exactly 12 non-empty pages and the expected row count on every page, validates all six times and their chronological order, and writes a deterministic gzip fixture. The PDF text extractor emits the RTL table in the visual left-to-right column order (midnight, Maghrib, sunset, Dhuhr, sunrise, Fajr); the generator explicitly reverses it into the canonical event order.

The test-only fixture is compactly delta-encoded: each city's first day stores six minute-of-day values, followed by one signed daily delta per event. The generator and Kotlin test reconstruct every source value. The fixture is not bundled into the Android app.

- Fixture: `app/src/test/resources/prayer/ut-1405-four-city-full-year.txt.gz`
- Fixture SHA-256: `a9a18cc01cd6115d9ee802478282c8c3af568fe66366cc51d13db419a6e0ce4b`
- Rows: 1,460 city/date rows
- Event values: 8,760

Visual spot checks covered the first and last monthly pages for all four PDFs, plus a high-resolution review of the Mashhad Farvardin page. This is a structural and spot-visual review, not a claim that every printed cell was manually re-read from a rendered image.

## Comparison conventions

The official tables publish six columns only: Fajr, sunrise, Dhuhr, sunset, Maghrib and religious midnight. They do not publish Asr or Isha, so those events are excluded.

- Fajr, sunrise, Dhuhr, Maghrib and Jafari midnight use the existing Tehran calculation preset.
- Sunset uses the existing MWL sunset convention.
- The engine is evaluated at the coordinates printed in each official PDF, isolating calculation-method differences from the separate rounding in the app's city registry.
- Results are compared at whole-minute precision, matching the source table's published resolution.
- The pre-existing 48-row monthly-anchor test remains in place and continues to test the app's registered city coordinates.

## Final Kotlin CI results

The direct Kotlin regression passed in CI run #141 after the solar-position precision improvement.

| City | Comparisons | Maximum absolute difference | Mean absolute difference | Within one minute |
|---|---:|---:|---:|---:|
| Tehran | 2,190 | 1 minute | 0.492 minute | 2,190 |
| Mashhad | 2,190 | 1 minute | 0.505 minute | 2,190 |
| Isfahan | 2,190 | 1 minute | 0.499 minute | 2,190 |
| Shiraz | 2,190 | 1 minute | 0.488 minute | 2,190 |
| **Overall** | **8,760** | **1 minute** | **0.496 minute** | **8,760** |

All 8,760 comparisons are marked `WITHIN_1_MINUTE`. There are no remaining outliers above one minute.

The pre-change residual at Mashhad on 2026-04-15 Fajr (official 03:30, previous engine 03:28) now calculates as 03:29, a one-minute difference. This was corrected by the general solar model improvement: apparent solar position now uses Meeus/NOAA terms, solar noon is iterated to the equation-of-time fixed point, and each event re-evaluates declination at its candidate instant. The Tehran Fajr angle remains 17.7 degrees. No date-specific offset, correction table or global tolerance widening was introduced.

Issue #50 is addressed by PR #51. Issue #38 remains open for final acceptance review; this report records the full-year validation evidence.

## Reproduction

With the four original PDFs in a local directory and Poppler installed:

```sh
python3 tools/prayer-times/build_ut_1405_full_year_fixture.py --pdf-dir /path/to/pdfs
```

To validate the committed fixture without the PDFs:

```sh
python3 tools/prayer-times/build_ut_1405_full_year_fixture.py
```

The Kotlin test writes a machine-readable report to `app/build/reports/prayer-times/ut-1405-four-city-full-year-comparisons.csv`. CI uploads this report as an artifact.
