package com.at1consult.emojibattery.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import com.at1consult.emojibattery.ui.main.MainScreen

@Composable
fun AppNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = Destination.serializer()),
    ) {
        NavBackStack<Destination>(Destination.Main)
    }
    val navigator: Navigator = remember(backStack) { NavigatorImpl(backStack) }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { navigator.pop() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Destination.Main> { MainScreen() }
        },
    )
}
