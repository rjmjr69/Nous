package com.aetherai.app.agent

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.UUID

/**
 * Owner-local research workspace records. These are records and plans only:
 * they do not fetch URLs, execute generated code, install modules, or authorize actions.
 */
enum class ResearchProjectStatus { ACTIVE, PAUSED, COMPLETED }
enum class ResearchTaskStatus { BACKLOG, READY, IN_PROGRESS, BLOCKED, COMPLETED, CANCELLED }
enum class ResearchEvidenceKind { OFFICIAL_DOCUMENTATION, OPEN_SOURCE_PROJECT, ARTICLE, API_REFERENCE, OTHER }
enum class ResearchEvidenceStatus { UNREVIEWED, REVIEWED, CONFLICTED, OUTDATED }

data class ResearchProject(
    val id: String,
    val title: String,
    val description: String = "",
    val status: ResearchProjectStatus = ResearchProjectStatus.ACTIVE,
    val createdAtMillis: Long,
    val updatedAtMillis: Long = createdAtMillis
)

data class ResearchTask(
    val id: String,
    val projectId: String,
    val title: String,
    val objective: String = "",
    val acceptanceCriteria: List<String> = emptyList(),
    val status: ResearchTaskStatus = ResearchTaskStatus.BACKLOG,
    val createdAtMillis: Long,
    val updatedAtMillis: Long = createdAtMillis
)

data class ResearchEvidence(
    val id: String,
    val projectId: String,
    val title: String,
    val url: String,
    val kind: ResearchEvidenceKind = ResearchEvidenceKind.OTHER,
    val notes: String = "",
    val status: ResearchEvidenceStatus = ResearchEvidenceStatus.UNREVIEWED,
    val capturedAtMillis: Long
)

data class ResearchWorkspaceSnapshot(
    val projects: List<ResearchProject> = emptyList(),
    val tasks: List<ResearchTask> = emptyList(),
    val evidence: List<ResearchEvidence> = emptyList(),
    val schemaVersion: Int = 1
)

/** Deterministic validation and bounded-data rules shared by UI, store and tests. */
object ResearchWorkspacePolicy {
    const val MAX_PROJECTS = 50
    const val MAX_TASKS = 300
    const val MAX_EVIDENCE = 500
    const val MAX_TITLE_LENGTH = 160
    const val MAX_DESCRIPTION_LENGTH = 2_000
    const val MAX_URL_LENGTH = 2_048
    const val MAX_NOTES_LENGTH = 1_200

    fun cleanText(value: String, maxLength: Int): String =
        value.trim().replace("\u0000", "").take(maxLength)

    fun validateProject(title: String, description: String): String? {
        if (cleanText(title, MAX_TITLE_LENGTH).isBlank()) return "Project title is required."
        if (description.length > MAX_DESCRIPTION_LENGTH * 4) return "Project description is too long."
        return null
    }

    fun validateTask(projectId: String, title: String, objective: String, criteria: List<String>): String? {
        if (projectId.isBlank()) return "Choose a project first."
        if (cleanText(title, MAX_TITLE_LENGTH).isBlank()) return "Task title is required."
        if (objective.length > MAX_DESCRIPTION_LENGTH * 4) return "Task objective is too long."
        if (criteria.size > 12 || criteria.any { it.length > 500 }) return "Acceptance criteria exceed the workspace limits."
        return null
    }

    fun validateEvidence(projectId: String, title: String, url: String, notes: String): String? {
        if (projectId.isBlank()) return "Choose a project first."
        if (cleanText(title, MAX_TITLE_LENGTH).isBlank()) return "Source title is required."
        if (url.length > MAX_URL_LENGTH) return "Source URL is too long."
        if (!isAllowedEvidenceUrl(url)) return "Use a valid public HTTP or HTTPS source URL."
        if (notes.length > MAX_NOTES_LENGTH * 4) return "Source notes are too long."
        return null
    }

    fun isAllowedEvidenceUrl(value: String): Boolean = runCatching {
        val uri = URI(value.trim())
        val scheme = uri.scheme?.lowercase()
        (scheme == "https" || scheme == "http") &&
            !uri.host.isNullOrBlank() && uri.userInfo == null
    }.getOrDefault(false)

    fun normalize(snapshot: ResearchWorkspaceSnapshot): ResearchWorkspaceSnapshot {
        val projects = snapshot.projects.asSequence()
            .filter { it.id.isNotBlank() && cleanText(it.title, MAX_TITLE_LENGTH).isNotBlank() }
            .take(MAX_PROJECTS)
            .map { it.copy(
                title = cleanText(it.title, MAX_TITLE_LENGTH),
                description = cleanText(it.description, MAX_DESCRIPTION_LENGTH)
            ) }.toList()
        val ids = projects.mapTo(hashSetOf()) { it.id }
        val tasks = snapshot.tasks.asSequence()
            .filter { it.id.isNotBlank() && it.projectId in ids && cleanText(it.title, MAX_TITLE_LENGTH).isNotBlank() }
            .take(MAX_TASKS)
            .map { it.copy(
                title = cleanText(it.title, MAX_TITLE_LENGTH),
                objective = cleanText(it.objective, MAX_DESCRIPTION_LENGTH),
                acceptanceCriteria = it.acceptanceCriteria.asSequence()
                    .map { criterion -> cleanText(criterion, 240) }
                    .filter { criterion -> criterion.isNotBlank() }
                    .take(12).toList()
            ) }.toList()
        val evidence = snapshot.evidence.asSequence()
            .filter { it.id.isNotBlank() && it.projectId in ids && cleanText(it.title, MAX_TITLE_LENGTH).isNotBlank() && isAllowedEvidenceUrl(it.url) }
            .take(MAX_EVIDENCE)
            .map { it.copy(
                title = cleanText(it.title, MAX_TITLE_LENGTH),
                url = it.url.trim().take(MAX_URL_LENGTH),
                notes = cleanText(it.notes, MAX_NOTES_LENGTH)
            ) }.toList()
        return ResearchWorkspaceSnapshot(projects, tasks, evidence, schemaVersion = 1)
    }

