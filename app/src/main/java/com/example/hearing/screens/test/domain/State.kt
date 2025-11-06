package com.example.hearing.screens.test.domain

data class TestState(
    val questionTimer: Int = 3,
    val tripletsPlayed: List<Int> = listOf(),
    val tripletsAnswered: List<String> = listOf(),
    val roundDifficulty: List<Int> = listOf(),
    val currentDifficulty: Int = 5,
    val score: Int = 0,
    val questionsAnswered: Int = 0,
    val screenStatus: ScreenStatus = ScreenStatus.COUNTING_DOWN,
    val maxQuestions: Int = 10,
    val lastAnswerCorrect: Boolean? = null,
    val uploadSucceeded: Boolean? = null // null = no upload attempted / cleared, true = success, false = failure
)

enum class ScreenStatus {
    COUNTING_DOWN,
    SHOULD_PLAY_TRIPLETS,
    PLAYING_TRIPLETS,
    AWAITING_ANSWER,
    UPLOADING_SCORE,
}