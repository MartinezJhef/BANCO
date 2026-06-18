package com.example.appbanco_s8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appbanco_s8.data.model.AsesorSesion
import com.example.appbanco_s8.data.model.ClienteBusquedaDni
import com.example.appbanco_s8.data.model.ClientePreaprobado
import com.example.appbanco_s8.data.model.FichaCampo
import com.example.appbanco_s8.data.model.PropuestaCredito
import com.example.appbanco_s8.data.model.ResultadoScoreCampo
import com.example.appbanco_s8.data.model.ScoringCampo
import com.example.appbanco_s8.data.model.VisitaHistorial
import com.example.appbanco_s8.data.repository.FuerzaVentasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class FuerzaVentasUiState(
    val cargando: Boolean = true,
    val enviando: Boolean = false,
    val asesor: AsesorSesion? = null,
    val cartera: List<ClientePreaprobado> = emptyList(),
    val historial: List<VisitaHistorial> = emptyList(),
    val error: String? = null,
    val confirmacion: String? = null,
    val clienteBuscado: ClienteBusquedaDni? = null,
    val buscandoCliente: Boolean = false
)

class FuerzaVentasViewModel : ViewModel() {
    private val repository = FuerzaVentasRepository()
    private val _state = MutableStateFlow(FuerzaVentasUiState())
    val state: StateFlow<FuerzaVentasUiState> = _state

    fun cargar(token: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(cargando = true, error = null)
            val asesor = repository.cargarAsesor(token)
            if (asesor.isFailure) {
                _state.value = _state.value.copy(cargando = false, error = asesor.exceptionOrNull()?.message)
                return@launch
            }
            val cartera = repository.cargarCartera(token)
            val historial = repository.cargarHistorial(token)
            _state.value = _state.value.copy(
                cargando = false,
                asesor = asesor.getOrNull(),
                cartera = cartera.getOrDefault(emptyList()),
                historial = historial.getOrDefault(emptyList()),
                error = cartera.exceptionOrNull()?.message ?: historial.exceptionOrNull()?.message
            )
        }
    }

    fun cliente(id: String): ClientePreaprobado? = _state.value.cartera.firstOrNull { it.id == id }

    fun calcular(cliente: ClientePreaprobado, ficha: FichaCampo): Pair<ResultadoScoreCampo, PropuestaCredito> {
        val campo = ScoringCampo.calcularCampo(ficha)
        return campo to ScoringCampo.calcularPropuesta(cliente, campo)
    }

    fun enviar(token: String, cliente: ClientePreaprobado, ficha: FichaCampo, onSuccess: () -> Unit) {
        val asesor = _state.value.asesor ?: return
        val (campo, propuesta) = calcular(cliente, ficha)
        val plazo = ficha.plazoMeses.coerceAtLeast(1)
        val cuota = ficha.montoPropuesto * ScoringCampo.factorCuota(plazo)
        viewModelScope.launch {
            _state.value = _state.value.copy(enviando = true, error = null)
            val envio = repository.enviarFicha(token, asesor, cliente, ficha, campo, cuota)
            if (envio.isSuccess) {
                val nuevoEstado = if (campo.descalificado) "rechazado" else "visita_realizada"
                _state.value = _state.value.copy(
                    enviando = false,
                    cartera = _state.value.cartera.map {
                        if (it.id == cliente.id) it.copy(estado = nuevoEstado) else it
                    },
                    confirmacion = if (campo.descalificado) "Descalificacion registrada." else "Ficha enviada al comite."
                )
                onSuccess()
            } else {
                _state.value = _state.value.copy(enviando = false, error = envio.exceptionOrNull()?.message)
            }
        }
    }

    fun limpiarMensaje() {
        _state.value = _state.value.copy(error = null, confirmacion = null)
    }

    fun enviarNuevaSolicitud(token: String, formulario: com.example.appbanco_s8.data.model.NuevaSolicitudForm, onSuccess: () -> Unit) {
        val asesor = _state.value.asesor ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(enviando = true, error = null)
            val envio = repository.crearSolicitud(token, asesor, formulario)
            if (envio.isSuccess) {
                _state.value = _state.value.copy(
                    enviando = false,
                    confirmacion = "Solicitud enviada exitosamente."
                )
                onSuccess()
            } else {
                _state.value = _state.value.copy(enviando = false, error = envio.exceptionOrNull()?.message)
            }
        }
    }

    fun buscarPorDni(token: String, dni: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(buscandoCliente = true, clienteBuscado = null, error = null)
            val result = repository.buscarClientePorDni(token, dni)
            if (result.isSuccess) {
                _state.value = _state.value.copy(
                    buscandoCliente = false,
                    clienteBuscado = result.getOrNull()
                )
            } else {
                _state.value = _state.value.copy(
                    buscandoCliente = false,
                    error = result.exceptionOrNull()?.message ?: "Error al buscar cliente"
                )
            }
        }
    }

    fun limpiarBusqueda() {
        _state.value = _state.value.copy(clienteBuscado = null, buscandoCliente = false)
    }
}
