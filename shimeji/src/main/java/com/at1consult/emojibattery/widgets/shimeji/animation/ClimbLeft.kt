package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class ClimbLeft(shimejiId: Int, flinging: Boolean) : Climb(shimejiId, flinging) {

    override val nextAnimation: Animation
        get() = ClimbCeilingRight(shimejiId, flinging = flinging)

    override fun getOptionalAnimation(): Animation {
        return when (ThreadLocalRandom.current().nextInt(1, 4)) {
            1 -> JumpRight(shimejiId, flinging = flinging)
            2 -> DescendLeft(shimejiId, flinging = flinging)
            3 -> DescendLeft(shimejiId, flinging = flinging)
            else -> Falling(direction,shimejiId, flinging = flinging)
        }
    }
    override val direction: Direction
        get() = Direction.LEFT
}
