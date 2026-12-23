package com.at1consult.emojibattery.ui.main

import androidx.compose.runtime.Composable
import com.at1consult.emojibattery.common.base.BaseAppComposeActivity
import com.at1consult.emojibattery.navigation.AppNavDisplay
import com.at1consult.emojibattery.ui.nointernet.NoInternetHost

class MainActivity : BaseAppComposeActivity() {

    @Composable
    override fun ScreenContent() {
        AppNavDisplay()
        NoInternetHost()
    }
}
