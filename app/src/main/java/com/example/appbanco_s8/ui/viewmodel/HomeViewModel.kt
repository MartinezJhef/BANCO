package com.example.appbanco_s8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.model.Cuenta
import com.example.appbanco_s8.data.model.Transaccion
import com.example.appbanco_s8.data.repository.CuentaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.appbanco_s8.data.remote.RetrofitClient
import com.example.appbanco_s8.data.model.NotificacionCliente

class HomeViewModel : ViewModel() {

    private val repository = CuentaRepository()

    private val _cuentas = MutableStateFlow<DataUiState<List<Cuenta>>>(DataUiState.Loading)
    val cuentas: StateFlow<DataUiState<List<Cuenta>>> = _cuentas

    private val _transacciones = MutableStateFlow<DataUiState<List<Transaccion>>>(DataUiState.Loading)
    val transacciones: StateFlow<DataUiState<List<Transaccion>>> = _transacciones

    private val _notificacion = MutableStateFlow<NotificacionCliente?>(null)
    val notificacion: StateFlow<NotificacionCliente?> = _notificacion

    // Calculados en tiempo real desde el StateFlow de transacciones
    val ingresosMes: Double
        get() = when (val s = _transacciones.value) {
            is DataUiState.Success -> s.data
                .filter { !it.esDebito() }
                .sumOf { it.monto }
            else -> 0.0
        }

    val gastosMes: Double
        get() = when (val s = _transacciones.value) {
            is DataUiState.Success -> s.data
                .filter { it.esDebito() }
                .sumOf { it.monto }
            else -> 0.0
        }

    fun cargarDatos(token: String) {
        viewModelScope.launch {

            // 1. Cargar cuentas
            _cuentas.value = DataUiState.Loading
            val resCuentas = repository.getCuentas(token)
            _cuentas.value = if (resCuentas.isSuccess)
                DataUiState.Success(resCuentas.getOrNull()!!)
            else
                DataUiState.Error(resCuentas.exceptionOrNull()?.message ?: "Error al cargar cuentas")

            // 2. Cargar transacciones de la cuenta corriente
            val corriente = resCuentas.getOrNull()
                ?.firstOrNull { it.tipo == "corriente" }

            if (corriente != null) {
                _transacciones.value = DataUiState.Loading
                val resTx = repository.getTransacciones(token, corriente.id)
                _transacciones.value = if (resTx.isSuccess)
                    DataUiState.Success(resTx.getOrNull()!!)
                else
                    DataUiState.Error(resTx.exceptionOrNull()?.message ?: "Error al cargar movimientos")
            }

            // 3. Consultar notificaciones
            try {
                val notifRes = RetrofitClient.api.getNotificacionesNoLeidas("Bearer $token")
                if (notifRes.isSuccessful) {
                    _notificacion.value = notifRes.body()?.firstOrNull()
                }
            } catch (e: Exception) {
                // Ignore notification error
            }
        }
    }

    fun marcarNotificacionLeida(token: String, id: Int) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.marcarNotificacionLeida("Bearer $token", "eq.$id", mapOf("leido" to true))
                _notificacion.value = null
            } catch (e: Exception) {}
        }
    }
}