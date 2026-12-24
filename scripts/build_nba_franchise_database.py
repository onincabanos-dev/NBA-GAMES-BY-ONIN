#!/usr/bin/env python3
"""Build the offline NBA franchise player database from historical team stints.

Historical seasons (1946-47 through 2022-23) come from the public per-game
season CSV in Scesar1/nba-stats. Seasons 2023-24 through the current 2026-27
season are supplemented with CC0-labelled player game logs from Hugging Face.
Only player-team rows are retained; traded-season aggregate rows (TOT/2TM/etc.)
are ignored. Team aliases are folded into today's 30 NBA franchises.
"""
import csv
import html
import json
import re
import time
import urllib.error
import urllib.request
from html.parser import HTMLParser
from pathlib import Path

OUTPUT = Path("app/src/main/assets/nba_franchise_players.json")
CACHE = Path(".cache/nba_franchise_source")
HISTORICAL_CSV_URL = (
    "https://raw.githubusercontent.com/Scesar1/nba-stats/main/"
    "data/csvs/player_stats_per_game.csv"
)
BAA_1947_URL = (
    "https://raw.githubusercontent.com/Scesar1/nba-stats/main/"
    "data/player_stats/per_game/BAA_1947_per_game.html"
)
HF_BASE = (
    "https://huggingface.co/datasets/cbratkovics/nba-game-logs/"
    "resolve/main/game_logs/game_logs_{season}.parquet"
)
RECENT_SEASONS = ("2023-24", "2024-25", "2025-26", "2026-27")

# Current franchise name -> historical Basketball-Reference abbreviations.
# Includes former cities/names and ABA predecessors where the current NBA
# franchise retained that lineage. Defunct unrelated clubs are deliberately
# not merged into similarly named modern teams.
ALIASES = {
    "Atlanta Hawks": {"ATL", "STL", "MLH", "TRI"},
    "Boston Celtics": {"BOS"},
    "Brooklyn Nets": {"BKN", "BRK", "NJN", "NYN", "NJA", "NYA"},
    "Charlotte Hornets": {"CHA", "CHO", "CHH"},
    "Chicago Bulls": {"CHI"},
    "Cleveland Cavaliers": {"CLE"},
    "Dallas Mavericks": {"DAL"},
    "Denver Nuggets": {"DEN", "DNA", "DNN", "DNR"},
    "Detroit Pistons": {"DET", "FTW"},
    "Golden State Warriors": {"GSW", "SFW", "PHW"},
    "Houston Rockets": {"HOU", "SDR"},
    "Indiana Pacers": {"IND", "INA"},
    "Los Angeles Clippers": {"LAC", "SDC", "BUF"},
    "Los Angeles Lakers": {"LAL", "MNL"},
    "Memphis Grizzlies": {"MEM", "VAN"},
    "Miami Heat": {"MIA"},
    "Milwaukee Bucks": {"MIL"},
    "Minnesota Timberwolves": {"MIN"},
    "New Orleans Pelicans": {"NOP", "NOH", "NOK"},
    "New York Knicks": {"NYK"},
    "Oklahoma City Thunder": {"OKC", "SEA"},
    "Orlando Magic": {"ORL"},
    "Philadelphia 76ers": {"PHI", "SYR"},
    "Phoenix Suns": {"PHO", "PHX"},
    "Portland Trail Blazers": {"POR"},
    "Sacramento Kings": {"SAC", "KCK", "KCO", "CIN", "ROC"},
    "San Antonio Spurs": {"SAN", "SAS", "SAA", "DLC", "TEX"},
    "Toronto Raptors": {"TOR"},
    "Utah Jazz": {"UTA", "NOJ"},
    "Washington Wizards": {"WAS", "WSB", "CAP", "CHP", "CHZ"},
}
CODE_TO_TEAM = {
    code: team for team, codes in ALIASES.items() for code in codes
}
TEAMS = tuple(ALIASES)


