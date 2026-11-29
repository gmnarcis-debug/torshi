package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.TorshiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TorshiApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: TorshiRepository by lazy { TorshiRepository(database.torshiDao()) }
    val themePreferences: ThemePreferencesRepository by lazy { ThemePreferencesRepository(this) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
