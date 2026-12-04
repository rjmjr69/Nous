#!/usr/bin/env python3
"""Build223: expose encrypted owner task history in the Tasks center."""
from pathlib import Path
import sys

root = Path(sys.argv[1])

def edit(rel, transform):
    path = root / rel
    if not path.is_file():
        raise SystemExit(f"Required Build223 source missing: {rel}")
    old = path.read_text()
    new = transform(old)
    if new == old:
        raise SystemExit(f"Build223 expected change was not applied: {rel}")
    path.write_text(new)
    print(f"Updated {rel}")

runtime = "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
def runtime_edit(s):
    anchor = '''    /** Dismissal deletes only the recovery note; it never retries or resumes a task. */
    fun dismissInterruptedTask(taskId: String): Boolean {
        if (!hasOwnerTaskAccess() || taskId.isBlank() || taskId.length > 128) return false
        if (checkpointStore.listInterruptedForReview().none { it.taskId == taskId }) return false
        return checkpointStore.delete(taskId)
    }
'''
    replacement = anchor + '''
    /** Owner-only history snapshot. Process recovery converts any stale active work to review-only first. */
    fun listTaskHistory(): List<AgentTaskCheckpoint> {
        if (!hasOwnerTaskAccess()) return emptyList()
        recoveryGuard.recoverOnce(checkpointStore)
        return checkpointStore.listAll().sortedByDescending { it.updatedAtMillis }
    }

    /** Removes only terminal or interrupted history entries; active work cannot be hidden or discarded. */
    fun removeTaskHistoryEntry(taskId: String): Boolean {
        if (!hasOwnerTaskAccess() || taskId.isBlank() || taskId.length > 128) return false
        val item = checkpointStore.listAll().firstOrNull { it.taskId == taskId } ?: return false
        val removable = item.status in setOf(
            AgentTaskCheckpointStatus.COMPLETED, AgentTaskCheckpointStatus.PARTIALLY_COMPLETED,
            AgentTaskCheckpointStatus.FAILED, AgentTaskCheckpointStatus.CANCELLED,
            AgentTaskCheckpointStatus.BLOCKED, AgentTaskCheckpointStatus.NEEDS_USER_INPUT,
            AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW
        )
        if (!removable) return false
        return checkpointStore.delete(taskId)
    }
'''
    if anchor not in s: raise SystemExit("Runtime dismissal anchor changed; refusing patch")
    return s.replace(anchor, replacement, 1)
edit(runtime, runtime_edit)

screen = "app/src/main/java/com/aetherai/app/agent/AgentTasksScreen.kt"
def screen_edit(s):
    s = s.replace("import androidx.compose.ui.unit.dp\n", "import androidx.compose.ui.unit.dp\nimport java.text.DateFormat\nimport java.util.Date\n")
    s = s.replace('''        Text(
            "Interrupted work is shown for review only. NOUS will not automatically resume a task or reuse an old approval.",
''','''        Text(
            "Recent agent activity and interrupted work. Interrupted tasks require your review; NOUS never resumes work or reuses an old approval automatically.",
''')
    s = s.replace('''            loading -> Text("Checking for interrupted tasks…", style = MaterialTheme.typography.bodyMedium)
            tasks.isEmpty() && errorMessage == null -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No interrupted tasks need review", fontWeight = FontWeight.SemiBold)
                    Text("New tasks will appear here only if app or process interruption leaves work requiring your review.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
''','''            loading -> Text("Loading task history…", style = MaterialTheme.typography.bodyMedium)
            tasks.isEmpty() && errorMessage == null -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No recent agent tasks", fontWeight = FontWeight.SemiBold)
                    Text("Tasks executed by NOUS will appear here with their status and verified progress. History is retained for up to seven days.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
''')
    old = '''                            Text(task.goal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                            Text(task.progressSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${task.completedStepIds.size} verified step(s) recorded", style = MaterialTheme.typography.labelMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                OutlinedButton(onClick = { onDismiss(task.taskId) }) { Text("Dismiss") }
                            }
'''
    new = '''                            Text(task.goal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                            Text(task.status.displayLabel(), style = MaterialTheme.typography.labelLarge, color = if (task.status == AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                            Text(task.progressSummary.ifBlank { "No progress summary was recorded." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${task.completedStepIds.size} verified step(s) recorded", style = MaterialTheme.typography.labelMedium)
                            Text("Updated ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(task.updatedAtMillis))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (task.status in setOf(
                                    AgentTaskCheckpointStatus.COMPLETED,
                                    AgentTaskCheckpointStatus.PARTIALLY_COMPLETED,
                                    AgentTaskCheckpointStatus.FAILED,
                                    AgentTaskCheckpointStatus.CANCELLED,
                                    AgentTaskCheckpointStatus.BLOCKED,
                                    AgentTaskCheckpointStatus.NEEDS_USER_INPUT,
                                    AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW
                                )
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    OutlinedButton(onClick = { onDismiss(task.taskId) }) { Text("Remove from history") }
                                }
                            }
'''
    if old not in s: raise SystemExit("Tasks card anchor changed; refusing patch")
    s = s.replace(old, new, 1)
    s += '''

private fun AgentTaskCheckpointStatus.displayLabel(): String = when (this) {
    AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW -> "Interrupted — review required"
    AgentTaskCheckpointStatus.AWAITING_APPROVAL -> "Awaiting approval"
    AgentTaskCheckpointStatus.PARTIALLY_COMPLETED -> "Partially completed"
    AgentTaskCheckpointStatus.NEEDS_USER_INPUT -> "Needs your input"
    else -> name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
}
'''
    return s
