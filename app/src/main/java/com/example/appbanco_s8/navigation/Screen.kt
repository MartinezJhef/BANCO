package com.example.appbanco_s8.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home") {
        fun createRoute(token: String, email: String) = route
    }
    object Cuenta : Screen("cuenta") {
        fun createRoute(token: String) = route
    }
    object Tarjeta : Screen("tarjeta") {
        fun createRoute(token: String) = route
    }
    object Prestamo : Screen("prestamo") {
        fun createRoute(token: String) = route
    }
    object Opera : Screen("opera") {
        fun createRoute(token: String) = route
    }
    object Notifica : Screen("notifica") {
        fun createRoute(token: String) = route
    }
    object Contacto : Screen("contacto")
    object Perfil : Screen("perfil") {
        fun createRoute(token: String) = route
    }
    object CambioPassword : Screen("cambio_password")
    object TransferenciaProgramada : Screen("transferencia_programada") {
        fun createRoute(token: String) = route
    }
    object FuerzaVentas : Screen("fuerza_ventas")
    object FichaVentas : Screen("fuerza_ventas/ficha/{creditoId}") {
        fun createRoute(creditoId: String) = "fuerza_ventas/ficha/$creditoId"
    }
    object NuevaSolicitud : Screen("fuerza_ventas/nueva_solicitud")
    object SolicitudCliente : Screen("solicitud_cliente")
}
