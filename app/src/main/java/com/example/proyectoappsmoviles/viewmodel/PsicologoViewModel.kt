package com.example.proyectoappsmoviles.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectoappsmoviles.data.model.AplicacionDTO
import com.example.proyectoappsmoviles.data.model.AuditoriaDTO
import com.example.proyectoappsmoviles.data.model.AuthPsicologoResponse
import com.example.proyectoappsmoviles.data.model.CrearAplicacionRequest
import com.example.proyectoappsmoviles.data.model.EstudianteDTO
import com.example.proyectoappsmoviles.data.model.InstrumentoDTO
import com.example.proyectoappsmoviles.data.model.InstrumentoRequest
import com.example.proyectoappsmoviles.data.model.LoginPsicologoRequest
import com.example.proyectoappsmoviles.data.model.ObservacionRequest
import com.example.proyectoappsmoviles.data.model.PreguntaDTO
import com.example.proyectoappsmoviles.data.model.PuntajeDTO
import com.example.proyectoappsmoviles.data.model.RegistroPsicologoRequest
import com.example.proyectoappsmoviles.data.model.RespuestaDetalleDTO
import com.example.proyectoappsmoviles.data.remote.SesionToken
import com.example.proyectoappsmoviles.repository.PsicologoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PsicologoViewModel : ViewModel() {

    private val repository = PsicologoRepository()

    private val _psicologoActual = MutableStateFlow<AuthPsicologoResponse?>(null)
    val psicologoActual: StateFlow<AuthPsicologoResponse?> = _psicologoActual

    private val _instrumentos = MutableStateFlow<List<InstrumentoDTO>>(emptyList())
    val instrumentos: StateFlow<List<InstrumentoDTO>> = _instrumentos

    private val _preguntasInstrumento = MutableStateFlow<List<PreguntaDTO>>(emptyList())
    val preguntasInstrumento: StateFlow<List<PreguntaDTO>> = _preguntasInstrumento

    private val _aplicaciones = MutableStateFlow<List<AplicacionDTO>>(emptyList())
    val aplicaciones: StateFlow<List<AplicacionDTO>> = _aplicaciones

    private val _aplicacionSeleccionada = MutableStateFlow<AplicacionDTO?>(null)
    val aplicacionSeleccionada: StateFlow<AplicacionDTO?> = _aplicacionSeleccionada

    private val _respuestasAplicacion = MutableStateFlow<List<RespuestaDetalleDTO>>(emptyList())
    val respuestasAplicacion: StateFlow<List<RespuestaDetalleDTO>> = _respuestasAplicacion

    private val _puntajeAplicacion = MutableStateFlow<PuntajeDTO?>(null)
    val puntajeAplicacion: StateFlow<PuntajeDTO?> = _puntajeAplicacion

    private val _auditoria = MutableStateFlow<List<AuditoriaDTO>>(emptyList())
    val auditoria: StateFlow<List<AuditoriaDTO>> = _auditoria

    private val _estudiantes = MutableStateFlow<List<EstudianteDTO>>(emptyList())
    val estudiantes: StateFlow<List<EstudianteDTO>> = _estudiantes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun limpiarError() {
        _errorMessage.value = null
    }

    fun login(nombreUsuario: String, contrasena: String, onExito: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val resp = repository.loginPsicologo(LoginPsicologoRequest(nombreUsuario, contrasena))
                SesionToken.token = resp.token
                _psicologoActual.value = resp
                onExito(resp.token)
            } catch (e: Exception) {
                _errorMessage.value = "Error al iniciar sesión: ${e.localizedMessage ?: "Credenciales inválidas"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun registrar(nombreUsuario: String, contrasena: String, nombre: String, onExito: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val resp = repository.registrarPsicologo(
                    RegistroPsicologoRequest(nombreUsuario, contrasena, nombre)
                )
                SesionToken.token = resp.token
                _psicologoActual.value = resp
                onExito()
            } catch (e: Exception) {
                _errorMessage.value = "Error al registrar: ${e.localizedMessage ?: "No se pudo registrar"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cerrarSesion() {
        SesionToken.token = null
        _psicologoActual.value = null
        _aplicaciones.value = emptyList()
        _auditoria.value = emptyList()
    }

    fun cargarInstrumentos() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _instrumentos.value = repository.getInstrumentos()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar instrumentos: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cargarPreguntas(instrumentoId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _preguntasInstrumento.value = repository.getPreguntasInstrumento(instrumentoId)
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar preguntas: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun crearInstrumento(request: InstrumentoRequest, onExito: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.crearInstrumento(request)
                _instrumentos.value = repository.getInstrumentos()
                onExito()
            } catch (e: Exception) {
                _errorMessage.value = "Error al crear instrumento: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun actualizarInstrumento(id: Long, request: InstrumentoRequest, onExito: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.actualizarInstrumento(id, request)
                _instrumentos.value = repository.getInstrumentos()
                onExito()
            } catch (e: Exception) {
                _errorMessage.value = "Error al actualizar instrumento: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cargarAplicaciones() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _aplicaciones.value = repository.getAplicaciones()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar aplicaciones: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cargarDetalleAplicacion(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _aplicacionSeleccionada.value = repository.getAplicacion(id)
                _respuestasAplicacion.value = repository.getRespuestasAplicacion(id)
                _puntajeAplicacion.value = repository.getPuntajeAplicacion(id)
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar detalle: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun guardarObservacion(id: Long, observacion: String, estado: String?, onExito: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val actualizada = repository.actualizarObservacion(
                    id,
                    ObservacionRequest(observacion, estado)
                )
                _aplicacionSeleccionada.value = actualizada
                _aplicaciones.value = repository.getAplicaciones()
                onExito()
            } catch (e: Exception) {
                _errorMessage.value = "Error al guardar observación: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cargarAuditoria() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _auditoria.value = repository.getAuditoria()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar auditoría: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cargarEstudiantes() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _estudiantes.value = repository.getEstudiantes()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar estudiantes: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun crearEstudiante(
        nombre: String,
        identificadorFicticio: String,
        cursoFicticio: String,
        onExito: (EstudianteDTO) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val creado = repository.crearEstudiante(
                    EstudianteDTO(
                        nombre = nombre,
                        identificadorFicticio = identificadorFicticio,
                        cursoFicticio = cursoFicticio
                    )
                )
                _estudiantes.value = repository.getEstudiantes()
                onExito(creado)
            } catch (e: Exception) {
                _errorMessage.value = "Error al crear estudiante: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun crearAplicacion(
        nombreInstrumento: String,
        identificadorEstudiante: String,
        onExito: (AplicacionDTO) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val creada = repository.crearAplicacion(
                    CrearAplicacionRequest(
                        nombreInstrumento = nombreInstrumento,
                        identificadorEstudiante = identificadorEstudiante
                    )
                )
                _aplicaciones.value = repository.getAplicaciones()
                onExito(creada)
            } catch (e: Exception) {
                _errorMessage.value = "Error al crear aplicación: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
