# University of Tehran comparison and accuracy status

## Reproducible Tehran 1405 comparison

Run:

```sh
python3 tools/prayer-times/validate_tehran_asset.py
python3 tools/prayer-times/compare_tehran_engine_to_official.py
```

The comparison reads the checksum-pinned University of Tehran Tehran 1405 dataset already bundled in the app and compares all 365 days and six published events with a Python parity implementation of the Kotlin solar formulas. It reports mean, median, maximum absolute difference and the count within one minute for each event.

Two coordinate sets are compared independently:

- Coordinates printed in the official Tehran PDF: 35.70 N, 51.42 E.
- Current production city registry coordinates: 35.6892 N, 51.3890 E.

The report is written to `build/reports/prayer-times/tehran-1405-comparison.json`. This is a diagnostic report, not a claim that calculated values are official UT values. No blanket offset is applied and no discrepancy is hidden.

## Four-city official reference validation

Four official University of Tehran 1405 PDFs were subsequently supplied and checksum-verified for Tehran, Mashhad, Isfahan and Shiraz. A deterministic test fixture now covers every published daily row: 1,460 city/date rows and 8,760 event comparisons. The full source hashes, printed coordinates, extraction rules, visual spot-check scope and discrepancy policy are documented in [UT_1405_FULL_YEAR_VALIDATION.md](UT_1405_FULL_YEAR_VALIDATION.md).

The Android runtime still bundles only the Tehran 1405 dataset. The four-city fixture is test-only and does not silently expand runtime official-data coverage. The full-year Kotlin test evaluates the engine at the coordinates printed in each PDF; the existing 48-row monthly test separately evaluates the app's registered city coordinates.

Do not add a city to the runtime official dataset registry or bundle its values until a separate dataset adapter and source validation are explicitly approved. Do not substitute third-party times or generated values for the official PDF.

## Method and event caveats

- The Tehran preset parameters are Fajr 17.7 degrees, Isha 14 degrees, Maghrib solar depression 4.5 degrees, and Jafari midnight from sunset to following Fajr.
- The six events in the Tehran table are Fajr, sunrise, Dhuhr, sunset, Maghrib, and religious midnight. It does not publish Asr or Isha in this six-column dataset, so those events cannot be compared against this source.
- The script is a Python parity implementation of the Kotlin equations. It is useful for broad 365-day diagnostics but is not a substitute for direct Kotlin tests against the same reference rows.
- No universal tolerance is asserted until the reference publication's rounding and conventions have been established. The report records observed differences transparently.

## Follow-up required

1. Obtain the actual official UT PDF for multiple provincial capitals and add checksum-pinned fixtures.
2. Add direct Kotlin regression tests for selected dates from each verified city and season.
3. Investigate discrepancies by coordinate, solar method, time-zone conversion, local date, and event convention before changing production formulas.
4. Only then define a source-backed tolerance and mark multi-city validation complete.
