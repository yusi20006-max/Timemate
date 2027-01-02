# Multi-year prayer-time datasets

**Status:** Registry/resolver infrastructure introduced for Issue #47.  
**Current verified coverage:** University of Tehran Tehran 1405 reference dataset only.  
**1406 source data:** BLOCKED pending publication and receipt of the official annual PDF.

## Dataset contract

Each annual reference dataset is described by an immutable `PrayerDatasetDescriptor`:

- stable dataset ID;
- Solar Hijri year and dataset version;
- inclusive Gregorian validity interval;
- explicit supported city IDs;
- publisher and source-document identity;
- official source URL;
- SHA-256 of the original source document.

The source-document hash is provenance metadata. It is not a substitute for validating the generated bundled asset against the original PDF.

## Resolution rules

`PrayerDatasetResolver` receives a city ID and requested Gregorian date.

1. If no registered dataset covers the date, it returns `NoDatasetForDate`.
2. If a dataset covers the date but none lists the requested city, it returns `CityNotCovered` with the available city IDs.
3. If exactly one covering dataset lists the city, it returns `Selected`.
4. Duplicate identities and overlapping validity ranges within one Solar Hijri year are rejected.

The resolver never copies or extrapolates values from an adjacent year. The repository may calculate a requested date with the local calculation engine when no official reference dataset is selected. Such values are explicitly marked `LIVE_CALCULATION`, not official data.

## Current registry

| Dataset ID | Solar Hijri year | Version | Valid from | Valid through | Cities | Source |
|---|---:|---:|---|---|---|---|
| `ut-tehran-1405-v1` | 1405 | 1 | 2026-03-21 | 2027-03-20 | Tehran | University of Tehran, Institute of Geophysics |

The original Tehran PDF SHA-256 is pinned in the registry and parser. Existing 1405 data remains unchanged.

## Provenance in returned day models

`PrayerTimesDay.dataOrigin` distinguishes `OFFICIAL_REFERENCE`, `LIVE_CALCULATION`, and the reserved `FALLBACK` source. Optional dataset ID and version are populated for official reference values.

## Adding 1406

Do not create a 1406 descriptor or asset until the official source is available. Required sequence:

1. obtain the official PDF from the University of Tehran Calendar Center;
2. record retrieval date, canonical source URL and original-file SHA-256;
3. verify pages, city coverage, date ranges, columns, daily row counts and missing/invalid values;
4. generate the asset reproducibly and compare it against the source;
5. add a new descriptor with its own ID/version/range/cities/hash;
6. add boundary, city-coverage, parser and event-level regression tests;
7. confirm 1405 fixtures and outputs remain unchanged.

Do not derive 1406 times by shifting 1405 values. Until the official source passes these gates, official 1406 dataset support remains blocked and the local calculation engine is clearly identified as the source for dates without a reference dataset.

## Validation scope

Resolver tests cover inclusive boundaries, dates immediately outside the registered range, unsupported cities, missing dates, duplicate IDs and overlapping versions. These tests validate selection, not astronomical accuracy. Full-year 1405 validation remains tracked in Issue #38.
