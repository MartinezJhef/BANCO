package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName

data class ActualizarEstadoTransferenciaRequest(
    @SerializedName("estado")
    val estado: String
)