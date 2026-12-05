package com.tutorias.backend.repository

import com.tutorias.backend.database.DatabaseFactory.dbQuery
import com.tutorias.backend.database.Materias
import com.tutorias.backend.database.Sesiones
import com.tutorias.backend.database.Tutores
import com.tutorias.backend.models.Horario
import com.tutorias.backend.models.Tutor
import com.tutorias.backend.models.TutorRequest
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll

class TutorRepository {

    // Horario de atención de todos los tutores (bloques de 1 hora)
    private val bloques = listOf("09:00", "10:00", "11:00", "12:00", "13:00", "15:00", "16:00", "17:00")

    /** Lista tutores; si se manda materiaId filtra por materia (JOIN con materias). */
    suspend fun listar(materiaId: Int?): List<Tutor> = dbQuery {
        val consulta = (Tutores innerJoin Materias).selectAll()
        if (materiaId != null) {
            consulta.andWhere { Tutores.materiaId eq EntityID(materiaId, Materias) }
        }
        consulta.orderBy(Tutores.nombre).map { it.toTutor() }
    }

    suspend fun obtener(id: Int): Tutor? = dbQuery {
        (Tutores innerJoin Materias).selectAll()
            .where { Tutores.id eq EntityID(id, Tutores) }
            .singleOrNull()
            ?.toTutor()
    }

    suspend fun crear(req: TutorRequest): Int = dbQuery {
        Tutores.insertAndGetId {
            it[nombre] = req.nombre
            it[correo] = req.correo
            it[especialidad] = req.especialidad
            it[cubiculo] = req.cubiculo
            it[materiaId] = EntityID(req.materiaId, Materias)
        }.value
    }

    /** Horarios del tutor en una fecha: marca como no disponibles los que ya tienen sesión activa. */
    suspend fun horarios(tutorId: Int, fecha: String): List<Horario> = dbQuery {
        val ocupadas: Set<String> = Sesiones.selectAll()
            .where {
                (Sesiones.tutorId eq EntityID(tutorId, Tutores)) and
                    (Sesiones.fecha eq fecha) and
                    (Sesiones.estado neq "CANCELADA")
            }
            .map { it[Sesiones.hora] }
            .toSet()
        bloques.map { Horario(hora = it, disponible = it !in ocupadas) }
    }

    private fun ResultRow.toTutor() = Tutor(
        id = this[Tutores.id].value,
        nombre = this[Tutores.nombre],
        correo = this[Tutores.correo],
        especialidad = this[Tutores.especialidad],
        cubiculo = this[Tutores.cubiculo],
        calificacion = this[Tutores.calificacion],
        materiaId = this[Tutores.materiaId].value,
        materiaNombre = this[Materias.nombre],
    )
}
