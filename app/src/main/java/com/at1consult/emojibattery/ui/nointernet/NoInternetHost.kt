package com.at1consult.emojibattery.ui.nointernet

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.at1consult.emojibattery.R
import com.at1consult.emojibattery.app.AppForegroundTracker
import com.at1consult.emojibattery.common.extension.showToast
import com.at1consult.emojibattery.ui.nointernet.component.NoInternetDialog
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import timber.log.Timber

/** Place it once per Activity, next to the navigation: the dialog then covers every screen. */
@Composable
fun NoInternetHost(viewModel: NoInternetViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val foregroundTracker = koinInject<AppForegroundTracker>()

    if (uiState.isDialogVisible) {
        NoInternetDialog(
            onTryAgain = {
                viewModel.onAction(NoInternetUiAction.TryAgain)
                context.openWifiSettings(foregroundTracker)
            },
            onDismiss = { viewModel.onAction(NoInternetUiAction.Dismiss) },
        )
    }
}

private fun Context.openWifiSettings(foregroundTracker: AppForegroundTracker) {
    try {
        startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
        foregroundTracker.markExternalLaunch()
    } catch (_: ActivityNotFoundException) {
        showToast(R.string.txt_no_internet_wifi_settings_missing)
    } catch (e: SecurityException) {
        Timber.w(e, "Cannot open Wi-Fi settings")
        showToast(R.string.txt_no_internet_wifi_settings_error)
    }
}
