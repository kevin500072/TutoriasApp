package com.tutorias.app.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tutorias.app.data.Materia
import com.tutorias.app.data.Tutor
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.componentes.Avatar
import com.tutorias.app.ui.componentes.Calificacion
import com.tutorias.app.ui.componentes.PantallaBase
import com.tutorias.app.ui.componentes.TarjetaMateria
import com.tutorias.app.ui.componentes.TarjetaTutor
import com.tutorias.app.ui.componentes.VistaCargando
import com.tutorias.app.ui.componentes.VistaError
import com.tutorias.app.ui.componentes.VistaVacia
import com.tutorias.app.ui.theme.Gris
import com.tutorias.app.viewmodel.DetalleTutorViewModel
import com.tutorias.app.viewmodel.MateriasViewModel
import com.tutorias.app.viewmodel.TutoresViewModel
import com.tutorias.app.viewmodel.UiState

// =====================================================================
//  MATERIAS: buscador + cuadrícula adaptable (1 columna en celular, varias en web)
// =====================================================================
@Composable
fun MateriasPantalla(
    irAMateria: (Materia) -> Unit,
    vm: MateriasViewModel = viewModel(key = "materias") { MateriasViewModel() },
) {
    val estado by vm.estado.collectAsState()
    val busqueda by vm.busqueda.collectAsState()

    PantallaBase(
        titulo = "Materias",
        acciones = {
            IconButton(onClick = vm::cargar) { Icon(Iconos.Refrescar, contentDescription = "Recargar") }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = vm::onBusqueda,
                placeholder = { Text("Buscar materia...") },
                leadingIcon = { Icon(Iconos.Buscar, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when (val s = estado) {
                is UiState.Cargando -> VistaCargando("Cargando materias...")
                is UiState.Error -> VistaError(s.mensaje, vm::cargar)
                is UiState.Exito -> {
                    val filtradas = s.datos.filter {
                        it.nombre.contains(busqueda, ignoreCase = true) ||
                            it.descripcion.contains(busqueda, ignoreCase = true)
                    }
                    if (filtradas.isEmpty()) {
                        VistaVacia(Iconos.Buscar, "Sin resultados", "No hay materias que coincidan con \"$busqueda\".")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 240.dp),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(filtradas, key = { it.id }) { materia ->
                                TarjetaMateria(materia, onClick = { irAMateria(materia) })
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
//  TUTORES DE UNA MATERIA
// =====================================================================
@Composable
fun TutoresPantalla(
    materiaId: Int,
    materiaNombre: String,
    alRegresar: () -> Unit,
    irATutor: (Tutor) -> Unit,
    vm: TutoresViewModel = viewModel(key = "tutores-$materiaId") { TutoresViewModel(materiaId) },
) {
    val estado by vm.estado.collectAsState()

    PantallaBase(titulo = materiaNombre, alRegresar = alRegresar) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
        when (val s = estado) {
            is UiState.Cargando -> VistaCargando("Buscando tutores...")
            is UiState.Error -> VistaError(s.mensaje, vm::cargar)
            is UiState.Exito -> if (s.datos.isEmpty()) {
                VistaVacia(Iconos.Perfil, "Sin tutores", "Esta materia aún no tiene tutores asignados.")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 340.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            "${s.datos.size} tutor(es) disponibles. Toca uno para ver su información.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(s.datos, key = { it.id }) { tutor ->
                        TarjetaTutor(tutor, onClick = { irATutor(tutor) })
                    }
                }
            }
        }
        }
    }
}

// =====================================================================
//  DETALLE DEL TUTOR
// =====================================================================
@Composable
fun DetalleTutorPantalla(
    tutorId: Int,
    alRegresar: () -> Unit,
    irAAgendar: (Tutor) -> Unit,
    vm: DetalleTutorViewModel = viewModel(key = "tutor-$tutorId") { DetalleTutorViewModel(tutorId) },
) {
    val estado by vm.estado.collectAsState()

    PantallaBase(titulo = "Tutor", alRegresar = alRegresar) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
        when (val s = estado) {
            is UiState.Cargando -> VistaCargando()
            is UiState.Error -> VistaError(s.mensaje, vm::cargar)
            is UiState.Exito -> {
                val tutor = s.datos
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Avatar(tutor.nombre, tamano = 96.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(tutor.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(tutor.materiaNombre, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Calificacion(tutor.calificacion)
                        Spacer(Modifier.height(20.dp))

                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Column(Modifier.padding(vertical = 8.dp)) {
                                DatoTutor(Iconos.Materias, "Especialidad", tutor.especialidad)
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                DatoTutor(Iconos.Lugar, "Cubículo", tutor.cubiculo)
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                DatoTutor(Iconos.Correo, "Correo", tutor.correo)
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                DatoTutor(Iconos.Reloj, "Horario", "Lunes a viernes · 9:00 a 18:00")
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { irAAgendar(tutor) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Icon(Iconos.Sesiones, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Agendar tutoría")
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun DatoTutor(icono: ImageVector, etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = Gris)
            Text(valor, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
