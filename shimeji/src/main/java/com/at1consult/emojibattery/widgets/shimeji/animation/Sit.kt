package com.at1consult.emojibattery.widgets.shimeji.animation

class Sit internal constructor(override val direction: Direction, shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    // if paid enable y talk enable traer el index 46
    // el index es el numero en la columna frame
    override fun getSprites(): MutableList<Sprite>? {
        val sprites: MutableList<Sprite> = ArrayList(1)
        sprites.add(Sprite(10, 0, 0, 250)) // original duration 250,index 10
        return sprites
    }

    override fun getOptionalAnimation(): Animation? {
        return null
    }

    fun drop(): Animation {
        return nextAnimation
    }

    override val nextAnimation: Animation
        get() = if (direction === Direction.LEFT) WalkLeft(shimejiId, flinging = flinging) else WalkRight(shimejiId, flinging = flinging)

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
    }

    override val isOneShot: Boolean
        get() = true

}
