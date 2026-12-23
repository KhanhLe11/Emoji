package com.at1consult.emojibattery.widgets.shimeji.shimejiview

import android.graphics.Bitmap
import com.at1consult.emojibattery.data.local.model.shimeji.Sprites
import com.at1consult.emojibattery.widgets.shimeji.Playground
import com.at1consult.emojibattery.widgets.shimeji.animation.Animation
import com.at1consult.emojibattery.widgets.shimeji.animation.Dragging
import com.at1consult.emojibattery.widgets.shimeji.animation.Falling
import com.at1consult.emojibattery.widgets.shimeji.animation.Flinging

class Shimeji(var shimejiId: Int, var flinging: Boolean) {
    var isFacingLeft = false
    var name: String? = null
    private var animation: Animation? = null
    private var dx = 0
    private var dy = 0
    private var flingVelocityX = 0
    private var flingVelocityY = 0
    private var frames: Sprites? = null
    internal var height = 0
    private var isBeingDragged = false
    var isBeingFlung = false
        private set
    private var margins: Playground? = null
    private var speedMultiplier = 0.0

    internal var width = 0
    private var xOffset = 0
    var x: Int
        get() = try {
            dx
        } catch (_: NullPointerException) {
            500.also { dx = it }
        }
        private set(x) {
            val currentMargins = margins
            dx = when {
                currentMargins == null -> {
                    x
                }
                x < currentMargins.left -> {
                    currentMargins.left
                }
                x > currentMargins.right - width -> {
                    currentMargins.right - width
                }
                else -> {
                    x
                }
            }
        }

    var y: Int
        get() = try {
            dy
        } catch (_: NullPointerException) {
            500.also { dy = it }
        }
        private set(y) {
            val currentMargins = margins
            dy = when {
                currentMargins == null -> {
                    y
                }
                y > currentMargins.bottom - height -> {
                    currentMargins.bottom - height
                }
                y < currentMargins.top -> {
                    currentMargins.top
                }
                else -> {
                    y
                }
            }
        }

    val frameBitmap: Bitmap?
        get() {
            val currentFrames = frames ?: return null
            val currentAnimation = animation ?: return null
            return currentFrames[currentAnimation.spriteIdentifier]
        }

    fun initialize(
        animationFrames: Sprites,
        speedMultiplier: Double,
        space: Playground
    ) {
        loadBitmaps(animationFrames)
        setPlayground(
            Playground(
                space.top - xOffset,
                space.bottom,
                space.left - xOffset,
                space.right + xOffset
            )
        )
        setSpeedMultiplier(speedMultiplier)

        animation = Falling(null, shimejiId, flinging = flinging)

        val currentMargins = margins ?: return
        x = currentMargins.left + (currentMargins.right - currentMargins.left - width) / 2
        y = currentMargins.top + (currentMargins.bottom - currentMargins.top - height) / 2
    }

    fun setSpeedMultiplier(speedMultiplier: Double) {
        this.speedMultiplier = if (speedMultiplier <= MIN_SPEED_MULTIPLIER_INPUT) {
            DEFAULT_SPEED_MULTIPLIER
        } else {
            SPEED_MULTIPLIER_OFFSET + speedMultiplier
        }
    }

    fun resetEnvironmentVariables(space: Playground) {
        setPlayground(
            Playground(
                space.top,
                space.bottom,
                space.left - xOffset,
                space.right + xOffset
            )
        )
        animation = Falling(null, shimejiId, flinging = flinging)
    }

    private fun setPlayground(playground: Playground) {
        margins = playground
    }

    fun updateAnimation() {
        try {
            checkConditions()
            val currentAnimation = animation ?: return
            applyVelocityX(((currentAnimation.xVelocity?.toDouble() ?: return) * speedMultiplier).toInt())
            applyVelocityY(((currentAnimation.yVelocity?.toDouble() ?: return) * speedMultiplier).toInt())
            isFacingLeft = currentAnimation.isFacingLeft
            animation = currentAnimation.frameTick() ?: return
        } catch (_: Exception) {}
    }

    fun kill() {
        animation = null
        frames = null
        margins = null
    }

    private fun checkConditions() {
        var currentAnimation = animation ?: return
        val currentMargins = margins ?: return
        if (isBeingDragged) {
            if (currentAnimation !is Dragging) {
                currentAnimation = Dragging(shimejiId, flinging = flinging)
                animation = currentAnimation
            }
        } else if (isBeingFlung) {
            if (currentAnimation !is Flinging) {
                currentAnimation = Flinging(flingVelocityX, shimejiId, flinging = flinging)
                animation = currentAnimation
            }
        } else if (currentAnimation is Dragging) {
            currentAnimation = currentAnimation.drop()
            animation = currentAnimation
        } else if (currentAnimation is Flinging) {
            currentAnimation = currentAnimation.drop()
            animation = currentAnimation
        }
        var z = false
        val z2 = dy <= currentMargins.top
        val z3 = dy + height >= currentMargins.bottom
        val z4 = dx <= currentMargins.left
        if (dx + width >= currentMargins.right) {
            z = true
        }
        currentAnimation.checkBorders(z2, z3, z4, z)
    }

    fun drag(x: Int, y: Int) {
        this.x = x
        this.y = y
        endFlinging()
        isBeingDragged = true
    }

    fun setFlingSpeed(velocityX: Int, velocityY: Int) {
        flingVelocityX = velocityX
        flingVelocityY = velocityY
        isBeingFlung = true
    }

    fun fling(x: Int, y: Int) {
        this.x = x
        this.y = y
        isBeingDragged = false
    }

    fun endDragging() {
        isBeingDragged = false
    }

    fun endFlinging() {
        isBeingFlung = false
    }

    private fun loadBitmaps(bitmaps: Sprites) {
        frames = bitmaps
        val currentFrames = frames ?: return
        height = currentFrames.height
        width = currentFrames.width
        xOffset = currentFrames.xOffset
    }

    private fun applyVelocityX(increment: Int) {
        x = dx + increment
    }

    private fun applyVelocityY(increment: Int) {
        y = dy + increment
    }

    companion object {
        private const val MIN_SPEED_MULTIPLIER_INPUT = 0.1
        private const val DEFAULT_SPEED_MULTIPLIER = 1.0
        private const val SPEED_MULTIPLIER_OFFSET = 0.9
    }
}