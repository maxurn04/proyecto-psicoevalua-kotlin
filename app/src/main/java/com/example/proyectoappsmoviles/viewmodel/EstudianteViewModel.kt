package com.example.proyectoappsmoviles.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectoappsmoviles.data.model.AplicacionEstudianteDto
import com.example.proyectoappsmoviles.datos.Evaluacion
import com.example.proyectoappsmoviles.repository.EstudianteRepository
import com.example.proyectoappsmoviles.repository.mensajeUsuario
import com.example.proyectoappsmoviles.data.model.RespuestaItem
import kotlinx.coroutines.launch

class EstudianteViewModel : ViewModel() {
    private val repo = EstudianteRepository()

    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf("")
        private set
    var aplicacion by mutableStateOf<AplicacionEstudianteDto?>(null)
        private set

    fun ingresar(pin: String, onExito: (Evaluacion) -> Unit) {
        viewModelScope.launch {
            cargando = true
            error = ""
            val acceso = repo.acceso(pin)
            val datos = acceso.getOrNull()?.let { repo.obtenerAplicacion() }
            val a = acceso.getOrNull()
            val dto = datos?.getOrNull()
            if (a != null && dto != null) {
                aplicacion = dto
                onExito(
                    Evaluacion(
                        id = a.aplicacionId.toInt(),
                        codigoPin = pin,
                        idEstudianteFicticio = "",
                        cursoEstudiante = "",
                        nombreInstrumento = a.instrumento,
                        estado = "En curso"
                    )
                )
            } else {
                error = (acceso.exceptionOrNull() ?: datos?.exceptionOrNull())
                    ?.mensajeUsuario() ?: "Ocurrió un error inesperado"
            }
            cargando = false
        }
    }
    fun enviar(respuestas: List<RespuestaItem>, onExito: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            error = ""
            val envio = repo.enviarRespuestas(respuestas)
            val fin = if (envio.isSuccess) repo.finalizar() else null
            if (fin != null && fin.isSuccess) {
                repo.cerrarSesion()
                onExito()
            } else {
                error = (envio.exceptionOrNull() ?: fin?.exceptionOrNull())
                    ?.mensajeUsuario() ?: "Ocurrió un error inesperado"
            }
            cargando = false
        }
    }

    fun limpiar() {
        repo.cerrarSesion()
        aplicacion = null
        error = ""
    }

}