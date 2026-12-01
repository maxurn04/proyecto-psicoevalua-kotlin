package com.example.proyectoappsmoviles.data.model

data class RegistroPsicologoRequest(
    val nombreUsuario: String,
    val contrasena: String,
    val nombre: String
)

data class LoginPsicologoRequest(
    val nombreUsuario: String,
    val contrasena: String
)

data class AuthPsicologoResponse(
    val token: String,
    val id: Long,
    val nombreUsuario: String,
    val nombre: String,
    val rol: String
)

data class OpcionDTO(
    val id: Long,
    val texto: String,
    val valor: Int
)

data class PreguntaDTO(
    val id: Long,
    val orden: Int,
    val texto: String,
    val opciones: List<OpcionDTO>
)

data class InstrumentoDTO(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val descripcion: String?,
    val rangoEdad: String?,
    val instrucciones: String?,
    val tiempoEstimadoMin: Int?,
    val estado: String,
    val totalPreguntas: Int
)

data class OpcionRequest(
    val texto: String,
    val valor: Int
)

data class PreguntaRequest(
    val orden: Int,
    val texto: String,
    val opciones: List<OpcionRequest>?
)

data class InstrumentoRequest(
    val nombre: String,
    val tipo: String,
    val descripcion: String?,
    val rangoEdad: String?,
    val instrucciones: String?,
    val tiempoEstimadoMin: Int?,
    val estado: String,
    val preguntas: List<PreguntaRequest>?
)

data class AplicacionDTO(
    val id: Long,
    val instrumentoId: Long,
    val instrumentoNombre: String,
    val estudianteId: Long,
    val estudianteIdentificador: String,
    val estudianteCurso: String,
    val psicologoId: Long,
    val psicologoNombre: String,
    val pin: String,
    val pinExpira: String?,
    val estado: String,
    val fechaInicio: String?,
    val fechaFin: String?,
    val puntaje: Int?,
    val observacion: String?
)

data class RespuestaDetalleDTO(
    val id: Long,
    val preguntaId: Long,
    val ordenPregunta: Int,
    val textoPregunta: String,
    val opcionId: Long,
    val textoOpcion: String,
    val valorOpcion: Int
)

data class PuntajeDTO(
    val aplicacionId: Long,
    val instrumentoNombre: String,
    val estudianteIdentificador: String,
    val estado: String,
    val puntajeTotal: Int,
    val totalRespuestas: Int
)

data class ObservacionRequest(
    val observacion: String,
    val estado: String?
)

data class AuditoriaDTO(
    val id: Long,
    val usuarioId: Long?,
    val usuarioNombre: String?,
    val accion: String,
    val aplicacionId: Long?,
    val fechaHora: String
)

data class EstudianteDTO(
    val id: Long? = null,
    val nombre: String,
    val identificadorFicticio: String,
    val cursoFicticio: String
)

data class CrearAplicacionRequest(
    val nombreInstrumento: String,
    val identificadorEstudiante: String
)
