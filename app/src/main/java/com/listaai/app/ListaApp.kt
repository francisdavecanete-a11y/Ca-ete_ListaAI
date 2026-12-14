package com.listaai.app

import android.app.Application
import androidx.room.Room
import com.listaai.app.ai.GeminiClient
import com.listaai.app.data.AppDatabase
import com.listaai.app.data.SettingsStore
import com.listaai.app.data.StoreRepository

class ListaApp : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "listaai.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val repository: StoreRepository by lazy { StoreRepository(database) }

    val settings: SettingsStore by lazy { SettingsStore(this) }

    val gemini: GeminiClient by lazy {
        GeminiClient(
            apiKeyProvider = { settings.readApiKey() },
            modelProvider = { settings.model.value },
        )
    }
}
