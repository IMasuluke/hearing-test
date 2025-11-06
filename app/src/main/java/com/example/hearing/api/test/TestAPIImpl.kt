package com.example.hearing.api.test

import com.example.hearing.api.test.domain.Rounds
import com.example.hearing.api.test.domain.TestAPI
import com.example.hearing.api.test.domain.TestData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class TestAPIImpl: TestAPI {
    private val client = OkHttpClient()

    override suspend fun uploadTestData(
       testData: TestData
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = Json.encodeToString(testData)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = json.toRequestBody(mediaType)


            val req = Request.Builder()
                .url(TEST_API_BASE_URL)
                .post(body)
                .addHeader("Accept", "application/json")
                .build()

            client.newCall(req).execute().use { resp ->
                return@withContext if (resp.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Server returned HTTP ${resp.code}: ${resp.body?.string()}"))
                }
            }
        }
    }

    companion object {
        const val TEST_API_BASE_URL = "https://enoqczf2j2pbadx.m.pipedream.net"
    }
}