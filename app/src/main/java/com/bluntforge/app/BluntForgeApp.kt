package com.bluntforge.app

import android.app.Application
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.SeedData
import com.bluntforge.app.manager.LocalizationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BluntForgeApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        LocalizationManager.loadPrefs(this)

        // Seed preset data on first launch
        applicationScope.launch {
            SeedData.seedIfNeeded(database)
        }
    }
}
