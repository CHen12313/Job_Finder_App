package com.example.job_finder_app.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.job_finder_app.ui.theme.Job_Finder_AppTheme
import com.example.job_finder_app.ui.theme.palette

@Composable
fun SearchSettingsScreen(
    onBack: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: SearchSettingsViewModel = viewModel(factory = SearchSettingsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.notLoggedIn) {
        if (state.notLoggedIn) onLoginClick()
    }

    SearchSettingsContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::load,
        onAddChip = viewModel::addChip,
        onRemoveChip = viewModel::removeChip,
        onFilterModeChange = viewModel::onFilterModeChange,
        onSave = viewModel::save
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSettingsContent(
    state: SearchSettingsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddChip: (ChipField, String) -> Unit,
    onRemoveChip: (ChipField, String) -> Unit,
    onFilterModeChange: (FilterMode) -> Unit,
    onSave: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Search settings", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            //loading failed before anything was shown, so offer a retry instead of an empty form.
            state.error != null && state.regions.isEmpty() && state.queries.isEmpty() && !state.isSaving -> Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.error, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Retry") }
            }

            else -> SearchSettingsForm(state, innerPadding, onAddChip, onRemoveChip, onFilterModeChange, onSave)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchSettingsForm(
    state: SearchSettingsUiState,
    innerPadding: PaddingValues,
    onAddChip: (ChipField, String) -> Unit,
    onRemoveChip: (ChipField, String) -> Unit,
    onFilterModeChange: (FilterMode) -> Unit,
    onSave: () -> Unit
) {
    val enabled = !state.isSaving

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsCard(title = "What to search") {
            ChipInput(
                label = "Job titles",
                placeholder = "e.g. Android developer",
                items = state.queries,
                enabled = enabled,
                onAdd = { onAddChip(ChipField.QUERY, it) },
                onRemove = { onRemoveChip(ChipField.QUERY, it) }
            )
            ChipInput(
                label = "Countries",
                placeholder = "e.g. gb",
                helper = if (state.subscriptionType == "free") "Free plan: only some countries are available." else null,
                items = state.regions,
                enabled = enabled,
                onAdd = { onAddChip(ChipField.REGION, it) },
                onRemove = { onRemoveChip(ChipField.REGION, it) }
            )
            ChipInput(
                label = "Cities (optional)",
                placeholder = "e.g. London",
                items = state.wheres,
                enabled = enabled,
                onAdd = { onAddChip(ChipField.WHERE, it) },
                onRemove = { onRemoveChip(ChipField.WHERE, it) }
            )
        }

        SettingsCard(title = "Company filter") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes = FilterMode.entries
                modes.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = state.filterMode == mode,
                        onClick = { onFilterModeChange(mode) },
                        enabled = enabled,
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                    ) {
                        Text(mode.label)
                    }
                }
            }

            when (state.filterMode) {
                FilterMode.OFF -> Text(
                    "Jobs from every company are shown.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.palette.muted
                )

                FilterMode.BLACKLIST -> ChipInput(
                    label = "Hide jobs from",
                    placeholder = "Company name",
                    items = state.blacklistCompanies,
                    enabled = enabled,
                    onAdd = { onAddChip(ChipField.BLACKLIST, it) },
                    onRemove = { onRemoveChip(ChipField.BLACKLIST, it) }
                )

                FilterMode.WHITELIST -> ChipInput(
                    label = "Only show jobs from",
                    placeholder = "Company name",
                    items = state.whitelistCompanies,
                    enabled = enabled,
                    onAdd = { onAddChip(ChipField.WHITELIST, it) },
                    onRemove = { onRemoveChip(ChipField.WHITELIST, it) }
                )
            }
        }

        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }
        if (state.savedMessage != null) {
            Text(state.savedMessage, color = MaterialTheme.palette.goodDeep)
        }

        Button(
            onClick = onSave,
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Save")
            }
        }
        if (!state.canSave && !state.isSaving) {
            Text(
                "Add at least one job title and one country to save.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.palette.muted
            )
        }
    }
}

/** Display text for the segmented buttons. */
private val FilterMode.label: String
    get() = when (this) {
        FilterMode.OFF -> "Off"
        FilterMode.BLACKLIST -> "Blacklist"
        FilterMode.WHITELIST -> "Whitelist"
    }

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipInput(
    label: String,
    placeholder: String,
    items: List<String>,
    enabled: Boolean,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    helper: String? = null
) {
    var text by remember { mutableStateOf("") }
    val submit = {
        if (text.isNotBlank()) {
            onAdd(text)
            text = ""
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                singleLine = true,
                enabled = enabled,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = submit, enabled = enabled && text.isNotBlank()) {
                Icon(Icons.Default.Add, contentDescription = "Add $label")
            }
        }

        if (helper != null) {
            Text(helper, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.muted)
        }

        if (items.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (item in items) {
                    InputChip(
                        selected = false,
                        onClick = { onRemove(item) },
                        label = { Text(item) },
                        enabled = enabled,
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove $item",
                                modifier = Modifier.size(InputChipDefaults.IconSize)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchSettingsFilledPreview() {
    Job_Finder_AppTheme {
        SearchSettingsContent(
            state = SearchSettingsUiState(
                isLoading = false,
                queries = listOf("Android developer", "Kotlin engineer"),
                regions = listOf("gb"),
                wheres = listOf("London", "Manchester"),
                filterMode = FilterMode.BLACKLIST,
                blacklistCompanies = listOf("Acme Recruiting")
            ),
            onBack = {}, onRetry = {}, onAddChip = { _, _ -> }, onRemoveChip = { _, _ -> },
            onFilterModeChange = {}, onSave = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchSettingsEmptyPreview() {
    Job_Finder_AppTheme {
        SearchSettingsContent(
            state = SearchSettingsUiState(isLoading = false),
            onBack = {}, onRetry = {}, onAddChip = { _, _ -> }, onRemoveChip = { _, _ -> },
            onFilterModeChange = {}, onSave = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchSettingsErrorPreview() {
    Job_Finder_AppTheme {
        SearchSettingsContent(
            state = SearchSettingsUiState(isLoading = false, error = "Free tier only allows: gb, us"),
            onBack = {}, onRetry = {}, onAddChip = { _, _ -> }, onRemoveChip = { _, _ -> },
            onFilterModeChange = {}, onSave = {}
        )
    }
}
