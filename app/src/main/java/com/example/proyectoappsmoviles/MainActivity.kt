package com.example.proyectoappsmoviles

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyectoappsmoviles.data.model.AplicacionDTO
import com.example.proyectoappsmoviles.data.remote.SesionToken
import com.example.proyectoappsmoviles.datos.AppDatabase
import com.example.proyectoappsmoviles.datos.Evaluacion
import com.example.proyectoappsmoviles.datos.EvaluacionDao
import com.example.proyectoappsmoviles.datos.UsuarioDao
import com.example.proyectoappsmoviles.pantallas.DetalleEvaluacion
import com.example.proyectoappsmoviles.pantallas.EntregaCodigo
import com.example.proyectoappsmoviles.pantallas.NuevaEvaluacion
import com.example.proyectoappsmoviles.pantallas.PanelPsicologo
import com.example.proyectoappsmoviles.pantallas.PantallaIngresoEstudiante
import com.example.proyectoappsmoviles.pantallas.PantallaInicio
import com.example.proyectoappsmoviles.pantallas.PantallaInstrucciones
import com.example.proyectoappsmoviles.pantallas.PantallaLoginPsicologo
import com.example.proyectoappsmoviles.pantallas.PantallaPruebaFinalizada
import com.example.proyectoappsmoviles.pantallas.PantallaRegistroPsicologo
import com.example.proyectoappsmoviles.pantallas.PantallaResponderPrueba
import com.example.proyectoappsmoviles.pantallas.PantallaSegura
import com.example.proyectoappsmoviles.ui.theme.ProyectoappsmovilesTheme
import com.example.proyectoappsmoviles.viewmodel.PsicologoViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.obtenerBBDD(applicationContext)
        val usuarioDao = database.usuarioDao()
        val evaluacionDao = database.evaluacionDao()

        setContent {
            ProyectoappsmovilesTheme {
                val navController = rememberNavController()
                AppNavegacion(
                    navController = navController,
                    usuarioDao = usuarioDao,
                    evaluacionDao = evaluacionDao,
                    context = applicationContext
                )
            }
        }
    }
}

