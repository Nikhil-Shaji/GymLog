package com.gymlog.app

import android.app.Application
import com.gymlog.app.data.local.AppDatabase
import com.gymlog.app.di.AppContainer
import com.gymlog.app.di.DefaultAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GymLogApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        com.gymlog.app.data.preferences.TimerPreferences.init(this)
        com.gymlog.app.data.preferences.UserPreferences.init(this)
        // Ensure database is initialized and seeded on startup
        CoroutineScope(Dispatchers.IO).launch {
            AppDatabase.seedDatabase(container.database)
        }
    }
}
