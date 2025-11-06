package com.example.hearing.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hearing.data.PassedTestsRepository
import com.example.hearing.api.test.domain.TestData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: PassedTestsRepository
) : ViewModel() {

    private val _tests = MutableStateFlow<List<TestData>>(emptyList())
    val tests: StateFlow<List<TestData>> = _tests.asStateFlow()

    init {
        loadTests()
    }

    fun loadTests() {
        viewModelScope.launch {
            val items = repository.getPassedTests()
            val sorted = items.sortedByDescending { it.score }
            _tests.value = sorted
        }
    }
}
