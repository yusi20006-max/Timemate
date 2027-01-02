# Official University of Tehran prayer-time sources: 1405

**Issue:** #38  
**Evidence status:** Four official city PDFs received and inspected. All four are 12-page University of Tehran, Institute of Geophysics calendars. SHA-256 digests are pinned below. All 12 monthly pages per city were text-extracted; the first row of every page was selected for the expanded monthly sample and checked against the extracted table text.  
**Reviewed:** 2026-12-26

## Authority and source index

The University of Tehran Calendar Center's official page lists the 1405 provincial-centre prayer-time sheets and links a separate PDF for each city:

- Official index: https://calendar.ut.ac.ir/اوقات-شرعی-مراکز-استانها
- Page title: «اوقات شرعی مراکز استان ها برای سال 1405 هجری شمسی»
- Each supplied PDF identifies the Islamic Republic of Iran, University of Tehran and Institute of Geophysics.
- Each city PDF is 12 pages and contains daily Fajr, sunrise, Dhuhr, sunset, Maghrib and religious-midnight columns.

## Pinned direct source URLs and uploaded-file digests

The byte hashes below were calculated from the four supplied PDF files on 2026-12-26. Each file was confirmed as a 12-page A4 PDF. The seasonal anchor rows on pages 1, 4, 7 and 10 were reviewed in rendered page images; the monthly expansion uses page 1 of each of the 12 monthly sheets.

| City | Official PDF | PDF pages | Printed coordinates | SHA-256 |
|---|---|---:|---|---|
| Tehran | https://calendar.ut.ac.ir/documents/2139738/7098005/Tehran1405.pdf/326ce4fc-cf06-a78d-9d40-e45af83612a4?t=1771052762738 | 12 | 35.70 N, 51.42 E | `2035e940740b28f5f2722274c64b1fff6bcf9892de77fcd3f662a027effa3540` |
| Mashhad | https://calendar.ut.ac.ir/documents/2139738/7098005/Mashhad1405.pdf/0a7ea80c-ad03-5496-a983-3d55bd66b911?t=1771052758861 | 12 | 36.29 N, 59.62 E | `a4710277f44178fa7d2f04763965dbc208e452d00baa08555ba33e423dd21456` |
| Isfahan | https://calendar.ut.ac.ir/documents/2139738/7098005/Isfahan1405.pdf/58eb35a1-928a-d23c-fb32-d9dc544dca8c?t=1771052768157 | 12 | 32.65 N, 51.67 E | `050f5abbd6ae7a470c3379c83cd28ddca20a38564e0ed9523939631c8ef9c876` |
| Shiraz | https://calendar.ut.ac.ir/documents/2139738/7098005/Shiraz1405.pdf/c91a775e-dbac-ee88-a02a-73c28751fa3d?t=1771052761948 | 12 | 29.61 N, 52.53 E | `550e0e1c515abcde01cad3146ea07a8c0a58798f8cd803976d878d0f0958c9f2` |

The coordinates above are copied from each PDF's printed footer, not from TimeMate's city registry. The exact PDF URL and its downloaded bytes identify the source; the digests above identify the supplied copies.

## Seasonal sample dates and page mapping

| Persian date | Gregorian date | PDF page (1-based) | Row |
|---|---|---:|---:|
| 1405-01-01 (Farvardin 1) | 2026-03-21 | 1 | 1 |
| 1405-04-01 (Tir 1) | 2026-06-22 | 4 | 1 |
| 1405-07-01 (Mehr 1) | 2026-09-23 | 7 | 1 |
| 1405-10-01 (Dey 1) | 2026-12-22 | 10 | 1 |

These are the first calendar days of the four Persian seasons, not the exact astronomical equinox/solstice instants.

## Monthly anchor expansion

Each of the four supplied PDFs contains 365 daily data rows, distributed across twelve monthly pages (31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30 and 29 rows). Text extraction found exactly 365 six-event rows in each PDF. The expanded regression sample uses the first daily row on every page: twelve dates per city, 48 city/date rows and 288 event comparisons.

| PDF page | Persian month / day | Gregorian date |
|---:|---|---|
| 1 | 1405-01-01 Farvardin | 2026-03-21 |
| 2 | 1405-02-01 Ordibehesht | 2026-04-21 |
| 3 | 1405-03-01 Khordad | 2026-05-22 |
| 4 | 1405-04-01 Tir | 2026-06-22 |
| 5 | 1405-05-01 Mordad | 2026-07-23 |
| 6 | 1405-06-01 Shahrivar | 2026-08-23 |
| 7 | 1405-07-01 Mehr | 2026-09-23 |
| 8 | 1405-08-01 Aban | 2026-10-23 |
| 9 | 1405-09-01 Azar | 2026-11-22 |
| 10 | 1405-10-01 Dey | 2026-12-22 |
| 11 | 1405-11-01 Bahman | 2027-01-21 |
| 12 | 1405-12-01 Esfand | 2027-02-20 |

