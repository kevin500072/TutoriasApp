package com.tutorias.backend.models

import kotlinx.serialization.Serializable

/*
 * DTOs: objetos que viajan como JSON entre el backend y el frontend.
 * El frontend tiene sus propias copias en composeApp/.../data/Modelos.kt
 */

@Serializable
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val matricula: String? = null,
    val carrera: String? = null,
)

@Serializable
data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val password: String,
    val matricula: String? = null,
    val carrera: String? = null,
)

@Serializable
data class LoginRequest(val correo: String, val password: String)

@Serializable
data class Materia(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val color: String,
    val totalTutores: Int = 0,
)

@Serializable
data class MateriaRequest(val nombre: String, val descripcion: String, val color: String = "#6750A4")

@Serializable
data class Tutor(
    val id: Int,
    val nombre: String,
    val correo: String,
    val especialidad: String,
    val cubiculo: String,
    val calificacion: Double,
    val materiaId: Int,
    val materiaNombre: String,
)

@Serializable
data class TutorRequest(
    val nombre: String,
    val correo: String,
    val especialidad: String,
    val cubiculo: String,
    val materiaId: Int,
)

@Serializable
data class Sesion(
    val id: Int,
    val alumnoId: Int,
    val tutorId: Int,
    val tutorNombre: String,
    val materiaNombre: String,
    val cubiculo: String,
    val fecha: String,
    val hora: String,
    val tema: String,
    val modalidad: String,
    val estado: String,
    val foto: String? = null,
)

@Serializable
data class SesionRequest(
    val alumnoId: Int,
    val tutorId: Int,
    val fecha: String,
    val hora: String,
    val tema: String,
    val modalidad: String,
    val foto: String? = null,
)

@Serializable
data class EstadoRequest(val estado: String)

@Serializable
data class Horario(val hora: String, val disponible: Boolean)

@Serializable
data class DiaDisponible(val fecha: String, val diaSemana: String, val diaMes: String)

@Serializable
data class ErrorResponse(val error: String)

@Serializable
data class MensajeResponse(val mensaje: String)
