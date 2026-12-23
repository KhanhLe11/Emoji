package com.at1consult.emojibattery.widgets.shimeji.animation

internal class SitAndLookUp(override val direction: Direction, shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(1)
        sprites.add(Sprite(25, 0, 0, 250)) //250
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    override val nextAnimation: Animation
        get() = if (direction === Direction.LEFT) {
            WalkLeft(shimejiId, flinging = flinging)
        } else {
            WalkRight(shimejiId, flinging = flinging)
        }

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
