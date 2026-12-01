package com.example.proyectoappsmoviles.repository

import com.example.proyectoappsmoviles.data.model.*
import com.example.proyectoappsmoviles.data.remote.ApiService
import com.example.proyectoappsmoviles.data.remote.RetrofitInstance
import com.example.proyectoappsmoviles.data.remote.SesionToken
import retrofit2.HttpException
import java.io.IOException

class EstudianteRepository(private val api: ApiService = RetrofitInstance.api) {

    private var tokenPrevio: String? = null

    suspend fun acceso(pin: String): Result<AccesoResponse> = runCatching {
        api.acceso(AccesoRequest(pin)).also {
            tokenPrevio = SesionToken.token
            SesionToken.token = it.token
        }
    }

    suspend fun obtenerAplicacion(): Result<AplicacionEstudianteDto> = runCatching {
        api.obtenerAplicacionEstudiante()
    }

    suspend fun enviarRespuestas(respuestas: List<RespuestaItem>): Result<MensajeResponse> =
        runCatching {
            api.enviarRespuestas(RespuestasRequest(respuestas))
        }

    suspend fun finalizar(): Result<MensajeResponse> = runCatching {
        api.finalizar()
    }

    fun cerrarSesion() {
        SesionToken.token = tokenPrevio
        tokenPrevio = null
    }
}

fun Throwable.mensajeUsuario(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Código incorrecto o expirado"
        403 -> "Esta aplicación ya no está disponible"
        else -> "Error del servidor (${code()})"
    }
    is IOException -> "No hay conexión con el servidor"
    else -> "Ocurrió un error inesperado"
}