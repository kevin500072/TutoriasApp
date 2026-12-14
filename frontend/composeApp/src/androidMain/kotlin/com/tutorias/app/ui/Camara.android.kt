package com.tutorias.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream

/** Abre la cámara del celular y recibe la foto tomada. */
@Composable
actual fun BotonCamara(alTomarFoto: (String) -> Unit) {
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto: Bitmap? ->
        if (foto != null) {
            val salida = ByteArrayOutputStream()
            foto.compress(Bitmap.CompressFormat.JPEG, 85, salida) // comprime antes de enviarla
            alTomarFoto(Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP))
        }
    }
    OutlinedButton(onClick = { camara.launch(null) }, modifier = Modifier.fillMaxWidth()) {
        Text("📷 Tomar foto de la duda (opcional)")
    }
}

actual fun decodificarFoto(base64: String): ImageBitmap? = runCatching {
    val bytes = Base64.decode(base64, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size).asImageBitmap()
}.getOrNull()
