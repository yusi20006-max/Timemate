# Official University of Tehran prayer-time sources: 1405

**Issue:** #38  
**Evidence status:** Official source pages and direct PDF links verified; local PDF-byte SHA-256 verification is still pending for three cities. The existing Tehran source checksum is recorded separately below.  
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

The previous diagnostic used incorrect Gregorian labels for three rows per city. The source rows it had copied corresponded to the first day of Khordad, Shahrivar and Azar, not to the stated June, September and December solstice/equinox dates. This was detected by matching the old times to the official PDF month headings.

The corrected dates in the diagnostic are the Gregorian equivalents of:

| Persian date | Gregorian date | PDF page index | PDF row |
|---|---|---:|---:|
| 1405-01-01 (Farvardin 1) | 2026-03-21 | 0 | 1 |
| 1405-03-01 (Khordad 1) | 2026-05-22 | 2 | 1 |
| 1405-06-01 (Shahrivar 1) | 2026-08-23 | 5 | 1 |
| 1405-09-01 (Azar 1) | 2026-11-22 | 8 | 1 |

These are four seasonal checkpoints, not the exact equinox/solstice dates. The diagnostic therefore makes no claim that they are astronomical seasonal extrema.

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
- Khordad 1: PDF page 3, row 1 in each city PDF.
- Shahrivar 1: PDF page 6, row 1 in each city PDF.
- Azar 1: PDF page 9, row 1 in each city PDF.

All times are copied as printed. No third-party table or calculated output is used to fill a missing source cell.

## Remaining provenance gate

Before promoting these rows to checksum-pinned official fixtures:

1. Download each exact PDF URL as binary.
2. Compute SHA-256 from the downloaded bytes and verify the response is a 12-page PDF.
3. Re-check the Tehran checksum against the exact currently linked PDF.
4. Save the hashes and retrieval date in this document.
5. Have the row transcription reviewed against the PDF page image, not just extracted text.
6. Only then change the test status from `OFFICIAL_PDF_HASH_PENDING` and establish a source-backed tolerance.

The 80-row test currently has no accuracy threshold. A passing run means only that the diagnostic comparisons execute. It does not yet prove the engine meets an official tolerance.
