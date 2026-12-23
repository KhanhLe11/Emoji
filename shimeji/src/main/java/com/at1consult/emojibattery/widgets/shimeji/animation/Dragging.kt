package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class Dragging(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override val direction: Direction =
        if (ThreadLocalRandom.current().nextBoolean()) Direction.LEFT else Direction.RIGHT

    fun drop(): Animation {
        return nextAnimation
    }

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(7)
        sprites.add(Sprite(4, 0, 0, 10))
        sprites.add(Sprite(5, 0, 0, 10))
        sprites.add(Sprite(6, 0, 0, 10))
        sprites.add(Sprite(8, 0, 0, 10))
        sprites.add(Sprite(6, 0, 0, 10))
        sprites.add(Sprite(7, 0, 0, 10))
        sprites.add(Sprite(9, 0, 0, 10))
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = Falling(direction, shimejiId, flinging = flinging)

    override val isOneShot: Boolean
        get() = false

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
    }

}
