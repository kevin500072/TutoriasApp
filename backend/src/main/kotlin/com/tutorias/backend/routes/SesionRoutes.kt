package com.tutorias.backend.routes

import com.tutorias.backend.models.DiaDisponible
import com.tutorias.backend.models.ErrorResponse
import com.tutorias.backend.models.EstadoRequest
import com.tutorias.backend.models.MensajeResponse
import com.tutorias.backend.models.SesionRequest
import com.tutorias.backend.repository.SesionRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

fun Route.sesionRoutes(repo: SesionRepository) {
    route("/sesiones") {

        // GET /api/sesiones?alumnoId=1
        get {
            val alumnoId = call.request.queryParameters["alumnoId"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Falta alumnoId"))
            call.respond(repo.listarPorAlumno(alumnoId))
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            val sesion = repo.obtener(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Sesión no encontrada"))
            call.respond(sesion)
        }

        post {
            val req = call.receive<SesionRequest>()
            val id = repo.crear(req)
            call.respond(HttpStatusCode.Created, repo.obtener(id)!!)
        }

        // PUT /api/sesiones/5/estado   body: { "estado": "CANCELADA" }
        put("/{id}/estado") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            val req = call.receive<EstadoRequest>()
            if (repo.cambiarEstado(id, req.estado)) call.respond(repo.obtener(id)!!)
            else call.respond(HttpStatusCode.NotFound, ErrorResponse("Sesión no encontrada"))
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            if (repo.eliminar(id)) call.respond(MensajeResponse("Sesión eliminada"))
            else call.respond(HttpStatusCode.NotFound, ErrorResponse("Sesión no encontrada"))
        }
    }
}

/** Próximos 10 días hábiles (lunes a viernes) para que la app muestre el selector de fecha. */
fun Route.calendarioRoutes() {
    val dias = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

    get("/calendario") {
        var fecha = LocalDate.now(ZoneId.of("America/Mexico_City")).plusDays(1)
        val resultado = mutableListOf<DiaDisponible>()
        while (resultado.size < 10) {
            if (fecha.dayOfWeek != DayOfWeek.SATURDAY && fecha.dayOfWeek != DayOfWeek.SUNDAY) {
                resultado += DiaDisponible(
                    fecha = fecha.toString(), // yyyy-MM-dd
                    diaSemana = dias[fecha.dayOfWeek.value - 1],
                    diaMes = "${fecha.dayOfMonth} ${meses[fecha.monthValue - 1]}",
                )
            }
            fecha = fecha.plusDays(1)
        }
        call.respond(resultado)
    }
}
