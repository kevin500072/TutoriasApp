package com.tutorias.app.viewmodel

/** Los 3 estados posibles de una pantalla que carga datos del backend. */
sealed interface UiState<out T> {
    data object Cargando : UiState<Nothing>
    data class Exito<T>(val datos: T) : UiState<T>
    data class Error(val mensaje: String) : UiState<Nothing>
}

/** Mensaje amigable a partir de una excepción de red. */
fun Throwable.mensajeAmigable(): String = when {
    this is com.tutorias.app.data.ApiException -> message ?: "Error del servidor"
    else -> "No se pudo conectar con el servidor. Revisa tu conexión o que el backend esté encendido."
}