def download(url, destination):
    destination.parent.mkdir(parents=True, exist_ok=True)
    if destination.exists() and destination.stat().st_size:
        return destination
    last_error = None
    for attempt in range(1, 4):
        try:
            print(f"Downloading {url} (attempt {attempt}/3)", flush=True)
            request = urllib.request.Request(
                url,
                headers={"User-Agent": "NBA-GAMES-BY-ONIN database builder/1.0"},
            )
            with urllib.request.urlopen(request, timeout=90) as response:
                data = response.read()
            if not data:
                raise RuntimeError("empty download")
            temporary = destination.with_suffix(destination.suffix + ".tmp")
            temporary.write_bytes(data)
            temporary.replace(destination)
            print(f"Downloaded {len(data):,} bytes -> {destination}", flush=True)
            return destination
        except (urllib.error.URLError, TimeoutError, OSError, RuntimeError) as exc:
            last_error = exc
            print(f"Download failed: {exc}", flush=True)
            time.sleep(attempt * 2)
    raise RuntimeError(f"Could not download {url}: {last_error}")


def normalize_code(code):
    return str(code or "").strip().upper()


def franchise_for(code, year=None):
    code = normalize_code(code)
    # BAL is ambiguous: 1947-55 Baltimore Bullets were a defunct BAA/NBA
    # club, while 1963-73 Baltimore Bullets were the present Wizards franchise.
    if code == "BAL":
        return "Washington Wizards" if year is not None and 1964 <= int(year) <= 1973 else None
    return CODE_TO_TEAM.get(code)


def add_player(database, team_code, player_name, year=None):
    player = " ".join(str(player_name or "").split())
    team = franchise_for(team_code, year)
    if not team or not player or player.lower() in {"player", "league average"}:
        return
    if re.fullmatch(r"\d+TM", normalize_code(team_code)) or normalize_code(team_code) == "TOT":
        return
    database[team].add(player)


class BBRTableParser(HTMLParser):
    """Extract player/team cells from the embedded 1946-47 BAA table."""
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.in_row = False
        self.cell_stat = None
        self.cell_text = []
        self.row = {}
        self.rows = []

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if tag == "tr":
            self.in_row = True
            self.row = {}
        elif self.in_row and tag in {"th", "td"}:
            self.cell_stat = attrs.get("data-stat")
            self.cell_text = []

    def handle_data(self, data):
        if self.in_row and self.cell_stat:
            self.cell_text.append(data)

    def handle_endtag(self, tag):
        if tag in {"th", "td"} and self.cell_stat:
            self.row[self.cell_stat] = " ".join("".join(self.cell_text).split())
            self.cell_stat = None
            self.cell_text = []
        elif tag == "tr" and self.in_row:
            if self.row.get("player") and self.row.get("team_id"):
                self.rows.append(self.row)
            self.in_row = False
            self.row = {}


def load_1947(database):
    path = download(BAA_1947_URL, CACHE / "BAA_1947_per_game.html")
    parser = BBRTableParser()
    parser.feed(path.read_text(encoding="utf-8", errors="replace"))
    count = 0
    for row in parser.rows:
        add_player(database, row.get("team_id"), row.get("player"), 1947)
        if franchise_for(row.get("team_id"), 1947):
            count += 1
    if count == 0:
        raise RuntimeError("Could not parse any current-franchise players from BAA 1946-47 page")
    print(f"1946-47 BAA season: parsed {count} player-team rows", flush=True)


