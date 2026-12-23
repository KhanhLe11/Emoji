package com.at1consult.emojibattery.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.at1consult.emojibattery.R
import com.at1consult.emojibattery.component.AppTopBar
import com.at1consult.emojibattery.ui.theme.BaseProjectTheme
import com.at1consult.emojibattery.utils.TestTags

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.testTag(TestTags.SCREEN_HOME),
        topBar = { AppTopBar(title = stringResource(R.string.app_name)) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // TODO: home content.
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    BaseProjectTheme { MainScreen() }
}
