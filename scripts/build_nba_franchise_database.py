#!/usr/bin/env python3
"""Build the offline NBA franchise player database from historical box scores.

Source: Eoin Moore's public Kaggle historical NBA box-score dataset (1947+).
This avoids the frequently blocked NBA Stats API and records actual player/team stints.
"""
import csv
import json
import os
import tempfile
import time
import urllib.request
import zipfile
from pathlib import Path

DATASET_URL = "https://www.kaggle.com/api/v1/datasets/download/eoinamoore/historical-nba-data-and-player-box-scores"
OUTPUT = Path("app/src/main/assets/nba_franchise_players.json")
CACHE = Path(".cache/nba-historical-dataset.zip")

# NBA franchise IDs are stable across their historical names and relocations.
TEAMS = {
    "Atlanta Hawks": 1610612737,
    "Boston Celtics": 1610612738,
    "Brooklyn Nets": 1610612751,
    "Charlotte Hornets": 1610612766,
    "Chicago Bulls": 1610612741,
    "Cleveland Cavaliers": 1610612739,
    "Dallas Mavericks": 1610612742,
    "Denver Nuggets": 1610612743,
    "Detroit Pistons": 1610612765,
    "Golden State Warriors": 1610612744,
    "Houston Rockets": 1610612745,
    "Indiana Pacers": 1610612754,
    "Los Angeles Clippers": 1610612746,
    "Los Angeles Lakers": 1610612747,
    "Memphis Grizzlies": 1610612763,
    "Miami Heat": 1610612748,
    "Milwaukee Bucks": 1610612749,
    "Minnesota Timberwolves": 1610612750,
    "New Orleans Pelicans": 1610612740,
    "New York Knicks": 1610612752,
    "Oklahoma City Thunder": 1610612760,
    "Orlando Magic": 1610612753,
    "Philadelphia 76ers": 1610612755,
    "Phoenix Suns": 1610612756,
    "Portland Trail Blazers": 1610612757,
    "Sacramento Kings": 1610612758,
    "San Antonio Spurs": 1610612759,
    "Toronto Raptors": 1610612761,
    "Utah Jazz": 1610612762,
    "Washington Wizards": 1610612764,
}

def norm_key(value):
    return "".join(ch.lower() for ch in (value or "") if ch.isalnum())

def get_field(row, *names):
    indexed = {norm_key(k): v for k, v in row.items() if k}
    for name in names:
        value = indexed.get(norm_key(name))
        if value is not None:
            return value
    return None

def download_dataset():
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    if CACHE.exists() and CACHE.stat().st_size > 1_000_000:
        print(f"Using cached Kaggle archive ({CACHE.stat().st_size // 1_000_000} MB)", flush=True)
        return
    tmp = CACHE.with_suffix(".tmp")
    headers = {
        "User-Agent": "Mozilla/5.0 (compatible; NBA-Games-By-Onin/1.0)",
        "Accept": "application/zip,application/octet-stream,*/*",
    }
    last_error = None
    for attempt in range(1, 4):
        try:
            print(f"Downloading public historical NBA dataset (attempt {attempt}/3)...", flush=True)
            request = urllib.request.Request(DATASET_URL, headers=headers)
            with urllib.request.urlopen(request, timeout=180) as response, open(tmp, "wb") as out:
                while True:
                    chunk = response.read(1024 * 1024)
                    if not chunk:
                        break
                    out.write(chunk)
            if tmp.stat().st_size < 1_000_000:
                raise RuntimeError("Kaggle download was unexpectedly small; expected dataset ZIP")
            with zipfile.ZipFile(tmp) as archive:
                bad = archive.testzip()
                if bad:
                    raise RuntimeError(f"Corrupt ZIP member: {bad}")
            tmp.replace(CACHE)
            print(f"Dataset downloaded: {CACHE.stat().st_size // 1_000_000} MB", flush=True)
            return
        except Exception as error:
            last_error = error
            print(f"Dataset download failed: {error}", flush=True)
            tmp.unlink(missing_ok=True)
            if attempt < 3:
                time.sleep(5 * attempt)
    raise RuntimeError(f"Could not download historical NBA dataset: {last_error}")

def open_csv_from_zip(archive, wanted_name):
    match = next((name for name in archive.namelist()
                  if Path(name).name.casefold() == wanted_name.casefold()), None)
    if not match:
        raise RuntimeError(f"{wanted_name} was not found in the public dataset archive")
    return archive.open(match, "r")

def main():
    download_dataset()
    names_by_id = {}
    with zipfile.ZipFile(CACHE) as archive:
        with open_csv_from_zip(archive, "Players.csv") as raw:
            import io
            reader = csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig", newline=""))
            for row in reader:
                person_id = get_field(row, "personId", "playerId", "PERSON_ID")
                first = (get_field(row, "firstName", "FIRST_NAME") or "").strip()
                last = (get_field(row, "lastName", "LAST_NAME") or "").strip()
                if person_id and (first or last):
                    names_by_id[str(person_id).strip()] = " ".join(x for x in (first, last) if x)

        database = {team: set() for team in TEAMS}
        team_by_id = {str(team_id): name for name, team_id in TEAMS.items()}
        rows_seen = 0
        with open_csv_from_zip(archive, "PlayerStatistics.csv") as raw:
            import io
            reader = csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig", newline=""))
            for row in reader:
                person_id = get_field(row, "personId", "playerId", "PERSON_ID")
                team_id = get_field(row, "playerteamId", "player_team_id", "teamId", "TEAM_ID")
                if not person_id or not team_id:
                    continue
                team = team_by_id.get(str(team_id).strip())
                name = names_by_id.get(str(person_id).strip())
                if not team or not name:
                    continue
                minutes = get_field(row, "numMinutes", "minutes", "MIN")
                # Ignore DNP / zero-minute records; accept actual appearances.
                if minutes is not None:
                    try:
                        if float(str(minutes).strip() or "0") <= 0:
                            continue
                    except ValueError:
                        # Some exports encode minutes as a duration string.
                        if str(minutes).strip() in ("", "0", "0.0", "00:00"):
                            continue
                database[team].add(name)
                rows_seen += 1

    result = {team: sorted(players) for team, players in database.items()}
    empty = [team for team, players in result.items() if not players]
    if len(result) != 30 or empty:
        raise RuntimeError(f"Validation failed: missing franchise data for {empty}")
    knicks = {name.casefold() for name in result["New York Knicks"]}
    required = ("jalen brunson", "og anunoby")
    missing = [name for name in required if name not in knicks]
    if missing:
        raise RuntimeError(f"Knicks acceptance tests failed; missing: {missing}")
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with OUTPUT.open("w", encoding="utf-8") as file:
        json.dump(result, file, ensure_ascii=False, separators=(",", ":"))
    counts = {team: len(players) for team, players in result.items()}
    print(f"Processed {rows_seen:,} player-team appearance rows.", flush=True)
    print(f"Validated 30 franchises and Knicks tests (Brunson, Anunoby).", flush=True)
    print(f"Saved {sum(counts.values()):,} unique franchise-player entries.", flush=True)
    for team, count in counts.items():
        print(f"{team}: {count}", flush=True)

if __name__ == "__main__":
    main()
