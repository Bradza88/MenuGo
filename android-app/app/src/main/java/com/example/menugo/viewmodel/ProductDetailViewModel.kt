package com.example.menugo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menugo.domain.model.Product
import com.example.menugo.domain.repository.MenuGoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ProductDetailError {
    PRODUCT_NOT_FOUND,
    PRODUCT_UNAVAILABLE,
    INVALID_QUANTITY,
    ADD_TO_CART_FAILED
}

data class ProductDetailUiState(
    val product: Product? = null,
    val quantity: Int = 1,
    val error: ProductDetailError? = null,
    val addedToCart: Boolean = false,
    val isLoading: Boolean = false,
    val isAdding: Boolean = false
)

class ProductDetailViewModel(
    private val repository: MenuGoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadProduct(productId: String) {
        loadJob?.cancel()

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null
        )

        loadJob = viewModelScope.launch {
            try {
                val product = repository.getProductById(productId)

                val error = when {
                    product == null -> ProductDetailError.PRODUCT_NOT_FOUND
                    !product.isAvailable -> ProductDetailError.PRODUCT_UNAVAILABLE
                    else -> null
                }

                _uiState.value = _uiState.value.copy(
                    product = product,
                    error = error
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    product = null,
                    error = ProductDetailError.PRODUCT_NOT_FOUND
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun setQuantity(quantity: Int) {
        val state = _uiState.value

        if (state.isLoading || state.isAdding) {
            return
        }

        _uiState.value = state.copy(
            quantity = quantity,
            error = if (quantity <= 0) {
                ProductDetailError.INVALID_QUANTITY
            } else {
                null
            },
            addedToCart = false
        )
    }

    fun addToCart() {
        val state = _uiState.value

        if (state.isLoading || state.isAdding) {
            return
        }

        if (state.quantity <= 0) {
            _uiState.value = state.copy(
                error = ProductDetailError.INVALID_QUANTITY,
                addedToCart = false
            )
            return
        }

        val product = state.product

        if (product == null) {
            _uiState.value = state.copy(
                error = ProductDetailError.PRODUCT_NOT_FOUND,
                addedToCart = false
            )
            return
        }

        _uiState.value = state.copy(
            isAdding = true,
            addedToCart = false,
            error = null
        )

        viewModelScope.launch {
            try {
                val currentProduct = repository.getProductById(product.id)

                if (currentProduct == null) {
                    _uiState.value = _uiState.value.copy(
                        product = null,
                        error = ProductDetailError.PRODUCT_NOT_FOUND
                    )
                    return@launch
                }

                if (!currentProduct.isAvailable) {
                    _uiState.value = _uiState.value.copy(
                        product = currentProduct,
                        error = ProductDetailError.PRODUCT_UNAVAILABLE
                    )
                    return@launch
                }

                repository.addToCart(currentProduct.id, state.quantity)

                _uiState.value = _uiState.value.copy(
                    product = currentProduct,
                    error = null,
                    addedToCart = true
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = ProductDetailError.ADD_TO_CART_FAILED,
                    addedToCart = false
                )
            } finally {
                _uiState.value = _uiState.value.copy(isAdding = false)
            }
        }
    }

    fun clearAddedToCart() {
        _uiState.value = _uiState.value.copy(addedToCart = false)
    }
}