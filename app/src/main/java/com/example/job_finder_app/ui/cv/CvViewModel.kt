package com.example.job_finder_app.ui.cv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.job_finder_app.JobFinderApplication
import com.example.job_finder_app.data.remote.NotLoggedInException
import com.example.job_finder_app.data.repository.CvRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CvViewModel(private val repository: CvRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CvUiState())
    val uiState: StateFlow<CvUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    /** Fetch the stored CV. */
    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            repository.getCvText()
                .onSuccess { text ->
                    _uiState.update { it.copy(cvText = text, isLoading = false) }
                }
                .onFailure { e ->
                    if (e is NotLoggedInException) {
                        _uiState.update { it.copy(notLoggedIn = true, isLoading = false) }
                    } else {
                        _uiState.update { it.copy(error = e.message ?: "Could not load CV", isLoading = false) }
                    }
                }
        }
    }

    /** Open the editor, pre-filled with the current CV. */
    fun startEditing() {
        _uiState.update { it.copy(isEditing = true, draftText = it.cvText ?: "", error = null) }
    }

    /** Called on every keystroke in the edit box. */
    fun onDraftChange(value: String) {
        _uiState.update { it.copy(draftText = value, error = null) }
    }

    /** Close the editor and throw the draft away. */
    fun cancelEditing() {
        _uiState.update { it.copy(isEditing = false, draftText = "", error = null) }
    }

    /** Save the edited text. On failure the editor stays open so the draft isn't lost. */
    fun saveEdit() {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            repository.saveCvText(state.draftText)
                .onSuccess { saved ->
                    _uiState.update { it.copy(cvText = saved, isEditing = false, draftText = "", isSaving = false) }
                }
                .onFailure { e ->
                    if (e is NotLoggedInException) {
                        _uiState.update { it.copy(notLoggedIn = true, isSaving = false) }
                    } else {
                        _uiState.update { it.copy(error = e.message ?: "Could not save CV", isSaving = false) }
                    }
                }
        }
    }

    /**
     * Upload a picked file. The screen passes its bytes, its name (must end in .pdf or .txt,
     * the server checks the extension) and its MIME type.
     */
    fun uploadFile(bytes: ByteArray, fileName: String, mimeType: String) {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            repository.uploadCvFile(bytes, fileName, mimeType)
                .onSuccess { text ->
                    _uiState.update { it.copy(cvText = text, isEditing = false, draftText = "", isSaving = false) }
                }
                .onFailure { e ->
                    if (e is NotLoggedInException) {
                        _uiState.update { it.copy(notLoggedIn = true, isSaving = false) }
                    } else {
                        _uiState.update { it.copy(error = e.message ?: "Could not upload CV", isSaving = false) }
                    }
                }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as JobFinderApplication
                CvViewModel(app.container.cvRepository)
            }
        }
    }
}
