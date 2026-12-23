package com.at1consult.emojibattery.widgets.shimeji.shimejiview

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff.Mode
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.GestureDetector.OnGestureListener
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.Scroller
import com.at1consult.emojibattery.widgets.shimeji.Playground
import com.at1consult.emojibattery.data.local.model.shimeji.Sprites
import java.util.concurrent.atomic.AtomicLong

@SuppressLint("ViewConstructor")
class ShimejiView(
    internal val mContext: Context,
    val mascotId: Int,
    frames: Sprites,
    val flinging: Boolean
) :
    SurfaceView(mContext), SurfaceHolder.Callback {

    var isHidden = false

    // Set once in destroy(); stops the draw loop from being re-posted after permanent cleanup.
    private var destroyed = false

    private var eventNotifier: MascotEventNotifier? = null

    interface MascotEventNotifier {
        fun hideMascot()
        fun showMascot()
    }

    fun setMascotEventsListener(mascotEventNotifier: MascotEventNotifier) {
        this.eventNotifier = mascotEventNotifier
    }

    private var animationStarted = false

    private val startAnimationRunner = Runnable {
        if (!destroyed) {
            animationStarted = true
        }
    }

    private var flipHorizontalMatrix: Matrix? = null
    private var gestureDetector: GestureDetector? = null
    private var gestureListener: OnGestureListener? = null

    private var animationHandler: Handler? = null
    var frameHeight: Int?
    val id = NEXT_ID.getAndIncrement()
    var isVisible = true
    private var shimeji: Shimeji? = null

    private var lastDrawnBitmap: Bitmap? = null
    private var lastDrawnFacingLeft: Boolean? = null

    private var surfaceReady = false

    private var paint: Paint? = null
    private var playground: Playground? = null
    private var scroller: Scroller? = null
    val speedMultiplier: Double

    var frameWidth: Int

    init {
        this.paint = Paint().also { it.isAntiAlias = true }
        this.flipHorizontalMatrix = Matrix()
        this.animationHandler = Handler(Looper.myLooper() ?: Looper.getMainLooper())
        setBackgroundColor(0)
        setZOrderOnTop(true)
        this.speedMultiplier = 2.0
        this.frameHeight = frames.height
        this.frameWidth = frames.width

        val mascot = Shimeji(mascotId, flinging)
        this.shimeji = mascot

        val currentPlayground = Playground(this.mContext)
        this.playground = currentPlayground
        mascot.initialize(frames, this.speedMultiplier, currentPlayground)
        animationHandler?.postDelayed(startAnimationRunner, INITIAL_ANIMATION_DELAY_MS)

        holder.setFormat(PixelFormat.TRANSPARENT)
        holder.addCallback(this)

        val currentGestureListener = createGestureListener()
        this.gestureListener = currentGestureListener
        this.gestureDetector = GestureDetector(this.mContext, currentGestureListener)
        this.scroller = Scroller(this.mContext)
    }

    private fun createGestureListener(): OnGestureListener {
        return object : SimpleOnGestureListener() {
            var initialX: Int = 0
            var initialY: Int = 0

            override fun onDown(e: MotionEvent): Boolean {
                val mascot = shimeji ?: return false
                cancelActiveFling()
                this.initialX = mascot.x
                this.initialY = mascot.y
                return true
            }

            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                val mascot = shimeji ?: return false
                val currentScroller = scroller ?: return false
                val currentPlayground = playground ?: return false
                mascot.setFlingSpeed(velocityX.toInt(), velocityY.toInt())
                currentScroller.fling(
                    mascot.x,
                    mascot.y, velocityX.toInt(), velocityY.toInt(),
                    currentPlayground.left - 100,
                    currentPlayground.right + 100,
                    currentPlayground.top - 100,
                    currentPlayground.bottom + 100
                )
                return true
            }

            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                val startEvent = e1 ?: return false
                drag(
                    this.initialX + (e2.rawX - startEvent.rawX).toInt(),
                    this.initialY + (e2.rawY - startEvent.rawY).toInt()
                )
                return false
            }
        }
    }

    fun pauseAnimation() {
        if (destroyed) return
        this.isVisible = false
    }

    fun resumeAnimation() {
        if (destroyed) return
        this.isVisible = true
    }

    fun updateMascotAnimation() {
        if (destroyed || !isVisible || !animationStarted) return
        shimeji?.updateAnimation()
    }

    fun destroy() {
        if (destroyed) return
        destroyed = true
        isVisible = false
        animationHandler?.removeCallbacks(startAnimationRunner)
        holder.removeCallback(this)
        shimeji?.kill()
        animationHandler = null
        shimeji = null
        playground = null
        scroller = null
        gestureDetector = null
        gestureListener = null
        flipHorizontalMatrix = null
        paint = null
        eventNotifier = null
    }


    fun endDrag() {
        this.shimeji?.endDragging()
    }

    private fun cancelActiveFling() {
        scroller?.forceFinished(true)
        shimeji?.endFlinging()
    }

    fun drag(x: Int, y: Int) {
        cancelActiveFling()
        this.shimeji?.drag(x, y)
    }

    fun notifyLayoutChange(context: Context) {
        val currentPlayground = Playground(context)
        this.playground = currentPlayground
        shimeji?.resetEnvironmentVariables(currentPlayground)
    }

    fun advanceFling() {
        try {
            val mascot = this.shimeji ?: return
            val currentScroller = this.scroller ?: return
            if (mascot.isBeingFlung) {
                if (currentScroller.computeScrollOffset()) {
                    mascot.fling(currentScroller.currX, currentScroller.currY)
                } else {
                    mascot.endFlinging()
                }
            }
        } catch (_: Exception) {
        }
    }

    override fun getX(): Float {
        return this.shimeji?.x?.toFloat() ?: super.getX()
    }

    override fun getY(): Float {
        return this.shimeji?.y?.toFloat() ?: super.getY()
    }


    override fun surfaceCreated(holder: SurfaceHolder) {
        try {
            lastDrawnBitmap = null
            lastDrawnFacingLeft = null
            surfaceReady = true
            renderFrame()
        } catch (_: Exception) {}
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        lastDrawnBitmap = null
        lastDrawnFacingLeft = null
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
    }

    fun getUniqueId(): Long {
        return id
    }

    fun renderFrame() {
        try {
            if (!this.isVisible || destroyed || !surfaceReady) return
            val mascot = this.shimeji ?: return
            val currentPaint = this.paint ?: return
            val mascotBitmap = mascot.frameBitmap ?: return
            val facingLeft = mascot.isFacingLeft
            // Case 8 dirty-check: frame bitmap & hướng không đổi -> giữ nguyên buffer cũ, bỏ lock/draw/post.
            if (mascotBitmap === lastDrawnBitmap && facingLeft == lastDrawnFacingLeft) {
                return
            }
            val canvas = holder.lockCanvas() ?: return
            try {
                canvas.drawColor(0, Mode.CLEAR)
                this.frameHeight = mascotBitmap.height
                this.frameWidth = mascotBitmap.width
                if (facingLeft) {
                    canvas.drawBitmap(mascotBitmap, 0.0f, 0.0f, currentPaint)
                } else {
                    val matrix = this.flipHorizontalMatrix ?: return
                    matrix.setScale(-1.0f, 1.0f)
                    matrix.postTranslate(this.frameWidth.toFloat(), 0.0f)
                    canvas.drawBitmap(mascotBitmap, matrix, currentPaint)
                }
                lastDrawnBitmap = mascotBitmap
                lastDrawnFacingLeft = facingLeft
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        } catch (_: Exception) {}
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        super.dispatchTouchEvent(ev)
        try {
            performClick()
            if (ev.action == MotionEvent.ACTION_UP) {
                endDrag()
            }
        } catch (_: Exception) {
            return false
        }
        return this.gestureDetector?.onTouchEvent(ev) ?: false
    }

    companion object {
        internal val NEXT_ID = AtomicLong(0)
        private const val INITIAL_ANIMATION_DELAY_MS = 1000L
    }
}