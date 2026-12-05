package com.tutorias.backend.routes

import com.tutorias.backend.models.ErrorResponse
import com.tutorias.backend.models.MateriaRequest
import com.tutorias.backend.models.MensajeResponse
import com.tutorias.backend.repository.MateriaRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.materiaRoutes(repo: MateriaRepository) {
    route("/materias") {

        get {
            call.respond(repo.listar())
        }

        post {
            val req = call.receive<MateriaRequest>()
            call.respond(HttpStatusCode.Created, repo.crear(req))
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            val req = call.receive<MateriaRequest>()
            if (repo.actualizar(id, req)) call.respond(MensajeResponse("Materia actualizada"))
            else call.respond(HttpStatusCode.NotFound, ErrorResponse("Materia no encontrada"))
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("id inválido"))
            if (repo.eliminar(id)) call.respond(MensajeResponse("Materia eliminada"))
            else call.respond(HttpStatusCode.NotFound, ErrorResponse("Materia no encontrada"))
        }
    }
}
