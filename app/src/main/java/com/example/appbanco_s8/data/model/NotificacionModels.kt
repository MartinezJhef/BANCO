package com.example.appbanco_s8.data.model

import com.google.gson.annotations.SerializedName

data class NotificacionCliente(
    val id: Int = 0,
    @SerializedName("user_id") val userId: String = "",
    val tipo: String = "",
    val titulo: String = "",
    val mensaje: String = "",
    val monto: Double = 0.0,
    val leido: Boolean = false,
    @SerializedName("created_at") val createdAt: String = ""
)
