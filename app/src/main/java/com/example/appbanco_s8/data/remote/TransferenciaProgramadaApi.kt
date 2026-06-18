package com.example.appbanco_s8.data.remote

import com.example.appbanco_s8.data.model.ActualizarEstadoTransferenciaRequest
import com.example.appbanco_s8.data.model.BuscarCuentaDestinoRequest
import com.example.appbanco_s8.data.model.CuentaDestinoResponse
import com.example.appbanco_s8.data.model.CuentaTransferenciaProgramada
import com.example.appbanco_s8.data.model.TransferenciaProgramada
import com.example.appbanco_s8.data.model.TransferenciaProgramadaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface TransferenciaProgramadaApi {

    @GET("rest/v1/cuentas")
    suspend fun listarCuentasOrigen(
        @Header("Authorization") authorization: String,
        @Query("user_id") userId: String,
        @Query("select") select: String = "user_id,tipo,numero_cuenta,saldo",
        @Query("order") order: String = "tipo.asc"
    ): Response<List<CuentaTransferenciaProgramada>>

    @POST("rest/v1/rpc/buscar_cuenta_destino")
    suspend fun buscarCuentaDestino(
        @Header("Authorization") authorization: String,
        @Body request: BuscarCuentaDestinoRequest
    ): Response<List<CuentaDestinoResponse>>

    @POST("rest/v1/transferencias_programadas")
    suspend fun crearTransferenciaProgramada(
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body request: TransferenciaProgramadaRequest
    ): Response<List<TransferenciaProgramada>>

    @GET("rest/v1/transferencias_programadas")
    suspend fun listarTransferenciasProgramadas(
        @Header("Authorization") authorization: String,
        @Query("user_id") userId: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "fecha_creacion.desc"
    ): Response<List<TransferenciaProgramada>>

    @PATCH("rest/v1/transferencias_programadas")
    suspend fun cancelarTransferenciaProgramada(
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id_transferencia_programada") id: String,
        @Body request: ActualizarEstadoTransferenciaRequest
    ): Response<List<TransferenciaProgramada>>
}