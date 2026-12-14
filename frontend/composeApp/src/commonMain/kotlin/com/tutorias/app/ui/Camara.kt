package com.tutorias.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/*
 * Sensor: CÁMARA (expect / actual)
 *   androidMain -> abre la cámara del celular y devuelve la foto en JPEG Base64
 *   wasmJsMain  -> el navegador no usa la cámara: muestra un aviso
 */

/** Botón que abre la cámara; entrega la foto como texto Base64 (JPEG). */
@Composable
expect fun BotonCamara(alTomarFoto: (String) -> Unit)

/** Convierte el texto Base64 guardado en el servidor en una imagen para Compose. */
expect fun decodificarFoto(base64: String): ImageBitmap?

/** Muestra la foto de la duda adjunta a una tutoría. */
@Composable
fun FotoDuda(base64: String) {
    val imagen = remember(base64) { decodificarFoto(base64) } ?: return
    Image(
        bitmap = imagen,
        contentDescription = "Foto de la duda",
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).padding(top = 8.dp).clip(RoundedCornerShape(12.dp)),
    )
}
