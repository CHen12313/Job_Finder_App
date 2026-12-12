package com.example.job_finder_app.ui.cv

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.job_finder_app.ui.theme.Job_Finder_AppTheme
import com.example.job_finder_app.ui.theme.palette

private class PickedFile(val bytes: ByteArray, val name: String, val mimeType: String)

private val CV_MIME_TYPES = arrayOf("application/pdf", "text/plain")

@Composable
fun CvScreen(
    onBack: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: CvViewModel = viewModel(factory = CvViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.notLoggedIn) {
        if (state.notLoggedIn) onLoginClick()
    }

    val context = LocalContext.current
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val file = readPickedFile(context, uri)
            if (file != null) viewModel.uploadFile(file.bytes, file.name, file.mimeType)
        }
    }

    CvContent(
        state = state,
        onBack = onBack,
        onPickFile = { pickFile.launch(CV_MIME_TYPES) },
        onStartEditing = viewModel::startEditing,
        onDraftChange = viewModel::onDraftChange,
        onCancelEditing = viewModel::cancelEditing,
        onSave = viewModel::saveEdit
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvContent(
    state: CvUiState,
    onBack: () -> Unit,
    onPickFile: () -> Unit,
    onStartEditing: () -> Unit,
    onDraftChange: (String) -> Unit,
    onCancelEditing: () -> Unit,
    onSave: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Your CV", fontWeight = FontWeight.SemiBold) },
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

            state.isEditing -> CvEditView(state, innerPadding, onDraftChange, onCancelEditing, onSave)

            else -> CvReadView(state, innerPadding, onPickFile, onStartEditing)
        }
    }
}

@Composable
private fun CvReadView(
    state: CvUiState,
    innerPadding: androidx.compose.foundation.layout.PaddingValues,
    onPickFile: () -> Unit,
    onStartEditing: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())   // CVs are long
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPickFile,
                enabled = !state.isSaving,
                modifier = Modifier.weight(1f)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (state.cvText == null) "Upload CV" else "Upload new file")
                }
            }
            OutlinedButton(
                onClick = onStartEditing,
                enabled = state.cvText != null && !state.isSaving,
                modifier = Modifier.weight(1f)
            ) {
                Text("Edit")
            }
        }

        Text(
            text = "PDF or plain-text files only.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.palette.muted
        )

        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = state.cvText ?: "No CV uploaded yet. Upload one so we can match jobs to your skills.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.cvText == null) MaterialTheme.palette.muted else MaterialTheme.palette.ink,
                modifier = Modifier.padding(20.dp)
            )
        }
    }
}

@Composable
private fun CvEditView(
    state: CvUiState,
    innerPadding: androidx.compose.foundation.layout.PaddingValues,
    onDraftChange: (String) -> Unit,
    onCancelEditing: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = state.draftText,
            onValueChange = onDraftChange,
            label = { Text("CV text") },
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp)
        )

        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onCancelEditing,
                enabled = !state.isSaving,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.weight(1f)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Save")
                }
            }
        }
    }
}

private fun readPickedFile(context: Context, uri: Uri): PickedFile? {
    val resolver = context.contentResolver

    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null

    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
    } ?: "cv.pdf"

    val mimeType = resolver.getType(uri) ?: "application/octet-stream"

    return PickedFile(bytes, name, mimeType)
}

@Preview(showBackground = true)
@Composable
private fun CvReadPreview() {
    Job_Finder_AppTheme {
        CvContent(
            state = CvUiState(isLoading = false, cvText = "Jane Doe\nSoftware engineer\n\nSkills: Kotlin, Python, AWS"),
            onBack = {}, onPickFile = {}, onStartEditing = {}, onDraftChange = {}, onCancelEditing = {}, onSave = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CvEditPreview() {
    Job_Finder_AppTheme {
        CvContent(
            state = CvUiState(isLoading = false, isEditing = true, cvText = "Old text", draftText = "New text"),
            onBack = {}, onPickFile = {}, onStartEditing = {}, onDraftChange = {}, onCancelEditing = {}, onSave = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CvEmptyPreview() {
    Job_Finder_AppTheme {
        CvContent(
            state = CvUiState(isLoading = false, error = "Unsupported File Extension: docx"),
            onBack = {}, onPickFile = {}, onStartEditing = {}, onDraftChange = {}, onCancelEditing = {}, onSave = {}
        )
    }
}
