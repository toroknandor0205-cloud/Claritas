package com.claritas.app

import android.app.Application
import com.claritas.app.data.AppDatabase
import com.claritas.app.data.Repository
import com.claritas.app.data.seedIfEmpty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ClaritasApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { Repository(database) }

    override fun onCreate() {
        super.onCreate()
        // Seed sample data on first launch
        CoroutineScope(Dispatchers.IO).launch {
            try {
                seedIfEmpty(database)
            } catch (_: Exception) {
                // already seeded or other issue – ignore
            }
        }
    }
}
