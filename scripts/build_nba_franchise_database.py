#!/usr/bin/env python3
"""Build an offline all-time NBA franchise player lookup from NBA Stats API."""
import json
import os
import time
import urllib.parse
import urllib.request
import urllib.error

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

def fetch_team(team_name, team_id):
    params = urllib.parse.urlencode({
        "LeagueID": "00",
        "PerMode": "Totals",
        "SeasonType": "Regular Season",
        "TeamID": str(team_id),
    })
    url = "https://stats.nba.com/stats/franchiseplayers?" + params
    headers = {
        "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/131.0.0.0 Safari/537.36",
        "Accept": "application/json, text/plain, */*",
        "Referer": "https://www.nba.com/",
        "Origin": "https://www.nba.com",
        "x-nba-stats-origin": "stats",
        "x-nba-stats-token": "true",
    }
    last_error = None
    for attempt in range(8):
        try:
            request = urllib.request.Request(url, headers=headers)
            with urllib.request.urlopen(request, timeout=90) as response:
                payload = json.loads(response.read().decode("utf-8"))
            result_sets = payload.get("resultSets") or payload.get("resultSet")
            if isinstance(result_sets, dict):
                result_sets = [result_sets]
            if not result_sets:
                raise RuntimeError("NBA Stats returned no result sets")
            result = next((item for item in result_sets if item.get("name") == "FranchisePlayers"), result_sets[0])
            headers_row = result["headers"]
            player_index = headers_row.index("PLAYER")
            names = sorted({str(row[player_index]).strip() for row in result["rowSet"] if row[player_index]})
            if not names:
                raise RuntimeError("NBA Stats returned an empty player list")
            return names
        except Exception as error:
            last_error = error
            print(f"{team_name}: attempt {attempt + 1}/5 failed: {error}", flush=True)
            time.sleep(min(10 + attempt * 5, 45))
    raise RuntimeError(f"Could not retrieve {team_name}: {last_error}")

def main():
    output = "app/src/main/assets/nba_franchise_players.json"
    os.makedirs(os.path.dirname(output), exist_ok=True)
    database = {}
    for index, (team_name, team_id) in enumerate(TEAMS.items(), start=1):
        database[team_name] = fetch_team(team_name, team_id)
        print(f"[{index}/30] {team_name}: {len(database[team_name])} players", flush=True)
        time.sleep(3.0)
    if len(database) != 30 or any(not players for players in database.values()):
        raise RuntimeError("Database validation failed: expected 30 non-empty team lists")
    with open(output, "w", encoding="utf-8") as file:
        json.dump(database, file, ensure_ascii=False, separators=(",", ":"))
    print(f"Saved all-time franchise database: {sum(map(len, database.values()))} team-player entries")

if __name__ == "__main__":
    main()
