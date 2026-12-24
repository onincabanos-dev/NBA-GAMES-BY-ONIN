package com.onin.nbagames.games.guesstheimposter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private data class ImposterPlayer(val name: String, val word: String, val isImposter: Boolean)

private val nbaWords = listOf(
    "LeBron James", "Stephen Curry", "Kevin Durant", "Kobe Bryant",
    "Michael Jordan", "Shaquille O'Neal", "Luka Doncic", "Jayson Tatum",
    "Giannis Antetokounmpo", "Nikola Jokic", "Allen Iverson", "Tim Duncan",
    "Dwyane Wade", "James Harden", "Kyrie Irving", "Anthony Edwards"
)

@Composable
private fun LocalGuessTheImposterScreen(onBack: () -> Unit) {
    val page = remember { mutableStateOf("setup") }
    val playerCount = remember { mutableStateOf(3) }
    val playerNames = remember { mutableStateListOf("Player 1", "Player 2", "Player 3", "Player 4") }
    val players = remember { mutableStateOf(emptyList<ImposterPlayer>()) }
    val alive = remember { mutableStateOf(emptyList<Int>()) }
    val revealIndex = remember { mutableStateOf(0) }
    val revealVisible = remember { mutableStateOf(false) }
    val voterIndex = remember { mutableStateOf(0) }
    val votes = remember { mutableStateOf(emptyList<Int>()) }
    val tiedCandidates = remember { mutableStateOf(emptyList<Int>()) }
    val isTieBreak = remember { mutableStateOf(false) }
    val finalGuess = remember { mutableStateOf("") }
    val resultText = remember { mutableStateOf("") }
    val lastImposterIndex = remember { mutableStateOf<Int?>(null) }

    fun beginGame() {
        val eligibleImposters = (0 until playerCount.value).filter { it != lastImposterIndex.value }
        val imposterIndex = eligibleImposters.random()
        lastImposterIndex.value = imposterIndex
        val commonWord = nbaWords.random()
        val differentWord = nbaWords.filterNot { it == commonWord }.random()
        players.value = List(playerCount.value) { index ->
            ImposterPlayer(
                name = playerNames[index].trim().ifBlank { "Player ${index + 1}" },
                word = if (index == imposterIndex) differentWord else commonWord,
                isImposter = index == imposterIndex
            )
        }
        alive.value = players.value.indices.toList()
        revealIndex.value = 0
        revealVisible.value = false
        voterIndex.value = 0
        votes.value = emptyList()
        tiedCandidates.value = emptyList()
        isTieBreak.value = false
        finalGuess.value = ""
        resultText.value = ""
        page.value = "reveal"
    }

    fun startVoting(tieBreak: Boolean = false) {
        isTieBreak.value = tieBreak
        votes.value = emptyList()
        voterIndex.value = 0
        page.value = "vote"
    }

    fun finishVote() {
        val counts = votes.value.groupingBy { it }.eachCount()
        val highest = counts.values.maxOrNull() ?: 0
        val leaders = counts.filterValues { it == highest }.keys.toList()
        if (leaders.size > 1) {
            tiedCandidates.value = leaders
            page.value = "tie"
            return
        }
        val eliminated = leaders.first()
        if (players.value[eliminated].isImposter) {
            page.value = "final_guess"
        } else {
            alive.value = alive.value.filterNot { it == eliminated }
            if (alive.value.size <= 2) {
                resultText.value = "THE IMPOSTER WINS! They survived until only two players remained."
                page.value = "result"
            } else {
                page.value = "discussion"
            }
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "GUESS THE IMPOSTER",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            when (page.value) {
                "setup" -> {
                    Text("LOCAL MULTIPLAYER", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Pass the phone around. Each player gets a secret NBA player name.")
                    Text("Number of players", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        (3..4).forEach { count ->
                            if (playerCount.value == count) {
                                Button(onClick = { playerCount.value = count }) { Text("$count Players") }
                            } else {
                                OutlinedButton(onClick = { playerCount.value = count }) { Text("$count Players") }
                            }
                        }
                    }
                    Text("Player names", fontWeight = FontWeight.SemiBold)
                    (0 until playerCount.value).forEach { index ->
                        TextField(
                            value = playerNames[index],
                            onValueChange = { playerNames[index] = it },
                            label = { Text("Player ${index + 1}") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { beginGame() }, modifier = Modifier.fillMaxWidth()) {
                        Text("START GAME")
                    }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("BACK TO HOME")
                    }
                }

                "reveal" -> {
                    val player = players.value[revealIndex.value]
                    Text("SECRET WORD • PLAYER ${revealIndex.value + 1}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Keep your word secret. Only the current player should look.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(player.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(18.dp))
                            if (revealVisible.value) {
                                Text(player.word, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            } else {
                                Text("Pass the phone to ${player.name}.", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Text("Tap when you're ready to reveal your word.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (!revealVisible.value) {
                                revealVisible.value = true
                            } else {
                                revealVisible.value = false
                                if (revealIndex.value < players.value.lastIndex) {
                                    revealIndex.value += 1
                                } else {
                                    page.value = "discussion"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when {
                                !revealVisible.value -> "REVEAL MY WORD"
                                revealIndex.value < players.value.lastIndex -> "HIDE & PASS"
                                else -> "HIDE & START DISCUSSION"
                            }
                        )
                    }
                }

                "discussion" -> {
                    Text("DISCUSSION", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Everyone gives a clue about their NBA player. The imposter must blend in.")
                    Text("Players still in the round:", fontWeight = FontWeight.SemiBold)
                    alive.value.forEach { index -> Text("• ${players.value[index].name}") }
                    Button(onClick = { startVoting(false) }, modifier = Modifier.fillMaxWidth()) {
                        Text("START OPEN VOTING")
                    }
                }

                "vote" -> {
                    val voter = alive.value[voterIndex.value]
                    Text(if (isTieBreak.value) "TIE-BREAKER VOTE" else "OPEN VOTING", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("${players.value[voter].name}, choose who you think is the imposter.")
                    val choices = if (isTieBreak.value) tiedCandidates.value else alive.value
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, fill = false)) {
                        itemsIndexed(choices) { _, target ->
                            OutlinedButton(
                                onClick = {
                                    val updated = votes.value + target
                                    votes.value = updated
                                    if (voterIndex.value < alive.value.lastIndex) {
                                        voterIndex.value += 1
                                    } else {
                                        finishVote()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(players.value[target].name) }
                        }
                    }
                    Text("Votes are public. Players should announce their choice out loud.")
                }

                "tie" -> {
                    Text("IT'S A TIE!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("The tied players:")
                    tiedCandidates.value.forEach { Text("• ${players.value[it].name}") }
                    Text("Discuss again, then vote only between the tied players.")
                    Button(onClick = { startVoting(true) }, modifier = Modifier.fillMaxWidth()) {
                        Text("VOTE AGAIN")
                    }
                }

                "final_guess" -> {
                    Text("THE IMPOSTER WAS CAUGHT!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("The imposter gets one final chance to guess the common NBA player.")
                    TextField(
                        value = finalGuess.value,
                        onValueChange = { finalGuess.value = it },
                        label = { Text("Guess the NBA player") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val commonWord = players.value.firstOrNull { !it.isImposter }?.word.orEmpty()
                            resultText.value = if (finalGuess.value.trim().equals(commonWord, ignoreCase = true)) {
                                "THE IMPOSTER WINS! Correct final guess: $commonWord"
                            } else {
                                "REGULAR PLAYERS WIN! The correct answer was $commonWord."
                            }
                            page.value = "result"
                        },
                        enabled = finalGuess.value.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("SUBMIT FINAL GUESS") }
                    Text("The guess must match the NBA player's name.")
                }

                "result" -> {
                    Text("ROUND COMPLETE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(resultText.value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("The imposter was ${players.value.indexOfFirst { it.isImposter } + 1}.")
                    Button(onClick = { page.value = "setup" }, modifier = Modifier.fillMaxWidth()) {
                        Text("PLAY AGAIN")
                    }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("BACK TO HOME")
                    }
                }
            }
        }
    }
}


@Composable
fun GuessTheImposterScreen(onBack: () -> Unit) {
    val mode = remember { mutableStateOf("menu") }
    when (mode.value) {
        "menu" -> Scaffold { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("GUESS THE IMPOSTER", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text("CHOOSE GAME MODE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Button(onClick = { mode.value = "solo" }, modifier = Modifier.fillMaxWidth()) {
                    Text("SOLO MODE")
                }
                Button(onClick = { mode.value = "cpu" }, modifier = Modifier.fillMaxWidth()) {
                    Text("VS CPU")
                }
                OutlinedButton(onClick = { mode.value = "local" }, modifier = Modifier.fillMaxWidth()) {
                    Text("LOCAL MULTIPLAYER")
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("BACK TO HOME")
                }
            }
        }
        "solo" -> VsCpuImposterScreen(onBack = { mode.value = "menu" }, soloMode = true)
        "cpu" -> VsCpuImposterScreen(onBack = { mode.value = "menu" }, soloMode = false)
        else -> LocalGuessTheImposterScreen(onBack = { mode.value = "menu" })
    }
}
