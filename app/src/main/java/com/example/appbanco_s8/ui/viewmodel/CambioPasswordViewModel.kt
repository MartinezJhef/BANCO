package com.example.appbanco_s8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class CambioPasswordUiState {
    object Idle : CambioPasswordUiState()
    object Loading : CambioPasswordUiState()
    object Success : CambioPasswordUiState()
    data class Error(val mensaje: String) : CambioPasswordUiState()
}

class CambioPasswordViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState =
        MutableStateFlow<CambioPasswordUiState>(CambioPasswordUiState.Idle)

    val uiState: StateFlow<CambioPasswordUiState> = _uiState

    fun cambiarPassword(
        email: String,
        passwordActual: String,
        passwordNueva: String,
        passwordConfirmacion: String
    ) {
        if (email.isBlank()) {
            _uiState.value = CambioPasswordUiState.Error("No se encontró el correo del usuario")
            return
        }

        if (passwordActual.isBlank() || passwordNueva.isBlank() || passwordConfirmacion.isBlank()) {
            _uiState.value = CambioPasswordUiState.Error("Completa todos los campos")
            return
        }

        if (passwordNueva.length < 8) {
            _uiState.value = CambioPasswordUiState.Error("La nueva contraseña debe tener mínimo 8 caracteres")
            return
        }

        if (passwordNueva != passwordConfirmacion) {
            _uiState.value = CambioPasswordUiState.Error("La confirmación no coincide")
            return
        }

        if (passwordNueva == passwordActual) {
            _uiState.value = CambioPasswordUiState.Error("La nueva contraseña debe ser diferente a la actual")
            return
        }

        viewModelScope.launch {
            _uiState.value = CambioPasswordUiState.Loading

            val result = repository.cambiarPassword(
                email = email,
                passwordActual = passwordActual,
                passwordNueva = passwordNueva
            )

            _uiState.value = if (result.isSuccess) {
                CambioPasswordUiState.Success
            } else {
                CambioPasswordUiState.Error(
                    result.exceptionOrNull()?.message ?: "No se pudo cambiar la contraseña"
                )
            }
        }
    }

    fun limpiarEstado() {
        _uiState.value = CambioPasswordUiState.Idle
    }
}