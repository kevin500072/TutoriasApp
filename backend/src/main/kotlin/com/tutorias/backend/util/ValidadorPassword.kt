package com.tutorias.backend.util

/**
 * Reglas de contraseña segura (basadas en recomendaciones OWASP / NIST):
 * mínimo 8 caracteres, mayúscula, minúscula, número y símbolo, sin espacios,
 * sin secuencias (123, abc, 321), sin 3 caracteres repetidos (aaa, 111),
 * sin incluir el nombre o el correo, y que no sea una contraseña común.
 * Devuelve el mensaje del primer problema encontrado, o null si es válida.
 */
object ValidadorPassword {

    private val comunes = setOf(
        "password", "contraseña", "contrasena", "qwerty", "qwerty123", "12345678",
        "123456789", "1234567890", "abc12345", "admin123", "iloveyou", "letmein",
        "welcome1", "password1", "passw0rd", "tutorias", "tutorias123", "alumno123",
    )

    const val REGLAS = "Mín. 8 caracteres, con mayúscula, minúscula, número y símbolo. " +
        "Sin secuencias (123, abc), sin repetidos (aaa) y sin tu nombre o correo."

    fun validar(password: String, nombre: String = "", correo: String = ""): String? {
        val p = password
        val minus = p.lowercase()
        return when {
            p.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
            p.length > 64 -> "La contraseña no puede tener más de 64 caracteres"
            p.any { it.isWhitespace() } -> "La contraseña no puede tener espacios"
            p.none { it.isUpperCase() } -> "La contraseña debe incluir al menos una mayúscula"
            p.none { it.isLowerCase() } -> "La contraseña debe incluir al menos una minúscula"
            p.none { it.isDigit() } -> "La contraseña debe incluir al menos un número"
            p.all { it.isLetterOrDigit() } -> "La contraseña debe incluir al menos un símbolo (ej. ! @ # \$ % &)"
            tieneRepetidos(p) -> "No repitas el mismo carácter 3 veces seguidas (ej. aaa, 111)"
            tieneSecuencia(minus) -> "No uses secuencias como 123, 987 o abc"
            minus in comunes || comunes.any { minus.startsWith(it) } -> "Esa contraseña es muy común, elige otra"
            contieneDato(minus, nombre, correo) -> "La contraseña no debe contener tu nombre ni tu correo"
            else -> null
        }
    }

    private fun tieneRepetidos(p: String) =
        (2 until p.length).any { p[it] == p[it - 1] && p[it] == p[it - 2] }

    private fun tieneSecuencia(p: String) = (2 until p.length).any { i ->
        val a = p[i - 2]; val b = p[i - 1]; val c = p[i]
        val mismoTipo = (a.isDigit() && b.isDigit() && c.isDigit()) ||
            (a in 'a'..'z' && b in 'a'..'z' && c in 'a'..'z')
        mismoTipo && ((b - a == 1 && c - b == 1) || (a - b == 1 && b - c == 1))
    }

    private fun contieneDato(p: String, nombre: String, correo: String): Boolean {
        val partes = nombre.lowercase().split(" ").filter { it.length >= 3 } +
            listOfNotNull(correo.lowercase().substringBefore("@").takeIf { it.length >= 3 })
        return partes.any { p.contains(it) }
    }
}
