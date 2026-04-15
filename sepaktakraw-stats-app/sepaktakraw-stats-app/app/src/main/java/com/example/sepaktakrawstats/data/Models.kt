package com.example.sepaktakrawstats.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teamAName: String,
    val teamBName: String,
    val matchDate: Long = System.currentTimeMillis(),
    val currentSet: Int = 1
)

@Entity(
    tableName = "players",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val teamSide: TeamSide,
    val name: String,
    val number: Int
)

@Entity(
    tableName = "technique_events",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId"), Index("playerId")]
)
data class TechniqueEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val playerId: Long,
    val teamSide: TeamSide,
    val setNumber: Int,
    val rallyNumber: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val technique: TechniqueType,
    val result: TechniqueResult
)

enum class TeamSide { A, B }

enum class TechniqueType(val label: String) {
    SERVE("Serve"),
    RECEIVE("Receive"),
    SET("Set"),
    SMASH("Smash"),
    BLOCK("Block"),
    ERROR("Error")
}

enum class TechniqueResult(val label: String) {
    SUCCESS("Berhasil"),
    FAILED("Gagal"),
    POINT("Poin"),
    FOUL("Pelanggaran")
}

data class MatchWithPlayers(
    val match: MatchEntity,
    val players: List<PlayerEntity>
)

data class PlayerTechniqueStats(
    val player: PlayerEntity,
    val totalEvents: Int,
    val totalPoints: Int,
    val totalErrors: Int,
    val serveAccuracy: Double,
    val smashEfficiency: Double,
    val blockSuccessRate: Double,
    val receiveStability: Double
)

data class TeamTechniqueStats(
    val teamSide: TeamSide,
    val totalEvents: Int,
    val totalPoints: Int,
    val totalErrors: Int,
    val serveAccuracy: Double,
    val smashEfficiency: Double,
    val blockSuccessRate: Double,
    val receiveStability: Double
)

data class MatchDashboard(
    val match: MatchEntity,
    val teamAStats: TeamTechniqueStats,
    val teamBStats: TeamTechniqueStats,
    val playerStats: List<PlayerTechniqueStats>
)
