package com.example.appbanco_s8.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.ClientePreaprobado
import com.example.appbanco_s8.data.model.FichaCampo
import com.example.appbanco_s8.data.model.PropuestaCredito
import com.example.appbanco_s8.data.model.ResultadoScoreCampo
import com.example.appbanco_s8.data.model.ScoringCampo
import com.example.appbanco_s8.data.model.VisitaHistorial
import com.example.appbanco_s8.navigation.Screen
import com.example.appbanco_s8.ui.components.CajaLogo
import com.example.appbanco_s8.ui.theme.BrandAmber
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Divider
import com.example.appbanco_s8.ui.theme.Error
import com.example.appbanco_s8.ui.theme.FieldBackground
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import com.example.appbanco_s8.ui.theme.Success
import com.example.appbanco_s8.ui.theme.Warning
import com.example.appbanco_s8.ui.viewmodel.FuerzaVentasViewModel

@Composable
fun FuerzaVentasScreen(
    token: String,
    onLogout: () -> Unit,
    navController: NavHostController,
    viewModel: FuerzaVentasViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var segmento by remember { mutableStateOf("TODOS") }
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(token) { viewModel.cargar(token) }
    LaunchedEffect(state.error, state.confirmacion) {
        (state.error ?: state.confirmacion)?.let {
            snack.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SalesHeader(
                title = "Caja Arequipa",
                subtitle = state.asesor?.let { "${it.nombreCompleto} | ${it.agencia}" } ?: "Cartera preaprobada",
                onLogout = onLogout
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.NuevaSolicitud.route) },
                containerColor = BrandNavy,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, "Nueva Solicitud")
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("Cartera" to Icons.AutoMirrored.Outlined.Assignment, "Ruta" to Icons.Outlined.Map, "Historial" to Icons.Outlined.History)
                    .forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(item.second, item.first) },
                            label = { Text(item.first) }
                        )
                    }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = BrandTeal)
                state.asesor == null -> EmptyMessage("Tu usuario aun no esta asignado como asesor.")
                tab == 0 -> CarteraPanel(
                    clientes = state.cartera,
                    segmento = segmento,
                    onSegmento = { segmento = it },
                    onFicha = { navController.navigate(Screen.FichaVentas.createRoute(it.id)) },
                    onMapa = ::abrirMapa
                )
                tab == 1 -> RutaPanel(state.cartera, ::abrirMapa)
                else -> HistorialPanel(state.historial)
            }
        }
    }
}

@Composable
private fun SalesHeader(title: String, subtitle: String, onLogout: () -> Unit, onBack: (() -> Unit)? = null) {
    Surface(color = Color.White, shadowElevation = 1.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = BrandNavy) }
            } else {
                CajaLogo(size = 40.dp)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(subtitle, color = SecondaryInk, fontSize = 12.sp)
            }
            if (onBack == null) IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Outlined.ExitToApp, "Cerrar sesion", tint = BrandNavy) }
        }
    }
}

@Composable
private fun CarteraPanel(
    clientes: List<ClientePreaprobado>,
    segmento: String,
    onSegmento: (String) -> Unit,
    onFicha: (ClientePreaprobado) -> Unit,
    onMapa: @Composable (ClientePreaprobado) -> Unit
) {
    val mostrados = clientes.filter { segmento == "TODOS" || it.segmento == segmento }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Cartera diaria", fontWeight = FontWeight.Bold, color = Ink, fontSize = 22.sp)
            Text("${mostrados.size} candidatos asignados para visita", color = SecondaryInk)
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("TODOS", "PREMIER", "ESTANDAR", "BASICO").forEach {
                    FilterChip(selected = segmento == it, onClick = { onSegmento(it) }, label = { Text(it, fontSize = 10.sp) })
                }
            }
        }
        if (mostrados.isEmpty()) item { EmptyMessage("No hay candidatos disponibles para este filtro.") }
        items(mostrados, key = { it.id }) { cliente ->
            TarjetaPreaprobado(cliente, { onFicha(cliente) }, { onMapa(cliente) })
        }
    }
}

@Composable
private fun TarjetaPreaprobado(cliente: ClientePreaprobado, onFicha: () -> Unit, onMapa: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(cliente.nombreCompleto, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${cliente.tipoNegocio} | ${cliente.distrito}", color = SecondaryInk, fontSize = 12.sp)
                }
                SegmentoBadge(cliente.segmento)
            }
            Row(Modifier.padding(vertical = 14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Metric("Score", "${cliente.scoreTransaccional}/800")
                Metric("Monto hipotesis", "S/ ${money(cliente.montoHipotesis)}")
                Metric("Estado", cliente.estado.replace('_', ' '))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onFicha,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                    shape = RoundedCornerShape(24.dp)
                ) { Text("Iniciar ficha") }
                onMapa()
            }
        }
    }
}

