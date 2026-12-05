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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tutorias.app.data.ApiConfig
import com.tutorias.app.data.Sesion
import com.tutorias.app.data.SesionUsuario
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.componentes.Avatar
import com.tutorias.app.ui.componentes.PantallaBase
import com.tutorias.app.ui.componentes.TarjetaSesion
import com.tutorias.app.ui.componentes.VistaCargando
import com.tutorias.app.ui.componentes.VistaError
import com.tutorias.app.ui.componentes.VistaVacia
import com.tutorias.app.ui.componentes.fechaLarga
import com.tutorias.app.ui.theme.Gris
import com.tutorias.app.ui.theme.Rojo
import com.tutorias.app.viewmodel.FiltroSesiones
import com.tutorias.app.viewmodel.SesionesViewModel
import com.tutorias.app.viewmodel.UiState

// =====================================================================
//  MIS SESIONES: filtro Próximas / Historial + cancelar con confirmación
// =====================================================================
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MisSesionesPantalla(
    irAMaterias: () -> Unit,
    vm: SesionesViewModel = viewModel(key = "sesiones") { SesionesViewModel() },
) {
    val estado by vm.estado.collectAsState()
    val filtro by vm.filtro.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var porCancelar by remember { mutableStateOf<Sesion?>(null) }

    LaunchedEffect(Unit) { vm.cargar() }
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    // Diálogo de confirmación (UX: evitar cancelaciones accidentales)
    porCancelar?.let { sesion ->
        AlertDialog(
            onDismissRequest = { porCancelar = null },
            title = { Text("¿Cancelar tutoría?") },
            text = { Text("${sesion.materiaNombre} con ${sesion.tutorNombre} el ${fechaLarga(sesion.fecha)} a las ${sesion.hora} h.") },
            confirmButton = {
                Button(
                    onClick = { vm.cancelar(sesion); porCancelar = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                ) { Text("Sí, cancelar") }
            },
            dismissButton = { TextButton(onClick = { porCancelar = null }) { Text("No") } },
        )
    }

    PantallaBase(
        titulo = "Mis sesiones",
        snackbar = snackbar,
        acciones = { IconButton(onClick = vm::cargar) { Icon(Iconos.Refrescar, contentDescription = "Recargar") } },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FiltroSesiones.entries.forEach { f ->
                    FilterChip(
                        selected = filtro == f,
                        onClick = { vm.onFiltro(f) },
                        label = { Text(f.titulo) },
                    )
                }
            }
            when (val s = estado) {
                is UiState.Cargando -> VistaCargando("Cargando tus sesiones...")
                is UiState.Error -> VistaError(s.mensaje, vm::cargar)
                is UiState.Exito -> {
                    val lista = s.datos.filter {
                        if (filtro == FiltroSesiones.PROXIMAS) SesionesViewModel.esProxima(it)
                        else !SesionesViewModel.esProxima(it)
                    }
                    if (lista.isEmpty()) {
                        VistaVacia(
                            Iconos.Sesiones,
                            if (filtro == FiltroSesiones.PROXIMAS) "No tienes tutorías próximas" else "Aún no hay historial",
                            "Las tutorías que agendes aparecerán aquí.",
                            textoAccion = if (filtro == FiltroSesiones.PROXIMAS) "Agendar tutoría" else null,
                            alAccion = irAMaterias,
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 340.dp),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(lista, key = { it.id }) { sesion ->
                                TarjetaSesion(
                                    sesion,
                                    onCancelar = if (SesionesViewModel.esProxima(sesion)) {
                                        { porCancelar = sesion }
                                    } else null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
//  PERFIL
// =====================================================================
@Composable
fun PerfilPantalla(
    alCerrarSesion: () -> Unit,
    vm: SesionesViewModel = viewModel(key = "sesiones") { SesionesViewModel() },
) {
    val usuario by SesionUsuario.usuario.collectAsState()
    val estado by vm.estado.collectAsState()
    var confirmarSalida by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.cargar() }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres salir?") },
            confirmButton = { Button(onClick = { confirmarSalida = false; alCerrarSesion() }) { Text("Salir") } },
            dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } },
        )
    }

    PantallaBase(titulo = "Perfil") { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val u = usuario ?: return@Column
                Avatar(u.nombre, tamano = 96.dp)
                Spacer(Modifier.height(12.dp))
                Text(u.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(u.correo, color = Gris)
                Spacer(Modifier.height(20.dp))

                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(vertical = 8.dp)) {
                        DatoPerfil("Matrícula", u.matricula ?: "—")
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        DatoPerfil("Carrera", u.carrera ?: "—")
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        val total = (estado as? UiState.Exito)?.datos?.size
                        DatoPerfil("Tutorías agendadas", total?.toString() ?: "...")
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        DatoPerfil("Servidor", ApiConfig.baseUrl)
                    }
                }
                Spacer(Modifier.height(24.dp))
                OutlinedButton(
                    onClick = { confirmarSalida = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Icon(Iconos.Salir, contentDescription = null, tint = Rojo)
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión", color = Rojo)
                }
            }
        }
    }
}

@Composable
private fun DatoPerfil(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, color = Gris, modifier = Modifier.weight(1f))
        Text(valor, fontWeight = FontWeight.Medium)
    }
}
