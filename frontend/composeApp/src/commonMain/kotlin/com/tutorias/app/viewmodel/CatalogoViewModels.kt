package com.tutorias.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutorias.app.data.Materia
import com.tutorias.app.data.Tutor
import com.tutorias.app.data.TutoriasApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lista de materias + texto de búsqueda. */
class MateriasViewModel(
    private val api: TutoriasApi = TutoriasApi.instancia,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Materia>>>(UiState.Cargando)
    val estado: StateFlow<UiState<List<Materia>>> = _estado.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    init { cargar() }

    fun onBusqueda(texto: String) { _busqueda.value = texto }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = UiState.Cargando
            _estado.value = try {
                UiState.Exito(api.materias())
            } catch (e: Exception) {
                UiState.Error(e.mensajeAmigable())
            }
        }
    }
}

/** Tutores de una materia. */
class TutoresViewModel(
    private val materiaId: Int,
    private val api: TutoriasApi = TutoriasApi.instancia,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Tutor>>>(UiState.Cargando)
    val estado: StateFlow<UiState<List<Tutor>>> = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = UiState.Cargando
            _estado.value = try {
                UiState.Exito(api.tutores(materiaId))
            } catch (e: Exception) {
                UiState.Error(e.mensajeAmigable())
            }
        }
    }
}

/** Detalle de un tutor. */
class DetalleTutorViewModel(
    private val tutorId: Int,
    private val api: TutoriasApi = TutoriasApi.instancia,
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Tutor>>(UiState.Cargando)
    val estado: StateFlow<UiState<Tutor>> = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = UiState.Cargando
            _estado.value = try {
                UiState.Exito(api.tutor(tutorId))
            } catch (e: Exception) {
                UiState.Error(e.mensajeAmigable())
            }
        }
    }
}
