package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName
import kotlin.math.pow

data class ClientePreaprobado(
    val id: String = "",
    @SerializedName("user_id") val userId: String = "",
    @SerializedName("score_id") val scoreId: String? = null,
    val segmento: String = "",
    @SerializedName("score_transaccional") val scoreTransaccional: Int = 0,
    @SerializedName("monto_hipotesis") val montoHipotesis: Double = 0.0,
    @SerializedName("ingreso_promedio_ref") val ingresoPromedio: Double = 0.0,
    val estado: String = "",
    @SerializedName("fecha_preaprobacion") val fechaPreaprobacion: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val telefono: String = "",
    val distrito: String = "",
    @SerializedName("tipo_negocio") val tipoNegocio: String = "",
    @SerializedName("direccion_negocio") val direccionNegocio: String = "",
    @SerializedName("lat_negocio") val latNegocio: Double? = null,
    @SerializedName("lng_negocio") val lngNegocio: Double? = null
) {
    val nombreCompleto: String get() = "$nombres $apellidos".trim()
}

data class AsesorSesion(
    val id: Int = 0,
    val nombres: String = "",
    val apellidos: String = "",
    val nivel: String = "",
    @SerializedName("zona_asignada") val zonaAsignada: String = "",
    val agencia: String = ""
) {
    val nombreCompleto: String get() = "$nombres $apellidos".trim()
}

data class VisitaHistorial(
    val id: String = "",
    @SerializedName("fecha_visita") val fechaVisita: String = "",
    @SerializedName("nombre_cliente") val nombreCliente: String = "",
    @SerializedName("segmento_resultante") val segmento: String = "",
    @SerializedName("score_final") val scoreFinal: Int = 0,
    @SerializedName("recomendacion_asesor") val recomendacion: String = "",
    @SerializedName("estado_ficha") val estado: String = ""
)

data class FichaCampo(
    val negocioVerificado: Boolean = true,
    val motivoNoVerificado: String = "",
    val antiguedadNegocio: String = "1_a_3_anios",
    val tenenciaLocal: String = "alquilado_con_contrato",
    val ventasDiariasRango: String = "50_a_150",
    val ratioGastos: String = "50_a_80pct",
    val ingresoConsistente: Boolean = true,
    val obsInconsistencia: String = "",
    val tieneDeudaInformal: String = "no",
    val montoDeudaInformal: Double = 0.0,
    val participaPandero: String = "no",
    val stockVisible: String = "moderado",
    val activosHogar: String = "al_menos_uno",
    val caracterResultado: String = "sin_penalidad",
    val observaciones: String = "",
    val montoPropuesto: Double = 0.0,
    val plazoMeses: Int = 3,
    val recomendacion: String = "aprobar"
)

data class ResultadoScoreCampo(
    val descalificado: Boolean,
    val motivo: String = "",
    val ptsAntiguedad: Int = 0,
    val ptsTenencia: Int = 0,
    val ptsVentas: Int = 0,
    val ptsGastos: Int = 0,
    val ptsDeuda: Int = 0,
    val ptsPandero: Int = 0,
    val ptsStock: Int = 0,
    val ptsActivos: Int = 0
) {
    val ptsF1: Int get() = ptsAntiguedad + ptsTenencia
    val ptsF2: Int get() = ptsVentas + ptsGastos
    val ptsF3: Int get() = ptsDeuda + ptsPandero
    val ptsF4: Int get() = ptsStock + ptsActivos
    val scoreCampo: Int get() = ptsF1 + ptsF2 + ptsF3 + ptsF4
}

data class PropuestaCredito(
    val scoreFinal: Int = 0,
    val segmento: String = "NO_APLICA",
    val montoMaximo: Double = 0.0,
    val plazoMaximo: Int = 0,
    val cuotaEstimada: Double = 0.0
)

object ScoringCampo {
    fun calcularCampo(ficha: FichaCampo): ResultadoScoreCampo {
        if (!ficha.negocioVerificado) {
            return ResultadoScoreCampo(true, ficha.motivoNoVerificado.ifBlank { "Negocio no verificado" })
        }
        if (ficha.caracterResultado == "veto") {
            return ResultadoScoreCampo(true, "Veto por caracter del cliente")
        }
        return ResultadoScoreCampo(
            descalificado = false,
            ptsAntiguedad = when (ficha.antiguedadNegocio) {
                "mas_3_anios" -> 40
                "1_a_3_anios" -> 20
                else -> 0
            },
            ptsTenencia = when (ficha.tenenciaLocal) {
                "propio" -> 20
                "alquilado_con_contrato" -> 10
                else -> 0
            },
            ptsVentas = when (ficha.ventasDiariasRango) {
                "mas_300" -> 45
                "151_a_300" -> 30
                "50_a_150" -> 15
                else -> 0
            },
            ptsGastos = when (ficha.ratioGastos) {
                "menos_50pct" -> 15
                "50_a_80pct" -> 5
                else -> 0
            },
            ptsDeuda = when (ficha.tieneDeudaInformal) {
                "no" -> 20
                "si_menor" -> -20
                else -> -50
            },
            ptsPandero = when (ficha.participaPandero) {
                "no" -> 20
                "si_menor_cuota" -> 0
                else -> -20
            },
            ptsStock = when (ficha.stockVisible) {
                "abundante" -> 20
                "moderado" -> 10
                else -> 0
            },
            ptsActivos = if (ficha.activosHogar == "al_menos_uno") 20 else 0
        )
    }

