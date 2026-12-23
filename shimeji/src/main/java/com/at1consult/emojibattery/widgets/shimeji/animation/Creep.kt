package com.at1consult.emojibattery.widgets.shimeji.animation

internal abstract class Creep(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {
    override val isOneShot: Boolean
        get() = false
}