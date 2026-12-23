package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class DescendLeft(shimejiId: Int, flinging: Boolean) :
    Descend(shimejiId, flinging) {

    override val nextAnimation: Animation
        get() = when (ThreadLocalRandom.current().nextInt(1, 5)) {
            1 -> JumpRight(shimejiId, flinging = flinging)
            2 -> ClimbLeft(shimejiId, flinging = flinging)
            3 -> WalkRight(shimejiId, flinging = flinging)
            else -> Falling(direction, shimejiId, flinging = flinging)
        }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val direction: Direction
        get() = Direction.LEFT
}
