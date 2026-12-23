package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class JumpLeft(shimejiId: Int, flinging: Boolean) : Jump(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val random = ThreadLocalRandom.current().nextInt(-6, -3)

        val sprites: MutableList<Sprite> = ArrayList(1)

        sprites.add(Sprite(21, random, -2, 60))
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = ClimbLeft(shimejiId, flinging = flinging)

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
