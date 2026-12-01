package com.example.proyectoappsmoviles.data.model

data class AccesoRequest(val pin: String)

data class AccesoResponse(val token: String, val aplicacionId: Long, val instrumento: String)

data class OpcionAlumnoDto(val id: Long, val texto: String)

data class PreguntaAlumnoDto(val id: Long, val orden: Int, val texto: String, val opciones: List<OpcionAlumnoDto>)

data class AplicacionEstudianteDto(
    val aplicacionId: Long,
    val instrumento: String,
    val instrucciones: String?,
    val tiempoEstimadoMin: Int?,
    val preguntas: List<PreguntaAlumnoDto>
)

data class RespuestaItem(val preguntaId: Long, val opcionId: Long)

data class RespuestasRequest(val respuestas: List<RespuestaItem>)

data class MensajeResponse(val mensaje: String)