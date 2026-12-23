package com.at1consult.emojibattery.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.at1consult.emojibattery.data.local.prefs.MyDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class SplashViewModel(private val dataStore: MyDataStore) : ViewModel() {

    private val _uiEffect = Channel<SplashUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    init {
        viewModelScope.launch {
            // The first-open flow (Language, Intro) will branch on this value.
            Timber.d("Onboarding completed: %s", readOnboardingCompleted())
            _uiEffect.send(SplashUiEffect.NavigateMain)
        }
    }

    private suspend fun readOnboardingCompleted(): Boolean = try {
        dataStore.isOnboardingCompleted.first()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.e(e, "Cannot read onboarding state")
        false
    }
}
