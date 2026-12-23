package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

internal class TrippingRight(shimejiId: Int, flinging: Boolean) : Tripping(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(5)
        val random2 = ThreadLocalRandom.current().nextInt(2, 4)

        sprites.add(Sprite(18, random2, 0, 8))
        sprites.add(Sprite(17, random2, 0, 4))
        sprites.add(Sprite(19, random2, 0, 4))
        sprites.add(Sprite(19, 0, 0, 10))
        sprites.add(Sprite(18, random2, 0, 4))

        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = WalkRight(shimejiId, flinging = flinging)

    override val direction: Direction
        get() = Direction.RIGHT
}
