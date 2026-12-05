package com.tutorias.app.navegacion

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.vector.ImageVector
import com.tutorias.app.data.Tutor
import com.tutorias.app.ui.Iconos

/**
 * Todas las pantallas de la app.
 * Las que llevan datos (data class) reciben parámetros, igual que una ruta con argumentos.
 */
sealed interface Pantalla {
    data object Login : Pantalla
    data object Registro : Pantalla

    // Pestañas principales
    data object Inicio : Pantalla
    data object Materias : Pantalla
    data object MisSesiones : Pantalla
    data object Perfil : Pantalla

    // Pantallas de detalle
    data class TutoresDeMateria(val materiaId: Int, val materiaNombre: String) : Pantalla
    data class DetalleTutor(val tutorId: Int) : Pantalla
    data class Agendar(val tutor: Tutor) : Pantalla
}

/** Pestañas de la barra de navegación (abajo en móvil, lateral en web). */
enum class Pestana(val titulo: String, val pantalla: Pantalla) {
    INICIO("Inicio", Pantalla.Inicio),
    MATERIAS("Materias", Pantalla.Materias),
    SESIONES("Mis sesiones", Pantalla.MisSesiones),
    PERFIL("Perfil", Pantalla.Perfil);

    val icono: ImageVector
        get() = when (this) {
            INICIO -> Iconos.Inicio
            MATERIAS -> Iconos.Materias
            SESIONES -> Iconos.Sesiones
            PERFIL -> Iconos.Perfil
        }
}

/**
 * Navegador con pila (back stack):
 *  - ir()            -> apila una pantalla (avanzar)
 *  - regresar()      -> quita la pantalla de arriba (atrás)
 *  - cambiarPestana()-> reinicia la pila en la raíz de esa pestaña
 * Como la pila es un mutableStateList, Compose redibuja automáticamente al cambiar.
 */
class Navegador(inicial: Pantalla) {
    private val pila = mutableStateListOf(inicial)

    val actual: Pantalla get() = pila.last()
    val raiz: Pantalla get() = pila.first()
    val puedeRegresar: Boolean get() = pila.size > 1
    val profundidad: Int get() = pila.size

    fun ir(pantalla: Pantalla) {
        pila.add(pantalla)
    }

    fun regresar() {
        if (pila.size > 1) pila.removeAt(pila.lastIndex)
    }

    fun cambiarPestana(pestana: Pestana) {
        reiniciar(pestana.pantalla)
    }

    fun reiniciar(pantalla: Pantalla) {
        pila.clear()
        pila.add(pantalla)
    }

    val pestanaActual: Pestana?
        get() = Pestana.entries.firstOrNull { it.pantalla == raiz }
}
