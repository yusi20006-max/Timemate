#!/usr/bin/env python3
"""Compare the Kotlin-equivalent Tehran solar model with official UT 1405 rows.

This intentionally compares two coordinate sets: the coordinates printed in the
official PDF and the rounded GeoNames city-registry coordinates. It does not
treat the calculated values as official data and does not tune offsets.
"""
from __future__ import annotations

import argparse
import gzip
import json
import math
from collections import defaultdict
from datetime import date, datetime, time, timedelta, timezone
from pathlib import Path
from zoneinfo import ZoneInfo

ASSET = Path("app/src/main/assets/prayer-times/tehran-1405.json.gz")
ZONE = ZoneInfo("Asia/Tehran")
EVENTS = ("fajr", "sunrise", "dhuhr", "sunset", "maghrib", "midnight")
OFFICIAL_COORDS = (35.70, 51.42)  # printed in Tehran1405.pdf
REGISTRY_COORDS = (35.6892, 51.3890)  # IranianCities.kt
J2000 = 2451545.0
UNIX_EPOCH_JD = 2440587.5


def solar_position(instant: datetime) -> tuple[float, float]:
    jd = UNIX_EPOCH_JD + instant.timestamp() / 86400.0
    days = jd - J2000
    mean_anomaly = (357.529 + 0.98560028 * days) % 360.0
    mean_longitude = (280.459 + 0.98564736 * days) % 360.0
    anomaly = math.radians(mean_anomaly)
    ecliptic = (mean_longitude + 1.915 * math.sin(anomaly)
                + 0.020 * math.sin(2.0 * anomaly)) % 360.0
    obliquity = 23.439 - 0.00000036 - 0.00000036 * days
    lam = math.radians(ecliptic)
    eps = math.radians(obliquity)
    right_ascension = math.degrees(math.atan2(
        math.cos(eps) * math.sin(lam), math.cos(lam)
    )) % 360.0
    signed = ((mean_longitude - right_ascension + 180.0) % 360.0) - 180.0
    equation_minutes = signed / 15.0 * 60.0
    declination = math.degrees(math.asin(math.sin(eps) * math.sin(lam)))
    return declination, equation_minutes


def solar_noon(local_date: date, latitude: float, longitude: float) -> datetime:
    estimate = datetime.combine(local_date, time(12), ZONE).astimezone(timezone.utc)
    _, equation_minutes = solar_position(estimate)
    minutes_utc = 720.0 - 4.0 * longitude - equation_minutes
    utc_midnight = datetime.combine(estimate.date(), time(), timezone.utc)
    return utc_midnight + timedelta(minutes=minutes_utc)


def hour_angle(latitude: float, declination: float, altitude: float) -> float | None:
    lat, dec, alt = map(math.radians, (latitude, declination, altitude))
    denominator = math.cos(lat) * math.cos(dec)
    if not math.isfinite(denominator) or abs(denominator) < 1e-12:
        return None
    cosine = (math.sin(alt) - math.sin(lat) * math.sin(dec)) / denominator
    if not math.isfinite(cosine) or not -1.0 <= cosine <= 1.0:
        return None
    return math.degrees(math.acos(cosine))


def calculated_day(local_date: date, latitude: float, longitude: float) -> dict[str, int]:
    noon = solar_noon(local_date, latitude, longitude)
    declination, _ = solar_position(noon)
    def event(altitude: float, after_noon: bool) -> datetime:
        angle = hour_angle(latitude, declination, altitude)
        if angle is None:
            raise ValueError(f"unavailable solar altitude {altitude} on {local_date}")
        seconds = math.floor(angle * 4.0 * 60.0 + 0.5)
        return noon + timedelta(seconds=seconds if after_noon else -seconds)

    fajr = event(-17.7, False)
    sunrise = event(-0.833, False)
    dhuhr = noon
    sunset = event(-0.833, True)
    maghrib = event(-4.5, True)
    next_date = local_date + timedelta(days=1)
    next_noon = solar_noon(next_date, latitude, longitude)
    next_declination, _ = solar_position(next_noon)
    next_fajr_angle = hour_angle(latitude, next_declination, -17.7)
    if next_fajr_angle is None:
        raise ValueError(f"unavailable next-day Fajr on {next_date}")
    next_fajr_seconds = math.floor(next_fajr_angle * 240.0 + 0.5)
    next_fajr = next_noon - timedelta(seconds=next_fajr_seconds)
    midnight = sunset + (next_fajr - sunset) / 2
    values = (fajr, sunrise, dhuhr, sunset, maghrib, midnight)
    return {name: int(value.astimezone(ZONE).hour * 60
                       + value.astimezone(ZONE).minute)
            for name, value in zip(EVENTS, values)}


