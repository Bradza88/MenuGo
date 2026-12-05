package com.example.menugo.domain.repository

import com.example.menugo.domain.model.Branch
import com.example.menugo.domain.model.CartItem
import com.example.menugo.domain.model.Order
import com.example.menugo.domain.model.OrderStatus
import com.example.menugo.domain.model.Product
import com.example.menugo.domain.model.ProductFilter

interface MenuGoRepository {

    // Product catalog

    suspend fun getProducts(
        filter: ProductFilter = ProductFilter()
    ): List<Product>

    suspend fun getProductById(productId: String): Product?

    suspend fun addProduct(product: Product)

    suspend fun updateProduct(product: Product): Boolean

    suspend fun deleteProduct(productId: String): Boolean

    // Pickup branches

    suspend fun getBranches(): List<Branch>

    suspend fun getBranchById(branchId: String): Branch?

    // Shopping cart

    suspend fun getCartItems(): List<CartItem>

    suspend fun addToCart(
        productId: String,
        quantity: Int = 1
    )

    suspend fun updateCartItemQuantity(
        productId: String,
        quantity: Int
    ): Boolean

    suspend fun removeFromCart(productId: String): Boolean

    suspend fun clearCart()

    // Orders

    suspend fun createOrder(branchId: String): Order

    suspend fun getOrders(): List<Order>

    suspend fun getOrderById(orderId: String): Order?

    suspend fun updateOrderStatus(
        orderId: String,
        status: OrderStatus
    ): Boolean
}