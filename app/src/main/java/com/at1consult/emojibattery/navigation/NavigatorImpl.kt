package com.at1consult.emojibattery.navigation

import androidx.navigation3.runtime.NavBackStack

class NavigatorImpl(private val backStack: NavBackStack<Destination>) : Navigator {

    override fun push(destination: Destination) {
        // A double tap must not open the same screen twice.
        if (backStack.lastOrNull() != destination) backStack.add(destination)
    }

    override fun replace(destination: Destination) {
        backStack[backStack.lastIndex] = destination
    }

    override fun replaceAll(destination: Destination) {
        // Never empty in between: NavDisplay needs at least one entry.
        backStack.add(destination)
        while (backStack.size > 1) backStack.removeAt(0)
    }

    override fun pop(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }
}
