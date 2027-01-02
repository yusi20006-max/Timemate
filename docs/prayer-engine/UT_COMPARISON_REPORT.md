# University of Tehran comparison and accuracy status

## Reproducible Tehran 1405 comparison

Run:

```sh
python3 tools/prayer-times/validate_tehran_asset.py
python3 tools/prayer-times/compare_tehran_engine_to_official.py
```

The comparison reads the checksum-pinned University of Tehran Tehran 1405 dataset bundled in the app and compares all 365 days and six published events with a Python parity implementation. It reports mean, median, maximum absolute difference and the count within one minute for each event.

Two coordinate sets are compared independently:

- Coordinates printed in the official Tehran PDF: 35.70 N, 51.42 E.
- Current production city registry coordinates: 35.6892 N, 51.3890 E.

The report is written to `build/reports/prayer-times/tehran-1405-comparison.json`. This remains a diagnostic report, not a claim that calculated values are official UT values. No blanket offset is applied and no discrepancy is hidden.

## Four-city official reference validation

Four official University of Tehran 1405 PDFs were checksum-verified for Tehran, Mashhad, Isfahan and Shiraz. A deterministic test fixture covers every published daily row: 1,460 city/date rows and 8,760 event comparisons. The full source hashes, printed coordinates, extraction rules, visual spot-check scope and final results are documented in [UT_1405_FULL_YEAR_VALIDATION.md](UT_1405_FULL_YEAR_VALIDATION.md).

The direct Kotlin test evaluates all six published events at the coordinates printed in each PDF. CI run #141 passed all 8,760 comparisons within one minute; the maximum absolute difference is one minute and the overall mean absolute difference is 0.496 minute. The existing 48-row monthly-anchor test remains as a complementary check using the app's registered city coordinates.

The Android runtime still bundles only the Tehran 1405 dataset. The four-city fixture is test-only and does not silently expand runtime official-data coverage. Do not add a city to the runtime official dataset registry or bundle its values until a separate dataset adapter and source validation are explicitly approved. Do not substitute third-party times or generated values for the official PDF.

## Method and event caveats

- The Tehran preset parameters remain Fajr 17.7 degrees, Isha 14 degrees, Maghrib solar depression 4.5 degrees, and Jafari midnight from sunset to following Fajr.
- The six events in the UT tables are Fajr, sunrise, Dhuhr, sunset, Maghrib, and religious midnight. The PDFs do not publish Asr or Isha in this six-column dataset, so those events cannot be compared against this source.
- The solar engine uses compact Meeus/NOAA apparent-sun terms and iteratively solves solar noon and each altitude-based event. It is an analytic model, not a full numerical ephemeris.
- The one-minute acceptance threshold is enforced by the direct Kotlin full-year regression. The test records event-level source and calculated values in a CI artifact.

## Remaining scope

1. Issue #38 remains open for final acceptance review of the full-year validation evidence.
2. Runtime official reference coverage remains Tehran 1405 only; the four-city validation fixture is not a runtime dataset.
3. Official 1406 data remains blocked until the official annual PDF is published, retrieved and validated. No values are inferred from 1405.
