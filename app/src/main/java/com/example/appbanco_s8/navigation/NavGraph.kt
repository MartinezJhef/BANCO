package com.example.appbanco_s8.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.appbanco_s8.BuildConfig
import com.example.appbanco_s8.data.remote.RetrofitClient
import com.example.appbanco_s8.data.remote.SupabaseConfig
import com.example.appbanco_s8.data.repository.TransferenciaProgramadaRepository
import com.example.appbanco_s8.ui.components.AppScaffold
import com.example.appbanco_s8.ui.screens.CambioPasswordScreen
import com.example.appbanco_s8.ui.screens.ContactoScreen
import com.example.appbanco_s8.ui.screens.CuentaScreen
import com.example.appbanco_s8.ui.screens.HomeScreen
import com.example.appbanco_s8.ui.screens.FichaCampoScreen
import com.example.appbanco_s8.ui.screens.FuerzaVentasScreen
import com.example.appbanco_s8.ui.screens.NuevaSolicitudScreen
import com.example.appbanco_s8.ui.screens.SolicitudClienteScreen
import com.example.appbanco_s8.ui.screens.LoginScreen
import com.example.appbanco_s8.ui.screens.NotificaScreen
import com.example.appbanco_s8.ui.screens.OperaScreen
import com.example.appbanco_s8.ui.screens.PerfilScreen
import com.example.appbanco_s8.ui.screens.PrestamoScreen
import com.example.appbanco_s8.ui.screens.TarjetaScreen
import com.example.appbanco_s8.ui.transferencia_programada.TransferenciaProgramadaScreen
import com.example.appbanco_s8.ui.transferencia_programada.TransferenciaProgramadaViewModel
import com.example.appbanco_s8.ui.transferencia_programada.TransferenciaProgramadaViewModelFactory
import com.example.appbanco_s8.ui.viewmodel.FuerzaVentasViewModel
import com.example.appbanco_s8.utils.JwtUtils

@Composable
fun AppNavGraph(navController: NavHostController) {
    var token by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val logout: () -> Unit = {
        token = ""
        email = ""
        navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
    }
    val fuerzaVentasViewModel: FuerzaVentasViewModel = viewModel()
    val esAppFuerzaVentas = BuildConfig.APP_MODE == "fuerza_ventas"

    NavHost(navController, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) {
            LoginScreen(
                esAppFuerzaVentas = esAppFuerzaVentas,
                onLoginSuccess = { accessToken, userEmail ->
                    token = accessToken
                    email = userEmail
                    navController.navigate(if (esAppFuerzaVentas) Screen.FuerzaVentas.route else Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            var openDrawer by remember { mutableStateOf<(() -> Unit)?>(null) }
            AuthenticatedPage(token, email, navController, logout, { openDrawer = it }) {
                HomeScreen(
                    token = token,
                    email = email,
                    navController = navController,
                    onLogout = logout,
                    onMenuClick = { openDrawer?.invoke() }
                )
            }
        }
        composable(Screen.Cuenta.route) {
            AuthenticatedPage(token, email, navController, logout) { CuentaScreen(token, navController) }
        }
        composable(Screen.Tarjeta.route) {
            AuthenticatedPage(token, email, navController, logout) { TarjetaScreen(token, navController) }
        }
        composable(Screen.Prestamo.route) {
            AuthenticatedPage(token, email, navController, logout) { PrestamoScreen(token, navController) }
        }
        composable(Screen.Opera.route) {
            AuthenticatedPage(token, email, navController, logout) { OperaScreen(token, navController) }
        }
        composable(Screen.Notifica.route) {
            AuthenticatedPage(token, email, navController, logout) { NotificaScreen(token, navController) }
        }
        composable(Screen.Contacto.route) {
            AuthenticatedPage(token, email, navController, logout) { ContactoScreen(navController) }
        }
        composable(Screen.Perfil.route) {
            AuthenticatedPage(token, email, navController, logout) { PerfilScreen(token, navController) }
        }
        composable(Screen.CambioPassword.route) {
            AuthenticatedPage(token, email, navController, logout) {
                CambioPasswordScreen(email = email, onBack = { navController.popBackStack() })
            }
        }
        composable(Screen.TransferenciaProgramada.route) {
            val repository = TransferenciaProgramadaRepository(
                api = RetrofitClient.transferenciaProgramadaApi,
                supabaseApiKey = SupabaseConfig.ANON_KEY
            )
            val factory = TransferenciaProgramadaViewModelFactory(repository)
            val transferViewModel: TransferenciaProgramadaViewModel = viewModel(factory = factory)
            AuthenticatedPage(token, email, navController, logout) {
                TransferenciaProgramadaScreen(
                    token = token,
                    userId = JwtUtils.obtenerUserIdDesdeToken(token),
                    viewModel = transferViewModel
                )
            }
        }
        composable(Screen.FuerzaVentas.route) {
            FuerzaVentasScreen(
                token = token,
                onLogout = logout,
                navController = navController,
                viewModel = fuerzaVentasViewModel
            )
        }
        composable(Screen.FichaVentas.route) { entry ->
            FichaCampoScreen(
                token = token,
                creditoId = entry.arguments?.getString("creditoId").orEmpty(),
                navController = navController,
                viewModel = fuerzaVentasViewModel
            )
        }
        composable(Screen.NuevaSolicitud.route) {
            NuevaSolicitudScreen(
                token = token,
                navController = navController,
                viewModel = fuerzaVentasViewModel
            )
        }
        composable(Screen.SolicitudCliente.route) {
            AuthenticatedPage(token, email, navController, logout) {
                SolicitudClienteScreen(token, email, navController)
            }
        }
    }
}

@Composable
private fun AuthenticatedPage(
    token: String,
    email: String,
    navController: NavHostController,
    logout: () -> Unit,
    onOpenDrawer: ((() -> Unit) -> Unit)? = null,
    screen: @Composable () -> Unit
) {
    AppScaffold(token, email, navController, logout, onOpenDrawer) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) { screen() }
    }
}
