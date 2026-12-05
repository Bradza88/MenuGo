package com.example.menugo

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.menugo.data.local.AppDatabase
import com.example.menugo.data.local.DatabaseSeed
import com.example.menugo.data.local.MenuGoRoomRepository
import com.example.menugo.domain.model.OrderStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    private lateinit var context: Context
    private lateinit var databaseName: String
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        databaseName = "menugo_test_${UUID.randomUUID()}.db"
        database = openDatabase()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }

        if (::databaseName.isInitialized) {
            context.deleteDatabase(databaseName)
        }
    }

    private fun openDatabase(): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            databaseName
        )
            .addCallback(DatabaseSeed())
            .build()
    }

    @Test
    fun productsAndCartSurviveReopeningTheDatabase() = runBlocking {
        var repository = MenuGoRoomRepository(database)

        val product = requireNotNull(
            repository.getProductById("product-1")
        )

        repository.addToCart(product.id, 2)

        assertTrue(
            repository.updateProduct(
                product.copy(
                    name = "Updated Burger",
                    priceInCents = 350000L
                )
            )
        )

        database.close()
        database = openDatabase()
        repository = MenuGoRoomRepository(database)

        val savedProduct = requireNotNull(
            repository.getProductById(product.id)
        )
        val cartItem = repository.getCartItems().single()

        assertEquals("Updated Burger", savedProduct.name)
        assertEquals(350000L, savedProduct.priceInCents)
        assertEquals(2, cartItem.quantity)
        assertEquals(700000L, cartItem.subtotalInCents)

        assertTrue(repository.deleteProduct(product.id))
        assertTrue(repository.getCartItems().isEmpty())

        database.close()
        database = openDatabase()
        repository = MenuGoRoomRepository(database)

        assertNull(repository.getProductById(product.id))
        assertTrue(repository.getCartItems().isEmpty())
    }

    @Test
    fun ordersPreserveTheirDataAndRejectInvalidBranches() = runBlocking {
        var repository = MenuGoRoomRepository(database)

        repository.addToCart("product-1", 2)

        try {
            repository.createOrder("missing-branch")
            fail("An invalid branch must reject the order.")
        } catch (exception: IllegalArgumentException) {
            assertEquals(
                2,
                repository.getCartItems().single().quantity
            )
            assertTrue(repository.getOrders().isEmpty())
        }

        val order = repository.createOrder("branch-1")

        assertTrue(repository.getCartItems().isEmpty())
        assertEquals(600000L, order.totalInCents)

        assertTrue(repository.deleteProduct("product-1"))
        assertTrue(
            repository.updateOrderStatus(
                order.id,
                OrderStatus.PREPARING
            )
        )

        database.close()
        database = openDatabase()
        repository = MenuGoRoomRepository(database)

        val savedOrder = requireNotNull(
            repository.getOrderById(order.id)
        )

        assertEquals(OrderStatus.PREPARING, savedOrder.status)
        assertEquals("branch-1", savedOrder.branch.id)
        assertEquals("Classic Burger", savedOrder.items.single().productName)
        assertEquals(300000L, savedOrder.items.single().unitPriceInCents)
        assertEquals(2, savedOrder.items.single().quantity)
        assertEquals(600000L, savedOrder.totalInCents)
        assertEquals(1, repository.getOrders().size)
        assertTrue(repository.getCartItems().isEmpty())
    }
}