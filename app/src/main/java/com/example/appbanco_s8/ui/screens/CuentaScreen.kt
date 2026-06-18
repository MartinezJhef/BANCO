package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.Cuenta
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Error
import com.example.appbanco_s8.ui.theme.FieldBackground
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import com.example.appbanco_s8.ui.viewmodel.HomeViewModel

@Composable
fun CuentaScreen(
    token: String,
    navController: NavHostController,
    viewModel: HomeViewModel = viewModel()
) {
    val cuentas by viewModel.cuentas.collectAsStateWithLifecycle()
    val movimientos by viewModel.transacciones.collectAsStateWithLifecycle()
    LaunchedEffect(token) { viewModel.cargarDatos(token) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Mis productos", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Saldos disponibles", color = SecondaryInk, fontSize = 13.sp)
            Spacer(Modifier.height(9.dp))
        }
        when (val state = cuentas) {
            DataUiState.Loading -> item { CircularProgressIndicator(color = BrandTeal) }
            is DataUiState.Error -> item { Text(state.mensaje, color = Error) }
            is DataUiState.Success -> items(state.data) { ProductCard(it) }
        }
        item {
            Spacer(Modifier.height(10.dp))
            Text("Movimientos recientes", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        when (val state = movimientos) {
            DataUiState.Loading -> item { CircularProgressIndicator(color = BrandTeal) }
            is DataUiState.Error -> item { Text(state.mensaje, color = Error, fontSize = 13.sp) }
            is DataUiState.Success -> items(state.data.take(8)) { tx ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(tx.descripcion, color = Ink, fontSize = 13.sp)
                        Text(tx.fecha.take(10), color = SecondaryInk, fontSize = 11.sp)
                    }
                    Text(
                        "${if (tx.esDebito()) "-" else "+"} S/ ${"%,.2f".format(tx.monto)}",
                        color = BrandNavy,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductCard(cuenta: Cuenta) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FieldBackground,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            Modifier.padding(17.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.AccountBalanceWallet, null, tint = BrandTeal)
            Spacer(Modifier.padding(horizontal = 7.dp))
            Column(Modifier.weight(1f)) {
                Text(cuenta.tipo.replaceFirstChar { it.uppercase() }, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(cuenta.numeroCuenta, color = SecondaryInk, fontSize = 11.sp)
            }
            Text("S/ ${"%,.2f".format(cuenta.saldo)}", color = BrandNavy, fontWeight = FontWeight.Bold)
        }
    }
}
