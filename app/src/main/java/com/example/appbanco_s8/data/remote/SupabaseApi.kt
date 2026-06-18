package com.example.appbanco_s8.data.remote

import com.example.appbanco_s8.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {

    @GET("rest/v1/cuentas")
    suspend fun getCuentas(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("order")  order:  String = "tipo.asc"
    ): Response<List<Cuenta>>

    @GET("rest/v1/transacciones")
    suspend fun getTransacciones(
        @Header("Authorization") token:    String,
        @Query("cuenta_id")      cuentaId: String,
        @Query("select")         select:   String = "*",
        @Query("order")          order:    String = "fecha.desc",
        @Query("limit")          limit:    Int    = 10
    ): Response<List<Transaccion>>

    @GET("rest/v1/cuentas_ahorro")
    suspend fun getCuentaAhorro(
        @Header("Authorization") token:  String,
        @Query("select")         select: String = "*",
        @Query("limit")          limit:  Int    = 1
    ): Response<List<CuentaAhorro>>

    @GET("rest/v1/tarjetas")
    suspend fun getTarjetas(
        @Header("Authorization") token:  String,
        @Query("select")         select: String = "*"
    ): Response<List<Tarjeta>>

    @GET("rest/v1/prestamos")
    suspend fun getPrestamos(
        @Header("Authorization") token:  String,
        @Query("select")         select: String = "*"
    ): Response<List<Prestamo>>

    @GET("rest/v1/pagos")
    suspend fun getPagos(
        @Header("Authorization") token:  String,
        @Query("select")         select: String = "*",
        @Query("order")          order:  String = "fecha.desc",
        @Query("limit")          limit:  Int    = 20
    ): Response<List<Pago>>

    @GET("rest/v1/vw_asesor_sesion")
    suspend fun getAsesorSesion(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("limit") limit: Int = 1
    ): Response<List<AsesorSesion>>

    @GET("rest/v1/vw_cartera_asesor")
    suspend fun getCarteraAsesor(
        @Header("Authorization") token: String,
        @Query("estado") estado: String = "in.(preaprobado,contactado,visita_agendada,visita_realizada,en_comite,enviado,en_evaluacion)",
        @Query("select") select: String = "*",
        @Query("order") order: String = "score_transaccional.desc"
    ): Response<List<ClientePreaprobado>>

    @GET("rest/v1/vw_historial_asesor")
    suspend fun getHistorialAsesor(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "fecha_visita.desc"
    ): Response<List<VisitaHistorial>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/fichas_campo")
    suspend fun insertarFichaCampo(
        @Header("Authorization") token: String,
        @Body ficha: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<Map<String, Any?>>>

    @PATCH("rest/v1/creditos_preaprobados")
    suspend fun actualizarCredito(
        @Header("Authorization") token: String,
        @Query("id") id: String,
        @Body values: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Unit>

    @POST("rest/v1/solicitudes_credito")
    suspend fun crearSolicitud(
        @Header("Authorization") token: String,
        @Body solicitud: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Unit>

    @PATCH("rest/v1/solicitudes_credito")
    suspend fun actualizarSolicitud(
        @Header("Authorization") token: String,
        @Query("id") id: String,
        @Body values: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Unit>

    @POST("rest/v1/rpc/evaluar_solicitud_campo")
    suspend fun evaluarSolicitudCampo(
        @Header("Authorization") token: String,
        @Body body: Map<String, Int>
    ): Response<Map<String, @JvmSuppressWildcards Any?>>

    @GET("rest/v1/solicitudes_credito")
    suspend fun getSolicitudes(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "fecha_solicitud.desc"
    ): Response<List<SolicitudCredito>>

    @GET("rest/v1/notificaciones_cliente")
    suspend fun getNotificaciones(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<NotificacionCliente>>

    @GET("rest/v1/notificaciones_cliente")
    suspend fun getNotificacionesNoLeidas(
        @Header("Authorization") token: String,
        @Query("leido") leido: String = "eq.false",
        @Query("select") select: String = "*"
    ): Response<List<NotificacionCliente>>

    @PATCH("rest/v1/notificaciones_cliente")
    suspend fun marcarNotificacionLeida(
        @Header("Authorization") token: String,
        @Query("id") id: String,
        @Body values: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Unit>

    @POST("rest/v1/rpc/buscar_cliente_por_dni")
    suspend fun buscarClientePorDni(
        @Header("Authorization") token: String,
        @Body params: Map<String, String>
    ): Response<ClienteBusquedaDni>
}
