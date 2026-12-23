package com.at1consult.emojibattery.ui.nointernet.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.at1consult.emojibattery.R
import com.at1consult.emojibattery.component.AppButton
import com.at1consult.emojibattery.ui.theme.BaseProjectTheme
import com.at1consult.emojibattery.utils.TestTags
import com.at1consult.emojibattery.utils.exposeTestTags

private val CardMaxWidth = 400.dp

@Composable
fun NoInternetDialog(onTryAgain: () -> Unit, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .exposeTestTags()
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            NoInternetCard(onTryAgain = onTryAgain)
        }
    }
}

@Composable
private fun NoInternetCard(onTryAgain: () -> Unit) {
    Surface(
        modifier = Modifier
            .testTag(TestTags.SCREEN_NO_INTERNET)
            .widthIn(max = CardMaxWidth)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Only the text part scrolls, so the button stays visible in landscape or with a large font.
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // TODO: placeholder image. Coil because painterResource cannot load an adaptive icon.
                AsyncImage(
                    model = R.mipmap.ic_launcher,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                )
                Text(
                    text = stringResource(R.string.txt_no_internet_title),
                    modifier = Modifier.semantics { heading() },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.txt_no_internet_message),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            AppButton(
                text = stringResource(R.string.txt_no_internet_try_again),
                onClick = onTryAgain,
                modifier = Modifier
                    .testTag(TestTags.NET_RETRY)
                    .fillMaxWidth(),
            )
        }
    }
}

@Preview
@Preview(name = "Large font", fontScale = 1.3f)
@Composable
private fun NoInternetCardPreview() {
    BaseProjectTheme { NoInternetCard(onTryAgain = {}) }
}
