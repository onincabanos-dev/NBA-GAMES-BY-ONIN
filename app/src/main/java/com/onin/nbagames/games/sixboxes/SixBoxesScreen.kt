package com.onin.nbagames.games.sixboxes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class DraftPlayer(
    val name: String,
    val peakPpg: Double,
    val positions: Set<String>
)

private val draftPool = listOf(
    DraftPlayer("Luka Doncic", 33.9, setOf("PG")),
    DraftPlayer("Stephen Curry", 32.0, setOf("PG")),
    DraftPlayer("James Harden", 36.1, setOf("PG", "SG")),
    DraftPlayer("Allen Iverson", 33.0, setOf("PG", "SG")),
    DraftPlayer("Damian Lillard", 32.2, setOf("PG")),
    DraftPlayer("Trae Young", 29.6, setOf("PG")),
    DraftPlayer("Russell Westbrook", 31.6, setOf("PG")),
    DraftPlayer("Shai Gilgeous-Alexander", 31.4, setOf("PG", "SG")),
    DraftPlayer("Michael Jordan", 37.1, setOf("SG")),
    DraftPlayer("Kobe Bryant", 35.4, setOf("SG")),
    DraftPlayer("George Gervin", 33.1, setOf("SG", "SF")),
    DraftPlayer("Dwyane Wade", 30.2, setOf("SG")),
    DraftPlayer("Devin Booker", 30.0, setOf("SG")),
    DraftPlayer("Tracy McGrady", 32.1, setOf("SG", "SF")),
    DraftPlayer("LeBron James", 31.4, setOf("SF", "PF")),
    DraftPlayer("Kevin Durant", 32.0, setOf("SF", "PF")),
    DraftPlayer("Jayson Tatum", 30.1, setOf("SF", "PF")),
    DraftPlayer("Rick Barry", 35.6, setOf("SF")),
    DraftPlayer("Elgin Baylor", 38.3, setOf("SF", "PF")),
    DraftPlayer("Giannis Antetokounmpo", 31.1, setOf("PF", "C")),
    DraftPlayer("Anthony Davis", 28.1, setOf("PF", "C")),
    DraftPlayer("Dirk Nowitzki", 26.6, setOf("PF", "C")),
    DraftPlayer("Karl Malone", 31.0, setOf("PF")),
    DraftPlayer("Charles Barkley", 28.3, setOf("PF")),
    DraftPlayer("Bob Pettit", 31.1, setOf("PF", "C")),
    DraftPlayer("Wilt Chamberlain", 50.4, setOf("C")),
    DraftPlayer("Kareem Abdul-Jabbar", 34.8, setOf("C")),
    DraftPlayer("Joel Embiid", 33.1, setOf("C")),
    DraftPlayer("Shaquille O'Neal", 29.7, setOf("C")),
    DraftPlayer("David Robinson", 29.8, setOf("C")),
    DraftPlayer("Moses Malone", 31.1, setOf("C", "PF"))
)

private val draftRounds = listOf("PG", "SG", "SF", "PF", "V")

