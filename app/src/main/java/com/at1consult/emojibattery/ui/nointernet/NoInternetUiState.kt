package com.at1consult.emojibattery.ui.nointernet

data class NoInternetUiState(
    val isOnline: Boolean = true,
    val isDismissed: Boolean = false,
) {
    val isDialogVisible: Boolean get() = !isOnline && !isDismissed
}
