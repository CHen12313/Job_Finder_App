package com.example.job_finder_app.ui.profile

import com.example.job_finder_app.data.remote.model.User


interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Content(
        val user: User
    ) : ProfileUiState
    data object NotLoggedIn : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}