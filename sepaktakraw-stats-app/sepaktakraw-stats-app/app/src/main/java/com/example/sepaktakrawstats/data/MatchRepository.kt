package com.example.sepaktakrawstats.data

import com.example.sepaktakrawstats.domain.StatsCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class MatchRepository(private val dao: MatchDao) {
    fun observeMatches(): Flow<List<MatchEntity>> = dao.observeMatches()

    suspend fun createMatch(
        teamAName: String,
        teamBName: String,
        teamAPlayers: List<String>,
        teamBPlayers: List<String>
    ): Long {
        val matchId = dao.insertMatch(
            MatchEntity(teamAName = teamAName, teamBName = teamBName)
        )
        val players = buildList {
            teamAPlayers.filter { it.isNotBlank() }.forEachIndexed { index, name ->
                add(PlayerEntity(matchId = matchId, teamSide = TeamSide.A, name = name.trim(), number = index + 1))
            }
            teamBPlayers.filter { it.isNotBlank() }.forEachIndexed { index, name ->
                add(PlayerEntity(matchId = matchId, teamSide = TeamSide.B, name = name.trim(), number = index + 1))
            }
        }
        dao.insertPlayers(players)
        return matchId
    }

    fun observeMatchBundle(matchId: Long): Flow<MatchWithPlayers> {
        return combine(
            flow { emit(dao.getMatchById(matchId)) }.filterNotNull(),
            dao.observePlayersByMatch(matchId)
        ) { match, players ->
            MatchWithPlayers(match = match, players = players)
        }
    }

    fun observeDashboard(matchId: Long): Flow<MatchDashboard?> {
        return combine(
            flow { emit(dao.getMatchById(matchId)) },
            dao.observePlayersByMatch(matchId),
            dao.observeEventsByMatch(matchId)
        ) { match, players, events ->
            match?.let {
                MatchDashboard(
                    match = it,
                    teamAStats = StatsCalculator.buildTeamStats(TeamSide.A, events),
                    teamBStats = StatsCalculator.buildTeamStats(TeamSide.B, events),
                    playerStats = StatsCalculator.buildPlayerStats(players, events)
                )
            }
        }
    }

    fun observeEvents(matchId: Long): Flow<List<TechniqueEventEntity>> = dao.observeEventsByMatch(matchId)

    suspend fun addEvent(
        matchId: Long,
        playerId: Long,
        teamSide: TeamSide,
        setNumber: Int,
        rallyNumber: Int,
        technique: TechniqueType,
        result: TechniqueResult
    ) {
        dao.insertEvent(
            TechniqueEventEntity(
                matchId = matchId,
                playerId = playerId,
                teamSide = teamSide,
                setNumber = setNumber,
                rallyNumber = rallyNumber,
                technique = technique,
                result = result
            )
        )
    }
}
