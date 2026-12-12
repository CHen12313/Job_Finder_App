package com.example.job_finder_app.ui.search

enum class FilterMode(val apiValue: String) {
    OFF("off"),
    BLACKLIST("blacklist"),
    WHITELIST("whitelist");

    companion object {
        fun fromApi(value: String?): FilterMode = entries.firstOrNull { it.apiValue == value } ?: OFF
    }
}

data class SearchSettingsUiState(
    //chip lists, each one is what the user has added so far.
    val regions: List<String> = emptyList(),
    val queries: List<String> = emptyList(),
    val wheres: List<String> = emptyList(),

    //company filter.
    val filterMode: FilterMode = FilterMode.OFF,
    val blacklistCompanies: List<String> = emptyList(),
    val whitelistCompanies: List<String> = emptyList(),

    //"free" or a paid tier. Free users can only pick some regions (server-side check).
    val subscriptionType: String = "free",

    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedMessage: String? = null,
    val error: String? = null,
    val notLoggedIn: Boolean = false
) {
    val canSave: Boolean
        get() = regions.isNotEmpty() && queries.isNotEmpty() && !isSaving
}
