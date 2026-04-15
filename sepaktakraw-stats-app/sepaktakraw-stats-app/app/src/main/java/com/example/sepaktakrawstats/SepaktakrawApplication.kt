package com.example.sepaktakrawstats

import android.app.Application
import androidx.room.Room
import com.example.sepaktakrawstats.data.AppDatabase
import com.example.sepaktakrawstats.data.MatchRepository

class SepaktakrawApplication : Application() {
    lateinit var repository: MatchRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "sepaktakraw_stats.db"
        ).build()
        repository = MatchRepository(database.matchDao())
    }
}
