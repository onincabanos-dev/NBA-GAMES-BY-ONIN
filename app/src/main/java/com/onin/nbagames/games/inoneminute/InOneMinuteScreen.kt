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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Locale

private val teamPlayers = mapOf(
    "Atlanta Hawks" to listOf("Trae Young", "Dominique Wilkins", "Bob Pettit", "Dikembe Mutombo", "Joe Johnson", "Paul Millsap", "Al Horford", "Lou Hudson"),
    "Boston Celtics" to listOf("Jayson Tatum", "Jaylen Brown", "Kyrie Irving", "Larry Bird", "Paul Pierce", "Kevin Garnett", "Bill Russell", "Ray Allen", "Robert Parish", "Rajon Rondo"),
    "Brooklyn Nets" to listOf("Jason Kidd", "Vince Carter", "Kevin Durant", "Kyrie Irving", "James Harden", "Julius Erving", "Drazen Petrovic", "Brook Lopez"),
    "Charlotte Hornets" to listOf("Kemba Walker", "Alonzo Mourning", "Larry Johnson", "Baron Davis", "Glen Rice", "Gerald Wallace", "Dell Curry"),
    "Chicago Bulls" to listOf("Michael Jordan", "Scottie Pippen", "Derrick Rose", "Joakim Noah", "Dennis Rodman", "Toni Kukoc", "Jimmy Butler", "Luol Deng"),
    "Cleveland Cavaliers" to listOf("LeBron James", "Kyrie Irving", "Kevin Love", "Mark Price", "Brad Daugherty", "Zydrunas Ilgauskas", "Donovan Mitchell"),
    "Dallas Mavericks" to listOf("Dirk Nowitzki", "Luka Doncic", "Steve Nash", "Jason Kidd", "Michael Finley", "Jason Terry", "Tyson Chandler"),
    "Denver Nuggets" to listOf("Nikola Jokic", "Carmelo Anthony", "Alex English", "David Thompson", "Chauncey Billups", "Jamal Murray", "Dikembe Mutombo"),
    "Detroit Pistons" to listOf("Isiah Thomas", "Joe Dumars", "Ben Wallace", "Chauncey Billups", "Grant Hill", "Dennis Rodman", "Richard Hamilton"),
    "Golden State Warriors" to listOf("Stephen Curry", "Klay Thompson", "Draymond Green", "Kevin Durant", "Wilt Chamberlain", "Rick Barry", "Chris Mullin", "Tim Hardaway"),
    "Houston Rockets" to listOf("Hakeem Olajuwon", "James Harden", "Yao Ming", "Tracy McGrady", "Clyde Drexler", "Moses Malone", "Chris Paul", "Ralph Sampson"),
    "Indiana Pacers" to listOf("Reggie Miller", "Paul George", "Rik Smits", "Jermaine O'Neal", "Danny Granger", "Victor Oladipo", "Tyrese Haliburton"),
    "Los Angeles Clippers" to listOf("Chris Paul", "Blake Griffin", "DeAndre Jordan", "Kawhi Leonard", "Paul George", "Elton Brand", "Bob McAdoo"),
    "Los Angeles Lakers" to listOf("Kobe Bryant", "Magic Johnson", "LeBron James", "Shaquille O'Neal", "Kareem Abdul-Jabbar", "Jerry West", "James Worthy", "Anthony Davis"),
    "Memphis Grizzlies" to listOf("Ja Morant", "Marc Gasol", "Pau Gasol", "Zach Randolph", "Tony Allen", "Mike Conley", "Rudy Gay", "Shane Battier"),
    "Miami Heat" to listOf("Dwyane Wade", "LeBron James", "Chris Bosh", "Alonzo Mourning", "Shaquille O'Neal", "Jimmy Butler", "Udonis Haslem", "Tim Hardaway"),
    "Milwaukee Bucks" to listOf("Giannis Antetokounmpo", "Kareem Abdul-Jabbar", "Oscar Robertson", "Ray Allen", "Sidney Moncrief", "Khris Middleton", "Jrue Holiday"),
    "Minnesota Timberwolves" to listOf("Kevin Garnett", "Karl-Anthony Towns", "Anthony Edwards", "Kevin Love", "Andrew Wiggins", "Sam Cassell", "Ricky Rubio"),
    "New Orleans Pelicans" to listOf("Chris Paul", "Anthony Davis", "Zion Williamson", "Brandon Ingram", "David West", "Jrue Holiday", "Tyson Chandler"),
    "New York Knicks" to listOf("Patrick Ewing", "Carmelo Anthony", "Walt Frazier", "Willis Reed", "Bernard King", "John Starks", "Amare Stoudemire"),
    "Oklahoma City Thunder" to listOf("Kevin Durant", "Russell Westbrook", "James Harden", "Shai Gilgeous-Alexander", "Gary Payton", "Ray Allen", "Serge Ibaka"),
    "Orlando Magic" to listOf("Shaquille O'Neal", "Dwight Howard", "Penny Hardaway", "Tracy McGrady", "Jameer Nelson", "Nikola Vucevic", "Franz Wagner"),
    "Philadelphia 76ers" to listOf("Allen Iverson", "Joel Embiid", "Julius Erving", "Charles Barkley", "Moses Malone", "Dikembe Mutombo", "Andre Iguodala"),
    "Phoenix Suns" to listOf("Steve Nash", "Charles Barkley", "Devin Booker", "Kevin Johnson", "Amare Stoudemire", "Shawn Marion", "Chris Paul"),
    "Portland Trail Blazers" to listOf("Damian Lillard", "Clyde Drexler", "Brandon Roy", "LaMarcus Aldridge", "Bill Walton", "Rasheed Wallace", "Terry Porter"),
    "Sacramento Kings" to listOf("Chris Webber", "Mitch Richmond", "Peja Stojakovic", "Vlade Divac", "De'Aaron Fox", "DeMarcus Cousins", "Oscar Robertson"),
    "San Antonio Spurs" to listOf("Tim Duncan", "Tony Parker", "Manu Ginobili", "David Robinson", "Kawhi Leonard", "George Gervin", "Victor Wembanyama"),
    "Toronto Raptors" to listOf("Vince Carter", "Kyle Lowry", "DeMar DeRozan", "Kawhi Leonard", "Chris Bosh", "Pascal Siakam", "Fred VanVleet"),
    "Utah Jazz" to listOf("Karl Malone", "John Stockton", "Donovan Mitchell", "Rudy Gobert", "Pete Maravich", "Deron Williams", "Adrian Dantley"),
    "Washington Wizards" to listOf("Wes Unseld", "John Wall", "Gilbert Arenas", "Bradley Beal", "Elvin Hayes", "Caron Butler", "Chris Webber")
)

