package com.tutorias.backend.repository

import com.tutorias.backend.database.DatabaseFactory.dbQuery
import com.tutorias.backend.database.Usuarios
import com.tutorias.backend.models.RegistroRequest
import com.tutorias.backend.models.Usuario
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.mindrot.jbcrypt.BCrypt

class UsuarioRepository {

    suspend fun registrar(req: RegistroRequest): Usuario = dbQuery {
        val existe = Usuarios.selectAll().where { Usuarios.correo eq req.correo.trim().lowercase() }.count() > 0
        require(!existe) { "Ya existe una cuenta con ese correo" }

        val id = Usuarios.insertAndGetId {
            it[nombre] = req.nombre.trim()
            it[correo] = req.correo.trim().lowercase()
            it[passwordHash] = BCrypt.hashpw(req.password, BCrypt.gensalt())
            it[matricula] = req.matricula?.trim()
            it[carrera] = req.carrera?.trim()
        }
        Usuario(id.value, req.nombre.trim(), req.correo.trim().lowercase(), req.matricula, req.carrera)
    }

    /** Devuelve el usuario si el correo y la contraseña coinciden, o null si no. */
    suspend fun login(correo: String, password: String): Usuario? = dbQuery {
        val fila = Usuarios.selectAll()
            .where { Usuarios.correo eq correo.trim().lowercase() }
            .singleOrNull() ?: return@dbQuery null
        if (BCrypt.checkpw(password, fila[Usuarios.passwordHash])) fila.toUsuario() else null
    }

    private fun ResultRow.toUsuario() = Usuario(
        id = this[Usuarios.id].value,
        nombre = this[Usuarios.nombre],
        correo = this[Usuarios.correo],
        matricula = this[Usuarios.matricula],
        carrera = this[Usuarios.carrera],
    )
}
