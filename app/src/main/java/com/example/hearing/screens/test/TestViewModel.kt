package com.example.hearing.screens.test

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hearing.api.test.TestAPIImpl
import com.example.hearing.api.test.domain.Rounds
import com.example.hearing.api.test.domain.TestAPI
import com.example.hearing.api.test.domain.TestData
import com.example.hearing.data.PassedTestsRepository
import com.example.hearing.data.PassedTestsRepositoryImpl
import com.example.hearing.ext.intToDigitIntArray
import com.example.hearing.navigation.domain.AppNavigator
import com.example.hearing.screens.test.domain.Events
import com.example.hearing.screens.test.domain.PlayAudioUseCaseImpl
import com.example.hearing.screens.test.domain.ScreenStatus
import com.example.hearing.screens.test.domain.TestState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.random.Random

class TestViewModel(
    private val testAPI: TestAPI,
    private val passedTestsRepository: PassedTestsRepository,
    private val appNavigator: AppNavigator
) : ViewModel(), KoinComponent {
    private val context: Context by inject()

    private val _state = MutableStateFlow(TestState())
    val state: StateFlow<TestState> = _state
    private var countdownJob: Job? = null

    init {
        setup()
    }

    private fun setup() {
        val firstDigits = generateRandomThreeDigit()
        _state.update {
            it.copy(
                questionTimer = 3,
                screenStatus = ScreenStatus.COUNTING_DOWN,
                tripletsPlayed = listOf(firstDigits),
                roundDifficulty = listOf(state.value.currentDifficulty)
            )
        }
    }

    fun startCountdown() {
        _state.update {
            it.copy(
                questionTimer = if (it.questionsAnswered == 0) 3 else 2,
                screenStatus = ScreenStatus.COUNTING_DOWN
            )
        }

        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (_state.value.questionTimer > 0) {
                delay(1000L)
                _state.update { it.copy(questionTimer = (it.questionTimer - 1).coerceAtLeast(0)) }
            }

            _state.update { it.copy(screenStatus = ScreenStatus.SHOULD_PLAY_TRIPLETS) }
        }
    }

    fun answerQuestion(answer: String) {
        val lastPlayed = _state.value.tripletsPlayed.lastOrNull()
        val parsed = answer.toIntOrNull()
        val correct = parsed != null && lastPlayed != null && parsed == lastPlayed
        val currentDifficulty = _state.value.currentDifficulty

        val nextDifficulty = getUpdatedDifficulty(correct, currentDifficulty)

        _state.update {
            it.copy(
                score = it.score + if (correct) 1 else 0,
                currentDifficulty = nextDifficulty,
                roundDifficulty = it.roundDifficulty.toMutableList().apply { add(nextDifficulty) },
                questionsAnswered = it.questionsAnswered + 1,
                tripletsAnswered = it.tripletsAnswered.toMutableList().apply { add(answer) },
                lastAnswerCorrect = if (correct) true else false
            )
        }

        if(_state.value.questionsAnswered >= _state.value.maxQuestions) {
            _state.update {
                it.copy(
                    screenStatus = ScreenStatus.UPLOADING_SCORE
                )
            }
            uploadResults()
        } else {
            nextQuestion()
        }
    }

    fun clearUploadResult() {
        _state.update { it.copy(uploadSucceeded = null) }
    }

    private fun uploadResults() {
        viewModelScope.launch {
            val testData = getTestDataFromState()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    testAPI.uploadTestData(
                       testData = testData
                    )
                }.onFailure { t ->
                    Result.failure<Unit>(t)
                }.getOrNull()
            }

            result?.fold(onSuccess = {
                passedTestsRepository.savePassedTest(testData)
                _state.update { it.copy(uploadSucceeded = true) }
            }, onFailure = { err ->
                Log.w("TestViewModel", "Upload failed: ${err.message}")
                _state.update { it.copy(uploadSucceeded = false) }
            })
        }
    }

    private fun getUpdatedDifficulty(correct: Boolean, currentDifficulty: Int): Int {
        return when {
            correct && currentDifficulty < 10 -> currentDifficulty + 1
            !correct && currentDifficulty > 1 -> currentDifficulty - 1
            else -> currentDifficulty
        }
    }

    private fun nextQuestion() {
        val newTriplet = generateRandomThreeDigit()
        _state.update {
            it.copy(
                tripletsPlayed = it.tripletsPlayed.toMutableList().apply { add(newTriplet) }
            )
        }

        startCountdown()
    }

    private fun reset() {
        _state.update { TestState() }
    }

    private fun exitTest() {
        viewModelScope.launch {
            appNavigator.goBack()
        }
    }

    fun onEvent(event: Events) {
        when(event) {
            is Events.PlaySound -> {
                _state.update {
                    it.copy(
                        screenStatus = ScreenStatus.PLAYING_TRIPLETS
                    )
                }
                viewModelScope.launch {
                    withContext(Dispatchers.Default) {
                        PlayAudioUseCaseImpl(context).invoke(
                            _state.value.currentDifficulty.toString(),
                            _state.value.tripletsPlayed.last()
                        ).onSuccess {
                            _state.update {
                                it.copy(
                                    screenStatus = ScreenStatus.AWAITING_ANSWER
                                )
                            }
                        }.onFailure {
                            Log.d("TestViewModel", "Error playing audio: ${it.message}")
                        }
                    }
                }
            }

            is Events.Answer -> answerQuestion(event.answer)

            is Events.FinishTest -> {
                clearUploadResult()
                reset()
                exitTest()
            }
        }
    }

    private fun generateRandomThreeDigit(): Int {
        val lastTriplet = _state.value.tripletsPlayed.lastOrNull()
        val digits = IntArray(3)
        val intArrOfLastTriplet = lastTriplet?.intToDigitIntArray()?.getOrNull()

        for (i in 0..2) {
            var proposedDigit: Int = -1
            do {
                proposedDigit = Random.nextInt(1, 10)
            } while (digits.contains(proposedDigit) || intArrOfLastTriplet?.get(i) == proposedDigit)
            digits[i] = proposedDigit
        }
        return digits[0] * 100 + digits[1] * 10 + digits[2]
    }

    private fun getTestDataFromState(): TestData {
        val questions = state.value.tripletsAnswered

        val rounds = questions.indices.map { index ->
            Rounds(
                difficulty = state.value.roundDifficulty[index],
                tripletPlayed = state.value.tripletsPlayed[index].toString(),
                tripletAnswered = questions.getOrNull(index) ?: ""
            )
        }

        return TestData(score = state.value.score, rounds = rounds)
    }
}