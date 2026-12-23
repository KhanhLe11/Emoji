package com.at1consult.emojibattery.navigation

/** Navigation inside MainActivity. Owned by the UI layer, never injected into a ViewModel. */
interface Navigator {
    fun push(destination: Destination)
    fun replace(destination: Destination)
    fun replaceAll(destination: Destination)

    /** Returns false when the current screen is the last one. */
    fun pop(): Boolean
}
