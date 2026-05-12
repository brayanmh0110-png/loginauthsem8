package com.example.loginauth.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.loginauth.viewmodel.AuthViewModel
import com.example.loginauth.viewmodel.SessionState

@Composable
fun LoginScreen(viewModel: AuthViewModel, onNavigateToHome: () -> Unit, onNavigateToRegister: () -> Unit) {
    var emailState by remember { mutableStateOf("") }
    var passState by remember { mutableStateOf("") }
    val message by viewModel.message.collectAsState()
    val sessionState by viewModel.sessionState.collectAsState()
    val context = LocalContext.current

    // Observar sesión para navegar a Home
    LaunchedEffect(sessionState) {
        if (sessionState is SessionState.Authenticated) {
            onNavigateToHome()
        }
    }

    LaunchedEffect(message) {
        if (message.isNotEmpty()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Iniciar Sesión", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        TextField(
            value = emailState,
            onValueChange = { emailState = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        TextField(
            value = passState,
            onValueChange = { passState = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { viewModel.login(emailState, passState) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Iniciar sesión")
        }
        
        TextButton(onClick = onNavigateToRegister) {
            Text("Registrarse")
        }
    }
}
