package com.aetherai.app.data

/**
 * Converts known Penpot MCP transport/bridge failures into actionable, secret-safe diagnoses.
 * This is deliberately a local classifier: it performs no network calls and never stores raw errors.
 */
object PenpotConnectionHealthPolicy {
    enum class Failure {
        PLUGIN_PROTOCOL_MISMATCH,
        EDITOR_API_MISMATCH,
        TAB_NOT_READY,
        TAB_SUSPENDED,
        ORIGIN_REJECTED,
        HANDSHAKE_TIMEOUT,
        SESSION_REPLACED,
        AUTHENTICATION,
        UNKNOWN
    }

    fun classify(error: Throwable): Failure {
        val messages = generateSequence(error) { it.cause }
            .take(5)
            .mapNotNull { it.message }
            .joinToString(" ")
            .take(4096)
            .lowercase()

        return when {
            "waitforsave" in messages ||
                ("plugin api support" in messages && "connected penpot build" in messages) ->
                Failure.EDITOR_API_MISMATCH

            "expected connection metadata" in messages ||
                "please update the penpot mcp plugin" in messages ||
                "connectioninitschema" in messages ||
                ("code 1008" in messages && "initialize" in messages) ->
                Failure.PLUGIN_PROTOCOL_MISMATCH

            "plugin tab has been frozen by the browser" in messages ||
                ("tab" in messages && "suspend" in messages) ->
                Failure.TAB_SUSPENDED

            "no penpot sessions are connected" in messages ||
                "no ready plugin connection" in messages ||
                "session not found" in messages ||
                "no connected penpot" in messages ->
                Failure.TAB_NOT_READY

            "replaced by a newer connection" in messages ||
                "connection was replaced" in messages ||
                "session claim" in messages ->
                Failure.SESSION_REPLACED

            ("origin" in messages || "host" in messages) &&
                ("reject" in messages || "not allowed" in messages || "allowlist" in messages) ->
                Failure.ORIGIN_REJECTED

            "initialization timeout" in messages ||
                "initialization timed out" in messages ||
                ("timed out" in messages && "initialize" in messages) ->
                Failure.HANDSHAKE_TIMEOUT

            "unauthorized" in messages ||
                "invalid token" in messages ||
                "token expired" in messages ||
                "authentication failed" in messages ||
                "invalid bearer" in messages ->
                Failure.AUTHENTICATION

            else -> Failure.UNKNOWN
        }
    }

    fun userMessage(failure: Failure): String = when (failure) {
        Failure.PLUGIN_PROTOCOL_MISMATCH ->
            "Penpot's MCP plugin and hosted server appear to use incompatible protocol versions. Do not keep retrying or regenerate the key. Update/reinstall the NOUS Read-Only Bridge, reload the Penpot design tab, then reconnect after the editor and bridge are on compatible releases."

        Failure.EDITOR_API_MISMATCH ->
            "The NOUS Read-Only Bridge expects a Penpot Plugin API that this open editor build does not provide. Reload the Penpot editor, update/reinstall the bridge, and retry only after both sides are on compatible releases."

        Failure.TAB_NOT_READY ->
            "Penpot account authorization may have succeeded, but no design-tab plugin session is ready. Open the intended file, launch the NOUS Read-Only Bridge, connect it, keep its plugin window and Penpot tab open, then copy and verify that tab's current session ID."

        Failure.TAB_SUSPENDED ->
            "The browser suspended the Penpot plugin tab. Bring the Penpot tab to the foreground, reopen the bridge if needed, reconnect, and verify the current session ID."

        Failure.ORIGIN_REJECTED ->
            "Penpot rejected the bridge WebSocket origin or host. Keep the official Penpot endpoint unchanged; verify the plugin was launched from design.penpot.app and retry after the hosted service is available."

        Failure.HANDSHAKE_TIMEOUT ->
            "The Penpot plugin connection did not finish its initialization handshake in time. Keep the Penpot tab active, reconnect once, and verify the session again. Repeated timeouts may indicate a hosted deployment/version mismatch rather than a bad key."

        Failure.SESSION_REPLACED ->
            "Penpot replaced this tab's plugin connection with another connection. Disconnect duplicate bridge instances, reconnect the intended tab, and copy/verify its newly displayed session ID."

        Failure.AUTHENTICATION ->
            "Penpot rejected the stored MCP authorization. Re-authorize the NOUS client through Penpot, then repeat the owner-approved key handoff. Do not paste the key into chat or diagnostics."

        Failure.UNKNOWN ->
            "NOUS could not establish a healthy Penpot design-tab connection. Confirm the bridge is connected in the intended file, keep the plugin window open, and retry once. The raw server error was withheld from diagnostics."
    }

    class DiagnosedFailure(val failure: Failure) : IllegalStateException(PenpotConnectionHealthPolicy.userMessage(failure))

    fun asSafeException(error: Throwable, selectedSessionId: String? = null): DiagnosedFailure {
        val failure = classify(error)
        val registryFailure = when (failure) {
            Failure.TAB_NOT_READY, Failure.SESSION_REPLACED ->
                PenpotSessionRegistry.FailureKind.SESSION_MISSING
            Failure.TAB_SUSPENDED ->
                PenpotSessionRegistry.FailureKind.TAB_SUSPENDED
            Failure.AUTHENTICATION ->
                PenpotSessionRegistry.FailureKind.AUTHENTICATION
            Failure.HANDSHAKE_TIMEOUT, Failure.PLUGIN_PROTOCOL_MISMATCH,
            Failure.EDITOR_API_MISMATCH, Failure.ORIGIN_REJECTED ->
                PenpotSessionRegistry.FailureKind.TRANSIENT
            Failure.UNKNOWN -> PenpotSessionRegistry.FailureKind.UNKNOWN
        }
        if (!selectedSessionId.isNullOrBlank()) {
            PenpotSessionRegistry.markRequestFailed(selectedSessionId, registryFailure)
        }
        return DiagnosedFailure(failure)
    }
}
