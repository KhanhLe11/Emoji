package com.at1consult.emojibattery.widgets.shimeji.animation

abstract class Animation(var shimejiId: Int, var flinging: Boolean) {

    enum class Direction {
        LEFT, RIGHT
    }

    private var frameNumber = 0
    private var lastSpriteFrame = 0
    private val currentMaxDuration = this.getMaxDuration()

    val xVelocity: Int?
        get() = sprites?.get(spriteIndex)?.xVelocity

    val yVelocity: Int?
        get() = sprites?.get(spriteIndex)?.yVelocity

    val spriteIdentifier: Int?
        get() = sprites?.get(spriteIndex)?.index

    // true or false
    val isFacingLeft: Boolean
        get() = direction == Direction.LEFT // true or false


    @JvmField
    var nextAnimationRequested = false

    private var spriteIndex = 0
    private val sprites = this.getSprites()

    abstract val direction: Direction
    abstract val isOneShot: Boolean
    abstract val nextAnimation: Animation?
    abstract fun getSprites(): MutableList<Sprite>?
    abstract fun getOptionalAnimation(): Animation?

    abstract fun checkBorders(
        atTop: Boolean,
        atBottom: Boolean,
        atLeft: Boolean,
        atRight: Boolean
    )

    open fun getMaxDuration(): Int {
        return 0
    }

    fun frameTick(): Animation? {
        frameNumber++
        if (nextAnimationRequested) {
            return nextAnimation
        }
        val optionalAnimation =
            if (currentMaxDuration in 1..frameNumber) getOptionalAnimation() else null

        val finalAnimation = optionalAnimation
            ?: if (frameNumber <= lastSpriteFrame + (sprites?.get(spriteIndex)?.duration
                    ?: return nextAnimation) || !updateSprite()
            ) {
                this
            } else {
                nextAnimation
            }
        return finalAnimation
    }

    private fun updateSprite(): Boolean {
        lastSpriteFrame = frameNumber
        if (sprites != null) {
            if (spriteIndex + 1 >= sprites.size) {
                val isOneShot = isOneShot
                spriteIndex = 0
                return isOneShot
            }
        }
        spriteIndex++
        return false
    }
}