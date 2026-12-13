package com.example.job_finder_app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.job_finder_app.JobFinderApplication
import com.example.job_finder_app.data.model.Report
import com.example.job_finder_app.data.remote.NotLoggedInException
import com.example.job_finder_app.data.remote.model.StreamFrame
import com.example.job_finder_app.data.repository.HomeRepository
import com.example.job_finder_app.data.repository.ReportRepository
import com.example.job_finder_app.data.repository.RunRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class HomeViewModel(
    private val repository: HomeRepository,
    private val reportRepository: ReportRepository,
    private val runRepository: RunRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private val _runState = MutableStateFlow<RunState>(RunState.Idle)
    val runState: StateFlow<RunState> = _runState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _uiState.value = HomeUiState.Loading

        viewModelScope.launch {
            val matches = repository.getTopMatches()
            val skills = repository.getSkills()
            val reports = repository.listAllReports()
            val setupStatus = repository.getSetupStatus()

            val error = matches.exceptionOrNull()
                ?: skills.exceptionOrNull()
                ?: reports.exceptionOrNull()
                ?: setupStatus.exceptionOrNull()

            _uiState.value = when (error) {
                null -> HomeUiState.Content(
                    matches.getOrThrow(),
                    skills.getOrThrow(),
                    reports.getOrThrow(),
                    setupStatus = setupStatus.getOrThrow()
                )

                is NotLoggedInException -> HomeUiState.NotLoggedIn
                else -> HomeUiState.Error(error.message ?: "Something went wrong")
            }
        }
    }

    //Written with AI
    fun refreshSetupStatus() {
        if (_uiState.value !is HomeUiState.Content) return

        viewModelScope.launch {
            repository.getSetupStatus().onSuccess { status ->
                _uiState.update { current ->
                    if (current is HomeUiState.Content) current.copy(setupStatus = status) else current
                }
            }
        }
    }

    fun download(report: Report, dir: File, onReady: (File) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            reportRepository.downloadReport(report.runId, report.fileName, dir)
                .onSuccess { file -> onReady(file) }
                .onFailure { e -> onError(e.message ?: "Download failed") }
        }
    }


    fun runSearch() {
        if (_runState.value is RunState.Running) return          // ignore double taps
        _runState.value = RunState.Running()

        viewModelScope.launch {
            runCatching {
                runRepository.generateReport().collect { frame -> handleFrame(frame) }
            }.onFailure { e ->
                _runState.value = RunState.Failed(e.message ?: "Connection lost")
            }
        }
    }

    private fun handleFrame(frame: StreamFrame) {
        val current = _runState.value as? RunState.Running ?: RunState.Running()

        _runState.value = when (frame.type) {
            "progress" -> current.copy(
                completed = frame.completed ?: current.completed,
                total = frame.total ?: current.total,
            )
            "info", "warning" -> current.copy(
                feed = (current.feed + (frame.message ?: "")).takeLast(5)   // keep the last 5 lines
            )
            "error" -> RunState.Failed(frame.message ?: "Report generation failed")
            "done" -> {
                refresh()     // reload Home so the new report and matches appear
                RunState.Done(reportId = frame.id, note = frame.exitReason ?: frame.message)
            }
            else -> current
        }
    }

    fun resetRun() {
        _runState.value = RunState.Idle
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as JobFinderApplication
                HomeViewModel(app.container.homeRepository, app.container.reportRepository, app.container.runRepository)
            }
        }
    }
}
