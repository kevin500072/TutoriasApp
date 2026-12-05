package com.tutorias.app.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Cliente HTTP propio de cada plataforma (motor Android o motor JS para Web). */
expect fun crearHttpClientPlataforma(): HttpClient

class ApiException(message: String) : Exception(message)

/**
 * Capa de datos: la ÚNICA parte del frontend que habla con el backend.
 * La app nunca se conecta directo a MySQL -> separación backend / frontend.
 */
class TutoriasApi(
    private val baseUrl: String = ApiConfig.baseUrl,
) {
    private val client: HttpClient = crearHttpClientPlataforma().config {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    // ---------- Autenticación ----------
    suspend fun login(correo: String, password: String): Usuario =
        client.post("$baseUrl/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(correo, password))
        }.cuerpoOError()

    suspend fun registrar(req: RegistroRequest): Usuario =
        client.post("$baseUrl/api/auth/registro") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.cuerpoOError()

    // ---------- Materias y tutores ----------
    suspend fun materias(): List<Materia> =
        client.get("$baseUrl/api/materias").cuerpoOError()

    suspend fun tutores(materiaId: Int? = null): List<Tutor> =
        client.get("$baseUrl/api/tutores") {
            if (materiaId != null) parameter("materiaId", materiaId)
        }.cuerpoOError()

    suspend fun tutor(id: Int): Tutor =
        client.get("$baseUrl/api/tutores/$id").cuerpoOError()

    suspend fun horarios(tutorId: Int, fecha: String): List<Horario> =
        client.get("$baseUrl/api/tutores/$tutorId/horarios") {
            parameter("fecha", fecha)
        }.cuerpoOError()

    suspend fun calendario(): List<DiaDisponible> =
        client.get("$baseUrl/api/calendario").cuerpoOError()

    // ---------- Sesiones ----------
    suspend fun sesiones(alumnoId: Int): List<Sesion> =
        client.get("$baseUrl/api/sesiones") {
            parameter("alumnoId", alumnoId)
        }.cuerpoOError()

    suspend fun agendar(req: SesionRequest): Sesion =
        client.post("$baseUrl/api/sesiones") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.cuerpoOError()

    suspend fun cambiarEstado(sesionId: Int, estado: String): Sesion =
        client.put("$baseUrl/api/sesiones/$sesionId/estado") {
            contentType(ContentType.Application.Json)
            setBody(EstadoRequest(estado))
        }.cuerpoOError()

    /** Si el servidor respondió 2xx devuelve el JSON convertido; si no, lanza el mensaje de error. */
    private suspend inline fun <reified T> HttpResponse.cuerpoOError(): T {
        if (status.isSuccess()) return body()
        val mensaje = runCatching { body<ErrorResponse>().error }
            .getOrDefault("Error ${status.value}")
        throw ApiException(mensaje)
    }

    companion object {
        /** Una sola instancia para toda la app. */
        val instancia: TutoriasApi by lazy { TutoriasApi() }
    }
}
