package com.example.hearing.screens.test

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hearing.screens.test.domain.ScreenStatus
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.hearing.screens.test.domain.Events

@Composable
fun TestScreen(viewModel: TestViewModel) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.startCountdown()
    }

    LaunchedEffect(state.screenStatus) {
        if (state.screenStatus == ScreenStatus.SHOULD_PLAY_TRIPLETS) {
            viewModel.onEvent(Events.PlaySound)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state.screenStatus) {
            ScreenStatus.COUNTING_DOWN -> {
                Text(text = state.questionTimer.toString())
            }
            ScreenStatus.PLAYING_TRIPLETS -> {
                Text(text = "♪", fontSize = 72.sp, modifier = Modifier.align(Alignment.Center))
            }
            ScreenStatus.AWAITING_ANSWER -> {
                AnswerInput(viewModel = viewModel)
            }
            ScreenStatus.UPLOADING_SCORE -> {
                CircularProgressIndicator()
            }
            else -> {
                Text(text = state.questionTimer.toString())
            }
        }
    }

    state.uploadSucceeded?.let { success ->
        if (success) {
            AlertDialog(
                onDismissRequest = { viewModel.clearUploadResult() },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearUploadResult() }) {
                        Text("OK")
                    }
                },
                title = { Text("Upload Successful") },
                text = { Text("Your score: ${state.score}") }
            )
        } else {
            AlertDialog(
                onDismissRequest = { viewModel.clearUploadResult() },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.clearUploadResult()
                    }) {
                        Text("OK")
                    }
                },
                title = { Text("Upload Failed") },
                text = { Text("There was a problem uploading your results. You can try again later.") }
            )
        }
    }
}

@Composable
private fun AnswerInput(viewModel: TestViewModel) {
    var answer by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        OutlinedTextField(
            value = answer,
            onValueChange = { new ->
                val filtered = new.filter { it.isDigit() }.take(3)
                answer = filtered
            },
            label = { Text("Your answer") },
            placeholder = { Text("Enter 3-digit number") },
            singleLine = true,
            isError = answer.isNotEmpty() && answer.length != 3,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                if (answer.length == 3) {
                    viewModel.answerQuestion(answer.trim())
                    answer = ""
                    focusManager.clearFocus()
                }
            })
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = {
            if (answer.length == 3) {
                viewModel.onEvent(Events.Answer(answer.trim()))
                answer = ""
                focusManager.clearFocus()
            }
        }, enabled = answer.length == 3) {
            Text("Submit")
        }
    }
}
