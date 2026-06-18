package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName

data class TransferenciaProgramada(
    @SerializedName("id_transferencia_programada")
    val idTransferenciaProgramada: Long? = null,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("cuenta_origen")
    val cuentaOrigen: String,

    @SerializedName("cuenta_destino")
    val cuentaDestino: String,

    @SerializedName("monto")
    val monto: Double,

    @SerializedName("fecha_programada")
    val fechaProgramada: String,

    @SerializedName("estado")
    val estado: String = "PENDIENTE",

    @SerializedName("fecha_creacion")
    val fechaCreacion: String? = null
)