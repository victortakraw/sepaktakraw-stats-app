package com.example.sepaktakrawstats.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sepaktakrawstats.data.MatchWithPlayers
import com.example.sepaktakrawstats.data.PlayerEntity
import com.example.sepaktakrawstats.data.TeamSide
import com.example.sepaktakrawstats.data.TechniqueEventEntity
import com.example.sepaktakrawstats.data.TechniqueResult
import com.example.sepaktakrawstats.data.TechniqueType
import com.example.sepaktakrawstats.viewmodel.LiveInputUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LiveInputScreen(
    bundle: MatchWithPlayers?,
    uiState: LiveInputUiState,
    events: List<TechniqueEventEntity>,
    onTeamSelected: (TeamSide) -> Unit,
    onPlayerSelected: (Long?) -> Unit,
    onSetChanged: (Int) -> Unit,
    onRallyChanged: (Int) -> Unit,
    onTechniqueSelected: (TechniqueType) -> Unit,
    onResultSelected: (TechniqueResult) -> Unit,
    onSubmit: (List<PlayerEntity>) -> Unit,
    onViewDashboard: () -> Unit,
    onBack: () -> Unit
) {
    val players = bundle?.players.orEmpty()
    val filteredPlayers = players.filter { it.teamSide == uiState.selectedTeamSide }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bundle?.match?.let { "${it.teamAName} vs ${it.teamBName}" } ?: "Live Input") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Input Event Teknik")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = uiState.selectedTeamSide == TeamSide.A,
                            onClick = { onTeamSelected(TeamSide.A) },
                            label = { Text(bundle?.match?.teamAName ?: "Tim A") }
                        )
                        FilterChip(
                            selected = uiState.selectedTeamSide == TeamSide.B,
                            onClick = { onTeamSelected(TeamSide.B) },
                            label = { Text(bundle?.match?.teamBName ?: "Tim B") }
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredPlayers.forEach { player ->
                            FilterChip(
                                selected = uiState.selectedPlayerId == player.id,
                                onClick = { onPlayerSelected(player.id) },
                                label = { Text(player.name.ifBlank { "Pemain ${player.number}" }) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.setNumber.toString(),
                            onValueChange = { onSetChanged(it.toIntOrNull() ?: 1) },
                            label = { Text("Set") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = uiState.rallyNumber.toString(),
                            onValueChange = { onRallyChanged(it.toIntOrNull() ?: 1) },
                            label = { Text("Rally") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Teknik")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TechniqueType.entries.forEach { technique ->
                            FilterChip(
                                selected = uiState.selectedTechnique == technique,
                                onClick = { onTechniqueSelected(technique) },
                                label = { Text(technique.label) }
                            )
                        }
                    }
                    Text("Hasil")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TechniqueResult.entries.forEach { result ->
                            AssistChip(
                                onClick = { onResultSelected(result) },
                                label = { Text(result.label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Home") }
                        Button(onClick = { onSubmit(players) }, modifier = Modifier.weight(1f)) { Text("Simpan Event") }
                        Button(onClick = onViewDashboard, modifier = Modifier.weight(1f)) { Text("Dashboard") }
                    }
                }
            }
            Text("Event Terakhir")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(events.take(10)) { event ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val playerName = players.firstOrNull { it.id == event.playerId }?.name ?: "Pemain"
                            Text("$playerName • ${event.technique.label} • ${event.result.label}")
                            Text("Set ${event.setNumber} • Rally ${event.rallyNumber}")
                        }
                    }
                }
            }
        }
    }
}
