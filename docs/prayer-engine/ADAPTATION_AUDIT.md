# Prayer Engine Adaptation Audit

**Status:** Issue #28 audit complete; implementation is planned in Issues #29–#32.
**Target:** TimeMate Android / Kotlin, offline-first.
**Upstream:** [MjavadH/PrayerChime](https://github.com/MjavadH/PrayerChime) (default branch: `master`).
**Reviewed source files:**
- [`src/services/adhan.ts`](https://github.com/MjavadH/PrayerChime/blob/master/src/services/adhan.ts): solar math, calculation parameters, prayer-event calculations.
- [`src/services/prayer-service.ts`](https://github.com/MjavadH/PrayerChime/blob/master/src/services/prayer-service.ts): date selection, method selection, formatting and ordering.
- [`src/utils/date.ts`](https://github.com/MjavadH/PrayerChime/tree/master/src/utils): date utilities (reviewed at audit level).
- [`src/data/iran-dataset.json`](https://github.com/MjavadH/PrayerChime/blob/master/src/data/iran-dataset.json): Iranian city/state coordinate dataset; provenance/license not established by the reviewed README or dataset content.
- [Upstream README](https://github.com/MjavadH/PrayerChime/blob/master/README.md)
- [Upstream MIT license](https://github.com/MjavadH/PrayerChime/blob/master/LICENSE)

## 1. License and reuse decision

The upstream repository declares **MIT** for its source code. We may adapt the calculation implementation into TimeMate, including commercial distribution, provided we preserve the upstream copyright and license notice in copies or substantial portions. The full MIT text and attribution are recorded in `THIRD_PARTY_NOTICES.md`.

**Dataset decision: do not copy the city dataset in this workstream unless its independent provenance and license are verified.** The dataset is a separate artifact and its rights are not established by the repository's source-code MIT license. TimeMate will keep its existing approved University of Tehran sourced dataset for the current supported scope, and any city-coordinate expansion must use an independently sourced dataset with documented terms or manually/officially verified coordinates.

No upstream UI, Obsidian plugin code, settings, or view code is planned for adaptation.

## 2. Source-to-Kotlin mapping

| Upstream concept | Kotlin target | Notes |
|---|---|---|
| `Coordinates` | Immutable coordinate value type | Validate finite latitude/longitude and bounds. |
| `CalculationParameters` | Calculation-method/config data class | Angles, Maghrib convention, Asr shadow factor, midnight convention explicit. |
| Degree/radian conversion and normalization helpers | Private pure helpers | Unit-test boundaries and normalization. |
| Day-of-year | Date-based helper | Avoid implicit system timezone. |
| Solar mean anomaly and equation of center | Solar position calculation | Document formula and accuracy limits. |
| Ecliptic longitude | Solar position result | Normalize angles. |
| Solar declination | Solar position result | Pure deterministic function. |
| Equation of time | Solar position result | Explicit units and sign convention. |
| Hour-angle calculation | Event-angle helper | Return unavailable when geometry is invalid; avoid silently fabricating/clamping event times. |
| Solar noon | Local solar noon calculation | Use a real `ZoneId` and date-specific offset, not a fixed UTC offset. |
| Sunrise/sunset | Solar event calculation | Standard apparent altitude convention (upstream -0.833°) should be documented and configurable only if needed. |
| Fajr/Isha | Twilight-angle event calculations | Method-specific angles and high-latitude policy. |
| Asr | Shadow-ratio event calculation | Upstream uses factor 1; expose factor and test. |
| Maghrib | Angle or sunset convention | Explicit method setting; no accidental duplication. |
| Islamic midnight | Midnight convention calculation | Standard vs Jafari mode must be documented. |
| PrayerService date/method/output | TimeMate domain service/repository adapter | UI, widgets, alarms should consume one validated result. |

## 3. Upstream method parameters reviewed

| Method | Fajr angle | Isha angle | Maghrib angle | Midnight |
|---|---:|---:|---:|---|
| Tehran | 17.7° | 14° | 4.5° | Jafari |
| Jafari | 16° | 14° | 4° | Jafari |
| ISNA | 15° | 15° | 0° (sunset) | Standard |
| MWL | 18° | 17° | 0° (sunset) | Standard |
| Umm al-Qura mapping | 18.5° | 18.5° | 0° (sunset) | Standard |

Important: the upstream README/code labels Tehran as Institute of Geophysics, University of Tehran, but these parameters are **not accepted as a verified match** to UT's published tables. Umm al-Qura is explicitly an angle approximation in upstream code, not the commonly used fixed-interval implementation. TimeMate must not present that mapping as exact Umm al-Qura.

The adopted method and parameter values for TimeMate must be selected and validated separately against the official UT reference before release.

## 4. Known limitations to address during implementation

- Upstream uses a fixed timezone-offset default of +3.5 hours in the math layer and a hard-coded `Asia/Tehran` date/time service. TimeMate must use `java.time.ZoneId` and the date-specific timezone offset.
- Upstream solar approximation is lightweight and should be treated as an approximate algorithm. Validate against authoritative reference fixtures and record event-level error.
- Upstream hour-angle helper clamps its ratio to [-1, 1], which can conceal impossible solar-event geometry. Kotlin implementation should return a typed unavailable/unsupported result when geometry is invalid.
- Asr is implemented for shadow factor 1 (standard) only. TimeMate should model the factor explicitly.
- High-latitude behavior is not a robust, documented policy in upstream. TimeMate must define and test it rather than silently produce invalid times.
- Dataset entries use string coordinates and the reviewed source does not establish dataset provenance/license.
- Upstream formatting and Obsidian-specific presentation are out of scope.

## 5. TimeMate current state inspected

Current TimeMate prayer-time path:
- `PrayerTimesEngine.kt`: next-prayer selection/countdown logic, not an astronomical calculator.
- `PrayerTimesContract.kt`: prayer event/data contract and UT source reference.
- `OfficialPrayerTimesRepository.kt`: reads the bundled Tehran 1405 data.
- `BundledPrayerTimesParser.kt` and `app/src/main/assets/prayer-times/tehran-1405.json.gz`: local annual data.
- `tools/prayer-times/README.md`: records the UT source, PDF hash, Tehran coordinates, timezone, and reproducible asset generation.

The current data-driven repository is offline and appropriate for its present Tehran/1405 scope. The new calculator should be introduced as a separate domain engine and only replace/expand the data source after UT comparison and acceptance. Do not remove the verified UT asset or its provenance during Issues #29–#31.

## 6. Proposed internal API (direction, not final code)

- Input: date, coordinate, `ZoneId`, calculation method/configuration, optional elevation and high-latitude policy if supported.
- Output: typed prayer events with local date/time, event identity, and calculation metadata (method/config/version).
- Unavailable astronomical event: explicit result/status, not a fake time.
- Pure calculation layer: no Android Context, networking, file I/O, UI or mutable global state.
- Repository/adapter: selects city/configuration and provides a stable source to UI, widgets and scheduling.
- Formatting: separate from calculation, using TimeMate's Persian localization conventions.

## 7. Issue sequence and gates

1. **#28 Audit (this issue):** source/license review, dataset decision, architecture and test plan. Documentation-only.
2. **#29 Solar core:** Kotlin solar position, helpers, solar noon; unit tests.
3. **#30 Prayer events/methods:** event calculations, explicit parameters, typed invalid cases, method tests.
4. **#31 Timezone/city/reference validation:** approved coordinates, timezone handling, UT fixtures, event-level error report, corrections and tolerances.
5. **#32 Integration/release:** connect UI/widgets/notifications, remove obsolete retrieval paths only when proven unused, offline regression, CI, merge and APK verification.

## 8. Acceptance criteria for this audit

- Source files and license linked and documented.
- MIT attribution plan and notice recorded.
- Dataset reuse explicitly rejected pending independent license/provenance verification.
- Existing TimeMate prayer-time architecture inspected and recorded.
- Kotlin mapping, limitations, API direction, validation gates, and next issues documented.
- No production code or data changed in this audit issue.
