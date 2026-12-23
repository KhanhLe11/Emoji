package com.at1consult.emojibattery.data.local.model.shimeji

enum class SpriteUtil(var values: IntArray) {
    WALK(intArrayOf(0, 1, 0, 2)), //walk left + right
    FALLING(intArrayOf(3)),
    DRAGGING(intArrayOf(4, 5, 6, 7, 8, 9)),
    CLIMB_WALL(intArrayOf(11, 12, 13)),
    JUMP(intArrayOf(21)),
    CLIMB_CEILING(intArrayOf(22, 23, 24)),
    BOUNCE(intArrayOf(17, 18)),
    WINK(intArrayOf(14, 15, 16)),
    SIT(intArrayOf(10)),
    SIT_DANGLE_LEGS(intArrayOf(29, 30, 31, 32)),
    SIT_LOOK_UP(intArrayOf(25)),
    SPRAWL(intArrayOf(20)),
    CREEP(intArrayOf(19, 20)),
    TRIP(intArrayOf(17, 18, 19)),
    CHILL(intArrayOf(26, 27, 28))
    ;

    companion object {
        fun usedSprites(): HashSet<Int> {
            val animations: HashSet<Int> = HashSet(46)
            for (anim in arrayOf(
                WALK,
                DRAGGING,
                JUMP,
                FALLING,
                CLIMB_WALL,
                CLIMB_CEILING,
                BOUNCE,
                WINK,
                SIT,
                SIT_LOOK_UP,
                SIT_DANGLE_LEGS,
                SPRAWL,
                CREEP,
                TRIP,
                CHILL
            )) {
                for (valueOf in anim.values) {
                    animations.add(Integer.valueOf(valueOf))
                }
            }
            return animations
        }
    }
}