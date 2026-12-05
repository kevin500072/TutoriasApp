package com.tutorias.backend.database

import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.mindrot.jbcrypt.BCrypt

/**
 * Datos de ejemplo para que la app tenga contenido desde el primer arranque.
 * Solo se insertan si la tabla de materias está vacía.
 * Usuario demo: alumno@demo.com / 123456
 */
object DatosIniciales {

    fun insertarSiEstaVacio() {
        if (Materias.selectAll().count() > 0) return

        val materias = listOf(
            Triple("Programación Móvil", "Kotlin, Compose y apps multiplataforma", "#6750A4"),
            Triple("Bases de Datos", "Modelo relacional, SQL y MySQL", "#0B6E4F"),
            Triple("Cálculo Diferencial", "Límites, derivadas y aplicaciones", "#C2410C"),
            Triple("Inglés Técnico", "Lectura y conversación para ingeniería", "#1D4ED8"),
            Triple("Física", "Cinemática, dinámica y energía", "#B45309"),
            Triple("Redes de Computadoras", "Modelo OSI, TCP/IP y subnetting", "#0E7490"),
        )

        val tutoresPorMateria = mapOf(
            0 to listOf(
                listOf("Ing. Laura Méndez", "laura.mendez@tutorias.edu", "Desarrollo Android y KMP", "Edificio C - 12"),
                listOf("Ing. Carlos Ruiz", "carlos.ruiz@tutorias.edu", "Jetpack Compose y UI/UX", "Edificio C - 08"),
            ),
            1 to listOf(
                listOf("Mtra. Sofía Torres", "sofia.torres@tutorias.edu", "SQL avanzado y normalización", "Lab. Cómputo 2"),
                listOf("Ing. Andrés Vega", "andres.vega@tutorias.edu", "MySQL y diseño de esquemas", "Edificio B - 03"),
            ),
            2 to listOf(
                listOf("Dra. Patricia Lozano", "patricia.lozano@tutorias.edu", "Cálculo y álgebra", "Edificio A - 21"),
            ),
            3 to listOf(
                listOf("Lic. Daniel Brooks", "daniel.brooks@tutorias.edu", "Conversación y TOEFL", "Centro de Idiomas"),
                listOf("Mtra. Elena Ríos", "elena.rios@tutorias.edu", "Inglés técnico y redacción", "Centro de Idiomas"),
            ),
            4 to listOf(
                listOf("Dr. Miguel Herrera", "miguel.herrera@tutorias.edu", "Mecánica clásica", "Lab. Física"),
            ),
            5 to listOf(
                listOf("Ing. Fernanda Castillo", "fernanda.castillo@tutorias.edu", "Cisco y configuración de routers", "Lab. Redes"),
            ),
        )

        materias.forEachIndexed { index, (nombre, descripcion, color) ->
            val materiaId: EntityID<Int> = Materias.insertAndGetId {
                it[Materias.nombre] = nombre
                it[Materias.descripcion] = descripcion
                it[Materias.color] = color
            }
            tutoresPorMateria[index].orEmpty().forEachIndexed { i, t ->
                Tutores.insert {
                    it[Tutores.nombre] = t[0]
                    it[Tutores.correo] = t[1]
                    it[Tutores.especialidad] = t[2]
                    it[Tutores.cubiculo] = t[3]
                    it[Tutores.calificacion] = if (i % 2 == 0) 4.9 else 4.6
                    it[Tutores.materiaId] = materiaId
                }
            }
        }

        if (Usuarios.selectAll().count() == 0L) {
            Usuarios.insert {
                it[nombre] = "Alumno Demo"
                it[correo] = "alumno@demo.com"
                it[passwordHash] = BCrypt.hashpw("123456", BCrypt.gensalt())
                it[matricula] = "A00012345"
                it[carrera] = "Ingeniería en Sistemas"
            }
        }
    }
}
