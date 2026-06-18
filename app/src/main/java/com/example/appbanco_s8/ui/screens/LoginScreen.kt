package com.example.appbanco_s8.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appbanco_s8.ui.components.CajaLogo
import com.example.appbanco_s8.ui.components.MountainBackground
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.FieldBackground
import com.example.appbanco_s8.ui.theme.Ink
import com.example.appbanco_s8.ui.theme.SecondaryInk
import com.example.appbanco_s8.ui.viewmodel.AuthUiState
import com.example.appbanco_s8.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    esAppFuerzaVentas: Boolean = false,
    onLoginSuccess: (token: String, email: String) -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var numeroTarjeta by remember { mutableStateOf("") }
    var numeroDocumento by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var tarjetaVisible by remember { mutableStateOf(false) }
    var locationDialog by remember { mutableStateOf(true) }
    var actionInfo by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { locationDialog = false }

    LaunchedEffect(uiState) {
        (uiState as? AuthUiState.Success)?.let { onLoginSuccess(it.token, it.email) }
    }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        MountainBackground(
            Modifier
                .fillMaxWidth()
                .height(245.dp)
                .align(Alignment.BottomCenter)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CajaLogo(size = 56.dp)
                Spacer(Modifier.size(14.dp))
                Text("¡Hola!", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                if (esAppFuerzaVentas) "Acceso para oficiales de crédito" else "Por favor, ingresa tus datos para\ncontinuar",
                color = Ink,
                fontSize = 21.sp,
                lineHeight = 29.sp
            )
            Spacer(Modifier.height(40.dp))
            if (esAppFuerzaVentas) {
                SalesAccessFields(
                    email = email,
                    password = password,
                    visible = visible,
                    onEmail = { email = it; viewModel.resetState() },
                    onPassword = { password = it; viewModel.resetState() },
                    onVisible = { visible = !visible },
                    onDone = { focusManager.clearFocus(); viewModel.login(email, password) }
                )
            } else {
                ClientAccessFields(
                    numeroTarjeta = numeroTarjeta,
                    numeroDocumento = numeroDocumento,
                    tarjetaVisible = tarjetaVisible,
                    onTarjeta = {
                        numeroTarjeta = it.filter(Char::isDigit).take(16)
                        viewModel.resetState()
                    },
                    onDocumento = {
                        numeroDocumento = it.filter(Char::isDigit).take(12)
                        viewModel.resetState()
                    },
                    onToggleTarjeta = { tarjetaVisible = !tarjetaVisible },
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    onDone = { focusManager.clearFocus(); viewModel.loginCliente(numeroTarjeta, numeroDocumento) }
                )
            }

            if (uiState is AuthUiState.Error) {
                Text(
                    (uiState as AuthUiState.Error).mensaje,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    focusManager.clearFocus()
                    if (esAppFuerzaVentas) viewModel.login(email, password)
                    else viewModel.loginCliente(numeroTarjeta, numeroDocumento)
                },
                enabled = uiState !is AuthUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().height(55.dp)
            ) {
                if (uiState is AuthUiState.Loading) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Continuar", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }
            if (!esAppFuerzaVentas) {
                Spacer(Modifier.height(18.dp))
                ClientLegalText()
                Spacer(Modifier.height(10.dp))
                ClientActionBar { actionInfo = it }
                ClaimsBook { actionInfo = "Libro de reclamaciones" }
            }
        }
    }

    if (locationDialog) {
        LocationPermissionDialog(
            onClose = { locationDialog = false },
            onAccept = {
                permissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
        )
    }

    actionInfo?.let { title ->
        AlertDialog(
            onDismissRequest = { actionInfo = null },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text("Esta opción estará disponible cuando el servicio de $title sea habilitado en el backend.") },
            confirmButton = {
                TextButton(onClick = { actionInfo = null }) { Text("Entendido", color = BrandNavy) }
            },
            shape = RoundedCornerShape(26.dp),
            containerColor = Color.White
        )
    }
}

@Composable
private fun SalesAccessFields(
    email: String,
    password: String,
    visible: Boolean,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onVisible: () -> Unit,
    onDone: () -> Unit
) {
    LoginLabel("Correo electrónico")
    AccessField(
        value = email,
        onValueChange = onEmail,
        placeholder = "correo@ejemplo.com",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions.Default
    )
    Spacer(Modifier.height(25.dp))
    LoginLabel("Contraseña")
    AccessField(
        value = password,
        onValueChange = onPassword,
        placeholder = "Escribir contraseña",
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        trailingIcon = {
            IconButton(onClick = onVisible) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = SecondaryInk
                )
            }
        }
    )
}

