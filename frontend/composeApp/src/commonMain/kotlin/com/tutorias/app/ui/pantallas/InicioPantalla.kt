package com.tutorias.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tutorias.app.data.Materia
import com.tutorias.app.data.SesionUsuario
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.componentes.PantallaBase
import com.tutorias.app.ui.componentes.TarjetaMateria
import com.tutorias.app.ui.componentes.TarjetaSesion
import com.tutorias.app.ui.componentes.TituloSeccion
import com.tutorias.app.ui.componentes.VistaCargando
import com.tutorias.app.ui.componentes.VistaVacia
import com.tutorias.app.ui.theme.Indigo
import com.tutorias.app.viewmodel.MateriasViewModel
import com.tutorias.app.viewmodel.SesionesViewModel
import com.tutorias.app.viewmodel.UiState

/** Pantalla de bienvenida: resumen, próxima tutoría y accesos rápidos a materias. */
@Composable
fun InicioPantalla(
    irAMaterias: () -> Unit,
    irAMateria: (Materia) -> Unit,
    irASesiones: () -> Unit,
    materiasVm: MateriasViewModel = viewModel(key = "materias") { MateriasViewModel() },
    sesionesVm: SesionesViewModel = viewModel(key = "sesiones") { SesionesViewModel() },
) {
    val usuario by SesionUsuario.usuario.collectAsState()
    val materias by materiasVm.estado.collectAsState()
    val sesiones by sesionesVm.estado.collectAsState()

    LaunchedEffect(Unit) { sesionesVm.cargar() }

    PantallaBase(titulo = "Inicio") { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // ---- Encabezado ----
            item {
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Indigo, Color(0xFF7C3AED))))
                        .padding(24.dp)
                ) {
                    Text(
                        "Hola, ${usuario?.nombre?.substringBefore(" ") ?: ""}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("¿En qué materia necesitas apoyo hoy?", color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = irAMaterias,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Indigo),
                    ) {
                        Icon(Iconos.Buscar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Buscar tutoría")
                    }
                }
            }

            // ---- Resumen ----
            item {
                val lista = (sesiones as? UiState.Exito)?.datos.orEmpty()
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Resumen("Próximas", lista.count { SesionesViewModel.esProxima(it) }.toString(), Modifier.weight(1f))
                    Resumen("Completadas", lista.count { it.estado == "COMPLETADA" }.toString(), Modifier.weight(1f))
                    Resumen("Total", lista.size.toString(), Modifier.weight(1f))
                }
            }

            // ---- Próxima tutoría ----
            item { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TituloSeccion("Tu próxima tutoría", Modifier.weight(1f))
                    TextButton(onClick = irASesiones) { Text("Ver todas") }
                }
                when (val s = sesiones) {
                    is UiState.Cargando -> VistaCargando()
                    is UiState.Error -> Text(s.mensaje, color = MaterialTheme.colorScheme.error)
                    is UiState.Exito -> {
                        val proxima = s.datos.firstOrNull { SesionesViewModel.esProxima(it) }
                        if (proxima != null) TarjetaSesion(proxima, onCancelar = null)
                        else VistaVacia(
                            Iconos.Sesiones,
                            "Sin tutorías agendadas",
                            "Elige una materia y reserva tu primera asesoría.",
                        )
                    }
                }
            } }

            // ---- Materias ----
            item { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TituloSeccion("Materias", Modifier.weight(1f))
                    TextButton(onClick = irAMaterias) { Text("Ver todas") }
                }
                when (val m = materias) {
                    is UiState.Cargando -> VistaCargando()
                    is UiState.Error -> Text(m.mensaje, color = MaterialTheme.colorScheme.error)
                    is UiState.Exito -> LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(m.datos, key = { it.id }) { materia ->
                            TarjetaMateria(materia, onClick = { irAMateria(materia) }, modifier = Modifier.width(220.dp))
                        }
                    }
                }
            } }
        }
    }
}

@Composable
private fun Resumen(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Indigo)
            Text(titulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
