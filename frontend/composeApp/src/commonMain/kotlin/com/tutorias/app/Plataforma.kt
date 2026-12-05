package com.tutorias.app

import androidx.compose.runtime.Composable

/*
 * expect / actual: el código común declara QUÉ necesita y cada plataforma dice CÓMO.
 *   androidMain  -> Plataforma.android.kt
 *   wasmJsMain   -> Plataforma.wasmJs.kt
 */

/** Botón "atrás" del sistema (solo existe en Android). */
@Composable
expect fun ManejarBotonAtras(habilitado: Boolean, alRegresar: () -> Unit)

/** true cuando la app corre en el navegador. */
expect val esWeb: Boolean
