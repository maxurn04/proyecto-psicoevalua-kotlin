package com.example.proyectoappsmoviles.data.remote

import com.example.proyectoappsmoviles.data.model.AccesoRequest
import com.example.proyectoappsmoviles.data.model.AccesoResponse
import com.example.proyectoappsmoviles.data.model.AplicacionDTO
import com.example.proyectoappsmoviles.data.model.AplicacionEstudianteDto
import com.example.proyectoappsmoviles.data.model.AuditoriaDTO
import com.example.proyectoappsmoviles.data.model.AuthPsicologoResponse
import com.example.proyectoappsmoviles.data.model.CrearAplicacionRequest
import com.example.proyectoappsmoviles.data.model.EstudianteDTO
import com.example.proyectoappsmoviles.data.model.InstrumentoDTO
import com.example.proyectoappsmoviles.data.model.InstrumentoRequest
import com.example.proyectoappsmoviles.data.model.LoginPsicologoRequest
import com.example.proyectoappsmoviles.data.model.MensajeResponse
import com.example.proyectoappsmoviles.data.model.ObservacionRequest
import com.example.proyectoappsmoviles.data.model.PreguntaDTO
import com.example.proyectoappsmoviles.data.model.PuntajeDTO
import com.example.proyectoappsmoviles.data.model.RegistroPsicologoRequest
import com.example.proyectoappsmoviles.data.model.RespuestaDetalleDTO
import com.example.proyectoappsmoviles.data.model.RespuestasRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("api/auth/psicologo/registro")
    suspend fun registrarPsicologo(@Body request: RegistroPsicologoRequest): AuthPsicologoResponse

    @POST("api/auth/psicologo/login")
    suspend fun loginPsicologo(@Body request: LoginPsicologoRequest): AuthPsicologoResponse

    @GET("api/instrumentos")
    suspend fun obtenerInstrumentos(): List<InstrumentoDTO>

    @GET("api/instrumentos/{id}")
    suspend fun obtenerInstrumento(@Path("id") id: Long): InstrumentoDTO

    @GET("api/instrumentos/{id}/preguntas")
    suspend fun obtenerPreguntasInstrumento(@Path("id") id: Long): List<PreguntaDTO>

    @POST("api/instrumentos")
    suspend fun crearInstrumento(@Body request: InstrumentoRequest): InstrumentoDTO

    @PUT("api/instrumentos/{id}")
    suspend fun actualizarInstrumento(
        @Path("id") id: Long,
        @Body request: InstrumentoRequest
    ): InstrumentoDTO

    @GET("api/aplicaciones")
    suspend fun obtenerAplicaciones(): List<AplicacionDTO>

    @GET("api/aplicaciones/{id}")
    suspend fun obtenerAplicacion(@Path("id") id: Long): AplicacionDTO

    @GET("api/aplicaciones/{id}/respuestas")
    suspend fun obtenerRespuestasAplicacion(@Path("id") id: Long): List<RespuestaDetalleDTO>

    @GET("api/aplicaciones/{id}/puntaje")
    suspend fun obtenerPuntajeAplicacion(@Path("id") id: Long): PuntajeDTO

    @PUT("api/aplicaciones/{id}/observacion")
    suspend fun actualizarObservacion(
        @Path("id") id: Long,
        @Body request: ObservacionRequest
    ): AplicacionDTO

    @GET("api/auditoria")
    suspend fun obtenerAuditoria(): List<AuditoriaDTO>

    @POST("api/auth/estudiante/acceso")
    suspend fun acceso(@Body req: AccesoRequest): AccesoResponse

    @GET("api/estudiante/aplicacion")
    suspend fun obtenerAplicacionEstudiante(): AplicacionEstudianteDto

    @POST("api/estudiante/aplicacion/respuestas")
    suspend fun enviarRespuestas(@Body req: RespuestasRequest): MensajeResponse

    @POST("api/estudiante/aplicacion/finalizar")
    suspend fun finalizar(): MensajeResponse

    @GET("api/estudiantes")
    suspend fun obtenerEstudiantes(): List<EstudianteDTO>

    @POST("api/estudiantes")
    suspend fun crearEstudiante(@Body estudiante: EstudianteDTO): EstudianteDTO

    @POST("api/aplicaciones")
    suspend fun crearAplicacion(@Body request: CrearAplicacionRequest): AplicacionDTO
}
