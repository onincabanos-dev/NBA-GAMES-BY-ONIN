package com.onin.nbagames.games.careerpathbattle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class CareerPlayer(val name: String, val teams: List<String>)

private val careerPlayers = listOf(
    CareerPlayer("LeBron James", listOf("Cleveland Cavaliers", "Miami Heat", "Cleveland Cavaliers", "Los Angeles Lakers")),
    CareerPlayer("Shaquille O'Neal", listOf("Orlando Magic", "Los Angeles Lakers", "Miami Heat", "Phoenix Suns", "Cleveland Cavaliers", "Boston Celtics")),
    CareerPlayer("Chris Paul", listOf("New Orleans Hornets", "Los Angeles Clippers", "Houston Rockets", "Oklahoma City Thunder", "Phoenix Suns", "Golden State Warriors", "San Antonio Spurs", "Los Angeles Clippers")),
    CareerPlayer("Carmelo Anthony", listOf("Denver Nuggets", "New York Knicks", "Oklahoma City Thunder", "Houston Rockets", "Portland Trail Blazers", "Los Angeles Lakers")),
    CareerPlayer("Vince Carter", listOf("Toronto Raptors", "New Jersey Nets", "Orlando Magic", "Phoenix Suns", "Dallas Mavericks", "Memphis Grizzlies", "Sacramento Kings", "Atlanta Hawks")),
    CareerPlayer("Ray Allen", listOf("Milwaukee Bucks", "Seattle SuperSonics", "Boston Celtics", "Miami Heat")),
    CareerPlayer("Paul Pierce", listOf("Boston Celtics", "Brooklyn Nets", "Washington Wizards", "Los Angeles Clippers")),
    CareerPlayer("Kevin Durant", listOf("Oklahoma City Thunder", "Golden State Warriors", "Brooklyn Nets", "Phoenix Suns")),
    CareerPlayer("Dwight Howard", listOf("Orlando Magic", "Los Angeles Lakers", "Houston Rockets", "Atlanta Hawks", "Charlotte Hornets", "Washington Wizards", "Los Angeles Lakers", "Philadelphia 76ers")),
    CareerPlayer("Derrick Rose", listOf("Chicago Bulls", "New York Knicks", "Cleveland Cavaliers", "Minnesota Timberwolves", "Detroit Pistons", "New York Knicks", "Memphis Grizzlies"))
)

private val careerDifficulties = listOf("EASY", "MEDIUM", "HARD", "IMPOSSIBLE")

private fun generateCpuOrder(correct: List<String>, level: String): List<String> {
    val result = correct.toMutableList()
    when (level) {
        "EASY" -> return result.shuffled()
        "MEDIUM" -> {
            if (result.size > 1) {
                val a = (0 until result.size).random()
                var b = (0 until result.size).random()
                while (a == b) b = (0 until result.size).random()
                val temp = result[a]
                result[a] = result[b]
                result[b] = temp
            }
        }
        "HARD" -> {
            if (result.size > 1) {
                val a = (0 until result.size - 1).random()
                val temp = result[a]
                result[a] = result[a + 1]
                result[a + 1] = temp
            }
        }
        else -> return result
    }
    return result
}

