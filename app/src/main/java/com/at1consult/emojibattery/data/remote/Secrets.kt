package com.at1consult.emojibattery.data.remote

import androidx.annotation.Keep

/** Bridge to `native-lib.cpp`, which holds the base URL and any other sensitive string. */
@Keep
object Secrets {

    init {
        System.loadLibrary("emojibattery")
    }

    external fun getBaseUrl(): String
}
