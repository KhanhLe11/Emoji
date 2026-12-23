package com.at1consult.emojibattery.common.extension

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * [stateIn] for a ViewModel: collects only while observed and survives a rotation.
 * Handle errors with `catch` before calling it when the source can fail.
 */
fun <T> Flow<T>.asStateIn(scope: CoroutineScope, initialValue: T): StateFlow<T> = stateIn(
    scope = scope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = initialValue,
)
