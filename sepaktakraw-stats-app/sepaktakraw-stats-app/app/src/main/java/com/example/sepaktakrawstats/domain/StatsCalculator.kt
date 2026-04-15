package com.example.sepaktakrawstats.domain

import com.example.sepaktakrawstats.data.PlayerEntity
import com.example.sepaktakrawstats.data.PlayerTechniqueStats
import com.example.sepaktakrawstats.data.TeamSide
import com.example.sepaktakrawstats.data.TeamTechniqueStats
import com.example.sepaktakrawstats.data.TechniqueEventEntity
import com.example.sepaktakrawstats.data.TechniqueResult
import com.example.sepaktakrawstats.data.TechniqueType

object StatsCalculator {
    fun buildPlayerStats(
        players: List<PlayerEntity>,
        events: List<TechniqueEventEntity>
    ): List<PlayerTechniqueStats> {
        return players.map { player ->
            val playerEvents = events.filter { it.playerId == player.id }
            PlayerTechniqueStats(
                player = player,
                totalEvents = playerEvents.size,
                totalPoints = playerEvents.count { it.result == TechniqueResult.POINT },
                totalErrors = playerEvents.count { it.result == TechniqueResult.FAILED || it.result == TechniqueResult.FOUL },
                serveAccuracy = ratio(playerEvents, TechniqueType.SERVE, setOf(TechniqueResult.SUCCESS, TechniqueResult.POINT)),
                smashEfficiency = ratio(playerEvents, TechniqueType.SMASH, setOf(TechniqueResult.POINT)),
                blockSuccessRate = ratio(playerEvents, TechniqueType.BLOCK, setOf(TechniqueResult.SUCCESS, TechniqueResult.POINT)),
                receiveStability = ratio(playerEvents, TechniqueType.RECEIVE, setOf(TechniqueResult.SUCCESS))
            )
        }
    }

    fun buildTeamStats(
        side: TeamSide,
        events: List<TechniqueEventEntity>
    ): TeamTechniqueStats {
        val teamEvents = events.filter { it.teamSide == side }
        return TeamTechniqueStats(
            teamSide = side,
            totalEvents = teamEvents.size,
            totalPoints = teamEvents.count { it.result == TechniqueResult.POINT },
            totalErrors = teamEvents.count { it.result == TechniqueResult.FAILED || it.result == TechniqueResult.FOUL },
            serveAccuracy = ratio(teamEvents, TechniqueType.SERVE, setOf(TechniqueResult.SUCCESS, TechniqueResult.POINT)),
            smashEfficiency = ratio(teamEvents, TechniqueType.SMASH, setOf(TechniqueResult.POINT)),
            blockSuccessRate = ratio(teamEvents, TechniqueType.BLOCK, setOf(TechniqueResult.SUCCESS, TechniqueResult.POINT)),
            receiveStability = ratio(teamEvents, TechniqueType.RECEIVE, setOf(TechniqueResult.SUCCESS))
        )
    }

    private fun ratio(
        events: List<TechniqueEventEntity>,
        technique: TechniqueType,
        success: Set<TechniqueResult>
    ): Double {
        val filtered = events.filter { it.technique == technique }
        if (filtered.isEmpty()) return 0.0
        return filtered.count { it.result in success } * 100.0 / filtered.size
    }
}
