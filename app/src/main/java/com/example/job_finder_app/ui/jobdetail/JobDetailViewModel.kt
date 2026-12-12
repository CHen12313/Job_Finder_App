package com.example.job_finder_app.ui.jobdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.job_finder_app.JobFinderApplication
import com.example.job_finder_app.data.remote.NotLoggedInException
import com.example.job_finder_app.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle


class JobDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: HomeRepository,
) : ViewModel() {

    // "jobId" must match the {jobId} in the route
    private val jobId: String = checkNotNull(savedStateHandle["jobId"])

    private val _uiState = MutableStateFlow<JobDetailUiState>(JobDetailUiState.Loading)
    val uiState: StateFlow<JobDetailUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        _uiState.value = JobDetailUiState.Loading
        viewModelScope.launch {
            val result = repository.getJobDetail(jobId)
            val error = result.exceptionOrNull()
            _uiState.value = when (error) {
                null -> JobDetailUiState.Content(result.getOrThrow())
                is NotLoggedInException -> JobDetailUiState.NotLoggedIn
                else -> JobDetailUiState.Error(error.message ?: "Couldn't load this job")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as JobFinderApplication
                JobDetailViewModel(createSavedStateHandle(), app.container.homeRepository)
            }
        }
    }
}