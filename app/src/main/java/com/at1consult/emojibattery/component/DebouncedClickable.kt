package com.at1consult.emojibattery.component

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import org.koin.compose.koinInject

/** [clickable] with the app-wide debounce of [ClickDebouncer]. */
@Composable
fun Modifier.debouncedClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier = clickable(
    enabled = enabled,
    onClickLabel = onClickLabel,
    onClick = rememberDebouncedClick(onClick),
)

/** Same debounce for components that take an `onClick`, such as buttons. */
@Composable
fun rememberDebouncedClick(onClick: () -> Unit): () -> Unit {
    // Previews run without Koin.
    if (LocalInspectionMode.current) return onClick
    val debouncer = koinInject<ClickDebouncer>()
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(debouncer) {
        { if (debouncer.tryClick()) currentOnClick() }
    }
}
