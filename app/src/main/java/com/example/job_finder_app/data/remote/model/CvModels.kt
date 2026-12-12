package com.example.job_finder_app.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UploadCvResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null,
    @SerialName("cv_text") val cvText: String? = null
)