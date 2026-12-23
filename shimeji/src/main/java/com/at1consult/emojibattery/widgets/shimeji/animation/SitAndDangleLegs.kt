package com.at1consult.emojibattery.widgets.shimeji.animation

internal class SitAndDangleLegs(
    override val direction: Direction,
    shimejiId: Int,
    flinging: Boolean
) : Animation(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {
        val sprites: MutableList<Sprite> = ArrayList(12)
        sprites.add(Sprite(29, 0, 0, 15))
        sprites.add(Sprite(30, 0, 0, 15))
        sprites.add(Sprite(31, 0, 0, 15))
        sprites.add(Sprite(32, 0, 0, 15))

        sprites.add(Sprite(29, 0, 0, 15))
        sprites.add(Sprite(30, 0, 0, 15))
        sprites.add(Sprite(31, 0, 0, 15))
        sprites.add(Sprite(32, 0, 0, 15))

        sprites.add(Sprite(29, 0, 0, 15))
        sprites.add(Sprite(30, 0, 0, 15))
        sprites.add(Sprite(31, 0, 0, 15))
        sprites.add(Sprite(32, 0, 0, 15))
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
