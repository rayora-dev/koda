package com.koda.ai

import android.app.Application
import androidx.room.Room
import com.koda.ai.data.KodaRepository
import com.koda.ai.data.local.AppDatabase
import com.koda.ai.data.local.SecureKeyStore
import com.koda.ai.data.local.SettingsStore

class KodaApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

class AppContainer(app: Application) {
    val db: AppDatabase = Room.databaseBuilder(app, AppDatabase::class.java, "koda.db")
        .fallbackToDestructiveMigration()
        .build()
    val keyStore = SecureKeyStore(app)
    val settingsStore = SettingsStore(app)
    val repository = KodaRepository(db, keyStore, settingsStore)
}
