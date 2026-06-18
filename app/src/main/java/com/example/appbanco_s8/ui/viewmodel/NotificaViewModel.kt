package com.example.appbanco_s8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.model.NotificacionCliente
import com.example.appbanco_s8.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotificaViewModel : ViewModel() {

    private val _notificaciones = MutableStateFlow<DataUiState<List<NotificacionCliente>>>(DataUiState.Loading)
    val notificaciones: StateFlow<DataUiState<List<NotificacionCliente>>> = _notificaciones

    fun cargarNotificaciones(token: String) {
        viewModelScope.launch {
            _notificaciones.value = DataUiState.Loading
            try {
                // Get all notifications
                val response = RetrofitClient.api.getNotificaciones("Bearer $token")
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    // Sort descending by created_at (id for now since we don't have order param)
                    _notificaciones.value = DataUiState.Success(list.sortedByDescending { it.id })
                } else {
                    _notificaciones.value = DataUiState.Error("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                _notificaciones.value = DataUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun marcarComoLeida(token: String, id: Int) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.marcarNotificacionLeida("Bearer $token", "eq.$id", mapOf("leido" to true))
                // Update local state to reflect the change immediately
                val currentState = _notificaciones.value
                if (currentState is DataUiState.Success) {
                    val updatedList = currentState.data.map { 
                        if (it.id == id) it.copy(leido = true) else it 
                    }
                    _notificaciones.value = DataUiState.Success(updatedList)
                }
            } catch (e: Exception) {
                // Ignore error marking as read
            }
        }
    }
}
