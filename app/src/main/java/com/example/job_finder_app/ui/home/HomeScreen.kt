package com.example.job_finder_app.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.job_finder_app.data.fake.fakeMatches
import com.example.job_finder_app.data.fake.fakeReports
import com.example.job_finder_app.data.fake.fakeSetupStatus
import com.example.job_finder_app.data.fake.fakeSkills
import com.example.job_finder_app.data.model.Report
import com.example.job_finder_app.ui.home.components.CenteredMessage
import com.example.job_finder_app.ui.home.components.HeroCard
import com.example.job_finder_app.ui.home.components.RecentReportsCard
import com.example.job_finder_app.ui.home.components.SetupCard
import com.example.job_finder_app.ui.home.components.SkillsCard
import com.example.job_finder_app.ui.home.components.TopMatchesCard
import com.example.job_finder_app.ui.openPdf
import com.example.job_finder_app.ui.theme.Job_Finder_AppTheme

@Composable
fun HomeScreen(
    onLoginClick: () -> Unit,
    onViewAllMatchesClick: () -> Unit,
    onAllReportsClick: () -> Unit,
    onSeeAllSkillsClick: () -> Unit,
    onUploadCvClick: () -> Unit = {},
    onSearchSettingsClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val runState by viewModel.runState.collectAsStateWithLifecycle()

    // Re-check the setup flags whenever Home comes back into view (e.g. after the CV or search settings screen).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshSetupStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    HomeContent(
        state = state,
        onRetry = viewModel::refresh,
        onLoginClick = onLoginClick,
        onViewAllMatchesClick = onViewAllMatchesClick,
        onAllReportsClick = onAllReportsClick,
        onSeeAllSkillsClick = onSeeAllSkillsClick,
        onDownload = { report ->
            viewModel.download(
                report,
                context.cacheDir,
                onReady = { file -> openPdf(context, file) },
                onError = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
            )
        },
        runState = runState,
        onRunSearch = viewModel::runSearch,
        onResetRun = viewModel::resetRun,
        onUploadCvClick = onUploadCvClick,
        onSearchSettingsClick = onSearchSettingsClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onRetry: () -> Unit,
    onLoginClick: () -> Unit = {},
    onAllReportsClick: () -> Unit = {},
    onViewAllMatchesClick: () -> Unit = {},
    onSeeAllSkillsClick: () -> Unit = {},
    onDownload: (Report) -> Unit = {},
    runState: RunState = RunState.Idle,
    onRunSearch: () -> Unit = {},
    onResetRun: () -> Unit = {},
    onUploadCvClick: () -> Unit = {},
    onSearchSettingsClick: () -> Unit = {},
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Prospex", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        when (state) {
            HomeUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is HomeUiState.Content -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    HeroCard(
                        runState = runState,
                        onRunSearch = onRunSearch,
                        onAdjustSearch = onSearchSettingsClick,
                        onOpenReport = { id ->
                            state.reports.find { it.runId == id }?.let(onDownload)
                        },
                        onReset = onResetRun
                    )
                }
                item {
                    SetupCard(
                        state.setupStatus, onUploadCv = onUploadCvClick,
                        onSetSearch = onSearchSettingsClick,
                        onGenerateReport = onRunSearch)
                }
                item { TopMatchesCard(state.matches, onViewAllClick = onViewAllMatchesClick) }
                item { SkillsCard(state.skills, onSeeAllClick = onSeeAllSkillsClick) }
                item {
                    RecentReportsCard(
                        reports = state.reports,
                        onAllReportsClick = onAllReportsClick,
                        onReportClick = {},
                        onDownloadClick = onDownload
                    )
                }
            }

            HomeUiState.NotLoggedIn -> CenteredMessage(
                innerPadding,
                "Log in to see your job matches.",
                onRetry = onLoginClick,
                buttonText = "Log in"
            )

            is HomeUiState.Error -> CenteredMessage(innerPadding, state.message, onRetry)
        }
    }
}

//preview uses fake data so that no server is needed
@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    Job_Finder_AppTheme {
        HomeContent(
            state = HomeUiState.Content(
                fakeMatches, fakeSkills, fakeReports,
                fakeSetupStatus
            ), onRetry = {})
    }
}
