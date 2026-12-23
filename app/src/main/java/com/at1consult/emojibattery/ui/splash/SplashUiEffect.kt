package com.at1consult.emojibattery.ui.splash

sealed interface SplashUiEffect {
    data object NavigateMain : SplashUiEffect
}
