package com.at1consult.emojibattery.widgets.shimeji.animation

abstract class Climb(shimejiId: Int, flinging: Boolean) : Animation(shimejiId, flinging) {

    override fun getSprites(): MutableList<Sprite> {

        val sprites: MutableList<Sprite> = ArrayList(8)
        sprites.add(Sprite(13, 0, 0, 20))
        sprites.add(Sprite(13, 0, -1, 15))
        sprites.add(Sprite(11, 0, -1, 10))
        sprites.add(Sprite(12, 0, -1, 15))
        return sprites
    }


    override fun getMaxDuration(): Int {
        return 60
    }

    override val isOneShot: Boolean
        get() = false

    override fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    ) {
        nextAnimationRequested = atTop
    }
}
