package com.tutorias.backend.routes

import com.tutorias.backend.models.ErrorResponse
import com.tutorias.backend.models.LoginRequest
import com.tutorias.backend.models.RegistroRequest
import com.tutorias.backend.repository.UsuarioRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(repo: UsuarioRepository) {
    route("/auth") {

        post("/registro") {
            val req = call.receive<RegistroRequest>()
            require(req.nombre.isNotBlank()) { "El nombre es obligatorio" }
            require(req.correo.contains("@")) { "Correo inválido" }
            require(req.password.length >= 6) { "La contraseña debe tener al menos 6 caracteres" }
            val usuario = repo.registrar(req)
            call.respond(HttpStatusCode.Created, usuario)
        }

        post("/login") {
            val req = call.receive<LoginRequest>()
            val usuario = repo.login(req.correo, req.password)
            if (usuario == null) {
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Correo o contraseña incorrectos"))
            } else {
                call.respond(usuario)
            }
        }
    }
}
