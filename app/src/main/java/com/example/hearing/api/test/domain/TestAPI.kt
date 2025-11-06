package com.example.hearing.api.test.domain

interface TestAPI {
    suspend fun uploadTestData(testData: TestData) : Result<Unit>
}