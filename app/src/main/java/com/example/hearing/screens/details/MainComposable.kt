package com.example.hearing.screens.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hearing.api.test.domain.TestData

@Composable
fun DetailScreen(viewModel: DetailViewModel) {
    val items by viewModel.tests.collectAsState()
    var selectedTest: TestData? by remember { mutableStateOf(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (items.isEmpty()) {
            Text("No previous tests found.", style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { viewModel.loadTests() }) {
                Text("Refresh")
            }
            return@Column
        }

        LazyColumn {
            items(items) { test ->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { selectedTest = test }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Score: ${test.score}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
    
    selectedTest?.let { test ->
        AlertDialog(
            onDismissRequest = { selectedTest = null },
            confirmButton = {
                TextButton(onClick = { selectedTest = null }) {
                    Text("Close")
                }
            },
            title = { Text(text = "Test details - Score: ${test.score}") },
            text = {
                Column(modifier = Modifier.padding(4.dp)) {
                    test.rounds.forEachIndexed { index, round ->
                        Text(text = "Round ${index + 1} - Difficulty: ${round.difficulty}")
                        Text(text = "Played: ${round.tripletPlayed}  Answered: ${round.tripletAnswered}")
                        Text(text = "---", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        )
    }
}
