package com.example.sepaktakrawstats.ui.navigation

sealed class NavRoutes(val route: String) {
    data object Home : NavRoutes("home")
    data object Setup : NavRoutes("setup")
    data object Live : NavRoutes("live/{matchId}") {
        fun create(matchId: Long) = "live/$matchId"
    }
    data object Dashboard : NavRoutes("dashboard/{matchId}") {
        fun create(matchId: Long) = "dashboard/$matchId"
    }
}
