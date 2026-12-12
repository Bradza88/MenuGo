package com.example.menugo.data.local

import androidx.room.withTransaction
import com.example.menugo.domain.model.Branch
import com.example.menugo.domain.model.Product
import com.example.menugo.domain.model.ProductFilter
import com.example.menugo.domain.model.CartItem
import com.example.menugo.domain.model.Order
import com.example.menugo.domain.model.OrderItem
import com.example.menugo.domain.model.OrderStatus
import java.util.UUID
import com.example.menugo.domain.repository.MenuGoRepository

class MenuGoRoomRepository(
    private val database: AppDatabase
) : MenuGoRepository {

    private val productDao = database.productDao()
    private val branchDao = database.branchDao()
    private val cartDao = database.cartDao()
    private val orderDao = database.orderDao()

    override suspend fun getProducts(
        filter: ProductFilter
    ): List<Product> {
        validateFilter(filter)

        val query = filter.query.trim()
        val products = productDao.getProducts().map { it.toDomain() }

        return products.filter { product ->
            val matchesQuery =
                query.isBlank() ||
                        product.name.contains(query, ignoreCase = true)

            val matchesCategory =
                filter.category == null ||
                        product.category == filter.category

            val matchesMinPrice =
                filter.minPriceInCents == null ||
                        product.priceInCents >= filter.minPriceInCents

            val matchesMaxPrice =
                filter.maxPriceInCents == null ||
                        product.priceInCents <= filter.maxPriceInCents

            val matchesPromotion =
                !filter.onlyPromotions || product.isOnPromotion

            matchesQuery &&
                    matchesCategory &&
                    matchesMinPrice &&
                    matchesMaxPrice &&
                    matchesPromotion
        }
    }

    override suspend fun getProductById(productId: String): Product? {
        return productDao.getProductById(productId)?.toDomain()
    }

    override suspend fun addProduct(product: Product) {
        validateProduct(product)

        database.withTransaction {
            require(productDao.getProductById(product.id) == null) {
                "A product with this ID already exists."
            }

            productDao.insertProduct(product.toEntity())
        }
    }

    override suspend fun updateProduct(product: Product): Boolean {
        validateProduct(product)

        return database.withTransaction {
            val updated = productDao.updateProduct(product.toEntity()) > 0

            if (updated && !product.isAvailable) {
                cartDao.deleteCartItem(product.id)
            }

            updated
        }
    }

    override suspend fun deleteProduct(productId: String): Boolean {
        return productDao.deleteProduct(productId) > 0
    }

    override suspend fun getBranches(): List<Branch> {
        return branchDao.getBranches().map { it.toDomain() }
    }

    override suspend fun getBranchById(branchId: String): Branch? {
        return branchDao.getBranchById(branchId)?.toDomain()
    }

    override suspend fun getCartItems(): List<CartItem> {
        return database.withTransaction {
            cartDao.getCartItems().map { item ->
                val product = requireNotNull(
                    productDao.getProductById(item.productId)
                ) {
                    "A product in the cart no longer exists."
                }

                CartItem(
                    product = product.toDomain(),
                    quantity = item.quantity
                )
            }
        }
    }

    override suspend fun addToCart(
        productId: String,
        quantity: Int
    ) {
        require(quantity > 0) {
            "Quantity must be greater than zero."
        }

        database.withTransaction {
            val product = requireNotNull(
                productDao.getProductById(productId)
            ) {
                "Product not found."
            }

            require(product.isAvailable) {
                "Product is not available."
            }

            val currentItem = cartDao.getCartItemByProductId(productId)

            if (currentItem == null) {
                cartDao.insertCartItem(
                    CartItemEntity(
                        productId = productId,
                        quantity = quantity
                    )
                )
            } else {
                val updatedQuantity = Math.addExact(
                    currentItem.quantity,
                    quantity
                )

                cartDao.updateQuantity(productId, updatedQuantity)
            }
        }
    }

    override suspend fun updateCartItemQuantity(
        productId: String,
        quantity: Int
    ): Boolean {
        require(quantity > 0) {
            "Quantity must be greater than zero."
        }

        return cartDao.updateQuantity(productId, quantity) > 0
    }

    override suspend fun removeFromCart(productId: String): Boolean {
        return cartDao.deleteCartItem(productId) > 0
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }

    override suspend fun createOrder(branchId: String): Order {
        return database.withTransaction {
            val cartItems = getCartItems()

            require(cartItems.isNotEmpty()) {
                "The cart must not be empty."
            }

            val branch = requireNotNull(
                branchDao.getBranchById(branchId)
            ) {
                "Branch not found."
            }

            require(branch.isActive) {
                "Branch is not active."
            }

            val items = cartItems.map { item ->
                require(item.product.isAvailable) {
                    "A product in the cart is not available."
                }

                OrderItem(
                    productId = item.product.id,
                    productName = item.product.name,
                    unitPriceInCents = item.product.priceInCents,
                    quantity = item.quantity
                )
            }

            val order = Order(
                id = UUID.randomUUID().toString(),
                items = items,
                branch = branch.toDomain(),
                createdAtEpochMillis = System.currentTimeMillis()
            )

            orderDao.insertOrder(order.toEntity())

            orderDao.insertOrderItems(
                order.items.map { it.toEntity(order.id) }
            )

            cartDao.clearCart()

            order
        }
    }

    override suspend fun getOrders(): List<Order> {
        return database.withTransaction {
            orderDao.getOrders().map { entity ->
                val items = orderDao.getOrderItems(entity.id)
                    .map { it.toDomain() }

                entity.toDomain(items)
            }
        }
    }

    override suspend fun getOrderById(orderId: String): Order? {
        return database.withTransaction {
            val entity = orderDao.getOrderById(orderId)
                ?: return@withTransaction null

            val items = orderDao.getOrderItems(orderId)
                .map { it.toDomain() }

            entity.toDomain(items)
        }
    }

    override suspend fun updateOrderStatus(
        orderId: String,
        status: OrderStatus
    ): Boolean {
        return orderDao.updateOrderStatus(orderId, status.name) > 0
    }

    private fun validateProduct(product: Product) {
        require(product.id.isNotBlank()) {
            "Product ID must not be blank."
        }

        require(product.name.isNotBlank()) {
            "Product name must not be blank."
        }

        require(product.description.isNotBlank()) {
            "Product description must not be blank."
        }

        require(product.priceInCents >= 0) {
            "Product price must not be negative."
        }
    }

    private fun validateFilter(filter: ProductFilter) {
        require(
            filter.minPriceInCents == null ||
                    filter.minPriceInCents >= 0
        ) {
            "Minimum price must not be negative."
        }

        require(
            filter.maxPriceInCents == null ||
                    filter.maxPriceInCents >= 0
        ) {
            "Maximum price must not be negative."
        }

        if (
            filter.minPriceInCents != null &&
            filter.maxPriceInCents != null
        ) {
            require(filter.minPriceInCents <= filter.maxPriceInCents) {
                "Minimum price must not exceed maximum price."
            }
        }
    }
}
