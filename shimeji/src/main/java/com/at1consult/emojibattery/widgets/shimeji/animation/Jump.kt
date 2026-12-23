package com.at1consult.emojibattery.widgets.shimeji.animation

abstract class Jump(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {
    override val isOneShot: Boolean
        get() = false
}