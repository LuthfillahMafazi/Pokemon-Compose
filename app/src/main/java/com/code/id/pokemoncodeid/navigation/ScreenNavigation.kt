package com.code.id.pokemoncodeid.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")

    object Home : Screen("home")
    object Profile : Screen("profile")

    object Detail : Screen("detail/{url}") {

        fun create(url: String): String {
            return "detail/${Uri.encode(url)}"
        }
    }
}