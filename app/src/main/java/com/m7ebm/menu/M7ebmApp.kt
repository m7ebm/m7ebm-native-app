package com.m7ebm.menu

import android.app.Application

class M7ebmApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try { CrashLogger.dump(this, e) } catch (_: Throwable) { }
            prev?.uncaughtException(t, e)
        }
        CrashLogger.append(this, "Application.onCreate")
    }
}
