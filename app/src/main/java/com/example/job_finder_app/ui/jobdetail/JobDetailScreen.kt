package com.example.job_finder_app.ui.jobdetail

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Button
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.job_finder_app.data.remote.model.JobDetailResponse
import com.example.job_finder_app.ui.home.components.CenteredMessage
import com.example.job_finder_app.ui.theme.palette
import com.example.job_finder_app.ui.home.components.MatchRing
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.job_finder_app.data.remote.model.EvidencePoint


@Composable
fun JobDetailScreen(
    onBack: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: JobDetailViewModel = viewModel(factory = JobDetailViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    JobDetailContent(state, onBack = onBack, onRetry = viewModel::refresh, onLoginClick = onLoginClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailContent(
    state: JobDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onLoginClick: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Job", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        when (state) {
            JobDetailUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is JobDetailUiState.Content -> JobDetailBody(state.detail, innerPadding)

            JobDetailUiState.NotLoggedIn -> CenteredMessage(
                innerPadding, "Log in to see this job.", onRetry = onLoginClick, buttonText = "Log in"
            )

            is JobDetailUiState.Error -> CenteredMessage(innerPadding, state.message, onRetry)
        }
    }
}

@Composable
private fun JobDetailBody(detail: JobDetailResponse, innerPadding: PaddingValues) {
    val uriHandler = LocalUriHandler.current   // opens links in the browser

    LazyColumn(
        modifier = Modifier.padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.size(56.dp)
                        .background(MaterialTheme.palette.good, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(detail.companyName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column {
                    Text(detail.jobTitle, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold)
                    Text("${detail.companyName} · ${detail.location}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.muted)
                }
            }
        }

        // Fit score
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MatchRing(score = detail.fitScore)
                    Column {
                        Text("Fit score", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold)
                        Text("estimated from your CV", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.palette.muted)
                    }
                }
                detail.section.fitScoreReason?.let {
                    Text(it.replace("**", ""), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.palette.muted)
                }
            }
        }

        // About the role
        detail.section.description?.let { desc ->
            item {
                SectionCard(title = "About the role") {
                    Text(desc, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.palette.muted)
                }
            }
        }

        // What you match
        if (detail.section.matches.isNotEmpty()) {
            item {
                SectionCard(title = "What you match", subtitle = "Evidence pulled from your CV") {
                    for (p in detail.section.matches) {
                        EvidenceRow(p, Icons.Default.Check, MaterialTheme.palette.good)
                    }
                }
            }
        }

        // Gaps
        if (detail.section.nonMatches.isNotEmpty()) {
            item {
                SectionCard(title = "Gaps", subtitle = "Where your CV falls short for this role") {
                    for (p in detail.section.nonMatches) {
                        EvidenceRow(p, Icons.Default.PriorityHigh, MaterialTheme.palette.primary)
                    }
                }
            }
        }

        // Skills
        item {
            SectionCard(title = "Skills") {
                if (detail.matchedSkills.isNotEmpty()) {
                    Text("You have", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.palette.muted)
                    SkillChips(detail.matchedSkills, MaterialTheme.palette.goodSoft, MaterialTheme.palette.goodDeep)
                }
                if (detail.missingSkills.isNotEmpty()) {
                    Text("To learn", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.palette.muted)
                    SkillChips(detail.missingSkills, MaterialTheme.palette.primarySoft, MaterialTheme.palette.primaryDeep)
                }
            }
        }

        // External link
        detail.originalLink?.takeIf { it.startsWith("http") }?.let { link ->
            item {
                Button(
                    onClick = { uriHandler.openUri(link) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.palette.primary,
                        contentColor = MaterialTheme.palette.primaryInk
                    )
                ) { Text("View original posting") }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            title?.let {
                Text(it, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.muted)
            }
            content()
        }
    }
}

@Composable
private fun EvidenceRow(p: EvidencePoint, icon: ImageVector, tint: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp).padding(top = 2.dp))
        Column {
            Text(p.point, fontWeight = FontWeight.SemiBold)
            if (p.evidence.isNotBlank()) {
                Text(p.evidence.replace("**", ""), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.palette.muted)
            }
        }
    }
}

@Composable
private fun SkillChips(skills: List<String>, bg: Color, fg: Color) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (s in skills) {
            Text(
                s,
                color = fg,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .background(bg, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}