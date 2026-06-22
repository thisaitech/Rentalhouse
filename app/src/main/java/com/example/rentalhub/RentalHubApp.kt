package com.example.rentalhub

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for RentalHub.
 * Annotated with @HiltAndroidApp to trigger Hilt's code generation.
 */
@HiltAndroidApp
class RentalHubApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler(CrashHandler(this))
    }
}
