package com.grimoire.dnd.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.grimoire.dnd.ui.bestiary.BestiaryRoute
import com.grimoire.dnd.ui.detail.DetailRoute
import com.grimoire.dnd.ui.home.HomeRoute
import com.grimoire.dnd.ui.settings.SettingsRoute

@Composable
fun GrimoireNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = GrimoireDestination.Home.route) {
        composable(GrimoireDestination.Home.route) {
            HomeRoute(
                onOpenCreature = { id -> navController.navigate(GrimoireDestination.Detail.route(id)) },
                onOpenBestiary = { navController.navigate(GrimoireDestination.Bestiary.route) },
                onOpenSettings = { navController.navigate(GrimoireDestination.Settings.route) }
            )
        }
        composable(GrimoireDestination.Bestiary.route) {
            BestiaryRoute(
                onOpenCreature = { id -> navController.navigate(GrimoireDestination.Detail.route(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = GrimoireDestination.Detail.route,
            arguments = listOf(navArgument(GrimoireDestination.Detail.ARG_CREATURE_ID) { type = NavType.StringType })
        ) {
            DetailRoute(onBack = { navController.popBackStack() })
        }
        composable(GrimoireDestination.Settings.route) {
            SettingsRoute(onBack = { navController.popBackStack() })
        }
    }
}
