package com.tutorias.backend

import com.tutorias.backend.database.DatabaseFactory
import com.tutorias.backend.plugins.configureCors
import com.tutorias.backend.plugins.configureRouting
import com.tutorias.backend.plugins.configureSerialization
import com.tutorias.backend.plugins.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

/**
 * Punto de entrada del backend.
 * Railway asigna el puerto en la variable de entorno PORT; en local se usa 8081 (el 8080 lo usa el servidor de la versión web).
 */
fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8081
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()     // 1. Conecta a MySQL y crea las tablas
    configureSerialization()   // 2. JSON <-> data classes
    configureCors()            // 3. Permite que la app web (otro dominio) consuma la API
    configureStatusPages()     // 4. Manejo de errores uniforme
    configureRouting()         // 5. Endpoints /api/...
}
