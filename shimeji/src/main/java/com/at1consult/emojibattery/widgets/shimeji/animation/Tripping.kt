package com.at1consult.emojibattery.widgets.shimeji.animation

internal abstract class Tripping(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {
    override val isOneShot: Boolean
        get() = true

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
    }
}