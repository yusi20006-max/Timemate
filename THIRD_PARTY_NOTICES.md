# Third-Party Notices

## PrayerChime

- Project: PrayerChime, an offline Iranian prayer-times Obsidian plugin.
- Author: MjavadH
- Source: https://github.com/MjavadH/PrayerChime
- License: MIT
- License file: https://github.com/MjavadH/PrayerChime/blob/master/LICENSE

TimeMate adapts the solar-position calculation approach from PrayerChime in the following file:

- `app/src/main/java/ir/timemate/app/prayer/SolarCalculator.kt` (Issue #29): Julian-day handling, mean anomaly, ecliptic longitude, declination, equation of time, solar-noon and hour-angle helpers, re-expressed in Kotlin and extended with strict input/geometry validation.
- `app/src/main/java/ir/timemate/app/prayer/PrayerCalculation.kt` (Issue #30): prayer-event calculations for twilight, sunrise/sunset, solar noon, Asr shadow factor, Maghrib convention and standard/Jafari midnight, re-expressed as typed Kotlin domain models with explicit unavailable-event handling.

The implementations are adaptations, not verbatim file copies. The upstream copyright and full MIT license are retained here in accordance with the license conditions.

MIT License text (upstream):

Copyright (c) 2026 MjavadH

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

### Dataset caution

The Iranian city-coordinate dataset in PrayerChime is a separate artifact. Its provenance and license have not been established in the reviewed materials. TimeMate does not copy or redistribute it unless a later verification establishes permission. Current UT-derived prayer-time assets and their source documentation remain unchanged.
