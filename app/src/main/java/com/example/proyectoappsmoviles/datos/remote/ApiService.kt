package com.example.proyectoappsmoviles.data.remote

import com.example.proyectoappsmoviles.data.model.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/estudiante/acceso")
    suspend fun acceso(@Body req: AccesoRequest): AccesoResponse

    @GET("api/estudiante/aplicacion")
    suspend fun obtenerAplicacion(): AplicacionEstudianteDto

    @POST("api/estudiante/aplicacion/respuestas")
    suspend fun enviarRespuestas(@Body req: RespuestasRequest): MensajeResponse

    @POST("api/estudiante/aplicacion/finalizar")
    suspend fun finalizar(): MensajeResponse
}