package com.aetherai.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SignalLoomWorkCenterPolicyTest {
    @Test fun compactPhoneUsesSingleColumn() {
        assertEquals(SignalLoomWorkCenterLayout.COMPACT, SignalLoomWorkCenterPolicy.layoutForWidth(393))
        assertEquals(1, SignalLoomWorkCenterPolicy.columnsForWidth(393))
    }

    @Test fun splitScreenAndNarrowWindowsStayCompact() {
        assertEquals(SignalLoomWorkCenterLayout.COMPACT, SignalLoomWorkCenterPolicy.layoutForWidth(599))
        assertEquals(1, SignalLoomWorkCenterPolicy.columnsForWidth(599))
    }

    @Test fun workCenterIsVisibleOnlyForUnlockedOwnerOnTasksTab() {
        assertEquals(true, SignalLoomWorkCenterPolicy.shouldShowForSession(true, false, "Tasks"))
        assertEquals(false, SignalLoomWorkCenterPolicy.shouldShowForSession(false, false, "Tasks"))
        assertEquals(false, SignalLoomWorkCenterPolicy.shouldShowForSession(true, true, "Tasks"))
        assertEquals(false, SignalLoomWorkCenterPolicy.shouldShowForSession(true, false, "Chat"))
    }

    @Test fun wideWindowUsesTwoColumns() {
        assertEquals(SignalLoomWorkCenterLayout.WIDE, SignalLoomWorkCenterPolicy.layoutForWidth(600))
        assertEquals(2, SignalLoomWorkCenterPolicy.columnsForWidth(600))
        assertEquals(2, SignalLoomWorkCenterPolicy.columnsForWidth(840))
    }
}
