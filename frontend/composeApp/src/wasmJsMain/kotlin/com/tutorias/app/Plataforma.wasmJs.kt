package com.tutorias.app

import androidx.compose.runtime.Composable

/** En Web la navegación hacia atrás se hace con la flecha de la barra superior. */
@Composable
actual fun ManejarBotonAtras(habilitado: Boolean, alRegresar: () -> Unit) {
    // Sin acción: el navegador no tiene botón "atrás" de sistema dentro del canvas
}

actual val esWeb: Boolean = true
