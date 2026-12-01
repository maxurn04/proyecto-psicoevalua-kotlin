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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyectoappsmoviles.data.model.InstrumentoDTO
import com.example.proyectoappsmoviles.data.model.InstrumentoRequest
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel

@Composable
fun CatalogoInstrumentos(
    viewModel: PsicologoViewModel,
    onSeleccionarInstrumento: (String) -> Unit
) {
    val colorRojo = Color(0xFF832A2D)
    val colorRosa = Color(0xFFE5C1C5)
    val colorVerde = Color(0xFFBCE3D8)
    val colorAmarillo = Color(0xFFFBE8C5)

    val listaInstrumentos by viewModel.instrumentos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var instrumentoEditar by remember { mutableStateOf<InstrumentoDTO?>(null) }

    LaunchedEffect(Unit) {
        viewModel.cargarInstrumentos()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Catálogo de Instrumentos",
                style = MaterialTheme.typography.titleLarge
            )
            Button(
                onClick = {
                    instrumentoEditar = null
                    mostrarFormulario = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
            ) {
                Text("Nuevo", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorAmarillo)
        ) {
            Column(modifier = Modifier.padding(7.dp)) {
                Text(
                    text = "Marco de uso ético PIE",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.DarkGray
                )
                Text(
                    text = "Solo se aplican pruebas simuladas o debidamente autorizadas. Las pruebas con derechos protegidos no pueden ser utilizadas sin licencia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading && listaInstrumentos.isEmpty()) {
            CircularProgressIndicator(
                color = colorRojo,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(listaInstrumentos) { inst ->
                    val autorizada = inst.estado == "DISPONIBLE"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = inst.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorRojo,
                                    modifier = Modifier.weight(1f)
                                )
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (autorizada) colorVerde else colorRosa
                                    )
                                ) {
                                    Text(
                                        text = inst.estado,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = if (autorizada) Color.DarkGray else colorRojo
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Tipo: ${inst.tipo}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Finalidad: ${inst.descripcion ?: ""}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Nivel: ${inst.rangoEdad ?: "-"} | Tiempo: ${inst.tiempoEstimadoMin ?: 0} min",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(text = "Instrucciones: ${inst.instrucciones ?: ""}", style = MaterialTheme.typography.bodySmall)

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (autorizada) {
                                    Button(
                                        onClick = { onSeleccionarInstrumento(inst.nombre) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                                    ) {
                                        Text("Seleccionar", color = Color.White)
                                    }
                                } else {
                                    Button(
                                        onClick = { },
                                        enabled = false,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("No disponible")
                                    }
                                }
                                Button(
                                    onClick = {
                                        instrumentoEditar = inst
                                        mostrarFormulario = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colorRosa)
                                ) {
                                    Text("Editar", color = colorRojo)
                                }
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
    }

    if (mostrarFormulario) {
        InstrumentoDialog(
            instrumentoInicial = instrumentoEditar,
            onDismiss = { mostrarFormulario = false },
            onConfirm = { request ->
                val actual = instrumentoEditar
                if (actual == null) {
                    viewModel.crearInstrumento(request) {
                        mostrarFormulario = false
                    }
                } else {
                    viewModel.actualizarInstrumento(actual.id, request) {
                        mostrarFormulario = false
                    }
                }
            }
        )
    }
}

@Composable
fun InstrumentoDialog(
    instrumentoInicial: InstrumentoDTO?,
    onDismiss: () -> Unit,
    onConfirm: (InstrumentoRequest) -> Unit
) {
    var nombre by remember { mutableStateOf(instrumentoInicial?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(instrumentoInicial?.descripcion ?: "") }
    var rangoEdad by remember { mutableStateOf(instrumentoInicial?.rangoEdad ?: "") }
    var instrucciones by remember { mutableStateOf(instrumentoInicial?.instrucciones ?: "") }
    var tiempoText by remember { mutableStateOf((instrumentoInicial?.tiempoEstimadoMin ?: 15).toString()) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (instrumentoInicial == null) "Nuevo Instrumento" else "Editar Instrumento") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rangoEdad,
                    onValueChange = { rangoEdad = it },
                    label = { Text("Rango de edad / nivel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = instrucciones,
                    onValueChange = { instrucciones = it },
                    label = { Text("Instrucciones") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tiempoText,
                    onValueChange = { tiempoText = it },
                    label = { Text("Tiempo estimado (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorValidacion?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tiempo = tiempoText.toIntOrNull()
                    if (nombre.isBlank() || tiempo == null) {
                        errorValidacion = "Ingresa un nombre y tiempo válidos."
                    } else {
                        onConfirm(
                            InstrumentoRequest(
                                nombre = nombre.trim(),
                                tipo = instrumentoInicial?.tipo ?: "CUESTIONARIO",
                                descripcion = descripcion.trim(),
                                rangoEdad = rangoEdad.trim(),
                                instrucciones = instrucciones.trim(),
                                tiempoEstimadoMin = tiempo,
                                estado = instrumentoInicial?.estado ?: "DISPONIBLE",
                                preguntas = null
                            )
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