The 48 exact source rows are embedded in the deterministic monthly-anchor Kotlin regression test. They are the first daily row from each monthly PDF page, not calculated or interpolated values. A separate full-year regression now covers all 365 daily rows for all four cities; see UT_1405_FULL_YEAR_VALIDATION.md. The monthly-anchor test remains as a complementary check using the app's registered city coordinates.

## Transcribed official reference rows

Times are in local civil time as printed in the PDFs. Column order is Fajr, sunrise, Dhuhr, sunset, Maghrib, religious midnight.

| City | Persian date | Fajr | Sunrise | Dhuhr | Sunset | Maghrib | Midnight |
|---|---|---:|---:|---:|---:|---:|---:|
| Tehran | 1405-01-01 | 04:43 | 06:07 | 12:12 | 18:17 | 18:35 | 23:29 |
| Tehran | 1405-04-01 | 03:02 | 04:49 | 12:06 | 19:24 | 19:45 | 23:13 |
| Tehran | 1405-07-01 | 04:29 | 05:53 | 11:57 | 18:00 | 18:18 | 23:15 |
| Tehran | 1405-10-01 | 05:41 | 07:11 | 12:03 | 16:55 | 17:15 | 23:18 |
| Mashhad | 1405-01-01 | 04:10 | 05:34 | 11:39 | 17:44 | 18:02 | 22:56 |
| Mashhad | 1405-04-01 | 02:26 | 04:14 | 11:34 | 18:53 | 19:14 | 22:39 |
| Mashhad | 1405-07-01 | 03:55 | 05:20 | 11:24 | 17:27 | 17:46 | 22:42 |
| Mashhad | 1405-10-01 | 05:09 | 06:39 | 11:30 | 16:21 | 16:41 | 22:45 |
| Isfahan | 1405-01-01 | 04:45 | 06:06 | 12:11 | 18:15 | 18:33 | 23:30 |
| Isfahan | 1405-04-01 | 03:17 | 04:56 | 12:05 | 19:14 | 19:35 | 23:16 |
| Isfahan | 1405-07-01 | 04:31 | 05:52 | 11:56 | 17:59 | 18:16 | 23:15 |
| Isfahan | 1405-10-01 | 05:35 | 07:02 | 12:02 | 17:02 | 17:21 | 23:19 |
| Shiraz | 1405-01-01 | 04:45 | 06:03 | 12:07 | 18:12 | 18:29 | 23:28 |
| Shiraz | 1405-04-01 | 03:26 | 05:00 | 12:02 | 19:03 | 19:23 | 23:15 |
| Shiraz | 1405-07-01 | 04:31 | 05:49 | 11:52 | 17:56 | 18:12 | 23:13 |
| Shiraz | 1405-10-01 | 05:27 | 06:51 | 11:58 | 17:06 | 17:24 | 23:17 |

## Event and comparison conventions

The PDF table columns, in printed order, are:

1. Fajr (اذان صبح)
2. Sunrise (طلوع آفتاب)
3. Dhuhr (اذان ظهر)
4. Sunset (غروب آفتاب)
5. Maghrib (اذان مغرب)
6. Religious midnight (نیمه‌شب شرعی)

The 288-comparison monthly-anchor regression covers all six published events, including religious midnight. Asr and Isha are not separate columns in these official sheets and must not be invented or treated as official reference values.

The diagnostic compares sunset using the MWL sunset convention, matching the existing upstream test convention; the other five events use TimeMate's Tehran preset, including its Jafari midnight convention (sunset to following Fajr). This is a calculation-method comparison, not a claim that the University of Tehran publishes the MWL or Tehran method labels in these PDFs.

## Verification status and remaining acceptance gate

- All four source PDFs are pinned by SHA-256 and confirmed to have 12 pages.
- The 16 seasonal reference rows above were transcribed from row 1 on PDF pages 1, 4, 7 and 10 and checked against rendered page images. The expanded test additionally transcribes the first row from all twelve monthly pages for each city.
- The previous candidate rows for Mashhad, Isfahan and Shiraz were incorrect for three seasonal dates; they have now been replaced with the actual rows from the supplied PDFs.
- Tehran's June and September rows were also corrected to the exact printed values (including Dhuhr/sunset minutes).
- The test covers all six events published in the source PDFs across twelve monthly anchor dates per city (48 city/date rows and 288 event comparisons). The acceptance threshold is an absolute difference of at most one minute: the source tables publish whole-minute values, so a one-minute allowance accounts for minute-level rounding. The CI test enforces this threshold for all 288 comparisons. This result applies only to the four-city monthly-anchor sample and does not establish full-year daily accuracy.
- The CI artifact for the 288-comparison monthly report contains 288 event rows, all marked `SOURCE_TRANSCRIPTION_VERIFIED`. Every comparison is within one minute; maximum absolute difference is 1 minute. Mean absolute differences: Tehran 0.38, Mashhad 0.51, Isfahan 0.42 and Shiraz 0.72 minutes; overall mean absolute difference is 0.51 minutes.
- The one-minute threshold is justified by the source tables' whole-minute precision. It is a monthly-anchor acceptance result, not a full-year accuracy claim.
- Issue #38 remains open for daily coverage across the full year and any future full-year/multi-city accuracy work.
