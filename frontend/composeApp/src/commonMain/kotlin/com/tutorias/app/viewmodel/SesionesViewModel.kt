package com.tutorias.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutorias.app.data.Sesion
import com.tutorias.app.data.SesionUsuario
import com.tutorias.app.data.TutoriasApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class FiltroSesiones(val titulo: String) { PROXIMAS("Próximas"), HISTORIAL("Historial") }

/** Sesiones del alumno: listar, filtrar y cancelar. */
class SesionesViewModel(
    private val api: TutoriasApi = TutoriasApi.instancia,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Sesion>>>(UiState.Cargando)
    val estado: StateFlow<UiState<List<Sesion>>> = _estado.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroSesiones.PROXIMAS)
    val filtro: StateFlow<FiltroSesiones> = _filtro.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun onFiltro(f: FiltroSesiones) { _filtro.value = f }
    fun mensajeMostrado() { _mensaje.value = null }

    fun cargar() {
        val alumnoId = SesionUsuario.usuario.value?.id ?: return
        viewModelScope.launch {
            if (_estado.value !is UiState.Exito) _estado.value = UiState.Cargando
            _estado.value = try {
                UiState.Exito(api.sesiones(alumnoId))
            } catch (e: Exception) {
                UiState.Error(e.mensajeAmigable())
            }
        }
    }

    fun cancelar(sesion: Sesion) {
        viewModelScope.launch {
            try {
                api.cambiarEstado(sesion.id, "CANCELADA")
                _mensaje.value = "Tutoría cancelada"
                cargar()
            } catch (e: Exception) {
                _mensaje.value = e.mensajeAmigable()
            }
        }
    }

    companion object {
        fun esProxima(s: Sesion) = s.estado == "PENDIENTE" || s.estado == "CONFIRMADA"
    }
}
