package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class WalkRight(shimejiId: Int, flinging: Boolean) : Walk(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(4)
        sprites.add(Sprite(0, 1, 0, 15))
        sprites.add(Sprite(1, 1, 0, 15))
        sprites.add(Sprite(0, 1, 0, 15))
        sprites.add(Sprite(2, 1, 0, 15))

        return sprites
    }

    override val nextAnimation: Animation
        get() = if (ThreadLocalRandom.current().nextBoolean()) ClimbRight(shimejiId, flinging = flinging) else WalkLeft(shimejiId, flinging = flinging)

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
