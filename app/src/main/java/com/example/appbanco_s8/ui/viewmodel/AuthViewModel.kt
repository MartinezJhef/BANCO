
package com.example.appbanco_s8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle    : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val token: String, val email: String) : AuthUiState()
    data class Error(val mensaje: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState
    private val clienteDemoEmail = "jhef@bcp.com"

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Completa todos los campos")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.login(email.trim(), password)
            _uiState.value = if (result.isSuccess) {
                val data = result.getOrNull()!!
                AuthUiState.Success(token = data.accessToken, email = data.user?.email ?: email)
            } else {
                AuthUiState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }

    fun loginCliente(numeroTarjeta: String, numeroDocumento: String) {
        val tarjetaLimpia = numeroTarjeta.filter(Char::isDigit)
        val documentoLimpio = numeroDocumento.filter(Char::isDigit)
        if (tarjetaLimpia.length != 16 || documentoLimpio.length < 8) {
            _uiState.value = AuthUiState.Error("Ingresa tarjeta y documento válidos")
            return
        }
        // Generar el correo dinámicamente según el script de 30 casos
        val emailDinamico = "$documentoLimpio@andino.com"
        login(emailDinamico, documentoLimpio)
    }

    fun resetState() { _uiState.value = AuthUiState.Idle }
}
