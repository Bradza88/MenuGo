package com.example.menugo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.menugo.domain.model.Branch
import com.example.menugo.domain.model.Order
import com.example.menugo.domain.model.OrderItem
import com.example.menugo.domain.model.OrderStatus

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val createdAtEpochMillis: Long,
    val status: String,
    val branchId: String,
    val branchName: String,
    val branchAddress: String,
    val branchLatitude: Double,
    val branchLongitude: Double,
    val branchOpeningHours: String,
    val branchIsActive: Boolean
)

fun OrderEntity.toDomain(items: List<OrderItem>): Order {
    return Order(
        id = id,
        items = items,
        branch = Branch(
            id = branchId,
            name = branchName,
            address = branchAddress,
            latitude = branchLatitude,
            longitude = branchLongitude,
            openingHours = branchOpeningHours,
            isActive = branchIsActive
        ),
        createdAtEpochMillis = createdAtEpochMillis,
        status = OrderStatus.valueOf(status)
    )
}

fun Order.toEntity(): OrderEntity {
    return OrderEntity(
        id = id,
        createdAtEpochMillis = createdAtEpochMillis,
        status = status.name,
        branchId = branch.id,
        branchName = branch.name,
        branchAddress = branch.address,
        branchLatitude = branch.latitude,
        branchLongitude = branch.longitude,
        branchOpeningHours = branch.openingHours,
        branchIsActive = branch.isActive
    )
}