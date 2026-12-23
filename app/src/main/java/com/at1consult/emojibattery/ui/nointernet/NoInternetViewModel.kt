package com.at1consult.emojibattery.ui.nointernet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.at1consult.emojibattery.app.AppForegroundTracker
import com.at1consult.emojibattery.data.local.repository.ConnectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import timber.log.Timber

/**
 * Shows the "No internet" dialog while offline. A dismiss lasts until the network comes back or
 * the user returns to the app from the background; a rotation keeps it.
 */
class NoInternetViewModel(
    private val connectionRepository: ConnectionRepository,
    foregroundTracker: AppForegroundTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoInternetUiState(isOnline = connectionRepository.isOnline()))
    val uiState: StateFlow<NoInternetUiState> = _uiState.asStateFlow()

    init {
        connectionRepository.observeOnline()
            .onEach { online ->
                _uiState.update { it.copy(isOnline = online, isDismissed = it.isDismissed && !online) }
            }
            .catch { Timber.w(it, "Cannot observe the network") }
            .launchIn(viewModelScope)

        // Reads the network again too, in case the device refused the network callback.
        foregroundTracker.returns
            .onEach { _uiState.value = NoInternetUiState(isOnline = connectionRepository.isOnline()) }
            .launchIn(viewModelScope)
    }

    fun onAction(action: NoInternetUiAction) {
        when (action) {
            NoInternetUiAction.Dismiss,
            NoInternetUiAction.TryAgain,
            -> _uiState.update { it.copy(isDismissed = true) }
        }
    }
}
