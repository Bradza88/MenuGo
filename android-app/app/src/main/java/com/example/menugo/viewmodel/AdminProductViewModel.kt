package com.example.menugo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menugo.domain.model.Product
import com.example.menugo.domain.model.ProductFilter
import com.example.menugo.domain.repository.MenuGoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AdminProductError {
    LOAD_FAILED,
    DELETE_FAILED
}

data class AdminProductUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val error: AdminProductError? = null
)

class AdminProductViewModel(
    private val repository: MenuGoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminProductUiState())
    val uiState: StateFlow<AdminProductUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var deleteJob: Job? = null

    init {
        loadProducts()
    }

    fun loadProducts() {
        loadJob?.cancel()

        val query = _uiState.value.searchQuery

        loadJob = viewModelScope.launch {
            try {
                val products = repository.getProducts(
                    ProductFilter(query = query)
                )

                _uiState.value = _uiState.value.copy(
                    products = products,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    products = emptyList(),
                    error = AdminProductError.LOAD_FAILED
                )
            }
        }
    }

    fun search(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            error = null
        )

        loadProducts()
    }

    fun deleteProduct(productId: String) {
        if (deleteJob?.isActive == true) {
            return
        }

        loadJob?.cancel()

        deleteJob = viewModelScope.launch {
            try {
                val deleted = repository.deleteProduct(productId)

                if (deleted) {
                    loadProducts()
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = AdminProductError.DELETE_FAILED
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = AdminProductError.DELETE_FAILED
                )
            }
        }
    }

    fun refresh() {
        loadProducts()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}