package com.at1consult.emojibattery.ui.nointernet

sealed interface NoInternetUiAction {
    /** Back while the dialog is open. */
    data object Dismiss : NoInternetUiAction

    /** The host then opens the Wi-Fi settings. */
    data object TryAgain : NoInternetUiAction
}
