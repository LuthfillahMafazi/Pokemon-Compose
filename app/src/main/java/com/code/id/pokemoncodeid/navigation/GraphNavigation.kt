package com.code.id.pokemoncodeid.navigation

sealed class GraphNavigation(val route: String) {
    object Root : GraphNavigation("root")
    object Auth : GraphNavigation("auth")
    object Main : GraphNavigation("main")
}