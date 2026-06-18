package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appbanco_s8.data.model.NotificacionCliente
import com.example.appbanco_s8.ui.theme.*
import com.example.appbanco_s8.ui.viewmodel.DataUiState
import com.example.appbanco_s8.ui.viewmodel.NotificaViewModel

@Composable
fun NotificaScreen(
    token: String, 
    navController: NavHostController,
    viewModel: NotificaViewModel = viewModel()
) {
    val state by viewModel.notificaciones.collectAsStateWithLifecycle()
    
    LaunchedEffect(token) {
        viewModel.cargarNotificaciones(token)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandNavy)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Centro de mensajes",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menú",
                    tint = Color.White
                )
            }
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
                            Icons.Outlined.ErrorOutline,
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
                    EmptyNotificacionesState()
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val (noLeidas, leidas) = currentState.data.partition { !it.leido }
                        
                        if (noLeidas.isNotEmpty()) {
                            item {
                                Text(
                                    "Nuevas",
                                    color = BrandNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }
                            items(noLeidas, key = { it.id }) { notif ->
                                NotificacionItem(
                                    notificacion = notif,
                                    onClick = { viewModel.marcarComoLeida(token, notif.id) }
                                )
                            }
                        }
                        
                        if (leidas.isNotEmpty()) {
                            item {
                                Text(
                                    "Anteriores",
                                    color = SecondaryInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).padding(top = if (noLeidas.isNotEmpty()) 16.dp else 0.dp)
                                )
                            }
                            items(leidas, key = { it.id }) { notif ->
                                NotificacionItem(
                                    notificacion = notif,
                                    onClick = { } // Ya leída
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNotificacionesState() {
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
                        Icons.Outlined.NotificationsOff,
                        contentDescription = null,
                        tint = BrandTeal,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Sin notificaciones",
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "No tienes mensajes ni alertas en este momento.",
                color = SecondaryInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NotificacionItem(
    notificacion: NotificacionCliente,
    onClick: () -> Unit
) {
    val isUnread = !notificacion.leido
    
    val (icon, colorBg, colorIcon) = when (notificacion.tipo) {
        "credito_aprobado" -> Triple(Icons.Outlined.CheckCircle, Success.copy(alpha = 0.1f), Success)
        "credito_rechazado" -> Triple(Icons.Outlined.Cancel, Error.copy(alpha = 0.1f), Error)
        else -> Triple(Icons.Outlined.Notifications, BrandAqua.copy(alpha = 0.1f), BrandAqua)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(if (isUnread) FieldBackground else Color.White)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colorBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colorIcon)
        }
        
        Spacer(Modifier.width(16.dp))
        
        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    notificacion.titulo,
                    color = Ink,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                if (isUnread) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp, start = 8.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BrandCoral)
                    )
                }
            }
            
            Spacer(Modifier.height(4.dp))
            
            Text(
                notificacion.mensaje,
                color = if (isUnread) Ink.copy(alpha = 0.8f) else SecondaryInk,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            
            if (notificacion.monto > 0) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandNavy.copy(alpha = 0.05f)
                ) {
                    Text(
                        "Monto: S/ %,.2f".format(notificacion.monto),
                        color = BrandNavy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(Modifier.height(8.dp))
            
            // Simple date formatting assuming ISO string
            val dateStr = notificacion.createdAt.take(10)
            Text(
                dateStr,
                color = SecondaryInk.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
    HorizontalDivider(color = Divider, thickness = 0.5.dp, modifier = Modifier.padding(start = 84.dp))
}