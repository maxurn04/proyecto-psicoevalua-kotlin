package com.example.proyectoappsmoviles.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.proyectoappsmoviles.data.model.AplicacionDTO
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel

@Composable
fun DetalleEvaluacion(
    aplicacion: AplicacionDTO,
    viewModel: PsicologoViewModel,
    onGuardado: () -> Unit,
    onVolver: () -> Unit
) {
    val aplicacionActual by viewModel.aplicacionSeleccionada.collectAsState()
    val listaRespuestas by viewModel.respuestasAplicacion.collectAsState()
    val puntajeDetalle by viewModel.puntajeAplicacion.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val datos = aplicacionActual ?: aplicacion
    var estadoActual by remember(datos.id) { mutableStateOf(datos.estado) }
    var mensajeLocal by remember { mutableStateOf("") }
    var mensObservacion by remember(datos.id) { mutableStateOf(datos.observacion ?: "") }

    LaunchedEffect(aplicacion.id) {
        viewModel.cargarDetalleAplicacion(aplicacion.id)
    }

    val colorRojo = Color(0xFF832A2D)
    val colorRosa = Color(0xFFFBECEC)
    val colorAmarillo = Color(0xFFFBE8C5)

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onVolver,
                    colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                ) {
                    Text("Volver", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Detalle de Formulario",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorRosa)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Estudiante: ${datos.estudianteIdentificador}",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorRojo
                    )
                    Text(text = "Curso: ${datos.estudianteCurso}", color = Color.DarkGray)
                    Text(text = "Instrumento: ${datos.instrumentoNombre}", color = Color.DarkGray)
                    Text(text = "Codigo de Ingreso: ${datos.pin}", color = Color.DarkGray)
                    Text(text = "Estado actual: $estadoActual", color = Color.DarkGray)
                    Text(
                        text = "Puntaje de prueba: ${puntajeDetalle?.puntajeTotal ?: datos.puntaje ?: 0} pts",
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorAmarillo)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Criterio profesional exclusivo",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "Este resultado es referencial y no constituye un diagnóstico clínico automático. La interpretación corresponde exclusivamente al psicólogo PIE.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Respuestas del estudiante:",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (isLoading && listaRespuestas.isEmpty()) {
                CircularProgressIndicator(
                    color = colorRojo,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    if (listaRespuestas.isEmpty()) {
                        item {
                            Text(text = "Sin respuestas registradas aún.", color = Color.Gray)
                        }
                    } else {
                        items(listaRespuestas) { resp ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "${resp.ordenPregunta}. ${resp.textoPregunta}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Respuesta: ${resp.textoOpcion} (${resp.valorOpcion} pts)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colorRojo
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = mensObservacion,
                onValueChange = { mensObservacion = it },
                label = { Text("Observacion") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { estadoActual = "FINALIZADA" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estadoActual == "FINALIZADA") colorRojo else Color.LightGray
                    )
                ) {
                    Text(
                        "Finalizada",
                        color = if (estadoActual == "FINALIZADA") Color.White else Color.DarkGray
                    )
                }
                Button(
                    onClick = { estadoActual = "REVISADA" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estadoActual == "REVISADA") colorRojo else Color.LightGray
                    )
                ) {
                    Text(
                        "Revisada",
                        color = if (estadoActual == "REVISADA") Color.White else Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (mensObservacion.isNotBlank()) {
                        viewModel.guardarObservacion(datos.id, mensObservacion.trim(), estadoActual) {
                            onGuardado()
                        }
                    } else {
                        mensajeLocal = "Ingresa una observación antes de guardar"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
            ) {
                Text("Guardar observación y estado", color = Color.White)
            }

            val mensajeMostrar = errorMessage ?: mensajeLocal
            if (mensajeMostrar.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = mensajeMostrar, color = colorRojo)
            }
        }
    }
}
