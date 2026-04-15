package com.example.sepaktakrawstats.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sepaktakrawstats.data.TeamSide
import com.example.sepaktakrawstats.viewmodel.SetupUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupMatchScreen(
    state: SetupUiState,
    onTeamNameChange: (TeamSide, String) -> Unit,
    onPlayerNameChange: (TeamSide, Int, String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Setup Pertandingan") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TeamEditorCard(
                title = "Tim A",
                teamName = state.teamAName,
                players = state.teamAPlayers,
                onTeamNameChange = { onTeamNameChange(TeamSide.A, it) },
                onPlayerNameChange = { index, value -> onPlayerNameChange(TeamSide.A, index, value) }
            )
            TeamEditorCard(
                title = "Tim B",
                teamName = state.teamBName,
                players = state.teamBPlayers,
                onTeamNameChange = { onTeamNameChange(TeamSide.B, it) },
                onPlayerNameChange = { index, value -> onPlayerNameChange(TeamSide.B, index, value) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Kembali") }
                Button(onClick = onSave, modifier = Modifier.weight(1f)) { Text("Mulai") }
            }
        }
    }
}

@Composable
private fun TeamEditorCard(
    title: String,
    teamName: String,
    players: List<String>,
    onTeamNameChange: (String) -> Unit,
    onPlayerNameChange: (Int, String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title)
            OutlinedTextField(
                value = teamName,
                onValueChange = onTeamNameChange,
                label = { Text("Nama tim") },
                modifier = Modifier.fillMaxWidth()
            )
            players.forEachIndexed { index, name ->
                OutlinedTextField(
                    value = name,
                    onValueChange = { onPlayerNameChange(index, it) },
                    label = { Text("Pemain ${index + 1}") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
