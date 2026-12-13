package com.example.job_finder_app.ui.login

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
    // Turnstile verification (written with AI): the solved token, and a counter bumped to reload the widget.
    val turnstileToken: String? = null,
    val turnstileResetKey: Int = 0
) {
    val canSubmit: Boolean
        get() = username.isNotBlank() && password.isNotBlank() && turnstileToken != null && !isLoading
}
