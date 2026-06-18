package com.example.appbanco_s8.data.repository

import com.example.appbanco_s8.data.model.AsesorSesion
import com.example.appbanco_s8.data.model.ClienteBusquedaDni
import com.example.appbanco_s8.data.model.ClientePreaprobado
import com.example.appbanco_s8.data.model.FichaCampo
import com.example.appbanco_s8.data.model.ResultadoScoreCampo
import com.example.appbanco_s8.data.model.VisitaHistorial
import com.example.appbanco_s8.data.remote.RetrofitClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FuerzaVentasRepository {
    private val api = RetrofitClient.api

    suspend fun cargarAsesor(token: String): Result<AsesorSesion> = try {
        val response = api.getAsesorSesion("Bearer $token")
        val asesor = response.body()?.firstOrNull()
        if (response.isSuccessful && asesor != null) Result.success(asesor)
        else Result.failure(Exception("La cuenta no esta vinculada a un asesor activo."))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun cargarCartera(token: String): Result<List<ClientePreaprobado>> = try {
        val response = api.getCarteraAsesor("Bearer $token")
        if (response.isSuccessful) Result.success(response.body().orEmpty())
        else Result.failure(Exception("No se pudo cargar la cartera (${response.code()})."))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun cargarHistorial(token: String): Result<List<VisitaHistorial>> = try {
        val response = api.getHistorialAsesor("Bearer $token")
        if (response.isSuccessful) Result.success(response.body().orEmpty())
        else Result.failure(Exception("No se pudo cargar el historial (${response.code()})."))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun enviarFicha(
        token: String,
        asesor: AsesorSesion,
        cliente: ClientePreaprobado,
        ficha: FichaCampo,
        resultado: ResultadoScoreCampo,
        cuotaEstimada: Double
    ): Result<Unit> {
        return try {
            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val payload = mapOf(
            "user_id" to cliente.userId,
            "score_id" to cliente.scoreId,
            "asesor_id" to asesor.id,
            "asesor_nombre" to asesor.nombreCompleto,
            "agencia" to asesor.agencia,
            "fecha_visita" to hoy,
            "negocio_verificado" to ficha.negocioVerificado,
            "motivo_no_verificado" to ficha.motivoNoVerificado.ifBlank { null },
            "antiguedad_negocio" to ficha.antiguedadNegocio,
            "pts_antiguedad" to resultado.ptsAntiguedad,
            "tenencia_local" to ficha.tenenciaLocal,
            "pts_tenencia" to resultado.ptsTenencia,
            "ventas_diarias_rango" to ficha.ventasDiariasRango,
            "pts_ventas" to resultado.ptsVentas,
            "ratio_gastos" to ficha.ratioGastos,
            "pts_gastos" to resultado.ptsGastos,
            "ingreso_consistente" to ficha.ingresoConsistente,
            "obs_inconsistencia" to ficha.obsInconsistencia.ifBlank { null },
            "tiene_deuda_informal" to ficha.tieneDeudaInformal,
            "pts_deuda_informal" to resultado.ptsDeuda,
            "monto_deuda_informal" to ficha.montoDeudaInformal,
            "participa_pandero" to ficha.participaPandero,
            "pts_pandero" to resultado.ptsPandero,
            "stock_visible" to ficha.stockVisible,
            "pts_stock" to resultado.ptsStock,
            "activos_hogar" to ficha.activosHogar,
            "pts_activos" to resultado.ptsActivos,
            "caracter_resultado" to ficha.caracterResultado,
            "obs_caracter" to ficha.observaciones.ifBlank { null },
            "score_transaccional_ref" to cliente.scoreTransaccional,
            "monto_aprobado_propuesto" to ficha.montoPropuesto,
            "plazo_propuesto_meses" to ficha.plazoMeses,
            "cuota_estimada" to cuotaEstimada,
            "recomendacion_asesor" to ficha.recomendacion,
            "obs_finales" to ficha.observaciones.ifBlank { null },
            "estado_ficha" to "completada"
        )
            if (cliente.id.startsWith("SOL_")) {
                val realId = cliente.id.removePrefix("SOL_")
                val update = api.actualizarSolicitud(
                    "Bearer $token",
                    "eq.$realId",
                    mapOf(
                        "asesor_campo_id" to asesor.id,
                        "asesor_campo_nombre" to asesor.nombreCompleto,
                        "visita_observacion" to ficha.observaciones.ifBlank { null },
                        "monto_solicitado" to ficha.montoPropuesto,
                        "plazo_meses" to ficha.plazoMeses,
                        "recomendacion" to ficha.recomendacion
                    )
                )
                if (!update.isSuccessful) return Result.failure(Exception("No se actualizo solicitud (${update.code()})."))
                val rpc = api.evaluarSolicitudCampo("Bearer $token", mapOf("p_solicitud_id" to realId.toInt()))
                if (rpc.isSuccessful) return Result.success(Unit)
                else return Result.failure(Exception("Error en preevaluacion (${rpc.code()})."))
            }

            val insert = api.insertarFichaCampo("Bearer $token", payload)
            if (!insert.isSuccessful) {
                Result.failure(Exception("No se pudo guardar la ficha (${insert.code()})."))
            } else {
                val estado = if (resultado.descalificado) "rechazado" else "visita_realizada"
                val update = api.actualizarCredito(
                    "Bearer $token",
                    "eq.${cliente.id}",
                    mapOf("estado" to estado, "fecha_visita" to hoy)
                )
                if (update.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Ficha guardada, pero no se actualizo el estado (${update.code()})."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearSolicitud(
        token: String,
        asesor: AsesorSesion,
        formulario: com.example.appbanco_s8.data.model.NuevaSolicitudForm
    ): Result<Unit> {
        return try {
            val payload = mapOf(
                "cliente_dni" to formulario.dni,
                "cliente_nombres" to formulario.nombres,
                "cliente_apellidos" to formulario.apellidos,
                "cliente_telefono" to formulario.telefono,
                "cliente_email" to formulario.email,
                "monto_solicitado" to formulario.montoSolicitado,
                "plazo_meses" to formulario.plazoMeses,
                "tea" to formulario.tea,
                "destino" to formulario.destino,
                "tipo_garantia" to formulario.tipoGarantia,
                "con_seguro" to formulario.conSeguro,
                "cuota_referencial" to formulario.cuotaReferencial,
                "lat_visita" to formulario.latVisita,
                "lng_visita" to formulario.lngVisita,
                "recomendacion" to formulario.recomendacion,
                "observaciones" to formulario.observaciones,
                "asesor_campo_id" to asesor.id,
                "asesor_campo_nombre" to asesor.nombreCompleto,
                "agencia_origen" to asesor.agencia,
                "estado" to "enviado"
            )
            val insert = api.crearSolicitud("Bearer $token", payload)
            if (insert.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error al crear solicitud (${insert.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun buscarClientePorDni(token: String, dni: String): Result<ClienteBusquedaDni> = try {
        val response = api.buscarClientePorDni("Bearer $token", mapOf("p_dni" to dni))
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception("No se pudo buscar el cliente (${response.code()})"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
