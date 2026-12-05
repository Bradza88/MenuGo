package com.example.menugo.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

class DatabaseSeed : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        val products = listOf(
            ProductEntity(
                id = "product-1",
                name = "Classic Burger",
                description = "Beef, cheese, lettuce and tomato.",
                priceInCents = 300000L,
                category = "HAMBURGERS"
            ),
            ProductEntity(
                id = "product-2",
                name = "French Fries",
                description = "A portion of crispy french fries.",
                priceInCents = 180000L,
                category = "SIDES",
                isOnPromotion = true
            ),
            ProductEntity(
                id = "product-3",
                name = "Soft Drink",
                description = "A medium soft drink.",
                priceInCents = 120000L,
                category = "DRINKS"
            ),
            ProductEntity(
                id = "product-4",
                name = "Chocolate Sundae",
                description = "Vanilla ice cream with chocolate sauce.",
                priceInCents = 150000L,
                category = "DESSERTS"
            )
        )

        for (product in products) {
            db.execSQL(
                """
                INSERT INTO products (
                    id, name, description, priceInCents, category,
                    imageUri, isOnPromotion, isAvailable
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    product.id,
                    product.name,
                    product.description,
                    product.priceInCents,
                    product.category,
                    product.imageUri,
                    if (product.isOnPromotion) 1 else 0,
                    if (product.isAvailable) 1 else 0
                )
            )
        }

        val branches = listOf(
            BranchEntity(
                id = "branch-1",
                name = "MenuGo Demo Center",
                address = "Sample pickup address A",
                latitude = 9.935,
                longitude = -84.084,
                openingHours = "11:00 - 22:00"
            ),
            BranchEntity(
                id = "branch-2",
                name = "MenuGo Demo North",
                address = "Sample pickup address B",
                latitude = 9.945,
                longitude = -84.084,
                openingHours = "11:00 - 21:00"
            )
        )

        for (branch in branches) {
            db.execSQL(
                """
                INSERT INTO branches (
                    id, name, address, latitude, longitude,
                    openingHours, isActive
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    branch.id,
                    branch.name,
                    branch.address,
                    branch.latitude,
                    branch.longitude,
                    branch.openingHours,
                    if (branch.isActive) 1 else 0
                )
            )
        }
    }
}
