package com.example.sepaktakrawstats

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sepaktakrawstats.ui.navigation.NavRoutes
import com.example.sepaktakrawstats.ui.screens.DashboardScreen
import com.example.sepaktakrawstats.ui.screens.HomeScreen
import com.example.sepaktakrawstats.ui.screens.LiveInputScreen
import com.example.sepaktakrawstats.ui.screens.SetupMatchScreen
import com.example.sepaktakrawstats.ui.theme.SepaktakrawStatsTheme
import com.example.sepaktakrawstats.viewmodel.MainViewModel
import com.example.sepaktakrawstats.viewmodel.MainViewModelFactory
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory((application as SepaktakrawApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SepaktakrawStatsTheme {
                val navController = rememberNavController()
                val matches by viewModel.matches.collectAsStateWithLifecycle()
                val setupState by viewModel.setupState.collectAsStateWithLifecycle()
                val liveInputState by viewModel.liveInputState.collectAsStateWithLifecycle()

                val coroutineScope = rememberCoroutineScope()

                NavHost(navController = navController, startDestination = NavRoutes.Home.route) {
                    composable(NavRoutes.Home.route) {
                        HomeScreen(
                            matches = matches,
                            onCreateMatch = { navController.navigate(NavRoutes.Setup.route) },
                            onOpenMatch = { navController.navigate(NavRoutes.Live.create(it)) }
                        )
                    }
                    composable(NavRoutes.Setup.route) {
                        SetupMatchScreen(
                            state = setupState,
                            onTeamNameChange = viewModel::updateTeamName,
                            onPlayerNameChange = viewModel::updatePlayerName,
                            onSave = {
                                coroutineScope.launch {
                                    val matchId = viewModel.createMatch()
                                    navController.navigate(NavRoutes.Live.create(matchId)) {
                                        popUpTo(NavRoutes.Home.route)
                                    }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = NavRoutes.Live.route,
                        arguments = listOf(navArgument("matchId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val matchId = backStackEntry.arguments?.getLong("matchId") ?: return@composable
                        val bundle by viewModel.matchBundle(matchId).collectAsState()
                        val events by viewModel.events(matchId).collectAsState()
                        LiveInputScreen(
                            bundle = bundle,
                            uiState = liveInputState,
                            events = events,
                            onTeamSelected = viewModel::updateLiveTeam,
                            onPlayerSelected = viewModel::updateLivePlayer,
                            onSetChanged = viewModel::updateSetNumber,
                            onRallyChanged = viewModel::updateRallyNumber,
                            onTechniqueSelected = viewModel::updateTechnique,
                            onResultSelected = viewModel::updateResult,
                            onSubmit = { players -> viewModel.submitEvent(matchId, players) },
                            onViewDashboard = { navController.navigate(NavRoutes.Dashboard.create(matchId)) },
                            onBack = { navController.navigate(NavRoutes.Home.route) }
                        )
                    }
                    composable(
                        route = NavRoutes.Dashboard.route,
                        arguments = listOf(navArgument("matchId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val matchId = backStackEntry.arguments?.getLong("matchId") ?: return@composable
                        val dashboard by viewModel.dashboard(matchId).collectAsState()
                        DashboardScreen(
                            dashboard = dashboard,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
