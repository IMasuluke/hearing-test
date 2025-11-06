package com.example.hearing.screens.test.domain

sealed interface Events {
    data object PlaySound : Events
    data class Answer(val answer: String) : Events
    data object FinishTest : Events
}