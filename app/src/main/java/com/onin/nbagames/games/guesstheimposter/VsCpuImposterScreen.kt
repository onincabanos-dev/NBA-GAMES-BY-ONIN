package com.onin.nbagames.games.guesstheimposter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private val cpuNbaWords = listOf(
    "LeBron James", "Stephen Curry", "Kevin Durant", "Kobe Bryant",
    "Michael Jordan", "Shaquille O'Neal", "Luka Doncic", "Jayson Tatum",
    "Giannis Antetokounmpo", "Nikola Jokic", "Allen Iverson", "Tim Duncan",
    "Dwyane Wade", "James Harden", "Kyrie Irving", "Anthony Edwards"
)

private val cpuClues = listOf(
    "A very skilled scorer.",
    "Known for making big plays.",
    "A player with a memorable career.",
    "Known for strong basketball IQ.",
    "A star who can change a game."
)

@Composable
fun VsCpuImposterScreen(onBack: () -> Unit, soloMode: Boolean = false) {
    val page = remember { mutableStateOf("setup") }
    val difficulty = remember { mutableStateOf("Medium") }
    val commonWord = remember { mutableStateOf("") }
    val words = remember { mutableStateOf(emptyList<String>()) }
    val imposterIndex = remember { mutableStateOf(-1) }
    val playerClue = remember { mutableStateOf("") }
    val cpuCluesForRound = remember { mutableStateOf(emptyList<String>()) }
    val finalGuess = remember { mutableStateOf("") }
    val result = remember { mutableStateOf("") }
    val imposterLabel = remember { mutableStateOf("") }

    fun startRound() {
        val common = cpuNbaWords.random()
        val different = cpuNbaWords.filterNot { it == common }.random()
        val impostor = if (soloMode) Random.nextInt(1, 3) else Random.nextInt(3)
        commonWord.value = common
        imposterIndex.value = impostor
        words.value = List(3) { index -> if (index == impostor) different else common }
        cpuCluesForRound.value = List(2) { cpuIndex ->
            val actualIndex = cpuIndex + 1
            if (actualIndex == impostor) {
                listOf("I have watched this player for years.", "A well-known NBA star.", "This player has had some big moments.").random()
            } else {
                listOf("This player is known for their scoring.", "You can recognize this player's style on the court.", "This player has played at a high level for years.").random()
            }
        }
        playerClue.value = ""
        finalGuess.value = ""
        result.value = ""
        imposterLabel.value = when (impostor) {
            0 -> "YOU"
            1 -> "CPU 1"
            else -> "CPU 2"
        }
        page.value = "clues"
    }

    fun resolveVote(playerVote: Int) {
        // Player is index 0; CPUs are indices 1 and 2.
        fun cpuVote(voter: Int): Int {
            val options = (0..2).filter { it != voter }
            if (voter != imposterIndex.value) {
                val accuracy = when (difficulty.value) {
                    "Easy" -> 20
                    "Medium" -> 45
                    "Hard" -> 70
                    else -> 90
                }
                if (Random.nextInt(100) < accuracy) return imposterIndex.value
            }
            return options.filterNot { it == imposterIndex.value }.ifEmpty { options }.random()
        }
        val cpu1Vote = cpuVote(1)
        val cpu2Vote = cpuVote(2)
        val votes = listOf(playerVote, cpu1Vote, cpu2Vote)
        val counts = votes.groupingBy { it }.eachCount()
        val highest = counts.values.maxOrNull() ?: 0
        val leaders = counts.filterValues { it == highest }.keys
        if (leaders.size != 1) {
            result.value = "IT'S A TIE! Nobody was eliminated this round."
            page.value = "result"
            return
        }
        val eliminated = leaders.first()
        if (eliminated == imposterIndex.value) {
            if (imposterIndex.value == 0) {
                page.value = "final_guess"
            } else {
                val cpuGuessedCorrectly = Random.nextInt(100) < 50
                result.value = if (cpuGuessedCorrectly) {
                    "THE IMPOSTER WINS! $imposterLabel guessed ${commonWord.value} correctly."
                } else {
                    "YOU WIN! The CPU imposter was caught and missed the final guess. The answer was ${commonWord.value}."
                }
                page.value = "result"
            }
        } else {
            result.value = "THE IMPOSTER WINS! The group voted out an innocent player."
            page.value = "result"
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("GUESS THE IMPOSTER", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            when (page.value) {
                "setup" -> {
                    Text(if (soloMode) "SOLO MODE" else "VS CPU", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(if (soloMode) "You are a regular player. Find the imposter among two CPU opponents." else "Play against two CPU opponents. Your role is randomized every round.")
                    Text(if (soloMode) "The imposter is always one of the CPUs." else "Sometimes you're a regular player. Sometimes you're the imposter.")
                    Text("CPU DIFFICULTY", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    listOf("Easy", "Medium", "Hard", "Impossible").forEach { level ->
                        if (difficulty.value == level) {
                            Button(onClick = { difficulty.value = level }, modifier = Modifier.fillMaxWidth()) { Text(level.uppercase()) }
                        } else {
                            OutlinedButton(onClick = { difficulty.value = level }, modifier = Modifier.fillMaxWidth()) { Text(level.uppercase()) }
                        }
                    }
                    Text("Selected: ${difficulty.value}")
                    Button(onClick = { startRound() }, modifier = Modifier.fillMaxWidth()) {
                        Text("START GAME")
                    }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("BACK")
                    }
                }
                "clues" -> {
                    Text("DISCUSSION & CLUES", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Your secret NBA player: ${words.value[0]}")
                    Text("CPU 1: ${cpuCluesForRound.value.getOrElse(0) { "" }}")
                    Text("CPU 2: ${cpuCluesForRound.value.getOrElse(1) { "" }}")
                    TextField(
                        value = playerClue.value,
                        onValueChange = { playerClue.value = it },
                        label = { Text("Your clue (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Read the CPU clues, then decide who seems suspicious.")
                    Text("Difficulty: ${difficulty.value}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { page.value = "vote" }, modifier = Modifier.fillMaxWidth()) {
                        Text("CONTINUE TO VOTING")
                    }
                }
                "vote" -> {
                    Text("CAST YOUR VOTE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Who do you think is the imposter?")
                    Button(onClick = { resolveVote(1) }, modifier = Modifier.fillMaxWidth()) { Text("VOTE CPU 1") }
                    Button(onClick = { resolveVote(2) }, modifier = Modifier.fillMaxWidth()) { Text("VOTE CPU 2") }
                    Text("The CPUs will cast their votes too.")
                }
                "final_guess" -> {
                    Text("YOU WERE CAUGHT!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("You're the imposter. Guess the regular players' NBA player to steal the win.")
                    TextField(
                        value = finalGuess.value,
                        onValueChange = { finalGuess.value = it },
                        label = { Text("Final NBA player guess") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            result.value = if (finalGuess.value.trim().equals(commonWord.value, ignoreCase = true)) {
                                "YOU WIN! Correct final guess: ${commonWord.value}."
                            } else {
                                "CPU PLAYERS WIN! The correct answer was ${commonWord.value}."
                            }
                            page.value = "result"
                        },
                        enabled = finalGuess.value.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("SUBMIT FINAL GUESS") }
                }
                "result" -> {
                    Text("ROUND COMPLETE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(result.value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("The imposter was: ${imposterLabel.value}")
                    Button(onClick = { page.value = "setup" }, modifier = Modifier.fillMaxWidth()) { Text("PLAY AGAIN") }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("BACK TO MODES") }
                }
            }
        }
    }
}
