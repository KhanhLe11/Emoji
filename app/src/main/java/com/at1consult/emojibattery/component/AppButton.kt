package com.at1consult.emojibattery.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Primary button of the app; clicks are debounced by [rememberDebouncedClick]. */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = rememberDebouncedClick(onClick),
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
    ) {
        Text(text = text)
    }
}
