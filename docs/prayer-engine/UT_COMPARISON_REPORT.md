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

## Scope limitation: other cities

The repository currently contains only the reviewed Tehran 1405 official PDF asset. The official UT portal page is recorded at https://calendar.ut.ac.ir/اوقات-شرعی-مراکز-استانها, but this implementation environment could not retrieve verifiable city-specific PDF files and checksums for other provincial capitals. Therefore this PR does not fabricate multi-city reference fixtures or claim cross-city validation.

Before adding a city fixture, archive the actual UT PDF and record its direct official URL, retrieval date, SHA-256, city name, source coordinates, timezone, year, and extraction method. The generator must validate the actual PDF contents. Do not copy times from third-party sites or generate reference rows from the engine itself.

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
