#!/usr/bin/env python3
"""Build or validate the deterministic four-city University of Tehran 1405 fixture."""
from __future__ import annotations
import argparse
import gzip
import hashlib
import re
import subprocess
from datetime import date, timedelta
from pathlib import Path

MONTHS = [
    (2026, 3, 21, 31), (2026, 4, 21, 31), (2026, 5, 22, 31),
    (2026, 6, 22, 31), (2026, 7, 23, 31), (2026, 8, 23, 31),
    (2026, 9, 23, 30), (2026, 10, 23, 30), (2026, 11, 22, 30),
    (2026, 12, 22, 30), (2027, 1, 21, 30), (2027, 2, 20, 29),
]
CITIES = {
    "tehran": ("Tehran1405.pdf", 35.70, 51.42, "2035e940740b28f5f2722274c64b1fff6bcf9892de77fcd3f662a027effa3540"),
    "mashhad": ("Mashhad1405.pdf", 36.29, 59.62, "a4710277f44178fa7d2f04763965dbc208e452d00baa08555ba33e423dd21456"),
    "isfahan": ("Isfahan1405.pdf", 32.65, 51.67, "050f5abbd6ae7a470c3379c83cd28ddca20a38564e0ed9523939631c8ef9c876"),
    "shiraz": ("Shiraz1405.pdf", 29.61, 52.53, "550e0e1c515abcde01cad3146ea07a8c0a58798f8cd803976d878d0f0958c9f2"),
}
TIME_RE = re.compile(r"(?<!\d)(\d{1,2}:\d{2})(?!\d)")
DELTA_ALPHABET = "0123456789ABCDEFGHI"
EXPECTED_FIXTURE_SHA256 = "a9a18cc01cd6115d9ee802478282c8c3af568fe66366cc51d13db419a6e0ce4b"

def digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()

def extract(pdf: Path, city: str, expected_hash: str) -> list[list[int]]:
    actual_hash = digest(pdf)
    if actual_hash != expected_hash:
        raise ValueError(f"{pdf.name}: SHA-256 mismatch: {actual_hash}")
    pages = [page for page in subprocess.check_output(
        ["pdftotext", "-layout", str(pdf), "-"], text=True
    ).split("\f") if page.strip()]
    if len(pages) != 12:
        raise ValueError(f"{pdf.name}: expected 12 pages, got {len(pages)}")
    output: list[list[int]] = []
    for page_number, ((year, month, first_day, expected_rows), page) in enumerate(zip(MONTHS, pages), 1):
        page_rows = []
        for line in page.splitlines():
            times = TIME_RE.findall(line)
            if len(times) != 6:
                continue
            # RTL table: pdftotext emits midnight, Maghrib, sunset, Dhuhr, sunrise, Fajr.
            values = [f"{int(t.split(':')[0]):02d}:{t.split(':')[1]}" for t in reversed(times)]
            minutes = [int(value[:2]) * 60 + int(value[3:]) for value in values]
            if any(value not in range(1440) for value in minutes) or any(a >= b for a, b in zip(minutes, minutes[1:])):
                raise ValueError(f"{pdf.name} page {page_number}: invalid source row {values}")
            page_rows.append(minutes)
        if len(page_rows) != expected_rows:
            raise ValueError(f"{pdf.name} page {page_number}: expected {expected_rows} daily rows, got {len(page_rows)}")
        for day_index in range(1, expected_rows + 1):
            _ = date(year, month, first_day) + timedelta(days=day_index - 1)
        output.extend(page_rows)
    if len(output) != 365:
        raise ValueError(f"{city}: expected 365 days, got {len(output)}")
    return output

def write_fixture(path: Path, datasets: dict[str, list[list[int]]]) -> None:
    lines = ["#TIMEMATE_UT1405_DELTA_V1"]
    for city, (_, latitude, longitude, source_hash) in CITIES.items():
        rows = datasets[city]
        lines.append(f"#city={city};sha256={source_hash};latitude={latitude:.2f};longitude={longitude:.2f}")
        lines.append("=" + "".join(f"{value:03X}" for value in rows[0]))
        for previous, current in zip(rows, rows[1:]):
            deltas = [new - old for old, new in zip(previous, current)]
            if any(delta < -9 or delta > 9 for delta in deltas):
                raise ValueError(f"{city}: delta outside compact fixture encoding: {deltas}")
            lines.append("".join(DELTA_ALPHABET[delta + 9] for delta in deltas))
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("wb") as target:
        with gzip.GzipFile(filename="", mode="wb", fileobj=target, mtime=0, compresslevel=9) as compressed:
            compressed.write(("\n".join(lines) + "\n").encode("utf-8"))

def validate(path: Path) -> None:
    actual_fixture_hash = digest(path)
    if actual_fixture_hash != EXPECTED_FIXTURE_SHA256:
        raise ValueError(f"Fixture SHA-256 mismatch: {actual_fixture_hash}")
    with gzip.open(path, "rt", encoding="utf-8") as source:
        lines = [line.strip() for line in source if line.strip()]
    if not lines or lines[0] != "#TIMEMATE_UT1405_DELTA_V1":
        raise ValueError("Fixture version header mismatch")
    cursor = 1
    for city, (_, latitude, longitude, source_hash) in CITIES.items():
        expected = f"#city={city};sha256={source_hash};latitude={latitude:.2f};longitude={longitude:.2f}"
        if cursor >= len(lines) or lines[cursor] != expected:
            raise ValueError(f"{city}: source metadata mismatch")
        cursor += 1
        first = lines[cursor]
        if not first.startswith("=") or len(first) != 19:
            raise ValueError(f"{city}: invalid first-day encoding")
        previous = [int(first[index:index + 3], 16) for index in range(1, 19, 3)]
        if len(previous) != 6 or any(value not in range(1440) for value in previous):
            raise ValueError(f"{city}: invalid first-day times")
        cursor += 1
        for day in range(2, 366):
            encoded = lines[cursor]
            if len(encoded) != 6 or any(symbol not in DELTA_ALPHABET for symbol in encoded):
                raise ValueError(f"{city}: invalid delta row {day}")
            current = [value + DELTA_ALPHABET.index(symbol) - 9 for value, symbol in zip(previous, encoded)]
            if any(value not in range(1440) for value in current) or any(a >= b for a, b in zip(current, current[1:])):
                raise ValueError(f"{city}: invalid reconstructed row {day}")
            previous = current
            cursor += 1
    if cursor != len(lines):
        raise ValueError("Unexpected trailing fixture data")
    print(f"Validated 4 official UT 1405 city tables: 1,460 days, 8,760 event values; fixture SHA-256={digest(path)}")

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--pdf-dir", type=Path, help="Directory containing the four original official PDFs; rebuilds the fixture")
    parser.add_argument("--fixture", type=Path, default=Path("app/src/test/resources/prayer/ut-1405-four-city-full-year.txt.gz"))
    args = parser.parse_args()
    if args.pdf_dir:
        datasets = {}
        for city, (filename, latitude, longitude, source_hash) in CITIES.items():
            datasets[city] = extract(args.pdf_dir / filename, city, source_hash)
        write_fixture(args.fixture, datasets)
    validate(args.fixture)

if __name__ == "__main__":
    main()
