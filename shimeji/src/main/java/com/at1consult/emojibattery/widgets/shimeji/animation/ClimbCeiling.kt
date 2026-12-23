package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

abstract class ClimbCeiling(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {
    override val isOneShot: Boolean
        get() = false

    override fun getOptionalAnimation(): Animation {
        return when (ThreadLocalRandom.current().nextInt(1, 3)) {
            1 -> ClimbCeilingRight(shimejiId, flinging = flinging)
            2 -> ClimbCeilingLeft(shimejiId, flinging = flinging)
            else -> Falling(direction, shimejiId, flinging = flinging)
        }

    }

    override fun getMaxDuration(): Int {
        return 60
    }
}
