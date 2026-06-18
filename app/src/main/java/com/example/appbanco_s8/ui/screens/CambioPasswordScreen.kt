package com.example.appbanco_s8.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appbanco_s8.ui.viewmodel.CambioPasswordUiState
import com.example.appbanco_s8.ui.viewmodel.CambioPasswordViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CambioPasswordScreen(
    email: String,
    onBack: () -> Unit,
    viewModel: CambioPasswordViewModel = viewModel()
) {
    var passwordActual by remember { mutableStateOf("") }
    var passwordNueva by remember { mutableStateOf("") }
    var passwordConfirmacion by remember { mutableStateOf("") }

    var verActual by remember { mutableStateOf(false) }
    var verNueva by remember { mutableStateOf(false) }
    var verConfirmacion by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is CambioPasswordUiState.Success -> {
                snackbarHostState.showSnackbar("Contraseña actualizada correctamente")
                passwordActual = ""
                passwordNueva = ""
                passwordConfirmacion = ""
                viewModel.limpiarEstado()
                onBack()
            }

            is CambioPasswordUiState.Error -> {
                snackbarHostState.showSnackbar(state.mensaje)
                viewModel.limpiarEstado()
            }

            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text("Cambiar contraseña")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(PaddingValues(horizontal = 20.dp, vertical = 16.dp)),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Por seguridad, primero verificaremos tu contraseña actual.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            PasswordField(
                value = passwordActual,
                onValueChange = { passwordActual = it },
                label = "Contraseña actual",
                visible = verActual,
                onToggleVisibility = { verActual = !verActual }
            )

            Spacer(modifier = Modifier.height(14.dp))

            PasswordField(
                value = passwordNueva,
                onValueChange = { passwordNueva = it },
                label = "Nueva contraseña",
                visible = verNueva,
                onToggleVisibility = { verNueva = !verNueva }
            )

            Spacer(modifier = Modifier.height(14.dp))

            PasswordField(
                value = passwordConfirmacion,
                onValueChange = { passwordConfirmacion = it },
                label = "Confirmar nueva contraseña",
                visible = verConfirmacion,
                onToggleVisibility = { verConfirmacion = !verConfirmacion }
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    viewModel.cambiarPassword(
                        email = email,
                        passwordActual = passwordActual,
                        passwordNueva = passwordNueva,
                        passwordConfirmacion = passwordConfirmacion
                    )
                },
                enabled = uiState !is CambioPasswordUiState.Loading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                if (uiState is CambioPasswordUiState.Loading) {
                    CircularProgressIndicator()
                } else {
                    Text("Actualizar contraseña")
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = if (visible) {
                        "Ocultar contraseña"
                    } else {
                        "Mostrar contraseña"
                    }
                )
            }
        }
    )
}