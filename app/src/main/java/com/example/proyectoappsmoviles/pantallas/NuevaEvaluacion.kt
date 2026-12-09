package com.example.proyectoappsmoviles.pantallas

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyectoappsmoviles.data.model.EstudianteDTO
import com.example.proyectoappsmoviles.datos.Evaluacion
import com.example.proyectoappsmoviles.datos.EvaluacionDao
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel
import kotlinx.coroutines.launch

fun generarPinAcceso(): String {
    val abecedario = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val digitos = "0123456789"
    val c1 = abecedario.random()
    val c2 = abecedario.random()
    val c3 = abecedario.random()
    val n1 = digitos.random()
    val n2 = digitos.random()
    val n3 = digitos.random()
    return "$c1$c2$c3-$n1$n2$n3"
}

@Composable
fun NuevaEvaluacion(
    viewModel: PsicologoViewModel,
    evaluacionDao: EvaluacionDao,
    nombreInstrumento: String = "Cuestionario de adaptación escolar",
    onEvaluacionGuardada: (String, String) -> Unit,
    onVolver: () -> Unit
) {
    val respaldoEstudiantes = remember {
        listOf(
            EstudianteDTO(1L, "Camila Rojas (ficticio)", "EST-001", "3° Básico (ficticio)"),
            EstudianteDTO(2L, "Matías Soto (ficticio)", "EST-002", "5° Básico (ficticio)"),
            EstudianteDTO(3L, "Valentina Díaz (ficticio)", "EST-003", "6° Básico (ficticio)"),
            EstudianteDTO(4L, "Lucas Mora (ficticio)", "EST-004", "8° Básico (ficticio)")
        )
    }

    val estudiantesApi by viewModel.estudiantes.collectAsState()
    val listaEstudiantes = if (estudiantesApi.isNotEmpty()) estudiantesApi else respaldoEstudiantes

    var estudianteFicticio by remember { mutableStateOf(listaEstudiantes.first().nombre) }
    var cursoEstudiante by remember { mutableStateOf(listaEstudiantes.first().cursoFicticio) }
    var idEstudianteDemo by remember { mutableStateOf(listaEstudiantes.first().identificadorFicticio) }
    var mensaje by remember { mutableStateOf("") }
    var mostrarDialogoNuevo by remember { mutableStateOf(false) }
    var expandirEstudiantes by remember { mutableStateOf(false) }
    var expandirFiltroCurso by remember { mutableStateOf(false) }
    val cursosDisponibles = listaEstudiantes.map { it.cursoFicticio }.distinct()
    val estudiantesFiltrados = listaEstudiantes
        .filter { it.cursoFicticio == cursoEstudiante }
        .ifEmpty { listaEstudiantes }
    val scope = rememberCoroutineScope()

    val colorRojo = Color(0xFF832A2D)

    LaunchedEffect(Unit) {
        viewModel.cargarEstudiantes()
    }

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
                    text = "Nuevo formulario",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "INSTRUMENTO SELECCIONADO",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                        Text(
                            text = nombreInstrumento,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Simulado",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorRojo
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = estudianteFicticio,
                onValueChange = { estudianteFicticio = it },
                label = { Text("Nombre Estudiante") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = cursoEstudiante,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Curso") },
                        trailingIcon = { Text("▼") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandirFiltroCurso = true }
                    )
                    DropdownMenu(
                        expanded = expandirFiltroCurso,
                        onDismissRequest = { expandirFiltroCurso = false }
                    ) {
                        cursosDisponibles.forEach { curso ->
                            DropdownMenuItem(
                                text = { Text(curso) },
                                onClick = {
                                    cursoEstudiante = curso
                                    listaEstudiantes.firstOrNull { it.cursoFicticio == curso }?.let { primero ->
                                        estudianteFicticio = primero.nombre
                                        idEstudianteDemo = primero.identificadorFicticio
                                    }
                                    expandirFiltroCurso = false
                                }
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = idEstudianteDemo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("ID Estudiante") },
                        trailingIcon = { Text("▼") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandirEstudiantes = true }
                    )
                    DropdownMenu(
                        expanded = expandirEstudiantes,
                        onDismissRequest = { expandirEstudiantes = false }
                    ) {
                        estudiantesFiltrados.forEach { est ->
                            DropdownMenuItem(
                                text = { Text("${est.identificadorFicticio} - ${est.nombre}") },
                                onClick = {
                                    estudianteFicticio = est.nombre
                                    idEstudianteDemo = est.identificadorFicticio
                                    cursoEstudiante = est.cursoFicticio
                                    expandirEstudiantes = false
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("+ Nuevo estudiante", color = colorRojo) },
                            onClick = {
                                expandirEstudiantes = false
                                mostrarDialogoNuevo = true
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val errorMessage by viewModel.errorMessage.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()

            Button(
                onClick = {
                    val nombreFinal = estudianteFicticio.ifBlank { idEstudianteDemo }
                    viewModel.crearAplicacion(nombreInstrumento, idEstudianteDemo) { creada ->
                        onEvaluacionGuardada(nombreFinal, creada.pin)
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
            ) {
                Text(
                    if (isLoading) "Generando código..." else "Revisar y generar código",
                    color = Color.White
                )
            }

            val mensajeMostrar = errorMessage ?: mensaje
            if (mensajeMostrar.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = mensajeMostrar, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (mostrarDialogoNuevo) {
        NuevoEstudianteDialog(
            onDismiss = { mostrarDialogoNuevo = false },
            onConfirm = { nombre, codigo, curso ->
                viewModel.crearEstudiante(nombre, codigo, curso) { creado ->
                    estudianteFicticio = creado.nombre
                    idEstudianteDemo = creado.identificadorFicticio
                    cursoEstudiante = creado.cursoFicticio
                    mostrarDialogoNuevo = false
                }
            }
        )
    }
}

@Composable
fun NuevoEstudianteDialog(
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, codigo: String, curso: String) -> Unit
) {
    val cursos = remember {
        listOf(
            "1° Básico (ficticio)",
            "2° Básico (ficticio)",
            "3° Básico (ficticio)",
            "4° Básico (ficticio)",
            "5° Básico (ficticio)",
            "6° Básico (ficticio)",
            "7° Básico (ficticio)",
            "8° Básico (ficticio)"
        )
    }

    var nombre by remember { mutableStateOf("") }
    var numeroCodigo by remember { mutableStateOf("") }
    var cursoSeleccionado by remember { mutableStateOf(cursos.first()) }
    var expandirCursos by remember { mutableStateOf(false) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    val colorRojo = Color(0xFF832A2D)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo estudiante") },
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
                    value = numeroCodigo,
                    onValueChange = { nuevo ->
                        if (nuevo.all { it.isDigit() }) {
                            numeroCodigo = nuevo
                        }
                    },
                    label = { Text("Código de estudiante") },
                    prefix = { Text("EST-") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = cursoSeleccionado,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Curso") },
                        trailingIcon = { Text("▼") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandirCursos = true }
                    )
                    DropdownMenu(
                        expanded = expandirCursos,
                        onDismissRequest = { expandirCursos = false }
                    ) {
                        cursos.forEach { curso ->
                            DropdownMenuItem(
                                text = { Text(curso) },
                                onClick = {
                                    cursoSeleccionado = curso
                                    expandirCursos = false
                                }
                            )
                        }
                    }
                }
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
                    if (nombre.isBlank() || numeroCodigo.isBlank()) {
                        errorValidacion = "Ingresa nombre y número de código."
                    } else {
                        onConfirm(nombre.trim(), "EST-${numeroCodigo.trim()}", cursoSeleccionado)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
