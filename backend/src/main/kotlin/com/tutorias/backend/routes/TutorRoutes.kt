package com.tutorias.backend.routes

import com.tutorias.backend.models.ErrorResponse
import com.tutorias.backend.models.TutorRequest
import com.tutorias.backend.repository.TutorRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.tutorRoutes(repo: TutorRepository) {
    route("/tutores") {

        // GET /api/tutores  o  /api/tutores?materiaId=2
        get {
            val materiaId = call.request.queryParameters["materiaId"]?.toIntOrNull()
            call.respond(repo.listar(materiaId))
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            val tutor = repo.obtener(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Tutor no encontrado"))
            call.respond(tutor)
        }

        // GET /api/tutores/3/horarios?fecha=2026-12-10
        get("/{id}/horarios") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            val fecha = call.request.queryParameters["fecha"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Falta la fecha"))
            call.respond(repo.horarios(id, fecha))
        }

        post {
            val req = call.receive<TutorRequest>()
            val id = repo.crear(req)
            val tutor = repo.obtener(id)!!
            call.respond(HttpStatusCode.Created, tutor)
        }
    }
}
