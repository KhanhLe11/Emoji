package com.at1consult.emojibattery.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Screens inside MainActivity. Add one entry here and one in [AppNavDisplay] per new screen. */
@Serializable
sealed interface Destination : NavKey {

    @Serializable
    data object Main : Destination
}
