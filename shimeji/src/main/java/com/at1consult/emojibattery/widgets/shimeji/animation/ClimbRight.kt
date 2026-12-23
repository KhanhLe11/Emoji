package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class ClimbRight(shimejiId: Int, flinging: Boolean) : Climb(shimejiId, flinging) {

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
        super.checkBorders(atTop, atBottom, atLeft, atRight)
    }

    override val direction: Direction
        get() = Direction.RIGHT

    override val nextAnimation: Animation
        get() = ClimbCeilingLeft(shimejiId, flinging = flinging)

    override fun getOptionalAnimation(): Animation {
        return when (ThreadLocalRandom.current().nextInt(1, 4)) {
            1 -> JumpLeft(shimejiId, flinging = flinging)
            2 -> DescendRight(shimejiId, flinging = flinging)
            3 -> DescendRight(shimejiId, flinging = flinging)
            else -> Falling(direction, shimejiId, flinging = flinging)
        }
    }

}
