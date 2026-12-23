package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class ClimbCeilingRight(shimejiId: Int, flinging: Boolean) : ClimbCeiling(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {

        val sprites: MutableList<Sprite> = ArrayList(8)
        sprites.add(Sprite(24, 0, 0, 20))
        sprites.add(Sprite(24, 1, 0, 15))
        sprites.add(Sprite(22, 1, 0, 10))
        sprites.add(Sprite(23, 1, 0, 15))
        return sprites
    }

    override val nextAnimation: Animation
        get() =
            when (ThreadLocalRandom.current().nextInt(1, 5)) {
                1 -> DescendRight(shimejiId, flinging = flinging)
                2 -> ClimbCeilingLeft(shimejiId, flinging = flinging)
                3 -> ClimbCeilingLeft(shimejiId, flinging = flinging)
                else -> Falling(direction, shimejiId, flinging = flinging)
            }


    override val direction: Direction
        get() = Direction.RIGHT

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
        nextAnimationRequested = atRight
    }
}
