# University of Tehran reference validation

## Scope of this first validation tranche

The first automated golden set compares the Tehran preset with four dates from the official Tehran 1405 prayer-time tables, covering the four seasonal turning points:

| Local date | Seasonal sample | Fajr | Sunrise | Dhuhr | Sunset | Maghrib | Religious midnight |
|---|---|---:|---:|---:|---:|---:|---:|
| 2026-03-21 | Spring / 1 Farvardin | 04:43 | 06:07 | 12:12 | 18:17 | 18:35 | 23:29 |
| 2026-06-22 | Summer | 03:02 | 04:49 | 12:06 | 19:24 | 19:45 | 23:13 |
| 2026-09-23 | Autumn | 04:29 | 05:53 | 11:57 | 18:00 | 18:18 | 23:15 |
| 2026-12-22 | Winter | 05:41 | 07:11 | 12:03 | 16:55 | 17:15 | 23:18 |

These values are transcribed from the University of Tehran Calendar Center's official Tehran 1405 monthly prayer-time PDFs. The source PDF states the calculation coordinates as 35.70° N, 51.42° E and uses Asia/Tehran. The official table publishes Fajr, sunrise, Dhuhr, sunset, Maghrib and religious midnight. It does not publish Asr or Isha; those events are not compared or inferred.

## Sources

- Official index: https://calendar.ut.ac.ir/fa/اوقات-شرعي-مراکز-استانها
- Official Tehran PDF: https://calendar.ut.ac.ir/documents/2139738/7098005/Tehran1405.pdf/326ce4fc-cf06-a78d-9d40-e45af83612a4
- The Institute's 1405 page states that the Council's approved calculation method is followed. The page's calculation-basis field is blank, so no additional parameters are inferred from that page.
- PDF footer coordinates: 35.70 N, 51.42 E.
- A publicly available technical inspection of the same official PDF records its six columns and confirms that the midnight convention is sunset to the following Fajr. This is corroborating documentation, not a replacement authority: https://github.com/codixor/rs-salah/blob/main/docs/sources/RETRY.md

## Comparison policy

- UniversityOfTehranReferenceValidationTest executes the production Kotlin engine with the Tehran preset and official PDF coordinates.
- Each published event is compared to the nearest local minute.
- Current test tolerance is at most one minute, appropriate to the source's minute-rounded printed values.
- Test output logs expected time, calculated time and absolute minute difference for every event.
- A failure must be investigated in coordinates, method parameters, event convention, timezone conversion or rounding. Do not apply a blanket offset.
- No Asr/Isha values are fabricated because the official table has no such columns.

## Integrity and coverage limitations

- The official PDF URL and source document identity are recorded above.
- The PDF's SHA-256 has not yet been independently recorded in this repository. Do not invent a checksum. The official host returned an inaccessible response to the current retrieval environment; the hash must be captured from a successful direct download before this source manifest can claim checksum verification.
- This tranche validates Tehran only. It does not satisfy multi-city validation. The 1405 official index links separate provincial-centre PDFs, but their exact direct links and PDF bytes must be retrieved from the official index before adding city fixtures.
- No secondary prayer-time API or calculated output is accepted as an official reference.
- Issue #38 remains open until multiple cities and all four seasons are covered with official, checksum-recorded fixtures and the reproducible report is complete.
