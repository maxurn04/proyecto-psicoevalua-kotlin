package com.example.proyectoappsmoviles.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.proyectoappsmoviles.data.model.AplicacionDTO
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel

@Composable
fun PanelPsicologo(
    viewModel: PsicologoViewModel,
    onRevisarAplicacion: (AplicacionDTO) -> Unit,
    onCerrarSesion: () -> Unit,
    onIrANuevaEvaluacion: (String) -> Unit
) {
    val listaAplicaciones by viewModel.aplicaciones.collectAsState()
    val listaAuditoria by viewModel.auditoria.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var seccionActual by remember { mutableStateOf("inicio") }

    val colorRojo = Color(0xFF832A2D)
    val colorVerde = Color(0xFFBCE3D8)
    val colorAmarillo = Color(0xFFFBE8C5)
    val colorRosa = Color(0xFFE5C1C5)

    val activas = listaAplicaciones.count { it.estado == "PENDIENTE" || it.estado == "EN_DESARROLLO" }
    val completadas = listaAplicaciones.count { it.estado == "FINALIZADA" || it.estado == "REVISADA" }
    val porRevisar = listaAplicaciones.count { it.estado == "FINALIZADA" }

    LaunchedEffect(Unit) {
        viewModel.cargarAplicaciones()
        viewModel.cargarAuditoria()
    }

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { seccionActual = "inicio" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (seccionActual == "inicio") colorRojo else colorRosa
                    )
                ) {
                    Text(
                        text = "Inicio",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (seccionActual == "inicio") Color.White else colorRojo
                    )
                }
                Button(
                    onClick = { seccionActual = "instrumentos" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (seccionActual == "instrumentos") colorRojo else colorRosa
                    )
                ) {
                    Text(
                        text = "Instrumentos",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (seccionActual == "instrumentos") Color.White else colorRojo
                    )
                }
                Button(
                    onClick = { seccionActual = "historial" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (seccionActual == "historial") colorRojo else colorRosa
                    )
                ) {
                    Text(
                        text = "Historial",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (seccionActual == "historial") Color.White else colorRojo
                    )
                }
                Button(
                    onClick = {
                        seccionActual = "auditoria"
                        viewModel.cargarAuditoria()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (seccionActual == "auditoria") colorRojo else colorRosa
                    )
                ) {
                    Text(
                        text = "Auditoría",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (seccionActual == "auditoria") Color.White else colorRojo
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = com.example.proyectoappsmoviles.R.drawable.pevex),
                    contentDescription = "Logo PsicoEvalúa",
                    modifier = Modifier.size(50.dp)
                )
                Button(
                    onClick = onCerrarSesion,
                    colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                ) {
                    Text(
                        text = "Cerrar Sesion",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (seccionActual == "inicio") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = colorRojo)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "$activas",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Activas",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = colorVerde)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "$completadas",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "Completadas",
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = colorAmarillo)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "$porRevisar",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "Por revisar",
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.cargarAplicaciones() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar Evaluaciones")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Aplicaciones recientes",
                    style = MaterialTheme.typography.titleMedium
                )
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
                                        text = app.estudianteIdentificador,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(text = app.instrumentoNombre)
                                    Text(text = "Curso: ${app.estudianteCurso} - PIN: ${app.pin}")
                                    Text(text = "Estado: ${app.estado} - Puntaje: ${app.puntaje ?: 0}")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { onRevisarAplicacion(app) },
                                        colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                                    ) {
                                        Text("Revisar detalle", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
                errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                }
            } else if (seccionActual == "instrumentos") {
                CatalogoInstrumentos(
                    viewModel = viewModel,
                    onSeleccionarInstrumento = { instrumento ->
                        onIrANuevaEvaluacion(instrumento)
                    }
                )
            } else if (seccionActual == "historial") {
                PantallaHistorialPsicologo(
                    viewModel = viewModel,
                    onRevisarAplicacion = { app ->
                        onRevisarAplicacion(app)
                    }
                )
            } else if (seccionActual == "auditoria") {
                Text(
                    text = "Registro de Auditoría",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.cargarAuditoria() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar Auditoría")
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(listaAuditoria) { reg ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = reg.accion,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colorRojo
                                )
                                Text(text = "Usuario: ${reg.usuarioNombre ?: "Sistema"}")
                                Text(text = "Fecha: ${reg.fechaHora}")
                            }
                        }
                    }
                }
            }
        }
    }
}
