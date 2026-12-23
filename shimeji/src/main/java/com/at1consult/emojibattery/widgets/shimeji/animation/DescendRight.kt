package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class DescendRight(shimejiId: Int, flinging: Boolean) :
    Descend(shimejiId, flinging) {

    override val nextAnimation: Animation
        get() = when (ThreadLocalRandom.current().nextInt(1, 5)) {
            1 -> JumpLeft(shimejiId, flinging = flinging)
            2 -> ClimbRight(shimejiId, flinging = flinging)
            3 -> WalkLeft(shimejiId, flinging = flinging)
            else -> Falling(direction, shimejiId, flinging = flinging)
        }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val direction: Direction
        get() = Direction.RIGHT
}
