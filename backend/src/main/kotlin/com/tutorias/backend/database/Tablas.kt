package com.tutorias.backend.database

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.ReferenceOption

/*
 * Tablas de MySQL definidas con Exposed.
 * Relaciones:
 *   materias 1 ── N tutores
 *   usuarios 1 ── N sesiones   (el alumno que agenda)
 *   tutores  1 ── N sesiones   (el tutor que atiende)
 */

object Usuarios : IntIdTable("usuarios") {
    val nombre = varchar("nombre", 100)
    val correo = varchar("correo", 120).uniqueIndex()
    val passwordHash = varchar("password_hash", 100)
    val matricula = varchar("matricula", 20).nullable()
    val carrera = varchar("carrera", 100).nullable()
}

object Materias : IntIdTable("materias") {
    val nombre = varchar("nombre", 80)
    val descripcion = varchar("descripcion", 255)
    val color = varchar("color", 9) // color en hexadecimal para la tarjeta en la UI
}

object Tutores : IntIdTable("tutores") {
    val nombre = varchar("nombre", 100)
    val correo = varchar("correo", 120)
    val especialidad = varchar("especialidad", 150)
    val cubiculo = varchar("cubiculo", 50)
    val calificacion = double("calificacion").default(5.0)
    val materiaId = reference("materia_id", Materias, onDelete = ReferenceOption.CASCADE)
}

object Sesiones : IntIdTable("sesiones") {
    val alumnoId = reference("alumno_id", Usuarios, onDelete = ReferenceOption.CASCADE)
    val tutorId = reference("tutor_id", Tutores, onDelete = ReferenceOption.CASCADE)
    val fecha = varchar("fecha", 10)        // formato yyyy-MM-dd
    val hora = varchar("hora", 5)           // formato HH:mm
    val tema = varchar("tema", 200)
    val modalidad = varchar("modalidad", 20) // PRESENCIAL | EN_LINEA
    val estado = varchar("estado", 20).default("PENDIENTE") // PENDIENTE | CONFIRMADA | COMPLETADA | CANCELADA
    val foto = text("foto").nullable() // foto de la duda (JPEG en Base64), tomada con la cámara
}
