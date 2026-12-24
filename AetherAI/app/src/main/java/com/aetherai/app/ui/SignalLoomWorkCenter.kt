package com.aetherai.app.ui

import androidx.compose.animation.animateContentSize
import com.aetherai.app.NousAetherSigil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable

/**
 * Host-owned, stateless snapshot for the Signal Loom Work Center.
 * Counts and route labels must come from app state; this screen never invents activity.
 */
data class SignalLoomWorkCenterSnapshot(
    val activeTasks: Int = 0,
    val remoteAgentActiveTasks: Int = 0,
    val remoteAgentNeedsReview: Int = 0,
    val remoteAgentCompletedTasks: Int = 0,
    val pendingApprovals: Int = 0,
    val savedNotes: Int = 0,
    val unresolvedActionOutcomes: Int = 0,
    val actualProvider: String = "Not reported yet",
    val actualModel: String = "Not reported yet",
    val routeMode: String = "Awaiting first response",
    val freeOnly: Boolean = true,
    val strictPrivacy: Boolean = false,
    val recentActivity: List<SignalLoomActivityItem> = emptyList()
)

data class SignalLoomActivityItem(
    val id: String,
    val title: String,
    val detail: String,
    val status: String,
    val updatedAtLabel: String? = null
)

enum class SignalLoomWorkCenterLayout { COMPACT, MEDIUM, EXPANDED }

object SignalLoomWorkCenterPolicy {
    const val MEDIUM_LAYOUT_MIN_WIDTH_DP = 600
    const val EXPANDED_LAYOUT_MIN_WIDTH_DP = 840
    const val MAX_CONTENT_WIDTH_DP = 1_440
    const val COMPACT_HEIGHT_MAX_DP = 480

    fun isCompactHeight(heightDp: Int): Boolean = heightDp < COMPACT_HEIGHT_MAX_DP

    fun shouldPrioritizeOwnerControl(
        heightDp: Int,
        unresolvedActionOutcomes: Int,
        pendingApprovals: Int
    ): Boolean = isCompactHeight(heightDp) &&
        (unresolvedActionOutcomes > 0 || pendingApprovals > 0)

    fun layoutForWidth(widthDp: Int): SignalLoomWorkCenterLayout = when {
        widthDp >= EXPANDED_LAYOUT_MIN_WIDTH_DP -> SignalLoomWorkCenterLayout.EXPANDED
        widthDp >= MEDIUM_LAYOUT_MIN_WIDTH_DP -> SignalLoomWorkCenterLayout.MEDIUM
        else -> SignalLoomWorkCenterLayout.COMPACT
    }

    /** Number of quick-access columns; based on the app window, not the physical device. */
    fun columnsForWidth(widthDp: Int): Int = when (layoutForWidth(widthDp)) {
        SignalLoomWorkCenterLayout.COMPACT -> 1
        SignalLoomWorkCenterLayout.MEDIUM -> 2
        SignalLoomWorkCenterLayout.EXPANDED -> 4
    }

    /** Hides every owner-scoped field unless the active session is the unlocked owner. */
    fun forOwnerSession(
        snapshot: SignalLoomWorkCenterSnapshot,
        ownerUnlocked: Boolean,
        guestMode: Boolean
    ): SignalLoomWorkCenterSnapshot =
        if (ownerUnlocked && !guestMode) snapshot else SignalLoomWorkCenterSnapshot()

    fun activityStatusLabel(status: String): String = when (status.uppercase()) {
        "QUEUED" -> "Queued"
        "SCHEDULED" -> "Scheduled"
        "WAITING_FOR_OWNER" -> "Waiting for your approval"
        "READY_FOR_OWNER" -> "Ready for your review"
        "RUNNING" -> "In progress"
        "PAUSED" -> "Paused"
        "NEEDS_REVIEW" -> "Needs review"
        "COMPLETED" -> "Completed"
        "FAILED" -> "Failed"
        "CANCELLED" -> "Cancelled"
        else -> status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }.ifBlank { "Status unavailable" }
    }

    fun isAttentionStatus(status: String): Boolean =
        status.uppercase() in setOf("FAILED", "NEEDS_REVIEW", "WAITING_FOR_OWNER", "READY_FOR_OWNER")

    fun privacyDisclosure(strictPrivacy: Boolean): String =
        if (!strictPrivacy) {
            "Route details are shown only when returned by the serving provider."
        } else {
            "NOUS requests ZDR and denies data collection. Account-level ZDR-only settings are not verified; Safety Retention may remain available. ZDR covers inference routing, not external tools, and OpenRouter documents narrow CSAM and legal-preservation exceptions."
        }
}

