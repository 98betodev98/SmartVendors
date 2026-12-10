package com.example.smartvendors.ui.productanalysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvendors.data.remote.GeminiProductAnalysisService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductAnalysisViewModel : ViewModel() {

    private val geminiService = GeminiProductAnalysisService()

    private val _analysis = MutableStateFlow("")
    val analysis: StateFlow<String> = _analysis

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun analyzeProduct(
        title: String,
        category: String,
        description: String,
        price: Double,
        discount: Double,
        rating: Double,
        stock: Int
    ) {
        if (_isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _analysis.value = ""

            try {
                val result = geminiService.analyzeProduct(
                    title = title,
                    category = category,
                    description = description,
                    price = price,
                    discount = discount,
                    rating = rating,
                    stock = stock
                )

                result.onSuccess {
                    _analysis.value = it
                }.onFailure {
                    _errorMessage.value = it.message
                        ?: "No se pudo analizar el producto."
                }

            } catch (e: Exception) {
                _errorMessage.value = e.message
                    ?: "Ocurrió un error al analizar el producto."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAnalysis() {
        _analysis.value = ""
        _errorMessage.value = null
    }
}
