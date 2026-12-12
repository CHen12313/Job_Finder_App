package com.example.job_finder_app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.job_finder_app.ui.home.components.CenteredMessage
import com.example.job_finder_app.ui.theme.palette


@Composable
fun ProfileScreen(
    onLoginClick: () -> Unit,
    onLoggedOut: () -> Unit,
    onCvClick: () -> Unit = {},
    onSearchSettingsClick: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(
        state = state,
        onRetry = viewModel::refresh,
        onLoginClick = onLoginClick,
        onLogout = { viewModel.logout(onLoggedOut) },
        onCvClick = onCvClick,
        onSearchSettingsClick = onSearchSettingsClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    state: ProfileUiState,
    onRetry: () -> Unit,
    onLoginClick: () -> Unit,
    onLogout: () -> Unit,
    onCvClick: () -> Unit = {},
    onSearchSettingsClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }) { innerPadding ->
        when (state) {
            ProfileUiState.NotLoggedIn -> CenteredMessage(
                innerPadding,
                "Log in to see your profile",
                onRetry = onLoginClick,
                buttonText = "Log in"
            )

            ProfileUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is ProfileUiState.Content -> {
                val user = state.user
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(MaterialTheme.palette.primarySoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.username.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.palette.primaryDeep
                                )
                            }
                            Column {
                                Text(
                                    text = user.username,
                                    color = MaterialTheme.palette.ink,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = user.userEmail,
                                    color = MaterialTheme.palette.muted,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = "${user.subscriptionType.replaceFirstChar { it.uppercase() }} plan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.palette.primary
                                )
                            }
                        }
                    }
                    // Menu Card
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            ProfileMenuRow(Icons.Default.Description, "Your CV", onClick = onCvClick)
                            HorizontalDivider(color = MaterialTheme.palette.line)
                            ProfileMenuRow(Icons.Default.Tune, "Search settings", onClick = onSearchSettingsClick)
                            HorizontalDivider(color = MaterialTheme.palette.line)
                            ProfileMenuRow(Icons.Default.Favorite, "Saved jobs", onClick = {})
                            HorizontalDivider(color = MaterialTheme.palette.line)
                            ProfileMenuRow(Icons.Default.CreditCard, "Plan & billing", onClick = {})
                        }
                    }

                    OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                        Text("Log out")
                    }
                }
            }

            is ProfileUiState.Error -> CenteredMessage(innerPadding, state.message, onRetry)
        }
    }
}

@Composable
private fun ProfileMenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.palette.muted)
        Text(text = label, modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.palette.muted
        )
    }
}