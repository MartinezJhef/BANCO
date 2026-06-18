package com.example.appbanco_s8.ui.transferencia_programada

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appbanco_s8.data.model.TransferenciaProgramada
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferenciaProgramadaScreen(
    token: String,
    userId: String,
    viewModel: TransferenciaProgramadaViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var cuentaOrigen by remember { mutableStateOf("") }
    var cuentaOrigenTexto by remember { mutableStateOf("") }
    var cuentaDestino by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var fechaProgramada by remember { mutableStateOf("") }

    var expandedCuentasOrigen by remember { mutableStateOf(false) }

    var transferenciaSeleccionada by remember {
        mutableStateOf<TransferenciaProgramada?>(null)
    }

    LaunchedEffect(token, userId) {
        viewModel.cargarDatosIniciales(
            token = token,
            userId = userId
        )
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()

            if (mensaje == "Transferencia programada correctamente.") {
                cuentaOrigen = ""
                cuentaOrigenTexto = ""
                cuentaDestino = ""
                monto = ""
                fechaProgramada = ""
            }

            viewModel.limpiarMensajes()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.limpiarMensajes()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Transferencias programadas")
                }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Nueva transferencia programada",
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (uiState.cuentasOrigen.isEmpty()) {
                                Text(
                                    text = "No tienes cuentas disponibles para transferir.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedCuentasOrigen,
                                onExpandedChange = {
                                    expandedCuentasOrigen = !expandedCuentasOrigen
                                }
                            ) {
                                OutlinedTextField(
                                    value = cuentaOrigenTexto,
                                    onValueChange = {},
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                                    readOnly = true,
                                    label = {
                                        Text("Cuenta origen")
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedCuentasOrigen
                                        )
                                    },
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedCuentasOrigen,
                                    onDismissRequest = {
                                        expandedCuentasOrigen = false
                                    }
                                ) {
                                    uiState.cuentasOrigen.forEach { cuenta ->
                                        val textoCuenta =
                                            "${cuenta.numeroCuenta} - ${cuenta.tipo} - S/ ${"%,.2f".format(cuenta.saldo)}"

                                        DropdownMenuItem(
                                            text = {
                                                Text(textoCuenta)
                                            },
                                            onClick = {
                                                cuentaOrigen = cuenta.numeroCuenta
                                                cuentaOrigenTexto = textoCuenta
                                                expandedCuentasOrigen = false

                                                viewModel.limpiarValidacionDestino()
                                            }
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = cuentaDestino,
                                    onValueChange = {
                                        cuentaDestino = it
                                        viewModel.limpiarValidacionDestino()
                                    },
                                    modifier = Modifier.weight(1f),
                                    label = {
                                        Text("Cuenta destino")
                                    },
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        when {
                                            cuentaOrigen.isBlank() -> {
                                                Toast.makeText(
                                                    context,
                                                    "Primero selecciona una cuenta origen.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }

                                            cuentaDestino.isBlank() -> {
                                                Toast.makeText(
                                                    context,
                                                    "Ingresa una cuenta destino.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }

                                            else -> {
                                                viewModel.validarCuentaDestino(
                                                    token = token,
                                                    userIdActual = userId,
                                                    numeroCuentaDestino = cuentaDestino.trim(),
                                                    cuentaOrigen = cuentaOrigen
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Text("Validar")
                                }
                            }

                            uiState.cuentaDestinoValidada?.let { cuentaValidada ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = "Destino válido: ${cuentaValidada.numeroCuenta} - ${cuentaValidada.tipo}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = monto,
                                onValueChange = {
                                    monto = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Monto")
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                )
                            )

                            OutlinedTextField(
                                value = fechaProgramada,
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Fecha programada")
                                },
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            mostrarDatePicker(
                                                context = context,
                                                onFechaSeleccionada = { fecha ->
                                                    fechaProgramada = fecha
                                                }
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = "Seleccionar fecha"
                                        )
                                    }
                                }
                            )

                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !uiState.isLoading,
                                onClick = {
                                    val montoDouble = monto.toDoubleOrNull()

                                    when {
                                        cuentaOrigen.isBlank() -> {
                                            Toast.makeText(
                                                context,
                                                "Seleccione la cuenta origen.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        cuentaDestino.isBlank() -> {
                                            Toast.makeText(
                                                context,
                                                "Ingrese la cuenta destino.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        cuentaOrigen == cuentaDestino -> {
                                            Toast.makeText(
                                                context,
                                                "La cuenta origen y destino no pueden ser iguales.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        uiState.cuentaDestinoValidada == null -> {
                                            Toast.makeText(
                                                context,
                                                "Primero valida la cuenta destino.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        uiState.cuentaDestinoValidada?.numeroCuenta != cuentaDestino.trim() -> {
                                            Toast.makeText(
                                                context,
                                                "La cuenta destino cambió. Valídala nuevamente.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        montoDouble == null || montoDouble <= 0.0 -> {
                                            Toast.makeText(
                                                context,
                                                "Ingrese un monto válido mayor a 0.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        fechaProgramada.isBlank() -> {
                                            Toast.makeText(
                                                context,
                                                "Seleccione una fecha futura.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        !fechaEsMayorAHoy(fechaProgramada) -> {
                                            Toast.makeText(
                                                context,
                                                "La fecha programada debe ser mayor a hoy.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        else -> {
                                            viewModel.crearTransferencia(
                                                token = token,
                                                userId = userId,
                                                cuentaOrigen = cuentaOrigen.trim(),
                                                cuentaDestino = cuentaDestino.trim(),
                                                monto = montoDouble,
                                                fechaProgramada = fechaProgramada
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null
                                )

                                Text(
                                    modifier = Modifier.padding(start = 8.dp),
                                    text = "Programar transferencia"
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Mis transferencias programadas",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (uiState.transferencias.isEmpty()) {
                    item {
                        Text(
                            text = "Aún no tienes transferencias programadas.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(uiState.transferencias) { transferencia ->
                        TransferenciaProgramadaItem(
                            transferencia = transferencia,
                            onCancelarClick = {
                                transferenciaSeleccionada = transferencia
                            }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.background.copy(
                                alpha = 0.5f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    transferenciaSeleccionada?.let { transferencia ->
        AlertDialog(
            onDismissRequest = {
                transferenciaSeleccionada = null
            },
            title = {
                Text("Cancelar transferencia")
            },
            text = {
                Text("¿Está seguro de cancelar esta transferencia programada?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = transferencia.idTransferenciaProgramada

                        if (id != null) {
                            viewModel.cancelarTransferencia(
                                token = token,
                                userId = userId,
                                idTransferenciaProgramada = id
                            )
                        }

                        transferenciaSeleccionada = null
                    }
                ) {
                    Text("Sí, cancelar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        transferenciaSeleccionada = null
                    }
                ) {
                    Text("No")
                }
            }
        )
    }
}

@Composable
private fun TransferenciaProgramadaItem(
    transferencia: TransferenciaProgramada,
    onCancelarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "S/ ${"%,.2f".format(transferencia.monto)}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Origen: ${transferencia.cuentaOrigen}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Destino: ${transferencia.cuentaDestino}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Fecha: ${transferencia.fechaProgramada}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                EstadoBadge(
                    estado = transferencia.estado
                )
            }

            if (transferencia.estado == "PENDIENTE") {
                ElevatedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onCancelarClick
                ) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null
                    )

                    Text(
                        modifier = Modifier.padding(start = 8.dp),
                        text = "Cancelar"
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoBadge(
    estado: String
) {
    val texto = when (estado) {
        "PENDIENTE" -> "Pendiente"
        "EJECUTADA" -> "Ejecutada"
        "CANCELADA" -> "Cancelada"
        else -> estado
    }

    AssistChip(
        onClick = {},
        label = {
            Text(texto)
        }
    )
}

private fun mostrarDatePicker(
    context: android.content.Context,
    onFechaSeleccionada: (String) -> Unit
) {
    val calendar = Calendar.getInstance()

    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePicker = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            val selected = Calendar.getInstance().apply {
                set(selectedYear, selectedMonth, selectedDay, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            onFechaSeleccionada(formatter.format(selected.time))
        },
        year,
        month,
        day
    )

    val tomorrow = Calendar.getInstance()
    tomorrow.add(Calendar.DAY_OF_MONTH, 1)

    datePicker.datePicker.minDate = tomorrow.timeInMillis
    datePicker.show()
}

private fun fechaEsMayorAHoy(
    fecha: String
): Boolean {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val fechaSeleccionada = formatter.parse(fecha) ?: return false
        val hoy = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        fechaSeleccionada.after(hoy.time)
    } catch (e: Exception) {
        false
    }
}
