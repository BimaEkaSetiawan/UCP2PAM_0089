package com.example.ucp2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.ui.screens.DetailKatalogScreen
import com.example.ucp2.ui.screens.FormKatalogScreen
import com.example.ucp2.ui.screens.HomeScreen
import com.example.ucp2.ui.screens.LoginScreen
import com.example.ucp2.ui.screens.RegisterScreen
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.KatalogViewModel

@Composable
fun TernakNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    katalogViewModel: KatalogViewModel = viewModel()
) {
    val startDestination = if (authViewModel.isUserLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                katalogViewModel = katalogViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.Detail.createRoute(id))
                },
                onNavigateToCreate = {
                    navController.navigate(Screen.Form.createRoute())
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("katalogId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val katalogId = backStackEntry.arguments?.getInt("katalogId") ?: 0
            DetailKatalogScreen(
                katalogId = katalogId,
                katalogViewModel = katalogViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.Form.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("katalogId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("katalogId") ?: -1
            val katalogId = if (rawId > 0) rawId else null
            FormKatalogScreen(
                katalogId = katalogId,
                katalogViewModel = katalogViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
