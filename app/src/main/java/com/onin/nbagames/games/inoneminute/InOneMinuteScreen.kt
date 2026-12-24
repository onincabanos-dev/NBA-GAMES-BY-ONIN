package com.onin.nbagames.games.inoneminute

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Locale

private fun normalizePlayerName(value: String): String =
    value.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

private fun loadFranchisePlayers(context: android.content.Context): Map<String, List<String>> {
    return runCatching {
        val json = context.assets.open("nba_franchise_players.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = org.json.JSONObject(json)
        buildMap {
            val keys = root.keys()
            while (keys.hasNext()) {
                val team = keys.next()
                val array = root.getJSONArray(team)
                put(team, (0 until array.length()).map { array.getString(it) })
            }
        }
    }.getOrDefault(emptyMap())
}


@Composable
fun InOneMinuteScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val teamPlayers = remember(context) { loadFranchisePlayers(context) }
    val databaseReady = teamPlayers.size == 30 && teamPlayers.values.all { it.isNotEmpty() }
    val page = remember { mutableStateOf("menu") }
    val mode = remember { mutableStateOf("solo") }
    val team = remember { mutableStateOf("") }
    val seconds = remember { mutableStateOf(60) }
    val entry = remember { mutableStateOf("") }
    val feedback = remember { mutableStateOf("") }
    val answers = remember { mutableStateListOf<String>() }
    val playerNames = remember { mutableStateListOf("Player 1", "Player 2", "Player 3", "Player 4") }
    val playerCount = remember { mutableStateOf(2) }
    val turn = remember { mutableStateOf(0) }
    val scores = remember { mutableStateListOf<Int>() }
    val cpuScore = remember { mutableStateOf(0) }

    fun startTurn(index: Int = 0) {
        if (!databaseReady) {
            page.value = "database_error"
            return
        }
        team.value = teamPlayers.keys.random()
        seconds.value = 60
        entry.value = ""
        feedback.value = ""
        answers.clear()
        turn.value = index
        page.value = "playing"
    }

    fun submitAnswer() {
        val raw = entry.value.trim()
        if (raw.isBlank()) return
        val normalized = normalizePlayerName(raw)
        val roster = teamPlayers[team.value].orEmpty()
        val exactFullName = roster.firstOrNull { normalizePlayerName(it) == normalized }
        val surnameMatches = roster.filter {
            normalizePlayerName(it.substringAfterLast(" ")) == normalized
        }
        val alreadyNamed = exactFullName?.let { it in answers } == true ||
            (exactFullName == null && surnameMatches.isNotEmpty() && surnameMatches.all { it in answers })
        val matchedPlayer = exactFullName?.takeIf { it !in answers }
            ?: surnameMatches.firstOrNull { it !in answers }
        feedback.value = when {
            alreadyNamed -> "Already named!"
            matchedPlayer == null -> "Not in this team's all-time player list."
            else -> {
                answers.add(matchedPlayer)
                "Correct! +1 point"
            }
        }
        entry.value = ""
    }

    LaunchedEffect(page.value, seconds.value) {
        if (page.value == "playing" && seconds.value > 0) {
            delay(1000)
            seconds.value -= 1
            if (seconds.value == 1) {
                // The next timer tick moves the turn to its result screen.
            }
        } else if (page.value == "playing" && seconds.value == 0) {
            if (mode.value == "local") {
                scores[turn.value] = answers.size
                if (turn.value < playerCount.value - 1) page.value = "handoff" else page.value = "result"
            } else {
                if (mode.value == "cpu") cpuScore.value = (7..15).random()
                page.value = "result"
            }
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NBA IN ONE MINUTE", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            when (page.value) {
                "menu" -> {
                    Text("HOW MANY NBA PLAYERS CAN YOU NAME IN 60 SECONDS?", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(if (databaseReady) "ALL-TIME DATABASE • 30/30 TEAMS" else "ALL-TIME DATABASE NOT READY • 0/30 TEAMS", color = if (databaseReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Button(onClick = { mode.value = "solo"; startTurn() }, enabled = databaseReady, modifier = Modifier.fillMaxWidth()) { Text("SOLO MODE") }
                    Button(onClick = { mode.value = "cpu"; startTurn() }, enabled = databaseReady, modifier = Modifier.fillMaxWidth()) { Text("VS CPU") }
                    OutlinedButton(onClick = { mode.value = "local"; page.value = "setup" }, enabled = databaseReady, modifier = Modifier.fillMaxWidth()) { Text("LOCAL MULTIPLAYER") }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("BACK TO HOME") }
                }
                "setup" -> {
                    Text("LOCAL MULTIPLAYER", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Choose 2–4 players. Each player gets one minute.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (2..4).forEach { count ->
                            if (playerCount.value == count) Button(onClick = { playerCount.value = count }) { Text("$count") }
                            else OutlinedButton(onClick = { playerCount.value = count }) { Text("$count") }
                        }
                    }
                    (0 until playerCount.value).forEach { i ->
                        TextField(value = playerNames[i], onValueChange = { playerNames[i] = it }, label = { Text("Player ${i + 1}") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    Button(onClick = { scores.clear(); repeat(playerCount.value) { scores.add(0) }; startTurn(0) }, enabled = databaseReady, modifier = Modifier.fillMaxWidth()) { Text("START MATCH") }
                    OutlinedButton(onClick = { page.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK") }
                }
                "database_error" -> {
                    Text("ALL-TIME DATABASE UNAVAILABLE", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Black)
                    Text("The game needs the complete 30-team franchise database. No limited sample list will be used.")
                    OutlinedButton(onClick = { page.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK") }
                }
                "playing" -> {
                    Text(if (mode.value == "local") playerNames[turn.value] else if (mode.value == "cpu") "YOU • VS CPU" else "SOLO MODE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(team.value.uppercase(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("TIME LEFT", fontWeight = FontWeight.Bold)
                    Text("00:${seconds.value.toString().padStart(2, '0')}", style = MaterialTheme.typography.displayMedium, color = if (seconds.value <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                    Text("Score: ${answers.size}", fontWeight = FontWeight.Bold)
                    TextField(value = entry.value, onValueChange = { entry.value = it }, label = { Text("Enter player surname") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { submitAnswer() }, enabled = entry.value.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("SUBMIT PLAYER") }
                    Text(feedback.value, color = MaterialTheme.colorScheme.secondary)
                    Text("VALID ANSWERS", fontWeight = FontWeight.Bold)
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(answers) { Text("• $it") }
                    }
                    OutlinedButton(onClick = { seconds.value = 0 }, modifier = Modifier.fillMaxWidth()) { Text("END TURN") }
                }
                "handoff" -> {
                    Text("TIME'S UP!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("${playerNames[turn.value]} scored ${scores[turn.value]} points.")
                    Text("Pass the phone to ${playerNames[turn.value + 1]}. Their team will be randomized.")
                    Button(onClick = { startTurn(turn.value + 1) }, modifier = Modifier.fillMaxWidth()) { Text("NEXT PLAYER") }
                }
                "result" -> {
                    Text("TIME'S UP!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    if (mode.value == "local") {
                        Text("FINAL LEADERBOARD", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        scores.indices.sortedByDescending { scores[it] }.forEachIndexed { rank, i -> Text("${rank + 1}. ${playerNames[i]} — ${scores[i]} points") }
                        val winner = scores.indices.maxByOrNull { scores[it] }
                        if (winner != null) Text("WINNER: ${playerNames[winner]}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    } else {
                        Text("YOUR SCORE: ${answers.size}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        if (mode.value == "cpu") {
                            Text("CPU SCORE: ${cpuScore.value}")
                            Text(if (answers.size > cpuScore.value) "YOU WIN!" else if (answers.size < cpuScore.value) "CPU WINS!" else "IT'S A TIE!", fontWeight = FontWeight.Bold)
                        }
                        Text("TEAM: ${team.value}")
                        answers.forEach { Text("• $it") }
                    }
                    Button(onClick = { page.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK TO MODES") }
                    OutlinedButton(onClick = { startTurn() }, modifier = Modifier.fillMaxWidth()) { Text("PLAY AGAIN") }
                }
            }
        }
    }
}
