# Time zones, Iranian city coordinates, and validation status

## Time-zone policy

Prayer calculations are evaluated in the selected city's IANA zone ID. The current Iranian-city starter registry uses `Asia/Tehran`; no general-purpose fixed UTC offset is used. `PrayerTimeZone` converts instants and local-day boundaries using Java's `ZoneId` rules.

Iran's civil-time policy can change by legislation. The IANA tz database is therefore authoritative for the runtime zone rules; do not hardcode a 3:30/4:30 offset.

## City coordinates: source and attribution

The starter registry contains a small, manually curated set of major Iranian cities. Coordinates are WGS84 city-level points and are approximate, not official geodetic survey points. The registry is explicitly not claimed to be a complete city list or yet validated against University of Tehran city locations.

GeoNames data is available under Creative Commons Attribution 4.0 (CC BY 4.0). Attribution:

> City coordinate data: GeoNames (https://www.geonames.org/), licensed under CC BY 4.0. Data is provided as-is; coordinates in this starter registry are rounded/curated for city-level use.

Source references:
- GeoNames About and data license: https://www.geonames.org/about.html
- GeoNames Iran extract: https://download.geonames.org/export/dump/IR.zip
- Iranian administrative city dataset source registry (GeoNames-derived coordinate subset, attribution noted): https://github.com/sajaddp/list-of-cities-in-Iran/blob/main/enrichment/coordinates/sources.json

The GeoNames coordinate data has a confirmed CC BY 4.0 attribution basis. The external Iranian administrative workbook is not copied into TimeMate. Coordinates in this starter registry should be replaced/verified from a record-level source manifest before expanding it.

## University of Tehran validation

Official calendar portal: https://calendar.ut.ac.ir/

The Institute of Geophysics announces official calendar PDFs, including 1405. Validation fixtures must record:
- official source URL and retrieval date;
- city and coordinates;
- Gregorian/Solar Hijri local date;
- calculation method/preset and parameter values;
- expected event times as local times;
- absolute difference in minutes per event.

Do not apply blanket offsets to force a match. Investigate coordinates, method parameters, event conventions, rounding, and timezone conversion independently.

## Current validation status

- Automated tests cover IANA zone lookup, local-day boundary conversion, city coordinate ranges, uniqueness, and UTC-to-Tehran conversion.
- Starter registry has 20 Iranian cities, currently all `Asia/Tehran`.
- UT multi-city/season fixtures and a reproducible absolute-difference report remain pending. The official 1405 PDF is linked from the UT calendar portal; its exact city tables must be extracted and recorded before declaring the comparison complete.
- Iran is currently represented with a single IANA zone, but keeping zone IDs per city avoids baking that assumption into the calculation API.
