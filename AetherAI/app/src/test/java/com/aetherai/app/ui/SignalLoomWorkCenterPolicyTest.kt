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

    @Test fun wideWindowUsesTwoColumns() {
        assertEquals(SignalLoomWorkCenterLayout.WIDE, SignalLoomWorkCenterPolicy.layoutForWidth(600))
        assertEquals(2, SignalLoomWorkCenterPolicy.columnsForWidth(600))
        assertEquals(2, SignalLoomWorkCenterPolicy.columnsForWidth(840))
    }
    @Test fun activityStatusesAreHumanReadable() {
        assertEquals("In progress", SignalLoomWorkCenterPolicy.activityStatusLabel("RUNNING"))
        assertEquals("Waiting for your approval", SignalLoomWorkCenterPolicy.activityStatusLabel("WAITING_FOR_OWNER"))
        assertEquals("Completed", SignalLoomWorkCenterPolicy.activityStatusLabel("COMPLETED"))
        assertEquals("Status unavailable", SignalLoomWorkCenterPolicy.activityStatusLabel(""))
    }

    @Test fun ownerAttentionStatusesAreIdentifiedWithoutChangingExecutionPolicy() {
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("FAILED"))
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("NEEDS_REVIEW"))
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("WAITING_FOR_OWNER"))
        assertEquals(false, SignalLoomWorkCenterPolicy.isAttentionStatus("RUNNING"))
        assertEquals(false, SignalLoomWorkCenterPolicy.isAttentionStatus("COMPLETED"))
    }

    @Test fun statusPresentationIsCaseInsensitive() {
        assertEquals("In progress", SignalLoomWorkCenterPolicy.activityStatusLabel("running"))
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("needs_review"))
    }

}
