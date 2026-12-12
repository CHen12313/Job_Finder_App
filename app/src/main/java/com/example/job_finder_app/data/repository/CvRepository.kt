package com.example.job_finder_app.data.repository

import com.example.job_finder_app.data.remote.ApiException
import com.example.job_finder_app.data.remote.JobFinderApi
import com.example.job_finder_app.data.remote.bodyOrThrow
import com.example.job_finder_app.data.remote.errorText
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class CvRepository(private val api: JobFinderApi) {
    suspend fun getCvText(): Result<String?> = runCatching {
        api.authUser().bodyOrThrow().user?.cvText
    }

    suspend fun uploadCvFile(bytes: ByteArray, fileName: String, mimeType: String): Result<String> = runCatching {
        val requestBody = bytes.toRequestBody(mimeType.toMediaType())
        val part = MultipartBody.Part.createFormData("pdf_file", fileName, requestBody)

        val response = api.uploadCv(part)

        if (!response.isSuccessful) throw ApiException(response.code(), response.errorText())
        val body = response.bodyOrThrow()
        if (!body.success) throw ApiException(response.code(), body.error ?: "Could not upload CV")

        body.cvText ?: throw ApiException(response.code(), "Server returned no CV text")
    }

    suspend fun saveCvText(text: String): Result<String> = uploadCvFile(text.toByteArray(), fileName = "cv.txt", mimeType = "text/plain")

}