def load_historical_csv(database):
    path = download(HISTORICAL_CSV_URL, CACHE / "player_stats_per_game.csv")
    count = 0
    unknown_codes = set()
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        required = {"Player", "Tm", "Year"}
        if not required.issubset(reader.fieldnames or []):
            raise RuntimeError(f"Historical CSV missing columns: {required - set(reader.fieldnames or [])}")
        for row in reader:
            code = normalize_code(row.get("Tm"))
            year = row.get("Year")
            if not code or code == "TOT" or re.fullmatch(r"\d+TM", code):
                continue
            team = franchise_for(code, year)
            if not team:
                unknown_codes.add(code)
                continue
            before = len(database[team])
            add_player(database, code, row.get("Player"), year)
            if len(database[team]) >= before:
                count += 1
    if count == 0:
        raise RuntimeError("Historical player CSV produced no franchise players")
    print(f"Historical CSV: processed {count:,} player-team rows", flush=True)
    if unknown_codes:
        print(f"Unmapped historical team codes (ignored unless franchise mapping is added): {sorted(unknown_codes)}", flush=True)


def load_recent_parquet(database):
    try:
        import pyarrow.parquet as pq
    except ImportError as exc:
        raise RuntimeError("pyarrow is required to read recent season files") from exc

    for season in RECENT_SEASONS:
        path = download(HF_BASE.format(season=season), CACHE / f"game_logs_{season}.parquet")
        table = pq.read_table(path, columns=["player_name", "team"])
        rows = table.to_pylist()
        if not rows:
            raise RuntimeError(f"No player-game rows found for {season}")
        accepted = 0
        unknown_codes = set()
        for row in rows:
            code = normalize_code(row.get("team"))
            player = row.get("player_name")
            team = franchise_for(code)
            if team and player:
                database[team].add(" ".join(str(player).split()))
                accepted += 1
            elif code:
                unknown_codes.add(code)
        if accepted == 0:
            raise RuntimeError(f"No recent player-team rows mapped for {season}")
        print(f"{season}: processed {accepted:,} player-game rows", flush=True)
        if unknown_codes:
            raise RuntimeError(f"Unmapped current-season team codes in {season}: {sorted(unknown_codes)}")


def main():
    database = {team: set() for team in TEAMS}
    load_1947(database)
    load_historical_csv(database)
    load_recent_parquet(database)

    if len(database) != 30:
        raise RuntimeError(f"Expected 30 franchises, got {len(database)}")
    empty = [team for team, players in database.items() if not players]
    if empty:
        raise RuntimeError(f"Empty franchise player lists: {empty}")

    def has(team, name):
        return name.casefold() in {player.casefold() for player in database[team]}

    checks = {
        "New York Knicks": ("Jalen Brunson", "OG Anunoby"),
        "Brooklyn Nets": ("Jason Kidd",),
        "Oklahoma City Thunder": ("Kevin Durant",),
        "Golden State Warriors": ("Wilt Chamberlain",),
        "Los Angeles Lakers": ("Kareem Abdul-Jabbar",),
        "Sacramento Kings": ("Oscar Robertson",),
        "Utah Jazz": ("Pete Maravich",),
        "Los Angeles Clippers": ("Bob McAdoo",),
        "San Antonio Spurs": ("George Gervin",),
        "Atlanta Hawks": ("Dominique Wilkins",),
        "Washington Wizards": ("Michael Jordan",),
        "Chicago Bulls": ("Michael Jordan",),
    }
    failures = [
        f"{team}: {player}"
        for team, names in checks.items()
        for player in names
        if not has(team, player)
    ]
    if failures:
        raise RuntimeError(f"Historical/current acceptance tests failed: {failures}")

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    normalized = {
        team: sorted(players, key=lambda name: (name.casefold(), name))
        for team, players in database.items()
    }
    OUTPUT.write_text(
        json.dumps(normalized, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )
    counts = {team: len(players) for team, players in normalized.items()}
    print("PASS: all 30 NBA franchises have player lists.", flush=True)
    print("PASS: Knicks Brunson + Anunoby, Nets Kidd, Thunder Durant.", flush=True)
    print("PASS: historical franchise and BAA-era spot checks.", flush=True)
    print(f"Saved {sum(counts.values()):,} unique franchise-player entries to {OUTPUT}", flush=True)
    for team, count in counts.items():
        print(f"{team}: {count}", flush=True)


if __name__ == "__main__":
    main()
