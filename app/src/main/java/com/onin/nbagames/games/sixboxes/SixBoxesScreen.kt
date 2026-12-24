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
import androidx.compose.foundation.lazy.grid.items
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

private data class DraftPlayer(
    val name: String,
    val peakPpg: Double,
    val positions: Set<String>
)

private data class DraftBox(
    val number: Int,
    val player: DraftPlayer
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
    DraftPlayer("Ray Allen", 26.4, setOf("SG")),
    DraftPlayer("Reggie Miller", 24.6, setOf("SG")),
    DraftPlayer("Clyde Drexler", 27.2, setOf("SG", "SF")),
    DraftPlayer("Klay Thompson", 22.3, setOf("SG")),
    DraftPlayer("LeBron James", 31.4, setOf("SF", "PF")),
    DraftPlayer("Kevin Durant", 32.0, setOf("SF", "PF")),
    DraftPlayer("Jayson Tatum", 30.1, setOf("SF", "PF")),
    DraftPlayer("Rick Barry", 35.6, setOf("SF")),
    DraftPlayer("Elgin Baylor", 38.3, setOf("SF", "PF")),
    DraftPlayer("Larry Bird", 29.9, setOf("SF", "PF")),
    DraftPlayer("Julius Erving", 31.9, setOf("SF")),
    DraftPlayer("Kawhi Leonard", 30.8, setOf("SF")),
    DraftPlayer("Paul Pierce", 26.8, setOf("SF")),
    DraftPlayer("Giannis Antetokounmpo", 31.1, setOf("PF", "C")),
    DraftPlayer("Anthony Davis", 28.1, setOf("PF", "C")),
    DraftPlayer("Dirk Nowitzki", 26.6, setOf("PF", "C")),
    DraftPlayer("Karl Malone", 31.0, setOf("PF")),
    DraftPlayer("Charles Barkley", 28.3, setOf("PF")),
    DraftPlayer("Bob Pettit", 31.1, setOf("PF", "C")),
    DraftPlayer("Kevin Garnett", 24.2, setOf("PF", "C")),
    DraftPlayer("Tim Duncan", 25.5, setOf("PF", "C")),
    DraftPlayer("Chris Webber", 27.1, setOf("PF", "C")),
    DraftPlayer("Wilt Chamberlain", 50.4, setOf("C")),
    DraftPlayer("Kareem Abdul-Jabbar", 34.8, setOf("C")),
    DraftPlayer("Joel Embiid", 33.1, setOf("C")),
    DraftPlayer("Shaquille O'Neal", 29.7, setOf("C")),
    DraftPlayer("David Robinson", 29.8, setOf("C")),
    DraftPlayer("Moses Malone", 31.1, setOf("C", "PF")),
    DraftPlayer("Bill Russell", 18.9, setOf("C")),
    DraftPlayer("Hakeem Olajuwon", 27.8, setOf("C")),
    DraftPlayer("Patrick Ewing", 28.6, setOf("C")),
    DraftPlayer("Nikola Jokic", 29.6, setOf("C"))
)

private val draftRounds = listOf("PG", "SG", "SF", "PF", "C")

