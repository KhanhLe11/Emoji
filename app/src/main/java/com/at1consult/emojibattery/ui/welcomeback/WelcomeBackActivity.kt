package com.at1consult.emojibattery.ui.welcomeback

import androidx.compose.runtime.Composable
import com.at1consult.emojibattery.common.base.BaseAppComposeActivity

/** Shown on top of the current screen when the user returns to the app; closing it goes back there. */
class WelcomeBackActivity : BaseAppComposeActivity() {

    @Composable
    override fun ScreenContent() {
        WelcomeBackScreen(onContinue = ::finish)
    }
}
