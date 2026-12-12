package com.example.job_finder_app.ui.cv
data class CvUiState(
    val cvText: String? = null,
    val draftText: String = "",
    val isEditing: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val notLoggedIn: Boolean = false
){
    val canSave: Boolean
        get() = draftText.isNotBlank() && draftText != cvText && !isSaving
}
