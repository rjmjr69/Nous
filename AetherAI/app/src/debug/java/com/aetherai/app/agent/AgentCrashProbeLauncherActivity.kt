package com.aetherai.app.agent

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import java.io.File

/**
 * Debug-only foreground bridge. The host starts this visible activity with adb;
 * it remains visible while the same-process probe service completes so Android does
 * not treat the service as an abandoned background component. It is absent from release.
 */
class AgentCrashProbeLauncherActivity : Activity() {
    private var dispatched = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        if (dispatched) return
        dispatched = true
        window.decorView.post {
            val runId = intent.getStringExtra(AgentCrashProbeService.KEY_RUN_ID).orEmpty()
            val action = intent.getStringExtra(AgentCrashProbeService.KEY_ACTION).orEmpty()
            val status = runCatching {
                require(runId.matches(Regex("[0-9a-fA-F-]{36}")))
                require(action in setOf(
                    AgentCrashProbeService.ACTION_FIRST_DISPATCH,
                    AgentCrashProbeService.ACTION_REPLAY_AFTER_RESTART,
                    AgentCrashProbeService.ACTION_SCHEDULER_PREPARE,
                    AgentCrashProbeService.ACTION_SCHEDULER_VERIFY,
                    AgentCrashProbeService.ACTION_CLEANUP
                ))
                startService(
                    Intent(this, AgentCrashProbeService::class.java)
                        .putExtra(AgentCrashProbeService.KEY_ACTION, action)
                        .putExtra(AgentCrashProbeService.KEY_RUN_ID, runId)
                ) ?: error("Android did not accept the debug probe service start.")
                "status=STARTED"
            }.getOrElse { failure ->
                "status=ERROR\nerror=${failure.javaClass.simpleName}"
            }
            if (runId.matches(Regex("[0-9a-fA-F-]{36}"))) {
                runCatching {
                    File(noBackupFilesDir, "agent_process_death_probe_${runId}_launch.result")
                        .writeText("$status\n")
                }
            }
            // Keep this Activity visible until the host force-stops the app. That keeps
            // the debug-only service in a foreground app process for the whole probe.
        }
    }
}
