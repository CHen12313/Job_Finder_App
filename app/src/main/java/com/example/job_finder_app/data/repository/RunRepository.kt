package com.example.job_finder_app.data.repository

import com.example.job_finder_app.BuildConfig
import com.example.job_finder_app.data.remote.NetworkModule
import com.example.job_finder_app.data.remote.model.ApiError
import com.example.job_finder_app.data.remote.model.StreamFrame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class RunRepository(client: OkHttpClient) {

    // Same client (cookies + CSRF), but never time out while waiting for the next frame.
    // A run takes minutes, and OkHttp's default 10s read timeout would cut it off.
    private val streamClient = client.newBuilder()
        .readTimeout(0, TimeUnit.SECONDS)
        .build()

    fun generateReport(): Flow<StreamFrame> = flow {
        val request = Request.Builder()
            .url(BuildConfig.BASE_URL + "api/generate_report")
            .post("{}".toRequestBody("application/json".toMediaType()))
            .build()

        streamClient.newCall(request).execute().use { response ->

            // Refused before the stream starts (409 already running, 429 out of quota, ...)
            if (!response.isSuccessful) {
                val text = response.body?.string().orEmpty()
                val msg = runCatching { NetworkModule.json.decodeFromString<ApiError>(text).text }
                    .getOrNull() ?: "HTTP ${response.code}"
                emit(StreamFrame(type = "error", message = msg))
                return@flow
            }

            // Read the stream - line by line
            val source = response.body!!.source()
            val data = StringBuilder()
            while (true) {
                val line = source.readUtf8Line() ?: break      // stream closed
                when {
                    line.startsWith("data:") ->                // keep the JSON part
                        data.append(line.removePrefix("data:").trim())

                    line.isEmpty() && data.isNotEmpty() -> {   // blank line = frame finished
                        val frame = NetworkModule.json.decodeFromString<StreamFrame>(data.toString())
                        data.clear()
                        emit(frame)                            // hand it to whoever is listening
                        if (frame.type == "done" || frame.type == "error") return@flow
                    }
                    // "event:" lines are skipped; `type` inside the JSON says the same thing
                }
            }
        }
    }.flowOn(Dispatchers.IO)   // network work off the UI thread
}