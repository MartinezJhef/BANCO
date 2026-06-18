package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.remote.RetrofitClient
import com.example.appbanco_s8.ui.theme.BrandNavy
import kotlinx.coroutines.launch

class SolicitudClienteViewModel : ViewModel() {
    var enviando by mutableStateOf(false)
    var mensaje by mutableStateOf<String?>(null)

    fun solicitar(token: String, email: String, dni: String, nombres: String, apellidos: String, monto: Double, plazo: Int, destino: String, garantia: String, ingresos: Double, gastos: Double, tea: Double, conSeguro: Boolean, cuotaReferencial: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            enviando = true
            try {
                val payload = mapOf(
                    "cliente_email" to email,
                    "cliente_dni" to dni,
                    "cliente_nombres" to nombres,
                    "cliente_apellidos" to apellidos,
                    "monto_solicitado" to monto,
                    "plazo_meses" to plazo,
                    "tea" to tea,
                    "con_seguro" to conSeguro,
                    "cuota_referencial" to cuotaReferencial,
                    "destino" to destino,
                    "tipo_garantia" to garantia,
                    "ingresos_declarados" to ingresos,
                    "gastos_declarados" to gastos,
                    "estado" to "enviado"
                )
                val res = RetrofitClient.api.crearSolicitud("Bearer $token", payload)
                if (res.isSuccessful) {
                    onSuccess()
                } else {
                    val errorStr = res.errorBody()?.string() ?: ""
                    mensaje = "Error al solicitar: ${res.code()} $errorStr"
                }
            } catch (e: Exception) {
                mensaje = e.message
            } finally {
                enviando = false
            }
        }
    }
}

@Composable
fun SolicitudClienteScreen(token: String, email: String, navController: NavHostController, vm: SolicitudClienteViewModel = viewModel()) {
    val dniFromEmail = email.substringBefore("@")
    var dni by remember { mutableStateOf(dniFromEmail) }
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var plazo by remember { mutableStateOf("") }
    var destino by remember { mutableStateOf("") }
    var garantia by remember { mutableStateOf("sin garantia") }
    var ingresos by remember { mutableStateOf("") }
    var gastos by remember { mutableStateOf("") }
    var tea by remember { mutableStateOf("43.92") }
    var conSeguro by remember { mutableStateOf(false) }

    // Calcula la cuota referencial dinámicamente
    val cuotaReferencial = remember(monto, plazo, tea, conSeguro) {
        val m = monto.toDoubleOrNull() ?: 0.0
        val p = plazo.toIntOrNull() ?: 0
        val t = tea.toDoubleOrNull() ?: 0.0
        if (p > 0 && m > 0) {
            val tem = Math.pow(1 + t / 100.0, 1.0 / 12) - 1
            val factor = if (tem > 0) (tem * Math.pow(1 + tem, p.toDouble())) / (Math.pow(1 + tem, p.toDouble()) - 1) else 1.0 / p
            var cuota = m * factor
            if (conSeguro) { cuota += (m * 0.001) } // Seguro aproximado
            String.format("%.2f", cuota).toDoubleOrNull() ?: 0.0
        } else 0.0
    }

    Scaffold(
        topBar = {
            Surface(color = BrandNavy) {
                Text("Solicitar Crédito Empresarial", color = Color.White, modifier = Modifier.padding(16.dp), fontSize = 20.sp)
            }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                OutlinedTextField(dni, { dni = it }, label = { Text("DNI") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                OutlinedTextField(nombres, { nombres = it }, label = { Text("Nombres") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(apellidos, { apellidos = it }, label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(monto, { monto = it }, label = { Text("Monto Solicitado") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(plazo, { plazo = it }, label = { Text("Plazo (meses)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tea, { tea = it }, label = { Text("TEA (%)") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                OutlinedTextField(destino, { destino = it }, label = { Text("Destino del crédito") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(garantia, { garantia = it }, label = { Text("Garantía (sin garantia, hipotecaria, vehicular)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ingresos, { ingresos = it }, label = { Text("Ingresos Declarados") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(gastos, { gastos = it }, label = { Text("Gastos Declarados") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = conSeguro, onCheckedChange = { conSeguro = it })
                    Text("Con Seguro de Desgravamen")
                }
                
                Text("Cuota Referencial: S/ $cuotaReferencial", color = BrandNavy, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
                
                Button(
                    onClick = {
                        vm.solicitar(
                            token, email, dni, nombres, apellidos,
                            monto.toDoubleOrNull() ?: 0.0,
                            plazo.toIntOrNull() ?: 12,
                            destino,
                            garantia,
                            ingresos.toDoubleOrNull() ?: 0.0,
                            gastos.toDoubleOrNull() ?: 0.0,
                            tea.toDoubleOrNull() ?: 43.92,
                            conSeguro,
                            cuotaReferencial
                        ) { navController.popBackStack() }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    enabled = !vm.enviando
                ) {
                    Text("Enviar Solicitud")
                }
                
                vm.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
