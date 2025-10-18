package com.example.gvnrcup.ui.admin

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.ui.admin.dashboard.AdminDashboardScreen
import com.example.gvnrcup.ui.admin.players.RegisterPlayerScreen
import com.example.gvnrcup.ui.admin.players.ViewPlayersScreen
import com.example.gvnrcup.ui.admin.players.PlayerDetailsScreen
import com.example.gvnrcup.ui.admin.teams.RegisterTeamScreen
import com.example.gvnrcup.ui.admin.teams.ViewTeamsScreen
import com.example.gvnrcup.ui.admin.operations.TransferPlayerScreen
import com.example.gvnrcup.ui.admin.operations.UpdateScoresScreen
import com.example.gvnrcup.ui.admin.operations.GeneratePoolsScreen
import com.example.gvnrcup.ui.admin.fixtures.FixturesScreen
import com.example.gvnrcup.ui.admin.standings.StandingsScreen
import com.example.gvnrcup.ui.admin.pools.PoolsScreen
import com.example.gvnrcup.ui.admin.teams.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AdminNavHost(navController: NavHostController, api: ApiService) {
    NavHost(navController, startDestination = "dashboard") {

        // Dashboard
        composable("dashboard") {
            AdminDashboardScreen(navController)
        }

        // Players
        composable("register_player") {
            RegisterPlayerScreen(api, navController)
        }
        composable("view_players") {
            ViewPlayersScreen(api) { player ->
                navController.navigate("playerDetails/${player.id}")
            }
        }
        composable("playerDetails/{playerId}") { backStackEntry ->
            val playerId = backStackEntry.arguments?.getString("playerId") ?: ""
            PlayerDetailsScreen(
                api = api,
                navController = navController,
                playerIdParam = playerId
            )
        }

        // Teams
        composable("register_team") {
            RegisterTeamScreen(api, navController)
        }
        composable("view_teams") {
            ViewTeamsScreen(api, navController)
        }

        composable("teamDetails/{teamId}/{teamName}") { backStackEntry ->
            val teamId = backStackEntry.arguments?.getString("teamId")?.toIntOrNull() ?: 0
            val teamName = backStackEntry.arguments?.getString("teamName") ?: ""
            TeamDetailScreen(
                api = api,
                navController = navController,
                teamId = teamId,
                teamName = teamName
            )
        }

        // Operations
        composable("transfer_player") {
            TransferPlayerScreen(api, navController)
        }
        composable("update_scores") {
            UpdateScoresScreen(api, navController)
        }
        composable("generate_pools") {
            GeneratePoolsScreen(api, navController)
        }

        // --- Fixtures / Standings / Pools ---
        composable("view_fixtures") {
            FixturesScreen(api)
        }
        composable("view_standings") {
            StandingsScreen(api)
        }
        composable("view_pools") {
            PoolsScreen(api)
        }
    }
}
