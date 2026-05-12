package com.example.loginauth.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Extensión para DataStore
private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

sealed class SessionState {
    object Loading : SessionState()
    data class Authenticated(val email: String) : SessionState()
    object Unauthenticated : SessionState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val sessionEmailKey = stringPreferencesKey("session_email")

    // Estado para mensajes de la UI
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    // Estado de la sesión actual (Persistido en DataStore)
    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    val sessionState: StateFlow<SessionState> = _sessionState

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            getApplication<Application>().dataStore.data.map { prefs ->
                prefs[sessionEmailKey]
            }.collect { email ->
                _sessionState.value = if (email != null) {
                    SessionState.Authenticated(email)
                } else {
                    SessionState.Unauthenticated
                }
            }
        }
    }

    fun register(email: String, pass: String) {
        if (email.isEmpty() || pass.isEmpty()) {
            _message.value = "Completa todos los campos"
            return
        }
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    saveSession(email)
                    _message.value = "Usuario registrado correctamente"
                } else {
                    _message.value = "Error: ${task.exception?.message}"
                }
            }
    }

    fun login(email: String, pass: String) {
        if (email.isEmpty() || pass.isEmpty()) {
            _message.value = "Completa todos los campos"
            return
        }
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    saveSession(email)
                    _message.value = "Inicio de sesión exitoso"
                } else {
                    _message.value = "Credenciales incorrectas"
                }
            }
    }

    private fun saveSession(email: String) {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { it[sessionEmailKey] = email }
        }
    }

    fun logout() {
        viewModelScope.launch {
            auth.signOut() // Cierra sesión en Firebase
            getApplication<Application>().dataStore.edit { it.remove(sessionEmailKey) } // Limpia DataStore
            _message.value = ""
        }
    }

    fun clearMessage() {
        _message.value = ""
    }
}
