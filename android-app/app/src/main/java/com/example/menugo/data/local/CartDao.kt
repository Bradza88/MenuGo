package com.example.menugo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CartDao {

    @Query("SELECT * FROM cart_items ORDER BY productId")
    suspend fun getCartItems(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE productId = :productId")
    suspend fun getCartItemByProductId(productId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCartItem(item: CartItemEntity)

    @Query(
        "UPDATE cart_items SET quantity = :quantity " +
                "WHERE productId = :productId"
    )
    suspend fun updateQuantity(productId: String, quantity: Int): Int

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteCartItem(productId: String): Int

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}