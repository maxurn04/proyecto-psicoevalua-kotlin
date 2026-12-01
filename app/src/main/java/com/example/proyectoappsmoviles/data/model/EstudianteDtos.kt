package com.example.proyectoappsmoviles.data.model

data class AccesoRequest(val pin: String)

data class AccesoResponse(val token: String, val aplicacionId: Long, val instrumento: String)

data class OpcionDto(val id: Long, val texto: String)

data class PreguntaDto(val id: Long, val orden: Int, val texto: String, val opciones: List<OpcionDto>)

data class AplicacionEstudianteDto(
    val aplicacionId: Long,
    val instrumento: String,
    val instrucciones: String?,
    val tiempoEstimadoMin: Int?,
    val preguntas: List<PreguntaDto>
)

data class RespuestaItem(val preguntaId: Long, val opcionId: Long)

data class RespuestasRequest(val respuestas: List<RespuestaItem>)

data class MensajeResponse(val mensaje: String)