@Composable
private fun ClientAccessFields(
    numeroTarjeta: String,
    numeroDocumento: String,
    tarjetaVisible: Boolean,
    onTarjeta: (String) -> Unit,
    onDocumento: (String) -> Unit,
    onToggleTarjeta: () -> Unit,
    onNext: () -> Unit,
    onDone: () -> Unit
) {
    LoginLabel("Número de tarjeta de débito")
    AccessField(
        value = numeroTarjeta,
        onValueChange = onTarjeta,
        placeholder = "xxxx-xxxx-xxxx-xxxx",
        visualTransformation = CardNumberVisualTransformation(mask = !tarjetaVisible),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        trailingIcon = {
            IconButton(onClick = onToggleTarjeta) {
                Icon(
                    if (tarjetaVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = null,
                    tint = SecondaryInk
                )
            }
        }
    )
    Spacer(Modifier.height(25.dp))
    LoginLabel("Número de documento")
    AccessField(
        value = numeroDocumento,
        onValueChange = onDocumento,
        placeholder = "Escribir documento",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() })
    )
}

@Composable
private fun LoginLabel(text: String) {
    Text(text, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun AccessField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = SecondaryInk) },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        shape = RoundedCornerShape(26.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = FieldBackground,
            unfocusedContainerColor = FieldBackground,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            cursorColor = BrandNavy
        ),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    )
}

@Composable
private fun ClientLegalText() {
    Text(
        "Consulta las Condiciones de Activación y utilización de nuestras cuentas de atención digital.",
        color = Ink,
        fontSize = 10.sp,
        lineHeight = 13.sp
    )
}

@Composable
private fun ClientActionBar(onAction: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        ClientShortcut(Icons.Outlined.Block, "Bloquear") { onAction("Bloquear tarjeta") }
        ClientShortcut(Icons.Outlined.CardGiftcard, "Beneficios") { onAction("Beneficios") }
        ClientShortcut(Icons.Outlined.Phone, "Contacto") { onAction("Contacto") }
        ClientShortcut(Icons.Outlined.AddCircleOutline, "Otros") { onAction("Otros servicios") }
    }
}

@Composable
private fun ClientShortcut(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(72.dp).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = BrandNavy, modifier = Modifier.size(21.dp))
        Text(label, color = BrandNavy, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ClaimsBook(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(7.dp))
        Text("Libro de reclamaciones", color = BrandNavy, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun LocationPermissionDialog(onClose: () -> Unit, onAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        modifier = Modifier.fillMaxWidth(),
        icon = {
            Box(
                Modifier.size(82.dp).background(Color(0xFFE8F7F9), RoundedCornerShape(40.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.LocationOn, null, tint = BrandNavy, modifier = Modifier.size(48.dp))
            }
        },
        title = {
            Box(Modifier.fillMaxWidth()) {
                IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Outlined.Close, "Cerrar", tint = BrandNavy)
                }
                Text(
                    "Permiso de ubicación",
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(top = 50.dp).align(Alignment.Center)
                )
            }
        },
        text = {
            Text(
                "Caja Arequipa recopila datos de ubicación para habilitar funciones de seguridad y puntos de atención mientras la aplicación está en uso.",
                color = Ink,
                fontSize = 16.sp,
                lineHeight = 23.sp,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                shape = RoundedCornerShape(28.dp)
            ) { Text("Aceptar", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        },
        shape = RoundedCornerShape(32.dp),
        containerColor = Color.White
    )
}

private class CardNumberVisualTransformation(
    private val mask: Boolean
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit).take(16)
        val visible = if (mask && digits.length > 4) {
            "x".repeat(digits.length - 4) + digits.takeLast(4)
        } else {
            digits
        }
        val formatted = visible.chunked(4).joinToString("-")

        return TransformedText(
            AnnotatedString(formatted),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    val safeOffset = offset.coerceIn(0, digits.length)
                    val separatorsBefore = if (safeOffset == 0) 0 else (safeOffset - 1) / 4
                    return (safeOffset + separatorsBefore).coerceAtMost(formatted.length)
                }

                override fun transformedToOriginal(offset: Int): Int {
                    val safeOffset = offset.coerceIn(0, formatted.length)
                    val separatorsBefore = safeOffset / 5
                    return (safeOffset - separatorsBefore).coerceIn(0, digits.length)
                }
            }
        )
    }
}
