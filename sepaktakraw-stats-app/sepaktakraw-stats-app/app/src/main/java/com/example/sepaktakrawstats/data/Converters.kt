package com.example.sepaktakrawstats.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromTeamSide(value: TeamSide): String = value.name

    @TypeConverter
    fun toTeamSide(value: String): TeamSide = TeamSide.valueOf(value)

    @TypeConverter
    fun fromTechniqueType(value: TechniqueType): String = value.name

    @TypeConverter
    fun toTechniqueType(value: String): TechniqueType = TechniqueType.valueOf(value)

    @TypeConverter
    fun fromTechniqueResult(value: TechniqueResult): String = value.name

    @TypeConverter
    fun toTechniqueResult(value: String): TechniqueResult = TechniqueResult.valueOf(value)
}
