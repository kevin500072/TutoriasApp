package com.tutorias.backend.repository

import com.tutorias.backend.database.DatabaseFactory.dbQuery
import com.tutorias.backend.database.Materias
import com.tutorias.backend.database.Tutores
import com.tutorias.backend.models.Materia
import com.tutorias.backend.models.MateriaRequest
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

/** CRUD completo de materias. */
class MateriaRepository {

    suspend fun listar(): List<Materia> = dbQuery {
        // Cuenta cuántos tutores tiene cada materia
        val conteo: Map<Int, Int> = Tutores.selectAll().toList()
            .groupBy { it[Tutores.materiaId].value }
            .mapValues { it.value.size }

        Materias.selectAll().orderBy(Materias.nombre).map {
            val id = it[Materias.id].value
            Materia(
                id = id,
                nombre = it[Materias.nombre],
                descripcion = it[Materias.descripcion],
                color = it[Materias.color],
                totalTutores = conteo[id] ?: 0,
            )
        }
    }

    suspend fun crear(req: MateriaRequest): Materia = dbQuery {
        require(req.nombre.isNotBlank()) { "El nombre es obligatorio" }
        val id = Materias.insertAndGetId {
            it[nombre] = req.nombre.trim()
            it[descripcion] = req.descripcion.trim()
            it[color] = req.color
        }
        Materia(id.value, req.nombre.trim(), req.descripcion.trim(), req.color)
    }

    suspend fun actualizar(id: Int, req: MateriaRequest): Boolean = dbQuery {
        Materias.update({ Materias.id eq EntityID(id, Materias) }) {
            it[nombre] = req.nombre.trim()
            it[descripcion] = req.descripcion.trim()
            it[color] = req.color
        } > 0
    }

    suspend fun eliminar(id: Int): Boolean = dbQuery {
        Materias.deleteWhere { Materias.id eq EntityID(id, Materias) } > 0
    }
}
