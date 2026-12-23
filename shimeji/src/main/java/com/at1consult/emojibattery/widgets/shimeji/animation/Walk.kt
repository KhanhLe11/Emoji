package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

abstract class Walk(shimejiId: Int, flinging: Boolean) :
    Animation(shimejiId, flinging) {

    override fun getOptionalAnimation(): Animation {
        return when (ThreadLocalRandom.current().nextInt(0, 11)) {
            0 -> Sit(direction, shimejiId, flinging = flinging)
            1 -> Stand(direction, shimejiId, flinging = flinging)
            2 -> Sprawl(direction, shimejiId, flinging = flinging)
            3 -> Wink(direction, shimejiId, flinging = flinging)
            4 -> SitAndDangleLegs(
                direction,
                shimejiId,
                flinging = flinging
            )

            5 -> SitWithLegsDown(direction, shimejiId, flinging = flinging)
            6 -> SitAndLookUp(direction, shimejiId, flinging = flinging)
            7 -> Chill(direction, shimejiId, flinging = flinging)
            8 -> if (direction === Direction.LEFT) TrippingLeft(
                shimejiId, flinging = flinging
            ) else {
                TrippingRight(shimejiId, flinging = flinging)
            }

            9 -> if (direction === Direction.LEFT) {
                CreepLeft(shimejiId, flinging = flinging)
            } else {
                CreepRight(shimejiId, flinging = flinging)
            }

            else -> if (direction === Direction.LEFT) {
                JumpLeft(shimejiId, flinging = flinging)
            } else {
                JumpRight(shimejiId, flinging = flinging)
            }
        }
    }

    override fun getMaxDuration(): Int {
        return ThreadLocalRandom.current().nextInt(10, 160)
    }

    override val isOneShot: Boolean
        get() = false
}
