package com.lifequest.android.presentation.screens.mission

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifequest.android.data.remote.dto.ProofAttachment
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Composable
fun MissionScreen(goalId: Long, viewModel: MissionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedId by remember(goalId) { mutableStateOf<Long?>(null) }
    var attachment by remember(goalId) { mutableStateOf<ProofAttachment?>(null) }
    var text by remember(goalId) { mutableStateOf("") }
    var fileError by remember { mutableStateOf<String?>(null) }
    var reading by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            reading = true
            fileError = null
            scope.launch {
                try {
                    attachment = withContext(Dispatchers.IO) { readProofFile(context, uri) }
                } catch (e: CancellationException) { throw e
                } catch (e: Exception) {
                    fileError = e.message ?: "Could not read the file"
                } finally { reading = false }
            }
        }
    }

    LaunchedEffect(goalId) { viewModel.load(goalId) }
    val hasPending = state.missions.any { it.status == "PENDING_REVIEW" }
    LaunchedEffect(goalId, hasPending) {
        if (hasPending) {
            while (isActive) {
                delay(5000)
                viewModel.refreshPending(goalId)
            }
        }
    }
    LaunchedEffect(state.message) {
        if (state.message == "Proof submitted for review") {
            selectedId = null
            attachment = null
            text = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Your missions", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = { viewModel.load(goalId) }, enabled = !state.loading) { Text("Refresh") }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Total XP: " + state.totalXp, style = MaterialTheme.typography.titleLarge)
                val completed = state.missions.count { it.status == "APPROVED" }
                Text("Approved missions: " + completed + " / " + state.missions.size)
                if (state.missions.isNotEmpty()) {
                    LinearProgressIndicator(
                        progress = { completed.toFloat() / state.missions.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text("XP is awarded after approval.")
            }
        }
        if (state.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        state.message?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.primary) } }
        if (state.missions.isEmpty() && !state.loading) item { Text("No missions yet. Generate a roadmap first.") }
        items(state.missions, key = { it.missionId }) { mission ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Day " + mission.dayNumber + " · " + mission.xpReward + " XP")
                    Text(mission.title, style = MaterialTheme.typography.titleLarge)
                    Text(mission.description)
                    Text("Status: " + mission.status.replace('_', ' '))
                    if (mission.status == "PENDING_REVIEW") Text("Review in progress or awaiting a reviewer.")
                    mission.reviewerNote?.let { Text("Feedback: " + it) }
                    mission.proofFileName?.let { name ->
                        Text("Proof: " + name)
                        TextButton(onClick = { viewModel.previewProof(goalId, mission.missionId) }, enabled = !state.loading) {
                            Text("View attachment")
                        }
                    }
                    if (mission.status == "NOT_STARTED" || mission.status == "REJECTED") {
                        OutlinedButton(onClick = {
                            selectedId = mission.missionId
                            attachment = null
                            text = ""
                            fileError = null
                        }, enabled = !state.loading) {
                            Text(if (mission.status == "REJECTED") "Resubmit proof" else "Submit proof")
                        }
                    }
                }
            }
        }
    }

    if (selectedId != null) {
        AlertDialog(
            onDismissRequest = { if (!state.loading && !reading) selectedId = null },
            title = { Text("Submit proof") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose a PNG, JPEG, WebP or PDF, up to 5 MB.")
                    OutlinedButton(onClick = {
                        picker.launch(arrayOf("image/png", "image/jpeg", "image/webp", "application/pdf"))
                    }, enabled = !reading && !state.loading) { Text("Choose file") }
                    if (reading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    attachment?.let { Text(it.fileName) }
                    fileError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedTextField(
                        value = text, onValueChange = { text = it.take(1000) },
                        label = { Text("Explanation (optional)") }, minLines = 2
                    )
                    state.message?.takeUnless { it == "Proof submitted for review" }?.let { Text(it) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val id = selectedId
                    val file = attachment
                    if (id != null && file != null) viewModel.submitProof(goalId, id, text, file)
                }, enabled = attachment != null && !reading && !state.loading) {
                    Text("Submit for review")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedId = null }, enabled = !state.loading && !reading) { Text("Cancel") }
            }
        )
    }

    state.preview?.let { ProofPreview(it, onDismiss = viewModel::closePreview) }
}

private fun readProofFile(context: Context, uri: Uri): ProofAttachment {
    val resolver = context.contentResolver
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "proof"
    val extension = name.substringAfterLast('.', "").lowercase()
    val type = resolver.getType(uri)?.lowercase()
        ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        ?: throw IllegalArgumentException("Unsupported file type")
    require(type in setOf("image/png", "image/jpeg", "image/webp", "application/pdf")) { "Unsupported file type" }
    val output = ByteArrayOutputStream()
    resolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(output.size() + count <= 5 * 1024 * 1024) { "File must be 5 MB or smaller" }
            output.write(buffer, 0, count)
        }
    } ?: throw IllegalArgumentException("Could not open file")
    require(output.size() > 0) { "File is empty" }
    return ProofAttachment(name.take(255), type, Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP))
}
