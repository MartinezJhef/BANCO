package com.example.appbanco_s8.ui.screens

import android.content.Intent
import androidx.core.net.toUri

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.BrandTeal
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk

@Composable
fun ContactoScreen(navController: NavHostController) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.White),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            Text("Contacto", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Estamos listos para atenderte", color = SecondaryInk, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
        }
        item {
            ContactCard(Icons.Outlined.SmartToy, "Asistente virtual", "Atención disponible las 24 horas.", "Llamar") {
                context.startActivity(Intent(Intent.ACTION_DIAL))
            }
        }
        item {
            ContactCard(Icons.Outlined.LocationOn, "Puntos de atención", "Consulta oficinas y cajeros cercanos.", "Ubícanos") {
                context.startActivity(Intent(Intent.ACTION_VIEW, "geo:0,0?q=Caja+Arequipa".toUri()))
            }
        }
        item {
            ContactCard(Icons.Outlined.Phone, "Banca por teléfono", "Atención de lunes a sábado de 8:00 a 20:00.", "Llamar") {
                context.startActivity(Intent(Intent.ACTION_DIAL))
            }
        }
    }
}

@Composable
private fun ContactCard(icon: ImageVector, title: String, description: String, action: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, null, tint = BrandTeal, modifier = Modifier.size(34.dp))
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(description, color = SecondaryInk, textAlign = TextAlign.Center, fontSize = 13.sp)
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
            ) { Text(action, fontWeight = FontWeight.Bold) }
        }
    }
}
