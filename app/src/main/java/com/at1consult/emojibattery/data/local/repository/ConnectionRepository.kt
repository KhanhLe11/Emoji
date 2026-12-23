package com.at1consult.emojibattery.data.local.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.at1consult.emojibattery.common.extension.hasValidatedInternet
import com.at1consult.emojibattery.common.extension.isNetworkConnected
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import timber.log.Timber

/**
 * Internet state of the default network. Losing Wi-Fi while mobile data is up (or the reverse)
 * is not reported as a loss of connection.
 */
class ConnectionRepository(private val context: Context) {

    fun isOnline(): Boolean = context.isNetworkConnected()

    /** Emits the current state first, then every change. */
    fun observeOnline(): Flow<Boolean> = callbackFlow {
        // No callback comes while there is no network, so the first value is read directly.
        trySend(isOnline())

        val manager = context.getSystemService(ConnectivityManager::class.java)
        if (manager == null) {
            close()
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            private var current: Network? = null

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                current = network
                trySend(networkCapabilities.hasValidatedInternet())
            }

            override fun onLost(network: Network) {
                if (network != current) return
                current = null
                trySend(false)
            }
        }

        runCatching { manager.registerDefaultNetworkCallback(callback) }
            .onFailure {
                // Some devices refuse the callback: end the flow instead of keeping a stale value.
                Timber.w(it, "Cannot observe the network")
                close()
            }

        awaitClose { runCatching { manager.unregisterNetworkCallback(callback) } }
    }.distinctUntilChanged().flowOn(Dispatchers.IO)
}
