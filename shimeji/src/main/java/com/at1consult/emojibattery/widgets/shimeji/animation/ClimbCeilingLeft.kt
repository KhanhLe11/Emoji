package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class ClimbCeilingLeft(shimejiId: Int, flinging: Boolean) : ClimbCeiling(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {

        val sprites: MutableList<Sprite> = ArrayList(8)
        sprites.add(Sprite(24, 0, 0, 20))
        sprites.add(Sprite(24, -1, 0, 15))
        sprites.add(Sprite(22, -1, 0, 10))
        sprites.add(Sprite(23, -1, 0, 15))

        return sprites
    }

    override val nextAnimation: Animation
        get() = when (ThreadLocalRandom.current().nextInt(1, 5)) {
            1 -> DescendLeft(shimejiId, flinging = flinging)
            2 -> ClimbCeilingRight(shimejiId, flinging = flinging)
            3 -> ClimbCeilingRight(shimejiId, flinging = flinging)
            else -> Falling(direction, shimejiId, flinging = flinging)
        }

    override val direction: Direction
        get() = Direction.LEFT

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
        nextAnimationRequested = atLeft
    }
}