@Composable
fun CareerPathBattleScreen(onBack: () -> Unit) {
    val mode = remember { mutableStateOf("menu") }
    val difficulty = remember { mutableStateOf("EASY") }
    val selectedMode = remember { mutableStateOf("SOLO") }
    val cpuScore = remember { mutableStateOf(0) }
    val cpuOrder = remember { mutableStateListOf<String>() }
    val current = remember { mutableStateOf<CareerPlayer?>(null) }
    val orderedTeams = remember { mutableStateListOf<String>() }
    val submitted = remember { mutableStateOf(false) }
    val score = remember { mutableStateOf(0) }
    val maxScore = remember { mutableStateOf(0) }
    val round = remember { mutableStateOf(1) }
    val totalRounds = 5

    fun startGame(level: String) {
        difficulty.value = level
        score.value = 0
        maxScore.value = 0
        cpuScore.value = 0
        round.value = 1
        mode.value = "playing"
        val player = careerPlayers.filter { it.teams.size >= when (level) {
            "EASY" -> 3
            "MEDIUM" -> 4
            "HARD" -> 5
            else -> 6
        } }.random()
        current.value = player
        orderedTeams.clear()
        orderedTeams.addAll(player.teams.shuffled())
        cpuOrder.clear()
        cpuOrder.addAll(generateCpuOrder(player.teams, level))
        submitted.value = false
    }

    fun nextRound() {
        if (round.value >= totalRounds) {
            mode.value = "finished"
            return
        }
        round.value += 1
        val minimum = when (difficulty.value) {
            "EASY" -> 3
            "MEDIUM" -> 4
            "HARD" -> 5
            else -> 6
        }
        val previousName = current.value?.name
        val player = careerPlayers.filter { it.teams.size >= minimum && it.name != previousName }.random()
        current.value = player
        orderedTeams.clear()
        orderedTeams.addAll(player.teams.shuffled())
        cpuOrder.clear()
        cpuOrder.addAll(generateCpuOrder(player.teams, difficulty.value))
        submitted.value = false
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NBA CAREER PATH BATTLE", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            when (mode.value) {
                "menu" -> {
                    Text("PUT THE CAREER TEAMS IN THE CORRECT CHRONOLOGICAL ORDER.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("SELECT GAME MODE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Button(onClick = { selectedMode.value = "SOLO"; mode.value = "difficulty" }, modifier = Modifier.fillMaxWidth()) { Text("SOLO MODE") }
                    Button(onClick = { selectedMode.value = "VS CPU"; mode.value = "difficulty" }, modifier = Modifier.fillMaxWidth()) { Text("VS CPU") }
                    Button(onClick = { mode.value = "local_setup" }, modifier = Modifier.fillMaxWidth()) { Text("LOCAL MULTIPLAYER") }
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("BACK TO HOME") }
                }
                "local_setup" -> {
                    Text("LOCAL MULTIPLAYER", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Local multiplayer setup is coming next.")
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK") }
                }
                "difficulty" -> {
                    Text("${selectedMode.value} MODE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Choose your difficulty:")
                    careerDifficulties.forEach { level -> Button(onClick = { startGame(level) }, modifier = Modifier.fillMaxWidth()) { Text(level) } }
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK") }
                }
                "playing" -> {
                    val player = current.value
                    Text("${selectedMode.value} • ${difficulty.value}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("ROUND ${round.value} OF $totalRounds", fontWeight = FontWeight.Bold)
                    Text("WHOSE CAREER PATH?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(player?.name ?: "", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text(if (submitted.value) "FINAL ORDER • SCORE: ${score.value}" else "Arrange the teams from earliest to latest. Use the arrows to move each team.")
                    if (!submitted.value) {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(orderedTeams, key = { index, team -> "$index-$team" }) { index, team ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("${index + 1}.", fontWeight = FontWeight.Black)
                                        Text(team, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                        OutlinedButton(onClick = {
                                            if (index > 0) {
                                                val item = orderedTeams.removeAt(index)
                                                orderedTeams.add(index - 1, item)
                                            }
                                        }, enabled = index > 0) { Text("↑") }
                                        OutlinedButton(onClick = {
                                            if (index < orderedTeams.lastIndex) {
                                                val item = orderedTeams.removeAt(index)
                                                orderedTeams.add(index + 1, item)
                                            }
                                        }, enabled = index < orderedTeams.lastIndex) { Text("↓") }
                                    }
                                }
                            }
                        }
                        Button(onClick = {
                            val correct = player?.teams ?: emptyList()
                            score.value += orderedTeams.indices.count { orderedTeams[it] == correct[it] }
                            if (selectedMode.value == "VS CPU") cpuScore.value += cpuOrder.indices.count { cpuOrder[it] == correct[it] }
                            maxScore.value += correct.size
                            submitted.value = true
                        }, modifier = Modifier.fillMaxWidth()) { Text("SUBMIT ANSWER") }
                    } else {
                        Card(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("CORRECT CAREER ORDER", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                player?.teams?.forEachIndexed { index, team -> Text("${index + 1}. $team") }
                                Text("YOUR SCORE THIS ROUND: ${orderedTeams.indices.count { orderedTeams[it] == (player?.teams?.getOrNull(it) ?: "") }} / ${orderedTeams.size}", fontWeight = FontWeight.Bold)
                                if (selectedMode.value == "VS CPU") {
                                    Text("CPU'S ORDER", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                    cpuOrder.forEachIndexed { index, team -> Text("${index + 1}. $team") }
                                    Text("CPU SCORE THIS ROUND: ${cpuOrder.indices.count { cpuOrder[it] == (player?.teams?.getOrNull(it) ?: "") }} / ${cpuOrder.size}", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Button(onClick = { nextRound() }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (round.value == totalRounds) "SEE FINAL SCORE" else "NEXT PLAYER")
                        }
                    }
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("QUIT GAME") }
                }
                "finished" -> {
                    Text("GAME COMPLETE", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                    Text("FINAL SCORE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("${score.value} / ${maxScore.value}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black)
                    if (selectedMode.value == "VS CPU") {
                        Text("CPU SCORE: ${cpuScore.value} / ${maxScore.value}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(if (score.value > cpuScore.value) "YOU WIN!" else if (score.value < cpuScore.value) "CPU WINS!" else "IT'S A TIE!")
                    }
                    Text("Difficulty: ${difficulty.value}")
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { startGame(difficulty.value) }, modifier = Modifier.fillMaxWidth()) { Text("PLAY AGAIN") }
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK TO GAME MODES") }
                }
            }
        }
    }
}
