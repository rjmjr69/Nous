package com.aetherai.app.agent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun AgentTasksScreen(
    tasks: List<AgentTaskCheckpoint>,
    loading: Boolean,
    errorMessage: String? = null,
    jobs: List<AgentJobRecord> = emptyList(),
    onDismiss: (String) -> Unit,
    onQueue: suspend (String) -> Boolean = { false },
    onCancelJob: suspend (String) -> Boolean = { false },
    onDeleteJob: suspend (String) -> Boolean = { false },
    onUseGoal: (String) -> Unit = {},
    pendingApprovals: List<AgentApprovalRequest> = emptyList(),
    privateNotes: List<OwnerLocalNote> = emptyList(),
    actionOutcomeReviews: List<AgentActionOutcomeReviewItem> = emptyList(),
    ownerSessionActive: Boolean = false,
    paidBudgetVerified: Boolean = false,
    onApproveApproval: ((AgentApprovalRequest, Boolean) -> Unit)? = null,
    onDenyApproval: ((AgentApprovalRequest) -> Unit)? = null,
    onCreateLocalNote: suspend (String, String) -> AgentToolResult = { _, _ -> AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Local notes are unavailable.") },
    onOpenWorkCenter: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var newGoal by remember { mutableStateOf("") }
    var queueBusy by remember { mutableStateOf(false) }
    var inboxFeedback by remember { mutableStateOf<String?>(null) }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }
    var noteBusy by remember { mutableStateOf(false) }
    var noteFeedback by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onOpenWorkCenter != null) {
            OutlinedButton(onClick = onOpenWorkCenter, modifier = Modifier.fillMaxWidth()) {
                Text("Work Center overview")
            }
        }
        Text("Tasks", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text(
            "Recent agent activity and interrupted work. Interrupted tasks require your review; NOUS never resumes work or reuses an old approval automatically.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        errorMessage?.let { message ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(message, Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (actionOutcomeReviews.isNotEmpty()) {
            Text("Action outcomes requiring review", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "NOUS could not confirm whether one or more consequential actions completed. Check the destination or service manually before deciding what to do next. NOUS will not retry these actions automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(actionOutcomeReviews, key = { "${it.taskId}:${it.stepId}" }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(item.toolName, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                            Text("Task reference: ${item.taskId.take(8)}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                if (item.state == AgentActionDispatchState.DISPATCH_STARTED) {
                                    "Dispatch started — completion has not been confirmed."
                                } else {
                                    "Outcome unknown — owner review required."
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                "Updated ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(item.updatedAtMillis))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        if (pendingApprovals.isNotEmpty()) {
            Text("Action approvals", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "Review the exact action, destination, cost and data sources. Nothing runs until you explicitly approve a valid request.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            pendingApprovals.forEach { request ->
                AgentApprovalReviewCard(
                    request = request,
                    ownerSessionActive = ownerSessionActive,
                    paidBudgetVerified = paidBudgetVerified,
                    onApprove = onApproveApproval?.let { callback -> { provenanceAcknowledged -> callback(request, provenanceAcknowledged) } },
                    onDeny = onDenyApproval?.let { callback -> { callback(request) } }
                )
            }
        }
        Text("Saved private notes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        if (privateNotes.isEmpty()) {
            Text("No private notes have been saved yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            privateNotes.forEach { note ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(DateFormat.getDateTimeInstance().format(Date(note.createdAtMillis)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(note.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Text("Task inbox", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(
            "Queue a request for later owner review. Background work only wakes this inbox; NOUS does not run a model or tools automatically. Review in chat only fills the composer; it never sends automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text("Private notes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(
            "Create a note in encrypted app-private storage. NOUS will pause and show the exact title and body for your approval before saving anything.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = noteTitle,
            onValueChange = { noteTitle = it.take(OwnerLocalNoteStore.MAX_TITLE_CHARS) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Note title") },
            singleLine = true
        )
        OutlinedTextField(
            value = noteBody,
            onValueChange = { noteBody = it.take(OwnerLocalNoteStore.MAX_BODY_CHARS) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Note content") },
            minLines = 3,
            maxLines = 6
        )
        Button(
            onClick = {
                val title = noteTitle.trim()
                val body = noteBody.trim()
                scope.launch {
                    noteBusy = true
                    noteFeedback = "Waiting for owner approval. Nothing is saved until you approve."
                    val result = try { onCreateLocalNote(title, body) } catch (_: Exception) {
                        AgentToolResult(AgentToolResultStatus.FAILED, "The note request could not be completed.")
                    }
                    noteBusy = false
                    if (result.status == AgentToolResultStatus.SUCCEEDED) {
                        noteTitle = ""
                        noteBody = ""
                    }
                    noteFeedback = result.message
                }
            },
            enabled = !noteBusy && noteTitle.isNotBlank() && noteBody.isNotBlank() &&
                noteTitle.length <= OwnerLocalNoteStore.MAX_TITLE_CHARS && noteBody.length <= OwnerLocalNoteStore.MAX_BODY_CHARS
        ) { Text(if (noteBusy) "Waiting for approval…" else "Request note creation") }
        noteFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }

        OutlinedTextField(
            value = newGoal,
            onValueChange = { newGoal = it.take(4_000) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Task to review") },
            minLines = 2,
            maxLines = 4
        )
        Button(
            onClick = {
                val requestedGoal = newGoal.trim()
                scope.launch {
                    queueBusy = true
                    inboxFeedback = null
                    val saved = try { onQueue(requestedGoal) } catch (_: Exception) { false }
                    queueBusy = false
                    if (saved) {
                        newGoal = ""
                        inboxFeedback = "Added to your task inbox. Open it when you're ready to review."
                    } else {
                        inboxFeedback = "The task could not be queued. Your request was not executed."
                    }
                }
            },
            enabled = !queueBusy && newGoal.isNotBlank() && newGoal.trim().length <= 4_000
        ) { Text(if (queueBusy) "Adding…" else "Add to task inbox") }
        inboxFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        if (jobs.isNotEmpty()) {
            Text("Queued requests (${jobs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(jobs, key = { it.jobId }) { job ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(job.goal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                            Text(job.status.displayLabel(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(job.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                if (job.status in setOf(AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.WAITING_FOR_OWNER, AgentJobStatus.NEEDS_REVIEW)) {
                                    OutlinedButton(onClick = { onUseGoal(job.goal) }) { Text("Review in chat") }
                                }
                                if (job.status in setOf(
                                        AgentJobStatus.QUEUED, AgentJobStatus.SCHEDULED, AgentJobStatus.WAITING_FOR_OWNER,
                                        AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.PAUSED, AgentJobStatus.NEEDS_REVIEW
                                    )
                                ) {
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            val cancelled = try { onCancelJob(job.jobId) } catch (_: Exception) { false }
                                            inboxFeedback = if (cancelled) "Task request cancelled." else "The task request could not be cancelled."
                                        }
                                    }) { Text("Cancel") }
                                } else if (job.status in setOf(
                                        AgentJobStatus.COMPLETED, AgentJobStatus.PARTIALLY_COMPLETED,
                                        AgentJobStatus.FAILED, AgentJobStatus.CANCELLED
                                    )
                                ) {
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            val removed = try { onDeleteJob(job.jobId) } catch (_: Exception) { false }
                                            inboxFeedback = if (removed) "Task request removed from history." else "The task request could not be removed."
                                        }
                                    }) { Text("Remove") }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Text("Your task inbox is empty.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Recent agent activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        when {
            loading -> Text("Loading task history…", style = MaterialTheme.typography.bodyMedium)
            tasks.isEmpty() && errorMessage == null -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No recent agent tasks", fontWeight = FontWeight.SemiBold)
                    Text("Tasks executed by NOUS will appear here with their status and verified progress. History is retained for up to seven days.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            tasks.isNotEmpty() -> LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).testTag("agent-task-history-list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tasks, key = { it.taskId }) { task ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(task.goal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                            Text(task.status.displayLabel(), style = MaterialTheme.typography.labelLarge, color = if (task.status == AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                            Text(task.progressSummary.ifBlank { "No progress summary was recorded." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${task.completedStepIds.size} verified step(s) recorded", style = MaterialTheme.typography.labelMedium)
                            Text("Updated ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(task.updatedAtMillis))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (task.status in setOf(
                                    AgentTaskCheckpointStatus.COMPLETED,
                                    AgentTaskCheckpointStatus.PARTIALLY_COMPLETED,
                                    AgentTaskCheckpointStatus.FAILED,
                                    AgentTaskCheckpointStatus.CANCELLED,
                                    AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW
                                )
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    OutlinedButton(onClick = { onDismiss(task.taskId) }) { Text("Remove from history") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


private fun AgentJobStatus.displayLabel(): String = when (this) {
    AgentJobStatus.READY_FOR_OWNER -> "Ready for owner review"
    AgentJobStatus.WAITING_FOR_OWNER -> "Waiting for owner session"
    AgentJobStatus.NEEDS_REVIEW -> "Interrupted — review required"
    else -> name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
}

private fun AgentTaskCheckpointStatus.displayLabel(): String = when (this) {
    AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW -> "Interrupted — review required"
    AgentTaskCheckpointStatus.AWAITING_APPROVAL -> "Awaiting approval"
    AgentTaskCheckpointStatus.PARTIALLY_COMPLETED -> "Partially completed"
    AgentTaskCheckpointStatus.NEEDS_USER_INPUT -> "Needs your input"
    else -> name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
}
