package com.aetherai.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SignalLoomWorkCenterPolicyTest {
    @Test fun compactPhoneAndNarrowSplitScreenUseSingleColumn() {
        assertEquals(SignalLoomWorkCenterLayout.COMPACT, SignalLoomWorkCenterPolicy.layoutForWidth(393))
        assertEquals(SignalLoomWorkCenterLayout.COMPACT, SignalLoomWorkCenterPolicy.layoutForWidth(599))
        assertEquals(1, SignalLoomWorkCenterPolicy.columnsForWidth(393))
        assertEquals(1, SignalLoomWorkCenterPolicy.columnsForWidth(599))
    }

    @Test fun mediumWindowUsesTwoColumnsAtOfficialBreakpoints() {
        assertEquals(SignalLoomWorkCenterLayout.MEDIUM, SignalLoomWorkCenterPolicy.layoutForWidth(600))
        assertEquals(SignalLoomWorkCenterLayout.MEDIUM, SignalLoomWorkCenterPolicy.layoutForWidth(839))
        assertEquals(2, SignalLoomWorkCenterPolicy.columnsForWidth(600))
        assertEquals(2, SignalLoomWorkCenterPolicy.columnsForWidth(839))
    }

    @Test fun expandedWindowUsesFourQuickAccessColumnsAndBoundedContent() {
        assertEquals(SignalLoomWorkCenterLayout.EXPANDED, SignalLoomWorkCenterPolicy.layoutForWidth(840))
        assertEquals(SignalLoomWorkCenterLayout.EXPANDED, SignalLoomWorkCenterPolicy.layoutForWidth(1_200))
        assertEquals(4, SignalLoomWorkCenterPolicy.columnsForWidth(840))
        assertEquals(4, SignalLoomWorkCenterPolicy.columnsForWidth(1_200))
        assertEquals(1_440, SignalLoomWorkCenterPolicy.MAX_CONTENT_WIDTH_DP)
    }

    @Test fun activityStatusesAreReadableAndOwnerReviewStatesStandOut() {
        assertEquals("In progress", SignalLoomWorkCenterPolicy.activityStatusLabel("RUNNING"))
        assertEquals("Waiting for your approval", SignalLoomWorkCenterPolicy.activityStatusLabel("WAITING_FOR_OWNER"))
        assertEquals("Needs review", SignalLoomWorkCenterPolicy.activityStatusLabel("NEEDS_REVIEW"))
        assertEquals("Completed", SignalLoomWorkCenterPolicy.activityStatusLabel("COMPLETED"))
        assertEquals("In progress", SignalLoomWorkCenterPolicy.activityStatusLabel("running"))
        assertEquals("Custom state", SignalLoomWorkCenterPolicy.activityStatusLabel("CUSTOM_STATE"))
        assertEquals("Status unavailable", SignalLoomWorkCenterPolicy.activityStatusLabel(""))
    }

    @Test fun onlyAttentionStatesUseReviewEmphasis() {
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("NEEDS_REVIEW"))
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("WAITING_FOR_OWNER"))
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("FAILED"))
        assertEquals(false, SignalLoomWorkCenterPolicy.isAttentionStatus("RUNNING"))
        assertEquals(false, SignalLoomWorkCenterPolicy.isAttentionStatus("COMPLETED"))
    }

    @Test fun strictPrivacyDisclosureDoesNotOverstateRetentionGuarantees() {
        val disclosure = SignalLoomWorkCenterPolicy.privacyDisclosure(strictPrivacy = true)
        assertEquals(true, disclosure.contains("ZDR"))
        assertEquals(true, disclosure.contains("data collection"))
        assertEquals(true, disclosure.contains("Safety Retention"))
        assertEquals(true, disclosure.contains("not external tools"))
        assertEquals(true, disclosure.contains("legal-preservation exceptions"))
    }

    @Test fun standardPrivacyDisclosureDoesNotClaimStrictPrivacy() {
        assertEquals(
            "Route details are shown only when returned by the serving provider.",
            SignalLoomWorkCenterPolicy.privacyDisclosure(strictPrivacy = false)
        )
    }
    @Test fun statusPresentationIsCaseInsensitive() {
        assertEquals("In progress", SignalLoomWorkCenterPolicy.activityStatusLabel("running"))
        assertEquals(true, SignalLoomWorkCenterPolicy.isAttentionStatus("needs_review"))
    }

    @Test fun guestSessionCannotSeeOwnerWorkCenterSnapshot() {
        val ownerData = SignalLoomWorkCenterSnapshot(
            activeTasks = 3,
            pendingApprovals = 2,
            savedNotes = 4,
            unresolvedActionOutcomes = 2,
            actualProvider = "Private Provider",
            actualModel = "private/model-id",
            routeMode = "Fastest",
            recentActivity = listOf(
                SignalLoomActivityItem("private-id", "Private task title", "Private task detail", "RUNNING")
            )
        )
        val visible = SignalLoomWorkCenterPolicy.forOwnerSession(ownerData, ownerUnlocked = true, guestMode = true)
        assertEquals(SignalLoomWorkCenterSnapshot(), visible)
    }

    @Test fun lockedOwnerSessionCannotSeeCachedWorkCenterSnapshot() {
        val ownerData = SignalLoomWorkCenterSnapshot(
            activeTasks = 1,
            pendingApprovals = 1,
            savedNotes = 1,
            unresolvedActionOutcomes = 3,
            actualProvider = "Private Provider",
            actualModel = "private/model-id",
            routeMode = "Fastest",
            recentActivity = listOf(
                SignalLoomActivityItem("private-id", "Private task title", "Private task detail", "RUNNING")
            )
        )
        val visible = SignalLoomWorkCenterPolicy.forOwnerSession(ownerData, ownerUnlocked = false, guestMode = false)
        assertEquals(SignalLoomWorkCenterSnapshot(), visible)
    }

    @Test fun unlockedNonGuestOwnerRetainsWorkCenterSnapshot() {
        val ownerData = SignalLoomWorkCenterSnapshot(
            activeTasks = 1,
            pendingApprovals = 2,
            savedNotes = 3,
            unresolvedActionOutcomes = 2,
            actualProvider = "Provider",
            actualModel = "vendor/model",
            routeMode = "Fastest"
        )
        assertEquals(ownerData, SignalLoomWorkCenterPolicy.forOwnerSession(ownerData, ownerUnlocked = true, guestMode = false))
    }

    @Test fun compactHeightUsesAvailableWindowHeightBelow480Dp() {
        assertEquals(true, SignalLoomWorkCenterPolicy.isCompactHeight(320))
        assertEquals(true, SignalLoomWorkCenterPolicy.isCompactHeight(479))
        assertEquals(false, SignalLoomWorkCenterPolicy.isCompactHeight(480))
        assertEquals(false, SignalLoomWorkCenterPolicy.isCompactHeight(900))
    }

    @Test fun compactHeightPrioritizesOnlyWhenOwnerAttentionIsPending() {
        assertEquals(true, SignalLoomWorkCenterPolicy.shouldPrioritizeOwnerControl(320, 1, 0))
        assertEquals(true, SignalLoomWorkCenterPolicy.shouldPrioritizeOwnerControl(479, 0, 1))
        assertEquals(false, SignalLoomWorkCenterPolicy.shouldPrioritizeOwnerControl(479, 0, 0))
        assertEquals(false, SignalLoomWorkCenterPolicy.shouldPrioritizeOwnerControl(480, 1, 1))
    }

    @Test fun savedNotesAloneDoNotInterruptCompactHeightWorkspaceOrder() {
        val savedNotesOnly = SignalLoomWorkCenterSnapshot(savedNotes = 3)
        assertEquals(
            false,
            SignalLoomWorkCenterPolicy.shouldPrioritizeOwnerControl(
                heightDp = 400,
                unresolvedActionOutcomes = savedNotesOnly.unresolvedActionOutcomes,
                pendingApprovals = savedNotesOnly.pendingApprovals
            )
        )
    }
}
