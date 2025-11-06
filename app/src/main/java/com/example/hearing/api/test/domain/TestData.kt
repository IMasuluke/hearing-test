package com.example.hearing.api.test.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Rounds(
    val difficulty: Int,
    @SerialName("triplet_played") val tripletPlayed: String,
    @SerialName("triplet_answered") val tripletAnswered: String
)

@Serializable
data class TestData(
    val score: Int,
    val rounds: List<Rounds>
)