    fun calcularPropuesta(cliente: ClientePreaprobado, campo: ResultadoScoreCampo): PropuestaCredito {
        if (campo.descalificado) return PropuestaCredito(segmento = "DESCALIFICADO")
        val total = cliente.scoreTransaccional + campo.scoreCampo
        val (segmento, techo, plazo) = when {
            total >= 750 -> Triple("PREMIER", 5000.0, 12)
            total >= 550 -> Triple("ESTANDAR", 2500.0, 6)
            total >= 350 -> Triple("BASICO", 1000.0, 3)
            else -> Triple("NO_APLICA", 0.0, 0)
        }
        if (plazo == 0) return PropuestaCredito(total, segmento)
        val factor = factorCuota(plazo)
        val maximo = minOf(techo, cliente.ingresoPromedio * 2, cliente.ingresoPromedio * .30 / factor)
            .coerceAtLeast(0.0)
        return PropuestaCredito(total, segmento, maximo, plazo, maximo * factor)
    }

    fun factorCuota(plazoMeses: Int, tea: Double = .60): Double {
        if (plazoMeses <= 0) return 0.0
        val tem = (1 + tea).pow(1.0 / 12) - 1
        val acumulado = (1 + tem).pow(plazoMeses.toDouble())
        return tem * acumulado / (acumulado - 1)
    }
}

data class SolicitudCredito(
    val id: Int = 0,
    @SerializedName("cliente_dni") val clienteDni: String = "",
    @SerializedName("cliente_nombres") val clienteNombres: String = "",
    @SerializedName("cliente_apellidos") val clienteApellidos: String = "",
    @SerializedName("cliente_telefono") val clienteTelefono: String? = null,
    @SerializedName("cliente_email") val clienteEmail: String = "",
    @SerializedName("monto_solicitado") val montoSolicitado: Double = 0.0,
    @SerializedName("plazo_meses") val plazoMeses: Int = 12,
    @SerializedName("tea") val tea: Double = 0.0,
    val destino: String? = null,
    @SerializedName("tipo_garantia") val tipoGarantia: String? = null,
    @SerializedName("con_seguro") val conSeguro: Boolean = false,
    @SerializedName("cuota_referencial") val cuotaReferencial: Double? = null,
    @SerializedName("lat_visita") val latVisita: Double? = null,
    @SerializedName("lng_visita") val lngVisita: Double? = null,
    @SerializedName("pre_eval_resultado") val preEvalResultado: String? = null,
    @SerializedName("pre_eval_score") val preEvalScore: Int? = null,
    @SerializedName("buro_calificacion") val buroCalificacion: String? = null,
    @SerializedName("buro_entidades") val buroEntidades: Int? = null,
    @SerializedName("buro_deuda") val buroDeuda: Double? = null,
    @SerializedName("buro_mora_dias") val buroMoraDias: Int? = null,
    @SerializedName("fecha_desembolso") val fechaDesembolso: String? = null,
    val estado: String = "pendiente",
    @SerializedName("monto_aprobado") val montoAprobado: Double? = null,
    @SerializedName("cuota_final") val cuotaFinal: Double? = null,
    val observaciones: String? = null,
    @SerializedName("motivo_rechazo") val motivoRechazo: String? = null,
    @SerializedName("fecha_solicitud") val fechaSolicitud: String? = null
)

data class NuevaSolicitudForm(
    val nombres: String = "",
    val apellidos: String = "",
    val dni: String = "",
    val telefono: String = "",
    val email: String = "jhef@bcp.com", // Por defecto para la demo
    val montoSolicitado: Double = 0.0,
    val plazoMeses: Int = 12,
    val tea: Double = 43.92,
    val destino: String = "compra de mercadería",
    val tipoGarantia: String = "sin garantia",
    val conSeguro: Boolean = false,
    val cuotaReferencial: Double = 0.0,
    val latVisita: Double? = null,
    val lngVisita: Double? = null,
    val recomendacion: String = "",
    val observaciones: String = ""
)

data class ClienteBusquedaDni(
    val encontrado: Boolean = false,
    val mensaje: String = "",
    @SerializedName("user_id") val userId: String? = null,
    val email: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val telefono: String = "",
    val dni: String = "",
    @SerializedName("tiene_prestamo") val tienePrestamo: Boolean = false,
    @SerializedName("prestamo_activo") val prestamoActivo: PrestamoActivoInfo? = null,
    @SerializedName("tiene_solicitud_pendiente") val tieneSolicitudPendiente: Boolean = false,
    val score: Int = 0,
    @SerializedName("ingreso_promedio") val ingresoPromedio: Double = 0.0,
    @SerializedName("monto_maximo_elegible") val montoMaximoElegible: Double = 0.0,
    val segmento: String = "NO_APLICA"
) {
    val nombreCompleto: String get() = "$nombres $apellidos".trim()
    val puedeAplicar: Boolean get() = encontrado && !tienePrestamo && !tieneSolicitudPendiente && montoMaximoElegible > 0
}

data class PrestamoActivoInfo(
    val id: String = "",
    val tipo: String = "",
    @SerializedName("numero_enmascarado") val numeroEnmascarado: String = "",
    @SerializedName("capital_total") val capitalTotal: Double = 0.0,
    @SerializedName("capital_pendiente") val capitalPendiente: Double = 0.0,
    @SerializedName("cuota_numero") val cuotaNumero: Int = 0,
    @SerializedName("cuotas_total") val cuotasTotal: Int = 0,
    @SerializedName("fecha_limite") val fechaLimite: String = ""
)
