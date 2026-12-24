#!/usr/bin/env python3
"""Build the offline all-time NBA franchise player database.

Uses NBA Stats' FranchisePlayers endpoint, which returns player totals by
franchise. Franchise IDs preserve historical team identity across relocations
and name changes. Each team's response is cached independently so a transient
network failure does not discard completed downloads.
"""
import json
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

OUTPUT = Path("app/src/main/assets/nba_franchise_players.json")
CACHE_DIR = Path(".cache/franchise_players")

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

BASE_URL = "https://stats.nba.com/stats/franchiseplayers"

def fetch_team(team_name, team_id):
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    cache_file = CACHE_DIR / f"{team_id}.json"
    if cache_file.exists():
        try:
            cached = json.loads(cache_file.read_text(encoding="utf-8"))
            if cached.get("team_id") == team_id and cached.get("players"):
                print(f"Using cached {team_name}: {len(cached['players'])} players", flush=True)
                return cached["players"]
        except (OSError, ValueError):
            cache_file.unlink(missing_ok=True)

    params = urllib.parse.urlencode({
        "LeagueID": "00",
        "PerMode": "Totals",
        "SeasonType": "Regular Season",
        "TeamID": str(team_id),
    })
    url = f"{BASE_URL}?{params}"
    headers = {
        "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
        "Accept": "application/json, text/plain, */*",
        "Accept-Language": "en-US,en;q=0.9",
        "Origin": "https://www.nba.com",
        "Referer": "https://www.nba.com/",
        "x-nba-stats-origin": "stats",
        "x-nba-stats-token": "true",
        "Connection": "keep-alive",
    }
    last_error = None
    for attempt in range(1, 6):
        try:
            print(f"Fetching {team_name} ({team_id}), attempt {attempt}/5...", flush=True)
            req = urllib.request.Request(url, headers=headers)
            with urllib.request.urlopen(req, timeout=60) as response:
                payload = json.loads(response.read().decode("utf-8"))
            result_sets = payload.get("resultSets") or payload.get("resultSet")
            if isinstance(result_sets, dict):
                result_sets = [result_sets]
            if not result_sets:
                raise RuntimeError("NBA Stats response contains no resultSets")
            dataset = next((item for item in result_sets
                            if item.get("name") == "FranchisePlayers"), result_sets[0])
            columns = dataset.get("headers", [])
            rows = dataset.get("rowSet", [])
            if not columns or not rows:
                raise RuntimeError("NBA Stats returned an empty franchise player list")
            name_index = columns.index("PLAYER") if "PLAYER" in columns else None
            if name_index is None:
                raise RuntimeError(f"Missing PLAYER column; received {columns}")
            players = sorted({str(row[name_index]).strip() for row in rows
                              if len(row) > name_index and str(row[name_index]).strip()})
            if len(players) < 5:
                raise RuntimeError(f"Suspiciously small result: {len(players)} players")
            cache_file.write_text(json.dumps({
                "team_id": team_id, "team": team_name, "players": players
            }, ensure_ascii=False), encoding="utf-8")
            print(f"Received {len(players)} players for {team_name}", flush=True)
            return players
        except (urllib.error.URLError, TimeoutError, ValueError, RuntimeError, OSError) as error:
            last_error = error
            print(f"{team_name} request failed: {error}", flush=True)
            if attempt < 5:
                time.sleep(min(5 * attempt, 20))
    raise RuntimeError(f"Could not retrieve {team_name} after 5 attempts: {last_error}")

def main():
    database = {}
    for team_name, team_id in TEAMS.items():
        database[team_name] = fetch_team(team_name, team_id)
        time.sleep(1.5)

    if len(database) != 30:
        raise RuntimeError(f"Expected 30 franchises, got {len(database)}")
    empty = [team for team, players in database.items() if not players]
    if empty:
        raise RuntimeError(f"Empty franchise lists: {empty}")

    knicks = {name.casefold() for name in database["New York Knicks"]}
    required = {"jalen brunson", "og anunoby"}
    missing = required - knicks
    if missing:
        raise RuntimeError(f"Knicks acceptance tests failed: {sorted(missing)}")

    # Franchise-specific history checks for relocated/name-changed franchises.
    if not any("durant" in p.casefold() for p in database["Oklahoma City Thunder"]):
        raise RuntimeError("Thunder history check failed: Kevin Durant not found")
    if not any("jason kidd" in p.casefold() for p in database["Brooklyn Nets"]):
        raise RuntimeError("Nets history check failed: Jason Kidd not found")

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(database, ensure_ascii=False, separators=(",", ":")),
                      encoding="utf-8")
    counts = {team: len(players) for team, players in database.items()}
    print(f"PASS: all 30 franchises returned player lists.", flush=True)
    print("PASS: Knicks include Jalen Brunson and OG Anunoby.", flush=True)
    print("PASS: relocation-history spot checks passed.", flush=True)
    print(f"Saved {sum(counts.values()):,} unique franchise-player entries.", flush=True)
    for team, count in counts.items():
        print(f"{team}: {count}", flush=True)

if __name__ == "__main__":
    main()
