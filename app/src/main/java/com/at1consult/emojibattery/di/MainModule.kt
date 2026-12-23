package com.at1consult.emojibattery.di

import android.os.SystemClock
import com.at1consult.emojibattery.app.AppForegroundTracker
import com.at1consult.emojibattery.component.ClickDebouncer
import com.at1consult.emojibattery.data.local.prefs.MyDataStore
import com.at1consult.emojibattery.data.local.repository.ConnectionRepository
import com.at1consult.emojibattery.data.remote.Secrets
import com.at1consult.emojibattery.ui.nointernet.NoInternetViewModel
import com.at1consult.emojibattery.ui.splash.SplashViewModel
import com.at1consult.emojibattery.utils.Constants
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** App-wide helpers and local storage. */
val appModule = module {
    single { ClickDebouncer(now = SystemClock::elapsedRealtime) }
    single { MyDataStore(androidContext()) }
    single { AppForegroundTracker() }
}

val apiModule = module {
    single {
        OkHttpClient.Builder()
            .connectTimeout(Constants.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(Secrets.getBaseUrl())
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

val repositoryModule = module {
    single { ConnectionRepository(androidContext()) }
}

val viewModelModules = module {
    viewModelOf(::SplashViewModel)
    viewModelOf(::NoInternetViewModel)
}

val appModules = listOf(appModule, apiModule, repositoryModule, viewModelModules)
