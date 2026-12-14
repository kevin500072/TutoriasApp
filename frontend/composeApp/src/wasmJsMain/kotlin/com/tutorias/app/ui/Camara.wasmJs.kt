package com.tutorias.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/** En la web no se usa la cámara: se avisa que la función es de la app Android. */
@Composable
actual fun BotonCamara(alTomarFoto: (String) -> Unit) {
    Text("📷 La foto de la duda se toma desde la app Android", style = MaterialTheme.typography.bodySmall)
}

/** La web sí puede MOSTRAR las fotos tomadas desde el celular. */
@OptIn(ExperimentalEncodingApi::class)
actual fun decodificarFoto(base64: String): ImageBitmap? = runCatching {
    Image.makeFromEncoded(Base64.decode(base64)).toComposeImageBitmap()
}.getOrNull()
