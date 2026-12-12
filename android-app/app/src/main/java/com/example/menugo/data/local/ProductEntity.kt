package com.example.menugo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.menugo.domain.model.Product
import com.example.menugo.domain.model.ProductCategory

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val priceInCents: Long,
    val category: String,
    val imageUri: String? = null,
    val isOnPromotion: Boolean = false,
    val isAvailable: Boolean = true
)

fun ProductEntity.toDomain(): Product {
    return Product(
        id = id,
        name = name,
        description = description,
        priceInCents = priceInCents,
        category = ProductCategory.valueOf(category),
        imageUri = imageUri,
        isOnPromotion = isOnPromotion,
        isAvailable = isAvailable
    )
}

fun Product.toEntity(): ProductEntity {
    return ProductEntity(
        id = id,
        name = name,
        description = description,
        priceInCents = priceInCents,
        category = category.name,
        imageUri = imageUri,
        isOnPromotion = isOnPromotion,
        isAvailable = isAvailable
    )
}