@Composable
fun SixBoxesScreen(onBack: () -> Unit) {
    val mode = remember { mutableStateOf("menu") }
    val roundIndex = remember { mutableStateOf(0) }
    val userTeam = remember { mutableStateListOf<DraftPlayer>() }
    val cpuTeam = remember { mutableStateListOf<DraftPlayer>() }
    val usedPlayers = remember { mutableStateListOf<DraftPlayer>() }
    val boxes = remember { mutableStateListOf<DraftBox>() }
    val revealedBox = remember { mutableStateOf<DraftBox?>(null) }

    fun prepareRound() {
        revealedBox.value = null
        boxes.clear()
        if (roundIndex.value >= draftRounds.size) {
            mode.value = "result"
            return
        }
        val position = draftRounds[roundIndex.value]
        var eligible = draftPool.filter { position in it.positions && it !in usedPlayers }
        if (mode.value == "cpu_draft") {
            val cpuPick = eligible.randomOrNull()
            if (cpuPick != null) {
                cpuTeam.add(cpuPick)
                usedPlayers.add(cpuPick)
            }
            eligible = draftPool.filter { position in it.positions && it !in usedPlayers }
        }
        val choices = eligible.shuffled().take(6)
        if (choices.size < 6) {
            mode.value = "result"
            return
        }
        boxes.addAll(choices.mapIndexed { index, player -> DraftBox(index + 1, player) })
    }

    fun startDraft(selectedMode: String) {
        userTeam.clear()
        cpuTeam.clear()
        usedPlayers.clear()
        boxes.clear()
        revealedBox.value = null
        roundIndex.value = 0
        mode.value = selectedMode
        prepareRound()
    }

    fun passRevealedPlayer() {
        val selected = revealedBox.value ?: return
        if (boxes.size <= 1) return
        boxes.remove(selected)
        revealedBox.value = null
    }

    fun keepRevealedPlayer() {
        val selected = revealedBox.value ?: return
        userTeam.add(selected.player)
        usedPlayers.add(selected.player)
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
                    Text("FIVE ROUNDS. SIX RANDOM BOXES. PICK, REVEAL, THEN KEEP OR PASS.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Button(onClick = { startDraft("solo_draft") }, modifier = Modifier.fillMaxWidth()) { Text("SOLO MODE") }
                    Button(onClick = { startDraft("cpu_draft") }, modifier = Modifier.fillMaxWidth()) { Text("VS CPU") }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("BACK TO HOME") }
                }
                "solo_draft", "cpu_draft" -> {
                    val position = draftRounds[roundIndex.value]
                    Text(if (mode.value == "cpu_draft") "YOUR TURN • VS CPU" else "SOLO DRAFT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("ROUND ${roundIndex.value + 1} OF 5", fontWeight = FontWeight.Bold)
                    Text("POSITION: $position", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("Choose a box to reveal its player. PASS to discard it, or KEEP to lock it in.")
                    Text("YOUR LINEUP: ${userTeam.size}/5", fontWeight = FontWeight.SemiBold)
                    if (mode.value == "cpu_draft") Text("CPU LINEUP: ${cpuTeam.size}/5", color = MaterialTheme.colorScheme.onSurfaceVariant)

                    val reveal = revealedBox.value
                    if (reveal != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(20.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("BOX ${reveal.number}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(reveal.player.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                                Spacer(Modifier.height(20.dp))
                                Button(onClick = { keepRevealedPlayer() }, modifier = Modifier.fillMaxWidth()) { Text("KEEP PLAYER") }
                                OutlinedButton(
                                    onClick = { passRevealedPlayer() },
                                    enabled = boxes.size > 1,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (boxes.size > 1) "PASS PLAYER" else "LAST BOX • MUST KEEP")
                                }
                            }
                        }
                    } else {
                        Text("Choose one of the remaining boxes. Passed boxes are gone.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(boxes, key = { it.number }) { box ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                    Button(
                                        onClick = { revealedBox.value = box },
                                        modifier = Modifier.fillMaxWidth().height(104.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(box.number.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                                            Text("OPEN BOX")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Text("Peak PPG stays hidden until the final results.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("QUIT DRAFT") }
                }
                "result" -> {
                    Text("DRAFT COMPLETE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("YOUR TEAM", fontWeight = FontWeight.Bold)
                    userTeam.forEachIndexed { index, player ->
                        Text("${draftRounds[index]} • ${player.name} — ${"%.1f".format(player.peakPpg)} PPG")
                    }
                    val userScore = userTeam.map { it.peakPpg }.average()
                    Spacer(Modifier.height(6.dp))
                    Text("YOUR AVERAGE: ${"%.1f".format(userScore)} PPG", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    if (cpuTeam.isNotEmpty()) {
                        Text("CPU TEAM", fontWeight = FontWeight.Bold)
                        cpuTeam.forEachIndexed { index, player ->
                            Text("${draftRounds[index]} • ${player.name} — ${"%.1f".format(player.peakPpg)} PPG")
                        }
                        val cpuScore = cpuTeam.map { it.peakPpg }.average()
                        Text("CPU AVERAGE: ${"%.1f".format(cpuScore)} PPG", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (userScore > cpuScore) "YOU WIN!" else if (userScore < cpuScore) "CPU WINS!" else "IT'S A TIE!")
                    }
                    Button(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK TO MODES") }
                    OutlinedButton(onClick = { startDraft(if (cpuTeam.isEmpty()) "solo_draft" else "cpu_draft") }, modifier = Modifier.fillMaxWidth()) { Text("PLAY AGAIN") }
                }
            }
        }
    }
}
