package com.example.via

import android.app.Application
import timber.log.Timber

class ViaApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Plant the standard Debug tree
        Timber.plant(Timber.DebugTree())

        // Plant the custom tree
        Timber.plant(FileLoggingTree(applicationContext))

        // We get the default handler
        var defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

        // We set a custom handler
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // Logs the fatal crash (with stack trace) so it ends up in app_logs.txt
            Timber.e(throwable, "VIA_System: FATAL crash on thread '${thread.name}'")

            // Hands the crash back to Android so the app actually dies instead of freezing silently
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}