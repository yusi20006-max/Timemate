# Official University of Tehran prayer-time sources: 1405

**Issue:** #38  
**Evidence status:** Official source index and direct PDF URLs identified. Tehran's 365-day checksum-pinned dataset is available in the repository. The other three city PDF byte hashes and candidate row transcriptions remain unverified.  
**Reviewed:** 2026-12-25

## Authority and source index

The University of Tehran Calendar Center's official page lists the 1405 provincial-centre prayer-time sheets and links a separate PDF for each city:

- Official index: https://calendar.ut.ac.ir/اوقات-شرعی-مراکز-استانها
- Page title: «اوقات شرعی مراکز استان ها برای سال 1405 هجری شمسی»
- The index explicitly attributes the adopted calculation to the Calendar Center's council.
- Each city PDF is 12 pages and contains daily Fajr, sunrise, Dhuhr, sunset, Maghrib and religious-midnight columns.

## Pinned direct source URLs

| City | Official PDF | PDF pages | Printed coordinates | SHA-256 |
|---|---|---:|---|---|
| Tehran | https://calendar.ut.ac.ir/documents/2139738/7098005/Tehran1405.pdf/326ce4fc-cf06-a78d-9d40-e45af83612a4?t=1771052762738 | 12 | 35.70 N, 51.42 E | `2035e940740b28f5f2722274c64b1fff6bcf9892de77fcd3f662a027effa3540` (already pinned in `tools/prayer-times/README.md`; must re-check against this exact URL) |
| Mashhad | https://calendar.ut.ac.ir/documents/2139738/7098005/Mashhad1405.pdf/0a7ea80c-ad03-5496-a983-3d55bd66b911?t=1771052758861 | 12 | 36.29 N, 59.62 E | PENDING |
| Isfahan | https://calendar.ut.ac.ir/documents/2139738/7098005/Isfahan1405.pdf/58eb35a1-928a-d23c-fb32-d9dc544dca8c?t=1771052768157 | 12 | 32.65 N, 51.67 E | PENDING |
| Shiraz | https://calendar.ut.ac.ir/documents/2139738/7098005/Shiraz1405.pdf/c91a775e-dbac-ee88-a02a-73c28751fa3d?t=1771052761948 | 12 | 29.61 N, 52.53 E | PENDING |

The coordinates above are copied from each PDF's printed footer, not from TimeMate's city registry. The exact PDF URL, not a third-party prayer-time page, is the source identity.

## Corrected seasonal sample dates

The previous diagnostic used incorrect Gregorian labels for three rows per city. The source rows it had copied corresponded to the first day of Khordad, Shahrivar and Azar. This was detected by matching the old times to the official PDF month headings. The diagnostic now uses the first day of each of the four Persian seasons:

| Persian date | Gregorian date | PDF page index | PDF row |
|---|---|---:|---:|
| 1405-01-01 (Farvardin 1) | 2026-03-21 | 0 | 1 |
| 1405-04-01 (Tir 1) | 2026-06-22 | 3 | 1 |
| 1405-07-01 (Mehr 1) | 2026-09-23 | 6 | 1 |
| 1405-10-01 (Dey 1) | 2026-12-22 | 9 | 1 |

These are the first calendar days of the four Persian seasons, not the exact astronomical equinox/solstice instants.

## Event and extraction conventions

The PDF table columns, in printed order, are:

1. Fajr (اذان صبح)
2. Sunrise (طلوع آفتاب)
3. Dhuhr (اذان ظهر)
4. Sunset (غروب آفتاب)
5. Maghrib (اذان مغرب)
6. Religious midnight (نیمه‌شب شرعی)

The current 80-comparison diagnostic compares the first five events. Religious midnight is present in the official PDFs but is not yet included in this test. Asr and Isha are not separate columns in these official sheets and must not be invented or treated as official reference values.

## Transcription evidence

- Tehran Farvardin 1: PDF page 1, row 1; PDF extraction line 0.
- Mashhad Farvardin 1: PDF page 1, row 1; PDF extraction line 0.
- Isfahan Farvardin 1: PDF page 1, row 1; PDF extraction line 0.
- Shiraz Farvardin 1: PDF page 1, row 1; PDF extraction line 0.
- Tir 1: PDF page 4, row 1 in each city PDF.
- Mehr 1: PDF page 7, row 1 in each city PDF.
- Dey 1: PDF page 10, row 1 in each city PDF.

Important: the latest CI diagnostic showed large mismatches in the candidate rows (up to 41 minutes). The rows for Mashhad, Isfahan and Shiraz are not verified against the source PDF page images. Tehran's four rows have been corrected against the repository's checksum-pinned annual Tehran dataset. Do not treat remaining rows as official golden fixtures.

## Remaining provenance gate

Before promoting these rows to checksum-pinned official fixtures:

1. Download each exact PDF URL as binary.
2. Compute SHA-256 from the downloaded bytes and verify the response is a 12-page PDF.
3. Re-check the Tehran checksum against the exact currently linked PDF.
4. Save the hashes and retrieval date in this document.
5. Have every candidate row transcription reviewed against the PDF page image, not just extracted text.
6. Correct the large mismatches reported by CI before establishing any source-backed tolerance.

The 80-row test currently has no accuracy threshold. A passing run means only that the diagnostic comparisons execute. It does not yet prove the engine meets an official tolerance.
