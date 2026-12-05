package com.tutorias.backend.plugins

import com.tutorias.backend.models.MensajeResponse
import com.tutorias.backend.repository.MateriaRepository
import com.tutorias.backend.repository.SesionRepository
import com.tutorias.backend.repository.TutorRepository
import com.tutorias.backend.repository.UsuarioRepository
import com.tutorias.backend.routes.authRoutes
import com.tutorias.backend.routes.calendarioRoutes
import com.tutorias.backend.routes.materiaRoutes
import com.tutorias.backend.routes.sesionRoutes
import com.tutorias.backend.routes.tutorRoutes
import io.ktor.server.application.Application
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

/**
 * Mapa de endpoints de la API:
 *
 *  GET    /                                 -> estado del servidor
 *  POST   /api/auth/registro                -> crear cuenta
 *  POST   /api/auth/login                   -> iniciar sesión
 *  GET    /api/materias                     -> listar materias
 *  POST   /api/materias                     -> crear materia
 *  PUT    /api/materias/{id}                -> editar materia
 *  DELETE /api/materias/{id}                -> eliminar materia
 *  GET    /api/tutores?materiaId=1          -> listar tutores (filtro opcional)
 *  GET    /api/tutores/{id}                 -> detalle de tutor
 *  GET    /api/tutores/{id}/horarios?fecha= -> horarios libres/ocupados
 *  POST   /api/tutores                      -> crear tutor
 *  GET    /api/calendario                   -> próximos días hábiles
 *  GET    /api/sesiones?alumnoId=1          -> sesiones del alumno
 *  POST   /api/sesiones                     -> agendar sesión
 *  PUT    /api/sesiones/{id}/estado         -> cambiar estado (cancelar, etc.)
 *  DELETE /api/sesiones/{id}                -> eliminar sesión
 */
fun Application.configureRouting() {
    val usuarioRepo = UsuarioRepository()
    val materiaRepo = MateriaRepository()
    val tutorRepo = TutorRepository()
    val sesionRepo = SesionRepository()

    routing {
        get("/") {
            call.respond(MensajeResponse("API de Tutorías funcionando ✔"))
        }
        route("/api") {
            authRoutes(usuarioRepo)
            materiaRoutes(materiaRepo)
            tutorRoutes(tutorRepo)
            calendarioRoutes()
            sesionRoutes(sesionRepo)
        }
    }
}
