package com.example.loginauth.viewmodel

import android.content.Context
import android.app.Application
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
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

    // Claves de DataStore
    private val sessionEmailKey = stringPreferencesKey("session_email")

    // Estado para mensajes de la UI
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    // Estado de la sesión actual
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
        viewModelScope.launch {
            val userKey = stringPreferencesKey("user_$email")
            val prefs = getApplication<Application>().dataStore.data.first()
            
            if (prefs[userKey] != null) {
                _message.value = "Usuario ya registrado"
            } else {
                getApplication<Application>().dataStore.edit { it[userKey] = pass }
                _message.value = "Usuario registrado correctamente"
            }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            val userKey = stringPreferencesKey("user_$email")
            val prefs = getApplication<Application>().dataStore.data.first()
            
            val storedPass = prefs[userKey]
            if (storedPass != null && (storedPass == pass)) {
                getApplication<Application>().dataStore.edit { it[sessionEmailKey] = email }
                _message.value = "Inicio de sesión exitoso"
            } else {
                _message.value = "Credenciales incorrectas"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { it.remove(sessionEmailKey) }
            _message.value = ""
        }
    }

    fun clearMessage() {
        _message.value = ""
    }
}
