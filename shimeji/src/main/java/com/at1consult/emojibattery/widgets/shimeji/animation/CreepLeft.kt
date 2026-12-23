package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

internal class CreepLeft(shimejiId: Int, flinging: Boolean) : Creep(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {

        val sprites: MutableList<Sprite> = ArrayList(5)
        val random = ThreadLocalRandom.current().nextInt(-3, -2)

        sprites.add(Sprite(19, 0, 0, 12))
        sprites.add(Sprite(19, random, 0, 12))
        sprites.add(Sprite(20, random, 0, 12))
        sprites.add(Sprite(20, random, 0, 12))
        sprites.add(Sprite(20, 0, 0, 12))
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
