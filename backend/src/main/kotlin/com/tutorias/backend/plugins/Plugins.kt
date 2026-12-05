package com.tutorias.backend.plugins

import com.tutorias.backend.models.ErrorResponse
import com.tutorias.backend.repository.HorarioOcupadoException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kotlinx.serialization.json.Json

/** Convierte automáticamente data classes <-> JSON. */
fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        })
    }
    install(CallLogging)
}

/** CORS: necesario para que la versión WEB (que corre en otro origen) pueda llamar a la API. */
fun Application.configureCors() {
    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
    }
}

/** Respuestas de error uniformes: { "error": "mensaje" } */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("JSON inválido o incompleto"))
        }
        exception<IllegalArgumentException> { call, e ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(e.message ?: "Solicitud inválida"))
        }
        exception<HorarioOcupadoException> { call, e ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse(e.message ?: "Horario ocupado"))
        }
        exception<Throwable> { call, e ->
            call.application.environment.log.error("Error no controlado", e)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Error interno del servidor"))
        }
    }
}
