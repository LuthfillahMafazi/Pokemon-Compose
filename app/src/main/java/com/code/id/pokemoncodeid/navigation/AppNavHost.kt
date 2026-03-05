package com.code.id.pokemoncodeid.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import com.code.id.pokemoncodeid.presentation.ui.auth.register.RegisterRoute
import com.code.id.pokemoncodeid.presentation.ui.auth.login.LoginRoute
import com.code.id.pokemoncodeid.presentation.ui.dashboard.MainScreen
import com.code.id.pokemoncodeid.presentation.viewmodel.AuthViewModel

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel = hiltViewModel()
) {

    val navController = rememberNavController()
    val isLoggedIn by authViewModel.isLogin.collectAsState()

    NavHost(
        navController = navController,
        startDestination = GraphNavigation.Root.route
    ) {
        navigation(
            route = GraphNavigation.Root.route,
            startDestination = if (isLoggedIn)
                GraphNavigation.Main.route
            else
                GraphNavigation.Auth.route
        ) {

            navigation(
                route = GraphNavigation.Auth.route,
                startDestination = Screen.Login.route
            ) {

                composable(Screen.Login.route) {
                    LoginRoute(
                        onLoginSuccess = {
                            navController.navigate(GraphNavigation.Main.route) {
                                popUpTo(GraphNavigation.Auth.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        }
                    )
                }

                composable(Screen.Register.route) {
                    RegisterRoute(
                        onRegisterSuccess = {
                            navController.popBackStack()
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            navigation(
                route = GraphNavigation.Main.route,
                startDestination = "main_tabs"
            ) {
                composable("main_tabs") {
                    MainScreen(
                        rootNavController = navController
                    )
                }
            }
        }
    }
}