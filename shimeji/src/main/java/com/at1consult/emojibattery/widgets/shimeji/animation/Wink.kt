package com.at1consult.emojibattery.widgets.shimeji.animation

internal class Wink(override val direction: Direction, shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(5)
        sprites.add(Sprite(14, 0, 0, 20))
        sprites.add(Sprite(15, 0, 0, 20))
        sprites.add(Sprite(16, 0, 0, 20))
        sprites.add(Sprite(15, 0, 0, 20))
        sprites.add(Sprite(14, 0, 0, 20))
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = if (direction === Direction.LEFT) WalkLeft(shimejiId, flinging = flinging) else WalkRight(shimejiId, flinging = flinging)

    override val isOneShot: Boolean
        get() = true

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
    }
}
