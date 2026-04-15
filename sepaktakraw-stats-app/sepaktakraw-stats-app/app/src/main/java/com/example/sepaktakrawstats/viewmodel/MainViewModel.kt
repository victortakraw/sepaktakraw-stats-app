package com.example.sepaktakrawstats.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sepaktakrawstats.data.MatchDashboard
import com.example.sepaktakrawstats.data.MatchEntity
import com.example.sepaktakrawstats.data.MatchRepository
import com.example.sepaktakrawstats.data.MatchWithPlayers
import com.example.sepaktakrawstats.data.PlayerEntity
import com.example.sepaktakrawstats.data.TeamSide
import com.example.sepaktakrawstats.data.TechniqueEventEntity
import com.example.sepaktakrawstats.data.TechniqueResult
import com.example.sepaktakrawstats.data.TechniqueType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetupUiState(
    val teamAName: String = "Tim A",
    val teamBName: String = "Tim B",
    val teamAPlayers: List<String> = List(3) { "" },
    val teamBPlayers: List<String> = List(3) { "" }
)

data class LiveInputUiState(
    val selectedTeamSide: TeamSide = TeamSide.A,
    val selectedPlayerId: Long? = null,
    val setNumber: Int = 1,
    val rallyNumber: Int = 1,
    val selectedTechnique: TechniqueType = TechniqueType.SERVE,
    val selectedResult: TechniqueResult = TechniqueResult.SUCCESS
)

class MainViewModel(private val repository: MatchRepository) : ViewModel() {
    val matches: StateFlow<List<MatchEntity>> = repository.observeMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _setupState = MutableStateFlow(SetupUiState())
    val setupState: StateFlow<SetupUiState> = _setupState

    private val _liveInputState = MutableStateFlow(LiveInputUiState())
    val liveInputState: StateFlow<LiveInputUiState> = _liveInputState

    fun updateTeamName(side: TeamSide, value: String) {
        _setupState.update {
            when (side) {
                TeamSide.A -> it.copy(teamAName = value)
                TeamSide.B -> it.copy(teamBName = value)
            }
        }
    }

    fun updatePlayerName(side: TeamSide, index: Int, value: String) {
        _setupState.update { state ->
            when (side) {
                TeamSide.A -> state.copy(teamAPlayers = state.teamAPlayers.toMutableList().also { it[index] = value })
                TeamSide.B -> state.copy(teamBPlayers = state.teamBPlayers.toMutableList().also { it[index] = value })
            }
        }
    }

    suspend fun createMatch(): Long {
        val state = setupState.value
        return repository.createMatch(
            teamAName = state.teamAName,
            teamBName = state.teamBName,
            teamAPlayers = state.teamAPlayers,
            teamBPlayers = state.teamBPlayers
        )
    }

    fun updateLiveTeam(side: TeamSide) {
        _liveInputState.update { it.copy(selectedTeamSide = side, selectedPlayerId = null) }
    }

    fun updateLivePlayer(playerId: Long?) {
        _liveInputState.update { it.copy(selectedPlayerId = playerId) }
    }

    fun updateSetNumber(setNumber: Int) {
        _liveInputState.update { it.copy(setNumber = setNumber) }
    }

    fun updateRallyNumber(rallyNumber: Int) {
        _liveInputState.update { it.copy(rallyNumber = rallyNumber) }
    }

    fun updateTechnique(techniqueType: TechniqueType) {
        _liveInputState.update { it.copy(selectedTechnique = techniqueType) }
    }

    fun updateResult(result: TechniqueResult) {
        _liveInputState.update { it.copy(selectedResult = result) }
    }

    fun submitEvent(matchId: Long, players: List<PlayerEntity>) {
        val state = liveInputState.value
        val player = players.firstOrNull { it.id == state.selectedPlayerId } ?: return
        viewModelScope.launch {
            repository.addEvent(
                matchId = matchId,
                playerId = player.id,
                teamSide = player.teamSide,
                setNumber = state.setNumber,
                rallyNumber = state.rallyNumber,
                technique = state.selectedTechnique,
                result = state.selectedResult
            )
            _liveInputState.update { it.copy(rallyNumber = it.rallyNumber + 1) }
        }
    }

    fun matchBundle(matchId: Long): StateFlow<MatchWithPlayers?> = repository.observeMatchBundle(matchId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun dashboard(matchId: Long): StateFlow<MatchDashboard?> = repository.observeDashboard(matchId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun events(matchId: Long): StateFlow<List<TechniqueEventEntity>> = repository.observeEvents(matchId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

class MainViewModelFactory(private val repository: MatchRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
