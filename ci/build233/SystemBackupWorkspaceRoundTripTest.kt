package com.aetherai.app

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemBackupWorkspaceRoundTripTest {
    @Test fun encryptedSystemBackupCarriesResearchWorkspaceSnapshot() {
        val snapshot = JSONObject()
            .put("schemaVersion", 2)
            .put("projects", JSONArray().put(JSONObject().put("id", "p1").put("title", "Research")))
            .put("tasks", JSONArray())
            .put("evidence", JSONArray())
            .toString()
        val backup = SecureKeyVault.exportEncryptedVaultBackup(
            passphrase = "portable-test-passphrase-233",
            keysMap = emptyMap(),
            linkedAccountsJson = "{}",
            settingsMap = emptyMap(),
            researchWorkspaceSnapshotJson = snapshot
        )
        val restored = SecureKeyVault.importEncryptedVaultBackup(backup, "portable-test-passphrase-233")
        assertEquals(snapshot, restored.researchWorkspaceSnapshotJson)
        assertEquals(3, restored.formatVersion)
        val manifest = JSONObject(restored.backupManifestJson)
        assertTrue(manifest.getJSONArray("included").toString().contains("research_workspace_projects_tasks_evidence"))
    }
}
