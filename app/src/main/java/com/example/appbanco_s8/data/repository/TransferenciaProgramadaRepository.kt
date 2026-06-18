package com.example.appbanco_s8.data.repository

import android.util.Log
import com.example.appbanco_s8.data.model.ActualizarEstadoTransferenciaRequest
import com.example.appbanco_s8.data.model.BuscarCuentaDestinoRequest
import com.example.appbanco_s8.data.model.CuentaDestinoResponse
import com.example.appbanco_s8.data.model.CuentaTransferenciaProgramada
import com.example.appbanco_s8.data.model.TransferenciaProgramada
import com.example.appbanco_s8.data.model.TransferenciaProgramadaRequest
import com.example.appbanco_s8.data.remote.TransferenciaProgramadaApi

class TransferenciaProgramadaRepository(
    private val api: TransferenciaProgramadaApi,
    private val supabaseApiKey: String
) {

    companion object {
        private const val TAG = "TransferenciaProgRepo"
    }

    suspend fun listarCuentasOrigen(
        token: String,
        userId: String
    ): Result<List<CuentaTransferenciaProgramada>> {
        return try {
            Log.d(TAG, "LISTAR CUENTAS ORIGEN")
            Log.d(TAG, "UserId: $userId")

            val response = api.listarCuentasOrigen(
                authorization = "Bearer $token",
                userId = "eq.$userId"
            )

            Log.d(TAG, "HTTP CODE CUENTAS ORIGEN: ${response.code()}")
            Log.d(TAG, "URL CUENTAS ORIGEN: ${response.raw().request.url}")

            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "ERROR CUENTAS ORIGEN: $errorBody")
                Result.failure(Exception("Error al cargar cuentas origen: ${response.code()} $errorBody"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "EXCEPCIÓN CUENTAS ORIGEN", e)
            Result.failure(e)
        }
    }

    suspend fun buscarCuentaDestino(
        token: String,
        numeroCuenta: String
    ): Result<CuentaDestinoResponse?> {
        return try {
            Log.d(TAG, "BUSCAR CUENTA DESTINO")
            Log.d(TAG, "Numero destino: $numeroCuenta")

            val response = api.buscarCuentaDestino(
                authorization = "Bearer $token",
                request = BuscarCuentaDestinoRequest(
                    numeroCuenta = numeroCuenta
                )
            )

            Log.d(TAG, "HTTP CODE BUSCAR DESTINO: ${response.code()}")
            Log.d(TAG, "URL BUSCAR DESTINO: ${response.raw().request.url}")

            if (response.isSuccessful) {
                val cuenta = response.body()?.firstOrNull()
                Result.success(cuenta)
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "ERROR BUSCAR DESTINO: $errorBody")
                Result.failure(Exception("Error al validar cuenta destino: ${response.code()} $errorBody"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "EXCEPCIÓN BUSCAR DESTINO", e)
            Result.failure(e)
        }
    }

    suspend fun crear(
        token: String,
        request: TransferenciaProgramadaRequest
    ): Result<TransferenciaProgramada> {
        return try {
            Log.d(TAG, "======================================")
            Log.d(TAG, "CREAR TRANSFERENCIA PROGRAMADA")
            Log.d(TAG, "Token vacío: ${token.isBlank()}")
            Log.d(TAG, "Token inicia con: ${token.take(25)}")
            Log.d(TAG, "API Key desde config: $supabaseApiKey")
            Log.d(TAG, "Request enviado: $request")
            Log.d(TAG, "======================================")

            val response = api.crearTransferenciaProgramada(
                authorization = "Bearer $token",
                request = request
            )

            Log.d(TAG, "HTTP CODE CREAR: ${response.code()}")
            Log.d(TAG, "HTTP MESSAGE CREAR: ${response.message()}")
            Log.d(TAG, "URL CREAR: ${response.raw().request.url}")

            if (response.isSuccessful) {
                val body = response.body()
                Log.d(TAG, "BODY EXITOSO CREAR: $body")

                val data = body?.firstOrNull()

                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("No se recibió la transferencia creada."))
                }
            } else {
                val errorBody = response.errorBody()?.string()

                Log.e(TAG, "ERROR AL CREAR TRANSFERENCIA")
                Log.e(TAG, "HTTP CODE: ${response.code()}")
                Log.e(TAG, "ERROR BODY: $errorBody")

                Result.failure(
                    Exception(
                        "Error al crear transferencia: ${response.code()} ${response.message()} $errorBody"
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "EXCEPCIÓN AL CREAR TRANSFERENCIA", e)
            Result.failure(e)
        }
    }

    suspend fun listar(
        token: String,
        userId: String
    ): Result<List<TransferenciaProgramada>> {
        return try {
            Log.d(TAG, "LISTAR TRANSFERENCIAS PROGRAMADAS")
            Log.d(TAG, "UserId enviado a Supabase: eq.$userId")

            val response = api.listarTransferenciasProgramadas(
                authorization = "Bearer $token",
                userId = "eq.$userId"
            )

            Log.d(TAG, "HTTP CODE LISTAR: ${response.code()}")
            Log.d(TAG, "URL LISTAR: ${response.raw().request.url}")

            if (response.isSuccessful) {
                val lista = response.body().orEmpty()
                Log.d(TAG, "Cantidad de transferencias recibidas: ${lista.size}")
                Result.success(lista)
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "ERROR AL LISTAR: $errorBody")

                Result.failure(
                    Exception(
                        "Error al listar transferencias: ${response.code()} ${response.message()} $errorBody"
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "EXCEPCIÓN AL LISTAR TRANSFERENCIAS", e)
            Result.failure(e)
        }
    }

    suspend fun cancelar(
        token: String,
        idTransferenciaProgramada: Long
    ): Result<TransferenciaProgramada> {
        return try {
            Log.d(TAG, "CANCELAR TRANSFERENCIA PROGRAMADA")
            Log.d(TAG, "ID enviado a Supabase: eq.$idTransferenciaProgramada")

            val response = api.cancelarTransferenciaProgramada(
                authorization = "Bearer $token",
                id = "eq.$idTransferenciaProgramada",
                request = ActualizarEstadoTransferenciaRequest(
                    estado = "CANCELADA"
                )
            )

            Log.d(TAG, "HTTP CODE CANCELAR: ${response.code()}")
            Log.d(TAG, "URL CANCELAR: ${response.raw().request.url}")

            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.firstOrNull()

                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("No se recibió la transferencia actualizada."))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "ERROR AL CANCELAR: $errorBody")

                Result.failure(
                    Exception(
                        "Error al cancelar transferencia: ${response.code()} ${response.message()} $errorBody"
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "EXCEPCIÓN AL CANCELAR TRANSFERENCIA", e)
            Result.failure(e)
        }
    }
}