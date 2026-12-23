package com.at1consult.emojibattery.component

private const val CLICK_INTERVAL_MILLIS = 500L

/**
 * One app-wide debouncer (a Koin single), so two different buttons tapped within the window
 * can't both fire, e.g. double navigation. [now] must be a monotonic clock in milliseconds.
 */
class ClickDebouncer(
    private val intervalMillis: Long = CLICK_INTERVAL_MILLIS,
    private val now: () -> Long,
) {
    private var lastAccepted: Long? = null

    fun tryClick(): Boolean {
        val time = now()
        lastAccepted?.let { if (time - it < intervalMillis) return false }
        lastAccepted = time
        return true
    }
}
