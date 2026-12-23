package com.at1consult.emojibattery.widgets.shimeji

import android.content.Context
import android.os.Build
import android.view.WindowInsets
import android.view.WindowManager

class Playground {

    var bottom = 0
    var left: Int
    var right: Int
    var top: Int

    constructor(top: Int, bottom: Int, left: Int, right: Int) {
        this.top = top
        this.bottom = bottom
        this.left = left
        this.right = right
    }

    constructor(context: Context) {
        val screen = context.resources.displayMetrics
        val (statusBarHeight, navigationBarHeight) = getSystemBarInsets(context)
        bottom = calculateBottom(screen.heightPixels, statusBarHeight, navigationBarHeight, screen.density)
        right = screen.widthPixels
        top = 0
        left = 0
    }

    private fun getSystemBarInsets(context: Context): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                ?: return 0 to 0
            val windowInsets = windowManager.currentWindowMetrics.windowInsets
            val statusBarInsets = windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars())
            return statusBarInsets.top to 0
        } else {
            return 0 to 0
        }
    }

    private fun calculateBottom(
        screenHeight: Int,
        statusBarHeight: Int,
        navigationBarHeight: Int,
        density: Float
    ): Int {
        val minBottomMargin = (MIN_BOTTOM_MARGIN_DP * density + 0.5f).toInt()
        val effectiveBottomInset = maxOf(navigationBarHeight, minBottomMargin)
        return (screenHeight - statusBarHeight - effectiveBottomInset).coerceAtLeast(0)
    }

    companion object {
        private const val MIN_BOTTOM_MARGIN_DP = 24
    }
}