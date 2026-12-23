package com.at1consult.emojibattery.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

private val COMPACT_HEIGHT = 480.dp

/** True when the window is wider than tall or shorter than 480dp: landscape, split screen, small phones. */
@Composable
fun rememberIsCompactHeight(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    if (size == IntSize.Zero) return false
    return size.width > size.height || with(LocalDensity.current) { size.height.toDp() } < COMPACT_HEIGHT
}
