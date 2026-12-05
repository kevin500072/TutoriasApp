package com.tutorias.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tutorias.app.data.SesionUsuario
import com.tutorias.app.navegacion.Navegador
import com.tutorias.app.navegacion.Pantalla
import com.tutorias.app.navegacion.Pestana
import com.tutorias.app.ui.Iconos
import com.tutorias.app.ui.pantallas.AgendarPantalla
import com.tutorias.app.ui.pantallas.DetalleTutorPantalla
import com.tutorias.app.ui.pantallas.InicioPantalla
import com.tutorias.app.ui.pantallas.LoginPantalla
import com.tutorias.app.ui.pantallas.MateriasPantalla
import com.tutorias.app.ui.pantallas.MisSesionesPantalla
import com.tutorias.app.ui.pantallas.PerfilPantalla
import com.tutorias.app.ui.pantallas.RegistroPantalla
import com.tutorias.app.ui.pantallas.TutoresPantalla
import com.tutorias.app.ui.theme.TutoriasTheme

/** Ancho a partir del cual se usa el diseño de escritorio/web (menú lateral). */
private val ANCHO_EXPANDIDO = 840.dp

/**
 * Raíz de la UI. La MISMA función se usa en Android (MainActivity) y en Web (main.kt).
 */
@Composable
fun App() {
    TutoriasTheme {
        val navegador = remember { Navegador(Pantalla.Login) }

        // Botón atrás del sistema (Android) -> regresar en la pila
        ManejarBotonAtras(habilitado = navegador.puedeRegresar) { navegador.regresar() }

        val actual = navegador.actual
        if (actual == Pantalla.Login || actual == Pantalla.Registro) {
            // Pantallas de acceso: sin barra de navegación
            ContenidoPantalla(navegador)
        } else {
            MarcoAdaptable(navegador)
        }
    }
}

/**
 * NAVEGACIÓN ADAPTABLE (UI/UX en móvil y web):
 *  - Pantalla angosta (celular): barra inferior NavigationBar.
 *  - Pantalla ancha (navegador/tablet): menú lateral NavigationRail.
 */
@Composable
private fun MarcoAdaptable(navegador: Navegador) {
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val esAncho = maxWidth >= ANCHO_EXPANDIDO

        if (esAncho) {
            Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Iconos.Materias, contentDescription = "Tutorías", tint = Color.White) }
                        Text("Tutorías", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(24.dp))
                    },
                ) {
                    Pestana.entries.forEach { pestana ->
                        NavigationRailItem(
                            selected = navegador.pestanaActual == pestana,
                            onClick = { navegador.cambiarPestana(pestana) },
                            icon = { Icon(pestana.icono, contentDescription = pestana.titulo) },
                            label = { Text(pestana.titulo) },
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
                VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    // En web el contenido se limita a un ancho cómodo de lectura
                    Box(Modifier.fillMaxHeight().widthIn(max = 1200.dp).fillMaxWidth()) {
                        ContenidoPantalla(navegador)
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        Pestana.entries.forEach { pestana ->
                            NavigationBarItem(
                                selected = navegador.pestanaActual == pestana,
                                onClick = { navegador.cambiarPestana(pestana) },
                                icon = { Icon(pestana.icono, contentDescription = pestana.titulo) },
                                label = { Text(pestana.titulo) },
                            )
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    ContenidoPantalla(navegador)
                }
            }
        }
    }
}

/** Estado que anima AnimatedContent: la pantalla y qué tan profunda está en la pila. */
private data class Destino(val pantalla: Pantalla, val profundidad: Int)

/**
 * Decide qué pantalla dibujar según el tope de la pila, con animación al cambiar.
 * Avanzar = entra desde la derecha; regresar = entra desde la izquierda.
 */
@Composable
private fun ContenidoPantalla(navegador: Navegador) {
    AnimatedContent(
        targetState = Destino(navegador.actual, navegador.profundidad),
        transitionSpec = {
            val avanzando = targetState.profundidad > initialState.profundidad
            val regresando = targetState.profundidad < initialState.profundidad
            when {
                avanzando -> (slideInHorizontally(tween(250)) { it / 4 } + fadeIn(tween(250))) togetherWith
                    fadeOut(tween(150))
                regresando -> (slideInHorizontally(tween(250)) { -it / 4 } + fadeIn(tween(250))) togetherWith
                    (slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(150)))
                else -> fadeIn(tween(200)) togetherWith fadeOut(tween(120))
            }
        },
        label = "navegacion",
    ) { destino ->
        when (val p = destino.pantalla) {
            Pantalla.Login -> LoginPantalla(
                alEntrar = { navegador.reiniciar(Pantalla.Inicio) },
                irARegistro = { navegador.ir(Pantalla.Registro) },
            )
            Pantalla.Registro -> RegistroPantalla(
                alEntrar = { navegador.reiniciar(Pantalla.Inicio) },
                alRegresar = { navegador.regresar() },
            )
            Pantalla.Inicio -> InicioPantalla(
                irAMaterias = { navegador.cambiarPestana(Pestana.MATERIAS) },
                irAMateria = { navegador.ir(Pantalla.TutoresDeMateria(it.id, it.nombre)) },
                irASesiones = { navegador.cambiarPestana(Pestana.SESIONES) },
            )
            Pantalla.Materias -> MateriasPantalla(
                irAMateria = { navegador.ir(Pantalla.TutoresDeMateria(it.id, it.nombre)) },
            )
            Pantalla.MisSesiones -> MisSesionesPantalla(
                irAMaterias = { navegador.cambiarPestana(Pestana.MATERIAS) },
            )
            Pantalla.Perfil -> PerfilPantalla(
                alCerrarSesion = {
                    SesionUsuario.cerrar()
                    navegador.reiniciar(Pantalla.Login)
                },
            )
            is Pantalla.TutoresDeMateria -> TutoresPantalla(
                materiaId = p.materiaId,
                materiaNombre = p.materiaNombre,
                alRegresar = { navegador.regresar() },
                irATutor = { navegador.ir(Pantalla.DetalleTutor(it.id)) },
            )
            is Pantalla.DetalleTutor -> DetalleTutorPantalla(
                tutorId = p.tutorId,
                alRegresar = { navegador.regresar() },
                irAAgendar = { navegador.ir(Pantalla.Agendar(it)) },
            )
            is Pantalla.Agendar -> AgendarPantalla(
                tutor = p.tutor,
                alRegresar = { navegador.regresar() },
                alTerminar = { navegador.cambiarPestana(Pestana.SESIONES) },
            )
        }
    }
}
