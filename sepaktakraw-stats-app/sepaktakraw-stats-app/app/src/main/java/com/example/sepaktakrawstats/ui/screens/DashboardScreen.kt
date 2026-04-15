package com.example.sepaktakrawstats.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sepaktakrawstats.data.MatchDashboard
import com.example.sepaktakrawstats.data.PlayerTechniqueStats
import com.example.sepaktakrawstats.data.TeamTechniqueStats
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dashboard: MatchDashboard?,
    onBack: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Dashboard Statistik") }) }) { padding ->
        if (dashboard == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                Text("Belum ada data.")
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "${dashboard.match.teamAStatsLabel()} vs ${dashboard.match.teamBStatsLabel()}",
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    TeamStatsCard(title = dashboard.match.teamAName, stats = dashboard.teamAStats, modifier = Modifier.weight(1f))
                    TeamStatsCard(title = dashboard.match.teamBName, stats = dashboard.teamBStats, modifier = Modifier.weight(1f))
                }
            }
            item {
                Text("Statistik Pemain", fontWeight = FontWeight.Bold)
            }
            items(dashboard.playerStats) { playerStats ->
                PlayerStatsCard(playerStats)
            }
            item {
                Text("Gunakan tombol back di sistem untuk kembali.")
            }
        }
    }
}

@Composable
private fun TeamStatsCard(title: String, stats: TeamTechniqueStats, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text("Events: ${stats.totalEvents}")
            Text("Points: ${stats.totalPoints}")
            Text("Errors: ${stats.totalErrors}")
            Text("Serve: ${stats.serveAccuracy.toPercent()}")
            Text("Smash: ${stats.smashEfficiency.toPercent()}")
            Text("Block: ${stats.blockSuccessRate.toPercent()}")
            Text("Receive: ${stats.receiveStability.toPercent()}")
        }
    }
}

@Composable
private fun PlayerStatsCard(stats: PlayerTechniqueStats) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stats.player.name, fontWeight = FontWeight.Bold)
            Text("Total event: ${stats.totalEvents} | Poin: ${stats.totalPoints} | Error: ${stats.totalErrors}")
            Text("Serve accuracy: ${stats.serveAccuracy.toPercent()}")
            Text("Smash efficiency: ${stats.smashEfficiency.toPercent()}")
            Text("Block success: ${stats.blockSuccessRate.toPercent()}")
            Text("Receive stability: ${stats.receiveStability.toPercent()}")
        }
    }
}

private fun Double.toPercent(): String = String.format(Locale.getDefault(), "%.1f%%", this)
private fun com.example.sepaktakrawstats.data.MatchEntity.teamAStatsLabel(): String = teamAName
private fun com.example.sepaktakrawstats.data.MatchEntity.teamBStatsLabel(): String = teamBName
