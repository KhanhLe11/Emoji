package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

internal class Bounce(direction: Direction, shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override var direction = Direction.RIGHT

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(2)
        sprites.add(Sprite(17, 0, 0, 30))
        sprites.add(Sprite(18, 0, 0, 30))
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = if (ThreadLocalRandom.current().nextBoolean()) WalkLeft(shimejiId, flinging = flinging) else WalkRight(shimejiId, flinging = flinging)

    override val isOneShot: Boolean
        get() = true

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
    }

    init {
        this.direction = direction
    }
}
