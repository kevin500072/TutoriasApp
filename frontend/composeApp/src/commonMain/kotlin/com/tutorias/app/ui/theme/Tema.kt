package com.tutorias.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// Paleta de la app (Material 3)
val Indigo = Color(0xFF4F46E5)
val IndigoClaro = Color(0xFFE0E7FF)
val Verde = Color(0xFF15803D)
val VerdeClaro = Color(0xFFDCFCE7)
val Ambar = Color(0xFFB45309)
val AmbarClaro = Color(0xFFFEF3C7)
val Rojo = Color(0xFFB91C1C)
val RojoClaro = Color(0xFFFEE2E2)
val Gris = Color(0xFF475569)
val GrisClaro = Color(0xFFF1F5F9)

private val colores = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoClaro,
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0E7490),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF164E63),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = GrisClaro,
    onSurfaceVariant = Gris,
    surfaceContainer = Color(0xFFF1F5F9),
    error = Rojo,
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
)

private val formas = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun TutoriasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colores,
        shapes = formas,
        content = content,
    )
}

/** Convierte "#6750A4" en Color. */
fun colorDesdeHex(hex: String): Color =
    runCatching { Color(("FF" + hex.removePrefix("#")).toLong(16)) }
        .getOrDefault(Indigo)
