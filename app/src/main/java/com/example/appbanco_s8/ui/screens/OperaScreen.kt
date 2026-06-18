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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.SendToMobile
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.Pago
import com.example.appbanco_s8.navigation.Screen
import com.example.appbanco_s8.ui.components.CajaLogo
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Error
import com.example.appbanco_s8.ui.theme.FieldBackground
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import com.example.appbanco_s8.ui.viewmodel.OperaViewModel

private data class Operation(val icon: ImageVector, val label: String, val onClick: () -> Unit)

@Composable
fun OperaScreen(
    token: String,
    navController: NavHostController,
    viewModel: OperaViewModel = viewModel()
) {
    val pagos by viewModel.pagos.collectAsStateWithLifecycle()
    LaunchedEffect(token) { viewModel.cargarPagos(token) }
    val transfers = listOf(
        Operation(Icons.Outlined.SwapHoriz, "Transferencias entre mis cuentas") {
            navController.navigate(Screen.TransferenciaProgramada.createRoute(token))
        },
        Operation(Icons.Outlined.AccountBalance, "Transferencias a otras cuentas Caja") {
            navController.navigate(Screen.TransferenciaProgramada.createRoute(token))
        },
        Operation(Icons.AutoMirrored.Outlined.SendToMobile, "Enviar dinero con Plin") {
            navController.navigate(Screen.TransferenciaProgramada.createRoute(token))
        }
    )
    val services = listOf(
        Operation(Icons.Outlined.WaterDrop, "Agua") {},
        Operation(Icons.Outlined.Bolt, "Luz") {},
        Operation(Icons.Outlined.Phone, "Telefonía") {},
        Operation(Icons.Outlined.Wifi, "Cable internet") {},
        Operation(Icons.AutoMirrored.Outlined.ReceiptLong, "Instituciones") {},
        Operation(Icons.Outlined.MoreHoriz, "Otros") {}
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CajaLogo(size = 32.dp)
                Spacer(Modifier.size(10.dp))
                Text("Transferencia", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
        items(transfers) { action -> TransferOption(action) }
        item {
            Spacer(Modifier.height(9.dp))
            Text("Pagos de servicios e instituciones", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            services.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { action -> ServiceOption(action, Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(7.dp))
            Text("Operaciones recientes", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        when (val state = pagos) {
            DataUiState.Loading -> item {
                Box(Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = BrandTeal, strokeWidth = 2.dp)
                }
            }
            is DataUiState.Error -> item {
                Text(state.mensaje, color = Error, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
            }
            is DataUiState.Success -> {
                if (state.data.isEmpty()) item {
                    Text("No existen pagos registrados.", color = SecondaryInk, fontSize = 13.sp)
                } else items(state.data.take(5)) { pago -> PaymentRow(pago) }
            }
        }
    }
}

@Composable
private fun TransferOption(operation: Operation) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = operation.onClick),
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 2.dp
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(operation.icon, null, tint = BrandNavy, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(15.dp))
            Text(operation.label, color = Ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight, null, tint = BrandTeal, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ServiceOption(operation: Operation, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(92.dp).clickable(onClick = operation.onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(operation.icon, null, tint = BrandTeal, modifier = Modifier.size(21.dp))
            Spacer(Modifier.height(9.dp))
            Text(operation.label, color = SecondaryInk, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PaymentRow(pago: Pago) {
    Row(
        Modifier.fillMaxWidth().background(FieldBackground, RoundedCornerShape(12.dp)).padding(13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(pago.servicio, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(pago.fecha.take(10), color = SecondaryInk, fontSize = 11.sp)
        }
        Text("S/ ${"%,.2f".format(pago.monto)}", color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
