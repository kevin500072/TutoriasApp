package com.tutorias.app.viewmodel

import com.tutorias.app.data.ValidadorPassword
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutorias.app.data.RegistroRequest
import com.tutorias.app.data.SesionUsuario
import com.tutorias.app.data.TutoriasApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val matricula: String = "",
    val carrera: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
)

/**
 * ViewModel de Login y Registro.
 * La UI solo lee "estado" (StateFlow) y llama funciones; nunca toca la API directamente.
 */
class AuthViewModel(
    private val api: TutoriasApi = TutoriasApi.instancia,
) : ViewModel() {

    private val _estado = MutableStateFlow(AuthUiState())
    val estado: StateFlow<AuthUiState> = _estado.asStateFlow()

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v, error = null) }
    fun onCorreo(v: String) = _estado.update { it.copy(correo = v, error = null) }
    fun onPassword(v: String) = _estado.update { it.copy(password = v, error = null) }
    fun onMatricula(v: String) = _estado.update { it.copy(matricula = v, error = null) }
    fun onCarrera(v: String) = _estado.update { it.copy(carrera = v, error = null) }
    fun limpiarError() = _estado.update { it.copy(error = null) }

    fun login(alEntrar: () -> Unit) {
        val s = _estado.value
        if (s.correo.isBlank() || s.password.isBlank()) {
            _estado.update { it.copy(error = "Escribe tu correo y contraseña") }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            try {
                val usuario = api.login(s.correo.trim(), s.password)
                SesionUsuario.iniciar(usuario)
                _estado.value = AuthUiState()
                alEntrar()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, error = e.mensajeAmigable()) }
            }
        }
    }

    fun registrar(alEntrar: () -> Unit) {
        val s = _estado.value
        val error = when {
            s.nombre.isBlank() -> "Escribe tu nombre"
            !s.correo.contains("@") -> "Escribe un correo válido"
            else -> ValidadorPassword.validar(s.password, s.nombre, s.correo.trim())
        }
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            try {
                val usuario = api.registrar(
                    RegistroRequest(
                        nombre = s.nombre.trim(),
                        correo = s.correo.trim(),
                        password = s.password,
                        matricula = s.matricula.trim().ifBlank { null },
                        carrera = s.carrera.trim().ifBlank { null },
                    )
                )
                SesionUsuario.iniciar(usuario)
                _estado.value = AuthUiState()
                alEntrar()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, error = e.mensajeAmigable()) }
            }
        }
    }
}
