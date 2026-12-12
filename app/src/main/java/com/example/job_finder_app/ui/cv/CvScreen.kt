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

/** A file the user picked, read into memory, ready for CvViewModel.uploadFile(). */
private class PickedFile(val bytes: ByteArray, val name: String, val mimeType: String)

/**
 * Stateful wrapper, like LoginScreen: gets the ViewModel, opens the file picker, and passes
 * plain values and callbacks down to CvContent.
 */
@Composable
fun CvScreen(
    onBack: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: CvViewModel = viewModel(factory = CvViewModel.Factory)
) {
    // TODO 1. Collect the state, the same line as LoginScreen.
    // TODO 2. LaunchedEffect(state.notLoggedIn): if it's true, call onLoginClick(). Same as LoginScreen's loggedIn.
    // TODO 3. val context = LocalContext.current  (readPickedFile needs it to open the file)
    // TODO 4. The file picker:
    //   val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> ... }
    //   The lambda runs after the user picks a file. uri is null if they backed out, so return early then
    //   (inside a lambda that's "return@rememberLauncherForActivityResult", or wrap the rest in if (uri != null)).
    //   Otherwise call readPickedFile(context, uri), and if that isn't null, viewModel.uploadFile(its bytes, name, mimeType).
    // TODO 5. Call CvContent with state and the callbacks. onPickFile is:
    //   { pickFile.launch(arrayOf("application/pdf", "text/plain")) }   (the types the picker lets you choose)
    //   The other callbacks are viewModel::startEditing, ::onDraftChange, ::cancelEditing, ::saveEdit.
}

/**
 * Stateless: draws whatever the state says. Everything it can do goes out through the callbacks,
 * which is what lets the previews below work without a server.
 */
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
    // TODO Scaffold with a TopAppBar, like ProfileContent:
    //   title "Your CV"; navigationIcon = an IconButton(onClick = onBack) holding Icon(Icons.AutoMirrored.Filled.ArrowBack, ...).
    //  Inside the Scaffold's { innerPadding -> }, pick one of three layouts:
    //   - state.isLoading -> a Box filling the screen with a CircularProgressIndicator in the middle (copy ProfileContent).
    //   - state.isEditing -> the edit view:
    //       OutlinedTextField(value = state.draftText, onValueChange = onDraftChange), NOT singleLine,
    //       with Modifier.fillMaxWidth().heightIn(min = 300.dp) so it's a big box.
    //       A Row with OutlinedButton "Cancel" (onCancelEditing) and Button "Save" (onSave, enabled = state.canSave).
    //       While state.isSaving, show a small spinner in the Save button, like the Login button.
    //   - otherwise -> the read view:
    //       If cvText is null: a Text like "No CV uploaded yet".
    //       Else: a Card holding Text(state.cvText). CVs are long, so give the Column
    //       Modifier.verticalScroll(rememberScrollState()) to let it scroll.
    //       A Row with Button "Upload file" (onPickFile) and OutlinedButton "Edit" (onStartEditing,
    //       only enabled when cvText isn't null). Disable both while state.isSaving.
    //  In both edit and read view, show state.error under the buttons in MaterialTheme.colorScheme.error (like Login).
    //  Colours: MaterialTheme.palette.ink for text, .muted for secondary text, Card colours like ProfileContent.
}

/**
 * Reads a picked file into a PickedFile, or returns null if it can't be read.
 * TODO:
 *  1. Bytes: context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
 *     ("use" closes the stream afterwards, like Python's "with open(...)".) If that's null, return null.
 *  2. Name: the picker doesn't give the real file name in the Uri, you ask for it:
 *     context.contentResolver.query(uri, null, null, null, null)?.use { cursor -> ... }
 *     Inside: cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME), then if cursor.moveToFirst(),
 *     cursor.getString(thatIndex). Fall back to "cv.pdf" if anything is null.
 *     The server checks the name's extension, so this matters.
 *  3. Type: context.contentResolver.getType(uri) ?: "application/octet-stream"
 *  4. Return PickedFile(bytes, name, type).
 */
private fun readPickedFile(context: Context, uri: Uri): PickedFile? {
    TODO("readPickedFile")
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
