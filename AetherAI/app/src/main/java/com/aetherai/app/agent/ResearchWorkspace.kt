package com.aetherai.app.agent

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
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
enum class ResearchRetrievalState { NOT_FETCHED, SUCCEEDED, PARTIAL, FAILED }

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
    val capturedAtMillis: Long,
    val retrievedAtMillis: Long? = null,
    val retrievedUrl: String = "",
    val retrievedTitle: String = "",
    val retrievedExcerpt: String = "",
    val contentSha256: String = "",
    val retrievalState: ResearchRetrievalState = ResearchRetrievalState.NOT_FETCHED
)

data class ResearchWorkspaceSnapshot(
    val projects: List<ResearchProject> = emptyList(),
    val tasks: List<ResearchTask> = emptyList(),
    val evidence: List<ResearchEvidence> = emptyList(),
    val schemaVersion: Int = 2
)

/**
 * Deterministic validation and bounded-data rules shared by UI, store and tests.
 * Retrieved excerpts preserve boundary whitespace; their digest is recomputed from the
 * exact bounded UTF-8 bytes persisted and displayed, never from a pre-normalized value.
 */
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

    /** Preserve excerpt bytes, including boundary whitespace, while removing unsafe controls. */
    private fun cleanExcerpt(value: String, maxLength: Int): String =
        value.filter { character ->
            character == '\n' || character == '\r' || character == '\t' ||
                !java.lang.Character.isISOControl(character)
        }.take(maxLength)

    private fun sha256Hex(value: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }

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
            .map { evidence ->
                val excerpt = cleanExcerpt(evidence.retrievedExcerpt, 2_000)
                evidence.copy(
                    title = cleanText(evidence.title, MAX_TITLE_LENGTH),
                    url = evidence.url.trim().take(MAX_URL_LENGTH),
                    notes = cleanText(evidence.notes, MAX_NOTES_LENGTH),
                    retrievedUrl = if (evidence.retrievedUrl.isBlank() || isAllowedEvidenceUrl(evidence.retrievedUrl)) evidence.retrievedUrl.trim().take(MAX_URL_LENGTH) else "",
                    retrievedTitle = cleanText(evidence.retrievedTitle, MAX_TITLE_LENGTH),
                    retrievedExcerpt = excerpt,
                    // Hash the exact normalized/truncated bytes that are stored and shown.
                    contentSha256 = if (excerpt.isBlank()) "" else sha256Hex(excerpt)
                )
            }.toList()
        return ResearchWorkspaceSnapshot(projects, tasks, evidence, schemaVersion = 2)
    }

    fun newId(): String = UUID.randomUUID().toString()
}

enum class ResearchWorkspaceLoadStatus {
    EMPTY, ENCRYPTED, MIGRATED, MIGRATION_FAILED, SAVE_FAILED, CORRUPT_ENCRYPTED, CORRUPT_LEGACY
}

data class ResearchWorkspaceLoadResult(
    val snapshot: ResearchWorkspaceSnapshot,
    val status: ResearchWorkspaceLoadStatus
)

class SecureResearchWorkspaceCipher(context: Context) : AgentTaskCheckpointCipher {
    private val appContext = context.applicationContext
    override fun encrypt(plaintext: String): String =
        SecureKeyVault.encryptLocalData(appContext, PURPOSE, plaintext)
    override fun decrypt(ciphertext: String): String =
        SecureKeyVault.decryptLocalData(appContext, PURPOSE, ciphertext)
    companion object { private const val PURPOSE = "research_workspace_v2" }
}