edit(screen, screen_edit)

activity = "app/src/main/java/com/aetherai/app/MainActivity.kt"
def activity_edit(s):
    old = "                    agentToolRuntime?.recoverInterruptedTasks().orEmpty()\n"
    if old not in s: raise SystemExit("MainActivity history load anchor missing")
    s = s.replace(old, "                    agentToolRuntime?.listTaskHistory().orEmpty()\n", 1)
    old = "                                    agentToolRuntime?.dismissInterruptedTask(taskId) == true\n"
    if old not in s: raise SystemExit("MainActivity dismiss anchor missing")
    s = s.replace(old, "                                    agentToolRuntime?.removeTaskHistoryEntry(taskId) == true\n", 1)
    s = s.replace('"The recovery note could not be dismissed. It has not been deleted."', '"The task history entry could not be removed. It has not been deleted."', 1)
    return s
edit(activity, activity_edit)

def build_edit(s):
    if 'versionCode = 222' not in s or 'versionName = "1.10.176"' not in s:
        raise SystemExit("Unexpected base version; expected Build222 / 1.10.176")
    return s.replace('versionCode = 222', 'versionCode = 223', 1).replace('versionName = "1.10.176"', 'versionName = "1.10.177"', 1)
edit("app/build.gradle.kts", build_edit)

test = root / "app/src/test/java/com/aetherai/app/agent/AgentTaskCheckpointStoreTest.kt"
t = test.read_text()
anchor = "    @Test fun dismissDeletesOnlyInterruptedRecoveryRecord() {\n"
addition = '''    @Test fun taskHistoryListsCompletedAndInterruptedRecordsNewestFirst() {
        val checkpointStore = store()
        checkpointStore.save(item("completed", AgentTaskCheckpointStatus.COMPLETED))
        now += 1_000L
        checkpointStore.save(item("running", AgentTaskCheckpointStatus.RUNNING))
        val guard = AgentTaskRecoveryGuard()
        guard.recoverOnce(checkpointStore)
        val history = checkpointStore.listAll().sortedByDescending { it.updatedAtMillis }
        assertEquals(listOf("running", "completed"), history.map { it.taskId })
        assertEquals(AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW, history.first().status)
        assertEquals(AgentTaskCheckpointStatus.COMPLETED, history.last().status)
    }

    @Test fun historyRemovalCanDeleteTerminalRecordsWithoutResumingThem() {
        val checkpointStore = store()
        checkpointStore.save(item("done", AgentTaskCheckpointStatus.COMPLETED))
        assertTrue(checkpointStore.delete("done"))
        assertTrue(checkpointStore.listAll().isEmpty())
    }

'''
if anchor not in t: raise SystemExit("Checkpoint test insertion anchor missing")
test.write_text(t.replace(anchor, addition + anchor, 1))
print("Added Build223 task-history regression coverage")
