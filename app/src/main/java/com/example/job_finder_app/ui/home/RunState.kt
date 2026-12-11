package com.example.job_finder_app.ui.home

sealed interface RunState {
    data object Idle : RunState                                   // not running
    data class Running(
        val completed: Int = 0,
        val total: Int = 0,
        val feed: List<String> = emptyList(),                     // latest status messages
    ) : RunState
    data class Done(val reportId: Int?, val note: String?) : RunState
    data class Failed(val message: String) : RunState
}