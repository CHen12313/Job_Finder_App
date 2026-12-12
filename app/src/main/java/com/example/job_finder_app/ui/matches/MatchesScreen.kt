package com.example.job_finder_app.ui.matches

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.job_finder_app.ui.home.components.CenteredMessage
import com.example.job_finder_app.ui.theme.palette

@Composable
fun MatchesScreen(
    onLoginClick: () -> Unit,
    onJobClick: (String) -> Unit,
    viewModel: MatchesViewModel = viewModel(factory = MatchesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MatchesContent(
        state = state,
        onRetry = viewModel::refresh,
        onLoginClick = onLoginClick,
        onJobClick = onJobClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesContent(
    state: MatchesUiState,
    onRetry: () -> Unit,
    onLoginClick: () -> Unit,
    onJobClick: (String) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Matches", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }) { innerPadding ->
        when (state) {
            MatchesUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is MatchesUiState.Content -> {
                if (state.jobs.isEmpty()) {
                    CenteredMessage(
                        innerPadding,
                        "No matches yet. Generate a report to start matching jobs."
                    )
                } else {
                    val palette = MaterialTheme.palette

                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        factory = { ctx ->
                            RecyclerView(ctx).apply {
                                layoutManager = LinearLayoutManager(ctx)
                                adapter = JobAdapter(
                                    palette,
                                    onJobClick = { job -> onJobClick(job.jobId) })
                                clipToPadding = false
                                val pad = (16 * resources.displayMetrics.density).toInt()
                                setPadding(pad, pad, pad, pad)
                            }
                        },
                        update = { recyclerView ->
                            (recyclerView.adapter as JobAdapter).submitList(state.jobs)
                        }
                    )
                }
            }

            // When users are not logged in
            MatchesUiState.NotLoggedIn -> CenteredMessage(
                innerPadding,
                "Log in to see your job matches.",
                onRetry = onLoginClick,
                buttonText = "Log in"
            )

            // Errors
            is MatchesUiState.Error -> CenteredMessage(innerPadding, state.message, onRetry)
        }
    }
}