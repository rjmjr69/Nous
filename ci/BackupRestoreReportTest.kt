package com.aetherai.app

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupRestoreReportTest {
    @Test
    fun reportExposesImportedDuplicateMalformedAndFailedCounts() {
        val report = SecureKeyVault.ConversationRestoreReport(
            imported = 3,
            duplicates = 2,
            malformed = 1,
            failed = 1,
            total = 7
        )
        assertEquals(3, report.imported)
        assertEquals(2, report.duplicates)
        assertEquals(1, report.malformed)
        assertEquals(1, report.failed)
        assertEquals(7, report.total)
    }

    @Test
    fun emptyBackupReportIsExplicitlyEmpty() {
        val report = SecureKeyVault.ConversationRestoreReport(
            imported = 0,
            duplicates = 0,
            malformed = 0,
            failed = 0,
            total = 0
        )
        assertEquals(0, report.imported)
        assertEquals(0, report.total)
    }
}
