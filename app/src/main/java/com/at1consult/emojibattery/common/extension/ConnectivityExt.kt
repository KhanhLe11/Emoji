package com.at1consult.emojibattery.common.extension

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Whether the active network has internet access that the system has validated.
 * Returns true when the state cannot be read, so a system error never blocks the user.
 */
fun Context.isNetworkConnected(): Boolean = runCatching {
    val manager = getSystemService(ConnectivityManager::class.java) ?: return@runCatching true
    val network = manager.activeNetwork ?: return@runCatching false
    val capabilities = manager.getNetworkCapabilities(network) ?: return@runCatching false
    capabilities.hasValidatedInternet()
}.getOrDefault(true)

/** VALIDATED is needed too: a Wi-Fi behind a sign-in page already has the INTERNET capability. */
fun NetworkCapabilities.hasValidatedInternet(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
