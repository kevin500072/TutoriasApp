package com.tutorias.app

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

/** En Android el botón/gesto "atrás" del sistema regresa a la pantalla anterior. */
@Composable
actual fun ManejarBotonAtras(habilitado: Boolean, alRegresar: () -> Unit) {
    BackHandler(enabled = habilitado, onBack = alRegresar)
}

actual val esWeb: Boolean = false
