package com.tutorias.backend.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Conexión a MySQL.
 *
 * En Railway, al agregar el servicio MySQL y referenciar sus variables en el backend,
 * existen MYSQLHOST, MYSQLPORT, MYSQLUSER, MYSQLPASSWORD y MYSQLDATABASE.
 * En local se usan los valores por defecto (localhost:3307 de XAMPP, root, base "tutorias").
 */
object DatabaseFactory {

    fun init() {
        val config = HikariConfig().apply {
            driverClassName = "com.mysql.cj.jdbc.Driver"
            jdbcUrl = construirJdbcUrl()
            username = env("MYSQLUSER") ?: env("DB_USER") ?: "root"
            password = env("MYSQLPASSWORD") ?: env("DB_PASSWORD") ?: ""
            maximumPoolSize = 5
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        Database.connect(HikariDataSource(config))

        transaction {
            // Crea las tablas si no existen (mismo esquema que database/schema.sql)
            SchemaUtils.create(Usuarios, Materias, Tutores, Sesiones)
            DatosIniciales.insertarSiEstaVacio()
        }
        // Agrega la columna de la foto (cámara) a bases de datos ya existentes; si ya existe, no hace nada
        try {
            transaction { exec("ALTER TABLE sesiones ADD COLUMN foto TEXT NULL") }
        } catch (_: Exception) { }
    }

    private fun construirJdbcUrl(): String {
        val host = env("MYSQLHOST") ?: env("DB_HOST") ?: "localhost"
        val port = env("MYSQLPORT") ?: env("DB_PORT") ?: "3307" // tu XAMPP usa 3307
        val db = env("MYSQLDATABASE") ?: env("DB_NAME") ?: "tutorias"
        return "jdbc:mysql://$host:$port/$db" +
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" +
            "&createDatabaseIfNotExist=true&characterEncoding=UTF-8"
    }

    private fun env(nombre: String): String? = System.getenv(nombre)?.takeIf { it.isNotBlank() }

    /** Ejecuta una consulta en un hilo de IO para no bloquear el servidor. */
    suspend fun <T> dbQuery(block: () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}
