package com.grimoire.dnd.ui.navigation

sealed class GrimoireDestination(val route: String) {
    data object Home : GrimoireDestination("home")
    data object Bestiary : GrimoireDestination("bestiary")
    data object Settings : GrimoireDestination("settings")
    data object Detail : GrimoireDestination("detail/{creatureId}") {
        const val ARG_CREATURE_ID = "creatureId"
        fun route(creatureId: String) = "detail/$creatureId"
    }
}
