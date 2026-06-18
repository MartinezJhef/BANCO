package com.example.appbanco_s8.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditScore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.Prestamo
import com.example.appbanco_s8.ui.theme.BrandAqua
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Divider
import com.example.appbanco_s8.ui.theme.FieldBackground
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import com.example.appbanco_s8.ui.theme.Success
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import com.example.appbanco_s8.ui.viewmodel.PrestamoViewModel

@Composable
fun PrestamoScreen(
    token: String,
    navController: NavHostController,
    viewModel: PrestamoViewModel = viewModel()
) {
    val state by viewModel.prestamos.collectAsStateWithLifecycle()
    LaunchedEffect(token) { viewModel.cargarPrestamos(token) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(com.example.appbanco_s8.navigation.Screen.SolicitudCliente.route) },
                containerColor = BrandNavy,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, "Solicitar Crédito")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
        ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandNavy)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(
                "Mis Préstamos",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Gestiona tus créditos activos",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        }

        when (val currentState = state) {
            is DataUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandTeal)
                }
            }
            is DataUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = SecondaryInk,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            currentState.mensaje,
                            color = SecondaryInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            is DataUiState.Success -> {
                if (currentState.data.isEmpty()) {
                    EmptyPrestamoState()
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(currentState.data, key = { it.id }) { prestamo ->
                            PrestamoCard(prestamo)
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun EmptyPrestamoState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(40.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = FieldBackground,
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.CreditScore,
                        contentDescription = null,
                        tint = BrandTeal,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Sin préstamos activos",
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Aún no tienes créditos vigentes.\nCuando tu solicitud sea aprobada,\naparecerá aquí.",
                color = SecondaryInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun PrestamoCard(prestamo: Prestamo) {
    val progress by animateFloatAsState(
        targetValue = prestamo.progreso(),
        animationSpec = tween(durationMillis = 1000),
        label = "progress"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column {
            // Header with gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandNavy)
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                prestamo.tipo,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                prestamo.numeroEnmascarado,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                        EstadoBadge()
                    }
                }
            }

            // Progress Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Progress
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressArc(
                        progress = progress,
                        modifier = Modifier.size(100.dp)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${(progress * 100).toInt()}%",
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            "pagado",
                            color = SecondaryInk,
                            fontSize = 10.sp
                        )
                    }
                }

                // Amounts
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Capital total", color = SecondaryInk, fontSize = 11.sp)
                        Text(
                            "S/ ${formatMoney(prestamo.capitalTotal)}",
                            color = Ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Saldo pendiente", color = SecondaryInk, fontSize = 11.sp)
                        Text(
                            "S/ ${formatMoney(prestamo.capitalPendiente)}",
                            color = BrandTeal,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            HorizontalDivider(color = Divider)

            // Cuota actual
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Próxima cuota",
                    color = SecondaryInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Cuota ${prestamo.cuotaNumero} de ${prestamo.cuotasTotal}",
                            color = Ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = SecondaryInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Vence: ${prestamo.fechaLimite}",
                                color = SecondaryInk,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandNavy
                    ) {
                        Text(
                            "S/ ${formatMoney(prestamo.totalCuota())}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Desglose de cuota
                Surface(
                    color = FieldBackground,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Desglose de cuota",
                            color = Ink,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        DesgloseFila(
                            Icons.Outlined.AccountBalance,
                            "Capital",
                            "S/ ${formatMoney(prestamo.capitalCuota)}",
                            BrandNavy
                        )
                        DesgloseFila(
                            Icons.Outlined.Payments,
                            "Intereses",
                            "S/ ${formatMoney(prestamo.interesesCuota)}",
                            BrandTeal
                        )
                        DesgloseFila(
                            Icons.Outlined.Schedule,
                            "Seguros",
                            "S/ ${formatMoney(prestamo.segurosCuota)}",
                            BrandAqua
                        )
                        HorizontalDivider(color = Divider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Total cuota",
                                color = Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                "S/ ${formatMoney(prestamo.totalCuota())}",
                                color = BrandNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Timeline de cuotas
            Surface(
                color = FieldBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = Success,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${prestamo.cuotaNumero - 1} cuotas pagadas",
                            color = Success,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        "${prestamo.cuotasTotal - prestamo.cuotaNumero + 1} restantes",
                        color = SecondaryInk,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularProgressArc(progress: Float, modifier: Modifier = Modifier) {
    val trackColor = FieldBackground
    val progressColor = BrandTeal

    Canvas(modifier = modifier) {
        val strokeWidth = 10.dp.toPx()
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

        // Track
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Progress
        drawArc(
            color = progressColor,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun EstadoBadge() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Success.copy(alpha = 0.2f)
    ) {
        Text(
            "Al día",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun DesgloseFila(icon: ImageVector, label: String, value: String, iconColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(15.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(label, color = SecondaryInk, fontSize = 13.sp)
        }
        Text(value, color = Ink, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}

private fun formatMoney(amount: Double): String = "%,.2f".format(amount)
