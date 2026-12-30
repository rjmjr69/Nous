package com.aetherai.app.agent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aetherai.app.data.A2aAgentCardPolicy
import com.aetherai.app.data.A2aDelegationReceipt
import com.aetherai.app.data.A2aRemoteJournalState
import com.aetherai.app.data.A2aRemoteTaskJournalEntry
import java.net.URI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owner-facing discovery and consent surface. Discovery is read-only; pairing and every
 * task send are separate explicit approvals. Raw task text is UI-only and is never journaled.
 */
@Composable
fun A2aAgentWorkspaceScreen(
    ownerUnlocked: Boolean,
    guestMode: Boolean,
    onDiscover: suspend (String) -> A2aAgentCardPolicy.AgentCardProfile,
    onIsPaired: (A2aAgentCardPolicy.AgentCardProfile) -> Boolean,
    onPair: (A2aAgentCardPolicy.AgentCardProfile) -> Boolean,
    onRevoke: (A2aAgentCardPolicy.AgentCardProfile) -> Boolean,
    onSubmit: suspend (A2aAgentCardPolicy.AgentCardProfile, String, Boolean) -> A2aDelegationReceipt,
    onRefresh: suspend (A2aAgentCardPolicy.AgentCardProfile, String, Boolean) -> A2aDelegationReceipt,
    onCancel: suspend (A2aAgentCardPolicy.AgentCardProfile, String, Boolean) -> A2aDelegationReceipt,
    onDismissUnknownOutcome: suspend (String) -> Boolean,
    onListTasks: () -> List<A2aRemoteTaskJournalEntry>,
    onDismissAmbiguousGroup: suspend (String, Set<String>) -> Boolean = { _, _ -> false },
    initialTaskText: String = "",
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var cardUrl by remember { mutableStateOf("https://") }
    var profile by remember { mutableStateOf<A2aAgentCardPolicy.AgentCardProfile?>(null) }
    var paired by remember { mutableStateOf(false) }
    // Chat content is sensitive owner data: do not even hydrate the draft while locked/guest.
    var taskText by remember { mutableStateOf("") }
    var didApplyInitialTaskDraft by remember { mutableStateOf(false) }
    var pairConsent by remember { mutableStateOf(false) }
    var sendConsent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var entries by remember { mutableStateOf(emptyList<A2aRemoteTaskJournalEntry>()) }
    var journalLoadFailed by remember { mutableStateOf(false) }
    var journalLoadError by remember { mutableStateOf<String?>(null) }
    val reloadJournalEntries: suspend () -> List<A2aRemoteTaskJournalEntry> = {
        try {
            withContext(Dispatchers.IO) { onListTasks() }.also {
                journalLoadFailed = false
                journalLoadError = null
            }
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: Exception) {
            journalLoadFailed = true
            journalLoadError = failure.message ?: "Remote task history could not be loaded. Existing records have not been assumed empty."
            throw failure
        }
    }

    LaunchedEffect(ownerUnlocked, guestMode) {
        if (ownerUnlocked && !guestMode) {
            if (!didApplyInitialTaskDraft) {
                taskText = A2aAgentWorkspacePolicy.initialTaskText(initialTaskText)
                didApplyInitialTaskDraft = true
            }
            entries = try {
                reloadJournalEntries()
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            entries = emptyList()
            journalLoadFailed = false
            journalLoadError = null
            profile = null
            paired = false
            taskText = ""
            pairConsent = false
            sendConsent = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("CONNECTED AGENTS", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text("Extend Jarvis safely", color = colors.onBackground, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "NOUS remains in control. External agents are untrusted collaborators; discovery never grants permission to send data or execute actions.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (!ownerUnlocked || guestMode) {
            Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh)) {
                Text(
                    "Unlock the owner session to discover, pair or delegate to external agents. Guest sessions cannot access owner agent connections.",
                    modifier = Modifier.padding(16.dp),
                    color = colors.onSurface
                )
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.24f))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1 · Discover an agent", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = cardUrl,
                        onValueChange = {
                            cardUrl = it.take(2_048)
                            profile = null
                            paired = false
                            taskText = A2aAgentWorkspacePolicy.initialTaskText(initialTaskText)
                            pairConsent = false
                            sendConsent = false
                            error = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy,
                        label = { Text("Public HTTPS Agent Card URL") },
                        singleLine = true
                    )
                    Text(
                        "Only the exact URL you enter is fetched. Redirects, private-network destinations and oversized cards are rejected.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        enabled = !busy && cardUrl.startsWith("https://", ignoreCase = true),
                        onClick = {
                            scope.launch {
                                busy = true
                                error = null
                                status = "Fetching the public Agent Card…"
                                try {
                                    val found = onDiscover(cardUrl.trim())
                                    profile = found
                                    paired = withContext(Dispatchers.IO) { onIsPaired(found) }
                                    pairConsent = false
                                    sendConsent = false
                                    taskText = A2aAgentWorkspacePolicy.initialTaskText(initialTaskText)
                                    status = "Agent Card parsed. Review identity and capabilities before pairing."
                                } catch (failure: CancellationException) {
                                    throw failure
                                } catch (failure: Exception) {
                                    error = failure.message ?: "Agent Card discovery failed."
                                    status = ""
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (busy) "Working…" else "Discover agent") }
                }
            }

            profile?.let { agent ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
                    border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.28f))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2 · Review agent identity", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(agent.name, color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Version ${agent.version}${agent.providerOrganization?.let { " · $it" }.orEmpty()}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text(agent.description, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
                        Text("Endpoint: ${originOf(agent.selectedInterface.url)}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text("Protocol: A2A ${agent.selectedInterface.protocolVersion} · ${agent.selectedInterface.protocolBinding}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text("Agent Card SHA-256", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                        SelectionContainer {
                            Text(agent.cardSha256, color = colors.onSurface, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Advertised skills", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                        agent.skills.take(8).forEach { skill ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(skill.name, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(skill.description, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (agent.signaturePresentButUnverified) {
                            Text("Warning: the Agent Card contains a signature, but NOUS has not verified it.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Pricing is not verified by the Agent Card. The agent or its provider may charge you for pairing, task submission, status checks or cancellation. NOUS does not assume this agent is free.", color = colors.tertiary, style = MaterialTheme.typography.bodySmall)
                        if (agent.requiresAuthentication) {
                            Text("This agent requires authentication. Credential setup is not available in this screen, so task sending is disabled.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                        }

                        if (!paired) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = pairConsent, enabled = !busy, onCheckedChange = { pairConsent = it })
                                Text(
                                    "I understand this agent or its provider may charge me and pricing may be unverified; I approve pairing this exact Agent Card and endpoint with NOUS.",
                                    color = colors.onSurface,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Button(
                                enabled = pairConsent && !busy,
                                onClick = {
                                    pairConsent = false
                                    scope.launch {
                                        busy = true
                                        error = null
                                        try {
                                            paired = withContext(Dispatchers.IO) { onPair(agent) }
                                            status = if (paired) "Agent paired. Sending task data still requires separate approval." else "Pairing could not be verified."
                                        } catch (failure: CancellationException) {
                                            throw failure
                                        } catch (failure: Exception) {
                                            error = failure.message ?: "Pairing failed."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (busy) "Pairing…" else "Pair this agent") }
                        } else {
                            Text("Paired to this exact Agent Card fingerprint.", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            if (initialTaskText.isNotBlank()) {
                                Text(
                                    "Your current chat draft has been copied here for review only. Nothing is sent until you approve the task below.",
                                    color = colors.tertiary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            OutlinedTextField(
                                value = taskText,
                                onValueChange = { taskText = it.take(A2aAgentWorkspacePolicy.MAX_TASK_TEXT_CHARS); sendConsent = false },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Exact task text to send") },
                                enabled = !busy,
                                minLines = 3,
                                maxLines = 6
                            )
                            Surface(color = colors.surfaceContainerHigh, shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    "Only the text shown above is sent. No chat history, attachments, contacts or location are included.",
                                    modifier = Modifier.padding(12.dp),
                                    color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = sendConsent, enabled = !busy, onCheckedChange = { sendConsent = it })
                                Text(
                                    "I understand this agent or its provider may charge me and pricing may be unverified; I approve sending only this task text to this agent now.",
                                    color = colors.onSurface,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Button(
                                enabled = !agent.requiresAuthentication && taskText.isNotBlank() && sendConsent && !busy,
                                onClick = {
                                    // Consume the one-use disclosure approval before any suspend point.
                                    sendConsent = false
                                    scope.launch {
                                        busy = true
                                        error = null
                                        try {
                                            val receipt = onSubmit(agent, taskText.trim(), true)
                                            status = "Remote task ${receipt.remoteTask.taskId} · ${receipt.remoteTask.state}. Remote completion is not independently verified."
                                            entries = reloadJournalEntries()
                                        } catch (failure: CancellationException) {
                                            entries = withContext(NonCancellable) { runCatching { reloadJournalEntries() }.getOrDefault(entries) }
                                            throw failure
                                        } catch (failure: Exception) {
                                            error = failure.message ?: "Remote task submission failed."
                                            runCatching { reloadJournalEntries() }.onSuccess { entries = it }
                                        } finally {
                                            sendConsent = false
                                            busy = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (busy) "Sending…" else "Send approved task") }
                            TextButton(
                                enabled = !busy,
                                onClick = {
                                    scope.launch {
                                        error = null
                                        busy = true
                                        try {
                                            val revoked = withContext(Dispatchers.IO) { onRevoke(agent) }
                                            if (revoked) {
                                                paired = false
                                                status = "Agent pairing revoked."
                                                taskText = ""
                                                sendConsent = false
                                            } else {
                                                error = "Pairing could not be verified as revoked."
                                            }
                                        } catch (failure: CancellationException) {
                                            throw failure
                                        } catch (failure: Exception) {
                                            error = failure.message ?: "Pairing could not be revoked."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) { Text(if (busy) "Revoking…" else "Revoke pairing") }
                        }
                    }
                }
            }

            if (status.isNotBlank()) {
                Surface(
                    color = colors.secondaryContainer.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        status,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                        color = colors.onSecondaryContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            error?.let { message ->
                Surface(
                    color = colors.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.25f))
                ) {
                    Text(
                        message,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                        color = colors.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("3 · Remote task journal", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Encrypted status metadata only. Interrupted work requires review and is never automatically replayed.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (journalLoadFailed) {
                        Text(
                            journalLoadError ?: "Remote task history could not be loaded. Existing records may still be present; NOUS is not treating this storage failure as an empty journal.",
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (entries.isEmpty()) {
                        Text("No remote tasks have been recorded.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    } else {
                        entries.forEach { entry ->
                            val remoteId = entry.remoteTaskId
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(entry.remoteTaskId ?: "Submission outcome unknown", color = colors.onSurface, fontWeight = FontWeight.Medium)
                                Text(entry.safeSummary, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(entry.state.name.replace('_', ' '), color = if (entry.state in setOf(A2aRemoteJournalState.UNKNOWN_OUTCOME, A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW)) colors.error else colors.primary, style = MaterialTheme.typography.labelSmall)
                                var taskActionConsent by remember(entry.localId, profile?.cardSha256, profile?.selectedInterface?.url) { mutableStateOf(false) }
                                val matchingAgent = profile?.let {
                                    entry.cardFingerprint == it.cardSha256 && entry.endpointOrigin == originOf(it.selectedInterface.url)
                                } == true
                                if (entry.state == A2aRemoteJournalState.IDENTITY_AMBIGUOUS) {
                                    Text(
                                        "This agent reused a task ID. NOUS disabled status and cancellation controls because it cannot safely tell which remote task this record represents. Reconcile with the agent provider.",
                                        color = colors.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                val ambiguousGroupLocalIds = entries.filter {
                                    it.state == A2aRemoteJournalState.IDENTITY_AMBIGUOUS &&
                                        it.remoteTaskId == entry.remoteTaskId &&
                                        it.cardFingerprint == entry.cardFingerprint &&
                                        it.endpointOrigin == entry.endpointOrigin
                                }.map { it.localId }.toSet()
                                if (entry.state == A2aRemoteJournalState.IDENTITY_AMBIGUOUS) {
                                    var reviewedAmbiguousGroup by remember(entry.localId, ambiguousGroupLocalIds) { mutableStateOf(false) }
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            "Paired agent: ${entry.endpointOrigin}",
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "Card fingerprint: ${entry.cardFingerprint.take(12)}…",
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "After checking this duplicate ID with the agent provider, you may remove the reviewed group from visible NOUS history. NOUS retains an encrypted quarantine for this remote identity and continues to block status and cancellation. This does not cancel or verify remote work.",
                                            color = colors.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = reviewedAmbiguousGroup,
                                                enabled = !busy,
                                                onCheckedChange = { reviewedAmbiguousGroup = it },
                                                modifier = Modifier.semantics {
                                                    contentDescription = "Acknowledge ambiguous remote task group ${entry.localId}"
                                                }
                                            )
                                            Text(
                                                "I reviewed this exact duplicate-ID group and understand removal affects visible history only.",
                                                color = colors.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        OutlinedButton(
                                            enabled = reviewedAmbiguousGroup && !busy,
                                            onClick = {
                                                reviewedAmbiguousGroup = false
                                                scope.launch {
                                                    busy = true
                                                    error = null
                                                    try {
                                                        val removed = onDismissAmbiguousGroup(entry.localId, ambiguousGroupLocalIds)
                                                        if (removed) {
                                                            entries = entries.filterNot { it.localId in ambiguousGroupLocalIds }
                                                            status = "Reviewed group removed from visible history. Its encrypted identity quarantine remains; no remote task was canceled or verified."
                                                        } else {
                                                            error = "The reviewed ambiguous task group could not be removed."
                                                        }
                                                    } catch (failure: CancellationException) {
                                                        throw failure
                                                    } catch (failure: Exception) {
                                                        error = failure.message ?: "The reviewed ambiguous task group could not be removed."
                                                    } finally {
                                                        reviewedAmbiguousGroup = false
                                                        busy = false
                                                    }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Remove reviewed ambiguous group locally")
                                        }
                                    }
                                }
                                if (matchingAgent && paired && !remoteId.isNullOrBlank() &&
                                    entry.state !in setOf(A2aRemoteJournalState.COMPLETED, A2aRemoteJournalState.CANCELED, A2aRemoteJournalState.FAILED, A2aRemoteJournalState.IDENTITY_AMBIGUOUS)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(checked = taskActionConsent, enabled = !busy, onCheckedChange = { taskActionConsent = it })
                                            Text(
                                                "I understand this agent or its provider may charge me and pricing may be unverified; I approve sending this task ID to the paired agent for one status or cancellation request.",
                                                color = colors.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(enabled = A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(ownerUnlocked, guestMode, paired, taskActionConsent, busy), onClick = {
                                            val agent = profile ?: return@TextButton
                                            taskActionConsent = false
                                            scope.launch {
                                                error = null
                                                busy = true
                                                try {
                                                    onRefresh(agent, remoteId.orEmpty(), true)
                                                    entries = withContext(Dispatchers.IO) { onListTasks() }.also { journalLoadFailed = false; journalLoadError = null }
                                                    status = "Remote task status refreshed."
                                                } catch (failure: CancellationException) {
                                                    entries = withContext(NonCancellable) { runCatching { reloadJournalEntries() }.getOrDefault(entries) }
                                                    throw failure
                                                } catch (failure: Exception) {
                                                    error = failure.message ?: "Remote status check failed."
                                                    runCatching { reloadJournalEntries() }.onSuccess { entries = it }
                                                } finally { busy = false }
                                            }
                                        }) { Text("Check status") }
                                        TextButton(enabled = A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(ownerUnlocked, guestMode, paired, taskActionConsent, busy), onClick = {
                                            val agent = profile ?: return@TextButton
                                            taskActionConsent = false
                                            scope.launch {
                                                error = null
                                                busy = true
                                                try {
                                                    onCancel(agent, remoteId.orEmpty(), true)
                                                    entries = withContext(Dispatchers.IO) { onListTasks() }.also { journalLoadFailed = false; journalLoadError = null }
                                                    status = "Remote cancellation request sent."
                                                } catch (failure: CancellationException) {
                                                    entries = withContext(NonCancellable) { runCatching { reloadJournalEntries() }.getOrDefault(entries) }
                                                    throw failure
                                                } catch (failure: Exception) {
                                                    error = failure.message ?: "Remote cancellation failed."
                                                    runCatching { reloadJournalEntries() }.onSuccess { entries = it }
                                                } finally { busy = false }
                                            }
                                        }) { Text("Cancel task") }
                                        }
                                    }
                                }
                            }
                            if (remoteId.isNullOrBlank() && entry.state in setOf(
                                    A2aRemoteJournalState.UNKNOWN_OUTCOME,
                                    A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW
                                )
                            ) {
                                var reviewedUnknownOutcome by remember(entry.localId) { mutableStateOf(false) }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "NOUS cannot query or cancel this send because the agent did not return a task ID. Its remote outcome remains unknown.",
                                        color = colors.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = reviewedUnknownOutcome,
                                            enabled = !busy,
                                            onCheckedChange = { reviewedUnknownOutcome = it },
                                            modifier = Modifier.semantics {
                                                contentDescription = "Acknowledge unknown remote outcome"
                                            }
                                        )
                                        Text(
                                            "I reviewed this unknown outcome. Removing this local record will not cancel or verify remote work.",
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    OutlinedButton(
                                        enabled = reviewedUnknownOutcome && !busy,
                                        onClick = {
                                            // Consume the explicit review acknowledgement before storage I/O.
                                            reviewedUnknownOutcome = false
                                            scope.launch {
                                                busy = true
                                                error = null
                                                try {
                                                    val removed = onDismissUnknownOutcome(entry.localId)
                                                    if (removed) {
                                                        entries = entries.filterNot { it.localId == entry.localId }
                                                        status = "Reviewed unknown-outcome record removed locally. No remote task was canceled or verified."
                                                    } else {
                                                        error = "The reviewed journal record could not be removed."
                                                    }
                                                } catch (failure: CancellationException) {
                                                    throw failure
                                                } catch (failure: Exception) {
                                                    error = failure.message ?: "The reviewed journal record could not be removed."
                                                } finally {
                                                    reviewedUnknownOutcome = false
                                                    busy = false
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Remove reviewed local record") }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun originOf(url: String): String = runCatching {
    val uri = URI(url)
    "${uri.scheme}://${uri.host}${if (uri.port == -1) "" else ":${uri.port}"}"
}.getOrDefault("")
