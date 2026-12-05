#!/usr/bin/env python3
"""Build253: fail closed on unreadable encrypted agent-job state without resetting it."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
store = root / "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt"
tests = root / "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt"
for path in (gradle, store, tests):
    if not path.is_file():
        raise SystemExit("Build253 required source missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 253' in g and 'versionName = "1.10.207"' in g:
    print("Build253 already applied.")
    raise SystemExit(0)
if 'versionCode = 252' not in g or 'versionName = "1.10.206"' not in g:
    raise SystemExit("Build253 requires Build252 baseline (1.10.206 / 252).")

s = store.read_text()
exception_marker = "data class AgentJobEvent("
exception_code = """/**
 * Signals that encrypted job state could not be authenticated or validated.
 * The original ciphertext is deliberately retained; callers must not reset the store.
 */
class AgentJobStoreReadException(message: String, cause: Throwable) :
    IllegalStateException(message, cause)

"""
if "class AgentJobStoreReadException" not in s:
    if exception_marker not in s:
        raise SystemExit("Build253 exception insertion anchor missing.")
    s = s.replace(exception_marker, exception_code + exception_marker, 1)

old_read = r'''    private fun read(): List<AgentJobRecord> {
        val encrypted = prefs.getString(KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptyList()
        require(encrypted.length <= 200_000)
        val plain = cipher.decrypt(encrypted)
        require(plain.toByteArray(Charsets.UTF_8).size <= 128 * 1024)
        val array = JSONArray(plain)
        require(array.length() <= MAX_JOBS)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val e = o.optJSONArray("events") ?: JSONArray()
            AgentJobRecord(
                o.getString("jobId"), o.getString("goal"), AgentJobStatus.valueOf(o.getString("status")),
                o.getLong("createdAt"), o.getLong("updatedAt"), o.getLong("expiresAt"),
                o.optInt("attempts", 0), o.optString("summary", "").take(MAX_SUMMARY),
                (0 until minOf(e.length(), MAX_EVENTS)).map { n ->
                    val v = e.getJSONObject(n)
                    AgentJobEvent(v.getString("id"), v.optString("from", "").takeIf { it.isNotBlank() }?.let { AgentJobStatus.valueOf(it) },
                        AgentJobStatus.valueOf(v.getString("to")), v.getLong("at"), v.optString("summary", "").take(MAX_SUMMARY))
                }
            ).also(::validate)
        }
    }'''
new_read = r'''    private fun read(): List<AgentJobRecord> {
        val encrypted = prefs.getString(KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptyList()
        return try {
            require(encrypted.length <= 200_000)
            val plain = cipher.decrypt(encrypted)
            require(plain.toByteArray(Charsets.UTF_8).size <= 128 * 1024)
            val array = JSONArray(plain)
            require(array.length() <= MAX_JOBS)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                val e = o.optJSONArray("events") ?: JSONArray()
                AgentJobRecord(
                    o.getString("jobId"), o.getString("goal"), AgentJobStatus.valueOf(o.getString("status")),
                    o.getLong("createdAt"), o.getLong("updatedAt"), o.getLong("expiresAt"),
                    o.optInt("attempts", 0), o.optString("summary", "").take(MAX_SUMMARY),
                    (0 until minOf(e.length(), MAX_EVENTS)).map { n ->
                        val v = e.getJSONObject(n)
                        AgentJobEvent(v.getString("id"), v.optString("from", "").takeIf { it.isNotBlank() }?.let { AgentJobStatus.valueOf(it) },
                            AgentJobStatus.valueOf(v.getString("to")), v.getLong("at"), v.optString("summary", "").take(MAX_SUMMARY))
                    }
                ).also(::validate)
            }
        } catch (ex: Exception) {
            throw AgentJobStoreReadException(
                "Encrypted agent-job state could not be authenticated or validated. Existing data was preserved; no automatic reset was performed.",
                ex
            )
        }
    }'''
if old_read in s:
    s = s.replace(old_read, new_read, 1)
elif new_read not in s:
    raise SystemExit("Build253 could not locate exact encrypted job-store read implementation.")

old_worker = r'''        val store = AgentJobStore.create(applicationContext)
        val job = store.get(id) ?: return Result.success()'''
new_worker = r'''        val store = AgentJobStore.create(applicationContext)
        val job = try {
            store.get(id)
        } catch (_: AgentJobStoreReadException) {
            // Do not delete/reset the ciphertext or retry a non-actionable corrupt record.
            return Result.failure(workDataOf("agent_job_store_state" to "unreadable_preserved"))
        } ?: return Result.success()'''
if old_worker in s:
    s = s.replace(old_worker, new_worker, 1)
elif new_worker not in s:
    raise SystemExit("Build253 could not locate exact WorkManager store-read boundary.")
store.write_text(s)

t = tests.read_text()
if "corruptCiphertextFailsClosedAndPreservesOriginalBytes" not in t:
    addition = r'''
    @Test fun corruptCiphertextFailsClosedAndPreservesOriginalBytes() {
        val original = "opaque-corrupt-ciphertext"
        prefs.edit().putString("encrypted_agent_jobs_v1", original).commit()
        val brokenCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String) = plaintext
            override fun decrypt(ciphertext: String): String = throw SecurityException("authentication tag mismatch")
        }
        val protectedStore = AgentJobStore(prefs, brokenCipher) { now }
        val failure = assertThrows(AgentJobStoreReadException::class.java) { protectedStore.list() }
        assertTrue(failure.message!!.contains("Existing data was preserved"))
        assertEquals(original, prefs.getString("encrypted_agent_jobs_v1", null))
        assertThrows(AgentJobStoreReadException::class.java) { protectedStore.enqueue("Do not overwrite damaged state") }
        assertEquals(original, prefs.getString("encrypted_agent_jobs_v1", null))
    }

    @Test fun malformedDecryptedPayloadFailsClosedWithoutResettingCiphertext() {
        val original = "encrypted-malformed-payload"
        prefs.edit().putString("encrypted_agent_jobs_v1", original).commit()
        val malformedCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String) = plaintext
            override fun decrypt(ciphertext: String) = "not-json"
        }
        val protectedStore = AgentJobStore(prefs, malformedCipher) { now }
        assertThrows(AgentJobStoreReadException::class.java) { protectedStore.list() }
        assertEquals(original, prefs.getString("encrypted_agent_jobs_v1", null))
    }
'''
    anchor = "    @Test fun metadataIsEncryptedAndRoundTrips() {"
    if anchor not in t:
        raise SystemExit("Build253 agent job store test insertion anchor missing.")
    t = t.replace(anchor, addition + "\n" + anchor, 1)
tests.write_text(t)

g = g.replace("versionCode = 252", "versionCode = 253", 1)
g = g.replace('versionName = "1.10.206"', 'versionName = "1.10.207"', 1)
gradle.write_text(g)
print("Build253 preserves encrypted job ciphertext on read/decrypt/validation failure and fails the wake worker closed.")
