package com.onin.nbagames.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.onin.nbagames.data.GameCatalog
import com.onin.nbagames.ui.components.GameCard
import com.onin.nbagames.ui.theme.ElectricBlue

@Composable
fun HomeScreen(onGameClick: (String) -> Unit) {
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(Modifier.padding(vertical = 12.dp)) {
                    Text("NBA GAMES", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                    Text("BY ONIN", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = ElectricBlue)
                }
            }
            items(GameCatalog.games, key = { it.route }) { game ->
                GameCard(game.title) { onGameClick(game.route) }
            }
        }
    }
}
