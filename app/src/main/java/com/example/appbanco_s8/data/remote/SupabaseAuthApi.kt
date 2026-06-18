package com.example.appbanco_s8.data.remote

import com.example.appbanco_s8.data.model.AuthResponse
import com.example.appbanco_s8.data.model.LoginRequest
import com.example.appbanco_s8.data.model.UpdatePasswordRequest
import com.example.appbanco_s8.data.model.UpdateUserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface SupabaseAuthApi {

    /**
     * Verifica credenciales del usuario.
     * Se usa tanto para login normal como para verificar la contraseña actual.
     */
    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Body body: LoginRequest
    ): Response<AuthResponse>

    /**
     * Actualiza la contraseña del usuario autenticado.
     * Requiere Authorization: Bearer access_token.
     *
     * IMPORTANTE:
     * Supabase Auth usa PUT en /auth/v1/user.
     * Si usas PATCH, devuelve HTTP 405 Method Not Allowed.
     */
    @PUT("auth/v1/user")
    suspend fun updatePassword(
        @Header("Authorization") authorization: String,
        @Body body: UpdatePasswordRequest
    ): Response<UpdateUserResponse>
}