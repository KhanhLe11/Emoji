package com.at1consult.emojibattery.ui.splash

import androidx.compose.runtime.Composable
import com.at1consult.emojibattery.component.CollectEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashRoute(
    onNavigateMain: () -> Unit,
    viewModel: SplashViewModel = koinViewModel(),
) {
    CollectEffect(viewModel.uiEffect) { effect ->
        when (effect) {
            SplashUiEffect.NavigateMain -> onNavigateMain()
        }
    }
    SplashScreen()
}
