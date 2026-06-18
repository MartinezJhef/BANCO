package com.example.appbanco_s8.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.appbanco_s8.navigation.Screen
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Divider
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import kotlinx.coroutines.launch

private data class NavEntry(val label: String, val icon: ImageVector, val route: String)

@Composable
fun AppScaffold(
    token: String,
    email: String,
    navController: NavHostController,
    onLogout: () -> Unit,
    onOpenDrawer: ((openFn: () -> Unit) -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    SideEffect { onOpenDrawer?.invoke { scope.launch { drawerState.open() } } }
    val route by navController.currentBackStackEntryAsState()
    val current = route?.destination?.route?.substringBefore("/") ?: ""
    val userName = email.substringBefore("@").replaceFirstChar { it.uppercase() }

    val items = listOf(
        NavEntry("Inicio", Icons.Outlined.Home, Screen.Home.route.substringBefore("/")),
        NavEntry("Pagos", Icons.Outlined.Payments, Screen.Opera.route.substringBefore("/")),
        NavEntry("Transferencia", Icons.Outlined.SwapHoriz, Screen.TransferenciaProgramada.route.substringBefore("/")),
        NavEntry("Más", Icons.Outlined.Menu, "menu")
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.width(304.dp)
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CajaLogo(size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("¡Hola $userName!", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(email, color = SecondaryInk, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(26.dp))
                    DrawerRow(Icons.Outlined.Person, "Mi perfil") {
                        scope.launch { drawerState.close() }
                        navController.navigate(Screen.Perfil.createRoute(token))
                    }
                    DrawerRow(Icons.Outlined.AccountBalanceWallet, "Mis productos") {
                        scope.launch { drawerState.close() }
                        navController.navigate(Screen.Cuenta.createRoute(token))
                    }
                    DrawerRow(Icons.Outlined.Lock, "Cambiar contraseña") {
                        scope.launch { drawerState.close() }
                        navController.navigate(Screen.CambioPassword.route)
                    }
                    DrawerRow(Icons.Outlined.Phone, "Contáctanos") {
                        scope.launch { drawerState.close() }
                        navController.navigate(Screen.Contacto.route)
                    }
                    HorizontalDivider(color = Divider, modifier = Modifier.padding(vertical = 14.dp))
                    DrawerRow(Icons.AutoMirrored.Outlined.ExitToApp, "Cerrar sesión", color = BrandNavy) {
                        scope.launch { drawerState.close() }
                        onLogout()
                    }
                }
            }
        },
        scrimColor = Color.Black.copy(alpha = 0.42f)
    ) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    modifier = Modifier.height(67.dp),
                    tonalElevation = 3.dp
                ) {
                    items.forEach { item ->
                        val selected = current == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                when (item.route) {
                                    "menu" -> scope.launch { drawerState.open() }
                                    Screen.Home.route.substringBefore("/") ->
                                        navController.navigate(Screen.Home.createRoute(token, email)) { launchSingleTop = true }
                                    Screen.Opera.route.substringBefore("/") ->
                                        navController.navigate(Screen.Opera.createRoute(token)) { launchSingleTop = true }
                                    Screen.TransferenciaProgramada.route.substringBefore("/") ->
                                        navController.navigate(Screen.TransferenciaProgramada.createRoute(token)) { launchSingleTop = true }
                                }
                            },
                            icon = { Icon(item.icon, item.label, Modifier.size(21.dp)) },
                            label = { Text(item.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandTeal,
                                selectedTextColor = BrandTeal,
                                unselectedIconColor = SecondaryInk.copy(alpha = .5f),
                                unselectedTextColor = SecondaryInk.copy(alpha = .5f),
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        ) { padding -> content(padding) }
    }
}

@Composable
private fun DrawerRow(icon: ImageVector, text: String, color: Color = Ink, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).background(BrandTeal.copy(alpha = .09f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = BrandNavy, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(text, color = color, fontSize = 15.sp)
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = SecondaryInk, modifier = Modifier.size(16.dp))
    }
}
