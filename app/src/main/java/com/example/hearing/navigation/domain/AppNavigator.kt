package com.example.hearing.navigation.domain

import kotlinx.coroutines.flow.SharedFlow

interface AppNavigator {
    suspend fun navigate(route: String)
    suspend fun goBack()
    val events: SharedFlow<NavCommand>
}