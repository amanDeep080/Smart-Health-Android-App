package com.example.smarthealthtracker

import android.app.Application
import com.example.smarthealthtracker.data.database.AppDatabase
import com.example.smarthealthtracker.utils.NotificationHelper

/**
 * Application class — initialises global singletons on startup.
 * Register this in AndroidManifest.xml via android:name=".HealthApplication"
 */
class HealthApplication : Application() {

    /** Lazily-initialised Room database instance */
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        // Create notification channels once on first launch
        NotificationHelper.createChannels(this)
    }
}