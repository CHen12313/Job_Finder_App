package com.example.job_finder_app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.job_finder_app.JobFinderApplication
import com.example.job_finder_app.data.remote.NotLoggedInException
import com.example.job_finder_app.data.repository.SearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChipField { REGION, QUERY, WHERE, BLACKLIST, WHITELIST }

class SearchSettingsViewModel(private val repository: SearchRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchSettingsUiState())
    val uiState: StateFlow<SearchSettingsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repository.getSearchSettings().onSuccess { response ->
                _uiState.update{
                    it.copy(regions = response.searchParameters?.region ?:emptyList(),
                        queries = response.searchParameters?.query ?: emptyList(),
                        wheres = response.searchParameters?.where ?: emptyList(),
                        blacklistCompanies = response.filterRules?.blacklistCompanies ?: emptyList(),
                        whitelistCompanies = response.filterRules?.whitelistCompanies ?: emptyList(),
                        filterMode = FilterMode.fromApi(response.filterRules?.filterMode),
                        subscriptionType = response.subscriptionType,
                        isLoading = false
                    )
                }
            }.onFailure {
                e ->
                if (e is NotLoggedInException){
                    _uiState.update { it.copy(notLoggedIn = true, isLoading = false) }
                } else {
                    _uiState.update { it.copy(error = e.message ?: "Could not load search settings", isLoading = false) }
                }
            }
        }
    }

    fun addChip(field: ChipField, value: String) {
        val value = value.trim()
        if (value.isBlank()) return

        fun withChip(list: List<String>): List<String> = if (list.any { it.equals(value,
                                                            ignoreCase = true) }) list else list + value

        _uiState.update {
            when(field) {
                ChipField.REGION -> it.copy(regions = withChip(it.regions), savedMessage = null)
                ChipField.QUERY -> it.copy(queries = withChip(it.queries), savedMessage = null)
                ChipField.WHERE -> it.copy(wheres = withChip(it.wheres), savedMessage = null)
                ChipField.BLACKLIST -> it.copy(blacklistCompanies = withChip(it.blacklistCompanies), savedMessage = null)
                ChipField.WHITELIST -> it.copy(whitelistCompanies = withChip(it.whitelistCompanies), savedMessage = null)
            }
        }
    }

    fun removeChip(field: ChipField, value: String) {
        fun withoutChip(list: List<String>): List<String> = list - value

        _uiState.update {
            when(field) {
                ChipField.REGION -> it.copy(regions = withoutChip(it.regions), savedMessage = null)
                ChipField.QUERY -> it.copy(queries = withoutChip(it.queries), savedMessage = null)
                ChipField.WHERE -> it.copy(wheres = withoutChip(it.wheres), savedMessage = null)
                ChipField.BLACKLIST -> it.copy(blacklistCompanies = withoutChip(it.blacklistCompanies), savedMessage = null)
                ChipField.WHITELIST -> it.copy(whitelistCompanies = withoutChip(it.whitelistCompanies), savedMessage = null)
            }
        }
    }

    fun onFilterModeChange(mode: FilterMode) {
        _uiState.update {
            it.copy(filterMode = mode, savedMessage = null)
        }
    }

    fun save() {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true, error = null, savedMessage = null) }

        viewModelScope.launch {
            repository.saveSearchSettings(
                region = state.regions,
                query = state.queries,
                where = state.wheres,
                extraParameters = null,
                filterMode = state.filterMode.apiValue,
                blacklistCompanies = state.blacklistCompanies,
                whitelistCompanies = state.whitelistCompanies
            ).onSuccess {
                _uiState.update { it.copy(isSaving = false, savedMessage = "Settings saved") }
            }.onFailure { e ->
                if (e is NotLoggedInException) {
                    _uiState.update { it.copy(notLoggedIn = true, isSaving = false) }
                } else {
                    _uiState.update { it.copy(error = e.message ?: "Could not save settings", isSaving = false) }
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as JobFinderApplication
                SearchSettingsViewModel(app.container.searchRepository)
            }
        }
    }
}