/** Owner-local encrypted workspace with atomic migration from the Build207/208 plaintext key. */
class ResearchWorkspaceStore(
    private val preferences: SharedPreferences,
    private val cipher: AgentTaskCheckpointCipher
) {
    @Volatile var lastLoadStatus: ResearchWorkspaceLoadStatus = ResearchWorkspaceLoadStatus.EMPTY
        private set

    @Synchronized
    fun load(): ResearchWorkspaceSnapshot = loadResult().snapshot

    @Synchronized
    fun loadResult(): ResearchWorkspaceLoadResult {
        if (preferences.contains(KEY_ENCRYPTED)) {
            val encrypted = preferences.getString(KEY_ENCRYPTED, null)
            if (encrypted.isNullOrBlank()) return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED)
            if (encrypted.length > MAX_CIPHERTEXT_CHARS) return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED)
            val plaintext = runCatching { cipher.decrypt(encrypted) }.getOrNull()
                ?: return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED)
            if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
                return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED)
            }
            val parsed = runCatching { decode(JSONObject(plaintext)) }.getOrNull()
                ?: return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED)
            return result(ResearchWorkspacePolicy.normalize(parsed), ResearchWorkspaceLoadStatus.ENCRYPTED)
        }

        val legacy = preferences.getString(KEY_LEGACY, null)
            ?: return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.EMPTY)
        if (legacy.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_LEGACY)
        }
        val parsed = runCatching { decode(JSONObject(legacy)) }.getOrNull()
            ?: return result(ResearchWorkspaceSnapshot(), ResearchWorkspaceLoadStatus.CORRUPT_LEGACY)
        val normalized = ResearchWorkspacePolicy.normalize(parsed)
        val encryptedLegacy = runCatching { cipher.encrypt(encode(normalized).toString()) }.getOrNull()
            ?: return result(normalized, ResearchWorkspaceLoadStatus.MIGRATION_FAILED)
        if (encryptedLegacy.length > MAX_CIPHERTEXT_CHARS) {
            return result(normalized, ResearchWorkspaceLoadStatus.MIGRATION_FAILED)
        }
        val migrated = preferences.edit().putString(KEY_ENCRYPTED, encryptedLegacy).remove(KEY_LEGACY).commit()
        return result(normalized, if (migrated) ResearchWorkspaceLoadStatus.MIGRATED else ResearchWorkspaceLoadStatus.MIGRATION_FAILED)
    }

    /**
     * Returns normalized workspace JSON for inclusion inside the outer passphrase-encrypted
     * system backup. Device-bound ciphertext is never exported.
     */
    @Synchronized
    fun exportForBackup(): String {
        val result = loadResult()
        require(result.status !in setOf(
            ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED,
            ResearchWorkspaceLoadStatus.CORRUPT_LEGACY,
            ResearchWorkspaceLoadStatus.MIGRATION_FAILED,
            ResearchWorkspaceLoadStatus.SAVE_FAILED
        )) { "Research Workspace cannot be backed up because its local encrypted data is unreadable or migration failed. Preserve the device data and resolve the storage issue first." }
        val normalized = ResearchWorkspacePolicy.normalize(result.snapshot)
        val json = JSONObject().apply {
            put("format", PORTABLE_BACKUP_FORMAT)
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("snapshot", encode(normalized))
        }.toString()
        require(json.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES) {
            "Research Workspace exceeds the encrypted system-backup size limit."
        }
        return json
    }

    /** Re-encrypts portable backup JSON with this device's Keystore key and verifies read-back. */
    @Synchronized
    fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false): Boolean {
        if (rawJson.isBlank() || rawJson.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) return false
        val existing = loadResult()
        if (existing.status in setOf(
            ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED,
            ResearchWorkspaceLoadStatus.CORRUPT_LEGACY,
            ResearchWorkspaceLoadStatus.MIGRATION_FAILED,
            ResearchWorkspaceLoadStatus.SAVE_FAILED
        )) return false
        val hasExistingRecords = existing.snapshot.projects.isNotEmpty() ||
            existing.snapshot.tasks.isNotEmpty() || existing.snapshot.evidence.isNotEmpty()
        if (hasExistingRecords && !replaceExisting) return false
        val portableRoot = runCatching { JSONObject(rawJson) }.getOrNull() ?: return false
        if (portableRoot.optString("format") != PORTABLE_BACKUP_FORMAT ||
            portableRoot.optInt("schemaVersion", -1) != 1) return false
        val parsedRoot = portableRoot.optJSONObject("snapshot") ?: return false
        val schema = parsedRoot.optInt("schemaVersion", -1)
        val projects = parsedRoot.optJSONArray("projects") ?: return false
        val tasks = parsedRoot.optJSONArray("tasks") ?: return false
        val evidence = parsedRoot.optJSONArray("evidence") ?: return false
        if (schema !in 1..2 || projects.length() > ResearchWorkspacePolicy.MAX_PROJECTS ||
            tasks.length() > ResearchWorkspacePolicy.MAX_TASKS ||
            evidence.length() > ResearchWorkspacePolicy.MAX_EVIDENCE) return false
        val parsed = runCatching { decode(parsedRoot) }.getOrNull() ?: return false
        val normalized = ResearchWorkspacePolicy.normalize(parsed)
        val expected = encode(normalized).toString()
        val encryptedCandidate = runCatching { cipher.encrypt(expected) }.getOrNull()
        if (encryptedCandidate.isNullOrBlank() || encryptedCandidate.length > MAX_CIPHERTEXT_CHARS) return false

        val hadEncrypted = preferences.contains(KEY_ENCRYPTED)
        val previousEncrypted = preferences.getString(KEY_ENCRYPTED, null)
        val hadLegacy = preferences.contains(KEY_LEGACY)
        val previousLegacy = preferences.getString(KEY_LEGACY, null)

        fun rollback(): Boolean {
            val editor = preferences.edit()
            if (hadEncrypted && previousEncrypted != null) editor.putString(KEY_ENCRYPTED, previousEncrypted)
            else editor.remove(KEY_ENCRYPTED)
            if (hadLegacy && previousLegacy != null) editor.putString(KEY_LEGACY, previousLegacy)
            else editor.remove(KEY_LEGACY)
            if (!editor.commit()) {
                lastLoadStatus = ResearchWorkspaceLoadStatus.SAVE_FAILED
                return false
            }
            val restored = loadResult()
            return when {
                hadEncrypted -> restored.status == ResearchWorkspaceLoadStatus.ENCRYPTED &&
                    preferences.getString(KEY_ENCRYPTED, null) == previousEncrypted
                hadLegacy -> restored.status == ResearchWorkspaceLoadStatus.MIGRATED &&
                    preferences.getString(KEY_LEGACY, null) == previousLegacy
                else -> restored.status == ResearchWorkspaceLoadStatus.EMPTY &&
                    !preferences.contains(KEY_ENCRYPTED) && !preferences.contains(KEY_LEGACY)
            }
        }

        val committed = preferences.edit().putString(KEY_ENCRYPTED, encryptedCandidate).remove(KEY_LEGACY).commit()
        if (!committed) {
            rollback()
            return false
        }
        val verified = loadResult()
        if (verified.status == ResearchWorkspaceLoadStatus.ENCRYPTED &&
            ResearchWorkspacePolicy.normalize(verified.snapshot) == normalized) return true
        rollback()
        return false
    }

    @Synchronized
    fun save(snapshot: ResearchWorkspaceSnapshot): Boolean {
        if (lastLoadStatus == ResearchWorkspaceLoadStatus.EMPTY) loadResult()
        if (lastLoadStatus in setOf(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, ResearchWorkspaceLoadStatus.CORRUPT_LEGACY, ResearchWorkspaceLoadStatus.MIGRATION_FAILED)) {
            return false
        }
        val safe = ResearchWorkspacePolicy.normalize(snapshot)
        val plaintext = encode(safe).toString()
        if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            lastLoadStatus = ResearchWorkspaceLoadStatus.SAVE_FAILED
            return false
        }
        val encrypted = runCatching { cipher.encrypt(plaintext) }.getOrNull()
        if (encrypted.isNullOrBlank() || encrypted.length > MAX_CIPHERTEXT_CHARS) {
            lastLoadStatus = ResearchWorkspaceLoadStatus.SAVE_FAILED
            return false
        }
        val saved = preferences.edit().putString(KEY_ENCRYPTED, encrypted).remove(KEY_LEGACY).commit()
        lastLoadStatus = if (saved) ResearchWorkspaceLoadStatus.ENCRYPTED else ResearchWorkspaceLoadStatus.SAVE_FAILED
        return saved
    }

    private fun result(snapshot: ResearchWorkspaceSnapshot, status: ResearchWorkspaceLoadStatus): ResearchWorkspaceLoadResult {
        lastLoadStatus = status
        return ResearchWorkspaceLoadResult(snapshot, status)
    }

    private fun encode(snapshot: ResearchWorkspaceSnapshot): JSONObject = JSONObject().apply {
        put("schemaVersion", 2)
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
                .put("status", e.status.name).put("capturedAt", e.capturedAtMillis)
                .put("retrievedAt", e.retrievedAtMillis ?: JSONObject.NULL)
                .put("retrievedUrl", e.retrievedUrl).put("retrievedTitle", e.retrievedTitle).put("retrievedExcerpt", e.retrievedExcerpt)
                .put("contentSha256", e.contentSha256).put("retrievalState", e.retrievalState.name)) }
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
                capturedAtMillis = o.optLong("capturedAt"),
                retrievedAtMillis = if (o.isNull("retrievedAt")) null else o.optLong("retrievedAt").takeIf { it > 0L },
                retrievedUrl = o.optString("retrievedUrl"),
                retrievedTitle = o.optString("retrievedTitle"),
                retrievedExcerpt = o.optString("retrievedExcerpt"),
                contentSha256 = o.optString("contentSha256"),
                retrievalState = enumValue(ResearchRetrievalState::class.java, o.optString("retrievalState"), ResearchRetrievalState.NOT_FETCHED)
            )
        }
        return ResearchWorkspaceSnapshot(projects, tasks, evidence, root.optInt("schemaVersion", 1))
    }

    companion object {
        private const val KEY_LEGACY = "research_workspace_snapshot_v1"
        private const val KEY_ENCRYPTED = "research_workspace_snapshot_encrypted_v2"
        private const val PORTABLE_BACKUP_FORMAT = "nous_research_workspace_portable_v1"
        private const val MAX_PLAINTEXT_BYTES = 1_500_000
        private const val MAX_CIPHERTEXT_CHARS = 2_500_000

        fun create(context: Context): ResearchWorkspaceStore {
            val app = context.applicationContext
            return ResearchWorkspaceStore(
                app.getSharedPreferences("nous_research_workspace", Context.MODE_PRIVATE),
                SecureResearchWorkspaceCipher(app)
            )
        }
    }
}
