package com.at1consult.emojibattery.ui.welcomeback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.at1consult.emojibattery.R
import com.at1consult.emojibattery.component.AppButton
import com.at1consult.emojibattery.ui.theme.BaseProjectTheme
import com.at1consult.emojibattery.utils.FeatureTags

@Composable
fun WelcomeBackScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .testTag(FeatureTags.WELCOMEBACK_ROOT)
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.txt_welcome_back_title),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall,
        )
        AppButton(
            text = stringResource(R.string.txt_welcome_back_continue),
            onClick = onContinue,
            modifier = Modifier.testTag(FeatureTags.WELCOMEBACK_CONTINUE_BTN),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeBackScreenPreview() {
    BaseProjectTheme { WelcomeBackScreen(onContinue = {}) }
}
