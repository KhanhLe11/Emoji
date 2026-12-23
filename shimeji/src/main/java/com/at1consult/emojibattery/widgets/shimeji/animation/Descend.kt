package com.at1consult.emojibattery.widgets.shimeji.animation

import java.util.concurrent.ThreadLocalRandom

abstract class Descend(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {

        val random = ThreadLocalRandom.current().nextInt(1, 2)
        val sprites: MutableList<Sprite> = ArrayList(8)
        sprites.add(Sprite(13, 0, 0, 9))
        sprites.add(Sprite(13, 0, random, 7))
        sprites.add(Sprite(11, 0, random, 7))
        sprites.add(Sprite(12, 0, random, 7))
        sprites.add(Sprite(12, 0, 0, 9))
        sprites.add(Sprite(12, 0, random, 7))
        sprites.add(Sprite(11, 0, random, 7))
        sprites.add(Sprite(13, 0, random, 7))

        return sprites
    }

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
