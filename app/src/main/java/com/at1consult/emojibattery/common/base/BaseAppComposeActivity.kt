package com.at1consult.emojibattery.common.base

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.at1consult.emojibattery.ui.theme.BaseProjectTheme
import com.at1consult.emojibattery.utils.exposeTestTags

/** Navigation bar color below Android 8, which cannot draw dark icons on a light bar. */
private val LegacyNavigationBarScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

/** Base of every Activity: edge-to-edge, app theme and QA test tags. */
abstract class BaseAppComposeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Light bars always: the default follows the system and would draw white icons on our light
        // background when the phone is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, LegacyNavigationBarScrim),
        )
        super.onCreate(savedInstanceState)
        setContent {
            BaseProjectTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .exposeTestTags(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ScreenContent()
                }
            }
        }
    }

    @Composable
    protected abstract fun ScreenContent()
}
