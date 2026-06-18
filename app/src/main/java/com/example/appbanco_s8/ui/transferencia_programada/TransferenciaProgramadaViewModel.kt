package com.example.appbanco_s8.ui.transferencia_programada

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.model.CuentaDestinoResponse
import com.example.appbanco_s8.data.model.CuentaTransferenciaProgramada
import com.example.appbanco_s8.data.model.TransferenciaProgramada
import com.example.appbanco_s8.data.model.TransferenciaProgramadaRequest
import com.example.appbanco_s8.data.repository.TransferenciaProgramadaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class TransferenciaProgramadaUiState(
    val isLoading: Boolean = false,
    val cuentasOrigen: List<CuentaTransferenciaProgramada> = emptyList(),
    val cuentaDestinoValidada: CuentaDestinoResponse? = null,
    val transferencias: List<TransferenciaProgramada> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
)

class TransferenciaProgramadaViewModel(
    private val repository: TransferenciaProgramadaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferenciaProgramadaUiState())
    val uiState: StateFlow<TransferenciaProgramadaUiState> = _uiState

    fun cargarDatosIniciales(
        token: String,
        userId: String
    ) {
        listarCuentasOrigen(
            token = token,
            userId = userId
        )

        listarTransferencias(
            token = token,
            userId = userId
        )
    }

    fun listarCuentasOrigen(
        token: String,
        userId: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            val result = repository.listarCuentasOrigen(
                token = token,
                userId = userId
            )

            result.onSuccess { cuentas ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    cuentasOrigen = cuentas
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun validarCuentaDestino(
        token: String,
        userIdActual: String,
        numeroCuentaDestino: String,
        cuentaOrigen: String
    ) {
        viewModelScope.launch {
            val numeroLimpio = numeroCuentaDestino.trim()

            if (numeroLimpio.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    cuentaDestinoValidada = null,
                    error = "Ingresa una cuenta destino."
                )
                return@launch
            }

            if (numeroLimpio == cuentaOrigen) {
                _uiState.value = _uiState.value.copy(
                    cuentaDestinoValidada = null,
                    error = "La cuenta destino no puede ser igual a la cuenta origen."
                )
                return@launch
            }

            val result = repository.buscarCuentaDestino(
                token = token,
                numeroCuenta = numeroLimpio
            )

            result.onSuccess { cuentaDestino ->
                if (cuentaDestino == null) {
                    _uiState.value = _uiState.value.copy(
                        cuentaDestinoValidada = null,
                        error = "La cuenta destino no existe."
                    )
                    return@onSuccess
                }

                if (cuentaDestino.userId == userIdActual) {
                    _uiState.value = _uiState.value.copy(
                        cuentaDestinoValidada = null,
                        error = "La cuenta destino debe pertenecer a otro usuario."
                    )
                    return@onSuccess
                }

                _uiState.value = _uiState.value.copy(
                    cuentaDestinoValidada = cuentaDestino,
                    error = null,
                    mensaje = "Cuenta destino válida: ${cuentaDestino.numeroCuenta} - ${cuentaDestino.tipo}"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    cuentaDestinoValidada = null,
                    error = error.message
                )
            }
        }
    }

    fun listarTransferencias(
        token: String,
        userId: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                mensaje = null
            )

            val result = repository.listar(
                token = token,
                userId = userId
            )

            result.onSuccess { lista ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    transferencias = lista
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun crearTransferencia(
        token: String,
        userId: String,
        cuentaOrigen: String,
        cuentaDestino: String,
        monto: Double,
        fechaProgramada: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                mensaje = null
            )

            if (cuentaOrigen.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Selecciona una cuenta origen."
                )
                return@launch
            }

            if (cuentaDestino.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Ingresa una cuenta destino."
                )
                return@launch
            }

            if (cuentaOrigen == cuentaDestino) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "La cuenta origen y destino no pueden ser iguales."
                )
                return@launch
            }

            if (_uiState.value.cuentaDestinoValidada == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Primero valida la cuenta destino."
                )
                return@launch
            }

            if (_uiState.value.cuentaDestinoValidada?.numeroCuenta != cuentaDestino) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "La cuenta destino cambió. Valídala nuevamente."
                )
                return@launch
            }

            val cuentaOrigenSeleccionada = _uiState.value.cuentasOrigen.firstOrNull {
                it.numeroCuenta == cuentaOrigen
            }

            if (cuentaOrigenSeleccionada == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "La cuenta origen seleccionada no existe."
                )
                return@launch
            }

            if (monto <= 0) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "El monto debe ser mayor a cero."
                )
                return@launch
            }

            if (monto > cuentaOrigenSeleccionada.saldo) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Saldo insuficiente en la cuenta origen."
                )
                return@launch
            }

            val request = TransferenciaProgramadaRequest(
                userId = userId,
                cuentaOrigen = cuentaOrigen,
                cuentaDestino = cuentaDestino,
                monto = monto,
                fechaProgramada = fechaProgramada,
                estado = "PENDIENTE"
            )

            val result = repository.crear(
                token = token,
                request = request
            )

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mensaje = "Transferencia programada correctamente.",
                    cuentaDestinoValidada = null
                )

                listarTransferencias(
                    token = token,
                    userId = userId
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun cancelarTransferencia(
        token: String,
        userId: String,
        idTransferenciaProgramada: Long
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                mensaje = null
            )

            val result = repository.cancelar(
                token = token,
                idTransferenciaProgramada = idTransferenciaProgramada
            )

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mensaje = "Transferencia cancelada correctamente."
                )

                listarTransferencias(
                    token = token,
                    userId = userId
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun limpiarMensajes() {
        _uiState.value = _uiState.value.copy(
            mensaje = null,
            error = null
        )
    }

    fun limpiarValidacionDestino() {
        _uiState.value = _uiState.value.copy(
            cuentaDestinoValidada = null
        )
    }
}