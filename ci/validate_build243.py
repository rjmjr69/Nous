#!/usr/bin/env python3
"""Validate Build243 owner-controlled adaptive presentation and activity contract."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
app=root/"app"
gradle=(app/"build.gradle.kts").read_text()
adaptive=app/"src/main/java/com/aetherai/app/data/AdaptiveInterfaceIntelligence.kt"
adaptive_test=app/"src/test/java/com/aetherai/app/AdaptiveInterfaceIntelligenceTest.kt"
activity=app/"src/main/java/com/aetherai/app/agent/AgentActivityPresentation.kt"
activity_test=app/"src/test/java/com/aetherai/app/agent/AgentActivityPresentationTest.kt"
for p in (adaptive,adaptive_test,activity,activity_test):
    if not p.is_file(): raise SystemExit(f"Build243 required source/test missing: {p}")
if 'versionCode = 243' not in gradle or 'versionName = "1.10.197"' not in gradle:
    raise SystemExit("Build243 version identity mismatch.")
a=adaptive.read_text()
for marker in ("enum class OwnerPresentationMode","BALANCED, CALM, FOCUSED, ENERGETIC, CREATIVE, QUIET",
               "fun setPresentationMode(", "fun isLearningEnabled(", "fun setLearningEnabled(",
               "fun suggestedQuickActions(", "No layout change has been applied",
               "A suggestion never grants permissions"):
    if marker not in a: raise SystemExit(f"Build243 adaptive contract missing: {marker}")
if "has moved it higher" in a or "has prioritized" in a:
    raise SystemExit("Build243 must not claim a layout change without applying it.")
t=adaptive_test.read_text()
if "@Config(sdk = [35])" not in t: raise SystemExit("Build243 Robolectric SDK must be pinned to supported API 35.")
for marker in ("presentationModeDefaultsToNeutralAndChangesOnlyAfterOwnerSelection",
               "disablingLearningStopsRecordingAndSuggestions","recommendationNeverClaimsLayoutWasAlreadyChanged"):
    if marker not in t: raise SystemExit(f"Build243 adaptive regression test missing: {marker}")
v=activity.read_text()
for marker in ("AgentJobStatus.RUNNING","AgentJobStatus.WAITING_FOR_OWNER","AgentJobStatus.NEEDS_REVIEW",
               "recordedSummary.trim().take(500)","No additional activity detail was recorded."):
    if marker not in v: raise SystemExit(f"Build243 activity contract missing: {marker}")
at=activity_test.read_text()
for marker in ("runningStateUsesRecordedDetailAndDoesNotInventProgress","waitingAndReviewStatesClearlyRequireOwner",
               "missingSummaryDoesNotInventAnAction","summaryIsBounded"):
    if marker not in at: raise SystemExit(f"Build243 activity test missing: {marker}")
print("Build243 owner-controlled adaptive preferences and truthful activity presentation validated.")

