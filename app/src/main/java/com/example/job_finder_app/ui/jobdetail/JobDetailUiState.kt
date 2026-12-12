package com.example.job_finder_app.ui.jobdetail

import com.example.job_finder_app.data.remote.model.JobDetailResponse

sealed interface JobDetailUiState {
    data object Loading : JobDetailUiState
    data class Content(val detail: JobDetailResponse) : JobDetailUiState
    data object NotLoggedIn : JobDetailUiState
    data class Error(val message: String) : JobDetailUiState
}