package com.example.menugo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menugo.domain.model.Branch
import com.example.menugo.domain.model.CartItem
import com.example.menugo.domain.model.Order
import com.example.menugo.domain.repository.MenuGoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class CartError {
    LOAD_FAILED,
    ADD_FAILED,
    UPDATE_FAILED,
    REMOVE_FAILED,
    CLEAR_FAILED,
    BRANCHES_LOAD_FAILED,
    BRANCH_REQUIRED,
    INVALID_BRANCH,
    EMPTY_CART,
    ORDER_FAILED
}

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val branches: List<Branch> = emptyList(),
    val selectedBranchId: String? = null,
    val createdOrder: Order? = null,
    val error: CartError? = null,
    val isBusy: Boolean = false
) {
    val isEmpty: Boolean
        get() = items.isEmpty()

    val totalInCents: Long
        get() = items.sumOf { it.subtotalInCents }
}

class CartViewModel(
    private val repository: MenuGoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun loadCart() {
        runOperation(CartError.LOAD_FAILED) {
            reloadCartItems()
        }
    }

    fun loadBranches() {
        runOperation(CartError.BRANCHES_LOAD_FAILED) {
            reloadBranches()
        }
    }

    fun selectBranch(branchId: String) {
        if (_uiState.value.isBusy) {
            return
        }

        val branch = _uiState.value.branches.firstOrNull {
            it.id == branchId && it.isActive
        }

        _uiState.value = _uiState.value.copy(
            selectedBranchId = branch?.id
                ?: _uiState.value.selectedBranchId,
            error = if (branch == null) {
                CartError.INVALID_BRANCH
            } else {
                null
            }
        )
    }

    fun addProduct(productId: String, quantity: Int = 1) {
        runOperation(CartError.ADD_FAILED) {
            repository.addToCart(productId, quantity)
            reloadCartItems()
        }
    }

    fun updateQuantity(productId: String, quantity: Int) {
        runOperation(CartError.UPDATE_FAILED) {
            val updated = repository.updateCartItemQuantity(
                productId = productId,
                quantity = quantity
            )

            check(updated) {
                "The cart item could not be updated."
            }

            reloadCartItems()
        }
    }

    fun removeProduct(productId: String) {
        runOperation(CartError.REMOVE_FAILED) {
            val removed = repository.removeFromCart(productId)

            check(removed) {
                "The cart item could not be removed."
            }

            reloadCartItems()
        }
    }

    fun clearCart() {
        runOperation(CartError.CLEAR_FAILED) {
            repository.clearCart()
            reloadCartItems()
        }
    }

    fun createOrder() {
        val state = _uiState.value

        if (state.isBusy) {
            return
        }

        if (state.items.isEmpty()) {
            _uiState.value = state.copy(error = CartError.EMPTY_CART)
            return
        }

        val branchId = state.selectedBranchId

        if (branchId.isNullOrBlank()) {
            _uiState.value = state.copy(error = CartError.BRANCH_REQUIRED)
            return
        }

        val validBranch = state.branches.any {
            it.id == branchId && it.isActive
        }

        if (!validBranch) {
            _uiState.value = state.copy(error = CartError.INVALID_BRANCH)
            return
        }

        runOperation(CartError.ORDER_FAILED) {
            val order = repository.createOrder(branchId)

            _uiState.value = _uiState.value.copy(
                createdOrder = order,
                items = emptyList(),
                error = null
            )
        }
    }

    fun clearCreatedOrder() {
        _uiState.value = _uiState.value.copy(createdOrder = null)
    }

    fun refresh() {
        runOperation(CartError.LOAD_FAILED) {
            reloadCartItems()
            reloadBranches()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private suspend fun reloadCartItems() {
        val items = repository.getCartItems()

        _uiState.value = _uiState.value.copy(items = items)
    }

    private suspend fun reloadBranches() {
        val branches = repository.getBranches().filter { it.isActive }
        val currentSelection = _uiState.value.selectedBranchId

        val selectedBranch = branches.firstOrNull {
            it.id == currentSelection
        } ?: branches.firstOrNull()

        _uiState.value = _uiState.value.copy(
            branches = branches,
            selectedBranchId = selectedBranch?.id
        )
    }

    private fun runOperation(
        error: CartError,
        operation: suspend () -> Unit
    ) {
        if (_uiState.value.isBusy) {
            return
        }

        _uiState.value = _uiState.value.copy(
            isBusy = true,
            error = null
        )

        viewModelScope.launch {
            try {
                operation()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(error = error)
            } finally {
                _uiState.value = _uiState.value.copy(isBusy = false)
            }
        }
    }
}