@Composable
private fun abrirMapa(cliente: ClientePreaprobado) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            val target = if (cliente.latNegocio != null && cliente.lngNegocio != null) {
                "geo:${cliente.latNegocio},${cliente.lngNegocio}?q=${cliente.latNegocio},${cliente.lngNegocio}(${Uri.encode(cliente.nombreCompleto)})"
            } else {
                "geo:0,0?q=${Uri.encode(cliente.direccionNegocio + ", " + cliente.distrito)}"
            }
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
        },
        shape = RoundedCornerShape(24.dp)
    ) { Text("Mapa", color = BrandNavy) }
}

@Composable
private fun RutaPanel(clientes: List<ClientePreaprobado>, onMapa: @Composable (ClientePreaprobado) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Ruta diaria", fontWeight = FontWeight.Bold, color = Ink, fontSize = 22.sp)
            Text("Abre cada parada en tu aplicacion de mapas.", color = SecondaryInk, modifier = Modifier.padding(bottom = 12.dp))
        }
        items(clientes.filter { it.latNegocio != null }, key = { it.id }) { cliente ->
            Surface(shape = RoundedCornerShape(16.dp), color = FieldBackground) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, tint = segmentoColor(cliente.segmento))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(cliente.nombreCompleto, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text(cliente.direccionNegocio, fontSize = 12.sp, color = SecondaryInk)
                    }
                    onMapa(cliente)
                }
            }
        }
    }
}

