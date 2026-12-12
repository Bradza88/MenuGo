package com.example.menugo.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.menugo.domain.model.OrderItem

@Entity(
    tableName = "order_items",
    primaryKeys = ["orderId", "productId"],
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class OrderItemEntity(
    val orderId: String,
    val productId: String,
    val productName: String,
    val unitPriceInCents: Long,
    val quantity: Int
)

fun OrderItemEntity.toDomain(): OrderItem {
    return OrderItem(
        productId = productId,
        productName = productName,
        unitPriceInCents = unitPriceInCents,
        quantity = quantity
    )
}

fun OrderItem.toEntity(orderId: String): OrderItemEntity {
    return OrderItemEntity(
        orderId = orderId,
        productId = productId,
        productName = productName,
        unitPriceInCents = unitPriceInCents,
        quantity = quantity
    )
}
