package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.appbanco_s8.navigation.Screen
import com.example.appbanco_s8.ui.components.CajaLogo
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.FieldBackground
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk

@Composable
fun PerfilScreen(token: String, navController: NavHostController) {
    Column(Modifier.fillMaxSize().background(Color.White).padding(20.dp)) {
        CajaLogo(size = 48.dp)
        Spacer(Modifier.height(18.dp))
        Text("Mi perfil", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Seguridad de la banca digital", color = SecondaryInk, fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Surface(color = FieldBackground, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Seguridad", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Actualiza tus credenciales para proteger tus operaciones.", color = SecondaryInk, fontSize = 13.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { navController.navigate(Screen.CambioPassword.route) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                ) { Text("Cambiar contraseña", fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(18.dp))
        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp)
        ) { Text("Volver", color = BrandNavy) }
    }
}
