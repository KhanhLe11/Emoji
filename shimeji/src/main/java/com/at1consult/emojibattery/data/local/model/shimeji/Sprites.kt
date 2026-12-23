package com.at1consult.emojibattery.data.local.model.shimeji

import android.graphics.Bitmap

private const val SHIMEJI_ITEM_SIZE = 500

class Sprites @Throws(IllegalArgumentException::class)
constructor(bitmaps: HashMap<Int, Bitmap>) : HashMap<Int,Bitmap?>() {

    init {
        if (bitmaps == null || bitmaps.isEmpty()) {
            throw IllegalArgumentException()
        }
        putAll(bitmaps)
    }

    fun recycle() {
        for (key in keys) {
            get(key)?.recycle()
            put(key, null)
        }
    }

    val width: Int
        get() {
            return try {
                if (isNotEmpty()) {
                    (get(0) as Bitmap).width
                } else {
                    SHIMEJI_ITEM_SIZE
                }
            } catch (_: NullPointerException) {
                SHIMEJI_ITEM_SIZE
            }

        }

    val height: Int
        get() {
            return try {
                if (isNotEmpty()) {
                    (get(0) as Bitmap).height
                } else {
                    SHIMEJI_ITEM_SIZE
                }

            } catch (_: NullPointerException) {
                SHIMEJI_ITEM_SIZE
            }

        }

    val xOffset: Int
        get() = width / 3
}