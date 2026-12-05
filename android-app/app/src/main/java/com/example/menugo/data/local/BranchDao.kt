package com.example.menugo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BranchDao {

    @Query("SELECT * FROM branches WHERE isActive = 1 ORDER BY name")
    suspend fun getBranches(): List<BranchEntity>

    @Query("SELECT * FROM branches WHERE id = :branchId")
    suspend fun getBranchById(branchId: String): BranchEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBranches(branches: List<BranchEntity>)
}
