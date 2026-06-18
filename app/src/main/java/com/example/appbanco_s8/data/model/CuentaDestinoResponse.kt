package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName

data class CuentaDestinoResponse(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("numero_cuenta")
    val numeroCuenta: String,

    @SerializedName("tipo")
    val tipo: String
)