package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName

data class BuscarCuentaDestinoRequest(
    @SerializedName("p_numero_cuenta")
    val numeroCuenta: String
)