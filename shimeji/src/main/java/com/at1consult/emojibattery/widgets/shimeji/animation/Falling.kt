package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

class Falling(var direction2: Direction?, shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override var direction = if (ThreadLocalRandom.current().nextBoolean()) Direction.LEFT else Direction.RIGHT


    private fun randomm(): Int {
        val x = 1
        val xmenor = -1

        return when (ThreadLocalRandom.current().nextInt(0, 3)) {
            0 -> x
            1 -> xmenor
            else -> 0
        }
    }

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(1)
        sprites.add(Sprite(3, randomm(), ThreadLocalRandom.current().nextInt(4, 7), 60))
        return sprites

    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    private fun nextDirection(): Direction = direction2 ?: direction

    override val nextAnimation: Animation
        get() = Bounce(nextDirection(), shimejiId, flinging = flinging)

    override val isOneShot: Boolean
        get() = false

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
        nextAnimationRequested = atBottom
    }
}
