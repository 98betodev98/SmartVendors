package com.example.smartvendors.ui.capacitaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvendors.domain.model.Capacitacion
import com.example.smartvendors.data.repository.CapacitacionRepository
import com.example.smartvendors.data.repository.ProgresoCapacitacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CapacitacionViewModel : ViewModel() {

    private val repository = CapacitacionRepository()
    private val progresoRepository = ProgresoCapacitacionRepository()

    private val _capacitaciones = MutableStateFlow<List<Capacitacion>>(emptyList())
    val capacitaciones: StateFlow<List<Capacitacion>> = _capacitaciones.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _capacitacionesCompletadas = MutableStateFlow<Set<String>>(emptySet())
    val capacitacionesCompletadas: StateFlow<Set<String>> =
        _capacitacionesCompletadas.asStateFlow()

    private val _isMarkingCompleted = MutableStateFlow(false)
    val isMarkingCompleted: StateFlow<Boolean> =
        _isMarkingCompleted.asStateFlow()

    private val _completionMessage = MutableStateFlow<String?>(null)
    val completionMessage: StateFlow<String?> =
        _completionMessage.asStateFlow()

    fun cargarCapacitaciones() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val resultado = repository.obtenerCapacitaciones()

            resultado.onSuccess { lista ->
                _capacitaciones.value = lista
                cargarProgreso()
            }.onFailure { exception ->
                _error.value = exception.message
                    ?: "No se pudieron cargar las capacitaciones"
            }

            _isLoading.value = false
        }
    }

    fun cargarProgreso() {
        viewModelScope.launch {
            progresoRepository.obtenerCapacitacionesCompletadas()
                .onSuccess { ids ->
                    _capacitacionesCompletadas.value = ids.toSet()
                }
        }
    }

    fun marcarComoCompletada(capacitacionId: String) {
        if (_isMarkingCompleted.value) return

        viewModelScope.launch {
            _isMarkingCompleted.value = true
            _completionMessage.value = null

            progresoRepository.marcarComoCompletada(capacitacionId)
                .onSuccess {
                    _capacitacionesCompletadas.value =
                        _capacitacionesCompletadas.value + capacitacionId

                    _completionMessage.value =
                        "¡Capacitación completada exitosamente!"
                }
                .onFailure { exception ->
                    _completionMessage.value = exception.message
                        ?: "No se pudo registrar la capacitación"
                }

            _isMarkingCompleted.value = false
        }
    }

    fun limpiarMensaje() {
        _completionMessage.value = null
    }

    fun actualizar() {
        cargarCapacitaciones()
    }
}
