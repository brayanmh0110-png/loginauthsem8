package com.example.loginauth.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.loginauth.viewmodel.AuthViewModel
import com.example.loginauth.viewmodel.SessionState

@Composable
fun HomeScreen(viewModel: AuthViewModel, onLogout: () -> Unit) {
    val sessionState by viewModel.sessionState.collectAsState()

    // Si la sesión es null (Unauthenticated), navegar a Login
    LaunchedEffect(sessionState) {
        if (sessionState is SessionState.Unauthenticated) {
            onLogout()
        }
    }

    val userEmail = (sessionState as? SessionState.Authenticated)?.email ?: ""

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Hola, $userEmail", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { viewModel.logout() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}
