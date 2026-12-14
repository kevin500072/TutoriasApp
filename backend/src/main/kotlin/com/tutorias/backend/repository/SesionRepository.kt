package com.tutorias.backend.repository

import com.tutorias.backend.database.DatabaseFactory.dbQuery
import com.tutorias.backend.database.Materias
import com.tutorias.backend.database.Sesiones
import com.tutorias.backend.database.Tutores
import com.tutorias.backend.database.Usuarios
import com.tutorias.backend.models.Sesion
import com.tutorias.backend.models.SesionRequest
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

class SesionRepository {

    private val estadosValidos = setOf("PENDIENTE", "CONFIRMADA", "COMPLETADA", "CANCELADA")
    private val modalidadesValidas = setOf("PRESENCIAL", "EN_LINEA")

    /** Sesiones de un alumno, con JOIN a tutores y materias para mostrar nombres. */
    suspend fun listarPorAlumno(alumnoId: Int): List<Sesion> = dbQuery {
        (Sesiones innerJoin Tutores innerJoin Materias).selectAll()
            .where { Sesiones.alumnoId eq EntityID(alumnoId, Usuarios) }
            .orderBy(Sesiones.fecha to SortOrder.ASC, Sesiones.hora to SortOrder.ASC)
            .map { it.toSesion() }
    }

    suspend fun obtener(id: Int): Sesion? = dbQuery {
        (Sesiones innerJoin Tutores innerJoin Materias).selectAll()
            .where { Sesiones.id eq EntityID(id, Sesiones) }
            .singleOrNull()
            ?.toSesion()
    }

    /** Crea una sesión validando que el horario siga libre. */
    suspend fun crear(req: SesionRequest): Int = dbQuery {
        require(req.tema.isNotBlank()) { "Escribe el tema de la tutoría" }
        require(req.modalidad in modalidadesValidas) { "Modalidad inválida" }
        require((req.foto?.length ?: 0) <= 60_000) { "La foto es demasiado grande" }

        val ocupado = Sesiones.selectAll().where {
            (Sesiones.tutorId eq EntityID(req.tutorId, Tutores)) and
                (Sesiones.fecha eq req.fecha) and
                (Sesiones.hora eq req.hora) and
                (Sesiones.estado neq "CANCELADA")
        }.count() > 0
        if (ocupado) throw HorarioOcupadoException()

        Sesiones.insertAndGetId {
            it[alumnoId] = EntityID(req.alumnoId, Usuarios)
            it[tutorId] = EntityID(req.tutorId, Tutores)
            it[fecha] = req.fecha
            it[hora] = req.hora
            it[tema] = req.tema.trim()
            it[modalidad] = req.modalidad
            it[estado] = "PENDIENTE"
            it[foto] = req.foto
        }.value
    }

    suspend fun cambiarEstado(id: Int, estado: String): Boolean = dbQuery {
        require(estado in estadosValidos) { "Estado inválido" }
        Sesiones.update({ Sesiones.id eq EntityID(id, Sesiones) }) {
            it[Sesiones.estado] = estado
        } > 0
    }

    suspend fun eliminar(id: Int): Boolean = dbQuery {
        Sesiones.deleteWhere { Sesiones.id eq EntityID(id, Sesiones) } > 0
    }

    private fun ResultRow.toSesion() = Sesion(
        id = this[Sesiones.id].value,
        alumnoId = this[Sesiones.alumnoId].value,
        tutorId = this[Sesiones.tutorId].value,
        tutorNombre = this[Tutores.nombre],
        materiaNombre = this[Materias.nombre],
        cubiculo = this[Tutores.cubiculo],
        fecha = this[Sesiones.fecha],
        hora = this[Sesiones.hora],
        tema = this[Sesiones.tema],
        modalidad = this[Sesiones.modalidad],
        estado = this[Sesiones.estado],
        foto = this[Sesiones.foto],
    )
}

class HorarioOcupadoException : RuntimeException("Ese horario ya fue reservado, elige otro")
