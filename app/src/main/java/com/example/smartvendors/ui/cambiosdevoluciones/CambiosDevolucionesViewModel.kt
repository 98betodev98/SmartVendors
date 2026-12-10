
package com.example.smartvendors.ui.cambiosdevoluciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvendors.data.repository.OrderRepository
import com.example.smartvendors.domain.model.Order
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CambiosDevolucionesViewModel : ViewModel() {

    private val orderRepository = OrderRepository()

    private val _pedidos = MutableStateFlow<List<Order>>(emptyList())
    val pedidos: StateFlow<List<Order>> = _pedidos

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun cargarPedidos() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid.isNullOrBlank()) {
            _error.value = "No se encontró una sesión de usuario."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            orderRepository.getOrdersByUser(uid)
                .onSuccess { lista ->
                    _pedidos.value = lista
                }
                .onFailure { exception ->
                    _error.value = exception.message
                        ?: "No se pudieron cargar los pedidos."
                }

            _isLoading.value = false
        }
    }
}
