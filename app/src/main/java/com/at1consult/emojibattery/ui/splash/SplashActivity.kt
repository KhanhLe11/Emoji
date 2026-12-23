package com.at1consult.emojibattery.ui.splash

import android.content.Intent
import androidx.compose.runtime.Composable
import com.at1consult.emojibattery.common.base.BaseAppComposeActivity
import com.at1consult.emojibattery.ui.main.MainActivity

class SplashActivity : BaseAppComposeActivity() {

    @Composable
    override fun ScreenContent() {
        SplashRoute(onNavigateMain = ::openMain)
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
