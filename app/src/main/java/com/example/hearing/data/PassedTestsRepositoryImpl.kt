package com.example.hearing.data

import android.content.SharedPreferences
import com.example.hearing.api.test.domain.TestData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import androidx.core.content.edit

class PassedTestsRepositoryImpl(
    private val prefs: SharedPreferences,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : PassedTestsRepository {
    override suspend fun savePassedTest(testData: TestData) = withContext(Dispatchers.IO) {
        val current = getPassedTestsInternal()
        val updated = current + testData
        val serialized = json.encodeToString(ListSerializer(TestData.serializer()), updated)
        prefs.edit { putString(KEY, serialized) }
    }

    override suspend fun getPassedTests(): List<TestData> = withContext(Dispatchers.IO) {
        getPassedTestsInternal()
    }

    override suspend fun clearPassedTests() = withContext(Dispatchers.IO) {
        prefs.edit { remove(KEY) }
    }

    private fun getPassedTestsInternal(): List<TestData> {
        val stored = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(TestData.serializer()), stored)
        }.onFailure {
            prefs.edit { remove(KEY) }
        }.getOrNull() ?: emptyList()
    }

    companion object {
        const val KEY = "passed_tests"
    }
}

