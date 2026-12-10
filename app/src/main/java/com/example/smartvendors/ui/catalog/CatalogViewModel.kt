
package com.example.smartvendors.ui.catalog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvendors.data.repository.ProductRepository
import com.example.smartvendors.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CatalogViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ProductRepository(application)

    private val _allProducts = MutableStateFlow<List<Product>>(emptyList())

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("Todas")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _isUpdatingStock = MutableStateFlow(false)
    val isUpdatingStock: StateFlow<Boolean> = _isUpdatingStock

    private val _stockMessage = MutableStateFlow<String?>(null)
    val stockMessage: StateFlow<String?> = _stockMessage

    private val _stockUpdateSuccess = MutableStateFlow(false)
    val stockUpdateSuccess: StateFlow<Boolean> = _stockUpdateSuccess

    fun loadProducts() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.getProducts()

            result
                .onSuccess { productList ->
                    _allProducts.value = productList
                    applyFilters()
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message ?: "Error al cargar los productos"
                }

            _isLoading.value = false
        }
    }

    fun searchProducts(query: String) {

        _searchQuery.value = query
        applyFilters()
    }

    fun filterByCategory(category: String) {

        _selectedCategory.value = category
        applyFilters()
    }

    private fun applyFilters() {

        val query = _searchQuery.value
        val category = _selectedCategory.value

        _products.value = _allProducts.value.filter { product ->

            val matchesSearch =
                query.isBlank() ||
                        product.title.contains(query, ignoreCase = true) ||
                        product.category.contains(query, ignoreCase = true)

            val matchesCategory =
                category == "Todas" ||
                        product.category.equals(category, ignoreCase = true)

            matchesSearch && matchesCategory
        }
    }

    fun updateProductStock(productId: Int, newStock: Int) {
        _stockUpdateSuccess.value = false
        if (newStock < 0 || _isUpdatingStock.value) return

        viewModelScope.launch {
            _isUpdatingStock.value = true
            _stockMessage.value = null

            val result = repository.updateProductStock(productId, newStock)

            result.onSuccess {
                _allProducts.value = _allProducts.value.map { product ->
                    if (product.id == productId) {
                        product.copy(stock = newStock)
                    } else {
                        product
                    }
                }
                _stockUpdateSuccess.value = true
                applyFilters()
                _stockMessage.value = "Stock actualizado correctamente."
            }.onFailure { exception ->
                _stockMessage.value =
                    exception.message ?: "No se pudo actualizar el stock."
            }

            _isUpdatingStock.value = false
        }
    }

    fun clearStockMessage() {
        _stockMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
