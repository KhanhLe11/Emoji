package com.at1consult.emojibattery.app

import android.app.Application
import com.at1consult.emojibattery.BuildConfig
import com.at1consult.emojibattery.data.remote.Secrets
import com.at1consult.emojibattery.di.appModules
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            checkSecrets()
        }
        startKoin {
            androidContext(this@MyApplication)
            modules(appModules)
        }
        get<AppForegroundTracker>().register(this)
    }

    /** A wrong JNI function name still builds; this makes it visible at launch in debug. */
    private fun checkSecrets() {
        try {
            check(Secrets.getBaseUrl().isNotBlank()) { "Base URL is blank" }
            Timber.i("Secrets loaded")
        } catch (e: LinkageError) {
            Timber.e(e, "Secrets not loaded: check the JNI names in native-lib.cpp")
        }
    }
}