@Composable
fun SixBoxesScreen(onBack: () -> Unit) {
    val mode = remember { mutableStateOf("menu") }
    val roundIndex = remember { mutableStateOf(0) }
    val userTeam = remember { mutableStateListOf<DraftPlayer>() }
    val cpuTeam = remember { mutableStateListOf<DraftPlayer>() }
    val usedPlayers = remember { mutableStateListOf<DraftPlayer>() }
    val boxes = remember { mutableStateListOf<DraftPlayer>() }

    fun prepareRound() {
        if (roundIndex.value >= draftRounds.size) {
            mode.value = "result"
            return
        }
        val position = draftRounds[roundIndex.value]
        val eligible = draftPool.filter { it.positions.contains(position) && it !in usedPlayers }
        boxes.clear()
        boxes.addAll(eligible.shuffled().take(6))
        if (boxes.size < 6) {
            mode.value = "result"
        }
    }

    fun startDraft(selectedMode: String) {
        userTeam.clear()
        cpuTeam.clear()
        usedPlayers.clear()
        boxes.clear()
        roundIndex.value = 0
        mode.value = selectedMode
        prepareRound()
    }

    fun pickBox(index: Int) {
        if (index !in boxes.indices || mode.value !in listOf("solo_draft", "cpu_draft")) return
        val chosen = boxes[index]
        val position = draftRounds[roundIndex.value]
        userTeam.add(chosen)
        usedPlayers.add(chosen)

        if (mode.value == "cpu_draft") {
            val cpuOptions = draftPool.filter { it.positions.contains(position) && it !in usedPlayers }
            val cpuPick = cpuOptions.randomOrNull()
            if (cpuPick != null) {
                cpuTeam.add(cpuPick)
                usedPlayers.add(cpuPick)
            }
        }

        roundIndex.value += 1
        prepareRound()
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("SIX BOXES: NBA DRAFT", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            when (mode.value) {
                "menu" -> {
                    Text("FIVE ROUNDS. SIX RANDOM BOXES. ONE PICK PER ROUND.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Button(onClick = { startDraft("solo_draft") }, modifier = Modifier.fillMaxWidth()) { Text("SOLO MODE") }
                    Button(onClick = { startDraft("cpu_draft") }, modifier = Modifier.fillMaxWidth()) { Text("VS CPU") }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("BACK TO HOME") }
                }
                "solo_draft", "cpu_draft" -> {
                    val position = draftRounds[roundIndex.value]
                    Text(if (mode.value == "cpu_draft") "YOUR TURN • VS CPU" else "SOLO DRAFT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("ROUND ${roundIndex.value + 1} OF 5", fontWeight = FontWeight.Bold)
                    Text("POSITION: $position", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("Choose ONE box. The player is locked after your pick.")
                    Text("YOUR LINEUP: ${userTeam.size}/5", fontWeight = FontWeight.SemiBold)
                    if (mode.value == "cpu_draft") Text("CPU LINEUP: ${cpuTeam.size}/5", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(boxes) { index, _ ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Button(
                                    onClick = { pickBox(index) },
                                    modifier = Modifier.fillMaxWidth().height(104.dp)
                                ) {
                                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                        Text((index + 1).toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                                        Text("PICK BOX")
                                    }
                                }
                            }
                        }
                    }
                    Text("Peak PPG stays hidden until the draft ends.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("QUIT DRAFT") }
                }
                "result" -> {
                    Text("DRAFT COMPLETE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("YOUR TEAM", fontWeight = FontWeight.Bold)
                    userTeam.forEachIndexed { index, player ->
                        Text("${draftRounds[index]} • ${player.name} — ${"%.1f".format(player.peakPpg)} PPG")
                    }
                    val userScore = userTeam.sumOf { it.peakPpg }
                    Spacer(Modifier.height(6.dp))
                    Text("YOUR TOTAL: ${"%.1f".format(userScore)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    if (cpuTeam.isNotEmpty()) {
                        Text("CPU TEAM", fontWeight = FontWeight.Bold)
                        cpuTeam.forEachIndexed { index, player ->
                            Text("${draftRounds[index]} • ${player.name} — ${"%.1f".format(player.peakPpg)} PPG")
                        }
                        val cpuScore = cpuTeam.sumOf { it.peakPpg }
                        Text("CPU TOTAL: ${"%.1f".format(cpuScore)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (userScore > cpuScore) "YOU WIN!" else if (userScore < cpuScore) "CPU WINS!" else "IT'S A TIE!")
                    }
                    Button(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK TO MODES") }
                    OutlinedButton(onClick = { startDraft(if (cpuTeam.isEmpty()) "solo_draft" else "cpu_draft") }, modifier = Modifier.fillMaxWidth()) { Text("PLAY AGAIN") }
                }
            }
        }
    }
}
