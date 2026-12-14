package com.tutorias.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutorias.app.data.DiaDisponible
import com.tutorias.app.data.Horario
import com.tutorias.app.data.Sesion
import com.tutorias.app.data.SesionRequest
import com.tutorias.app.data.SesionUsuario
import com.tutorias.app.data.Tutor
import com.tutorias.app.data.TutoriasApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AgendarUiState(
    val dias: UiState<List<DiaDisponible>> = UiState.Cargando,
    val fecha: String? = null,
    val horarios: UiState<List<Horario>>? = null,
    val hora: String? = null,
    val tema: String = "",
    val modalidad: String = "PRESENCIAL",
    val foto: String? = null,
    val enviando: Boolean = false,
    val error: String? = null,
    val sesionCreada: Sesion? = null,
) {
    /** El botón "Confirmar" solo se habilita cuando el formulario está completo. */
    val puedeConfirmar: Boolean
        get() = fecha != null && hora != null && tema.isNotBlank() && !enviando
}

/** Flujo de reserva en 3 pasos: fecha -> hora -> tema/modalidad -> confirmar. */
class AgendarViewModel(
    private val tutor: Tutor,
    private val api: TutoriasApi = TutoriasApi.instancia,
) : ViewModel() {

    private val _estado = MutableStateFlow(AgendarUiState())
    val estado: StateFlow<AgendarUiState> = _estado.asStateFlow()

    init { cargarDias() }

    fun cargarDias() {
        viewModelScope.launch {
            _estado.update { it.copy(dias = UiState.Cargando) }
            try {
                val dias = api.calendario()
                _estado.update { it.copy(dias = UiState.Exito(dias)) }
                dias.firstOrNull()?.let { elegirFecha(it.fecha) }
            } catch (e: Exception) {
                _estado.update { it.copy(dias = UiState.Error(e.mensajeAmigable())) }
            }
        }
    }

    fun elegirFecha(fecha: String) {
        _estado.update { it.copy(fecha = fecha, hora = null, horarios = UiState.Cargando, error = null) }
        viewModelScope.launch {
            val resultado = try {
                UiState.Exito(api.horarios(tutor.id, fecha))
            } catch (e: Exception) {
                UiState.Error(e.mensajeAmigable())
            }
            _estado.update { it.copy(horarios = resultado) }
        }
    }

    /** Deja el formulario limpio para la próxima reserva. */
    fun reiniciar() {
        _estado.value = AgendarUiState()
        cargarDias()
    }

    fun elegirHora(hora: String) = _estado.update { it.copy(hora = hora, error = null) }
    fun onTema(tema: String) = _estado.update { it.copy(tema = tema.take(200), error = null) }
    fun onModalidad(m: String) = _estado.update { it.copy(modalidad = m) }
    fun onFoto(foto: String?) = _estado.update { it.copy(foto = foto) }

    fun confirmar() {
        val s = _estado.value
        val alumnoId = SesionUsuario.usuario.value?.id ?: return
        if (!s.puedeConfirmar) return
        viewModelScope.launch {
            _estado.update { it.copy(enviando = true, error = null) }
            try {
                val sesion = api.agendar(
                    SesionRequest(
                        alumnoId = alumnoId,
                        tutorId = tutor.id,
                        fecha = s.fecha!!,
                        hora = s.hora!!,
                        tema = s.tema.trim(),
                        modalidad = s.modalidad,
                        foto = s.foto,
                    )
                )
                _estado.update { it.copy(enviando = false, sesionCreada = sesion) }
            } catch (e: Exception) {
                _estado.update { it.copy(enviando = false, error = e.mensajeAmigable()) }
                // Si alguien más ganó el horario, recarga la disponibilidad
                s.fecha?.let { elegirFecha(it) }
            }
        }
    }
}
