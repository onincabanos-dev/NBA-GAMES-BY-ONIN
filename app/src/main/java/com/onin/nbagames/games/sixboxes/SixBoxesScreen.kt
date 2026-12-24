package com.onin.nbagames.games.sixboxes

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

private data class DraftPlayer(val name: String, val peakPpg: Double)

private val draftPool = listOf(
    DraftPlayer("Wilt Chamberlain", 50.4),
    DraftPlayer("Michael Jordan", 37.1),
    DraftPlayer("James Harden", 36.1),
    DraftPlayer("Kobe Bryant", 35.4),
    DraftPlayer("Luka Doncic", 33.9),
    DraftPlayer("Joel Embiid", 33.1),
    DraftPlayer("Allen Iverson", 33.0),
    DraftPlayer("George Gervin", 33.1),
    DraftPlayer("Kareem Abdul-Jabbar", 34.8),
    DraftPlayer("Rick Barry", 35.6),
    DraftPlayer("LeBron James", 31.4),
    DraftPlayer("Kevin Durant", 32.0),
    DraftPlayer("Stephen Curry", 32.0),
    DraftPlayer("Giannis Antetokounmpo", 31.1),
    DraftPlayer("Jayson Tatum", 30.1),
    DraftPlayer("Damian Lillard", 32.2),
    DraftPlayer("Trae Young", 29.6),
    DraftPlayer("Devin Booker", 30.0),
    DraftPlayer("Anthony Davis", 28.1),
    DraftPlayer("Shai Gilgeous-Alexander", 31.4),
    DraftPlayer("Russell Westbrook", 31.6),
    DraftPlayer("Dwyane Wade", 30.2),
    DraftPlayer("Tracy McGrady", 32.1),
    DraftPlayer("Elgin Baylor", 38.3)
)

@Composable
fun SixBoxesScreen(onBack: () -> Unit) {
    val mode = remember { mutableStateOf("menu") }
    val soloTeam = remember { mutableStateListOf<DraftPlayer>() }
    val cpuTeam = remember { mutableStateListOf<DraftPlayer>() }
    val available = remember { mutableStateListOf<DraftPlayer>() }

    fun startDraft() {
        soloTeam.clear()
        cpuTeam.clear()
        available.clear()
        available.addAll(draftPool.shuffled())
        mode.value = if (mode.value == "solo") "solo_draft" else "cpu_draft"
    }

    fun pickPlayer(player: DraftPlayer, vsCpu: Boolean) {
        if (soloTeam.size >= 6 || player !in available) return
        soloTeam.add(player)
        available.remove(player)
        if (vsCpu && cpuTeam.size < 6 && available.isNotEmpty()) {
            val cpuPick = available.maxByOrNull { it.peakPpg }
            if (cpuPick != null) {
                cpuTeam.add(cpuPick)
                available.remove(cpuPick)
            }
        }
        if (soloTeam.size == 6) mode.value = "result"
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("SIX BOXES: NBA DRAFT", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            when (mode.value) {
                "menu" -> {
                    Text("DRAFT SIX NBA PLAYERS. BUILD YOUR BEST LINEUP.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Button(onClick = { mode.value = "solo"; startDraft() }, modifier = Modifier.fillMaxWidth()) { Text("SOLO MODE") }
                    Button(onClick = { mode.value = "cpu"; startDraft() }, modifier = Modifier.fillMaxWidth()) { Text("VS CPU") }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("BACK TO HOME") }
                }
                "solo_draft", "cpu_draft" -> {
                    val vsCpu = mode.value == "cpu_draft"
                    Text(if (vsCpu) "YOUR TURN • VS CPU" else "SOLO DRAFT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Pick ${6 - soloTeam.size} more player(s). Each player can only be drafted once.")
                    Text("YOUR PICKS: ${soloTeam.size}/6", fontWeight = FontWeight.SemiBold)
                    if (vsCpu) Text("CPU PICKS: ${cpuTeam.size}/6", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        items(available, key = { it.name }) { player ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(player.name, fontWeight = FontWeight.Bold)
                                        Text("Peak PPG: %.1f".format(player.peakPpg), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Button(onClick = { pickPlayer(player, vsCpu) }) { Text("DRAFT") }
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("QUIT DRAFT") }
                }
                "result" -> {
                    Text("DRAFT COMPLETE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("YOUR TEAM", fontWeight = FontWeight.Bold)
                    soloTeam.forEachIndexed { index, player -> Text("${index + 1}. ${player.name} — %.1f PPG".format(player.peakPpg)) }
                    val yourScore = soloTeam.sumOf { it.peakPpg }
                    Spacer(Modifier.height(6.dp))
                    Text("YOUR TOTAL: %.1f".format(yourScore), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    if (cpuTeam.isNotEmpty()) {
                        Text("CPU TEAM", fontWeight = FontWeight.Bold)
                        cpuTeam.forEachIndexed { index, player -> Text("${index + 1}. ${player.name} — %.1f PPG".format(player.peakPpg)) }
                        val cpuScore = cpuTeam.sumOf { it.peakPpg }
                        Text("CPU TOTAL: %.1f".format(cpuScore), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (yourScore > cpuScore) "YOU WIN!" else if (yourScore < cpuScore) "CPU WINS!" else "IT'S A TIE!")
                    } else {
                        Text("Solo score shown for this round.")
                    }
                    Button(onClick = { mode.value = "menu" }, modifier = Modifier.fillMaxWidth()) { Text("BACK TO MODES") }
                    OutlinedButton(onClick = { mode.value = if (cpuTeam.isEmpty()) "solo" else "cpu"; startDraft() }, modifier = Modifier.fillMaxWidth()) { Text("PLAY AGAIN") }
                }
            }
        }
    }
}
