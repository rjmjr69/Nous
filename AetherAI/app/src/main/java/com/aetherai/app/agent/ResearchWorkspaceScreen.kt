package com.aetherai.app.agent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

/** Owner-facing local workspace. It records plans and evidence; it does not fetch or execute them. */
@Composable
fun ResearchWorkspaceScreen(
    store: ResearchWorkspaceStore,
    onInsertPrompt: (String) -> Unit
) {
    var snapshot by remember(store) { mutableStateOf(store.load()) }
    var storageStatus by remember(store) { mutableStateOf(store.lastLoadStatus) }
    var selectedProjectId by remember(store) { mutableStateOf(snapshot.projects.firstOrNull()?.id.orEmpty()) }
    var projectTitle by remember { mutableStateOf("") }
    var projectDescription by remember { mutableStateOf("") }
    var taskTitle by remember { mutableStateOf("") }
    var taskObjective by remember { mutableStateOf("") }
    var taskCriteria by remember { mutableStateOf("") }
    var sourceTitle by remember { mutableStateOf("") }
    var sourceUrl by remember { mutableStateOf("") }
    var sourceNotes by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var retrievingEvidenceId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val selectedProject = snapshot.projects.firstOrNull { it.id == selectedProjectId }

    fun persist(next: ResearchWorkspaceSnapshot): Boolean {
        val normalized = ResearchWorkspacePolicy.normalize(next)
        val saved = store.save(normalized)
        storageStatus = store.lastLoadStatus
        if (saved) snapshot = normalized
        else statusMessage = "Encrypted workspace save failed. The last saved data was preserved."
        return saved
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Research & Engineering", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Organize investigations, engineering tasks, decisions and source evidence in one owner-controlled workspace. Records are encrypted with this device's Android Keystore key. Do not enter passwords, API keys or private tokens.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when (storageStatus) {
            ResearchWorkspaceLoadStatus.MIGRATED -> Text("Your existing research workspace was encrypted on this device.", color = MaterialTheme.colorScheme.primary)
            ResearchWorkspaceLoadStatus.MIGRATION_FAILED -> Text("Workspace encryption migration could not finish. The original local data was retained; retry by saving after reviewing it.", color = MaterialTheme.colorScheme.error)
            ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED -> Text("The encrypted workspace could not be opened. Stored data was preserved; do not clear app storage.", color = MaterialTheme.colorScheme.error)
            ResearchWorkspaceLoadStatus.CORRUPT_LEGACY -> Text("The previous workspace data could not be read. The original stored record was preserved.", color = MaterialTheme.colorScheme.error)
            ResearchWorkspaceLoadStatus.SAVE_FAILED -> Text("Encrypted workspace save failed. The last saved version was preserved.", color = MaterialTheme.colorScheme.error)
            else -> Unit
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Projects", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (snapshot.projects.isEmpty()) {
                    Text("Start by creating a project. Its tasks and source records stay on this device.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        snapshot.projects.forEach { project ->
                            FilterChip(
                                selected = selectedProjectId == project.id,
                                onClick = { selectedProjectId = project.id },
                                label = { Text(project.title, maxLines = 1) }
                            )
                        }
                    }
                }
                OutlinedTextField(projectTitle, { projectTitle = it }, label = { Text("New project name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(projectDescription, { projectDescription = it }, label = { Text("Goal / description (optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Button(onClick = {
                    val problem = ResearchWorkspacePolicy.validateProject(projectTitle, projectDescription)
                    if (problem != null) statusMessage = problem
                    else if (snapshot.projects.size >= ResearchWorkspacePolicy.MAX_PROJECTS) statusMessage = "Project limit reached."
                    else {
                        val now = System.currentTimeMillis()
                        val project = ResearchProject(ResearchWorkspacePolicy.newId(), ResearchWorkspacePolicy.cleanText(projectTitle, ResearchWorkspacePolicy.MAX_TITLE_LENGTH), ResearchWorkspacePolicy.cleanText(projectDescription, ResearchWorkspacePolicy.MAX_DESCRIPTION_LENGTH), createdAtMillis = now)
                        if (persist(snapshot.copy(projects = snapshot.projects + project))) {
                            selectedProjectId = project.id
                            projectTitle = ""; projectDescription = ""; statusMessage = "Project created and encrypted on this device."
                        }
                    }
                }) { Text("Create project") }
            }
        }

        if (selectedProject != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selectedProject.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (selectedProject.description.isNotBlank()) Text(selectedProject.description, style = MaterialTheme.typography.bodySmall)
                    Text("Research tasks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(taskTitle, { taskTitle = it }, label = { Text("Task / question") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(taskObjective, { taskObjective = it }, label = { Text("Objective / what to investigate") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(taskCriteria, { taskCriteria = it }, label = { Text("Acceptance criteria (one per line)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    Button(onClick = {
                        val criteria = taskCriteria.lines().map { it.trim() }.filter { it.isNotBlank() }
                        val problem = ResearchWorkspacePolicy.validateTask(selectedProject.id, taskTitle, taskObjective, criteria)
                        if (problem != null) statusMessage = problem
                        else if (snapshot.tasks.size >= ResearchWorkspacePolicy.MAX_TASKS) statusMessage = "Task limit reached."
                        else {
                            val now = System.currentTimeMillis()
                            val task = ResearchTask(ResearchWorkspacePolicy.newId(), selectedProject.id, ResearchWorkspacePolicy.cleanText(taskTitle, ResearchWorkspacePolicy.MAX_TITLE_LENGTH), ResearchWorkspacePolicy.cleanText(taskObjective, ResearchWorkspacePolicy.MAX_DESCRIPTION_LENGTH), criteria, createdAtMillis = now)
                            if (persist(snapshot.copy(tasks = snapshot.tasks + task))) {
                                taskTitle = ""; taskObjective = ""; taskCriteria = ""; statusMessage = "Research task saved encrypted on this device."
                            }
                        }
                    }) { Text("Add task") }

                    val projectTasks = snapshot.tasks.filter { it.projectId == selectedProject.id }
                    if (projectTasks.isEmpty()) Text("No tasks yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    projectTasks.forEach { task ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(task.title, fontWeight = FontWeight.SemiBold)
                                if (task.objective.isNotBlank()) Text(task.objective, style = MaterialTheme.typography.bodySmall)
                                Text("Status: ${task.status.name.replace('_', ' ').lowercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                if (task.acceptanceCriteria.isNotEmpty()) {
                                    Text("Done when:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                    task.acceptanceCriteria.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = {
                                        val next = if (task.status == ResearchTaskStatus.IN_PROGRESS) ResearchTaskStatus.COMPLETED else ResearchTaskStatus.IN_PROGRESS
                                        persist(snapshot.copy(tasks = snapshot.tasks.map { if (it.id == task.id) it.copy(status = next, updatedAtMillis = System.currentTimeMillis()) else it }))
                                    }) { Text(if (task.status == ResearchTaskStatus.IN_PROGRESS) "Mark complete" else "Start") }
                                    TextButton(onClick = {
                                        persist(snapshot.copy(tasks = snapshot.tasks.map { if (it.id == task.id) it.copy(status = ResearchTaskStatus.BLOCKED, updatedAtMillis = System.currentTimeMillis()) else it }))
                                    }) { Text("Block") }
                                }
                            }
                        }
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Source evidence", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Save a source, then fetch a bounded preview when you choose. NOUS records retrieval time, final URL and a content hash; this does not independently verify the source or its claims.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(sourceTitle, { sourceTitle = it }, label = { Text("Source title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(sourceUrl, { sourceUrl = it }, label = { Text("Public HTTP(S) URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(sourceNotes, { sourceNotes = it }, label = { Text("Findings / notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    Button(onClick = {
                        val problem = ResearchWorkspacePolicy.validateEvidence(selectedProject.id, sourceTitle, sourceUrl, sourceNotes)
                        if (problem != null) statusMessage = problem
                        else if (snapshot.evidence.size >= ResearchWorkspacePolicy.MAX_EVIDENCE) statusMessage = "Evidence limit reached."
                        else {
                            val evidence = ResearchEvidence(ResearchWorkspacePolicy.newId(), selectedProject.id, ResearchWorkspacePolicy.cleanText(sourceTitle, ResearchWorkspacePolicy.MAX_TITLE_LENGTH), sourceUrl.trim(), notes = ResearchWorkspacePolicy.cleanText(sourceNotes, ResearchWorkspacePolicy.MAX_NOTES_LENGTH), capturedAtMillis = System.currentTimeMillis())
                            if (persist(snapshot.copy(evidence = snapshot.evidence + evidence))) {
                                sourceTitle = ""; sourceUrl = ""; sourceNotes = ""; statusMessage = "Source record saved encrypted as unreviewed evidence."
                            }
                        }
                    }) { Text("Save source") }
                    val projectEvidence = snapshot.evidence.filter { it.projectId == selectedProject.id }
                    if (projectEvidence.isEmpty()) Text("No sources recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    projectEvidence.forEach { evidence ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(evidence.title, fontWeight = FontWeight.SemiBold)
                                Text(evidence.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                if (evidence.notes.isNotBlank()) Text(evidence.notes, style = MaterialTheme.typography.bodySmall)
                                Text("Evidence status: ${evidence.status.name.lowercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (evidence.retrievedExcerpt.isNotBlank()) {
                                    val previewLabel = when (evidence.retrievalState) {
                                        ResearchRetrievalState.PARTIAL -> "Partial source preview"
                                        ResearchRetrievalState.FAILED -> "Previous successful preview (stale)"
                                        else -> "Retrieved source preview"
                                    }
                                    Text(previewLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Retrieved: ${DateFormat.getDateTimeInstance().format(Date(evidence.retrievedAtMillis ?: evidence.capturedAtMillis))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (evidence.retrievedUrl.isNotBlank() && evidence.retrievedUrl != evidence.url) Text("Final redirected URL: ${evidence.retrievedUrl}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (evidence.retrievedTitle.isNotBlank()) Text(evidence.retrievedTitle, fontWeight = FontWeight.Medium)
                                    Text(evidence.retrievedExcerpt, style = MaterialTheme.typography.bodySmall)
                                    Text("SHA-256: ${evidence.contentSha256}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Retrieved content is a source excerpt, not independently verified fact.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (evidence.retrievalState == ResearchRetrievalState.PARTIAL) {
                                    Text("This preview is incomplete. Review the partial-extraction warning before relying on it.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                } else if (evidence.retrievalState == ResearchRetrievalState.FAILED) {
                                    Text("Last retrieval attempt failed. The previous saved preview remains visible if available; the URL remains unverified.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(enabled = retrievingEvidenceId == null, onClick = {
                                        retrievingEvidenceId = evidence.id
                                        statusMessage = "Retrieving source preview…"
                                        scope.launch {
                                            val capture = runCatching { ResearchSourceIntelligence.retrieve(evidence.url) }.getOrNull()
                                            val latest = store.load()
                                            val updated = latest.evidence.map { item ->
                                                if (item.id != evidence.id) item
                                                else if (capture != null) item.copy(
                                                    retrievedAtMillis = capture.retrievedAtMillis,
                                                    retrievedUrl = capture.finalUrl,
                                                    retrievedTitle = capture.title,
                                                    retrievedExcerpt = capture.excerpt,
                                                    contentSha256 = capture.contentSha256,
                                                    retrievalState = if (capture.isPartial) ResearchRetrievalState.PARTIAL else ResearchRetrievalState.SUCCEEDED
                                                ) else item.copy(retrievalState = ResearchRetrievalState.FAILED)
                                            }
                                            val saved = persist(latest.copy(evidence = updated))
                                            statusMessage = when {
                                                capture != null && saved && capture.isPartial -> "Partial source preview saved encrypted. ${capture.warning ?: "Extraction was incomplete."}"
                                                capture != null && saved -> "Source excerpt retrieved and saved encrypted. It is not marked as verified."
                                                capture != null -> "Source excerpt was retrieved but could not be saved encrypted. The previous stored data was preserved."
                                                saved -> "Could not retrieve this public source. The failed attempt was recorded encrypted."
                                                else -> "Could not retrieve or save this source. The previous stored data was preserved."
                                            }
                                            retrievingEvidenceId = null
                                        }
                                    }) { Text(if (retrievingEvidenceId == evidence.id) "Retrieving…" else "Fetch preview") }
                                    TextButton(onClick = { runCatching { uriHandler.openUri(evidence.url) }.onFailure { statusMessage = "Could not open this source link." } }) { Text("Open source") }
                                    TextButton(onClick = {
                                        persist(snapshot.copy(evidence = snapshot.evidence.map { if (it.id == evidence.id) it.copy(status = ResearchEvidenceStatus.REVIEWED) else it }))
                                    }) { Text("Mark reviewed") }
                                    TextButton(onClick = {
                                        persist(snapshot.copy(evidence = snapshot.evidence.map { if (it.id == evidence.id) it.copy(status = ResearchEvidenceStatus.CONFLICTED) else it }))
                                    }) { Text("Flag conflict") }
                                }
                            }
                        }
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Ask NOUS to work on this project", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("This prepares a prompt from saved project records and retrieved source excerpts. Retrieval provenance is included; source claims still require review. Code execution remains a separate, approval-gated capability.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = {
                        val tasks = snapshot.tasks.filter { it.projectId == selectedProject.id }
                        val sources = snapshot.evidence.filter { it.projectId == selectedProject.id }
                        val prompt = buildString {
                            append("Work on the NOUS research project: ${selectedProject.title}.\n")
                            if (selectedProject.description.isNotBlank()) append("Goal: ${selectedProject.description}\n")
                            append("Tasks:\n")
                            tasks.forEach { append("- ${it.title} [${it.status}] ${it.objective}\n") }
                            append("Recorded sources and retrieval provenance (retrieval is not independent verification):\n")
                            sources.forEach { source ->
                                append("- ${source.title}: ${source.url} [review=${source.status}; retrieval=${source.retrievalState}]")
                                if (source.retrievedAtMillis != null) append(" retrievedAt=${source.retrievedAtMillis} sha256=${source.contentSha256}")
                                if (source.retrievedExcerpt.isNotBlank()) append("\n  Excerpt: ${source.retrievedExcerpt}")
                                if (source.notes.isNotBlank()) append("\n  Notes: ${source.notes}")
                                append("\n")
                            }
                            append("Please identify the next safe, evidence-backed step. Distinguish facts, assumptions, unresolved questions and actions requiring owner authorization.")
                        }
                        onInsertPrompt(prompt)
                    }) { Text("Continue in chat") }
                }
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Text("Create your first project above to begin organizing research and engineering work.", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (statusMessage.isNotBlank()) {
            Text(statusMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(12.dp))
    }
}
