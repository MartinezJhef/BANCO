package com.example.appbanco_s8.data.repository

import com.example.appbanco_s8.data.model.AuthResponse
import com.example.appbanco_s8.data.model.LoginRequest
import com.example.appbanco_s8.data.model.UpdatePasswordRequest
import com.example.appbanco_s8.data.remote.RetrofitClient

class AuthRepository {

    private val api = RetrofitClient.authApi

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(
                body = LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                if (body.error != null) {
                    Result.failure(
                        Exception(body.errorDescription ?: body.error ?: "Error de autenticación")
                    )
                } else {
                    Result.success(body)
                }
            } else {
                val errorDetalle = response.errorBody()?.string()

                Result.failure(
                    Exception(
                        buildString {
                            append("Credenciales incorrectas")
                            append(" | HTTP: ${response.code()}")
                            if (!errorDetalle.isNullOrBlank()) {
                                append(" | Detalle: $errorDetalle")
                            }
                        }
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión: ${e.message}"))
        }
    }

    /**
     * Cambia la contraseña verificando primero la contraseña actual.
     *
     * Flujo:
     * 1. Hace login con email + contraseña actual.
     * 2. Si login falla, la contraseña actual es incorrecta.
     * 3. Si login funciona, obtiene access_token.
     * 4. Usa ese token para llamar PATCH auth/v1/user.
     * 5. Envía la nueva contraseña.
     */
    suspend fun cambiarPassword(
        email: String,
        passwordActual: String,
        passwordNueva: String
    ): Result<Unit> {
        return try {

            val emailLimpio = email.trim()

            if (emailLimpio.isBlank()) {
                return Result.failure(
                    Exception("No se encontró el correo del usuario autenticado")
                )
            }

            val loginResponse = api.login(
                body = LoginRequest(
                    email = emailLimpio,
                    password = passwordActual
                )
            )

            if (!loginResponse.isSuccessful || loginResponse.body() == null) {
                val errorDetalle = loginResponse.errorBody()?.string()

                return Result.failure(
                    Exception(
                        buildString {
                            append("La contraseña actual es incorrecta")
                            append(" | HTTP: ${loginResponse.code()}")
                            if (!errorDetalle.isNullOrBlank()) {
                                append(" | Detalle: $errorDetalle")
                            }
                        }
                    )
                )
            }

            val loginBody = loginResponse.body()!!

            if (loginBody.error != null) {
                return Result.failure(
                    Exception(
                        loginBody.errorDescription
                            ?: loginBody.error
                            ?: "La contraseña actual es incorrecta"
                    )
                )
            }

            val accessToken = loginBody.accessToken

            if (accessToken.isBlank()) {
                return Result.failure(
                    Exception("No se pudo obtener el token de sesión del usuario")
                )
            }

            val updateResponse = api.updatePassword(
                authorization = "Bearer $accessToken",
                body = UpdatePasswordRequest(
                    password = passwordNueva
                )
            )

            if (updateResponse.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorDetalle = updateResponse.errorBody()?.string()

                Result.failure(
                    Exception(
                        buildString {
                            append("No se pudo actualizar la contraseña")
                            append(" | HTTP: ${updateResponse.code()}")
                            if (!errorDetalle.isNullOrBlank()) {
                                append(" | Detalle: $errorDetalle")
                            }
                        }
                    )
                )
            }

        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }
}