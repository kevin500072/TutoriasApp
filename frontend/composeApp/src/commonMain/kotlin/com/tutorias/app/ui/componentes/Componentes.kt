package com.tutorias.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tutorias.app.data.Materia
import com.tutorias.app.data.Sesion
import com.tutorias.app.data.Tutor
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.theme.Ambar
import com.tutorias.app.ui.theme.AmbarClaro
import com.tutorias.app.ui.theme.Gris
import com.tutorias.app.ui.theme.GrisClaro
import com.tutorias.app.ui.theme.Indigo
import com.tutorias.app.ui.theme.IndigoClaro
import com.tutorias.app.ui.theme.Rojo
import com.tutorias.app.ui.theme.RojoClaro
import com.tutorias.app.ui.theme.Verde
import com.tutorias.app.ui.theme.VerdeClaro
import com.tutorias.app.ui.theme.colorDesdeHex

// =====================================================================
//  Estructura común de cada pantalla: barra superior + contenido
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBase(
    titulo: String,
    alRegresar: (() -> Unit)? = null,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    acciones: @Composable RowScope.() -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Los insets inferiores los maneja la barra de navegación principal
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(titulo, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (alRegresar != null) {
                        IconButton(onClick = alRegresar) {
                            Icon(Iconos.Atras, contentDescription = "Regresar")
                        }
                    }
                },
                actions = acciones,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        content = contenido,
    )
}

// =====================================================================
//  Estados: cargando / error / vacío  (buena práctica de UX)
// =====================================================================

@Composable
fun VistaCargando(texto: String = "Cargando...") {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun VistaError(mensaje: String, alReintentar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(RojoClaro),
            contentAlignment = Alignment.Center,
        ) { Text("!", color = Rojo, fontSize = 32.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(16.dp))
        Text("Algo salió mal", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            mensaje,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 420.dp),
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = alReintentar) {
            Icon(Iconos.Refrescar, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Reintentar")
        }
    }
}

@Composable
fun VistaVacia(
    icono: ImageVector,
    titulo: String,
    mensaje: String,
    textoAccion: String? = null,
    alAccion: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(72.dp).clip(CircleShape).background(IndigoClaro),
            contentAlignment = Alignment.Center,
        ) { Icon(icono, contentDescription = null, tint = Indigo, modifier = Modifier.size(36.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(mensaje, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (textoAccion != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = alAccion) { Text(textoAccion) }
        }
    }
}

// =====================================================================
//  Piezas pequeñas reutilizables
// =====================================================================

@Composable
fun Avatar(nombre: String, color: Color = Indigo, tamano: Dp = 48.dp) {
    Box(
        modifier = Modifier.size(tamano).clip(CircleShape).background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            iniciales(nombre),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = (tamano.value * 0.36f).sp,
        )
    }
}

@Composable
fun FilaInfo(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Gris, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = Gris)
    }
}

@Composable
fun EtiquetaEstado(estado: String) {
    val (fondo, texto, etiqueta) = when (estado) {
        "PENDIENTE" -> Triple(AmbarClaro, Ambar, "Pendiente")
        "CONFIRMADA" -> Triple(IndigoClaro, Indigo, "Confirmada")
        "COMPLETADA" -> Triple(VerdeClaro, Verde, "Completada")
        "CANCELADA" -> Triple(RojoClaro, Rojo, "Cancelada")
        else -> Triple(GrisClaro, Gris, estado)
    }
    Surface(color = fondo, shape = RoundedCornerShape(50)) {
        Text(
            etiqueta,
            color = texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier,
    )
}

// =====================================================================
//  Tarjetas
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaMateria(materia: Materia, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = colorDesdeHex(materia.color)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(color))
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) { Icon(Iconos.Materias, contentDescription = null, tint = color) }
            Spacer(Modifier.height(12.dp))
            Text(materia.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                materia.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (materia.totalTutores == 1) "1 tutor disponible" else "${materia.totalTutores} tutores disponibles",
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaTutor(tutor: Tutor, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(tutor.nombre)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(tutor.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(tutor.especialidad, style = MaterialTheme.typography.bodySmall, color = Gris)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Calificacion(tutor.calificacion)
                    FilaInfo(Iconos.Lugar, tutor.cubiculo)
                }
            }
            Icon(Iconos.Siguiente, contentDescription = null, tint = Gris)
        }
    }
}

@Composable
fun Calificacion(valor: Double) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Iconos.Estrella, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            ((valor * 10).toInt() / 10.0).toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun TarjetaSesion(sesion: Sesion, onCancelar: (() -> Unit)?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Bloque de fecha estilo calendario
                Column(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(IndigoClaro)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(diaDeFecha(sesion.fecha), color = Indigo, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(mesDeFecha(sesion.fecha), color = Indigo, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(sesion.materiaNombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(sesion.tutorNombre, style = MaterialTheme.typography.bodyMedium, color = Gris)
                }
                EtiquetaEstado(sesion.estado)
            }
            Spacer(Modifier.height(12.dp))
            Text("\"${sesion.tema}\"", style = MaterialTheme.typography.bodyMedium)
            sesion.foto?.let { com.tutorias.app.ui.FotoDuda(it) }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FilaInfo(Iconos.Reloj, "${sesion.hora} h")
                FilaInfo(
                    Iconos.Lugar,
                    if (sesion.modalidad == "EN_LINEA") "En línea" else sesion.cubiculo,
                )
            }
            if (onCancelar != null) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar tutoría", color = Rojo)
                }
            }
        }
    }
}

// =====================================================================
//  Utilidades de texto
// =====================================================================

fun iniciales(nombre: String): String =
    nombre.split(" ")
        .filter { it.isNotBlank() && !it.endsWith(".") }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

private val meses = listOf("ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC")

/** "2026-12-10" -> "10" */
fun diaDeFecha(fecha: String): String = fecha.split("-").getOrNull(2)?.trimStart('0') ?: fecha

/** "2026-12-10" -> "DIC" */
fun mesDeFecha(fecha: String): String =
    fecha.split("-").getOrNull(1)?.toIntOrNull()?.let { meses.getOrNull(it - 1) } ?: ""

/** "2026-12-10" -> "10 DIC 2026" */
fun fechaLarga(fecha: String): String =
    "${diaDeFecha(fecha)} ${mesDeFecha(fecha)} ${fecha.split("-").firstOrNull().orEmpty()}"
