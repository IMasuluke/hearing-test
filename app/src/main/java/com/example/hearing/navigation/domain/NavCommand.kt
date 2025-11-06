package com.example.hearing.navigation.domain

sealed class NavCommand {
    data class Navigate(val route: String) : NavCommand()
    object Back : NavCommand()
}
