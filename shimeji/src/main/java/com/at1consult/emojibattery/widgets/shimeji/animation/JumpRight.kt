package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class JumpRight(shimejiId: Int, flinging: Boolean) : Jump(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(1)
        val random = ThreadLocalRandom.current().nextInt(3, 6)
        sprites.add(Sprite(21, random, -2, 60))
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = ClimbRight(shimejiId, flinging = flinging)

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