def minute_diff(a: int, b: int) -> int:
    delta = abs(a - b)
    return min(delta, 1440 - delta)


def compare(payload: dict, coordinates: tuple[float, float]) -> dict:
    latitude, longitude = coordinates
    totals: dict[str, list[int]] = defaultdict(list)
    rows = []
    start = date.fromisoformat(payload["startDate"])
    for index, encoded in enumerate(payload["days"]):
        day = start + timedelta(days=index)
        reference = [int(x) for x in encoded.split(",")]
        expected = dict(zip(EVENTS, reference))
        actual = calculated_day(day, latitude, longitude)
        differences = {event: minute_diff(expected[event], actual[event]) for event in EVENTS}
        for event, difference in differences.items():
            totals[event].append(difference)
        rows.append({
            "date": day.isoformat(),
            "season": ("spring" if day.month in (3, 4, 5) else
                       "summer" if day.month in (6, 7, 8) else
                       "autumn" if day.month in (9, 10, 11) else "winter"),
            "official_minutes": expected,
            "calculated_minutes": actual,
            "absolute_difference_minutes": differences,
        })
    summary = {
        event: {
            "mean_absolute_difference_minutes": round(sum(values) / len(values), 3),
            "median_absolute_difference_minutes": sorted(values)[len(values) // 2],
            "max_absolute_difference_minutes": max(values),
            "days_within_1_minute": sum(value <= 1 for value in values),
            "sample_count": len(values),
        }
        for event, values in totals.items()
    }
    return {"coordinates": {"latitude": latitude, "longitude": longitude},
            "summary": summary, "days": rows}


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path,
                        default=Path("build/reports/prayer-times/tehran-1405-comparison.json"))
    args = parser.parse_args()
    payload = json.loads(gzip.decompress(ASSET.read_bytes()))
    if payload.get("schemaVersion") != 1 or len(payload.get("days", [])) != 365:
        raise SystemExit("Expected the checksum-validated 365-day Tehran 1405 asset.")
    official = compare(payload, OFFICIAL_COORDS)
    registry = compare(payload, REGISTRY_COORDS)
    result = {
        "source": payload["source"],
        "period": {"start": payload["startDate"], "days": len(payload["days"])},
        "method": {"name": "TEHRAN", "fajr_degrees": 17.7, "isha_degrees": 14.0,
                   "maghrib_degrees": 4.5, "midnight": "sunset to following Fajr"},
        "official_pdf_coordinates": official,
        "production_registry_coordinates": registry,
        "limitations": [
            "This is a Tehran-only comparison because only the reviewed Tehran 1405 PDF is bundled.",
            "It is not multi-city validation and does not establish a tolerance for all UT publications.",
            "The calculator is a Python parity implementation of the Kotlin formulas; Kotlin unit parity tests remain required.",
            "Differences are reported, not silently corrected with blanket offsets."
        ]
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Tehran 1405 official-table comparison (365 daily rows)")
    for label, report in (("PDF coordinates", official), ("registry coordinates", registry)):
        print(label)
        for event, values in report["summary"].items():
            print(f"  {event}: mean={values['mean_absolute_difference_minutes']} min, "
                  f"max={values['max_absolute_difference_minutes']} min, "
                  f"within_1m={values['days_within_1_minute']}/365")
    print(f"Detailed report: {args.output}")


if __name__ == "__main__":
    main()