@Composable
fun InOneMinuteScreen(onBack: () -> Unit) {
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
        val normalized = raw.lowercase(Locale.ROOT).replace(Regex("[^a-z]"), "")
        val valid = teamPlayers[team.value].orEmpty().any { full ->
            val parts = full.lowercase(Locale.ROOT).split(" ")
            parts.any { it.replace(Regex("[^a-z]"), "") == normalized } ||
                full.lowercase(Locale.ROOT).replace(Regex("[^a-z]"), "") == normalized
        }
        val alreadyUsed = answers.any { it.equals(raw, ignoreCase = true) ||
            it.lowercase(Locale.ROOT).replace(Regex("[^a-z]"), "") == normalized }
        feedback.value = when {
            alreadyUsed -> "Already named!"
            !valid -> "Not in this team's player list."
            else -> {
                val fullName = teamPlayers[team.value].orEmpty().first { full ->
                    full.lowercase(Locale.ROOT).split(" ").any { it.replace(Regex("[^a-z]"), "") == normalized } ||
                        full.lowercase(Locale.ROOT).replace(Regex("[^a-z]"), "") == normalized
                }
                answers.add(fullName)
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
                    Button(onClick = { mode.value = "solo"; startTurn() }, modifier = Modifier.fillMaxWidth()) { Text("SOLO MODE") }
                    Button(onClick = { mode.value = "cpu"; startTurn() }, modifier = Modifier.fillMaxWidth()) { Text("VS CPU") }
                    OutlinedButton(onClick = { mode.value = "local"; page.value = "setup" }, modifier = Modifier.fillMaxWidth()) { Text("LOCAL MULTIPLAYER") }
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
                    Button(onClick = { scores.clear(); repeat(playerCount.value) { scores.add(0) }; startTurn(0) }, modifier = Modifier.fillMaxWidth()) { Text("START MATCH") }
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
