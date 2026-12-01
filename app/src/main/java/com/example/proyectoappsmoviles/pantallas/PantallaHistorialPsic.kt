package com.example.proyectoappsmoviles.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.proyectoappsmoviles.data.model.AplicacionDTO
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel

@Composable
fun PantallaHistorialPsicologo(
    viewModel: PsicologoViewModel,
    onRevisarAplicacion: (AplicacionDTO) -> Unit
) {
    val listaAplicaciones by viewModel.aplicaciones.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val colorRojo = Color(0xFF832A2D)

    LaunchedEffect(Unit) {
        viewModel.cargarAplicaciones()
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Historial y Revisión de Estudiantes",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.cargarAplicaciones() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar Historial")
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (isLoading && listaAplicaciones.isEmpty()) {
            CircularProgressIndicator(
                color = colorRojo,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(listaAplicaciones) { app ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Estudiante: ${app.estudianteIdentificador}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(text = app.instrumentoNombre)
                            Text(text = "Curso: ${app.estudianteCurso} - PIN: ${app.pin}")
                            Text(text = "Estado: ${app.estado} - Puntaje: ${app.puntaje ?: 0}")
                            if (!app.observacion.isNullOrEmpty()) {
                                Text(text = "Observación: ${app.observacion}")
                            } else {
                                Text(text = "Observación: Pendiente de revisión")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onRevisarAplicacion(app) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                                ) {
                                    Text("Revisar detalle", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
