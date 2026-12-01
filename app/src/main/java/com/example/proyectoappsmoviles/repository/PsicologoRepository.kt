package com.example.proyectoappsmoviles.repository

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
import com.example.proyectoappsmoviles.data.remote.RetrofitInstance

class PsicologoRepository {

    suspend fun registrarPsicologo(request: RegistroPsicologoRequest): AuthPsicologoResponse {
        return RetrofitInstance.api.registrarPsicologo(request)
    }

    suspend fun loginPsicologo(request: LoginPsicologoRequest): AuthPsicologoResponse {
        return RetrofitInstance.api.loginPsicologo(request)
    }

    suspend fun getInstrumentos(): List<InstrumentoDTO> {
        return RetrofitInstance.api.obtenerInstrumentos()
    }

    suspend fun getInstrumento(id: Long): InstrumentoDTO {
        return RetrofitInstance.api.obtenerInstrumento(id)
    }

    suspend fun getPreguntasInstrumento(id: Long): List<PreguntaDTO> {
        return RetrofitInstance.api.obtenerPreguntasInstrumento(id)
    }

    suspend fun crearInstrumento(request: InstrumentoRequest): InstrumentoDTO {
        return RetrofitInstance.api.crearInstrumento(request)
    }

    suspend fun actualizarInstrumento(id: Long, request: InstrumentoRequest): InstrumentoDTO {
        return RetrofitInstance.api.actualizarInstrumento(id, request)
    }

    suspend fun getAplicaciones(): List<AplicacionDTO> {
        return RetrofitInstance.api.obtenerAplicaciones()
    }

    suspend fun getAplicacion(id: Long): AplicacionDTO {
        return RetrofitInstance.api.obtenerAplicacion(id)
    }

    suspend fun getRespuestasAplicacion(id: Long): List<RespuestaDetalleDTO> {
        return RetrofitInstance.api.obtenerRespuestasAplicacion(id)
    }

    suspend fun getPuntajeAplicacion(id: Long): PuntajeDTO {
        return RetrofitInstance.api.obtenerPuntajeAplicacion(id)
    }

    suspend fun actualizarObservacion(id: Long, request: ObservacionRequest): AplicacionDTO {
        return RetrofitInstance.api.actualizarObservacion(id, request)
    }

    suspend fun getAuditoria(): List<AuditoriaDTO> {
        return RetrofitInstance.api.obtenerAuditoria()
    }

    suspend fun getEstudiantes(): List<EstudianteDTO> {
        return RetrofitInstance.api.obtenerEstudiantes()
    }

    suspend fun crearEstudiante(estudiante: EstudianteDTO): EstudianteDTO {
        return RetrofitInstance.api.crearEstudiante(estudiante)
    }

    suspend fun crearAplicacion(request: CrearAplicacionRequest): AplicacionDTO {
        return RetrofitInstance.api.crearAplicacion(request)
    }
}
