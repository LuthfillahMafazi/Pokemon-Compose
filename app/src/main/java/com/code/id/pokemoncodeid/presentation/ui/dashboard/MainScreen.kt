package com.code.id.pokemoncodeid.presentation.ui.dashboard

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.code.id.pokemoncodeid.navigation.Screen
import com.code.id.pokemoncodeid.presentation.ui.dashboard.detail.DetailRoute
import com.code.id.pokemoncodeid.presentation.ui.dashboard.home.HomeRoute
import com.code.id.pokemoncodeid.presentation.ui.profile.ProfileRoute
import com.code.id.pokemoncodeid.presentation.ui.profile.ProfileScreen

@Composable
fun MainScreen(
    rootNavController: NavHostController
) {

    val innerNavController = rememberNavController()
    val items = listOf(
        Screen.Home,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {

                val currentRoute =
                    innerNavController.currentBackStackEntryAsState()
                        .value?.destination?.route

                items.forEach { screen ->

                    val icon = when (screen) {
                        Screen.Home -> Icons.Default.Home
                        Screen.Profile -> Icons.Default.Person
                        else -> Icons.Default.Home
                    }

                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            innerNavController.navigate(screen.route) {
                                popUpTo(innerNavController.graph.startDestinationId)
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, null) },
                        label = { Text(screen.route) }
                    )
                }
            }
        }
    ) { padding ->

        NavHost(
            navController = innerNavController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {

            composable(Screen.Home.route) {
                HomeRoute(
                    onNavigateToDetail = { url ->
                        innerNavController.navigate(Screen.Detail.create(url))
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileRoute(
                    rootNavController = rootNavController
                )
            }

            composable(
                route = Screen.Detail.route, arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                }
            )) { backStack ->
                val encodedUrl =
                    backStack.arguments?.getString("url") ?: ""

                val decodedUrl = Uri.decode(encodedUrl)

                DetailRoute (
                    url = decodedUrl,
                    onBack = { innerNavController.popBackStack() }
                )
            }
        }
    }
}