/**
 * Build295 visual foundation. Callbacks are explicit and data is state-hoisted by the host.
 * Width is measured locally so this component behaves correctly inside split-screen/panes.
 */
@Composable
fun SignalLoomWorkCenter(
    snapshot: SignalLoomWorkCenterSnapshot,
    onNewChat: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenAgents: () -> Unit,
    onOpenResearch: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenApprovals: () -> Unit,
    onOpenNotes: () -> Unit,
    modifier: Modifier = Modifier,
    remoteJournalUnavailable: Boolean = false,
    onRetryRemoteJournal: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layout = SignalLoomWorkCenterPolicy.layoutForWidth(maxWidth.value.toInt())
        val compact = layout == SignalLoomWorkCenterLayout.COMPACT
        val hasOwnerContent = snapshot.unresolvedActionOutcomes > 0 || snapshot.pendingApprovals > 0 || snapshot.savedNotes > 0
        val prioritizeOwnerControl = SignalLoomWorkCenterPolicy.shouldPrioritizeOwnerControl(
            heightDp = maxHeight.value.toInt(),
            unresolvedActionOutcomes = snapshot.unresolvedActionOutcomes,
            pendingApprovals = snapshot.pendingApprovals
        )
        Column(
            modifier = Modifier
                .widthIn(max = SignalLoomWorkCenterPolicy.MAX_CONTENT_WIDTH_DP.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = when (layout) {
                        SignalLoomWorkCenterLayout.COMPACT -> 16.dp
                        SignalLoomWorkCenterLayout.MEDIUM -> 24.dp
                        SignalLoomWorkCenterLayout.EXPANDED -> 32.dp
                    },
                    vertical = 20.dp
                )
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "SIGNAL LOOM  /  WORKSPACE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Your work, in one place",
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "A clear view of tasks, approvals, research and the model serving your conversations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }

            if (remoteJournalUnavailable) {
                Surface(
                    color = colors.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Remote task history is unavailable. Existing agent work may still be active or need review. NOUS has not treated this storage/recovery failure as an empty journal.",
                            color = colors.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onRetryRemoteJournal) { Text("Retry history") }
                            OutlinedButton(onClick = onOpenAgents) { Text("Manage agents") }
                        }
                    }
                }
            }

            if (hasOwnerContent && prioritizeOwnerControl) {
                WorkCenterOwnerControlSection(
                    snapshot = snapshot,
                    onOpenTasks = onOpenTasks,
                    onOpenApprovals = onOpenApprovals,
                    onOpenNotes = onOpenNotes
                )
            }

            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    WorkCenterOverviewCard(snapshot, Modifier.weight(1f))
                    WorkCenterRouteCard(snapshot, Modifier.weight(1f))
                }
            } else {
                WorkCenterOverviewCard(snapshot, Modifier.fillMaxWidth())
                WorkCenterRouteCard(snapshot, Modifier.fillMaxWidth())
            }

            JarvisExecutionCard(
                snapshot = snapshot,
                onOpenTasks = onOpenTasks,
                onOpenAgents = onOpenAgents,
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading("QUICK ACCESS", "Jump straight into a workspace")
                when (layout) {
                    SignalLoomWorkCenterLayout.COMPACT -> {
                        WorkCenterAction("New chat", "Start a conversation", onNewChat, Modifier.fillMaxWidth())
                        WorkCenterAction("Tasks", "See active work", onOpenTasks, Modifier.fillMaxWidth())
                        WorkCenterAction("Research", "Open your workspace", onOpenResearch, Modifier.fillMaxWidth())
                        WorkCenterAction("Models", "Inspect capabilities", onOpenModels, Modifier.fillMaxWidth())
                    }
                    SignalLoomWorkCenterLayout.MEDIUM -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                WorkCenterAction("New chat", "Start a conversation", onNewChat, Modifier.weight(1f))
                                WorkCenterAction("Tasks", "See active work", onOpenTasks, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                WorkCenterAction("Research", "Open your workspace", onOpenResearch, Modifier.weight(1f))
                                WorkCenterAction("Models", "Inspect capabilities", onOpenModels, Modifier.weight(1f))
                            }
                        }
                    }
                    SignalLoomWorkCenterLayout.EXPANDED -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            WorkCenterAction("New chat", "Start a conversation", onNewChat, Modifier.weight(1f))
                            WorkCenterAction("Tasks", "See active work", onOpenTasks, Modifier.weight(1f))
                            WorkCenterAction("Research", "Open your workspace", onOpenResearch, Modifier.weight(1f))
                            WorkCenterAction("Models", "Inspect capabilities", onOpenModels, Modifier.weight(1f))
                        }
                    }
                }
            }

            if (hasOwnerContent && !prioritizeOwnerControl) {
                WorkCenterOwnerControlSection(
                    snapshot = snapshot,
                    onOpenTasks = onOpenTasks,
                    onOpenApprovals = onOpenApprovals,
                    onOpenNotes = onOpenNotes
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading("RECENT ACTIVITY", "Only activity supplied by the host is shown")
                if (snapshot.recentActivity.isEmpty()) {
                    WorkCenterQuietState(
                        title = "Your workspace is ready",
                        detail = "Completed research, task checkpoints and saved work will appear here when available.",
                        actionLabel = "Start a chat",
                        onAction = onNewChat
                    )
                } else {
                    snapshot.recentActivity.take(6).forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(item.title, color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                                Text(item.detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (SignalLoomWorkCenterPolicy.isAttentionStatus(item.status)) colors.tertiaryContainer else colors.secondaryContainer,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            SignalLoomWorkCenterPolicy.activityStatusLabel(item.status),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            color = if (SignalLoomWorkCenterPolicy.isAttentionStatus(item.status)) colors.onTertiaryContainer else colors.onSecondaryContainer,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    item.updatedAtLabel?.takeIf { it.isNotBlank() }?.let { timestamp ->
                                        Text(
                                            "Updated $timestamp",
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WorkCenterOwnerControlSection(
    snapshot: SignalLoomWorkCenterSnapshot,
    onOpenTasks: () -> Unit,
    onOpenApprovals: () -> Unit,
    onOpenNotes: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeading("OWNER CONTROL", "Review before anything consequential happens")
        if (snapshot.unresolvedActionOutcomes > 0) {
            Card(
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = "${snapshot.unresolvedActionOutcomes} consequential action outcomes require owner review"
                },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${snapshot.unresolvedActionOutcomes} action outcome${if (snapshot.unresolvedActionOutcomes == 1) "" else "s"} need review",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "A consequential action may have reached its destination. Check the service manually before taking further action; NOUS will not retry it automatically.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onOpenTasks) { Text("Review action outcomes") }
                }
            }
        }
        if (snapshot.pendingApprovals > 0) {
            Card(
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = "${snapshot.pendingApprovals} owner approvals waiting for review"
                },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${snapshot.pendingApprovals} approval${if (snapshot.pendingApprovals == 1) "" else "s"} waiting",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Review the exact action and its details before NOUS proceeds.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onOpenApprovals) { Text("Review approvals") }
                }
            }
        } else if (snapshot.unresolvedActionOutcomes == 0) {
            WorkCenterQuietState(
                title = "No pending approvals",
                detail = "Actions that require your permission will appear here for review.",
                actionLabel = "Open approval center",
                onAction = onOpenApprovals
            )
        }
        if (snapshot.savedNotes > 0) {
            WorkCenterQuietState(
                title = "${snapshot.savedNotes} private note${if (snapshot.savedNotes == 1) "" else "s"}",
                detail = "Stored in the encrypted owner-only notes area.",
                actionLabel = "Open private notes",
                onAction = onOpenNotes
            )
        }
    }
}

@Composable
private fun WorkCenterOverviewCard(
    snapshot: SignalLoomWorkCenterSnapshot,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("TODAY AT A GLANCE", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text("Your workspace pulse", color = colors.onSurface, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkCenterMetric("Active tasks", snapshot.activeTasks.coerceAtLeast(0).toString(), Modifier.weight(1f))
                WorkCenterMetric("Approvals", snapshot.pendingApprovals.coerceAtLeast(0).toString(), Modifier.weight(1f))
                WorkCenterMetric("Private notes", snapshot.savedNotes.coerceAtLeast(0).toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WorkCenterRouteCard(
    snapshot: SignalLoomWorkCenterSnapshot,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("LIVE MODEL ROUTE", color = colors.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(
                snapshot.actualProvider,
                color = colors.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                snapshot.actualModel,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(snapshot.routeMode, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkCenterPolicyChip(if (snapshot.freeOnly) "FREE ONLY" else "FREE ONLY OFF")
                WorkCenterPolicyChip(if (snapshot.strictPrivacy) "ZDR REQUESTED" else "STANDARD PRIVACY")
            }
            Text(
                SignalLoomWorkCenterPolicy.privacyDisclosure(snapshot.strictPrivacy),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun WorkCenterMetric(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label: $value"
        },
        color = colors.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, color = colors.onSurface, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 2)
        }
    }
}

@Composable
private fun WorkCenterAction(
    title: String,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier
            .sizeIn(minHeight = 56.dp)
            .clickable(
                onClickLabel = "Open $title",
                role = Role.Button,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "$title. $detail"
            },
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            val icon = when (title) {
                "New chat" -> Icons.Default.Chat
                "Tasks" -> Icons.Default.List
                "Research" -> Icons.Default.Search
                else -> Icons.Default.Settings
            }
            Surface(
                color = colors.primaryContainer,
                shape = RoundedCornerShape(11.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.padding(9.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = colors.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun WorkCenterQuietState(
    title: String,
    detail: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = colors.onSurface, fontWeight = FontWeight.SemiBold)
            Text(detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
private fun WorkCenterPolicyChip(label: String) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.secondaryContainer, shape = RoundedCornerShape(999.dp)) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = colors.onSecondaryContainer,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SectionHeading(kicker: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(kicker, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Text(
            title,
            modifier = Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}




/**
 * Compact Jarvis execution surface. Every number is sourced from the host snapshot;
 * remote delegation is clearly described as owner-gated and is not represented as live
 * until the host supplies a real remote-task count.
 */
@Composable
private fun JarvisExecutionCard(
    snapshot: SignalLoomWorkCenterSnapshot,
    onOpenTasks: () -> Unit,
    onOpenAgents: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            colors.primary.copy(alpha = 0.12f),
                            colors.tertiary.copy(alpha = 0.07f),
                            colors.surfaceContainerHigh
                        )
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NousAetherSigil(
                    size = 46.dp,
                    accent = colors.primary,
                    secondary = colors.tertiary,
                    animated = false
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "JARVIS EXECUTION",
                        color = colors.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "One request. The right capability.",
                        color = colors.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            val status = when {
                snapshot.remoteAgentNeedsReview > 0 ->
                    "${snapshot.remoteAgentNeedsReview} remote task(s) need owner review"
                snapshot.unresolvedActionOutcomes > 0 ->
                    "${snapshot.unresolvedActionOutcomes} action outcome(s) need your review"
                snapshot.pendingApprovals > 0 ->
                    "${snapshot.pendingApprovals} action approval(s) waiting"
                snapshot.activeTasks + snapshot.remoteAgentActiveTasks > 0 ->
                    "${snapshot.activeTasks + snapshot.remoteAgentActiveTasks} task(s) currently active"
                else -> "Ready for your next task"
            }
            Text(status, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
            if (snapshot.remoteAgentActiveTasks + snapshot.remoteAgentNeedsReview + snapshot.remoteAgentCompletedTasks > 0) {
                Text(
                    "Remote agents: ${snapshot.remoteAgentActiveTasks} active · ${snapshot.remoteAgentNeedsReview} need review · ${snapshot.remoteAgentCompletedTasks} completed",
                    color = colors.primary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                "Local actions use the approved capability bridge. External-agent delegation requires owner pairing and fresh approval before any task data leaves this device.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenTasks, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.List, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tasks")
                }
                Button(onClick = onOpenAgents, modifier = Modifier.weight(1f)) {
                    Text("Manage agents")
                }
            }
        }
    }
}
