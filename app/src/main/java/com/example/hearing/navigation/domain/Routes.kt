package com.example.hearing.navigation.domain

// Routes.kt stub — Compose routes are defined in MainActivity ("start", "detail/{text}").
sealed class Routes(val route: String) {
    object Main: Routes("main_screen")
    object Test: Routes("test_screen")
    object Detail: Routes("detail_screen")
}