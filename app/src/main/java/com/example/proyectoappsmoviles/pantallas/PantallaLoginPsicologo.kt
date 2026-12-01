package com.example.proyectoappsmoviles.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel

@Composable
fun PantallaLoginPsicologo(
    viewModel: PsicologoViewModel,
    onLoginExitoso: (Boolean, String) -> Unit,
    onIrARegistro: () -> Unit,
    onVolver: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mantenerIniciado by remember { mutableStateOf(false) }
    var mensajeLocal by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val colorRojo = Color(0xFF832A2D)
    val colorRosa = Color(0xFFE5C1C5)

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onVolver,
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
            ) {
                Text(
                    text = "Regresar",
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = "Acceso profesional",
                style = MaterialTheme.typography.headlineMedium,
                color = colorRojo
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "Psicólogo/a PIE",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorRojo
                    )
                    Text(text = "Acceso restringido y trazable")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = usuario,
                onValueChange = {
                    usuario = it
                    mensajeLocal = ""
                    viewModel.limpiarError()
                },
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = contrasena,
                onValueChange = {
                    contrasena = it
                    mensajeLocal = ""
                    viewModel.limpiarError()
                },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { mantenerIniciado = !mantenerIniciado },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mantenerIniciado) colorRojo else colorRosa
                )
            ) {
                Text(
                    text = if (mantenerIniciado) "Recordar en este equipo: SÍ" else "Recordar en este equipo: NO",
                    color = if (mantenerIniciado) Color.White else colorRojo
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (isLoading) {
                CircularProgressIndicator(color = colorRojo)
            } else {
                Button(
                    onClick = {
                        if (usuario.isNotBlank() && contrasena.isNotBlank()) {
                            viewModel.login(usuario.trim(), contrasena) { token ->
                                onLoginExitoso(mantenerIniciado, token)
                            }
                        } else {
                            mensajeLocal = "Completa todos los campos"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                ) {
                    Text(
                        text = "Ingresar como profesional",
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onIrARegistro,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrarse!")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "Privacidad institucional",
                        style = MaterialTheme.typography.titleSmall,
                        color = colorRojo
                    )
                    Text(text = "Solo personal autorizado puede revisar respuestas. Toda acción queda registrada.")
                }
            }
            val mensajeMostrar = errorMessage ?: mensajeLocal
            if (mensajeMostrar.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = mensajeMostrar, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