@Composable
private fun HistorialPanel(visitas: List<VisitaHistorial>) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Historial de visitas", fontWeight = FontWeight.Bold, color = Ink, fontSize = 22.sp)
            Text("Fichas enviadas y resultados registrados", color = SecondaryInk, modifier = Modifier.padding(bottom = 12.dp))
        }
        if (visitas.isEmpty()) item { EmptyMessage("Aun no hay fichas registradas.") }
        items(visitas, key = { it.id }) {
            Surface(color = FieldBackground, shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(it.nombreCliente, color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("${it.fechaVisita} | ${it.recomendacion.replace('_', ' ')}", color = SecondaryInk, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        SegmentoBadge(it.segmento)
                        Text("${it.scoreFinal}/1000", color = BrandNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FichaCampoScreen(
    token: String,
    creditoId: String,
    navController: NavHostController,
    viewModel: FuerzaVentasViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val cliente = viewModel.cliente(creditoId)
    if (cliente == null) {
        LaunchedEffect(token) { if (state.cartera.isEmpty()) viewModel.cargar(token) }
        EmptyMessage("Cargando informacion del candidato...")
        return
    }
    var ficha by remember(cliente.id) { mutableStateOf(FichaCampo(montoPropuesto = cliente.montoHipotesis)) }
    val (campo, propuesta) = viewModel.calcular(cliente, ficha)
    val ventasMensuales = ventasEstimadas(ficha.ventasDiariasRango)
    val alertaConsistencia = cliente.ingresoPromedio > 0 &&
        kotlin.math.abs(ventasMensuales - cliente.ingresoPromedio) / cliente.ingresoPromedio > .40
    val cuota = ficha.montoPropuesto * ScoringCampo.factorCuota(ficha.plazoMeses.coerceAtLeast(1))
    val requiereMotivo = campo.descalificado && ficha.observaciones.isBlank() &&
        (ficha.negocioVerificado || ficha.motivoNoVerificado.isBlank())

    Scaffold(
        containerColor = Color.White,
        topBar = {
            SalesHeader("Ficha de campo", cliente.nombreCompleto, onLogout = {}, onBack = { navController.popBackStack() })
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { EncabezadoFicha(cliente) }
            item {
                FormSection("F1 | Verificacion del negocio", "${campo.ptsF1}/60 pts") {
                    ChoiceRow("Negocio verificado", ficha.negocioVerificado, { ficha = ficha.copy(negocioVerificado = it) }, "Si", "No")
                    if (!ficha.negocioVerificado) {
                        OpcionFila("Motivo", ficha.motivoNoVerificado, listOf(
                            "No encontrado" to "no_encontrado",
                            "Direccion incorrecta" to "direccion_incorrecta",
                            "Cerrado" to "cerrado_definitivamente"
                        )) { ficha = ficha.copy(motivoNoVerificado = it) }
                    } else {
                        OpcionFila("Antiguedad", ficha.antiguedadNegocio, listOf("< 1 ano" to "menos_1_anio", "1-3 anos" to "1_a_3_anios", "> 3 anos" to "mas_3_anios")) { ficha = ficha.copy(antiguedadNegocio = it) }
                        OpcionFila("Local", ficha.tenenciaLocal, listOf("Sin contrato" to "alquilado_sin_contrato", "Con contrato" to "alquilado_con_contrato", "Propio" to "propio")) { ficha = ficha.copy(tenenciaLocal = it) }
                    }
                }
            }
            item {
                FormSection("F2 | Capacidad de pago real", "${campo.ptsF2}/60 pts") {
                    OpcionFila("Ventas diarias", ficha.ventasDiariasRango, listOf("< S/50" to "menos_50", "S/50-150" to "50_a_150", "S/151-300" to "151_a_300", "> S/300" to "mas_300")) { ficha = ficha.copy(ventasDiariasRango = it) }
                    OpcionFila("Gastos fijos", ficha.ratioGastos, listOf("> 80%" to "mas_80pct", "50-80%" to "50_a_80pct", "< 50%" to "menos_50pct")) { ficha = ficha.copy(ratioGastos = it) }
                    if (alertaConsistencia) {
                        AlertText("Las ventas estimadas difieren mas del 40% del ingreso de cuenta. Registra una explicacion.")
                        OutlinedTextField(
                            ficha.obsInconsistencia,
                            { ficha = ficha.copy(obsInconsistencia = it) },
                            label = { Text("Explicacion del cliente") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item {
                FormSection("F3 | Deuda informal", "${campo.ptsF3} pts") {
                    OpcionFila("Prestamos", ficha.tieneDeudaInformal, listOf("Significativa" to "si_significativa", "Menor" to "si_menor", "No" to "no")) { ficha = ficha.copy(tieneDeudaInformal = it) }
                    OpcionFila("Pandero / junta", ficha.participaPandero, listOf("Cuota mayor" to "si_mayor_cuota", "Cuota menor" to "si_menor_cuota", "No" to "no")) { ficha = ficha.copy(participaPandero = it) }
                }
            }
            item {
                FormSection("F4 | Activos y respaldo", "${campo.ptsF4}/40 pts") {
                    OpcionFila("Stock visible", ficha.stockVisible, listOf("Escaso" to "escaso", "Moderado" to "moderado", "Abundante" to "abundante")) { ficha = ficha.copy(stockVisible = it) }
                    OpcionFila("Activos hogar", ficha.activosHogar, listOf("Ninguno" to "ninguno", "Al menos uno" to "al_menos_uno")) { ficha = ficha.copy(activosHogar = it) }
                }
            }
            item {
                FormSection("F5 | Caracter del cliente", if (ficha.caracterResultado == "veto") "VETO" else "Revision") {
                    OpcionFila("Resultado", ficha.caracterResultado, listOf("Sin penalidad" to "sin_penalidad", "Alerta" to "alerta", "VETO" to "veto")) { ficha = ficha.copy(caracterResultado = it) }
                    if (campo.descalificado || ficha.caracterResultado == "alerta") {
                        OutlinedTextField(
                            ficha.observaciones,
                            { ficha = ficha.copy(observaciones = it) },
                            label = { Text("Observaciones obligatorias para veto/rechazo") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item { ResumenFicha(campo, propuesta) }
            if (!campo.descalificado && propuesta.segmento != "NO_APLICA") {
                item {
                    FormSection("Propuesta del asesor", "Cuota S/ ${money(cuota)}") {
                        OutlinedTextField(
                            value = if (ficha.montoPropuesto == 0.0) "" else ficha.montoPropuesto.toString(),
                            onValueChange = { ficha = ficha.copy(montoPropuesto = it.toDoubleOrNull() ?: 0.0) },
                            label = { Text("Monto propuesto (max. S/ ${money(propuesta.montoMaximo)})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OpcionFila("Plazo", ficha.plazoMeses.toString(), (1..propuesta.plazoMaximo).map { "$it meses" to "$it" }) {
                            ficha = ficha.copy(plazoMeses = it.toInt())
                        }
                        OpcionFila("Recomendacion", ficha.recomendacion, listOf("Aprobar" to "aprobar", "Monto reducido" to "aprobar_monto_reducido", "Elevar comite" to "elevar_comite", "Rechazar" to "rechazar")) {
                            ficha = ficha.copy(recomendacion = it)
                        }
                    }
                }
            }
            item {
                val fueraDelMaximo = !campo.descalificado && ficha.montoPropuesto > propuesta.montoMaximo
                if (fueraDelMaximo) AlertText("El monto propuesto supera el maximo permitido.")
                Button(
                    onClick = {
                        viewModel.enviar(
                            token,
                            cliente,
                            ficha.copy(ingresoConsistente = !alertaConsistencia),
                        ) { navController.popBackStack() }
                    },
                    enabled = !state.enviando && !requiereMotivo && !fueraDelMaximo,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (campo.descalificado) Error else BrandNavy),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    if (state.enviando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text(if (campo.descalificado) "Confirmar descalificacion" else "Enviar al comite", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EncabezadoFicha(cliente: ClientePreaprobado) {
    Card(colors = CardDefaults.cardColors(containerColor = BrandNavy), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Hipotesis precargada", color = Color.White.copy(alpha = .72f))
                SegmentoBadge(cliente.segmento)
            }
            Text("S/ ${money(cliente.montoHipotesis)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text("Score transaccional ${cliente.scoreTransaccional}/800 | Ingreso ref. S/ ${money(cliente.ingresoPromedio)}", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ResumenFicha(campo: ResultadoScoreCampo, propuesta: PropuestaCredito) {
    Surface(color = if (campo.descalificado) Error.copy(alpha = .08f) else BrandTeal.copy(alpha = .08f), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (campo.descalificado) "Descalificacion inmediata" else "Resumen calculado", fontWeight = FontWeight.Bold, color = if (campo.descalificado) Error else Ink)
            if (campo.descalificado) Text(campo.motivo, color = Error)
            else {
                Text("Score campo: ${campo.scoreCampo}/200 | Score final: ${propuesta.scoreFinal}/1000", color = Ink)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SegmentoBadge(propuesta.segmento)
                    Text("Maximo S/ ${money(propuesta.montoMaximo)}", color = BrandNavy, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FormSection(title: String, score: String, content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Divider), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold)
                Text(score, color = BrandTeal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            HorizontalDivider(color = Divider)
            content()
        }
    }
}

@Composable
private fun OpcionFila(label: String, selected: String, choices: List<Pair<String, String>>, onSelected: (String) -> Unit) {
    Text(label, color = SecondaryInk, fontSize = 12.sp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        choices.forEach { (text, value) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelected(value) },
                label = { Text(text, fontSize = 10.sp) }
            )
        }
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onSelected: (Boolean) -> Unit, positive: String, negative: String) {
    Text(label, color = SecondaryInk, fontSize = 12.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected, { onSelected(true) }, { Text(positive) })
        FilterChip(!selected, { onSelected(false) }, { Text(negative) })
    }
}

@Composable
private fun SegmentoBadge(segmento: String) {
    Surface(color = segmentoColor(segmento), shape = RoundedCornerShape(20.dp)) {
        Text(segmento.replace('_', ' '), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(label, color = SecondaryInk, fontSize = 10.sp)
        Text(value, color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun AlertText(message: String) {
    Surface(color = BrandAmber.copy(alpha = .14f), shape = RoundedCornerShape(12.dp)) {
        Text(message, color = Ink, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
    }
}

@Composable
private fun EmptyMessage(message: String) {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
        Text(message, color = SecondaryInk)
    }
}

private fun segmentoColor(segmento: String): Color = when (segmento) {
    "PREMIER" -> Success
    "ESTANDAR" -> BrandTeal
    "BASICO" -> BrandAmber
    else -> Error
}

private fun ventasEstimadas(rango: String): Double = when (rango) {
    "mas_300" -> 350.0 * 26
    "151_a_300" -> 225.0 * 26
    "50_a_150" -> 100.0 * 26
    else -> 40.0 * 26
}

private fun money(amount: Double): String = "%,.2f".format(amount)

@Composable
fun NuevaSolicitudScreen(
    token: String,
    navController: NavHostController,
    viewModel: FuerzaVentasViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var dniBusqueda by remember { mutableStateOf("") }
    var form by remember { mutableStateOf(com.example.appbanco_s8.data.model.NuevaSolicitudForm()) }

    LaunchedEffect(state.clienteBuscado) {
        state.clienteBuscado?.let { cliente ->
            if (cliente.encontrado) {
                form = form.copy(
                    nombres = cliente.nombres,
                    apellidos = cliente.apellidos,
                    dni = cliente.dni,
                    telefono = cliente.telefono,
                    email = cliente.email
                )
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            SalesHeader(
                "Nueva Solicitud", 
                "Registrar cliente", 
                onLogout = {}, 
                onBack = { 
                    viewModel.limpiarBusqueda()
                    navController.popBackStack() 
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                FormSection("Búsqueda por DNI", "Verifica si el cliente aplica a un crédito") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = dniBusqueda,
                            onValueChange = { dniBusqueda = it.take(8) },
                            label = { Text("DNI") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        Button(
                            onClick = { viewModel.buscarPorDni(token, dniBusqueda) },
                            enabled = dniBusqueda.length >= 8 && !state.buscandoCliente,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(56.dp).padding(top = 8.dp)
                        ) {
                            if (state.buscandoCliente) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Buscar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (state.error != null) {
                item {
                    Surface(
                        color = Error.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ErrorOutline, null, tint = Error)
                            Spacer(Modifier.width(8.dp))
                            Text(state.error ?: "", color = Error, fontSize = 14.sp)
                        }
                    }
                }
            }

            state.clienteBuscado?.let { cliente ->
                item {
                    if (cliente.encontrado) {
                        Surface(
                            color = FieldBackground,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(cliente.nombreCompleto, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Ingreso Promedio: S/ %,.2f".format(cliente.ingresoPromedio), color = SecondaryInk, fontSize = 13.sp)
                                Text("Score: ${cliente.score} (${cliente.segmento})", color = SecondaryInk, fontSize = 13.sp)
                                
                                Spacer(Modifier.height(12.dp))
                                
                                if (cliente.tienePrestamo) {
                                    Surface(color = Warning.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                        Text("El cliente ya tiene un préstamo activo. No es posible generar otra solicitud.", 
                                            color = Ink, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                                    }
                                } else if (cliente.tieneSolicitudPendiente) {
                                    Surface(color = Warning.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                        Text("El cliente ya tiene una solicitud pendiente de evaluación.", 
                                            color = Ink, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                                    }
                                } else if (cliente.montoMaximoElegible > 0) {
                                    Surface(color = Success.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                                        Text("Límite aprobado: S/ %,.2f".format(cliente.montoMaximoElegible), 
                                            color = Success, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(10.dp))
                                    }
                                } else {
                                    Surface(color = Error.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                                        Text("El cliente no califica para un crédito en este momento.", 
                                            color = Error, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = Warning.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Info, null, tint = Warning)
                                Spacer(Modifier.width(8.dp))
                                Text(cliente.mensaje, color = Ink, fontSize = 14.sp)
                            }
                        }
                    }
                }

                if (cliente.puedeAplicar) {
                    item {
                        FormSection("Datos del Cliente", "Verifica la información de contacto") {
                            OutlinedTextField(form.nombres, { form = form.copy(nombres = it) }, label = { Text("Nombres") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                            OutlinedTextField(form.apellidos, { form = form.copy(apellidos = it) }, label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                            OutlinedTextField(form.dni, { form = form.copy(dni = it) }, label = { Text("DNI") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                            OutlinedTextField(form.telefono, { form = form.copy(telefono = it) }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(form.email, { form = form.copy(email = it) }, label = { Text("Email (para vincular cuenta)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                        }
                    }
                    item {
                        FormSection("Condiciones del Crédito", "Monto máximo: S/ %,.2f".format(cliente.montoMaximoElegible)) {
                            OutlinedTextField(
                                value = if (form.montoSolicitado == 0.0) "" else form.montoSolicitado.toString(),
                                onValueChange = { 
                                    val monto = it.toDoubleOrNull() ?: 0.0
                                    form = form.copy(montoSolicitado = monto) 
                                },
                                label = { Text("Monto Solicitado (S/)") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = form.montoSolicitado > cliente.montoMaximoElegible
                            )
                            if (form.montoSolicitado > cliente.montoMaximoElegible) {
                                Text("El monto excede el límite permitido", color = Error, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
                            }
                            
                            OpcionFila("Plazo", form.plazoMeses.toString(), listOf("6 meses" to "6", "12 meses" to "12", "18 meses" to "18", "24 meses" to "24")) {
                                form = form.copy(plazoMeses = it.toInt())
                            }
                            OutlinedTextField(form.recomendacion, { form = form.copy(recomendacion = it) }, label = { Text("Recomendación") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(form.observaciones, { form = form.copy(observaciones = it) }, label = { Text("Observaciones adicionales") }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    item {
                        val esValido = form.nombres.isNotBlank() && form.apellidos.isNotBlank() && 
                                       form.dni.isNotBlank() && form.montoSolicitado > 0 &&
                                       form.montoSolicitado <= cliente.montoMaximoElegible
                        
                        Button(
                            onClick = {
                                viewModel.enviarNuevaSolicitud(token, form) { 
                                    viewModel.limpiarBusqueda()
                                    navController.popBackStack() 
                                }
                            },
                            enabled = !state.enviando && esValido,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                            shape = RoundedCornerShape(28.dp)
                        ) {
                            if (state.enviando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            else Text("Enviar Solicitud", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