    fun newId(): String = UUID.randomUUID().toString()
}

/** Local-only persistence using the app's existing SharedPreferences/JSON pattern. */
class ResearchWorkspaceStore(private val preferences: SharedPreferences) {
    fun load(): ResearchWorkspaceSnapshot {
        val raw = preferences.getString(KEY_SNAPSHOT, null) ?: return ResearchWorkspaceSnapshot()
        val parsed = runCatching { decode(JSONObject(raw)) }.getOrNull() ?: return ResearchWorkspaceSnapshot()
        return ResearchWorkspacePolicy.normalize(parsed)
    }

    fun save(snapshot: ResearchWorkspaceSnapshot) {
        val safe = ResearchWorkspacePolicy.normalize(snapshot)
        preferences.edit().putString(KEY_SNAPSHOT, encode(safe).toString()).apply()
    }

    private fun encode(snapshot: ResearchWorkspaceSnapshot): JSONObject = JSONObject().apply {
        put("schemaVersion", 1)
        put("projects", JSONArray().apply {
            snapshot.projects.forEach { p -> put(JSONObject()
                .put("id", p.id).put("title", p.title).put("description", p.description)
                .put("status", p.status.name).put("createdAt", p.createdAtMillis).put("updatedAt", p.updatedAtMillis)) }
        })
        put("tasks", JSONArray().apply {
            snapshot.tasks.forEach { t -> put(JSONObject()
                .put("id", t.id).put("projectId", t.projectId).put("title", t.title)
                .put("objective", t.objective).put("criteria", JSONArray(t.acceptanceCriteria))
                .put("status", t.status.name).put("createdAt", t.createdAtMillis).put("updatedAt", t.updatedAtMillis)) }
        })
        put("evidence", JSONArray().apply {
            snapshot.evidence.forEach { e -> put(JSONObject()
                .put("id", e.id).put("projectId", e.projectId).put("title", e.title)
                .put("url", e.url).put("kind", e.kind.name).put("notes", e.notes)
                .put("status", e.status.name).put("capturedAt", e.capturedAtMillis)) }
        })
    }

    private fun decode(root: JSONObject): ResearchWorkspaceSnapshot {
        fun <T : Enum<T>> enumValue(type: Class<T>, raw: String, fallback: T): T =
            runCatching { java.lang.Enum.valueOf(type, raw) }.getOrDefault(fallback)
        val projectsJson = root.optJSONArray("projects") ?: JSONArray()
        val tasksJson = root.optJSONArray("tasks") ?: JSONArray()
        val evidenceJson = root.optJSONArray("evidence") ?: JSONArray()
        val projects = (0 until projectsJson.length()).mapNotNull { i ->
            val o = projectsJson.optJSONObject(i) ?: return@mapNotNull null
            val now = System.currentTimeMillis()
            ResearchProject(
                id = o.optString("id"), title = o.optString("title"), description = o.optString("description"),
                status = enumValue(ResearchProjectStatus::class.java, o.optString("status"), ResearchProjectStatus.ACTIVE),
                createdAtMillis = o.optLong("createdAt", now), updatedAtMillis = o.optLong("updatedAt", now)
            )
        }
        val tasks = (0 until tasksJson.length()).mapNotNull { i ->
            val o = tasksJson.optJSONObject(i) ?: return@mapNotNull null
            val criteria = o.optJSONArray("criteria") ?: JSONArray()
            ResearchTask(
                id = o.optString("id"), projectId = o.optString("projectId"), title = o.optString("title"),
                objective = o.optString("objective"),
                acceptanceCriteria = (0 until criteria.length()).mapNotNull { n -> criteria.optString(n).takeIf { it.isNotBlank() } },
                status = enumValue(ResearchTaskStatus::class.java, o.optString("status"), ResearchTaskStatus.BACKLOG),
                createdAtMillis = o.optLong("createdAt"), updatedAtMillis = o.optLong("updatedAt")
            )
        }
        val evidence = (0 until evidenceJson.length()).mapNotNull { i ->
            val o = evidenceJson.optJSONObject(i) ?: return@mapNotNull null
            ResearchEvidence(
                id = o.optString("id"), projectId = o.optString("projectId"), title = o.optString("title"),
                url = o.optString("url"),
                kind = enumValue(ResearchEvidenceKind::class.java, o.optString("kind"), ResearchEvidenceKind.OTHER),
                notes = o.optString("notes"),
                status = enumValue(ResearchEvidenceStatus::class.java, o.optString("status"), ResearchEvidenceStatus.UNREVIEWED),
                capturedAtMillis = o.optLong("capturedAt")
            )
        }
        return ResearchWorkspaceSnapshot(projects, tasks, evidence, root.optInt("schemaVersion", 1))
    }

    companion object { private const val KEY_SNAPSHOT = "research_workspace_snapshot_v1" }
}
