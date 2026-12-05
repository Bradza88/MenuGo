package com.example.menugo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.menugo.domain.model.Branch

@Entity(tableName = "branches")
data class BranchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val openingHours: String,
    val isActive: Boolean = true
)

fun BranchEntity.toDomain(): Branch {
    return Branch(
        id = id,
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        openingHours = openingHours,
        isActive = isActive
    )
}

fun Branch.toEntity(): BranchEntity {
    return BranchEntity(
        id = id,
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        openingHours = openingHours,
        isActive = isActive
    )
}
