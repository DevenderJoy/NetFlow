package com.netflow.bandwidth.ui

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.netflow.bandwidth.ui.screens.*
import com.netflow.bandwidth.viewmodel.AppViewModel

sealed class Screen(val route: String) {
    object Splash      : Screen("splash")
    object Onboarding  : Screen("onboarding")
    object Login       : Screen("login")
    object Home        : Screen("home")
}

@Composable
fun NavGraph(vm: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by vm.uiState.collectAsState()

    if (state.isLoading) {
        SplashScreen()
        return
    }

    val startDest = when {
        !state.isOnboardingDone -> Screen.Onboarding.route
        !state.isLoggedIn       -> Screen.Login.route
        else                    -> Screen.Home.route
    }

    NavHost(navController = navController, startDestination = startDest) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(vm = vm) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            }
        }
        composable(Screen.Login.route) {
            LoginScreen(vm = vm) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        }
        composable(Screen.Home.route) {
            HomeScreen(vm = vm, onLogout = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            })
        }
    }
}