@Composable
fun AppNavegacion(
    navController: NavHostController,
    usuarioDao: UsuarioDao,
    evaluacionDao: EvaluacionDao,
    context: Context
) {
    val preferencias = context.getSharedPreferences("sesion_pie", Context.MODE_PRIVATE)
    var sesionMantenerActiva by remember {
        val activa = preferencias.getBoolean("mantener_sesion", false)
        if (activa) {
            SesionToken.token = preferencias.getString("jwt_token", null)
        }
        mutableStateOf(activa && SesionToken.token != null)
    }
    val owner = LocalViewModelStoreOwner.current
    val psicologoViewModel = remember(owner) {
        if (owner != null) {
            ViewModelProvider(owner)[PsicologoViewModel::class.java]
        } else {
            PsicologoViewModel()
        }
    }
    var instrumentoSeleccionado by remember { mutableStateOf("Cuestionario de adaptación escolar") }
    var estudianteCreado by remember { mutableStateOf("") }
    val respuestaDao = AppDatabase.obtenerBBDD(context).respuestaDao()
    val preguntaDao = AppDatabase.obtenerBBDD(context).preguntaDao()
    val scope = rememberCoroutineScope()
    var enviandoRespuestas by remember { mutableStateOf(false) }
    var evaluacionEstudiante by remember { mutableStateOf<Evaluacion?>(null) }
    var pinCreado by remember { mutableStateOf("") }
    var cursoEstudiante by remember { mutableStateOf("") }
    var aplicacionSeleccionada by remember { mutableStateOf<AplicacionDTO?>(null) }

    NavHost(
        navController = navController,
        startDestination = if (sesionMantenerActiva) "panel_ini_psicologo" else "inicio"
    ) {
        composable("inicio") {
            PantallaInicio(
                onIrLoginPsicologo = { navController.navigate("login_psicologo") },
                onIrAccesoEstudiantes = { navController.navigate("ingreso_estudiante") }
            )
        }
        composable("ingreso_estudiante") {
            PantallaSegura()
            PantallaIngresoEstudiante(
                respuestaDao = respuestaDao,
                evaluacionDao = evaluacionDao,
                onAccesoCorrecto = { eval ->
                    enviandoRespuestas = false
                    evaluacionEstudiante = eval
                    navController.navigate("instrucciones")
                },
                onVolver = { navController.navigate("inicio") }
            )
        }
        composable("instrucciones") {
            PantallaSegura()
            BackHandler(enabled = true) { }
            evaluacionEstudiante?.let { eval ->
                PantallaInstrucciones(
                    evaluacion = eval,
                    onComenzar = { navController.navigate("responder_prueba") }
                )
            }
        }
        composable("responder_prueba") {
            PantallaSegura()
            BackHandler(enabled = true) { }
            evaluacionEstudiante?.let { eval ->
                PantallaResponderPrueba(
                    evaluacion = eval,
                    preguntaDao = preguntaDao,
                    onTerminar = { respuestas ->
                        if (!enviandoRespuestas) {
                            enviandoRespuestas = true
                            scope.launch {
                                respuestaDao.guardarRespuestas(respuestas)
                                val finalizada = eval.copy(
                                    puntajeTotal = respuestas.sumOf { it.puntos },
                                    estado = "Por revisar"
                                )
                                evaluacionDao.actualizarEvaluacion(finalizada)
                                evaluacionEstudiante = finalizada
                                navController.navigate("prueba_finalizada")
                            }
                        }
                    }
                )
            }
        }
        composable("prueba_finalizada") {
            PantallaSegura()
            PantallaPruebaFinalizada(
                onSalir = {
                    evaluacionEstudiante = null
                    navController.navigate("inicio") {
                        popUpTo("inicio") { inclusive = true }
                    }
                }
            )
        }
        composable("login_psicologo") {
            PantallaLoginPsicologo(
                viewModel = psicologoViewModel,
                onLoginExitoso = { recordar, token ->
                    sesionMantenerActiva = recordar
                    preferencias.edit()
                        .putBoolean("mantener_sesion", recordar)
                        .putString("jwt_token", if (recordar) token else null)
                        .apply()
                    navController.navigate("panel_ini_psicologo")
                },
                onIrARegistro = { navController.navigate("registro_psicologo") },
                onVolver = { navController.navigate("inicio") }
            )
        }
        composable("registro_psicologo") {
            PantallaRegistroPsicologo(
                viewModel = psicologoViewModel,
                onRegistroExitoso = { navController.navigate("login_psicologo") },
                onVolver = { navController.navigate("login_psicologo") }
            )
        }
        composable("panel_ini_psicologo") {
            PanelPsicologo(
                viewModel = psicologoViewModel,
                onIrANuevaEvaluacion = { instrumento ->
                    instrumentoSeleccionado = instrumento
                    navController.navigate("nueva_evaluacion")
                },
                onRevisarAplicacion = { app ->
                    aplicacionSeleccionada = app
                    navController.navigate("detalle_evaluacion")
                },
                onCerrarSesion = {
                    sesionMantenerActiva = false
                    psicologoViewModel.cerrarSesion()
                    preferencias.edit()
                        .putBoolean("mantener_sesion", false)
                        .remove("jwt_token")
                        .apply()
                    navController.navigate("inicio")
                }
            )
        }
        composable("nueva_evaluacion") {
            NuevaEvaluacion(
                evaluacionDao = evaluacionDao,
                nombreInstrumento = instrumentoSeleccionado,
                onEvaluacionGuardada = { nombre, pin ->
                    estudianteCreado = nombre
                    pinCreado = pin
                    navController.navigate("entrega_codigo")
                },
                onVolver = { navController.navigate("panel_ini_psicologo") }
            )
        }
        composable("entrega_codigo") {
            EntregaCodigo(
                codigoPin = pinCreado,
                nombreEstudiante = estudianteCreado,
                cursoEstudiante = cursoEstudiante,
                onContinuar = { navController.navigate("panel_ini_psicologo") },
                onCancelar = { navController.navigate("panel_ini_psicologo") }
            )
        }
        composable("detalle_evaluacion") {
            aplicacionSeleccionada?.let { app ->
                DetalleEvaluacion(
                    aplicacion = app,
                    viewModel = psicologoViewModel,
                    onGuardado = { navController.navigate("panel_ini_psicologo") },
                    onVolver = { navController.navigate("panel_ini_psicologo") }
                )
            }
        }
    }
}
