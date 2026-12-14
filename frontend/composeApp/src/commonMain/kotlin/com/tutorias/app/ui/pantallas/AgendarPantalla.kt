package com.tutorias.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tutorias.app.data.Tutor
import com.tutorias.app.ui.BotonCamara
import com.tutorias.app.ui.FotoDuda
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.componentes.Avatar
import com.tutorias.app.ui.componentes.PantallaBase
import com.tutorias.app.ui.componentes.VistaCargando
import com.tutorias.app.ui.componentes.VistaError
import com.tutorias.app.ui.componentes.fechaLarga
import com.tutorias.app.ui.theme.Gris
import com.tutorias.app.ui.theme.GrisClaro
import com.tutorias.app.ui.theme.Indigo
import com.tutorias.app.ui.theme.Rojo
import com.tutorias.app.ui.theme.Verde
import com.tutorias.app.ui.theme.VerdeClaro
import com.tutorias.app.viewmodel.AgendarViewModel
import com.tutorias.app.viewmodel.UiState

/**
 * Reserva paso a paso:
 *   1. Elegir día   2. Elegir hora libre   3. Tema y modalidad   -> Confirmar
 */
@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AgendarPantalla(
    tutor: Tutor,
    alRegresar: () -> Unit,
    alTerminar: () -> Unit,
    vm: AgendarViewModel = viewModel(key = "agendar-${tutor.id}") { AgendarViewModel(tutor) },
) {
    val estado by vm.estado.collectAsState()

    // Diálogo de éxito
    estado.sesionCreada?.let { sesion ->
        AlertDialog(
            onDismissRequest = { vm.reiniciar(); alTerminar() },
            icon = {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(VerdeClaro),
                    contentAlignment = Alignment.Center,
                ) { Icon(Iconos.Check, contentDescription = null, tint = Verde) }
            },
            title = { Text("¡Tutoría agendada!") },
            text = {
                Text("${sesion.materiaNombre} con ${sesion.tutorNombre}\n${fechaLarga(sesion.fecha)} a las ${sesion.hora} h")
            },
            confirmButton = { Button(onClick = { vm.reiniciar(); alTerminar() }) { Text("Ver mis sesiones") } },
        )
    }

    PantallaBase(titulo = "Agendar tutoría", alRegresar = alRegresar) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 720.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Tutor seleccionado
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(tutor.nombre)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tutor.nombre, fontWeight = FontWeight.SemiBold)
                        Text(tutor.materiaNombre, color = Gris, style = MaterialTheme.typography.bodySmall)
                    }
                }

                // ---- Paso 1: día ----
                Paso(1, "Elige el día")
                when (val d = estado.dias) {
                    is UiState.Cargando -> VistaCargando()
                    is UiState.Error -> VistaError(d.mensaje, vm::cargarDias)
                    is UiState.Exito -> LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(d.datos, key = { it.fecha }) { dia ->
                            val seleccionado = dia.fecha == estado.fecha
                            Column(
                                Modifier
                                    .width(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (seleccionado) Indigo else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, if (seleccionado) Indigo else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .clickable { vm.elegirFecha(dia.fecha) }
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                val color = if (seleccionado) Color.White else MaterialTheme.colorScheme.onSurface
                                Text(dia.diaSemana, color = color, style = MaterialTheme.typography.labelMedium)
                                Text(dia.diaMes.substringBefore(" "), color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                                Text(dia.diaMes.substringAfter(" "), color = color, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // ---- Paso 2: hora ----
                Paso(2, "Elige la hora")
                when (val h = estado.horarios) {
                    null -> Text("Primero elige un día", color = Gris)
                    is UiState.Cargando -> CircularProgressIndicator(Modifier.size(28.dp))
                    is UiState.Error -> Text(h.mensaje, color = Rojo)
                    is UiState.Exito -> FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        h.datos.forEach { horario ->
                            val seleccionado = horario.hora == estado.hora
                            val fondo = when {
                                seleccionado -> Indigo
                                !horario.disponible -> GrisClaro
                                else -> MaterialTheme.colorScheme.surface
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(fondo)
                                    .border(1.dp, if (seleccionado) Indigo else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .clickable(enabled = horario.disponible) { vm.elegirHora(horario.hora) }
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    horario.hora,
                                    color = when {
                                        seleccionado -> Color.White
                                        !horario.disponible -> Gris
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    textDecoration = if (horario.disponible) null else TextDecoration.LineThrough,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                // ---- Paso 3: detalles ----
                Paso(3, "Detalles")
                OutlinedTextField(
                    value = estado.tema,
                    onValueChange = vm::onTema,
                    label = { Text("¿Qué tema quieres revisar?") },
                    placeholder = { Text("Ej. Navegación en Compose") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                // Sensor: cámara del celular para adjuntar una foto de la duda
                BotonCamara(alTomarFoto = vm::onFoto)
                estado.foto?.let { FotoDuda(it) }
                val opciones = listOf("PRESENCIAL" to "Presencial", "EN_LINEA" to "En línea")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    opciones.forEachIndexed { i, (valor, texto) ->
                        SegmentedButton(
                            selected = estado.modalidad == valor,
                            onClick = { vm.onModalidad(valor) },
                            shape = SegmentedButtonDefaults.itemShape(index = i, count = opciones.size),
                        ) { Text(texto) }
                    }
                }

                estado.error?.let { Text(it, color = Rojo) }

                Button(
                    onClick = vm::confirmar,
                    enabled = estado.puedeConfirmar,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    if (estado.enviando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Confirmar reserva")
                }
                TextButton(onClick = alRegresar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
            }
        }
    }
}

@Composable
private fun Paso(numero: Int, titulo: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(Indigo),
            contentAlignment = Alignment.Center,
        ) { Text("$numero", color = Color.White, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(10.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
