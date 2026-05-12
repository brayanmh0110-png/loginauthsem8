package com.example.loginauth.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.loginauth.screen.HomeScreen
import com.example.loginauth.screen.LoginScreen
import com.example.loginauth.screen.RegisterScreen
import com.example.loginauth.viewmodel.AuthViewModel
import com.example.loginauth.viewmodel.SessionState

@Composable
fun AppNavigation(viewModel: AuthViewModel) {
    val navController = rememberNavController()
    val sessionState by viewModel.sessionState.collectAsState()

    // Mientras carga la sesión, podemos mostrar una pantalla en blanco o de carga
    if (sessionState is SessionState.Loading) {
        // Podrías poner un CircularProgressIndicator aquí
        return
    }

    val startDest = if (sessionState is SessionState.Authenticated) "home" else "login"

    NavHost(navController = navController, startDestination = startDest) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = viewModel,
                onNavigateToLogin = {
                    navController.navigate("login")
                }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
