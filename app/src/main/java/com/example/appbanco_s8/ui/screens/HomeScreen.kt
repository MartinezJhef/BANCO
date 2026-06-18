package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.Cuenta
import com.example.appbanco_s8.data.model.Transaccion
import com.example.appbanco_s8.navigation.Screen
import com.example.appbanco_s8.ui.components.CajaLogo
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Divider
import com.example.appbanco_s8.ui.theme.Error
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import com.example.appbanco_s8.ui.theme.Success
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import com.example.appbanco_s8.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    token: String,
    email: String,
    navController: NavHostController,
    onLogout: () -> Unit,
    onMenuClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val cuentas by viewModel.cuentas.collectAsStateWithLifecycle()
    val transacciones by viewModel.transacciones.collectAsStateWithLifecycle()
    val notificacion by viewModel.notificacion.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(token) { viewModel.cargarDatos(token) }

    LaunchedEffect(notificacion) {
        notificacion?.let {
            android.widget.Toast.makeText(context, "${it.titulo}: ${it.mensaje} S/ ${it.monto}", android.widget.Toast.LENGTH_LONG).show()
            viewModel.marcarNotificacionLeida(token, it.id)
        }
    }
    val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 21.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CajaLogo(size = 38.dp)
                    Spacer(Modifier.size(10.dp))
                    Column {
                        Text("¡Hola $name!", fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Bold)
                        Text("No soy yo", fontSize = 11.sp, color = BrandTeal, modifier = Modifier.clickable { onLogout() })
                    }
                }
                Text("•••", color = BrandNavy, fontSize = 20.sp, modifier = Modifier.clickable { onMenuClick() })
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.AddCircleOutline, null, tint = BrandTeal)
                    Spacer(Modifier.size(12.dp))
                    Text("Abrir nueva cuenta", color = Ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, null, tint = BrandTeal)
                }
            }
            Spacer(Modifier.height(22.dp))
        }
        item { GroupTitle("Cuenta de ahorro", expanded = true) }
        when (val state = cuentas) {
            DataUiState.Loading -> item { LoadingRow() }
            is DataUiState.Error -> item { ErrorRow(state.mensaje) }
            is DataUiState.Success -> {
                if (state.data.isEmpty()) item { HintRow("No se encontraron productos asociados.") }
                else items(state.data) { cuenta ->
                    AccountRow(cuenta) { navController.navigate(Screen.Cuenta.createRoute(token)) }
                }
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            GroupTitle("Plazos fijos", expanded = false)
            GroupTitle("CTS", expanded = false)
            GroupTitle("Créditos", expanded = false, modifier = Modifier.clickable { navController.navigate(Screen.Prestamo.createRoute(token)) })
            Spacer(Modifier.height(20.dp))
            Text(
                "Últimos movimientos",
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
        when (val state = transacciones) {
            DataUiState.Loading -> item { LoadingRow() }
            is DataUiState.Error -> item { ErrorRow(state.mensaje) }
            is DataUiState.Success -> {
                if (state.data.isEmpty()) item { HintRow("Aún no tienes movimientos recientes.") }
                else items(state.data.take(3)) { TransactionRow(it) }
            }
        }
    }
}

@Composable
private fun GroupTitle(title: String, expanded: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 3.dp, height = 18.dp).background(if (expanded) BrandTeal else Color(0xFF9FC739)))
            Spacer(Modifier.size(10.dp))
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = BrandTeal, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun AccountRow(cuenta: Cuenta, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 34.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                cuenta.tipo.replaceFirstChar { it.uppercase() } + " en Soles",
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(cuenta.numeroCuenta, color = SecondaryInk, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("S/ ${"%,.2f".format(cuenta.saldo)}", color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun TransactionRow(tx: Transaccion) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 34.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(tx.descripcion, color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(tx.fecha.take(10), color = SecondaryInk, fontSize = 11.sp)
        }
        Text(
            "${if (tx.esDebito()) "-" else "+"} S/ ${"%,.2f".format(tx.monto)}",
            color = if (tx.esDebito()) Error else Success,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun LoadingRow() {
    Box(Modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(22.dp), color = BrandTeal, strokeWidth = 2.dp)
    }
}

@Composable
private fun HintRow(text: String) {
    Text(text, color = SecondaryInk, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 34.dp, vertical = 12.dp))
}

@Composable
private fun ErrorRow(text: String) {
    Surface(
        color = Error.copy(alpha = .08f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
    ) { Text(text, color = Error, fontSize = 13.sp, modifier = Modifier.padding(12.dp)) }
}
