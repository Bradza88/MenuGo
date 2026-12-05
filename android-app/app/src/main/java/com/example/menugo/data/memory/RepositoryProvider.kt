package com.example.menugo.data.memory

import android.content.Context
import com.example.menugo.data.local.AppDatabase
import com.example.menugo.data.local.MenuGoRoomRepository
import com.example.menugo.domain.repository.MenuGoRepository

object RepositoryProvider {

    private lateinit var storedRepository: MenuGoRepository

    val repository: MenuGoRepository
        get() = storedRepository

    fun initialize(context: Context) {
        if (::storedRepository.isInitialized) {
            return
        }

        val database = AppDatabase.getDatabase(
            context.applicationContext
        )

        storedRepository = MenuGoRoomRepository(database)
    }
}