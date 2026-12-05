package com.tutorias.app.data

/**
 * Dirección del backend.
 *
 * 1) Mientras pruebas en tu PC deja USAR_RAILWAY = false:
 *      - Android (emulador) usa http://10.0.2.2:8081   (10.0.2.2 = localhost de tu PC)
 *      - Web usa http://localhost:8081
 * 2) Cuando despliegues en Railway pega tu dominio en RAILWAY_URL y pon USAR_RAILWAY = true.
 */
object ApiConfig {
    const val RAILWAY_URL = "https://tutoriasapp-production.up.railway.app"
    const val USAR_RAILWAY = true

    val baseUrl: String
        get() = if (USAR_RAILWAY) RAILWAY_URL else urlLocalPlataforma()
}

/** Cada plataforma (androidMain / wasmJsMain) define su URL local. */
expect fun urlLocalPlataforma(): String
