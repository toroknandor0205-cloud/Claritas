package com.claritas.app

import android.app.Application
import com.claritas.app.data.AppDatabase
import com.claritas.app.data.Repository

class ClaritasApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { Repository(database) }
}
