package com.example.hearing.navigation

import com.example.hearing.navigation.domain.AppNavigator
import com.example.hearing.navigation.domain.NavCommand
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow


class AppNavigatorImpl: AppNavigator {
    private val _events = MutableSharedFlow<NavCommand>(extraBufferCapacity = 64)
    override val events: SharedFlow<NavCommand> = _events

    override suspend fun navigate(route: String) {
        _events.emit(NavCommand.Navigate(route))
    }

    override suspend fun goBack() {
        _events.emit(NavCommand.Back)
    }
}

