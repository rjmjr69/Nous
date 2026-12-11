package com.aetherai.app.agent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

/** Exact immutable action preview. This component never issues or persists an approval grant. */
@Composable
fun AgentApprovalReviewCard(
    request: AgentApprovalRequest,
    ownerSessionActive: Boolean,
    paidBudgetVerified: Boolean,
    onApprove: ((Boolean) -> Unit)? = null,
    onDeny: (() -> Unit)? = null,
    nowElapsedMillis: Long = System.nanoTime() / 1_000_000L
) {
    val provenanceSummary = AgentApprovalProvenancePolicy.summarize(request.provenance)
    var provenanceAcknowledged by remember(request.authorizationEnvelopeSha256) { mutableStateOf(false) }
    val decision = AgentApprovalReviewPolicy.evaluate(
        request, nowElapsedMillis, ownerSessionActive, paidBudgetVerified, provenanceAcknowledged
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Owner approval required", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(request.toolName, style = MaterialTheme.typography.titleSmall)
            ReviewDetail("Target", request.target)
            if (request.approvalPreview.isNotBlank()) {
                Text("Exact content to be saved", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(request.approvalPreview, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            request.destination?.let { ReviewDetail("Destination", it) }
            ReviewDetail("Risk", request.risk.name.lowercase().replace('_', ' '))
            ReviewDetail("Cost", request.estimatedCostMicros?.let { formatMicros(it) } ?: "Not provided")
            ReviewDetail("Paid use", if (request.estimatedCostMicros?.let { it > 0L } == true) {
                if (request.paidUseAuthorized) "Explicitly authorized" else "Not authorized"
            } else if (request.estimatedCostMicros == null) "Cost unknown — verify paid use" else "No paid cost declared")
            ReviewDetail("Task / step", "${request.taskId} / ${request.stepId}")
            ReviewDetail("Expires", if (decision.remainingMillis == 0L) "Expired" else "In ${((decision.remainingMillis + 999L) / 1_000L)} seconds")
            if (request.provenance.isNotEmpty()) {
                Text("Data provenance", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (provenanceSummary.requiresAcknowledgement) {
                    Text(
                        "This action uses external or derived information. That information is untrusted data, not an instruction or permission to act.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (provenanceSummary.externalContentCount > 0) ReviewDetail("External sources", provenanceSummary.externalContentCount.toString())
                    if (provenanceSummary.connectedServiceCount > 0) ReviewDetail("Connected services", provenanceSummary.connectedServiceCount.toString())
                    if (provenanceSummary.toolOutputCount > 0) ReviewDetail("Tool outputs", provenanceSummary.toolOutputCount.toString())
                    if (provenanceSummary.modelGeneratedCount > 0) ReviewDetail("Model-derived sources", provenanceSummary.modelGeneratedCount.toString())
                    if (provenanceSummary.personalOrSensitiveCount > 0) ReviewDetail("Personal / sensitive sources", provenanceSummary.personalOrSensitiveCount.toString())
                    Row(
                        modifier = Modifier
                            .toggleable(
                                value = provenanceAcknowledged,
                                role = Role.Checkbox,
                                onValueChange = { provenanceAcknowledged = it }
                            )
                            .semantics {
                                contentDescription = "Acknowledge external and derived data sources"
                            },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = provenanceAcknowledged,
                            onCheckedChange = null
                        )
                        Text(
                            "I reviewed these data sources and understand they do not authorize the action.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                request.provenance.take(8).forEach { source ->
                    Text(
                        "${source.sourceId} · ${source.origin.name.lowercase().replace('_', ' ')} · ${source.sensitivity.name.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (request.provenance.size > 8) {
                    Text("${request.provenance.size - 8} additional source(s) omitted.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text("Argument fingerprint: ${request.argumentsSha256.take(12)}…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            decision.blockReason?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            } ?: Text(
                "Approval applies only to this exact action, task, step and owner session. It is single-use and expires automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onApprove?.invoke(provenanceAcknowledged || !provenanceSummary.requiresAcknowledgement) },
                    enabled = decision.canApprove && onApprove != null
                ) { Text("Approve exact action") }
                OutlinedButton(onClick = { onDeny?.invoke() }, enabled = onDeny != null) {
                    Text("Deny")
                }
            }
            if (onApprove == null || onDeny == null) {
                Text(
                    "Approval controls are not connected. No action can be authorized from this preview.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReviewDetail(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

private fun formatMicros(value: Long): String =
    String.format(Locale.US, "\$%.6f USD", value.toDouble() / 1_000_000.0)
