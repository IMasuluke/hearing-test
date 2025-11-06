package com.example.hearing.data

import com.example.hearing.api.test.domain.TestData

interface PassedTestsRepository {
    suspend fun savePassedTest(testData: TestData)
    suspend fun getPassedTests(): List<TestData>
    suspend fun clearPassedTests()
}

